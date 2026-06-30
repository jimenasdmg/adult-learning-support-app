package com.example.aprendizajelectura.presentacion.viewmodel

import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import com.example.aprendizajelectura.datos.repositorio.ProgresoRepositorio
import java.text.Normalizer

class NivelMedioViewModel : ViewModel() {

    private val repositorio = ProgresoRepositorio()

    val silabas = listOf(
        "BA", "BE", "BI", "BO", "BU",
        "CA", "CE", "CI", "CO", "CU",
        "DA", "DE", "DI", "DO", "DU",
        "FA", "FE", "FI", "FO", "FU",
        "GA", "GUE", "GUI", "GO", "GU",
        "JA", "JE", "JI", "JO", "JU",
        "KA", "KE", "KI", "KO", "KU",
        "LA", "LE", "LI", "LO", "LU",
        "MA", "ME", "MI", "MO", "MU",
        "NA", "NE", "NI", "NO", "NU",
        "ÑA", "ÑE", "ÑI", "ÑO", "ÑU",
        "PA", "PE", "PI", "PO", "PU",
        "QUE", "QUI",
        "RA", "RE", "RI", "RO", "RU",
        "SA", "SE", "SI", "SO", "SU",
        "TA", "TE", "TI", "TO", "TU",
        "VA", "VE", "VI", "VO", "VU",
        "WA", "WE", "WI", "WO", "WU",
        "XA", "XE", "XI", "XO", "XU",
        "YA", "YE", "YI", "YO", "YU",
        "ZA", "ZE", "ZI", "ZO", "ZU"
    )

    private var indiceInt = 0
    val indice = mutableStateOf(0)
    val silabaActual = mutableStateOf(silabas[0])
    
    private val mapaAciertos = mutableMapOf<Int, Int>()
    val aciertosSilabaActual = mutableStateOf(0)
    val progreso = mutableStateOf(0)

    init {
        cargarProgreso()
    }

    private fun cargarProgreso() {
        repositorio.obtenerProgreso { datos ->
            datos?.let {
                val nivelMedio = (it["nivelMedio"] as? Long)?.toInt() ?: 0
                progreso.value = nivelMedio
                
                val aciertosDetallados = it["aciertosDetalladosMedio"] as? Map<String, Any>
                aciertosDetallados?.forEach { (key, value) ->
                    mapaAciertos[key.toInt()] = (value as? Long)?.toInt() ?: 0
                }
                
                var primerIndiceIncompleto = -1
                for (i in silabas.indices) {
                    val aciertos = mapaAciertos[i] ?: 0
                    if (aciertos < 10) {
                        primerIndiceIncompleto = i
                        break
                    }
                }

                if (primerIndiceIncompleto != -1) {
                    indiceInt = primerIndiceIncompleto
                    indice.value = indiceInt
                    silabaActual.value = silabas[indiceInt]
                    aciertosSilabaActual.value = mapaAciertos[indiceInt] ?: 0
                } else {
                    indiceInt = silabas.size - 1
                    indice.value = indiceInt
                    silabaActual.value = silabas[indiceInt]
                    aciertosSilabaActual.value = mapaAciertos[indiceInt] ?: 10
                }
            }
        }
    }

    fun registrarAcierto() {
        aciertosSilabaActual.value++
        mapaAciertos[indiceInt] = aciertosSilabaActual.value
        repositorio.guardarAciertosDetalladosMedio(mapaAciertos)
        
        if (aciertosSilabaActual.value >= 10) {
            val silabasCompletadas = mapaAciertos.values.count { it >= 10 }
            progreso.value = silabasCompletadas
            repositorio.guardarProgresoMedio(progreso.value)
            avanzarSilaba()
        }
    }

    fun avanzarSilaba() {
        mapaAciertos[indiceInt] = aciertosSilabaActual.value
        repositorio.guardarAciertosDetalladosMedio(mapaAciertos)

        if (indiceInt < silabas.size - 1) {
            indiceInt++
            indice.value = indiceInt
            silabaActual.value = silabas[indiceInt]
            aciertosSilabaActual.value = mapaAciertos[indiceInt] ?: 0
        }
    }

