package com.agrotec.backend.repository;

import com.agrotec.backend.entity.InspectionReport;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repositorio de Spring Data JPA para realizar operaciones de persistencia del lado del servidor.
 */
@Repository
public interface InspectionReportRepository extends JpaRepository<InspectionReport, Long> {
    
    /**
     * Encuentra inspecciones enviadas por un localId específico de un dispositivo.
     */
    List<InspectionReport> findByLocalId(Long localId);
    
    /**
     * Verifica si una inspección específica ya fue registrada en el servidor para evitar duplicados.
     */
    Optional<InspectionReport> findByLocalIdAndLatitudeAndLongitude(Long localId, Double latitude, Double longitude);
}
