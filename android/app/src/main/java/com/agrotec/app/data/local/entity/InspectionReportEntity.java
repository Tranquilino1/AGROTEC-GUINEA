package com.agrotec.app.data.local.entity;

import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

import com.agrotec.app.data.local.model.SyncStatus;

/**
 * Entidad de base de datos Room que representa un Reporte de Inspección tomado en campo.
 * Diseñada para el almacenamiento offline persistente.
 */
@Entity(tableName = "inspection_reports")
public class InspectionReportEntity {

    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "local_id")
    private long localId;

    @ColumnInfo(name = "remote_id")
    private Long remoteId; // Nulo si aún no se ha sincronizado con el servidor

    @ColumnInfo(name = "photo_uri")
    private String photoUri; // Ruta local del archivo de imagen capturado por CameraX

    @ColumnInfo(name = "inference_label")
    private String inferenceLabel; // Resultado de texto de la inferencia de TFLite (ej: "Saludable", "Roya")

    @ColumnInfo(name = "inference_confidence")
    private float inferenceConfidence; // Nivel de precisión/confianza del modelo de IA (0.0 a 1.0)

    @ColumnInfo(name = "latitude")
    private double latitude; // Coordenadas GPS tomadas en el momento de la inspección

    @ColumnInfo(name = "longitude")
    private double longitude;

    @ColumnInfo(name = "timestamp")
    private long timestamp; // Epoch millisecond de la captura

    @ColumnInfo(name = "sync_status")
    private SyncStatus syncStatus; // Estado de sincronización actual (PENDING o SYNCED)

    // Constructor vacío requerido por Room
    public InspectionReportEntity() {}

    // Getters y Setters
    public long getLocalId() { return localId; }
    public void setLocalId(long localId) { this.localId = localId; }

    public Long getRemoteId() { return remoteId; }
    public void setRemoteId(Long remoteId) { this.remoteId = remoteId; }

    public String getPhotoUri() { return photoUri; }
    public void setPhotoUri(String photoUri) { this.photoUri = photoUri; }

    public String getInferenceLabel() { return inferenceLabel; }
    public void setInferenceLabel(String inferenceLabel) { this.inferenceLabel = inferenceLabel; }

    public float getInferenceConfidence() { return inferenceConfidence; }
    public void setInferenceConfidence(float inferenceConfidence) { this.inferenceConfidence = inferenceConfidence; }

    public double getLatitude() { return latitude; }
    public void setLatitude(double latitude) { this.latitude = latitude; }

    public double getLongitude() { return longitude; }
    public void setLongitude(double longitude) { this.longitude = longitude; }

    public long getTimestamp() { return timestamp; }
    public void setTimestamp(long timestamp) { this.timestamp = timestamp; }

    public SyncStatus getSyncStatus() { return syncStatus; }
    public void setSyncStatus(SyncStatus syncStatus) { this.syncStatus = syncStatus; }
}
