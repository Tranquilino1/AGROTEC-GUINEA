package com.agrotec.app.data.local.ai;

import android.content.Context;
import android.content.res.AssetFileDescriptor;
import android.graphics.Bitmap;
import android.util.Log;

import org.tensorflow.lite.Interpreter;

import java.io.BufferedReader;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.MappedByteBuffer;
import java.nio.channels.FileChannel;
import java.util.ArrayList;
import java.util.List;

/**
 * Motor de Inteligencia Artificial Local (Edge AI) para el proyecto Agrotec.
 * Carga el modelo de TensorFlow Lite (.tflite) y ejecuta inferencias visuales en tiempo real.
 * Utiliza memoria mapeada de archivos (MappedByteBuffer) para optimizar la carga del modelo sin latencia.
 */
public class TFLiteClassifier implements AutoCloseable {

    private static final String TAG = "TFLiteClassifier";
    
    // Configuración estándar para modelos de clasificación MobileNetV2 / EfficientNet
    private static final int INPUT_SIZE = 224; // Dimensiones esperadas del modelo (224x224 píxeles)
    private static final int PIXEL_SIZE = 3;   // RGB (3 canales)
    private static final float IMAGE_MEAN = 127.5f;
    private static final float IMAGE_STD = 127.5f;

    private Interpreter interpreter;
    private List<String> labelList;
    private final ByteBuffer inputBuffer;
    private final float[][] outputArray;

    /**
     * Inicializa el clasificador local cargando el modelo y las etiquetas desde la carpeta de assets.
     */
    public TFLiteClassifier(Context context, String modelPath, String labelPath) throws IOException {
        // Cargar modelo mapeado en memoria (Zero-copy loading)
        MappedByteBuffer modelBuffer = loadModelFile(context, modelPath);
        
        // Inicializar opciones de TFLite (Uso de CPU con hilos optimizados, o GPU Delegate si se requiere)
        Interpreter.Options options = new Interpreter.Options();
        options.setNumThreads(4); // Configura 4 hilos para acelerar inferencia en CPUs multinúcleo de dispositivos
        
        this.interpreter = new Interpreter(modelBuffer, options);
        this.labelList = loadLabelList(context, labelPath);

        // Pre-alojar el buffer de entrada para evitar recolector de basura (GC) en loops de análisis continuos
        this.inputBuffer = ByteBuffer.allocateDirect(4 * INPUT_SIZE * INPUT_SIZE * PIXEL_SIZE); // 4 bytes por float
        this.inputBuffer.order(ByteOrder.nativeOrder());
        
        // El modelo devuelve un array bidimensional [1][NumeroDeClases]
        this.outputArray = new float[1][labelList.size()];
        
        Log.i(TAG, "Modelo TFLite y etiquetas cargados con éxito. Clases: " + labelList.size());
    }

    /**
     * Ejecuta la inferencia en un Bitmap de imagen.
     * Esta operación es síncrona y DEBE ejecutarse en un hilo secundario (Executor) para no colgar la UI.
     */
    public synchronized ClassificationResult classifyImage(Bitmap bitmap) {
        if (interpreter == null) {
            throw new IllegalStateException("El clasificador TFLite ha sido cerrado.");
        }

        // 1. Pre-procesar la imagen
        preprocessBitmap(bitmap);

        // 2. Ejecutar inferencia local (Edge AI)
        long startTime = System.currentTimeMillis();
        interpreter.run(inputBuffer, outputArray);
        long endTime = System.currentTimeMillis();
        Log.d(TAG, "Inferencia completada en " + (endTime - startTime) + " ms");

        // 3. Post-procesar los resultados para encontrar el más probable
        return postprocessResults();
    }

    /**
     * Normaliza los píxeles del Bitmap y los copia al buffer de entrada directo de TFLite.
     */
    private void preprocessBitmap(Bitmap bitmap) {
        if (bitmap == null) return;
        
        inputBuffer.rewind();
        
        // Redimensionar el Bitmap al tamaño de entrada esperado
        Bitmap resizedBitmap = Bitmap.createScaledBitmap(bitmap, INPUT_SIZE, INPUT_SIZE, true);
        
        int[] intValues = new int[INPUT_SIZE * INPUT_SIZE];
        resizedBitmap.getPixels(intValues, 0, resizedBitmap.getWidth(), 0, 0, resizedBitmap.getWidth(), resizedBitmap.getHeight());

        int pixel = 0;
        for (int i = 0; i < INPUT_SIZE; ++i) {
            for (int j = 0; j < INPUT_SIZE; ++j) {
                final int val = intValues[pixel++];
                // Extraer canales de color RGB y normalizar a float en el rango [-1, 1] o [0, 1] según configuración del modelo
                inputBuffer.putFloat((((val >> 16) & 0xFF) - IMAGE_MEAN) / IMAGE_STD);
                inputBuffer.putFloat((((val >> 8) & 0xFF) - IMAGE_MEAN) / IMAGE_STD);
                inputBuffer.putFloat(((val & 0xFF) - IMAGE_MEAN) / IMAGE_STD);
            }
        }
    }

    /**
     * Encuentra la etiqueta con el valor de confianza más alto.
     */
    private ClassificationResult postprocessResults() {
        int maxIndex = -1;
        float maxConfidence = -1.0f;

        // Búsqueda lineal del máximo (ArgMax)
        for (int i = 0; i < labelList.size(); i++) {
            float confidence = outputArray[0][i];
            if (confidence > maxConfidence) {
                maxConfidence = confidence;
                maxIndex = i;
            }
        }

        String label = (maxIndex != -1) ? labelList.get(maxIndex) : "Desconocido";
        return new ClassificationResult(label, maxConfidence);
    }

    /**
     * Carga el archivo .tflite desde la carpeta de assets mapeándolo directamente a memoria RAM.
     */
    private MappedByteBuffer loadModelFile(Context context, String modelPath) throws IOException {
        AssetFileDescriptor fileDescriptor = context.getAssets().openFd(modelPath);
        FileInputStream inputStream = new FileInputStream(fileDescriptor.getFileDescriptor());
        FileChannel fileChannel = inputStream.getChannel();
        long startOffset = fileDescriptor.getStartOffset();
        long declaredLength = fileDescriptor.getDeclaredLength();
        return fileChannel.map(FileChannel.MapMode.READ_ONLY, startOffset, declaredLength);
    }

    /**
     * Lee la lista de etiquetas de texto desde un archivo plano en assets.
     */
    private List<String> loadLabelList(Context context, String labelPath) throws IOException {
        List<String> labels = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(context.getAssets().open(labelPath)))) {
            String line;
            while ((line = reader.readLine()) != null) {
                labels.add(line.trim());
            }
        }
        return labels;
    }

    /**
     * Cierra de manera segura el intérprete de TensorFlow Lite para liberar recursos de hardware (GPU/NPU/CPU).
     */
    @Override
    public void close() {
        if (interpreter != null) {
            interpreter.close();
            interpreter = null;
            Log.i(TAG, "Intérprete TFLite cerrado correctamente.");
        }
    }
}