    fun regresarSilaba() {
        mapaAciertos[indiceInt] = aciertosSilabaActual.value
        repositorio.guardarAciertosDetalladosMedio(mapaAciertos)

        if (indiceInt > 0) {
            indiceInt--
            indice.value = indiceInt
            silabaActual.value = silabas[indiceInt]
            aciertosSilabaActual.value = mapaAciertos[indiceInt] ?: 0
        }
    }

    fun verificarPronunciacion(textoReconocido: String): Boolean {
        if (textoReconocido.isBlank()) return false
        
        val objetivo = normalizar(silabaActual.value)
        val escuchado = normalizar(textoReconocido)
        val palabras = escuchado.split(Regex("\\s+"))
        
        val variaciones = getVariacionesSilaba(objetivo).map { normalizar(it) }
        
        return palabras.any { it == objetivo || variaciones.contains(it) } || variaciones.contains(escuchado)
    }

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
        val variaciones = mutableListOf(silaba.lowercase())
        val nSilaba = silaba.lowercase()
        
        when(nSilaba) {
            "ba" -> variaciones.addAll(listOf("va", "pa", "da"))
            "be" -> variaciones.addAll(listOf("ve", "de", "pe", "ee"))
            "bi" -> variaciones.addAll(listOf("vi", "di", "pi", "ii"))
            "bo" -> variaciones.addAll(listOf("vo", "do", "po", "oo"))
            "bu" -> variaciones.addAll(listOf("vu", "du", "pu", "uu"))
            
            "ca" -> variaciones.addAll(listOf("ka", "qa", "ga", "ká","aa"))
            "ce" -> variaciones.addAll(listOf("se", "ze", "ci", "ee", "cé"))
            "ci" -> variaciones.addAll(listOf("si", "zi", "cí"))
            "co" -> variaciones.addAll(listOf("ko", "qo", "go"))
            "cu" -> variaciones.addAll(listOf("ku", "qu", "gu", "cú"))
            
            "da" -> variaciones.addAll(listOf("ta", "ba", "la"))
            "de" -> variaciones.addAll(listOf("te", "be", "le"))
            "di" -> variaciones.addAll(listOf("ti", "bi", "li"))
            "do" -> variaciones.addAll(listOf("to", "bo", "lo"))
            "du" -> variaciones.addAll(listOf("tu", "bu", "lu"))

            "fa" -> variaciones.addAll(listOf("pa", "ha", "sa"))
            "fe" -> variaciones.addAll(listOf("pe", "he", "se"))
            "fi" -> variaciones.addAll(listOf("pi", "hi", "si"))
            "fo" -> variaciones.addAll(listOf("po", "ho", "so"))
            "fu" -> variaciones.addAll(listOf("pu", "hu", "su", "fú", "fu"))

            "ga" -> variaciones.addAll(listOf("ka", "ja", "ha", "a"))
            "gue" -> variaciones.addAll(listOf("ge", "je", "he", "e"))
            "gui" -> variaciones.addAll(listOf("gi", "ji", "hi", "i", "guí"))
            "go" -> variaciones.addAll(listOf("ko", "jo", "ho", "o"))
            "gu" -> variaciones.addAll(listOf("ku", "ju", "hu", "u", "guú"))
            
            "ja" -> variaciones.addAll(listOf("ha", "ga", "xa", "a"))
            "je" -> variaciones.addAll(listOf("he", "ge", "xe", "e"))
            "ji" -> variaciones.addAll(listOf("hi", "gi", "xi", "i"))
            "jo" -> variaciones.addAll(listOf("ho", "go", "xo", "o"))
            "ju" -> variaciones.addAll(listOf("hu", "gu", "xu", "u"))

            "ka" -> variaciones.addAll(listOf("ca", "qa", "ga"))
            "ke" -> variaciones.addAll(listOf("que", "ce", "ge"))
            "ki" -> variaciones.addAll(listOf("qui", "ci", "gi"))
            "ko" -> variaciones.addAll(listOf("co", "qo", "go"))
            "ku" -> variaciones.addAll(listOf("cu", "qu", "gu"))

            "la" -> variaciones.addAll(listOf("ra", "da", "a"))
            "le" -> variaciones.addAll(listOf("re", "de", "e"))
            "li" -> variaciones.addAll(listOf("ri", "di", "i"))
            "lo" -> variaciones.addAll(listOf("ro", "do", "o"))
            "lu" -> variaciones.addAll(listOf("ru", "du", "u"))

            "ma" -> variaciones.addAll(listOf("na", "am", "me"))
            "me" -> variaciones.addAll(listOf("ne", "em", "mi"))
            "mi" -> variaciones.addAll(listOf("ni", "im", "my"))
            "mo" -> variaciones.addAll(listOf("no", "om", "mu"))
            "mu" -> variaciones.addAll(listOf("nu", "um", "mo"))

            "na" -> variaciones.addAll(listOf("ma", "an", "ne"))
            "ne" -> variaciones.addAll(listOf("me", "en", "ni"))
            "ni" -> variaciones.addAll(listOf("mi", "in", "ny"))
            "no" -> variaciones.addAll(listOf("mo", "on", "nu"))
            "nu" -> variaciones.addAll(listOf("mu", "un", "no"))

            "ña" -> variaciones.addAll(listOf("na", "nia", "ena"))
            "ñe" -> variaciones.addAll(listOf("ne", "nie", "ene"))
            "ñi" -> variaciones.addAll(listOf("ni", "nii", "eni"))
            "ño" -> variaciones.addAll(listOf("no", "nio", "eno"))
            "ñu" -> variaciones.addAll(listOf("nu", "niu", "enu"))

            "pa" -> variaciones.addAll(listOf("ba", "ta", "fa"))
            "pe" -> variaciones.addAll(listOf("be", "te", "fe"))
            "pi" -> variaciones.addAll(listOf("bi", "ti", "fi"))
            "po" -> variaciones.addAll(listOf("bo", "to", "fo"))
            "pu" -> variaciones.addAll(listOf("bu", "tu", "fu"))

            "que" -> variaciones.addAll(listOf("ke", "ce", "ge"))
            "qui" -> variaciones.addAll(listOf("ki", "ci", "gi"))

            "ra" -> variaciones.addAll(listOf("rra", "la", "da", "ara"))
            "re" -> variaciones.addAll(listOf("rre", "le", "de", "ere"))
            "ri" -> variaciones.addAll(listOf("rri", "li", "di", "iri"))
            "ro" -> variaciones.addAll(listOf("rro", "lo", "do", "oro"))
            "ru" -> variaciones.addAll(listOf("rru", "lu", "du", "uru"))

            "sa" -> variaciones.addAll(listOf("za", "ca", "xa", "as"))
            "se" -> variaciones.addAll(listOf("ze", "ce", "xe", "es"))
            "si" -> variaciones.addAll(listOf("zi", "ci", "xi", "is"))
            "so" -> variaciones.addAll(listOf("zo", "co", "xo", "os"))
            "su" -> variaciones.addAll(listOf("zu", "cu", "xu", "us"))

            "ta" -> variaciones.addAll(listOf("da", "pa", "ka"))
            "te" -> variaciones.addAll(listOf("de", "pe", "ke"))
            "ti" -> variaciones.addAll(listOf("di", "pi", "ki"))
            "to" -> variaciones.addAll(listOf("do", "po", "ko"))
            "tu" -> variaciones.addAll(listOf("du", "pu", "ku"))

            "va" -> variaciones.addAll(listOf("ba", "pa", "da"))
            "ve" -> variaciones.addAll(listOf("be", "pe", "de"))
            "vi" -> variaciones.addAll(listOf("bi", "pi", "di"))
            "vo" -> variaciones.addAll(listOf("bo", "po", "do"))
            "vu" -> variaciones.addAll(listOf("bu", "pu", "du"))

            "ya" -> variaciones.addAll(listOf("ia", "lla", "a"))
            "ye" -> variaciones.addAll(listOf("ie", "lle", "e"))
            "yi" -> variaciones.addAll(listOf("ii", "lli", "i"))
            "yo" -> variaciones.addAll(listOf("io", "llo", "o"))
            "yu" -> variaciones.addAll(listOf("iu", "llu", "u"))

            "za" -> variaciones.addAll(listOf("sa", "ca", "as"))
            "ze" -> variaciones.addAll(listOf("se", "ce", "es"))
            "zi" -> variaciones.addAll(listOf("si", "ci", "is"))
            "zo" -> variaciones.addAll(listOf("so", "co", "os"))
            "zu" -> variaciones.addAll(listOf("su", "cu", "us"))
        }
        
        return variaciones.distinct()
    }
}
