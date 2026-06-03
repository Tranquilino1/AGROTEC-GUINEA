package com.agrotec.backend.dto;

/**
 * Objeto de Transferencia de Datos que representa la confirmación de sincronización
 * enviada al dispositivo móvil, relacionando el ID local con el ID remoto asignado.
 */
public class SyncResponseDto {
    private Long localId;
    private Long remoteId;
    private String status;

    public SyncResponseDto() {}

    public SyncResponseDto(Long localId, Long remoteId, String status) {
        this.localId = localId;
        this.remoteId = remoteId;
        this.status = status;
    }

    // Getters y Setters
    public Long getLocalId() { return localId; }
    public void setLocalId(Long localId) { this.localId = localId; }

    public Long getRemoteId() { return remoteId; }
    public void setRemoteId(Long remoteId) { this.remoteId = remoteId; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}
