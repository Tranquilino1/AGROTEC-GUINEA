package com.agrotec.app.data.remote;

import android.content.Context;

import androidx.room.Room;

import com.agrotec.app.data.local.db.AppDatabase;

/**
 * Proveedor Singleton para la base de datos Room.
 * Garantiza una única instancia de base de datos en toda la aplicación para evitar problemas de concurrencia y fugas de memoria.
 */
public class AppDatabaseProvider {

    private static volatile AppDatabase instance;

    private AppDatabaseProvider() {}

    public static AppDatabase getInstance(Context context) {
        if (instance == null) {
            synchronized (AppDatabaseProvider.class) {
                if (instance == null) {
                    instance = Room.databaseBuilder(
                            context.getApplicationContext(),
                            AppDatabase.class,
                            "agrotec_database"
                    ).build();
                }
            }
        }
        return instance;
    }
}
