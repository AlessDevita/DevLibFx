package fr.alessdevita.devlibfx.ai.voice;

/**
 * Speech-to-text abstraction (Jarvis-like assistants).
 * Provide your own implementation (Vosk, Whisper, cloud provider, etc.).
 */
public interface SpeechToTextEngine {
    /**
     * Convert raw audio bytes to text.
     * The audio format (PCM/WAV/etc.) is implementation-defined.
     */
    String transcribe(byte[] audioBytes) throws Exception;
}

