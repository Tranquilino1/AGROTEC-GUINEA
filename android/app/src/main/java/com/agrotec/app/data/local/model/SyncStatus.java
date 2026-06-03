package com.agrotec.app.data.local.model;

/**
 * Enum que representa el estado de sincronización de un reporte local con el servidor central.
 * Es crítico para el enfoque 'Offline-First' del proyecto B2B.
 */
public enum SyncStatus {
    PENDING, // El reporte se creó offline y está pendiente de subida.
    SYNCED   // El reporte ya fue sincronizado exitosamente con el servidor.
}
