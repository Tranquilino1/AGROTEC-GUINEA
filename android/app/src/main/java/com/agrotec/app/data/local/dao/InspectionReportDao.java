package com.agrotec.app.data.local.dao;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;

import com.agrotec.app.data.local.entity.InspectionReportEntity;

import java.util.List;

/**
 * Data Access Object (DAO) para manejar las consultas SQL de Room en el dispositivo local.
 * Implementa las operaciones esenciales offline y consultas de sincronización.
 */
@Dao
public interface InspectionReportDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    long insert(InspectionReportEntity report);

    @Update
    void update(InspectionReportEntity report);

    @Query("SELECT * FROM inspection_reports WHERE local_id = :localId")
    InspectionReportEntity getById(long localId);

    @Query("SELECT * FROM inspection_reports ORDER BY timestamp DESC")
    List<InspectionReportEntity> getAllReports();

    /**
     * Recupera todos los reportes que se crearon localmente y aún no han sido sincronizados.
     * Crucial para que WorkManager los procese y suba en lote al servidor.
     */
    @Query("SELECT * FROM inspection_reports WHERE sync_status = 'PENDING'")
    List<InspectionReportEntity> getPendingSyncReports();

    /**
     * Actualiza el estado de sincronización de un reporte una vez completada la llamada HTTP.
     */
    @Query("UPDATE inspection_reports SET sync_status = :status, remote_id = :remoteId WHERE local_id = :localId")
    void updateSyncStatus(long localId, Long remoteId, String status);

    @Query("DELETE FROM inspection_reports")
    void deleteAll();
}
