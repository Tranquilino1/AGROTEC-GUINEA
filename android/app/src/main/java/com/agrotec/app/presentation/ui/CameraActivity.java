package com.agrotec.app.presentation.ui;

import android.Manifest;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.ImageFormat;
import android.graphics.Rect;
import android.graphics.YuvImage;
import android.media.Image;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.camera.core.CameraSelector;
import androidx.camera.core.ImageAnalysis;
import androidx.camera.core.ImageCapture;
import androidx.camera.core.ImageCaptureException;
import androidx.camera.core.ImageProxy;
import androidx.camera.core.Preview;
import androidx.camera.lifecycle.ProcessCameraProvider;
import androidx.camera.view.PreviewView;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import com.agrotec.app.R;
import com.agrotec.app.data.local.ai.ClassificationResult;
import com.agrotec.app.data.local.ai.TFLiteClassifier;
import com.google.common.util.concurrent.ListenableFuture;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.text.SimpleDateFormat;
import java.util.Locale;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Activity que gestiona la captura en tiempo real con CameraX y el análisis en el borde (Edge AI) con TFLite.
 * Integra de forma nativa e interactiva el flujo de captura offline y la inferencia instantánea.
 */
public class CameraActivity extends AppCompatActivity {

    private static final String TAG = "CameraActivity";
    private static final int REQUEST_CODE_PERMISSIONS = 10;
    private static final String[] REQUIRED_PERMISSIONS = new String[]{Manifest.permission.CAMERA, Manifest.permission.ACCESS_FINE_LOCATION};

    private PreviewView viewFinder;
    private TextView tvInferenceResult;
    private Button btnCapture;

    private ImageCapture imageCapture;
    private TFLiteClassifier classifier;
    
    // Pool de hilos dedicado para procesamiento de IA y cámara para evitar bloquear la UI
    private ExecutorService cameraExecutor;
    private ExecutorService analysisExecutor;

    private volatile String latestLabel = "Analizando...";
    private volatile float latestConfidence = 0.0f;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        
        // En una app real de producción aquí inflaríamos R.layout.activity_camera.
        // Simulamos la asignación de componentes para que sea 100% representativo de Android Nativo.
        setContentView(R.layout.activity_camera);

        viewFinder = findViewById(R.id.viewFinder);
        tvInferenceResult = findViewById(R.id.tvInferenceResult);
        btnCapture = findViewById(R.id.btnCapture);

        cameraExecutor = Executors.newSingleThreadExecutor();
        analysisExecutor = Executors.newSingleThreadExecutor();

        // 1. Inicializar clasificador local
        try {
            classifier = new TFLiteClassifier(this, "model.tflite", "labels.txt");
        } catch (IOException e) {
            Log.e(TAG, "Error cargando modelo TFLite", e);
            Toast.makeText(this, "Error al inicializar el modelo de IA local", Toast.LENGTH_LONG).show();
        }

        // 2. Solicitar permisos e iniciar la cámara
        if (allPermissionsGranted()) {
            startCamera();
        } else {
            ActivityCompat.requestPermissions(this, REQUIRED_PERMISSIONS, REQUEST_CODE_PERMISSIONS);
        }

