package com.agrotec.backend.service;

import com.agrotec.backend.dto.SyncRequestDto;
import com.agrotec.backend.dto.SyncResponseDto;

import java.util.List;

/**
 * Interfaz de Servicio para definir la lógica de negocio y procesamiento de reportes.
 */
public interface InspectionReportService {

    /**
     * Sincroniza un lote de reportes enviados desde el cliente móvil.
     * Evita duplicados, procesa los datos y los persiste en la base de datos central.
     *
     * @param requestList Lista de DTOs con las inspecciones tomadas offline.
     * @return Lista de DTOs con las confirmaciones de persistencia e IDs remotos asignados.
     */
    List<SyncResponseDto> syncReports(List<SyncRequestDto> requestList);
}
