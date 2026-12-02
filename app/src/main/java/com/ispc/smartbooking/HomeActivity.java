package com.ispc.smartbooking;

import android.content.Intent;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;

public class HomeActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setTheme(R.style.Theme_SmartBooking_Splash);
        setContentView(R.layout.activity_home);

        MaterialButton btnIrPerfil = findViewById(R.id.btnIrPerfil);
        btnIrPerfil.setOnClickListener(v ->
                startActivity(new Intent(this, PerfilActivity.class)));
    }
}
