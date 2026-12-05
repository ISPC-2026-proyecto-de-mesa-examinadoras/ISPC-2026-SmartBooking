package com.ispc.smartbooking.data.api;

import androidx.annotation.Nullable;

import com.ispc.smartbooking.BuildConfig;
import com.ispc.smartbooking.data.local.SessionManager;

import org.json.JSONObject;

import okhttp3.Authenticator;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;
import okhttp3.Route;

public class TokenAuthenticator implements Authenticator {

    private static final MediaType JSON = MediaType.parse("application/json; charset=utf-8");

    private final SessionManager session;
    private final OkHttpClient refreshClient = new OkHttpClient();

    public TokenAuthenticator(SessionManager session) {
        this.session = session;
    }

    @Nullable
    @Override
    public Request authenticate(@Nullable Route route, Response response) {
        if (AuthInterceptor.esPublica(response.request()) || yaReintento(response)) {
            return null;
        }
        String refresh = session.getRefreshToken();
        if (refresh == null) {
            session.clear();
            return null;
        }
        String access = pedirAccess(refresh);
        if (access == null || access.isEmpty()) {
            session.clear();
            return null;
        }
        session.saveAccessToken(access);
        return response.request().newBuilder()
                .header("Authorization", "Bearer " + access)
                .build();
    }

    private String pedirAccess(String refresh) {
        String url = BuildConfig.API_BASE_URL + "api/auth/refresh/";
        RequestBody body = RequestBody.create(JSON, "{\"refresh\":\"" + refresh + "\"}");
        Request request = new Request.Builder().url(url).post(body).build();
        try (Response response = refreshClient.newCall(request).execute()) {
            if (!response.isSuccessful() || response.body() == null) {
                return null;
            }
            JSONObject json = new JSONObject(response.body().string());
            return json.optString("access", null);
        } catch (Exception e) {
            return null;
        }
    }

    private static boolean yaReintento(Response response) {
        int count = 1;
        Response prior = response.priorResponse();
        while (prior != null) {
            count++;
            prior = prior.priorResponse();
        }
        return count >= 2;
    }
}
