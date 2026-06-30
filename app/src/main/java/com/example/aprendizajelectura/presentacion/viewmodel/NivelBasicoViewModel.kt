package com.example.aprendizajelectura.presentacion.viewmodel

import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import com.example.aprendizajelectura.datos.repositorio.ProgresoRepositorio
import com.example.aprendizajelectura.utilidades.Abecedario
import java.text.Normalizer

class NivelBasicoViewModel: ViewModel() {

    private val repositorio = ProgresoRepositorio()
    private var indice = 0
    private val mapaAciertos = mutableMapOf<Int, Int>()

    val letraActual = mutableStateOf(Abecedario.letras[indice])
    val aciertosLetraActual = mutableStateOf(0)
    val progreso = mutableStateOf(0)
    val totalLetras = Abecedario.letras.size

    init {
        cargarProgreso()
    }

    private fun cargarProgreso() {
        repositorio.obtenerProgreso { datos ->
            datos?.let {
                val nivelBasico = (it["nivelBasico"] as? Long)?.toInt() ?: 0
                progreso.value = nivelBasico
                
                val aciertosDetallados = it["aciertosDetalladosBasico"] as? Map<String, Any>
                aciertosDetallados?.forEach { (key, value) ->
                    mapaAciertos[key.toInt()] = (value as? Long)?.toInt() ?: 0
                }
                
                var primerIndiceIncompleto = -1
                for (i in 0 until totalLetras) {
                    if ((mapaAciertos[i] ?: 0) < 10) {
                        primerIndiceIncompleto = i
                        break
                    }
                }

                if (primerIndiceIncompleto != -1) {
                    indice = primerIndiceIncompleto
                    letraActual.value = Abecedario.letras[indice]
                    aciertosLetraActual.value = mapaAciertos[indice] ?: 0
                } else {
                    indice = totalLetras - 1
                    letraActual.value = Abecedario.letras[indice]
                    aciertosLetraActual.value = mapaAciertos[indice] ?: 10
                }
            }
        }
    }

    fun registrarAcierto(){
        aciertosLetraActual.value++
        mapaAciertos[indice] = aciertosLetraActual.value
        repositorio.guardarAciertosDetalladosBasico(mapaAciertos)

        if (aciertosLetraActual.value >= 10) {
            val letrasCompletadas = mapaAciertos.values.count { it >= 10 }
            progreso.value = letrasCompletadas
            repositorio.guardarProgresoBasico(progreso.value)
            avanzarLetra()
        }
    }

    fun avanzarLetra(){
        if(indice < totalLetras - 1){
            indice++
            letraActual.value = Abecedario.letras[indice]
            aciertosLetraActual.value = mapaAciertos[indice] ?: 0
        }
    }

    fun regresarLetra(){
        if(indice > 0){
            indice--
            letraActual.value = Abecedario.letras[indice]
            aciertosLetraActual.value = mapaAciertos[indice] ?: 0
        }
    }

    fun verificarPronunciacion(textoReconocido: String): Boolean {
        if (textoReconocido.isBlank()) return false
        
        val objetivo = normalizar(letraActual.value)
        val escuchado = normalizar(textoReconocido)
        val palabras = escuchado.split(Regex("\\s+"))
        
        val variaciones = getVariaciones(objetivo).map { normalizar(it) }
        
        // Buscamos coincidencia EXACTA en la lista de variaciones permitidas
        // Esto elimina el problema de que acepte cualquier letra.
        return palabras.any { it == objetivo || variaciones.contains(it) } || variaciones.contains(escuchado)
    }

    private fun normalizar(t: String): String {
        var n = t.lowercase().trim()
        // 1. PRIMERO convertimos acentos para no perder la letra (CRÍTICO)
        n = n.replace('á', 'a')
             .replace('é', 'e')
             .replace('í', 'i')
             .replace('ó', 'o')
             .replace('ú', 'u')
             .replace('ü', 'u')
        // 2. DESPUÉS quitamos lo que no sea letra
        return n.replace(Regex("[^a-zñ\\s]"), "")
    }

    private fun getVariaciones(letra: String): List<String> {
        return when(letra) {
            // Vocales: Solo sonidos que realmente representen a la vocal
            "a" -> listOf("a", "ah", "ha", "á")
            "e" -> listOf("e", "eh", "he", "é")
            "i" -> listOf("i", "y", "hi", "í")
            "o" -> listOf("o", "oh", "ho", "ó")
            "u" -> listOf("u", "uh", "hu", "ú")
            
            // Consonantes: Solo su nombre o su sonido seco
            "b" -> listOf("be", "ve", "b")
            "c" -> listOf("ce", "se", "ci", "si", "zeta", "c")
            "d" -> listOf("de", "d")
            "f" -> listOf("efe", "fe", "f")
            "g" -> listOf("ge", "je", "gi", "ji", "g")
            "h" -> listOf("hache", "ache", "h")
            "j" -> listOf("jota", "jo", "j")
            "k" -> listOf("ka", "ca", "que", "k")
            "l" -> listOf("ele", "le", "l")
            "m" -> listOf("eme", "me", "m")
            "n" -> listOf("ene", "ne", "n")
            "ñ" -> listOf("eñe", "ñ")
            "p" -> listOf("pe", "p")
            "q" -> listOf("cu", "ku", "que", "qui", "q")
            "r" -> listOf("erre", "ere", "r")
            "s" -> listOf("ese", "es", "s")
            "t" -> listOf("te", "t")
            "v" -> listOf("ve", "uve", "v")
            "w" -> listOf("doble ve", "doble u", "uve doble", "w")
            "x" -> listOf("equis", "ex", "x")
            "y" -> listOf("ye", "i griega", "y")
            "z" -> listOf("zeta", "seta", "z")
            else -> listOf(letra)
        }
    }



}