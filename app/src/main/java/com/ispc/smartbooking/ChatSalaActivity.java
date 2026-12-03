package com.ispc.smartbooking;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.widget.EditText;
import com.ispc.smartbooking.data.api.RetrofitClient;
import com.ispc.smartbooking.data.model.MensajeRequest;
import com.ispc.smartbooking.data.model.MensajeSala;
import com.ispc.smartbooking.data.model.SalaTexto;
import com.ispc.smartbooking.utils.ApiErrorHelper;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ChatSalaActivity extends AppCompatActivity {

    public static final String EXTRA_RESERVA_ID = "reserva_id";

    private TextView tvTitulo;
    private TextView tvPresentes;
    private TextView tvVacio;
    private EditText etMensaje;
    private final List<MensajeSala> items = new ArrayList<>();
    private RecyclerView.Adapter<?> adapter;
    private int reservaId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        reservaId = getIntent().getIntExtra(EXTRA_RESERVA_ID, -1);
        if (reservaId <= 0) {
            finish();
            return;
        }
        setContentView(R.layout.activity_chat_sala);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle(R.string.reserva_sala_texto);
        }
        tvTitulo = findViewById(R.id.tvTituloSala);
        tvPresentes = findViewById(R.id.tvPresentes);
        tvVacio = findViewById(R.id.tvChatVacio);
        etMensaje = findViewById(R.id.etMensaje);
        RecyclerView rv = findViewById(R.id.rvMensajes);
        rv.setLayoutManager(new LinearLayoutManager(this));
        adapter = new Adapter();
        rv.setAdapter(adapter);
        findViewById(R.id.btnEnviarMensaje).setOnClickListener(v -> enviar());
        cargar();
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }

    private void cargar() {
        RetrofitClient.getApi().getMensajes(reservaId).enqueue(new Callback<SalaTexto>() {
            @Override
            public void onResponse(Call<SalaTexto> call, Response<SalaTexto> response) {
                if (ApiErrorHelper.handleUnauthorized(ChatSalaActivity.this, response)) {
                    return;
                }
                if (response.code() == 403) {
                    Toast.makeText(ChatSalaActivity.this, R.string.error_forbidden, Toast.LENGTH_LONG).show();
                    finish();
                    return;
                }
                if (response.isSuccessful() && response.body() != null) {
                    mostrar(response.body());
                }
            }

            @Override
            public void onFailure(Call<SalaTexto> call, Throwable t) {
                Toast.makeText(ChatSalaActivity.this, R.string.error_network, Toast.LENGTH_LONG).show();
            }
        });
    }

    private void mostrar(SalaTexto sala) {
        tvTitulo.setText(sala.titulo == null ? "" : sala.titulo);
        StringBuilder nombres = new StringBuilder();
        if (sala.presentes != null) {
            for (int i = 0; i < sala.presentes.size(); i++) {
                if (i > 0) {
                    nombres.append(", ");
                }
                nombres.append(sala.presentes.get(i));
            }
        }
        String presentes = nombres.toString();
        tvPresentes.setText("Presentes: " + presentes);
        items.clear();
        if (sala.mensajes != null) {
            items.addAll(sala.mensajes);
        }
        adapter.notifyDataSetChanged();
        tvVacio.setVisibility(items.isEmpty() ? View.VISIBLE : View.GONE);
    }

    private void enviar() {
        String texto = etMensaje.getText() == null ? "" : etMensaje.getText().toString().trim();
        if (texto.isEmpty()) {
            return;
        }
        RetrofitClient.getApi().enviarMensaje(reservaId, new MensajeRequest(texto)).enqueue(new Callback<SalaTexto>() {
            @Override
            public void onResponse(Call<SalaTexto> call, Response<SalaTexto> response) {
                if (ApiErrorHelper.handleUnauthorized(ChatSalaActivity.this, response)) {
                    return;
                }
                if (response.isSuccessful() && response.body() != null) {
                    etMensaje.setText("");
                    mostrar(response.body());
                    return;
                }
                String msg = ApiErrorHelper.messageFrom(response);
                Toast.makeText(
                        ChatSalaActivity.this,
                        msg != null ? msg : getString(R.string.error_forbidden),
                        Toast.LENGTH_LONG
                ).show();
            }

            @Override
            public void onFailure(Call<SalaTexto> call, Throwable t) {
                Toast.makeText(ChatSalaActivity.this, R.string.error_network, Toast.LENGTH_LONG).show();
            }
        });
    }

    private class Adapter extends RecyclerView.Adapter<Adapter.VH> {
        @NonNull
        @Override
        public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_mensaje, parent, false);
            return new VH(view);
        }

        @Override
        public void onBindViewHolder(@NonNull VH holder, int position) {
            MensajeSala mensaje = items.get(position);
            holder.autor.setText(mensaje.autor == null ? "" : mensaje.autor);
            holder.texto.setText(mensaje.texto == null ? "" : mensaje.texto);
        }

        @Override
        public int getItemCount() {
            return items.size();
        }

        class VH extends RecyclerView.ViewHolder {
            final TextView autor;
            final TextView texto;

            VH(@NonNull View itemView) {
                super(itemView);
                autor = itemView.findViewById(R.id.tvMensajeAutor);
                texto = itemView.findViewById(R.id.tvMensajeTexto);
            }
        }
    }
}
