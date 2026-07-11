package com.example.yaplm

import android.content.Context
import com.google.mediapipe.tasks.core.BaseOptions
import com.google.mediapipe.tasks.text.textembedder.TextEmbedder
import com.google.mediapipe.tasks.text.textembedder.TextEmbedder.TextEmbedderOptions
import java.io.Closeable

class TextEmbeddingEngine(private val context: Context) : Closeable {
    private var textEmbedder: TextEmbedder? = null

    fun load(modelPath: String) {
        close()
        val baseOptions = BaseOptions.builder()
            .setModelAssetPath(modelPath) 
            .build()
        val options = TextEmbedderOptions.builder()
            .setBaseOptions(baseOptions)
            .build()
        textEmbedder = TextEmbedder.createFromOptions(context, options)
    }

    fun embed(text: String): FloatArray {
        val embedder = textEmbedder ?: throw IllegalStateException("Embedder not loaded")
        val result = embedder.embed(text)
        return result.embeddingResult().embeddings().first().floatEmbedding()
    }

    override fun close() {
        textEmbedder?.close()
        textEmbedder = null
    }
}
