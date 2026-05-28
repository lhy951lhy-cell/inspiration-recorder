package com.example.inspirationrecorder.util

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.media.MediaRecorder
import android.os.Build
import androidx.core.content.ContextCompat
import java.io.File
import java.io.IOException

/**
 * 音频录制工具类
 *
 * 使用 Android MediaRecorder API 进行录音。
 * 需要在 AndroidManifest.xml 中声明 RECORD_AUDIO 权限。
 */
class AudioRecorder(private val context: Context) {

    private var mediaRecorder: MediaRecorder? = null
    private var outputFile: File? = null
    private var startTime: Long = 0

    val isRecording: Boolean
        get() = mediaRecorder != null

    val currentDuration: Int
        get() = if (isRecording) {
            ((System.currentTimeMillis() - startTime) / 1000).toInt()
        } else 0

    /**
     * 检查录音权限
     */
    fun hasPermission(): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                context, Manifest.permission.RECORD_AUDIO
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            ContextCompat.checkSelfPermission(
                context, Manifest.permission.RECORD_AUDIO
            ) == PackageManager.PERMISSION_GRANTED
        }
    }

    /**
     * 开始录音
     * @return 录音输出文件路径，失败返回 null
     */
    @Throws(IOException::class, SecurityException::class)
    fun startRecording(): File? {
        if (!hasPermission()) {
            throw SecurityException("没有录音权限")
        }

        stopRecording() // 确保之前的录音已停止

        val fileName = "audio_${System.currentTimeMillis()}.m4a"
        outputFile = File(context.externalCacheDir, fileName)

        mediaRecorder = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            MediaRecorder(context)
        } else {
            @Suppress("DEPRECATION")
            MediaRecorder()
        }

        mediaRecorder?.apply {
            setAudioSource(MediaRecorder.AudioSource.MIC)
            setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
            setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
            setAudioSamplingRate(44100)
            setAudioBitRate(96000)
            setOutputFile(outputFile?.absolutePath)

            try {
                prepare()
                start()
                startTime = System.currentTimeMillis()
            } catch (e: IOException) {
                release()
                throw e
            }
        }

        return outputFile
    }

    /**
     * 停止录音
     * @return 录音文件路径，如果未在录音返回 null
     */
    fun stopRecording(): String? {
        val file = outputFile?.absolutePath
        try {
            mediaRecorder?.apply {
                try {
                    stop()
                } catch (e: IllegalStateException) {
                    // 可能已经在停止状态，忽略
                }
                release()
            }
        } catch (e: Exception) {
            // 释放资源时忽略异常
        } finally {
            mediaRecorder = null
            outputFile = null
        }
        return file
    }

    /**
     * 取消录音（删除已录制的文件）
     */
    fun cancelRecording() {
        val file = stopRecording()
        file?.let { File(it).delete() }
    }

    /**
     * 获取录音文件大小（字节）
     */
    fun getFileSize(filePath: String): Long {
        return File(filePath).length()
    }
}
