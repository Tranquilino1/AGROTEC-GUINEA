package com.agrotec.app.data.local.db;

import androidx.room.Database;
import androidx.room.RoomDatabase;
import androidx.room.TypeConverters;

import com.agrotec.app.data.local.dao.InspectionReportDao;
import com.agrotec.app.data.local.entity.InspectionReportEntity;

/**
 * Instancia principal de la Base de Datos Room para almacenamiento offline.
 * Utiliza TypeConverters para manejar campos complejos como enums de sincronización.
 */
@Database(entities = {InspectionReportEntity.class}, version = 1, exportSchema = false)
@TypeConverters({SyncStatusConverter.class})
public abstract class AppDatabase extends RoomDatabase {
    public abstract InspectionReportDao inspectionReportDao();
}
