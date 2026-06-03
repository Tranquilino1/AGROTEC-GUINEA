package com.agrotec.app.di;

import android.content.Context;

import androidx.room.Room;

import com.agrotec.app.data.local.dao.InspectionReportDao;
import com.agrotec.app.data.local.db.AppDatabase;

import javax.inject.Singleton;

import dagger.Module;
import dagger.Provides;
import dagger.hilt.InstallIn;
import dagger.hilt.android.qualifiers.ApplicationContext;
import dagger.hilt.components.SingletonComponent;

/**
 * Módulo Hilt encargado de proveer las dependencias de persistencia local (Room Database).
 */
@Module
@InstallIn(SingletonComponent.class)
public class DatabaseModule {

    @Provides
    @Singleton
    public static AppDatabase provideDatabase(@ApplicationContext Context context) {
        return Room.databaseBuilder(
                context,
                AppDatabase.class,
                "agrotec_database"
        )
        .fallbackToDestructiveMigration() // Manejo seguro de actualizaciones de esquema en desarrollo
        .build();
    }

    @Provides
    @Singleton
    public static InspectionReportDao provideInspectionReportDao(AppDatabase database) {
        return database.inspectionReportDao();
    }
}
