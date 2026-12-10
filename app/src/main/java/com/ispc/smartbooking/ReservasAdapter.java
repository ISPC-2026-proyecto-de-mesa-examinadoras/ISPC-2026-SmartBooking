package com.ispc.smartbooking;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;
import com.ispc.smartbooking.data.model.Reserva;

import java.util.ArrayList;
import java.util.List;

public class ReservasAdapter extends RecyclerView.Adapter<ReservasAdapter.VH> {

    public interface OnReservaClickListener {
        void onReservaClick(Reserva reserva);

        void onEliminar(Reserva reserva);
    }

    private final List<Reserva> items = new ArrayList<>();
    private final OnReservaClickListener listener;
    private final boolean mostrarDueno;

    public ReservasAdapter(boolean mostrarDueno, OnReservaClickListener listener) {
        this.mostrarDueno = mostrarDueno;
        this.listener = listener;
    }

    public void submit(List<Reserva> data) {
        items.clear();
        if (data != null) {
            items.addAll(data);
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_reserva, parent, false);
        return new VH(view);
    }

    @Override
    public void onBindViewHolder(@NonNull VH holder, int position) {
        Reserva r = items.get(position);
        String titulo = r.titulo == null || r.titulo.isEmpty() ? "Reunión" : r.titulo;
        holder.tvFecha.setText(titulo);
        holder.tvHorario.setText(
                "Día " + (r.fecha == null ? "" : r.fecha) + " · "
                        + formatHora(r.horaInicio) + " - " + formatHora(r.horaFin)
        );
        holder.tvSala.setText(r.salaNombre == null ? "" : r.salaNombre);
        String dueno;
        String rol = "";
        if (mostrarDueno) {
            dueno = r.usuarioEmail == null ? "" : r.usuarioEmail;
            rol = r.usuarioRol == null ? "" : r.usuarioRol;
        } else {
            String nombre = r.nombreContacto == null ? "" : r.nombreContacto;
            String telefono = r.telefono == null ? "" : r.telefono;
            dueno = telefono.isEmpty() ? nombre : nombre + " · " + telefono;
        }
        holder.tvDueno.setVisibility(dueno.isEmpty() ? View.GONE : View.VISIBLE);
        holder.tvDueno.setText(dueno);
        holder.tvRol.setVisibility(rol.isEmpty() ? View.GONE : View.VISIBLE);
        holder.tvRol.setText(rol);
        int cupo = r.cupo > 0 ? r.cupo : 4;
        String lugares = r.inscriptos + "/" + cupo + (r.inscripto ? " · Inscripto" : "");
        holder.tvMotivo.setText(lugares);
        boolean puedeEliminar = mostrarDueno || r.esOrganizador;
        holder.btnEliminar.setVisibility(puedeEliminar ? View.VISIBLE : View.GONE);
        holder.btnEliminar.setOnClickListener(v -> listener.onEliminar(r));
        holder.itemView.setOnClickListener(v -> listener.onReservaClick(r));
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static String formatHora(String hora) {
        if (hora == null) {
            return "";
        }
        return hora.length() >= 5 ? hora.substring(0, 5) : hora;
    }

    static class VH extends RecyclerView.ViewHolder {
        final TextView tvFecha;
        final TextView tvHorario;
        final TextView tvSala;
        final TextView tvDueno;
        final TextView tvRol;
        final TextView tvMotivo;
        final MaterialButton btnEliminar;

        VH(@NonNull View itemView) {
            super(itemView);
            tvFecha = itemView.findViewById(R.id.tvItemFecha);
            tvHorario = itemView.findViewById(R.id.tvItemHorario);
            tvSala = itemView.findViewById(R.id.tvItemSala);
            tvDueno = itemView.findViewById(R.id.tvItemDueno);
            tvRol = itemView.findViewById(R.id.tvItemRol);
            tvMotivo = itemView.findViewById(R.id.tvItemMotivo);
            btnEliminar = itemView.findViewById(R.id.btnEliminarReserva);
        }
    }
}
