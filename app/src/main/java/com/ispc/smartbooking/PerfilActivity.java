package com.ispc.smartbooking;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.ispc.smartbooking.data.api.RetrofitClient;
import com.ispc.smartbooking.data.local.SessionManager;
import com.ispc.smartbooking.data.model.Perfil;
import com.ispc.smartbooking.data.model.PerfilUpdate;
import com.ispc.smartbooking.utils.ApiErrorHelper;
import com.ispc.smartbooking.utils.PasswordValidator;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class PerfilActivity extends AppCompatActivity {

    private SessionManager session;
    private TextView tvNombre;
    private TextView tvEmail;
    private TextView tvInformacion;
    private TextView tvRol;
    private MaterialButton btnEditar;

    private String nombreActual = "";
    private String emailActual = "";
    private String informacionActual = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setTheme(R.style.Theme_SmartBooking_Auth);
        setContentView(R.layout.activity_perfil);

        session = new SessionManager(this);
        tvNombre = findViewById(R.id.tvNombrePerfil);
        tvEmail = findViewById(R.id.tvEmailPerfil);
        tvInformacion = findViewById(R.id.tvInformacionPerfil);
        tvRol = findViewById(R.id.tvRolPerfil);
        btnEditar = findViewById(R.id.btnEditarPerfil);

        mostrar(
                session.getNombre(),
                session.getUserEmail(),
                session.getInformacion(),
                session.getRol()
        );

        btnEditar.setOnClickListener(v -> abrirEditor());

        MaterialButton btnCerrarSesion = findViewById(R.id.btnCerrarSesion);
        btnCerrarSesion.setOnClickListener(v -> {
            session.clear();
            Intent intent = new Intent(this, LoginActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
        });

        cargar();
    }

    private void cargar() {
        RetrofitClient.getApi().getPerfil().enqueue(new Callback<Perfil>() {
            @Override
            public void onResponse(Call<Perfil> call, Response<Perfil> response) {
                if (!response.isSuccessful() || response.body() == null) {
                    return;
                }
                aplicar(response.body());
            }

            @Override
            public void onFailure(Call<Perfil> call, Throwable t) {
                Toast.makeText(PerfilActivity.this, R.string.error_network, Toast.LENGTH_LONG).show();
            }
        });
    }

    private void abrirEditor() {
        View form = getLayoutInflater().inflate(R.layout.dialog_perfil, null);
        TextInputEditText etNombre = form.findViewById(R.id.etNombrePerfil);
        TextInputEditText etEmail = form.findViewById(R.id.etEmailPerfil);
        TextInputEditText etInformacion = form.findViewById(R.id.etInformacionPerfil);
        TextInputEditText etActual = form.findViewById(R.id.etPasswordActual);
        TextInputEditText etNueva = form.findViewById(R.id.etPasswordNueva);
        TextInputEditText etConfirm = form.findViewById(R.id.etPasswordConfirm);
        etNombre.setText(nombreActual);
        etEmail.setText(emailActual);
        etInformacion.setText(informacionActual);

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle(R.string.profile_edit)
                .setView(form)
                .setPositiveButton(R.string.usuarios_guardar, null)
                .setNegativeButton(R.string.cancel, null)
                .create();
        dialog.setOnShowListener(d -> dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
            String nombre = textOf(etNombre);
            String email = textOf(etEmail);
            String informacion = textOf(etInformacion);
            String actual = rawOf(etActual);
            String nueva = rawOf(etNueva);
            String confirm = rawOf(etConfirm);
            etNombre.setError(null);
            etEmail.setError(null);
            etActual.setError(null);
            etNueva.setError(null);
            etConfirm.setError(null);
            if (nombre.isEmpty()) {
                etNombre.setError(getString(R.string.error_name_required));
                return;
            }
            if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                etEmail.setError(getString(R.string.error_email_invalid));
                return;
            }
            boolean cambiaClave = !nueva.isEmpty() || !confirm.isEmpty();
            boolean cambiaCorreo = !email.equalsIgnoreCase(emailActual);
            if (cambiaClave) {
                if (!PasswordValidator.isStrong(nueva)) {
                    etNueva.setError(getString(R.string.error_password_policy));
                    return;
                }
                if (!nueva.equals(confirm)) {
                    etConfirm.setError(getString(R.string.error_password_mismatch));
                    return;
                }
            }
            if ((cambiaClave || cambiaCorreo) && actual.isEmpty()) {
                etActual.setError(getString(R.string.error_password_required));
                return;
            }
            dialog.dismiss();
            guardar(nombre, informacion, email, cambiaClave ? nueva : "", actual);
        }));
        dialog.show();
    }

    private void guardar(String nombre, String informacion, String email, String password, String passwordActual) {
        btnEditar.setEnabled(false);
        RetrofitClient.getApi()
                .updatePerfil(new PerfilUpdate(nombre, informacion, email, password, passwordActual))
                .enqueue(new Callback<Perfil>() {
                    @Override
                    public void onResponse(Call<Perfil> call, Response<Perfil> response) {
                        btnEditar.setEnabled(true);
                        if (ApiErrorHelper.handleUnauthorized(PerfilActivity.this, response)) {
                            return;
                        }
                        if (response.isSuccessful() && response.body() != null) {
                            aplicar(response.body());
                            Toast.makeText(PerfilActivity.this, R.string.profile_saved, Toast.LENGTH_SHORT).show();
                            return;
                        }
                        String mensaje = ApiErrorHelper.messageFrom(response);
                        Toast.makeText(
                                PerfilActivity.this,
                                mensaje == null ? getString(R.string.error_generic) : mensaje,
                                Toast.LENGTH_LONG
                        ).show();
                    }

                    @Override
                    public void onFailure(Call<Perfil> call, Throwable t) {
                        btnEditar.setEnabled(true);
                        Toast.makeText(PerfilActivity.this, R.string.error_network, Toast.LENGTH_LONG).show();
                    }
                });
    }

    private void aplicar(Perfil perfil) {
        String rol = perfil.rol == null || perfil.rol.nombreRol == null ? "" : perfil.rol.nombreRol;
        session.savePerfil(perfil.nombre, perfil.email, rol, perfil.informacion);
        mostrar(perfil.nombre, perfil.email, perfil.informacion, rol);
    }

    private void mostrar(String nombre, String email, String informacion, String rol) {
        nombreActual = nombre == null ? "" : nombre;
        emailActual = email == null ? "" : email;
        informacionActual = informacion == null ? "" : informacion;
        tvNombre.setText(nombreActual.isEmpty()
                ? getString(R.string.profile_name_placeholder)
                : nombreActual);
        String correo = email == null ? "" : email;
        tvEmail.setText(correo.isEmpty() ? getString(R.string.profile_email_placeholder) : correo);
        tvInformacion.setText(informacionActual.isEmpty()
                ? getString(R.string.profile_info_empty)
                : informacionActual);
        tvRol.setText(rol == null || rol.isEmpty() ? getString(R.string.profile_role_client) : rol);
    }

    private static String textOf(TextInputEditText field) {
        return field.getText() == null ? "" : field.getText().toString().trim();
    }

    private static String rawOf(TextInputEditText field) {
        return field.getText() == null ? "" : field.getText().toString();
    }
}
