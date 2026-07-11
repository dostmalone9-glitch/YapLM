package com.example.yaplm

import android.content.Context
import java.io.File

object GemmaModelProvisioner {
    const val EMBEDDER_FILE = "bert_embedder.tflite"

    /** MediaPipe-ready filenames (from download script or Hugging Face). */
    val KNOWN_LLM_FILES = listOf(
        "gemma-1.1-2b-it-cpu-int4.bin",
        "gemma2_q8_multi-prefill-seq_ekv1280.task",
        "Gemma2-2B-IT_multi-prefill-seq_q8_ekv1280.task",
        "gemma_2_2b_int4.task",
    )

    private const val DEVICE_LLM_DIR = "/data/local/tmp/llm"

    fun modelsDir(context: Context): File =
        File(context.filesDir, "models").apply { mkdirs() }

    fun llmModelFile(context: Context): File =
        File(modelsDir(context), KNOWN_LLM_FILES.first())

    fun embedderFile(context: Context): File =
        File(modelsDir(context), EMBEDDER_FILE)

    fun ensureEmbedderFromAssets(context: Context) {
        val dest = embedderFile(context)
        if (dest.exists() && dest.length() > 0L) return
        context.assets.open(EMBEDDER_FILE).use { input ->
            dest.outputStream().use { output -> input.copyTo(output) }
        }
    }

    fun importLlmFromPath(sourcePath: String, context: Context): File {
        val src = File(sourcePath)
        val dest = File(modelsDir(context), src.name)
        src.copyTo(dest, overwrite = true)
        return dest
    }

    fun resolveLlmModel(context: Context): File? {
        val dir = modelsDir(context)

        // 1) Find the largest source file in /data/local/tmp/llm
        val deviceDir = File(DEVICE_LLM_DIR)
        var deviceSourceFile: File? = null
        if (deviceDir.isDirectory) {
            deviceSourceFile = deviceDir.listFiles()
                ?.filter { it.isFile && it.length() > 0L && (it.name.endsWith(".task") || it.name.endsWith(".bin")) }
                ?.maxByOrNull { it.length() }
        }

        // 2) Check if we already have a valid local model
        for (name in KNOWN_LLM_FILES) {
            val local = File(dir, name)
            if (local.exists() && local.length() > 0L) {
                if (deviceSourceFile != null && deviceSourceFile.name == local.name) {
                    if (local.length() == deviceSourceFile.length()) {
                        return local
                    }
                    // Sizes mismatch - will fall through to copy it again
                } else {
                    // No matching device source file. Ensure it is not truncated (most models are >1GB)
                    if (local.length() > 1_000_000_000L) {
                        return local
                    }
                }
            }
        }

        // 3) Copy from deviceDir if available and valid
        if (deviceSourceFile != null) {
            val dest = File(dir, deviceSourceFile.name)
            if (!dest.exists() || dest.length() != deviceSourceFile.length()) {
                // Delete existing incomplete/different models first to clear space
                dir.listFiles()?.forEach {
                    if (it.name.endsWith(".bin") || it.name.endsWith(".task")) {
                        it.delete()
                    }
                }
                deviceSourceFile.copyTo(dest, overwrite = true)
            }
            return dest
        }

        return null
    }

    fun missingModelHint(): String =
        "Offline chat needs a Gemma .task/.bin file (~1.3 GB).\n\n" +
            "On your PC (one time):\n" +
            "1. python scripts/download_gemma_model.py --size small\n" +
            "2. .\\scripts\\setup_offline.ps1\n\n" +
            "Or tap the folder icon and pick the model file on your phone."
}
