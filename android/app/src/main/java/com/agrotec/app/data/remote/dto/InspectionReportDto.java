package com.agrotec.app.data.remote.dto;

import com.agrotec.app.data.local.entity.InspectionReportEntity;

/**
 * Objeto de Transferencia de Datos (DTO) utilizado por Retrofit para enviar los reportes al servidor central.
 */
public class InspectionReportDto {
    private long localId;
    private String photoUri;
    private String inferenceLabel;
    private float inferenceConfidence;
    private double latitude;
    private double longitude;
    private long timestamp;

    public InspectionReportDto() {}

    public InspectionReportDto(InspectionReportEntity entity) {
        this.localId = entity.getLocalId();
        this.photoUri = entity.getPhotoUri();
        this.inferenceLabel = entity.getInferenceLabel();
        this.inferenceConfidence = entity.getInferenceConfidence();
        this.latitude = entity.getLatitude();
        this.longitude = entity.getLongitude();
        this.timestamp = entity.getTimestamp();
    }

    // Getters y Setters
    public long getLocalId() { return localId; }
    public void setLocalId(long localId) { this.localId = localId; }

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
}