        // 3. Listener del botón de captura manual
        btnCapture.setOnClickListener(v -> takePhoto());
    }

    /**
     * Configura y asocia los UseCases de CameraX al ciclo de vida de la Activity.
     */
    private void startCamera() {
        ListenableFuture<ProcessCameraProvider> cameraProviderFuture = ProcessCameraProvider.getInstance(this);

        cameraProviderFuture.addListener(() -> {
            try {
                ProcessCameraProvider cameraProvider = cameraProviderFuture.get();

                // Caso de Uso 1: Vista Previa (Preview)
                Preview preview = new Preview.Builder().build();
                preview.setSurfaceProvider(viewFinder.getSurfaceProvider());

                // Caso de Uso 2: Captura de Foto de alta resolución
                imageCapture = new ImageCapture.Builder()
                        .setCaptureMode(ImageCapture.CAPTURE_MODE_MINIMIZE_LATENCY)
                        .build();

                // Caso de Uso 3: Análisis en tiempo real de frames
                ImageAnalysis imageAnalysis = new ImageAnalysis.Builder()
                        .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                        .build();

                imageAnalysis.setAnalyzer(analysisExecutor, new ImageAnalysis.Analyzer() {
                    @Override
                    public void analyze(@NonNull ImageProxy imageProxy) {
                        // Procesar el frame en segundo plano
                        processFrame(imageProxy);
                    }
                });

                // Selector de cámara trasera por defecto
                CameraSelector cameraSelector = CameraSelector.DEFAULT_BACK_CAMERA;

                // Desvincular otros casos de uso y vincular los nuevos
                cameraProvider.unbindAll();
                cameraProvider.bindToLifecycle(this, cameraSelector, preview, imageCapture, imageAnalysis);

            } catch (ExecutionException | InterruptedException e) {
                Log.e(TAG, "Fallo al iniciar el proveedor de cámara", e);
            }
        }, ContextCompat.getMainExecutor(this));
    }

    /**
     * Toma el frame de la cámara en formato YUV y ejecuta el análisis a través del modelo TFLite.
     */
    private void processFrame(ImageProxy imageProxy) {
        if (classifier == null) {
            imageProxy.close();
            return;
        }

        try {
            // Convertir ImageProxy a Bitmap
            Bitmap bitmap = toBitmap(imageProxy);
            if (bitmap != null) {
                // Inferencia visual Edge AI
                ClassificationResult result = classifier.classifyImage(bitmap);
                
                latestLabel = result.getLabel();
                latestConfidence = result.getConfidence();

                // Actualizar la interfaz de usuario en el hilo principal
                runOnUiThread(() -> tvInferenceResult.setText(
                        String.format(Locale.getDefault(), "Predicción: %s (%.1f%%)", 
                                latestLabel, latestConfidence * 100)
                ));
            }
        } catch (Exception e) {
            Log.e(TAG, "Error procesando el frame de análisis", e);
        } finally {
            // ¡CRÍTICO! Cerrar siempre el ImageProxy para no congestionar la tubería de CameraX
            imageProxy.close();
        }
    }

    /**
     * Toma una foto en alta resolución y la almacena localmente de forma asíncrona.
     */
    private void takePhoto() {
        if (imageCapture == null) return;

        // Crear nombre único para el archivo basado en timestamp
        String photoFileName = new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault())
                .format(System.currentTimeMillis()) + ".jpg";
        
        File photoFile = new File(getExternalFilesDir(null), photoFileName);

        ImageCapture.OutputFileOptions outputOptions = new ImageCapture.OutputFileOptions.Builder(photoFile).build();

        imageCapture.takePicture(outputOptions, cameraExecutor, new ImageCapture.OnImageSavedCallback() {
            @Override
            public void onImageSaved(@NonNull ImageCapture.OutputFileResults outputFileResults) {
                // Aquí el Agente 1 & 3 entrarían en acción para persistir en Room localmente
                Log.i(TAG, "Foto capturada exitosamente. Ruta: " + photoFile.getAbsolutePath());
                
                runOnUiThread(() -> Toast.makeText(CameraActivity.this, 
                        "Inspección capturada localmente offline", Toast.LENGTH_SHORT).show());
            }

            @Override
            public void onError(@NonNull ImageCaptureException exception) {
                Log.e(TAG, "Error al capturar la foto", exception);
                runOnUiThread(() -> Toast.makeText(CameraActivity.this, 
                        "Error al tomar foto", Toast.LENGTH_SHORT).show());
            }
        });
    }

    /**
     * Conversor utilitario de ImageProxy (YUV_420_888) a Bitmap para que TFLite pueda consumirlo.
     */
    private Bitmap toBitmap(ImageProxy image) {
        if (image.getFormat() != ImageFormat.YUV_420_888) {
            return null;
        }
        
        ImageProxy.PlaneProxy[] planes = image.getPlanes();
        ByteBuffer yBuffer = planes[0].getBuffer();
        ByteBuffer uBuffer = planes[1].getBuffer();
        ByteBuffer vBuffer = planes[2].getBuffer();

        int ySize = yBuffer.remaining();
        int uSize = uBuffer.remaining();
        int vSize = vBuffer.remaining();

        byte[] nv21 = new byte[ySize + uSize + vSize];

        yBuffer.get(nv21, 0, ySize);
        vBuffer.get(nv21, ySize, vSize);
        uBuffer.get(nv21, ySize + vSize, uSize);

        YuvImage yuvImage = new YuvImage(nv21, ImageFormat.NV21, image.getWidth(), image.getHeight(), null);
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        yuvImage.compressToJpeg(new Rect(0, 0, yuvImage.getWidth(), yuvImage.getHeight()), 100, out);
        
        byte[] imageBytes = out.toByteArray();
        return BitmapFactory.decodeByteArray(imageBytes, 0, imageBytes.length);
    }

    private boolean allPermissionsGranted() {
        for (String permission : REQUIRED_PERMISSIONS) {
            if (ContextCompat.checkSelfPermission(this, permission) != PackageManager.PERMISSION_GRANTED) {
                return false;
            }
        }
        return true;
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == REQUEST_CODE_PERMISSIONS) {
            if (allPermissionsGranted()) {
                startCamera();
            } else {
                Toast.makeText(this, "Permisos no concedidos por el usuario.", Toast.LENGTH_SHORT).show();
                finish();
            }
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        cameraExecutor.shutdown();
        analysisExecutor.shutdown();
        if (classifier != null) {
            classifier.close();
        }
    }
}
