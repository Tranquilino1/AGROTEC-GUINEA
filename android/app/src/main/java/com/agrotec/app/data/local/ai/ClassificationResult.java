package com.agrotec.app.data.local.ai;

/**
 * Representa el resultado de la inferencia ejecutada en el dispositivo local (Edge AI).
 */
public class ClassificationResult {
    private final String label;
    private final float confidence;

    public ClassificationResult(String label, float confidence) {
        this.label = label;
        this.confidence = confidence;
    }

    public String getLabel() {
        return label;
    }

    public float getConfidence() {
        return confidence;
    }

    @Override
    public String toString() {
        return String.format("Result: %s (%.2f%%)", label, confidence * 100);
    }
}
