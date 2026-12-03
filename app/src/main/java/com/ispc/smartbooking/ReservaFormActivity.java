package com.ispc.smartbooking;

import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.os.Bundle;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.ispc.smartbooking.data.api.RetrofitClient;
import com.ispc.smartbooking.data.local.SessionManager;
import com.ispc.smartbooking.data.model.Reserva;
import com.ispc.smartbooking.data.model.ReservaRequest;
import com.ispc.smartbooking.utils.ApiErrorHelper;

import java.util.Calendar;
import java.util.Locale;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ReservaFormActivity extends AppCompatActivity {

    public static final String EXTRA_RESERVA_ID = "reserva_id";
    public static final String EXTRA_FECHA = "fecha";
    public static final String EXTRA_HORA_INICIO = "hora_inicio";
    public static final String EXTRA_HORA_FIN = "hora_fin";
    public static final String EXTRA_MOTIVO = "motivo";
    public static final String EXTRA_TITULO = "titulo";
    public static final String EXTRA_NOMBRE = "nombre_contacto";
    public static final String EXTRA_TELEFONO = "telefono";

    private TextInputEditText etTitulo;
    private TextInputEditText etNombre;
    private TextInputEditText etTelefono;
    private TextInputEditText etFecha;
    private TextInputEditText etHoraInicio;
    private TextInputEditText etHoraFin;
    private TextInputEditText etMotivo;
    private ProgressBar progress;
    private MaterialButton btnGuardar;
    private int reservaId = -1;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_reserva_form);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        TextView tvTitulo = findViewById(R.id.tvTituloForm);
        etTitulo = findViewById(R.id.etTitulo);
        etNombre = findViewById(R.id.etNombreContacto);
        etTelefono = findViewById(R.id.etTelefono);
        etFecha = findViewById(R.id.etFecha);
        etHoraInicio = findViewById(R.id.etHoraInicio);
        etHoraFin = findViewById(R.id.etHoraFin);
        etMotivo = findViewById(R.id.etMotivo);
        progress = findViewById(R.id.progressForm);
        btnGuardar = findViewById(R.id.btnGuardarReserva);

        reservaId = getIntent().getIntExtra(EXTRA_RESERVA_ID, -1);
        boolean editando = reservaId > 0;
        tvTitulo.setText(editando ? R.string.reserva_form_editar : R.string.reserva_form_nueva);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle(editando ? R.string.reserva_form_editar : R.string.reserva_form_nueva);
        }

        if (editando) {
            etTitulo.setText(getIntent().getStringExtra(EXTRA_TITULO));
            etNombre.setText(getIntent().getStringExtra(EXTRA_NOMBRE));
            etTelefono.setText(getIntent().getStringExtra(EXTRA_TELEFONO));
            etFecha.setText(getIntent().getStringExtra(EXTRA_FECHA));
            etHoraInicio.setText(trimHora(getIntent().getStringExtra(EXTRA_HORA_INICIO)));
            etHoraFin.setText(trimHora(getIntent().getStringExtra(EXTRA_HORA_FIN)));
            etMotivo.setText(getIntent().getStringExtra(EXTRA_MOTIVO));
        } else {
            etNombre.setText(new SessionManager(this).getNombre());
        }

        etFecha.setOnClickListener(v -> elegirFecha());
        etHoraInicio.setOnClickListener(v -> elegirHora(etHoraInicio));
        etHoraFin.setOnClickListener(v -> elegirHora(etHoraFin));
        btnGuardar.setOnClickListener(v -> guardar());
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }

    private void elegirFecha() {
        Calendar cal = Calendar.getInstance();
        new DatePickerDialog(
                this,
                (view, year, month, dayOfMonth) -> etFecha.setText(
                        String.format(Locale.US, "%04d-%02d-%02d", year, month + 1, dayOfMonth)
                ),
                cal.get(Calendar.YEAR),
                cal.get(Calendar.MONTH),
                cal.get(Calendar.DAY_OF_MONTH)
        ).show();
    }

    private void elegirHora(TextInputEditText target) {
        Calendar cal = Calendar.getInstance();
        new TimePickerDialog(
                this,
                (view, hourOfDay, minute) -> target.setText(
                        String.format(Locale.US, "%02d:%02d", hourOfDay, minute)
                ),
                cal.get(Calendar.HOUR_OF_DAY),
                cal.get(Calendar.MINUTE),
                true
        ).show();
    }

    private void guardar() {
        clearErrors();
        String titulo = texto(etTitulo);
        String nombre = texto(etNombre);
        String telefono = texto(etTelefono);
        String fecha = texto(etFecha);
        String inicio = texto(etHoraInicio);
        String fin = texto(etHoraFin);
        String motivo = texto(etMotivo);

        if (titulo.isEmpty()) {
            setError(etTitulo, getString(R.string.error_titulo_required));
            return;
        }
        if (nombre.isEmpty()) {
            setError(etNombre, getString(R.string.error_nombre_reserva_required));
            return;
        }
        if (telefono.replaceAll("\\D", "").length() < 8) {
            setError(etTelefono, getString(R.string.error_telefono_required));
            return;
        }
        if (fecha.isEmpty()) {
            setError(etFecha, getString(R.string.error_fecha_required));
            return;
        }
        if (inicio.isEmpty()) {
            setError(etHoraInicio, getString(R.string.error_hora_inicio_required));
            return;
        }
        if (fin.isEmpty()) {
            setError(etHoraFin, getString(R.string.error_hora_fin_required));
            return;
        }
        if (fin.compareTo(inicio) <= 0) {
            setError(etHoraFin, getString(R.string.error_hora_orden));
            return;
        }

        String horaInicioApi = inicio.length() == 5 ? inicio + ":00" : inicio;
        String horaFinApi = fin.length() == 5 ? fin + ":00" : fin;
        ReservaRequest body = new ReservaRequest(
                fecha, horaInicioApi, horaFinApi, motivo, titulo, nombre, telefono
        );

        setLoading(true);
        Call<Reserva> call = reservaId > 0
                ? RetrofitClient.getApi().updateReserva(reservaId, body)
                : RetrofitClient.getApi().createReserva(body);

        call.enqueue(new Callback<Reserva>() {
            @Override
            public void onResponse(Call<Reserva> call, Response<Reserva> response) {
                setLoading(false);
                if (ApiErrorHelper.handleUnauthorized(ReservaFormActivity.this, response)) {
                    return;
                }
                if (response.isSuccessful()) {
                    Toast.makeText(ReservaFormActivity.this, R.string.reserva_guardada, Toast.LENGTH_SHORT).show();
                    finish();
                    return;
                }
                if (response.code() == 403) {
                    Toast.makeText(ReservaFormActivity.this, R.string.error_forbidden, Toast.LENGTH_LONG).show();
                    return;
                }
                String msg = ApiErrorHelper.messageFrom(response);
                Toast.makeText(
                        ReservaFormActivity.this,
                        msg != null ? msg : getString(R.string.error_reserva_generic),
                        Toast.LENGTH_LONG
                ).show();
            }

            @Override
            public void onFailure(Call<Reserva> call, Throwable t) {
                setLoading(false);
                Toast.makeText(
                        ReservaFormActivity.this,
                        ApiErrorHelper.networkMessage(ReservaFormActivity.this, t),
                        Toast.LENGTH_LONG
                ).show();
            }
        });
    }

    private void setLoading(boolean loading) {
        progress.setVisibility(loading ? View.VISIBLE : View.GONE);
        btnGuardar.setEnabled(!loading);
    }

    private void clearErrors() {
        setError(etTitulo, null);
        setError(etNombre, null);
        setError(etTelefono, null);
        setError(etFecha, null);
        setError(etHoraInicio, null);
        setError(etHoraFin, null);
    }

    private void setError(TextInputEditText field, String message) {
        View parent = (View) field.getParent().getParent();
        if (parent instanceof TextInputLayout) {
            ((TextInputLayout) parent).setError(message);
        }
    }

    private static String texto(TextInputEditText field) {
        return field.getText() == null ? "" : field.getText().toString().trim();
    }

    private static String trimHora(String hora) {
        if (hora == null) {
            return "";
        }
        return hora.length() >= 5 ? hora.substring(0, 5) : hora;
    }
}
