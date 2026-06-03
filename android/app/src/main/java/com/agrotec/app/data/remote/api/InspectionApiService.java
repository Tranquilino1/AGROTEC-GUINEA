package com.agrotec.app.data.remote.api;

import com.agrotec.app.data.remote.dto.InspectionReportDto;
import com.agrotec.app.data.remote.dto.SyncResponseDto;

import java.util.List;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.POST;

/**
 * Interfaz de Retrofit que define las llamadas API REST para la sincronización con el servidor central.
 */
public interface InspectionApiService {

    /**
     * Sincroniza un conjunto de reportes en lote (batch sync).
     * Enfoque altamente eficiente para optimizar el consumo de batería y ancho de banda en zonas rurales.
     */
    @POST("api/inspections/sync")
    Call<List<SyncResponseDto>> syncReports(@Body List<InspectionReportDto> reports);
}
