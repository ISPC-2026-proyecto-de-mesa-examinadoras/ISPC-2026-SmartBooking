package com.ispc.smartbooking.data.model;

import com.google.gson.annotations.SerializedName;

public class UsuarioPatch {

    public String nombre;
    public String email;
    public String informacion;
    public String password;
    public Boolean activo;

    @SerializedName("nombre_rol")
    public String nombreRol;
}
