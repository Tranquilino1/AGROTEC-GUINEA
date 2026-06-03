package com.agrotec.backend.controller;

import com.agrotec.backend.dto.SyncRequestDto;
import com.agrotec.backend.dto.SyncResponseDto;
import com.agrotec.backend.service.InspectionReportService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Controlador REST para recibir y sincronizar reportes de inspección de campo.
 * Expone endpoints seguros e interoperables para los clientes Android B2B.
 */
@RestController
@RequestMapping("/api/inspections")
public class InspectionReportController {

    private final InspectionReportService service;

    @Autowired
    public InspectionReportController(InspectionReportService service) {
        this.service = service;
    }

    /**
     * Endpoint RESTful para sincronización de inspecciones por lotes.
     * 
     * @param requestList Lista de reportes pendientes generados offline en la app móvil.
     * @return Lista de confirmaciones con el ID local y el ID remoto asignado en el servidor central.
     */
    @PostMapping("/sync")
    public ResponseEntity<List<SyncResponseDto>> syncInspections(@RequestBody List<SyncRequestDto> requestList) {
        if (requestList == null || requestList.isEmpty()) {
            return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
        }
        
        List<SyncResponseDto> responseList = service.syncReports(requestList);
        return new ResponseEntity<>(responseList, HttpStatus.OK);
    }
}
