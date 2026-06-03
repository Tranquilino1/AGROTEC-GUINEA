package com.agrotec.backend.service.impl;

import com.agrotec.backend.dto.SyncRequestDto;
import com.agrotec.backend.dto.SyncResponseDto;
import com.agrotec.backend.entity.InspectionReport;
import com.agrotec.backend.model.SyncStatus;
import com.agrotec.backend.repository.InspectionReportRepository;
import com.agrotec.backend.service.InspectionReportService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Implementación del Servicio de Negocio.
 * Procesa la sincronización de datos con soporte transaccional y control robusto de duplicados.
 */
@Service
public class InspectionReportServiceImpl implements InspectionReportService {

    private final InspectionReportRepository repository;

    @Autowired
    public InspectionReportServiceImpl(InspectionReportRepository repository) {
        this.repository = repository;
    }

    @Override
    @Transactional
    public List<SyncResponseDto> syncReports(List<SyncRequestDto> requestList) {
        List<SyncResponseDto> responseList = new ArrayList<>();

        for (SyncRequestDto dto : requestList) {
            try {
                // 1. Control de idempotencia / duplicados:
                // Si ya existe un reporte del mismo dispositivo (localId) con las mismas coordenadas GPS, evitamos duplicarlo.
                Optional<InspectionReport> existingReport = repository.findByLocalIdAndLatitudeAndLongitude(
                        dto.getLocalId(), dto.getLatitude(), dto.getLongitude()
                );

                InspectionReport savedReport;

                if (existingReport.isPresent()) {
                    // Si ya existe, actualizamos los metadatos de predicción e imagen por si cambiaron y lo reutilizamos.
                    InspectionReport reportToUpdate = existingReport.get();
                    reportToUpdate.setPhotoUri(dto.getPhotoUri());
                    reportToUpdate.setInferenceLabel(dto.getInferenceLabel());
                    reportToUpdate.setInferenceConfidence(dto.getInferenceConfidence());
                    reportToUpdate.setSyncStatus(SyncStatus.SYNCED);
                    savedReport = repository.save(reportToUpdate);
                } else {
                    // Si es nuevo, realizamos la conversión y creación.
                    LocalDateTime createdAt = LocalDateTime.ofInstant(
                            Instant.ofEpochMilli(dto.getTimestamp()),
                            ZoneId.systemDefault()
                    );

                    InspectionReport newReport = new InspectionReport(
                            dto.getLocalId(),
                            dto.getPhotoUri(),
                            dto.getInferenceLabel(),
                            dto.getInferenceConfidence(),
                            dto.getLatitude(),
                            dto.getLongitude(),
                            createdAt,
                            SyncStatus.SYNCED
                    );

                    savedReport = repository.save(newReport);
                }

                // Añadir respuesta exitosa relacionando localId y remoteId asignado
                responseList.add(new SyncResponseDto(dto.getLocalId(), savedReport.getId(), "SUCCESS"));

            } catch (Exception e) {
                // Manejo resiliente de fallas individuales: si falla un reporte, registramos el error y continuamos con el resto del lote.
                responseList.add(new SyncResponseDto(dto.getLocalId(), null, "ERROR: " + e.getMessage()));
            }
        }

        return responseList;
    }
}
