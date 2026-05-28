package com.example.inspirationrecorder.util

import android.content.Context
import android.net.Uri
import androidx.core.content.FileProvider
import java.io.File
import java.text.SimpleDateFormat
import java.util.*

/**
 * 拍照工具类
 *
 * 使用 Android CameraX 或系统相机进行拍照。
 * 需要在 AndroidManifest.xml 中声明 CAMERA 权限，
 * 并在 <application> 中配置 FileProvider。
 */
object ImageCaptureUtil {

    private const val AUTHORITY_SUFFIX = ".fileprovider"

    /**
     * 创建拍照用的临时文件
     */
    fun createPhotoFile(context: Context): File {
        val timeStamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())
        val fileName = "IMG_${timeStamp}.jpg"
        val storageDir = File(context.externalCacheDir, "photos").apply {
            if (!exists()) mkdirs()
        }
        return File(storageDir, fileName)
    }

    /**
     * 为拍照文件创建 FileProvider URI
     */
    fun createPhotoUri(context: Context, photoFile: File): Uri {
        return FileProvider.getUriForFile(
            context,
            "${context.packageName}$AUTHORITY_SUFFIX",
            photoFile
        )
    }

    /**
     * 获取所有已保存的照片文件
     */
    fun getSavedPhotos(context: Context): List<File> {
        val photosDir = File(context.externalCacheDir, "photos")
        if (!photosDir.exists()) return emptyList()
        return photosDir.listFiles { file ->
            file.isFile && file.name.startsWith("IMG_") && file.name.endsWith(".jpg")
        }?.sortedByDescending { it.lastModified() } ?: emptyList()
    }

    /**
     * 删除指定照片
     */
    fun deletePhoto(filePath: String): Boolean {
        return try {
            File(filePath).delete()
        } catch (e: Exception) {
            false
        }
    }

    /**
     * 获取照片存储目录
     */
    fun getPhotosDir(context: Context): File {
        return File(context.externalCacheDir, "photos").apply {
            if (!exists()) mkdirs()
        }
    }
}
