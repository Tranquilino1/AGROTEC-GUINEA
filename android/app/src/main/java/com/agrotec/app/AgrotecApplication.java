package com.agrotec.app;

import android.app.Application;
import dagger.hilt.android.HiltAndroidApp;

/**
 * Clase de Aplicación base requerida por Hilt para la inyección de dependencias a nivel de aplicación.
 */
@HiltAndroidApp
public class AgrotecApplication extends Application {
    @Override
    public void onCreate() {
        super.onCreate();
    }
}
