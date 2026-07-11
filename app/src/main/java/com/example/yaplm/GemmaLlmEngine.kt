package com.example.yaplm

import android.content.Context
import com.google.mediapipe.tasks.genai.llminference.LlmInference
import com.google.mediapipe.tasks.genai.llminference.ProgressListener
import java.io.Closeable

class GemmaLlmEngine(context: Context) : Closeable {
    private val appContext = context.applicationContext
    private var inference: LlmInference? = null

    @Synchronized
    fun load(modelPath: String, maxTokens: Int = 8192, maxTopK: Int = 40) {
        close()
        val options = LlmInference.LlmInferenceOptions.builder()
            .setModelPath(modelPath)
            .setMaxTokens(maxTokens)
            .setMaxTopK(maxTopK)
            .build()
        inference = LlmInference.createFromOptions(appContext, options)
    }

    fun isLoaded(): Boolean = inference != null

    fun generateResponseAsync(prompt: String, onPartial: (String, Boolean) -> Unit) {
        val engine = inference ?: error("Gemma model is not loaded")
        engine.generateResponseAsync(
            prompt,
            object : ProgressListener<String> {
                override fun run(partialResult: String, done: Boolean) {
                    onPartial(partialResult, done)
                }
            }
        )
    }

    override fun close() {
        try {
            inference?.close()
        } catch (e: Exception) {
            android.util.Log.e("GemmaLlmEngine", "Error closing LlmInference JNI engine: ${e.message}", e)
        } finally {
            inference = null
        }
    }
}
