// --- BASE DE CULTIVOS DE PRUEBA (SVGs Vectoriales embebidos para no requerir internet) ---
const CROP_DATABASE = [
    {
        name: "Hoja de Café - Roya Activa",
        inference: "Roya del Café (Hemileia vastatrix)",
        confidence: 0.942,
        lat: 14.6342,
        lng: -90.5061,
        // SVG Verde con manchas marrones/anaranjadas concéntricas
        svg: `<svg viewBox="0 0 200 200" width="100%" height="100%" xmlns="http://www.w3.org/2000/svg">
                <defs>
                    <radialGradient id="leafGrad" cx="50%" cy="50%" r="50%">
                        <stop offset="0%" stop-color="#4CAF50"/>
                        <stop offset="100%" stop-color="#1B5E20"/>
                    </radialGradient>
                    <radialGradient id="rustSpot" cx="50%" cy="50%" r="50%">
                        <stop offset="0%" stop-color="#FF5722"/>
                        <stop offset="70%" stop-color="#FF9800"/>
                        <stop offset="100%" stop-color="#795548" stop-opacity="0"/>
                    </radialGradient>
                </defs>
                <rect width="200" height="200" fill="#141826"/>
                <!-- Estructura de la Hoja -->
                <path d="M100 20 C140 60 150 140 100 180 C50 140 60 60 100 20 Z" fill="url(#leafGrad)"/>
                <!-- Nervaduras -->
                <path d="M100 20 L100 180" stroke="#81C784" stroke-width="2"/>
                <path d="M100 60 Q125 50 140 70" stroke="#81C784" stroke-width="1.5" fill="none"/>
                <path d="M100 90 Q130 80 142 105" stroke="#81C784" stroke-width="1.5" fill="none"/>
                <path d="M100 120 Q125 110 135 135" stroke="#81C784" stroke-width="1.5" fill="none"/>
                <path d="M100 60 Q75 50 60 70" stroke="#81C784" stroke-width="1.5" fill="none"/>
                <path d="M100 90 Q70 80 58 105" stroke="#81C784" stroke-width="1.5" fill="none"/>
                <path d="M100 120 Q75 110 65 135" stroke="#81C784" stroke-width="1.5" fill="none"/>
                <!-- Manchas de Roya (Infección Visual) -->
                <circle cx="85" cy="80" r="14" fill="url(#rustSpot)"/>
                <circle cx="120" cy="110" r="18" fill="url(#rustSpot)"/>
                <circle cx="95" cy="130" r="10" fill="url(#rustSpot)"/>
                <circle cx="75" cy="115" r="8" fill="url(#rustSpot)"/>
              </svg>`
    },
    {
        name: "Hoja de Maíz - Estado Óptimo",
        inference: "Maíz Saludable",
        confidence: 0.987,
        lat: 14.6361,
        lng: -90.5094,
        // Hoja verde alargada, limpia, brillante
        svg: `<svg viewBox="0 0 200 200" width="100%" height="100%" xmlns="http://www.w3.org/2000/svg">
                <defs>
                    <radialGradient id="leafGradCorn" cx="50%" cy="50%" r="50%">
                        <stop offset="0%" stop-color="#8BC34A"/>
                        <stop offset="100%" stop-color="#33691E"/>
                    </radialGradient>
                </defs>
                <rect width="200" height="200" fill="#141826"/>
                <!-- Hoja de Maíz Alargada -->
                <path d="M100 15 C130 70 125 150 100 185 C75 150 70 70 100 15 Z" fill="url(#leafGradCorn)"/>
                <!-- Nervaduras Paralelas -->
                <path d="M100 15 L100 185" stroke="#DCEDC8" stroke-width="2.5"/>
                <path d="M90 30 C95 80 95 130 90 175" stroke="#C5E1A5" stroke-width="1" fill="none"/>
                <path d="M110 30 C105 80 105 130 110 175" stroke="#C5E1A5" stroke-width="1" fill="none"/>
                <path d="M80 50 C85 90 85 130 80 165" stroke="#C5E1A5" stroke-width="0.8" fill="none"/>
                <path d="M120 50 C115 90 115 130 120 165" stroke="#C5E1A5" stroke-width="0.8" fill="none"/>
              </svg>`
    },
    {
        name: "Hoja de Tomate - Tizón Tardío",
        inference: "Tizón Tardío (Phytophthora)",
        confidence: 0.895,
        lat: 14.6321,
        lng: -90.5034,
        // Hoja con bordes marchitos y manchas necrosadas grisáceas
        svg: `<svg viewBox="0 0 200 200" width="100%" height="100%" xmlns="http://www.w3.org/2000/svg">
                <defs>
                    <radialGradient id="tomatoLeaf" cx="50%" cy="50%" r="50%">
                        <stop offset="0%" stop-color="#4CAF50"/>
                        <stop offset="90%" stop-color="#2E7D32"/>
                        <stop offset="100%" stop-color="#3E2723"/>
                    </radialGradient>
                    <radialGradient id="necrosis" cx="50%" cy="50%" r="50%">
                        <stop offset="0%" stop-color="#212121"/>
                        <stop offset="60%" stop-color="#424242"/>
                        <stop offset="100%" stop-color="#3E2723" stop-opacity="0"/>
                    </radialGradient>
                </defs>
                <rect width="200" height="200" fill="#141826"/>
                <!-- Estructura Lobulada de Tomate -->
                <path d="M100 30 C120 50 150 40 140 80 C125 75 130 110 110 120 C120 140 115 160 100 175 C85 160 80 140 90 120 C70 110 75 75 60 80 C50 40 80 50 100 30 Z" fill="url(#tomatoLeaf)"/>
                <path d="M100 30 L100 175" stroke="#A5D6A7" stroke-width="2"/>
                <!-- Manchas de Tizón -->
                <path d="M115 50 Q130 55 135 70 Z" fill="url(#necrosis)"/>
                <circle cx="80" cy="90" r="15" fill="url(#necrosis)"/>
                <circle cx="105" cy="140" r="12" fill="url(#necrosis)"/>
              </svg>`
    }
];

