package com.codarini.ojeda.medtrackfinal;

import android.app.Application;

import androidx.appcompat.app.AppCompatDelegate;

public class MedTrackApp extends Application {
    @Override
    public void onCreate() {
        super.onCreate();
        AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
    }
}
