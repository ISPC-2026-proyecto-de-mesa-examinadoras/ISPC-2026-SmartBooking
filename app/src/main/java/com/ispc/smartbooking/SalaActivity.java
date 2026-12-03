package com.ispc.smartbooking;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.ispc.smartbooking.data.local.SessionManager;

public class SalaActivity extends AppCompatActivity {

    private static final String PREFS = "sala_norte_notas";

    private EditText etNotas;
    private String claveNotas;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_sala);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle(R.string.sala_title);
        }

        claveNotas = claveDeUsuario();
        etNotas = findViewById(R.id.etNotasSala);
        etNotas.setText(prefs().getString(claveNotas, ""));
        findViewById(R.id.btnGuardarNotas).setOnClickListener(v -> {
            guardar();
            Toast.makeText(this, R.string.sala_notas_guardadas, Toast.LENGTH_SHORT).show();
        });
    }

    @Override
    protected void onPause() {
        super.onPause();
        guardar();
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }

    private void guardar() {
        if (etNotas == null) {
            return;
        }
        String texto = etNotas.getText() == null ? "" : etNotas.getText().toString();
        prefs().edit().putString(claveNotas, texto).apply();
    }

    private SharedPreferences prefs() {
        return getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    private String claveDeUsuario() {
        String email = new SessionManager(this).getUserEmail();
        if (email == null || email.isEmpty()) {
            return "notas";
        }
        return "notas_" + email;
    }
}
