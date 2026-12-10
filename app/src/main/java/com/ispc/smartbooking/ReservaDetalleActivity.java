package com.ispc.smartbooking;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.ispc.smartbooking.data.api.RetrofitClient;
import com.ispc.smartbooking.data.local.SessionManager;
import com.ispc.smartbooking.data.model.Reserva;
import com.ispc.smartbooking.utils.ApiErrorHelper;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ReservaDetalleActivity extends AppCompatActivity {

    public static final String EXTRA_RESERVA_ID = "reserva_id";

    private ProgressBar progress;
    private TextView tvTitulo;
    private TextView tvFecha;
    private TextView tvHorario;
    private TextView tvSala;
    private TextView tvDueno;
    private TextView tvLugares;
    private TextView tvMotivo;
    private MaterialButton btnSala;
    private MaterialButton btnInscribir;
    private MaterialButton btnEditar;
    private MaterialButton btnCancelar;
    private int reservaId;
    private Reserva reserva;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_reserva_detalle);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle(R.string.reserva_detalle_title);
        }

        reservaId = getIntent().getIntExtra(EXTRA_RESERVA_ID, -1);
        if (reservaId <= 0) {
            finish();
            return;
        }

        progress = findViewById(R.id.progressDetalle);
        tvTitulo = findViewById(R.id.tvDetalleTitulo);
        tvFecha = findViewById(R.id.tvDetalleFecha);
        tvHorario = findViewById(R.id.tvDetalleHorario);
        tvSala = findViewById(R.id.tvDetalleSala);
        tvDueno = findViewById(R.id.tvDetalleDueno);
        tvLugares = findViewById(R.id.tvDetalleLugares);
        tvMotivo = findViewById(R.id.tvDetalleMotivo);
        btnSala = findViewById(R.id.btnSalaTexto);
        btnInscribir = findViewById(R.id.btnInscribirme);
        btnEditar = findViewById(R.id.btnEditarReserva);
        btnCancelar = findViewById(R.id.btnCancelarReserva);

        btnSala.setOnClickListener(v -> abrirSala());
        btnInscribir.setOnClickListener(v -> cambiarInscripcion());
        btnEditar.setOnClickListener(v -> abrirEdicion());
        btnCancelar.setOnClickListener(v -> confirmarCancelacion());
    }

    @Override
    protected void onResume() {
        super.onResume();
        cargar();
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }

    private void cargar() {
        setLoading(true);
        RetrofitClient.getApi().getReserva(reservaId).enqueue(new Callback<Reserva>() {
            @Override
            public void onResponse(Call<Reserva> call, Response<Reserva> response) {
                setLoading(false);
                if (ApiErrorHelper.handleUnauthorized(ReservaDetalleActivity.this, response)) {
                    return;
                }
                if (response.isSuccessful() && response.body() != null) {
                    reserva = response.body();
                    mostrar(reserva);
                    return;
                }
                if (response.code() == 403 || response.code() == 404) {
                    Toast.makeText(ReservaDetalleActivity.this, R.string.error_forbidden, Toast.LENGTH_LONG).show();
                    finish();
                    return;
                }
                Toast.makeText(ReservaDetalleActivity.this, R.string.error_reserva_generic, Toast.LENGTH_LONG).show();
            }

            @Override
            public void onFailure(Call<Reserva> call, Throwable t) {
                setLoading(false);
                Toast.makeText(
                        ReservaDetalleActivity.this,
                        ApiErrorHelper.networkMessage(ReservaDetalleActivity.this, t),
                        Toast.LENGTH_LONG
                ).show();
            }
        });
    }

    private void mostrar(Reserva r) {
        tvTitulo.setText(r.titulo == null || r.titulo.isEmpty() ? "Reunión" : r.titulo);
        tvFecha.setText("Día de la reunión: " + r.fecha);
        tvHorario.setText(
                "Horario: " + ReservasAdapter.formatHora(r.horaInicio)
                        + " - " + ReservasAdapter.formatHora(r.horaFin)
        );
        tvSala.setText("Sala: " + (r.salaNombre == null ? "—" : r.salaNombre));
        String nombre = r.nombreContacto == null || r.nombreContacto.isEmpty()
                ? (r.usuarioNombre == null ? "" : r.usuarioNombre)
                : r.nombreContacto;
        String tel = r.telefono == null ? "" : r.telefono;
        String mail = r.usuarioEmail == null ? "" : r.usuarioEmail;
        tvDueno.setText("Organiza: " + nombre + " · " + tel + (mail.isEmpty() ? "" : " · " + mail));
        int cupo = r.cupo > 0 ? r.cupo : 4;
        tvLugares.setText("Lugares: " + r.inscriptos + "/" + cupo);
        tvMotivo.setText("Detalle: " + (r.motivo == null || r.motivo.isEmpty() ? "—" : r.motivo));

        btnSala.setVisibility(r.inscripto ? View.VISIBLE : View.GONE);
        boolean gestiona = r.esOrganizador || new SessionManager(this).isAdministrador();
        btnEditar.setVisibility(gestiona ? View.VISIBLE : View.GONE);
        btnCancelar.setVisibility(gestiona ? View.VISIBLE : View.GONE);
        if (r.esOrganizador) {
            btnInscribir.setVisibility(View.GONE);
        } else {
            btnInscribir.setVisibility(View.VISIBLE);
            if (r.inscripto) {
                btnInscribir.setEnabled(true);
                btnInscribir.setText(R.string.reserva_bajar);
            } else if (r.inscriptos >= cupo) {
                btnInscribir.setEnabled(false);
                btnInscribir.setText(R.string.reserva_sin_lugar);
            } else {
                btnInscribir.setEnabled(true);
                btnInscribir.setText(R.string.reserva_inscribir);
            }
        }
    }

    private void abrirSala() {
        Intent intent = new Intent(this, ChatSalaActivity.class);
        intent.putExtra(ChatSalaActivity.EXTRA_RESERVA_ID, reservaId);
        startActivity(intent);
    }

    private void cambiarInscripcion() {
        if (reserva == null) {
            return;
        }
        boolean baja = reserva.inscripto;
        setLoading(true);
        Call<Reserva> call = baja
                ? RetrofitClient.getApi().desinscribirse(reservaId)
                : RetrofitClient.getApi().inscribirse(reservaId);
        call.enqueue(new Callback<Reserva>() {
            @Override
            public void onResponse(Call<Reserva> call, Response<Reserva> response) {
                setLoading(false);
                if (ApiErrorHelper.handleUnauthorized(ReservaDetalleActivity.this, response)) {
                    return;
                }
                if (response.isSuccessful() && response.body() != null) {
                    reserva = response.body();
                    mostrar(reserva);
                    Toast.makeText(
                            ReservaDetalleActivity.this,
                            baja ? R.string.reserva_bajado : R.string.reserva_inscripto,
                            Toast.LENGTH_SHORT
                    ).show();
                    return;
                }
                String msg = ApiErrorHelper.messageFrom(response);
                Toast.makeText(
                        ReservaDetalleActivity.this,
                        msg != null ? msg : getString(R.string.error_reserva_generic),
                        Toast.LENGTH_LONG
                ).show();
            }

            @Override
            public void onFailure(Call<Reserva> call, Throwable t) {
                setLoading(false);
                Toast.makeText(
                        ReservaDetalleActivity.this,
                        ApiErrorHelper.networkMessage(ReservaDetalleActivity.this, t),
                        Toast.LENGTH_LONG
                ).show();
            }
        });
    }

    private void abrirEdicion() {
        if (reserva == null) {
            return;
        }
        Intent intent = new Intent(this, ReservaFormActivity.class);
        intent.putExtra(ReservaFormActivity.EXTRA_RESERVA_ID, reserva.id);
        intent.putExtra(ReservaFormActivity.EXTRA_FECHA, reserva.fecha);
        intent.putExtra(ReservaFormActivity.EXTRA_HORA_INICIO, reserva.horaInicio);
        intent.putExtra(ReservaFormActivity.EXTRA_HORA_FIN, reserva.horaFin);
        intent.putExtra(ReservaFormActivity.EXTRA_MOTIVO, reserva.motivo);
        intent.putExtra(ReservaFormActivity.EXTRA_TITULO, reserva.titulo);
        intent.putExtra(ReservaFormActivity.EXTRA_NOMBRE, reserva.nombreContacto);
        intent.putExtra(ReservaFormActivity.EXTRA_TELEFONO, reserva.telefono);
        startActivity(intent);
    }

    private void confirmarCancelacion() {
        new AlertDialog.Builder(this)
                .setTitle(R.string.reserva_cancelar_confirm_title)
                .setMessage(R.string.reserva_cancelar_confirm_msg)
                .setPositiveButton(R.string.confirm, (d, w) -> cancelar())
                .setNegativeButton(R.string.cancel, null)
                .show();
    }

    private void cancelar() {
        setLoading(true);
        RetrofitClient.getApi().deleteReserva(reservaId).enqueue(new Callback<Void>() {
            @Override
            public void onResponse(Call<Void> call, Response<Void> response) {
                setLoading(false);
                if (ApiErrorHelper.handleUnauthorized(ReservaDetalleActivity.this, response)) {
                    return;
                }
                if (response.isSuccessful() || response.code() == 204) {
                    Toast.makeText(ReservaDetalleActivity.this, R.string.reserva_eliminada, Toast.LENGTH_SHORT).show();
                    finish();
                    return;
                }
                if (response.code() == 403) {
                    Toast.makeText(ReservaDetalleActivity.this, R.string.error_forbidden, Toast.LENGTH_LONG).show();
                    return;
                }
                Toast.makeText(ReservaDetalleActivity.this, R.string.error_reserva_generic, Toast.LENGTH_LONG).show();
            }

            @Override
            public void onFailure(Call<Void> call, Throwable t) {
                setLoading(false);
                Toast.makeText(
                        ReservaDetalleActivity.this,
                        ApiErrorHelper.networkMessage(ReservaDetalleActivity.this, t),
                        Toast.LENGTH_LONG
                ).show();
            }
        });
    }

    private void setLoading(boolean loading) {
        progress.setVisibility(loading ? View.VISIBLE : View.GONE);
        btnSala.setEnabled(!loading);
        btnInscribir.setEnabled(!loading);
        btnEditar.setEnabled(!loading);
        btnCancelar.setEnabled(!loading);
    }
}