// --- ESTADOS DE LA APLICACIÓN (MEMORIA DEL MOCK) ---
let currentCropIndex = 0;
let isOnline = true;
let localOfflineQueue = []; // Cola Room Local con reportes PENDING
let serverReports = [];      // BD Central del Servidor centralizado
let localIdSequence = 1000;
let remoteIdSequence = 500;

// --- ELEMENTOS DE LA UI ---
const leafTarget = document.getElementById("leafTarget");
const mobilePredictionLabel = document.getElementById("mobilePredictionLabel");
const mobileConfidenceBar = document.getElementById("mobileConfidenceBar");
const mobileConfidenceValue = document.getElementById("mobileConfidenceValue");
const btnCapturePhoto = document.getElementById("btnCapturePhoto");
const btnNextCrop = document.getElementById("btnNextCrop");
const offlineQueueCount = document.getElementById("offlineQueueCount");
const phoneNetworkBadge = document.getElementById("phoneNetworkBadge");
const networkDot = document.getElementById("networkDot");
const networkText = document.getElementById("networkText");
const wifiIcon = document.getElementById("wifiIcon");
const toggleSignalBtn = document.getElementById("toggleSignalBtn");

const serverTotalReports = document.getElementById("serverTotalReports");
const serverPendingReports = document.getElementById("serverPendingReports");
const serverAvgConfidence = document.getElementById("serverAvgConfidence");
const reportTableBody = document.getElementById("reportTableBody");
const consoleLogs = document.getElementById("consoleLogs");
const btnClearLogs = document.getElementById("btnClearLogs");
const systemTimeEl = document.getElementById("systemTime");

// --- INICIALIZACIÓN ---
function init() {
    loadCrop(currentCropIndex);
    updateClock();
    setInterval(updateClock, 1000);
}

// --- ACTUALIZAR HORA ---
function updateClock() {
    const d = new Date();
    systemTimeEl.textContent = d.toTimeString().split(' ')[0];
}

// --- CARGAR CULTIVO MUESTRA EN EL EMULADOR MÓVIL ---
function loadCrop(index) {
    const crop = CROP_DATABASE[index];
    
    // Inyectar el SVG directamente como data URI
    const svgBase64 = btoa(unescape(encodeURIComponent(crop.svg)));
    leafTarget.style.backgroundImage = `url('data:image/svg+xml;base64,${svgBase64}')`;
    
    // Inferencia de TFLite simulada
    mobilePredictionLabel.textContent = crop.inference;
    const confidencePct = Math.round(crop.confidence * 100);
    mobileConfidenceBar.style.width = `${confidencePct}%`;
    mobileConfidenceValue.textContent = `${confidencePct}%`;

    addLog(`[TFLite] Frame procesado. Predicción: "${crop.inference}" (${confidencePct}%)`, "system");
}

