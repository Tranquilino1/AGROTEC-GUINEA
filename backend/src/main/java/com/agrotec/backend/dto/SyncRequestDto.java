package com.agrotec.backend.dto;

/**
 * Objeto de Transferencia de Datos que representa un reporte de inspección
 * enviado por el dispositivo móvil en la solicitud de sincronización.
 */
public class SyncRequestDto {
    private Long localId;
    private String photoUri;
    private String inferenceLabel;
    private Float inferenceConfidence;
    private Double latitude;
    private Double longitude;
    private Long timestamp;

    public SyncRequestDto() {}

    // Getters y Setters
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

    public Long getTimestamp() { return timestamp; }
    public void setTimestamp(Long timestamp) { this.timestamp = timestamp; }
}
