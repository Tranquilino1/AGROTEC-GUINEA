package com.agrotec.app.presentation.viewmodel;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.agrotec.app.data.local.dao.InspectionReportDao;
import com.agrotec.app.data.local.db.AppDatabase;
import com.agrotec.app.data.local.entity.InspectionReportEntity;
import com.agrotec.app.data.local.model.SyncStatus;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * ViewModel que actúa como mediador entre la capa de datos (Room) y la UI (Presentation).
 * Gestiona de forma reactiva e hilo-segura los reportes de inspección.
 * Las escrituras y lecturas pesadas se relegan a un Executor de segundo plano.
 */
public class InspectionViewModel extends AndroidViewModel {

    private final InspectionReportDao reportDao;
    private final ExecutorService diskExecutor;

    private final MutableLiveData<List<InspectionReportEntity>> reportsLiveData = new MutableLiveData<>();
    private final MutableLiveData<Boolean> isSaving = new MutableLiveData<>(false);

    public InspectionViewModel(@NonNull Application application, AppDatabase database) {
        super(application);
        // En producción, Hilt inyectará directamente el DAO.
        // Preparamos el diseño arquitectónico de acoplamiento débil.
        this.reportDao = database.inspectionReportDao();
        this.diskExecutor = Executors.newSingleThreadExecutor();
        loadAllReports();
    }

    public LiveData<List<InspectionReportEntity>> getReports() {
        return reportsLiveData;
    }

    public LiveData<Boolean> getIsSaving() {
        return isSaving;
    }

    /**
     * Carga todos los reportes de inspección desde Room de forma asíncrona.
     */
    public void loadAllReports() {
        diskExecutor.execute(() -> {
            List<InspectionReportEntity> list = reportDao.getAllReports();
            reportsLiveData.postValue(list);
        });
    }

    /**
     * Guarda un reporte de inspección recién generado.
     * Al ser una app Offline-First, se almacena de inmediato con estado PENDING.
     */
    public void saveReport(String photoUri, String label, float confidence, double latitude, double longitude) {
        isSaving.setValue(true);
        diskExecutor.execute(() -> {
            InspectionReportEntity entity = new InspectionReportEntity();
            entity.setPhotoUri(photoUri);
            entity.setInferenceLabel(label);
            entity.setInferenceConfidence(confidence);
            entity.setLatitude(latitude);
            entity.setLongitude(longitude);
            entity.setTimestamp(System.currentTimeMillis());
            entity.setSyncStatus(SyncStatus.PENDING); // Inicialmente PENDING para la sincronización offline posterior

            // Insertar en Room local
            reportDao.insert(entity);
            
            // Recargar la lista de la UI
            loadAllReports();
            
            isSaving.postValue(false);
        });
    }

    @Override
    protected void onCleared() {
        super.onCleared();
        diskExecutor.shutdown();
    }
}
