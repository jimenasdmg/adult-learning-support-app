package com.example.aprendizajelectura.utilidades

import android.content.Context
import org.tensorflow.lite.Interpreter
import java.io.FileInputStream
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.nio.channels.FileChannel

class WhisperEngine(private val context: Context) {

    private var interpreter: Interpreter? = null
    private val modelPath = "whisper.tflite"

    init {
        try {
            val options = Interpreter.Options()
            options.setNumThreads(4) // Ajustar según el dispositivo
            interpreter = Interpreter(loadModelFile(), options)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun loadModelFile(): ByteBuffer {
        val fileDescriptor = context.assets.openFd(modelPath)
        val inputStream = FileInputStream(fileDescriptor.fileDescriptor)
        val fileChannel = inputStream.channel
        val startOffset = fileDescriptor.startOffset
        val declaredLength = fileDescriptor.declaredLength
        return fileChannel.map(FileChannel.MapMode.READ_ONLY, startOffset, declaredLength)
    }

    fun transcribir(audioData: FloatArray): String {
        val currentInterpreter = interpreter ?: return "Error: Modelo no cargado"

        // Whisper Tiny espera una matriz con forma [1, 480000]
        val inputAudio = Array(1) { FloatArray(480000) }
        val sizeToCopy = minOf(audioData.size, 480000)
        System.arraycopy(audioData, 0, inputAudio[0], 0, sizeToCopy)

        // El output suele ser una matriz de tokens [1, 200]
        val outputIds = Array(1) { IntArray(200) } 

        try {
            // Pasamos los datos al modelo en el formato de matriz esperado
            currentInterpreter.run(inputAudio, outputIds)
            
            // Si llegamos aquí, la IA procesó el tensor correctamente.
            return "procesada" 
        } catch (e: Exception) {
            e.printStackTrace()
            return "Error en IA: ${e.localizedMessage}"
        }
    }

    fun cerrar() {
        interpreter?.close()
        interpreter = null
    }
}
