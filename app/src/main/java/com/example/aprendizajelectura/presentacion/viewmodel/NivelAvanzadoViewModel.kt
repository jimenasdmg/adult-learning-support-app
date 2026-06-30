package com.example.aprendizajelectura.presentacion.viewmodel

import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import com.example.aprendizajelectura.datos.repositorio.ProgresoRepositorio
import java.text.Normalizer

enum class TipoAvanzado {
    COMPUESTAS, INVERSAS, DICTADO
}

class NivelAvanzadoViewModel : ViewModel() {

    private val repositorio = ProgresoRepositorio()

    val silabasCompuestas = listOf(
        "BRA", "BRE", "BRI", "BRO", "BRU",
        "CRA", "CRE", "CRI", "CRO", "CRU",
        "DRA", "DRE", "DRI", "DRO",
        "FRA", "FRE", "FRI", "FRO", "FRU",
        "GRA", "GRE", "GRI", "GRO", "GRU",
        "PRA", "PRE", "PRI", "PRO", "PRU",
        "TRA", "TRE", "TRI", "TRO", "TRU",
        "BLA", "BLE", "BLI", "BLO", "BLU",
        "CLA", "CLI", "CLO", "CLU",
        "FLA", "FLE", "FLI", "FLO", "FLU",
        "GLA", "GLO", "GLU",
        "PLA", "PLE", "PLI", "PLO", "PLU",
        "TLA", "TLE",
        "BAR", "BER", "BOR", "BUR",
        "BEL", "BOL", "BUL",
        "BAN", "BEN", "BON", "BUN",
        "BAS", "BES", "BOS", "BUS",
        "DAR", "DER",
        "DEL", "DUL",
        "DAN", "DEN", "DON",
        "GAS", "GES", "GIS", "GOS", "GUS",
        "GEL", "GIL", "GOL",
        "PAN", "PEN", "PIN", "PON", "PUN",
        "PAR", "PER", "POR", "PUR",
        "PAL", "POL", "PUL",
        "TAN", "TEN", "TIN", "TON",
        "TAR", "TER", "TOR", "TUR",
        "CAL", "COL", "CUL"
    )

    val silabasInversas = listOf(
        "AL", "OL", "UL",
        "AR", "IR", "OR", "UR",
        "AS", "ES", "IS", "OS", "US",
        "AN", "EN", "IN", "ON",
        "AD",
        "AM", "EM", "IM", "OM", "UM",
        "AC", "AP"
    )

    val oraciones = listOf(
        "EL CIELO ES AZUL",
        "EL PEZ NADA",
        "LA PELOTA ES REDONDA",
        "MI MAMA ME AMA",
        "EL SOL BRILLA",
        "EL ARBOL ES VERDE",
        "EL GATO HACE MIAU",
        "LA VACA DA LECHE",
        "EL PERRO LADRA",
        "LEO UN LIBRO",
        "EL AGUA ES FRIA",
        "MI PAPA TRABAJA"
    )

    val subNivelActual = mutableStateOf(TipoAvanzado.COMPUESTAS)
    
    val indiceCompuesta = mutableStateOf(0)
    val indiceInversa = mutableStateOf(0)
    val indiceDictado = mutableStateOf(0)

    val mapaAciertosCompuestas = mutableStateMapOf<Int, Int>()
    val mapaAciertosInversas = mutableStateMapOf<Int, Int>()
    val mapaAciertosDictado = mutableStateMapOf<Int, Int>()

    val aciertosCompuesta = mutableStateOf(0)
    val aciertosInversa = mutableStateOf(0)
    
    val progresoAvanzado = mutableStateOf(0)
    val mensajeResultado = mutableStateOf("")

    init {
        cargarProgreso()
    }

