package com.ispc.smartbooking.data.local;

import android.content.Context;
import android.content.SharedPreferences;

public class SessionManager {

    private static final String PREFS = "smartbooking_session";
    private static final String KEY_ACCESS = "access_token";
    private static final String KEY_REFRESH = "refresh_token";
    private static final String KEY_EMAIL = "user_email";
    private static final String KEY_NOMBRE = "user_nombre";
    private static final String KEY_INFO = "user_informacion";
    private static final String KEY_ROL = "user_rol";

    private final SharedPreferences prefs;

    public SessionManager(Context context) {
        prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    public void saveTokens(String access, String refresh) {
        prefs.edit()
                .putString(KEY_ACCESS, access)
                .putString(KEY_REFRESH, refresh == null ? "" : refresh)
                .commit();
    }

    public void saveAccessToken(String token) {
        prefs.edit().putString(KEY_ACCESS, token).commit();
    }

    public void saveUserEmail(String email) {
        prefs.edit().putString(KEY_EMAIL, email).apply();
    }

    public void savePerfil(String nombre, String email, String nombreRol, String informacion) {
        prefs.edit()
                .putString(KEY_NOMBRE, nombre == null ? "" : nombre)
                .putString(KEY_EMAIL, email == null ? "" : email)
                .putString(KEY_ROL, nombreRol == null ? "" : nombreRol)
                .putString(KEY_INFO, informacion == null ? "" : informacion)
                .apply();
    }

    public String getInformacion() {
        String info = prefs.getString(KEY_INFO, "");
        return info == null ? "" : info;
    }

    public String getNombre() {
        String nombre = prefs.getString(KEY_NOMBRE, "");
        return nombre == null ? "" : nombre;
    }

    public String getRol() {
        String rol = prefs.getString(KEY_ROL, "");
        return rol == null ? "" : rol;
    }

    public boolean isAdministrador() {
        return "Administrador".equals(getRol());
    }

    public String getRefreshToken() {
        String refresh = prefs.getString(KEY_REFRESH, null);
        return refresh == null || refresh.isEmpty() ? null : refresh;
    }

    public boolean isLoggedIn() {
        String token = getAccessToken();
        return token != null && !token.isEmpty();
    }

    public String getUserEmail() {
        String email = prefs.getString(KEY_EMAIL, "");
        return email == null ? "" : email;
    }

    public String getDisplayName() {
        String nombre = getNombre();
        if (!nombre.isEmpty()) {
            return nombre;
        }
        String email = getUserEmail();
        if (email.isEmpty()) {
            return "";
        }
        int at = email.indexOf('@');
        String local = at > 0 ? email.substring(0, at) : email;
        if (local.isEmpty()) {
            return "";
        }
        return Character.toUpperCase(local.charAt(0)) + local.substring(1);
    }

    public String getAccessToken() {
        return prefs.getString(KEY_ACCESS, null);
    }

    public void clear() {
        prefs.edit().clear().apply();
    }
}
