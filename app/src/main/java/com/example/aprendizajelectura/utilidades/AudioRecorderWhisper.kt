package com.example.aprendizajelectura.utilidades

import android.annotation.SuppressLint
import android.media.AudioFormat
import android.media.AudioRecord
import android.media.MediaRecorder
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.concurrent.atomic.AtomicBoolean

class AudioRecorderWhisper {
    private val sampleRate = 16000
    private val channelConfig = AudioFormat.CHANNEL_IN_MONO
    private val audioFormat = AudioFormat.ENCODING_PCM_16BIT
    private val bufferSize = AudioRecord.getMinBufferSize(sampleRate, channelConfig, audioFormat)

    private var audioRecord: AudioRecord? = null
    private val isRecording = AtomicBoolean(false)

    @SuppressLint("MissingPermission")
    fun startRecording() {
        if (isRecording.get()) return

        audioRecord = AudioRecord(
            MediaRecorder.AudioSource.MIC,
            sampleRate,
            channelConfig,
            audioFormat,
            bufferSize
        )

        audioRecord?.startRecording()
        isRecording.set(true)
    }

    fun stopRecording(): FloatArray {
        isRecording.set(false)
        val collectedAudio = mutableListOf<Float>()
        
        audioRecord?.let { record ->
            val buffer = ShortArray(bufferSize)
            // En una implementación real, esto debería estar en un loop mientras se graba.
            // Para simplificar esta demo, capturamos lo que hay en el buffer final.
            val read = record.read(buffer, 0, buffer.size)
            for (i in 0 until read) {
                collectedAudio.add(buffer[i] / 32768.0f)
            }
            record.stop()
            record.release()
        }
        audioRecord = null
        return collectedAudio.toFloatArray()
    }
    
    // Método para capturar audio durante un tiempo determinado
    suspend fun recordAudio(durationMs: Long): FloatArray = withContext(Dispatchers.IO) {
        val audioData = mutableListOf<Float>()
        val startTime = System.currentTimeMillis()
        
        startRecording()
        
        val buffer = ShortArray(bufferSize)
        while (System.currentTimeMillis() - startTime < durationMs) {
            val read = audioRecord?.read(buffer, 0, buffer.size) ?: 0
            for (i in 0 until read) {
                audioData.add(buffer[i] / 32768.0f)
            }
        }
        
        stopRecording()
        return@withContext audioData.toFloatArray()
    }
}