// --- CAMBIAR DE CULTIVO ---
btnNextCrop.addEventListener("click", () => {
    currentCropIndex = (currentCropIndex + 1) % CROP_DATABASE.length;
    loadCrop(currentCropIndex);
    
    // Pequeño efecto de reinicio visual
    leafTarget.style.opacity = 0;
    setTimeout(() => {
        leafTarget.style.opacity = 1;
    }, 150);
});

// --- TOGGLE COBERTURA (ONLINE/OFFLINE) ---
toggleSignalBtn.addEventListener("click", () => {
    isOnline = !isOnline;
    if (isOnline) {
        // Modo Online
        phoneNetworkBadge.className = "network-badge";
        networkDot.className = "pulse-dot green";
        networkText.textContent = "ONLINE";
        wifiIcon.style.color = "var(--accent-teal)";
        addLog("[Cliente Móvil] Cobertura celular recuperada. Conexión Estable.", "system");
        
        // Disparar sincronización diferida automática con WorkManager
        triggerWorkManagerSync();
    } else {
        // Modo Offline
        phoneNetworkBadge.className = "network-badge offline";
        networkDot.className = "pulse-dot amber";
        networkText.textContent = "OFFLINE";
        wifiIcon.style.color = "var(--accent-amber)";
        addLog("[Cliente Móvil] Pérdida de cobertura de red. Operando en modo Offline-First.", "warning");
    }
});

// --- CAPTURA DE FOTO E INFERENCIA ---
btnCapturePhoto.addEventListener("click", () => {
    // 1. Efecto Flash visual
    const screen = document.querySelector(".phone-screen");
    screen.classList.add("flash-effect");
    setTimeout(() => screen.classList.remove("flash-effect"), 300);

    const crop = CROP_DATABASE[currentCropIndex];
    localIdSequence++;

    // 2. Persistir en la Room Database local simulada con estado PENDING
    const localReport = {
        localId: localIdSequence,
        photoUri: `file:///storage/emulated/0/Android/data/com.agrotec.app/files/${Date.now()}.jpg`,
        inferenceLabel: crop.inference,
        inferenceConfidence: crop.confidence,
        latitude: crop.lat,
        longitude: crop.lng,
        timestamp: Date.now(),
        syncStatus: "PENDING"
    };

    localOfflineQueue.push(localReport);
    updateOfflineCounters();

    addLog(`[Room Database] Reporte guardado localmente (local_id: ${localReport.localId}) en estado PENDING`, "database");

    // 3. Si tiene red, intentar sincronizar de inmediato (One-Time WorkRequest)
    if (isOnline) {
        addLog(`[WorkManager] Disparada sincronización inmediata "One-Time" al detectar red activa.`, "network");
        triggerWorkManagerSync();
    } else {
        addLog(`[WorkManager] Reporte encolado localmente. Se mantendrá en Room hasta recuperar señal.`, "warning");
    }
});

// --- SIMULADOR DE WORKMANAGER (Sync Engine) ---
function triggerWorkManagerSync() {
    if (localOfflineQueue.length === 0) return;
    if (!isOnline) return;

    addLog("[WorkManager] Iniciando servicio en segundo plano (SyncWorker.doWork)...", "network");

    // Simulamos un retraso de red (latencia de canal móvil B2B)
    setTimeout(() => {
        if (!isOnline) {
            addLog("[SyncWorker] Error de sincronización: Conexión interrumpida durante la transmisión. Retornando Result.retry()", "error");
            return;
        }

        addLog(`[Retrofit] Transmitiendo lote de ${localOfflineQueue.length} reportes pendientes a /api/inspections/sync`, "network");

        // Creamos una copia de los reportes para procesar en el servidor
        const reportsToSync = [...localOfflineQueue];
        localOfflineQueue = []; // Limpiamos cola móvil
        updateOfflineCounters();

        // Procesa el Servidor Spring Boot
        processServerSync(reportsToSync);

    }, 1500);
}

