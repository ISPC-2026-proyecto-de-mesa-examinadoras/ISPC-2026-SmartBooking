package com.ispc.smartbooking;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.switchmaterial.SwitchMaterial;
import com.ispc.smartbooking.data.api.RetrofitClient;
import com.ispc.smartbooking.data.local.SessionManager;
import com.ispc.smartbooking.data.model.UsuarioAdmin;
import com.ispc.smartbooking.data.model.UsuarioPatch;
import com.ispc.smartbooking.utils.ApiErrorHelper;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class UsuariosActivity extends AppCompatActivity {

    private ProgressBar progress;
    private final List<UsuarioAdmin> items = new ArrayList<>();
    private RecyclerView.Adapter<?> adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (!new SessionManager(this).isAdministrador()) {
            finish();
            return;
        }
        setContentView(R.layout.activity_usuarios);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle(R.string.usuarios_title);
        }
        progress = findViewById(R.id.progressUsuarios);
        RecyclerView rv = findViewById(R.id.rvUsuarios);
        rv.setLayoutManager(new LinearLayoutManager(this));
        adapter = new Adapter();
        rv.setAdapter(adapter);
        cargar();
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }

    private void cargar() {
        progress.setVisibility(View.VISIBLE);
        RetrofitClient.getApi().listUsuarios().enqueue(new Callback<List<UsuarioAdmin>>() {
            @Override
            public void onResponse(Call<List<UsuarioAdmin>> call, Response<List<UsuarioAdmin>> response) {
                progress.setVisibility(View.GONE);
                if (ApiErrorHelper.handleUnauthorized(UsuariosActivity.this, response)) {
                    return;
                }
                if (response.code() == 403) {
                    Toast.makeText(UsuariosActivity.this, R.string.error_forbidden, Toast.LENGTH_LONG).show();
                    finish();
                    return;
                }
                if (response.isSuccessful() && response.body() != null) {
                    items.clear();
                    items.addAll(response.body());
                    adapter.notifyDataSetChanged();
                }
            }

            @Override
            public void onFailure(Call<List<UsuarioAdmin>> call, Throwable t) {
                progress.setVisibility(View.GONE);
                Toast.makeText(UsuariosActivity.this, R.string.error_network, Toast.LENGTH_LONG).show();
            }
        });
    }

    private void editar(UsuarioAdmin usuario) {
        View form = getLayoutInflater().inflate(R.layout.dialog_usuario, null);
        SwitchMaterial switchActivo = form.findViewById(R.id.switchActivo);
        switchActivo.setChecked(usuario.activo);
        boolean esAdmin = usuario.rol != null && "Administrador".equals(usuario.rol.nombreRol);
        form.<android.widget.RadioButton>findViewById(esAdmin ? R.id.rbAdmin : R.id.rbUsuario).setChecked(true);
        MaterialButton btnEliminar = form.findViewById(R.id.btnEliminarUsuario);
        String miEmail = new SessionManager(this).getUserEmail();
        boolean esYo = usuario.email != null && usuario.email.equalsIgnoreCase(miEmail);
        btnEliminar.setVisibility(esYo ? View.GONE : View.VISIBLE);
        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle(usuario.email)
                .setView(form)
                .setPositiveButton(R.string.usuarios_guardar, (d, w) -> {
                    boolean admin = form.<android.widget.RadioButton>findViewById(R.id.rbAdmin).isChecked();
                    guardar(usuario, switchActivo.isChecked(), admin ? "Administrador" : "Usuario");
                })
                .setNegativeButton(R.string.cancel, null)
                .create();
        btnEliminar.setOnClickListener(v -> {
            dialog.dismiss();
            confirmarEliminar(usuario);
        });
        dialog.show();
    }

    private void confirmarEliminar(UsuarioAdmin usuario) {
        new AlertDialog.Builder(this)
                .setTitle(R.string.usuarios_eliminar_title)
                .setMessage(getString(R.string.usuarios_eliminar_msg, usuario.email))
                .setPositiveButton(R.string.usuarios_eliminar, (d, w) -> eliminar(usuario))
                .setNegativeButton(R.string.cancel, null)
                .show();
    }

    private void eliminar(UsuarioAdmin usuario) {
        progress.setVisibility(View.VISIBLE);
        RetrofitClient.getApi().deleteUsuario(usuario.id).enqueue(new Callback<Void>() {
            @Override
            public void onResponse(Call<Void> call, Response<Void> response) {
                progress.setVisibility(View.GONE);
                if (ApiErrorHelper.handleUnauthorized(UsuariosActivity.this, response)) {
                    return;
                }
                if (response.isSuccessful()) {
                    Toast.makeText(UsuariosActivity.this, R.string.usuarios_eliminado, Toast.LENGTH_SHORT).show();
                    cargar();
                    return;
                }
                String msg = ApiErrorHelper.messageFrom(response);
                Toast.makeText(
                        UsuariosActivity.this,
                        msg != null ? msg : getString(R.string.error_generic),
                        Toast.LENGTH_LONG
                ).show();
            }

            @Override
            public void onFailure(Call<Void> call, Throwable t) {
                progress.setVisibility(View.GONE);
                Toast.makeText(UsuariosActivity.this, R.string.error_network, Toast.LENGTH_LONG).show();
            }
        });
    }

    private void guardar(UsuarioAdmin usuario, boolean activoFlag, String rol) {
        UsuarioPatch patch = new UsuarioPatch();
        patch.activo = activoFlag;
        patch.nombreRol = rol;
        RetrofitClient.getApi().patchUsuario(usuario.id, patch).enqueue(new Callback<UsuarioAdmin>() {
            @Override
            public void onResponse(Call<UsuarioAdmin> call, Response<UsuarioAdmin> response) {
                if (response.isSuccessful()) {
                    Toast.makeText(UsuariosActivity.this, R.string.usuarios_actualizado, Toast.LENGTH_SHORT).show();
                    cargar();
                    return;
                }
                String msg = ApiErrorHelper.messageFrom(response);
                Toast.makeText(
                        UsuariosActivity.this,
                        msg != null ? msg : getString(R.string.error_generic),
                        Toast.LENGTH_LONG
                ).show();
            }

            @Override
            public void onFailure(Call<UsuarioAdmin> call, Throwable t) {
                Toast.makeText(UsuariosActivity.this, R.string.error_network, Toast.LENGTH_LONG).show();
            }
        });
    }

    private class Adapter extends RecyclerView.Adapter<Adapter.VH> {
        @NonNull
        @Override
        public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_usuario, parent, false);
            return new VH(view);
        }

        @Override
        public void onBindViewHolder(@NonNull VH holder, int position) {
            UsuarioAdmin u = items.get(position);
            holder.nombre.setText(u.nombre);
            holder.email.setText(u.email);
            String rol = u.rol == null ? "" : u.rol.nombreRol;
            String estado = u.activo ? getString(R.string.usuarios_activo) : getString(R.string.usuarios_inactivo);
            holder.rol.setText(rol + " · " + estado);
            holder.itemView.setOnClickListener(v -> editar(u));
        }

        @Override
        public int getItemCount() {
            return items.size();
        }

        class VH extends RecyclerView.ViewHolder {
            final TextView nombre;
            final TextView email;
            final TextView rol;

            VH(@NonNull View itemView) {
                super(itemView);
                nombre = itemView.findViewById(R.id.tvUsuarioNombre);
                email = itemView.findViewById(R.id.tvUsuarioEmail);
                rol = itemView.findViewById(R.id.tvUsuarioRol);
            }
        }
    }
}
