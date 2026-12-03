package com.ispc.smartbooking;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public class ContactoActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_contacto);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle(R.string.contacto_title);
        }

        String email = getString(R.string.contacto_email);
        String telefono = getString(R.string.contacto_telefono);
        String direccion = getString(R.string.contacto_direccion);

        ((TextView) findViewById(R.id.tvContactoEmail)).setText(email);
        ((TextView) findViewById(R.id.tvContactoTelefono)).setText(telefono);
        ((TextView) findViewById(R.id.tvContactoDireccion)).setText(direccion);

        findViewById(R.id.btnEnviarMail).setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:" + email));
            startActivity(Intent.createChooser(intent, getString(R.string.contacto_enviar_mail)));
        });
        findViewById(R.id.btnLlamar).setOnClickListener(v ->
                startActivity(new Intent(Intent.ACTION_DIAL, Uri.parse("tel:" + telefono))));
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}
