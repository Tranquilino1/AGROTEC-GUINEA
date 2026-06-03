package com.agrotec.backend.entity;

import com.agrotec.backend.model.SyncStatus;
import jakarta.persistence.*;
import java.time.LocalDateTime;

/**
 * Entidad JPA mapeada a la tabla de base de datos relacional del servidor central.
 * Registra cada inspección recibida y sincronizada de los dispositivos móviles B2B.
 */
@Entity
@Table(name = "inspection_reports")
public class InspectionReport {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id; // ID único en el servidor remoto (remoteId para el cliente móvil)

    @Column(name = "local_id", nullable = false)
    private Long localId; // ID del dispositivo que originó la inspección (para confirmación de sync)

    @Column(name = "photo_uri", length = 512)
    private String photoUri; // URL o referencia donde se almacena la foto en el servidor/cloud storage

    @Column(name = "inference_label", nullable = false)
    private String inferenceLabel; // Etiqueta predicha por TFLite en Edge

    @Column(name = "inference_confidence", nullable = false)
    private Float inferenceConfidence; // Confianza de la predicción (0.0 - 1.0)

    @Column(name = "latitude")
    private Double latitude; // Ubicación geográfica

    @Column(name = "longitude")
    private Double longitude;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt; // Fecha y hora de creación de la inspección

    @Enumerated(EnumType.STRING)
    @Column(name = "sync_status", nullable = false, length = 20)
    private SyncStatus syncStatus; // Estado final de confirmación

    // Constructor vacío para JPA
    public InspectionReport() {}

    // Constructor de conveniencia
    public InspectionReport(Long localId, String photoUri, String inferenceLabel, Float inferenceConfidence, Double latitude, Double longitude, LocalDateTime createdAt, SyncStatus syncStatus) {
        this.localId = localId;
        this.photoUri = photoUri;
        this.inferenceLabel = inferenceLabel;
        this.inferenceConfidence = inferenceConfidence;
        this.latitude = latitude;
        this.longitude = longitude;
        this.createdAt = createdAt;
        this.syncStatus = syncStatus;
    }

    // Getters y Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getLocalId() { return localId; }
    public void setLocalId(Long localId) { this.localId = localId; }

    public String getPhotoUri() { return photoUri; }
    public void setPhotoUri(String photoUri) { this.photoUri = photoUri; }

    public String getInferenceLabel() { return inferenceLabel; }
    public void setInferenceLabel(String inferenceLabel) { this.inferenceLabel = inferenceLabel; }

    public Float getInferenceConfidence() { return inferenceConfidence; }
    public void setInferenceConfidence(Float inferenceConfidence) { this.inferenceConfidence = inferenceConfidence; }

    public Double getLatitude() { return latitude; }
    public void setLatitude(Double latitude) { this.latitude = latitude; }

    public Double getLongitude() { return longitude; }
    public void setLongitude(Double longitude) { this.longitude = longitude; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public SyncStatus getSyncStatus() { return syncStatus; }
    public void setSyncStatus(SyncStatus syncStatus) { this.syncStatus = syncStatus; }
}
