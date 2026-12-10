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
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;
import com.ispc.smartbooking.data.api.RetrofitClient;
import com.ispc.smartbooking.data.local.SessionManager;
import com.ispc.smartbooking.data.model.Reserva;
import com.ispc.smartbooking.utils.ApiErrorHelper;

import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ReservasActivity extends AppCompatActivity {

    private ProgressBar progress;
    private TextView tvVacio;
    private RecyclerView rv;
    private ReservasAdapter adapter;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_reservas);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle(R.string.reservas_title);
        }

        progress = findViewById(R.id.progressReservas);
        tvVacio = findViewById(R.id.tvReservasVacio);
        rv = findViewById(R.id.rvReservas);
        MaterialButton btnNueva = findViewById(R.id.btnNuevaReserva);

        adapter = new ReservasAdapter(new SessionManager(this).isAdministrador(), new ReservasAdapter.OnReservaClickListener() {
            @Override
            public void onReservaClick(Reserva reserva) {
                Intent intent = new Intent(ReservasActivity.this, ReservaDetalleActivity.class);
                intent.putExtra(ReservaDetalleActivity.EXTRA_RESERVA_ID, reserva.id);
                startActivity(intent);
            }

            @Override
            public void onEliminar(Reserva reserva) {
                confirmarEliminar(reserva);
            }
        });
        rv.setLayoutManager(new LinearLayoutManager(this));
        rv.setAdapter(adapter);

        btnNueva.setOnClickListener(v ->
                startActivity(new Intent(this, ReservaFormActivity.class)));
    }

    @Override
    protected void onResume() {
        super.onResume();
        cargarReservas();
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }

    private void cargarReservas() {
        setLoading(true);
        RetrofitClient.getApi().listReservas().enqueue(new Callback<List<Reserva>>() {
            @Override
            public void onResponse(Call<List<Reserva>> call, Response<List<Reserva>> response) {
                setLoading(false);
                if (ApiErrorHelper.handleUnauthorized(ReservasActivity.this, response)) {
                    return;
                }
                if (response.isSuccessful() && response.body() != null) {
                    List<Reserva> data = response.body();
                    adapter.submit(data);
                    boolean empty = data.isEmpty();
                    tvVacio.setVisibility(empty ? View.VISIBLE : View.GONE);
                    rv.setVisibility(empty ? View.GONE : View.VISIBLE);
                    return;
                }
                if (response.code() == 403) {
                    Toast.makeText(ReservasActivity.this, R.string.error_forbidden, Toast.LENGTH_LONG).show();
                    return;
                }
                String msg = ApiErrorHelper.messageFrom(response);
                Toast.makeText(
                        ReservasActivity.this,
                        msg != null ? msg : getString(R.string.error_reserva_generic),
                        Toast.LENGTH_LONG
                ).show();
            }

            @Override
            public void onFailure(Call<List<Reserva>> call, Throwable t) {
                setLoading(false);
                Toast.makeText(
                        ReservasActivity.this,
                        ApiErrorHelper.networkMessage(ReservasActivity.this, t),
                        Toast.LENGTH_LONG
                ).show();
            }
        });
    }

    private void confirmarEliminar(Reserva reserva) {
        new AlertDialog.Builder(this)
                .setTitle(R.string.reserva_cancelar_confirm_title)
                .setMessage(R.string.reserva_cancelar_confirm_msg)
                .setPositiveButton(R.string.reserva_cancelar, (d, w) -> eliminar(reserva))
                .setNegativeButton(R.string.cancel, null)
                .show();
    }

    private void eliminar(Reserva reserva) {
        setLoading(true);
        RetrofitClient.getApi().deleteReserva(reserva.id).enqueue(new Callback<Void>() {
            @Override
            public void onResponse(Call<Void> call, Response<Void> response) {
                setLoading(false);
                if (ApiErrorHelper.handleUnauthorized(ReservasActivity.this, response)) {
                    return;
                }
                if (response.isSuccessful() || response.code() == 204) {
                    Toast.makeText(ReservasActivity.this, R.string.reserva_eliminada, Toast.LENGTH_SHORT).show();
                    cargarReservas();
                    return;
                }
                if (response.code() == 403) {
                    Toast.makeText(ReservasActivity.this, R.string.error_forbidden, Toast.LENGTH_LONG).show();
                    return;
                }
                String msg = ApiErrorHelper.messageFrom(response);
                Toast.makeText(
                        ReservasActivity.this,
                        msg != null ? msg : getString(R.string.error_reserva_generic),
                        Toast.LENGTH_LONG
                ).show();
            }

            @Override
            public void onFailure(Call<Void> call, Throwable t) {
                setLoading(false);
                Toast.makeText(
                        ReservasActivity.this,
                        ApiErrorHelper.networkMessage(ReservasActivity.this, t),
                        Toast.LENGTH_LONG
                ).show();
            }
        });
    }

    private void setLoading(boolean loading) {
        progress.setVisibility(loading ? View.VISIBLE : View.GONE);
    }
}
