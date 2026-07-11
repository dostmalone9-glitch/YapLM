package com.example.yaplm

import android.content.Context
import android.net.Uri

object DocumentParser {
    fun extractText(context: Context, uri: Uri): String? {
        val contentResolver = context.contentResolver
        val mimeType = contentResolver.getType(uri) ?: ""
        val path = uri.path?.lowercase() ?: ""

        if (mimeType == "application/pdf" || path.endsWith(".pdf")) {
            return null // PDF indexing can be added later; use .txt for now
        }

        return try {
            contentResolver.openInputStream(uri)?.use { stream ->
                stream.bufferedReader().readText()
            }
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }
}