    private fun cargarProgreso() {
        repositorio.obtenerProgreso { datos ->
            datos?.let {
                progresoAvanzado.value = (it["nivelAvanzado"] as? Long)?.toInt() ?: 0
                
                val detalladosCompuestas = it["aciertosDetalladosCompuestas"] as? Map<String, Long>
                detalladosCompuestas?.forEach { (k, v) -> mapaAciertosCompuestas[k.toInt()] = v.toInt() }

                val detalladosInversas = it["aciertosDetalladosInversas"] as? Map<String, Long>
                detalladosInversas?.forEach { (k, v) -> mapaAciertosInversas[k.toInt()] = v.toInt() }

                val detalladosDictado = it["aciertosDetalladosDictado"] as? Map<String, Long>
                detalladosDictado?.forEach { (k, v) -> mapaAciertosDictado[k.toInt()] = v.toInt() }
                
                aciertosCompuesta.value = mapaAciertosCompuestas[indiceCompuesta.value] ?: 0
                aciertosInversa.value = mapaAciertosInversas[indiceInversa.value] ?: 0
            }
        }
    }

    fun cambiarSubNivel(tipo: TipoAvanzado) {
        subNivelActual.value = tipo
        mensajeResultado.value = ""
        actualizarAciertosVista()
    }

    private fun actualizarAciertosVista() {
        when(subNivelActual.value) {
            TipoAvanzado.COMPUESTAS -> aciertosCompuesta.value = mapaAciertosCompuestas[indiceCompuesta.value] ?: 0
            TipoAvanzado.INVERSAS -> aciertosInversa.value = mapaAciertosInversas[indiceInversa.value] ?: 0
            else -> {}
        }
    }

    private fun actualizarProgresoGeneral() {
        val completadasCompuestas = mapaAciertosCompuestas.values.count { it >= 5 }
        val completadasInversas = mapaAciertosInversas.values.count { it >= 5 }
        val completadasDictado = mapaAciertosDictado.size
        
        val totalLogrado = completadasCompuestas + completadasInversas + completadasDictado
        
        if (totalLogrado != progresoAvanzado.value) {
            progresoAvanzado.value = totalLogrado
            repositorio.guardarProgresoAvanzado(totalLogrado)
        }
    }

    fun registrarAcierto() {
        when (subNivelActual.value) {
            TipoAvanzado.COMPUESTAS -> {
                aciertosCompuesta.value++
                mapaAciertosCompuestas[indiceCompuesta.value] = aciertosCompuesta.value
                repositorio.guardarAciertosDetalladosCompuestas(mapaAciertosCompuestas.toMap())
                if (aciertosCompuesta.value >= 5) {
                    avanzarItem()
                }
                actualizarProgresoGeneral()
            }
            TipoAvanzado.INVERSAS -> {
                aciertosInversa.value++
                mapaAciertosInversas[indiceInversa.value] = aciertosInversa.value
                repositorio.guardarAciertosDetalladosInversas(mapaAciertosInversas.toMap())
                if (aciertosInversa.value >= 5) {
                    avanzarItem()
                }
                actualizarProgresoGeneral()
            }
            else -> {}
        }
    }

    fun avanzarItem() {
        when (subNivelActual.value) {
            TipoAvanzado.COMPUESTAS -> {
                if (indiceCompuesta.value < silabasCompuestas.size - 1) {
                    indiceCompuesta.value++
                    actualizarAciertosVista()
                }
            }
            TipoAvanzado.INVERSAS -> {
                if (indiceInversa.value < silabasInversas.size - 1) {
                    indiceInversa.value++
                    actualizarAciertosVista()
                }
            }
            TipoAvanzado.DICTADO -> {
                if (indiceDictado.value < oraciones.size - 1) {
                    indiceDictado.value++
                    mensajeResultado.value = ""
                }
            }
        }
    }

    fun regresarItem() {
        when (subNivelActual.value) {
            TipoAvanzado.COMPUESTAS -> {
                if (indiceCompuesta.value > 0) {
                    indiceCompuesta.value--
                    actualizarAciertosVista()
                }
            }
            TipoAvanzado.INVERSAS -> {
                if (indiceInversa.value > 0) {
                    indiceInversa.value--
                    actualizarAciertosVista()
                }
            }
            TipoAvanzado.DICTADO -> {
                if (indiceDictado.value > 0) {
                    indiceDictado.value--
                    mensajeResultado.value = ""
                }
            }
        }
    }

