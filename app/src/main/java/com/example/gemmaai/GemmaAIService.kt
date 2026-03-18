package com.example.gemmaai

import android.content.Context
import android.util.Log
import com.google.mediapipe.tasks.genai.llminference.LlmInference
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Offline AI Service using Google MediaPipe LLM Inference (Gemma 2B on-device).
 *
 * SETUP — One time only:
 * 1. Download the Gemma 2B model file (gemma-2b-it-cpu-int4.bin) from:
 *    https://www.kaggle.com/models/google/gemma/tfLite/gemma-2b-it-cpu-int4
 *    (Free, requires Kaggle login)
 * 2. Place the file at: app/src/main/assets/gemma-2b-it-cpu-int4.bin
 *    OR push it to the device: adb push gemma-2b-it-cpu-int4.bin /data/local/tmp/
 *
 * Model size: ~1.3 GB  |  RAM needed: ~2 GB  |  Works offline: ✅
 */
object GemmaAIService {

    private const val TAG = "GemmaAIService"

    // Path inside app's files dir after first-launch copy, or direct assets path
    private const val MODEL_FILENAME = "gemma-2b-it-cpu-int4.bin"

    private var llmInference: LlmInference? = null
    private var isInitialized = false
    private var initError: String? = null

    // Callback for streaming results
    private var partialResultListener: ((String, Boolean) -> Unit)? = null

    /**
     * Initialize the LLM. Call once from a coroutine (it's slow ~5-10s first time).
     */
    suspend fun initialize(context: Context): Boolean = withContext(Dispatchers.IO) {
        if (isInitialized) return@withContext true

        try {
            val modelPath = getModelPath(context)
            if (modelPath == null) {
                initError = "Model file not found.\n\nPlease download:\ngemma-2b-it-cpu-int4.bin\nfrom kaggle.com/models/google/gemma\n\nThen place it in:\napp/src/main/assets/"
                Log.e(TAG, "Model file missing")
                return@withContext false
            }

            val options = LlmInference.LlmInferenceOptions.builder()
                .setModelPath(modelPath)
                .setMaxTokens(1024)
                .setTopK(40)
                .setTemperature(0.8f)
                .setRandomSeed(101)
                .setResultListener { result, done ->
                    partialResultListener?.invoke(result, done)
                }
                .build()

            llmInference = LlmInference.createFromOptions(context, options)
            isInitialized = true
            Log.d(TAG, "Gemma model loaded successfully")
            true
        } catch (e: Exception) {
            initError = "Failed to load model: ${e.message}"
            Log.e(TAG, "Init error", e)
            false
        }
    }

    /**
     * Generate a response. Returns streamed text as a single string.
     */
    suspend fun generate(
        systemPrompt: String,
        userMessage: String
    ): String = withContext(Dispatchers.Default) {
        if (!isInitialized || llmInference == null) {
            return@withContext initError ?: "⚠️ AI not initialized. Please restart the app."
        }
        try {
            // Gemma instruction-tuned prompt format
            val prompt = buildGemmaPrompt(systemPrompt, userMessage)
            llmInference!!.generateResponse(prompt)
        } catch (e: Exception) {
            "⚠️ Generation error: ${e.message}"
        }
    }

    /**
     * Streaming variant — calls onToken for each new token.
     */
    fun generateStreaming(
        systemPrompt: String,
        userMessage: String,
        onToken: (String, Boolean) -> Unit
    ) {
        if (!isInitialized || llmInference == null) {
            onToken(initError ?: "⚠️ AI not initialized.", true)
            return
        }
        try {
            val prompt = buildGemmaPrompt(systemPrompt, userMessage)
            partialResultListener = onToken
            llmInference!!.generateResponseAsync(prompt)
        } catch (e: Exception) {
            onToken("⚠️ Error: ${e.message}", true)
        }
    }

    fun getInitError() = initError
    fun isReady() = isInitialized

    private fun getModelPath(context: Context): String? {
        // Check 1: app's internal files dir (copied on first launch)
        val internalFile = java.io.File(context.filesDir, MODEL_FILENAME)
        if (internalFile.exists()) return internalFile.absolutePath

        // Check 2: assets folder
        return try {
            val assetFd = context.assets.openFd(MODEL_FILENAME)
            assetFd.close()
            // Copy from assets to files dir for MediaPipe (needs a real file path)
            copyAssetToFiles(context, MODEL_FILENAME)
            java.io.File(context.filesDir, MODEL_FILENAME).absolutePath
        } catch (e: Exception) {
            // Check 3: SD card / Downloads fallback
            val sdPath = "/sdcard/Download/$MODEL_FILENAME"
            if (java.io.File(sdPath).exists()) sdPath else null
        }
    }

    private fun copyAssetToFiles(context: Context, filename: String) {
        val dest = java.io.File(context.filesDir, filename)
        if (dest.exists()) return
        context.assets.open(filename).use { input ->
            dest.outputStream().use { output -> input.copyTo(output) }
        }
    }

    /**
     * Gemma instruction-tuned format:
     * <start_of_turn>user\n{prompt}<end_of_turn>\n<start_of_turn>model\n
     */
    private fun buildGemmaPrompt(system: String, user: String): String {
        val combined = if (system.isBlank()) user else "$system\n\n$user"
        return "<start_of_turn>user\n$combined<end_of_turn>\n<start_of_turn>model\n"
    }

    fun release() {
        llmInference?.close()
        llmInference = null
        isInitialized = false
    }
}
