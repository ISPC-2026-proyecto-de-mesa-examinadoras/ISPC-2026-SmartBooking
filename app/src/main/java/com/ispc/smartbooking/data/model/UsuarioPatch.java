package com.ispc.smartbooking.data.model;

import com.google.gson.annotations.SerializedName;

public class UsuarioPatch {

    public Boolean activo;

    @SerializedName("nombre_rol")
    public String nombreRol;
}
