package com.ispc.smartbooking.data.model;

import com.google.gson.annotations.SerializedName;

public class PerfilUpdate {

    public String nombre;
    public String informacion;
    public String email;
    public String password;

    @SerializedName("password_actual")
    public String passwordActual;

    public PerfilUpdate(String nombre, String informacion, String email, String password, String passwordActual) {
        this.nombre = nombre;
        this.informacion = informacion;
        this.email = email;
        this.password = password == null || password.isEmpty() ? null : password;
        this.passwordActual = passwordActual == null || passwordActual.isEmpty() ? null : passwordActual;
    }
}
