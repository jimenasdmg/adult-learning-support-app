package com.example.aprendizajelectura.presentacion.viewmodel

import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import com.example.aprendizajelectura.datos.repositorio.ProgresoRepositorio

data class CeldaCrucigrama(
    val fila: Int,
    val columna: Int,
    val letraCorrecta: Char,
    var letraUsuario: String = "",
    val esBloqueada: Boolean = false,
    val numeroPista: Int? = null,
    var esCorrecta: Boolean = false,
    val esLetraPista: Boolean = false,
    val esHorizontal: Boolean = true
)

data class Pista(
    val numero: Int,
    val descripcion: String,
    val esHorizontal: Boolean,
    val audioClave: String
)

class CrucigramaViewModel : ViewModel() {

    private val repositorio = ProgresoRepositorio()
    private val MAX_EJERCICIOS = 5

    val nivelActual = mutableIntStateOf(1)
    val celdas = mutableStateListOf<CeldaCrucigrama>()
    val pistas = mutableStateListOf<Pista>()
    val mensaje = mutableStateOf("¡Completa el crucigrama!")
    val juegoTerminado = mutableStateOf(false)
    val modoCompletado = mutableStateOf(false)
    val tamanoGrid = mutableIntStateOf(10)

    init {
        cargarProgreso()
    }

    private fun cargarProgreso() {
        repositorio.obtenerProgreso { datos ->
            val nivelGuardado = (datos?.get("nivelCrucigrama") as? Long)?.toInt() ?: 1
            nivelActual.intValue = nivelGuardado
            if (nivelActual.intValue > MAX_EJERCICIOS) {
                modoCompletado.value = true
            } else {
                prepararNivel()
            }
        }
    }

    fun prepararNivel() {
        if (nivelActual.intValue > MAX_EJERCICIOS) {
            modoCompletado.value = true
            return
        }
        
        celdas.clear()
        pistas.clear()
        juegoTerminado.value = false
        val mapa = mutableMapOf<Pair<Int, Int>, CeldaCrucigrama>()
        
        when (nivelActual.intValue) {
            1 -> {
                tamanoGrid.intValue = 8
                colocarPalabra(mapa, "SOL", 0, 5, false, 1)
                colocarPalabra(mapa, "PAJARO", 1, 0, true, 2)
                colocarPalabra(mapa, "LECHE", 2, 5, false, 3)
                
                pistas.add(Pista(1, "Estrella grande que brilla de día", false, "estrella_grande_que_brilla_de_dia"))
                pistas.add(Pista(2, "Tiene alas y vuela por el cielo", true, "tiene_alas_y_vuela_alto"))
                pistas.add(Pista(3, "Bebida blanca que nos hace fuertes", false, "bebida_blanca_que_nos_hace_fuertes"))
            }
            2 -> {
                tamanoGrid.intValue = 8
                colocarPalabra(mapa, "MESA", 1, 3, false, 2)
                colocarPalabra(mapa, "GATO", 4, 2, true, 1)
                colocarPalabra(mapa, "OSO", 4, 5, false, 3)
                colocarPalabra(mapa, "PATO", 6, 2, true, 4)
                
                pistas.add(Pista(1, "Animal que le gusta dormir y tomar leche", true, "animal_que_le_gusta_dormir_y_tomar_leche"))
                pistas.add(Pista(2, "Mueble de cuatro patas para comer", false, "mueble_de_cuatro_patas_para_comer"))
                pistas.add(Pista(3, "Animal grande que hiberna", false, "animal_grande_que_hiberna"))
                pistas.add(Pista(4, "Animal con plumas que puede nadar", true, "animal_con_plumas_que_puede_nadar"))
            }
            3 -> {
                tamanoGrid.intValue = 8
                colocarPalabra(mapa, "LIBRO", 1, 2, false, 4)
                colocarPalabra(mapa, "SILLA", 2, 1, true, 3)
                colocarPalabra(mapa, "LUNA", 2, 3, false, 1)
                colocarPalabra(mapa, "AGUA", 5, 3, true, 2)
                
                pistas.add(Pista(1, "Aparece de noche y cambia de forma", false, "aparece_de_noche_y_cambia_de_forma"))
                pistas.add(Pista(2, "La bebemos cuando tenemos sed", true, "la_bebemos_cuando_tenemos_sed"))
                pistas.add(Pista(3, "Objeto donde nos sentamos", true, "objeto_donde_nos_sentamos"))
                pistas.add(Pista(4, "Tiene muchas hojas y nos cuenta historias", false, "tiene_muchas_hojas_y_nos_cuenta_historias"))
            }
            4 -> {
                tamanoGrid.intValue = 8
                colocarPalabra(mapa, "PEZ", 2, 2, false, 1)
                colocarPalabra(mapa, "TAZA", 4, 0, true, 2)
                colocarPalabra(mapa, "AGUA", 4, 3, false, 3)
                colocarPalabra(mapa, "RATON", 7, 2, true, 4)
                
                pistas.add(Pista(1, "Vive en el agua y tiene escamas", false, "vive_en_el_agua_y_tiene_escamas"))
                pistas.add(Pista(2, "Recipiente con asa para bebidas calientes", true, "recipiente_con_asa_para_bebidas_calientes"))
                pistas.add(Pista(3, "Líquido transparente para beber", false, "liquido_transparente_para_beber"))
                pistas.add(Pista(4, "Animal chiquito que come queso", true, "animal_chiquito_que_come_queso"))
            }
            5 -> {
                tamanoGrid.intValue = 10
                colocarPalabra(mapa, "MANZANA", 2, 2, true, 1)
                colocarPalabra(mapa, "AZUL", 1, 5, false, 2)
                colocarPalabra(mapa, "NARANJA", 2, 7, false, 4)
                colocarPalabra(mapa, "PLATANO", 6, 2, true, 3)
                
                pistas.add(Pista(1, "Fruto rojo o verde que es muy crujiente", true, "fruto_rojo_o_verde_que_es_muy_crujiente"))
                pistas.add(Pista(2, "Color del mar y del cielo despejado", false, "color_del_mar_y_del_cielo_despejado"))
                pistas.add(Pista(3, "Fruta amarilla que les gusta a los monos", true, "fruta_amarilla_que_les_gusta_a_los_monos"))
                pistas.add(Pista(4, "Fruta redonda que da mucho jugo", false, "fruta_redonda_que_da_mucho_jugo"))
            }
        }

        val listaFinal = mutableListOf<CeldaCrucigrama>()
        for (f in 0 until tamanoGrid.intValue) {
            for (c in 0 until tamanoGrid.intValue) {
                listaFinal.add(mapa[f to c] ?: CeldaCrucigrama(f, c, ' ', esBloqueada = true))
            }
        }
        celdas.addAll(listaFinal)
    }

