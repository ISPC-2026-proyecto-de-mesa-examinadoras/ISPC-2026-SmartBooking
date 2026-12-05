package com.ispc.smartbooking;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.ispc.smartbooking.data.local.SessionManager;

public class PerfilActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setTheme(R.style.Theme_SmartBooking_Auth);
        setContentView(R.layout.activity_perfil);

        SessionManager session = new SessionManager(this);

        TextView tvNombre = findViewById(R.id.tvNombrePerfil);
        TextView tvEmail = findViewById(R.id.tvEmailPerfil);

        String email = session.getUserEmail();
        String nombre = session.getDisplayName();
        tvNombre.setText(nombre.isEmpty() ? getString(R.string.profile_name_placeholder) : nombre);
        tvEmail.setText(email.isEmpty() ? getString(R.string.profile_email_placeholder) : email);

        MaterialButton btnCerrarSesion = findViewById(R.id.btnCerrarSesion);
        btnCerrarSesion.setOnClickListener(v -> {
            session.clear();
            Intent intent = new Intent(this, LoginActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
        });
    }
}