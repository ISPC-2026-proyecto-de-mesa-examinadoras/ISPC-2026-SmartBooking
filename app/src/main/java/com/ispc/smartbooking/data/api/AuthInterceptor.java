package com.ispc.smartbooking.data.api;

import androidx.annotation.NonNull;

import com.ispc.smartbooking.data.local.SessionManager;

import java.io.IOException;

import okhttp3.Interceptor;
import okhttp3.Request;
import okhttp3.Response;

public class AuthInterceptor implements Interceptor {

    private final SessionManager session;

    public AuthInterceptor(SessionManager session) {
        this.session = session;
    }

    @NonNull
    @Override
    public Response intercept(@NonNull Chain chain) throws IOException {
        Request original = chain.request();
        if (esPublica(original)) {
            return chain.proceed(original);
        }
        String token = session.getAccessToken();
        if (token == null || token.isEmpty()) {
            return chain.proceed(original);
        }
        Request withAuth = original.newBuilder()
                .header("Authorization", "Bearer " + token)
                .build();
        return chain.proceed(withAuth);
    }

    static boolean esPublica(Request request) {
        String path = request.url().encodedPath();
        return path.contains("/api/auth/login")
                || path.contains("/api/auth/register")
                || path.contains("/api/auth/refresh");
    }
}