// --- SERVIDOR SPRING BOOT REST CONTROLLER & JPA ---
function processServerSync(batch) {
    addLog(`[Spring Boot] POST /api/inspections/sync recibido exitosamente. Procesando lote...`, "system");

    const responseList = [];

    batch.forEach(item => {
        remoteIdSequence++;
        
        // JPA Persistency
        const serverEntity = {
            id: remoteIdSequence,
            localId: item.localId,
            photoUri: item.photoUri,
            inferenceLabel: item.inferenceLabel,
            inferenceConfidence: item.inferenceConfidence,
            latitude: item.latitude,
            longitude: item.longitude,
            createdAt: new Date(item.timestamp).toLocaleString(),
            syncStatus: "SYNCED"
        };

        serverReports.unshift(serverEntity); // Insertar al inicio de la lista
        
        addLog(`[JPA Repository] Persistido en base de datos central. ID Remoto asignado: ${serverEntity.id}`, "database");
        
        responseList.push({
            localId: item.localId,
            remoteId: serverEntity.id,
            status: "SUCCESS"
        });
    });

    // Envío de respuesta al cliente móvil (Simulación de confirmación en SyncWorker)
    addLog(`[Retrofit] POST /api/inspections/sync completado exitosamente. Confirmación enviada a cliente móvil.`, "network");

    // Confirmación en el cliente móvil: Actualizar estado de Room a SYNCED
    responseList.forEach(res => {
        addLog(`[Room Database] Confirmación recibida. local_id: ${res.localId} actualizado de PENDING a SYNCED (remote_id: ${res.remoteId})`, "database");
    });

    refreshServerView();
}

// --- ACTUALIZAR CONTADORES MÓVILES ---
function updateOfflineCounters() {
    offlineQueueCount.textContent = localOfflineQueue.length;
    serverPendingReports.textContent = localOfflineQueue.length;
}

// --- RENDERIZAR TABLA Y CONTADORES CENTRALES ---
function refreshServerView() {
    serverTotalReports.textContent = serverReports.length;
    
    // Calcular confianza promedio
    if (serverReports.length > 0) {
        const sum = serverReports.reduce((acc, curr) => acc + curr.inferenceConfidence, 0);
        const avg = Math.round((sum / serverReports.length) * 100);
        serverAvgConfidence.textContent = `${avg}%`;
    } else {
        serverAvgConfidence.textContent = "0%";
    }

    // Renderizar filas de la tabla
    if (serverReports.length === 0) {
        reportTableBody.innerHTML = `
            <tr class="empty-row">
                <td colspan="6">Esperando sincronizaciones entrantes de dispositivos...</td>
            </tr>
        `;
        return;
    }

    reportTableBody.innerHTML = serverReports.map(rep => `
        <tr>
            <td style="font-family: var(--font-mono); font-weight: 700; color: var(--accent-teal);">#${rep.id}</td>
            <td style="font-family: var(--font-mono); color: var(--text-secondary);">#${rep.localId}</td>
            <td>
                <div style="font-weight: 600;">${rep.inferenceLabel}</div>
                <div style="font-size: 10px; color: var(--text-secondary);">Confianza: ${Math.round(rep.inferenceConfidence * 100)}%</div>
            </td>
            <td style="font-family: var(--font-mono); font-size: 11px;">${rep.latitude.toFixed(4)}, ${rep.longitude.toFixed(4)}</td>
            <td style="color: var(--text-secondary);">${rep.createdAt}</td>
            <td>
                <span class="badge-status synced">SYNCED</span>
            </td>
        </tr>
    `).join("");
}

// --- MANEJO DE CONSOLA DE LOGS ---
function addLog(message, type = "system") {
    const logLine = document.createElement("div");
    logLine.className = `log-line ${type}`;
    
    const time = new Date().toTimeString().split(' ')[0];
    logLine.textContent = `[${time}] ${message}`;
    
    consoleLogs.appendChild(logLine);
    consoleLogs.scrollTop = consoleLogs.scrollHeight;
}

// --- LIMPIAR CONSOLA ---
btnClearLogs.addEventListener("click", () => {
    consoleLogs.innerHTML = `<div class="log-line system">[SYSTEM] Terminal de logs reiniciada.</div>`;
});

// --- ARRANQUE ---
window.onload = init;
