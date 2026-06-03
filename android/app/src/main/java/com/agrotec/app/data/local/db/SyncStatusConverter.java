package com.agrotec.app.data.local.db;

import androidx.room.TypeConverter;
import com.agrotec.app.data.local.model.SyncStatus;

/**
 * Convertidor personalizado para mapear el Enum SyncStatus a String en la base de datos SQLite y viceversa.
 */
public class SyncStatusConverter {
    @TypeConverter
    public static SyncStatus toSyncStatus(String status) {
        return status == null ? null : SyncStatus.valueOf(status);
    }

    @TypeConverter
    public static String toString(SyncStatus status) {
        return status == null ? null : status.name();
    }
}
