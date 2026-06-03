package com.agrotec.app.data.remote;

import android.content.Context;

import androidx.work.BackoffPolicy;
import androidx.work.Constraints;
import androidx.work.ExistingPeriodicWorkPolicy;
import androidx.work.ExistingWorkPolicy;
import androidx.work.NetworkType;
import androidx.work.OneTimeWorkRequest;
import androidx.work.PeriodicWorkRequest;
import androidx.work.WorkManager;

import java.util.concurrent.TimeUnit;

/**
 * Gestor central para programar y orquestar las tareas de sincronización de datos con WorkManager.
 * Implementa políticas de reintento inteligente y restricciones físicas del dispositivo.
 */
public class SyncScheduler {

    private static final String SYNC_PERIODIC_WORK_NAME = "AgrotecPeriodicSyncWork";
    private static final String SYNC_ONETIME_WORK_NAME = "AgrotecOneTimeSyncWork";

    /**
     * Programa una sincronización periódica (por ejemplo, cada 1 hora) que se ejecuta en segundo plano.
     * Restricciones: Requiere conexión activa a Internet y que la batería no esté críticamente baja.
     */
    public static void schedulePeriodicSync(Context context) {
        // Restricciones de red e infraestructura del dispositivo
        Constraints constraints = new Constraints.Builder()
                .setRequiredNetworkType(NetworkType.CONNECTED) // Solo con Internet
                .setRequiresBatteryNotLow(true)               // Evitar descarga acelerada
                .build();

        PeriodicWorkRequest periodicSyncRequest = new PeriodicWorkRequest.Builder(
                SyncWorker.class,
                1, TimeUnit.HOURS // Intervalo óptimo periódico para zonas de campo
        )
                .setConstraints(constraints)
                .setBackoffCriteria(
                        BackoffPolicy.EXPONENTIAL, // Reintento inteligente exponencial (resiliencia)
                        PeriodicWorkRequest.MIN_BACKOFF_MILLIS,
                        TimeUnit.MILLISECONDS
                )
                .build();

        // Encolar de forma única para evitar solapamientos de procesos idénticos
        WorkManager.getInstance(context).enqueueUniquePeriodicWork(
                SYNC_PERIODIC_WORK_NAME,
                ExistingPeriodicWorkPolicy.KEEP, // Mantener el existente
                periodicSyncRequest
        );
    }

    /**
     * Despierta una sincronización inmediata e instantánea "One-Time".
     * Se invoca usualmente después de que el usuario finaliza y guarda localmente una inspección.
     */
    public static void triggerImmediateSync(Context context) {
        Constraints constraints = new Constraints.Builder()
                .setRequiredNetworkType(NetworkType.CONNECTED)
                .build();

        OneTimeWorkRequest oneTimeSyncRequest = new OneTimeWorkRequest.Builder(SyncWorker.class)
                .setConstraints(constraints)
                .setBackoffCriteria(
                        BackoffPolicy.EXPONENTIAL,
                        OneTimeWorkRequest.MIN_BACKOFF_MILLIS,
                        TimeUnit.MILLISECONDS
                )
                .build();

        WorkManager.getInstance(context).enqueueUniqueWork(
                SYNC_ONETIME_WORK_NAME,
                ExistingWorkPolicy.REPLACE, // Reemplazar con el más reciente para consolidar subidas
                oneTimeSyncRequest
        );
    }
}
