package com.agrotec.app.config;

/**
 * Configuration helper class for Groq API integration.
 * Users can update the API key and model properties here.
 */
public class GroqConfig {
    // TODO: Replace this placeholder with a valid Groq API key
    public static final String GROQ_API_KEY = "YOUR_GROQ_API_KEY_HERE";
    
    // Default recommended vision model for offline/hybrid inference
    public static final String GROQ_MODEL = "llama-3.2-11b-vision-preview";
    
    // Standard endpoint URL for OpenAI-compatible chat completion
    public static final String GROQ_API_URL = "https://api.groq.com/openai/v1/chat/completions";
}