    private fun colocarPalabra(mapa: MutableMap<Pair<Int, Int>, CeldaCrucigrama>, palabra: String, fIni: Int, cIni: Int, horizontal: Boolean, numPista: Int) {
        for (i in palabra.indices) {
            val f = if (horizontal) fIni else fIni + i
            val c = if (horizontal) cIni + i else cIni
            val letra = palabra[i]
            val existente = mapa[f to c]
            
            val numeroAAsignar = if (i == 0) numPista else existente?.numeroPista

            mapa[f to c] = CeldaCrucigrama(
                fila = f, columna = c,
                letraCorrecta = letra,
                letraUsuario = existente?.letraUsuario ?: "",
                numeroPista = numeroAAsignar,
                esLetraPista = existente?.esLetraPista ?: false,
                esCorrecta = existente?.esCorrecta ?: false,
                esHorizontal = horizontal
            )
        }
    }

    fun onCeldaChange(celda: CeldaCrucigrama, nuevoTexto: String) {
        if (celda.esBloqueada || celda.esLetraPista || juegoTerminado.value || modoCompletado.value) return
        val letra = nuevoTexto.uppercase().trim().filter { it.isLetter() }.takeLast(1)
        
        celdas.forEachIndexed { index, c ->
            if (c.fila == celda.fila && c.columna == celda.columna) {
                celdas[index] = celdas[index].copy(
                    letraUsuario = letra,
                    esCorrecta = letra.isNotEmpty() && letra[0].uppercaseChar() == c.letraCorrecta.uppercaseChar()
                )
            }
        }
        verificarCrucigrama()
    }

    private fun verificarCrucigrama() {
        val necesarias = celdas.count { !it.esBloqueada && !it.esLetraPista }
        val correctas = celdas.count { !it.esBloqueada && !it.esLetraPista && it.esCorrecta }
        if (correctas == necesarias && necesarias > 0) {
            juegoTerminado.value = true
            if (nivelActual.intValue < MAX_EJERCICIOS) {
                nivelActual.intValue++
                repositorio.guardarNivelCrucigrama(nivelActual.intValue)
            } else {
                nivelActual.intValue++ // Para mostrar 6/5 temporalmente o manejar el fin
                repositorio.guardarNivelCrucigrama(nivelActual.intValue)
                // Se activará modoCompletado al recargar o al intentar siguiente nivel
            }
        }
    }

    fun siguienteNivel() {
        if (nivelActual.intValue > MAX_EJERCICIOS) {
            modoCompletado.value = true
        } else {
            prepararNivel()
        }
    }

    fun reiniciarJuego() {
        nivelActual.intValue = 1
        modoCompletado.value = false
        repositorio.guardarNivelCrucigrama(1)
        prepararNivel()
    }
}
