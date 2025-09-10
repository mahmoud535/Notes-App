package com.example.mynotesapp.presentation.util

import android.content.Context
import android.net.Uri
import androidx.core.content.FileProvider
import com.example.mynotesapp.data.util.ImageManager
import java.io.File

class ImagePickerManager(
    private val context: Context,
    val onImageSelected: (String?) -> Unit
) {
    val imageManager = ImageManager(context)
    var tempImageFile: File? = null

    fun createTempImageFile(): Uri? {
        return try {
            val imagesDir = File(context.filesDir, "temp_images").apply {
                if (!exists()) mkdirs()
            }
            tempImageFile = File(imagesDir, "temp_camera_${System.currentTimeMillis()}.jpg")
            FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                tempImageFile!!
            )
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    fun cleanupTempFile() {
        tempImageFile?.let { file ->
            if (file.exists()) {
                file.delete()
            }
        }
        tempImageFile = null
    }

}
