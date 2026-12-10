package com.ispc.smartbooking;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.ispc.smartbooking.data.local.SessionManager;

public class HomeActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setTheme(R.style.Theme_SmartBooking_Splash);
        setContentView(R.layout.activity_home);

        SessionManager session = new SessionManager(this);
        if (!session.isLoggedIn()) {
            startActivity(new Intent(this, LoginActivity.class));
            finish();
            return;
        }

        findViewById(R.id.btnIrReservas).setOnClickListener(v ->
                startActivity(new Intent(this, ReservasActivity.class)));
        findViewById(R.id.btnIrPerfil).setOnClickListener(v ->
                startActivity(new Intent(this, PerfilActivity.class)));
        findViewById(R.id.btnIrSala).setOnClickListener(v ->
                startActivity(new Intent(this, SalaActivity.class)));
        findViewById(R.id.btnIrContacto).setOnClickListener(v ->
                startActivity(new Intent(this, ContactoActivity.class)));

        MaterialButton btnUsuarios = findViewById(R.id.btnIrUsuarios);
        if (session.isAdministrador()) {
            btnUsuarios.setVisibility(View.VISIBLE);
            btnUsuarios.setOnClickListener(v ->
                    startActivity(new Intent(this, UsuariosActivity.class)));
        }
    }
}
