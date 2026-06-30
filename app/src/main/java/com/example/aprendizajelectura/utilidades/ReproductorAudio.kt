package com.example.aprendizajelectura.utilidades

import android.content.Context
import android.media.MediaPlayer
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import java.text.Normalizer

class ReproductorAudio(
    private val context: Context
) {
    private var mediaPlayer: MediaPlayer? = null
    private val preferencias = PreferenciasManager(context)
    
    // Estado reactivo para Compose
    var estaReproduciendo by mutableStateOf(false)
        private set

    // Callback para notificar cuando termina el audio
    var onCompletion: (() -> Unit)? = null

    fun reproducir(texto: String, esInstruccion: Boolean = false): Boolean {
        if (esInstruccion && !preferencias.audiosHabilitados) return false

        detener()

        val nombreArchivo = when (texto.uppercase()) {
            "Ñ" -> "n_enye"
            "ÑA" -> "na_enye"
            "ÑE" -> "ne_enye"
            "ÑI" -> "ni_enye"
            "ÑO" -> "no_enye"
            "ÑU" -> "nu_enye"
            "DO" -> "d_o"
            "CEBRA" -> "ceb_ra"
            "GUE" -> "gue"
            "GUI" -> "gui"
            "QUE" -> "que"
            "QUI" -> "qui"
            else -> {
                val normalized = Normalizer.normalize(texto.lowercase().trim(), Normalizer.Form.NFD)
                normalized.replace(Regex("\\p{InCombiningDiacriticalMarks}+"), "")
                    .replace("→", "")
                    .replace("↓", "")
                    .trim()
                    .replace(" ", "_")
                    .replace(".", "")
                    .replace(",", "")
                    .replace("¿", "")
                    .replace("?", "")
                    .replace("¡", "")
                    .replace("!", "")
            }
        }

        val resId = context.resources.getIdentifier(nombreArchivo, "raw", context.packageName)

        return if (resId != 0) {
            mediaPlayer = MediaPlayer.create(context, resId)
            estaReproduciendo = true
            mediaPlayer?.setOnCompletionListener { 
                it.release()
                if (mediaPlayer == it) {
                    mediaPlayer = null
                    estaReproduciendo = false
                    onCompletion?.invoke()
                }
            }
            mediaPlayer?.start()
            true
        } else {
            false
        }
    }

    fun pausar() {
        mediaPlayer?.let {
            if (it.isPlaying) {
                it.pause()
                estaReproduciendo = false
            }
        }
    }

    fun reanudar() {
        mediaPlayer?.let {
            if (!it.isPlaying) {
                it.start()
                estaReproduciendo = true
            }
        }
    }

    fun detener() {
        try {
            mediaPlayer?.let {
                if (it.isPlaying) it.stop()
                it.release()
            }
        } catch (e: Exception) {
        } finally {
            mediaPlayer = null
            estaReproduciendo = false
        }
    }
}