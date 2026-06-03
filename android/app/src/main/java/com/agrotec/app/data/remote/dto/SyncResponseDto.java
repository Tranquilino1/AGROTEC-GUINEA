package com.agrotec.app.data.remote.dto;

/**
 * Representa la respuesta de confirmación de sincronización que devuelve el servidor.
 */
public class SyncResponseDto {
    private long localId;
    private long remoteId;
    private String status;

    public SyncResponseDto() {}

    public long getLocalId() { return localId; }
    public void setLocalId(long localId) { this.localId = localId; }

    public long getRemoteId() { return remoteId; }
    public void setRemoteId(long remoteId) { this.remoteId = remoteId; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}
