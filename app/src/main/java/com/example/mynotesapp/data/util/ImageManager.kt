package com.example.mynotesapp.data.util

import android.content.Context
import android.net.Uri
import java.io.File
import java.io.FileOutputStream
import java.io.InputStream
import java.util.UUID

class ImageManager(private val context: Context) {

    private val imagesDir: File by lazy {
        File(context.filesDir, "images").apply {
            if (!exists()) mkdirs()
        }
    }

    fun saveImageFromUri(uri: Uri): String? {
        return try {
            val inputStream: InputStream? = context.contentResolver.openInputStream(uri)
            inputStream?.use { stream ->
                val fileName = "${UUID.randomUUID()}.jpg"
                val file = File(imagesDir, fileName)
                val outputStream = FileOutputStream(file)
                
                stream.copyTo(outputStream)
                outputStream.close()
                
                file.absolutePath
            }
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    fun getImageFile(imagePath: String): File? {
        val file = File(imagePath)
        return if (file.exists()) file else null
    }
}
