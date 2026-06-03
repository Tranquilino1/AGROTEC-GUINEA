package com.agrotec.app.data.remote;

import android.content.Context;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.work.Worker;
import androidx.work.WorkerParameters;

import com.agrotec.app.data.local.dao.InspectionReportDao;
import com.agrotec.app.data.local.db.AppDatabase;
import com.agrotec.app.data.local.entity.InspectionReportEntity;
import com.agrotec.app.data.local.model.SyncStatus;
import com.agrotec.app.data.remote.api.InspectionApiService;
import com.agrotec.app.data.remote.dto.InspectionReportDto;
import com.agrotec.app.data.remote.dto.SyncResponseDto;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import retrofit2.Response;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

/**
 * Worker en segundo plano encargado de la sincronización offline-first con el servidor central.
 * Gestionado de forma inteligente y resiliente por WorkManager.
 * Se activa automáticamente cuando se cumplen las restricciones físicas (ej: conexión a Internet).
 */
public class SyncWorker extends Worker {

    private static final String TAG = "SyncWorker";
    
    // URL base del backend central (configurable/inyectado)
    private static final String BASE_URL = "http://10.0.2.2:8080/"; // Dirección especial del emulador Android para localhost

    private final InspectionReportDao reportDao;
    private final InspectionApiService apiService;

    public SyncWorker(@NonNull Context context, @NonNull WorkerParameters workerParams) {
        super(context, workerParams);
        
        // En una arquitectura madura con Hilt, estas dependencias se inyectan a través de @HiltWorker
        // Aquí simulamos la inicialización manual para mantener el código compilable y transparente.
        AppDatabase db = AppDatabaseProvider.getInstance(context);
        this.reportDao = db.inspectionReportDao();

        Retrofit retrofit = new Retrofit.Builder()
                .baseUrl(BASE_URL)
                .addConverterFactory(GsonConverterFactory.create())
                .build();
        this.apiService = retrofit.create(InspectionApiService.class);
    }

    @NonNull
    @Override
    public Result doWork() {
        Log.i(TAG, "Iniciando proceso de sincronización en segundo plano...");

        // 1. Obtener reportes locales con estado 'PENDING'
        List<InspectionReportEntity> pendingReports = reportDao.getPendingSyncReports();
        if (pendingReports.isEmpty()) {
            Log.i(TAG, "No hay reportes pendientes de sincronizar.");
            return Result.success();
        }

        Log.i(TAG, "Se encontraron " + pendingReports.size() + " reportes pendientes.");

        // 2. Mapear entidades locales a DTOs de red
        List<InspectionReportDto> dtoList = new ArrayList<>();
        for (InspectionReportEntity entity : pendingReports) {
            dtoList.add(new InspectionReportDto(entity));
        }

        // 3. Enviar en lote (Batch POST) al backend centralizado
        try {
            Response<List<SyncResponseDto>> response = apiService.syncReports(dtoList).execute();

            if (response.isSuccessful() && response.body() != null) {
                List<SyncResponseDto> results = response.body();
                Log.i(TAG, "Sincronización exitosa. Procesando confirmación del servidor...");

                // 4. Actualizar estado local en Room a 'SYNCED' con sus respectivos IDs remotos
                for (SyncResponseDto res : results) {
                    reportDao.updateSyncStatus(res.getLocalId(), res.getRemoteId(), SyncStatus.SYNCED.name());
                }

                return Result.success();
            } else {
                Log.w(TAG, "El servidor rechazó la petición. Código HTTP: " + response.code());
                // Retornar retry para que WorkManager reintente con backoff exponencial
                return Result.retry();
            }

        } catch (IOException e) {
            Log.e(TAG, "Error de comunicación de red al sincronizar", e);
            // Reintentar más tarde al recuperar conexión
            return Result.retry();
        }
    }
}
