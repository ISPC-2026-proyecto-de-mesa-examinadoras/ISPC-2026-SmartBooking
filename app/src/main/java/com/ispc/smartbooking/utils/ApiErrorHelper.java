package com.ispc.smartbooking.utils;

import android.app.Activity;
import android.content.Intent;
import android.widget.Toast;

import com.ispc.smartbooking.LoginActivity;
import com.ispc.smartbooking.R;
import com.ispc.smartbooking.data.local.SessionManager;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.IOException;
import java.util.Iterator;

import okhttp3.ResponseBody;
import retrofit2.Response;

public final class ApiErrorHelper {

    private ApiErrorHelper() {
    }

    public static boolean handleUnauthorized(Activity activity, Response<?> response) {
        if (response.code() != 401) {
            return false;
        }
        new SessionManager(activity).clear();
        Toast.makeText(activity, R.string.error_session_expired, Toast.LENGTH_LONG).show();
        Intent intent = new Intent(activity, LoginActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        activity.startActivity(intent);
        activity.finish();
        return true;
    }

    public static String messageFrom(Response<?> response) {
        ResponseBody errorBody = response.errorBody();
        if (errorBody == null) {
            return null;
        }
        try {
            String raw = errorBody.string();
            if (raw == null || raw.isEmpty()) {
                return null;
            }
            JSONObject json = new JSONObject(raw);
            if (json.has("detail")) {
                return json.optString("detail", null);
            }
            StringBuilder sb = new StringBuilder();
            Iterator<String> keys = json.keys();
            while (keys.hasNext()) {
                String key = keys.next();
                Object value = json.get(key);
                if (value instanceof JSONArray) {
                    JSONArray arr = (JSONArray) value;
                    for (int i = 0; i < arr.length(); i++) {
                        if (sb.length() > 0) {
                            sb.append('\n');
                        }
                        sb.append(arr.optString(i));
                    }
                } else if (value != null) {
                    if (sb.length() > 0) {
                        sb.append('\n');
                    }
                    sb.append(String.valueOf(value));
                }
            }
            return sb.length() == 0 ? raw : sb.toString();
        } catch (Exception e) {
            return null;
        }
    }

    public static String networkMessage(Activity activity, Throwable t) {
        if (t instanceof IOException) {
            return activity.getString(R.string.error_network);
        }
        return activity.getString(R.string.error_generic);
    }
}
