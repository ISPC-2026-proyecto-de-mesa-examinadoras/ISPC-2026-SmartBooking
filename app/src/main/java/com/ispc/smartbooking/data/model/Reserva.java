package com.ispc.smartbooking.data.model;

import com.google.gson.annotations.SerializedName;

import java.io.Serializable;

public class Reserva implements Serializable {

    public int id;
    public Integer usuario;

    @SerializedName("usuario_email")
    public String usuarioEmail;

    @SerializedName("usuario_nombre")
    public String usuarioNombre;

    @SerializedName("usuario_rol")
    public String usuarioRol;

    public Integer sala;

    @SerializedName("sala_nombre")
    public String salaNombre;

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
    public int cupo;
    public int inscriptos;
    public boolean inscripto;

    @SerializedName("es_organizador")
    public boolean esOrganizador;
}
