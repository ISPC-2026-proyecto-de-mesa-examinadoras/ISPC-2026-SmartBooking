package com.ispc.smartbooking.data.local;

import android.content.Context;
import android.content.SharedPreferences;

public class SessionManager {

    private static final String PREFS = "smartbooking_session";
    private static final String KEY_ACCESS = "access_token";
    private static final String KEY_EMAIL = "user_email";

    private final SharedPreferences prefs;

    public SessionManager(Context context) {
        prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    public void saveAccessToken(String token) {
        prefs.edit().putString(KEY_ACCESS, token).apply();
    }

    public void saveUserEmail(String email) {
        prefs.edit().putString(KEY_EMAIL, email).apply();
    }

    public String getUserEmail() {
        String email = prefs.getString(KEY_EMAIL, "");
        return email == null ? "" : email;
    }

    public String getDisplayName() {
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
