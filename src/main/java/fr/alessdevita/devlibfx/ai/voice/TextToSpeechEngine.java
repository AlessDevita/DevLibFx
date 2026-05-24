package fr.alessdevita.devlibfx.ai.voice;

/**
 * Text-to-speech abstraction (Jarvis-like assistants).
 * Provide your own implementation (MaryTTS, cloud provider, etc.).
 */
public interface TextToSpeechEngine {
    /**
     * Synthesize speech audio from text.
     * The returned audio format is implementation-defined.
     */
    byte[] synthesize(String text) throws Exception;
}

