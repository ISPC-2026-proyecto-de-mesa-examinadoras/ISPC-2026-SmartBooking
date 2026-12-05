package com.ispc.smartbooking;

import android.app.Application;

import com.ispc.smartbooking.data.api.RetrofitClient;

public class SmartBookingApp extends Application {

    @Override
    public void onCreate() {
        super.onCreate();
        RetrofitClient.init(this);
    }
}
