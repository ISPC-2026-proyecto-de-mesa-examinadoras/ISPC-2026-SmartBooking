package com.ispc.smartbooking.data.api;

import android.content.Context;

import com.ispc.smartbooking.BuildConfig;
import com.ispc.smartbooking.data.local.SessionManager;

import okhttp3.OkHttpClient;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public final class RetrofitClient {

    private static ApiService api;

    private RetrofitClient() {
    }

    public static void init(Context context) {
        SessionManager session = new SessionManager(context.getApplicationContext());
        OkHttpClient client = new OkHttpClient.Builder()
                .addInterceptor(new AuthInterceptor(session))
                .authenticator(new TokenAuthenticator(session))
                .build();
        Retrofit retrofit = new Retrofit.Builder()
                .baseUrl(BuildConfig.API_BASE_URL)
                .client(client)
                .addConverterFactory(GsonConverterFactory.create())
                .build();
        api = retrofit.create(ApiService.class);
    }

    public static ApiService getApi() {
        if (api == null) {
            throw new IllegalStateException("RetrofitClient.init() no fue llamado");
        }
        return api;
    }
}
