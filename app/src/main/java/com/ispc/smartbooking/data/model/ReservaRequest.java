package com.ispc.smartbooking.data.model;

import com.google.gson.annotations.SerializedName;

public class ReservaRequest {

    public String fecha;

    @SerializedName("hora_inicio")
    public String horaInicio;

    @SerializedName("hora_fin")
    public String horaFin;

    public String motivo;
    public String titulo;

    @SerializedName("nombre_contacto")
    public String nombreContacto;

    public String telefono;

    public ReservaRequest(
            String fecha,
            String horaInicio,
            String horaFin,
            String motivo,
            String titulo,
            String nombreContacto,
            String telefono
    ) {
        this.fecha = fecha;
        this.horaInicio = horaInicio;
        this.horaFin = horaFin;
        this.motivo = motivo == null ? "" : motivo;
        this.titulo = titulo;
        this.nombreContacto = nombreContacto;
        this.telefono = telefono;
    }
}