    fun verificarEscritura(texto: String) {
        val correcta = oraciones[indiceDictado.value].uppercase().trim().replace(".", "").replace(",", "")
        val usuario = texto.uppercase().trim().replace(".", "").replace(",", "")

        if (usuario == correcta) {
            mensajeResultado.value = "¡Lo hiciste muy bien!"
            mapaAciertosDictado[indiceDictado.value] = 1
            repositorio.guardarAciertosDetalladosDictado(mapaAciertosDictado.toMap())
            actualizarProgresoGeneral()
        } else {
            mensajeResultado.value = "Lo siento, vuelve a intentarlo"
        }
    }

    fun verificarPronunciacion(textoReconocido: String): Boolean {
        if (textoReconocido.isBlank()) return false
        
        val objetivo = when(subNivelActual.value) {
            TipoAvanzado.COMPUESTAS -> normalizar(silabasCompuestas[indiceCompuesta.value])
            TipoAvanzado.INVERSAS -> normalizar(silabasInversas[indiceInversa.value])
            else -> ""
        }
        
        if (objetivo.isEmpty()) return false
        
        val escuchado = normalizar(textoReconocido)
        val palabras = escuchado.split(Regex("\\s+"))
        
        val variaciones = getVariacionesSilaba(objetivo)
        
        // 1. Coincidencia exacta o en variaciones
        if (palabras.any { variaciones.contains(it) } || variaciones.contains(escuchado)) return true
        
        // 2. Sensibilidad para sílabas trabadas (3+ letras)
        if (objetivo.length >= 3 && escuchado.length <= objetivo.length + 3) {
            if (escuchado.contains(objetivo)) return true
        }
        
        // 3. Sensibilidad para inversas (2 letras)
        if (objetivo.length == 2 && escuchado.length <= 4) {
            if (escuchado.contains(objetivo)) return true
        }

        return false
    }

    /**
     * Versión mejorada que recibe una lista de posibles resultados del reconocedor de voz.
     */
    fun verificarPronunciacionMultiple(resultados: List<String>?): Boolean {
        if (resultados.isNullOrEmpty()) return false
        return resultados.any { verificarPronunciacion(it) }
    }

    private fun normalizar(t: String): String {
        var n = t.lowercase().trim()
        n = n.replace('á', 'a')
             .replace('é', 'e')
             .replace('í', 'i')
             .replace('ó', 'o')
             .replace('ú', 'u')
             .replace('ü', 'u')
        return n.replace(Regex("[^a-zñ\\s]"), "")
    }

    private fun getVariacionesSilaba(silaba: String): List<String> {
        val variaciones = mutableListOf(silaba)
        when(silaba) {
            "bra" -> variaciones.addAll(listOf("vra", "pra", "gra", "tra"))
            "bre" -> variaciones.addAll(listOf("vre", "pre", "gre", "tre"))
            "bri" -> variaciones.addAll(listOf("vri", "pri", "gri", "tri"))
            "bro" -> variaciones.addAll(listOf("vro", "pro", "gro", "tro"))
            "bru" -> variaciones.addAll(listOf("vru", "pru", "gru", "tru"))
            "cla" -> variaciones.addAll(listOf("kla", "pla", "gla"))
            "cle" -> variaciones.addAll(listOf("kle", "ple", "gle"))
            "cli" -> variaciones.addAll(listOf("kli", "pli", "gli"))
            "clo" -> variaciones.addAll(listOf("klo", "plo", "glo"))
            "clu" -> variaciones.addAll(listOf("klu", "plu", "glu"))
            "fra" -> variaciones.addAll(listOf("fra", "ra", "pra"))
            "al" -> variaciones.addAll(listOf("el", "l", "sal"))
            "ar" -> variaciones.addAll(listOf("er", "r", "dar"))
            "as" -> variaciones.addAll(listOf("es", "s", "pas"))
            "an" -> variaciones.addAll(listOf("en", "n", "pan"))
        }
        return variaciones
    }
}
