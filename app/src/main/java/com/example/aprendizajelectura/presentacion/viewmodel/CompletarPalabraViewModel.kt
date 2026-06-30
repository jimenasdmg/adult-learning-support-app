package com.example.aprendizajelectura.presentacion.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.aprendizajelectura.datos.repositorio.ProgresoRepositorio
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.random.Random

data class RetoEjercicio(
    val palabraCompleta: String,
    val imagenRes: String,
    val indicesFaltantes: List<Int>,
    val opciones: List<Char>,
    val esFrase: Boolean
)

class CompletarPalabraViewModel : ViewModel() {

    private val repositorio = ProgresoRepositorio()

    val modoActual = mutableIntStateOf(1)
    val ejercicioActualFacil = mutableIntStateOf(1)
    val ejercicioActualMedio = mutableIntStateOf(1)
    val ejercicioActualDificil = mutableIntStateOf(1)

    var retoActivo by mutableStateOf<RetoEjercicio?>(null)
        private set
    
    val letrasLlenadas = mutableStateListOf<String>()
    
    var juegoTerminado by mutableStateOf(false)
        private set
    var modoCompletado by mutableStateOf(false)
        private set
    var cargandoDatos by mutableStateOf(true)
        private set

    private val poolFacil = listOf(
        "GATO", "LUNA", "PATO", "SOL", "CASA", "MESA", "BOLA", "NENE", "DADO", "ROSA",
        "MANO", "PALA", "LORO", "PERA", "SAPO", "TAZA", "UVA", "GOMA", "SILLA", "MONO"
    )

    private val poolMedio = listOf(
        "CONEJO", "CEBOLLA", "TOMATE", "DIBUJO", "ESCUELA", "JIRAFA", "QUESO", "RATON", "ZAPATO", "HELADO",
        "MANZANA", "ESTRELLA", "ELEFANTE", "NARANJA", "PLANTAS", "GUITARRA", "CAMPANA", "MARIPOSA", "BICICLETA", "VENTANA"
    )

    private val poolDificil = listOf(
        "EL CIELO ES AZUL", "EL PEZ NADA", "LA PELOTA ES REDONDA", "MI MAMA ME AMA", "EL SOL BRILLA", "EL ARBOL ES VERDE",
        "EL GATO HACE MIAU", "LA VACA DA LECHE", "EL PERRO LADRA", "YO LEO UN LIBRO", "EL AGUA ES FRIA", "MI PAPA TRABAJA"
    )

    init {
        cargarProgresoDesdeFirebase()
    }

    private fun cargarProgresoDesdeFirebase() {
        cargandoDatos = true
        viewModelScope.launch {
            repositorio.obtenerProgreso { datos ->
                ejercicioActualFacil.intValue = (datos?.get("nivelCompletarFacil") as? Long)?.toInt() ?: 1
                ejercicioActualMedio.intValue = (datos?.get("nivelCompletarMedio") as? Long)?.toInt() ?: 1
                ejercicioActualDificil.intValue = (datos?.get("nivelCompletarDificil") as? Long)?.toInt() ?: 1
                cargandoDatos = false
                prepararEjercicio()
            }
        }
    }

    fun cambiarModo(nuevoModo: Int) {
        if (modoActual.intValue == nuevoModo) return
        modoActual.intValue = nuevoModo
        modoCompletado = false
        prepararEjercicio()
    }

    private fun obtenerMaxEjercicios(modo: Int): Int {
        return when(modo) {
            1 -> poolFacil.size
            2 -> poolMedio.size
            else -> poolDificil.size
        }
    }

    fun prepararEjercicio() {
        retoActivo = null
        letrasLlenadas.clear()
        juegoTerminado = false

        val pool = when(modoActual.intValue) {
            1 -> poolFacil
            2 -> poolMedio
            else -> poolDificil
        }

        val numEjercicio = when(modoActual.intValue) {
            1 -> ejercicioActualFacil.intValue
            2 -> ejercicioActualMedio.intValue
            else -> ejercicioActualDificil.intValue
        }.coerceAtLeast(1)

        val maxEjercicios = obtenerMaxEjercicios(modoActual.intValue)

        if (numEjercicio > maxEjercicios) {
            modoCompletado = true
            return
        }

        modoCompletado = false
        val texto = pool[numEjercicio - 1]
        val esFrase = modoActual.intValue == 3
        val seed = (numEjercicio + modoActual.intValue * 100).toLong()
        val random = Random(seed)

        val indicesFaltantes = when(modoActual.intValue) {
            1 -> if (numEjercicio <= 10) listOf(0) else listOf(1, texto.length - 1).filter { texto[it] != ' ' }
            2 -> obtenerIndicesAleatorios(texto, 3, random)
            else -> obtenerIndicesAleatorios(texto, if (numEjercicio <= 6) 4 else 6, random)
        }

        val imagen = if (esFrase) "cp_${texto.lowercase().replace(" ", "")}" else "cp_${texto.lowercase()}"
        val opciones = generarOpcionesLetras(texto, indicesFaltantes, random)

        val iniciales = mutableListOf<String>()
        for (i in texto.indices) {
            iniciales.add(if (indicesFaltantes.contains(i)) "" else texto[i].toString())
        }

        letrasLlenadas.addAll(iniciales)
        retoActivo = RetoEjercicio(texto, imagen, indicesFaltantes, opciones, esFrase)
    }

    private fun obtenerIndicesAleatorios(texto: String, cantidad: Int, random: Random): List<Int> {
        val validos = texto.indices.filter { texto[it] != ' ' }
        return if (validos.size <= cantidad) validos else validos.shuffled(random).take(cantidad).sorted()
    }

    private fun generarOpcionesLetras(texto: String, faltantes: List<Int>, random: Random): List<Char> {
        val correctas = faltantes.map { texto[it].uppercaseChar() }.toMutableSet()
        correctas.remove(' ')
        val abecedario = ('A'..'Z').toList()
        while (correctas.size < 8) {
            val extra = abecedario.random(random)
            if (!correctas.contains(extra)) correctas.add(extra)
        }
        return correctas.toList().shuffled(random)
    }

    fun agregarLetra(letra: Char) {
        val reto = retoActivo ?: return
        if (juegoTerminado || modoCompletado) return

        val indiceVacio = reto.indicesFaltantes.firstOrNull { it < letrasLlenadas.size && letrasLlenadas[it].isEmpty() }
        if (indiceVacio != null) {
            letrasLlenadas[indiceVacio] = letra.toString()
            verificarSiEstaCompleto()
        }
    }

    fun borrarUltimaLetra() {
        if (modoCompletado) return
        val reto = retoActivo ?: return
        val ultimoLleno = reto.indicesFaltantes.lastOrNull { it < letrasLlenadas.size && letrasLlenadas[it].isNotEmpty() }
        if (ultimoLleno != null) {
            letrasLlenadas[ultimoLleno] = ""
        }
    }

    private fun verificarSiEstaCompleto() {
        val reto = retoActivo ?: return
        if (reto.indicesFaltantes.all { it < letrasLlenadas.size && letrasLlenadas[it].isNotEmpty() }) {
            validarResultado()
        }
    }

    private fun validarResultado() {
        val reto = retoActivo ?: return
        val formado = letrasLlenadas.joinToString("").uppercase()
        
        if (formado == reto.palabraCompleta.uppercase()) {
            juegoTerminado = true
            viewModelScope.launch {
                delay(2000)
                guardarYPasarSiguiente()
            }
        }
    }

    private fun guardarYPasarSiguiente() {
        when(modoActual.intValue) {
            1 -> {
                ejercicioActualFacil.intValue++
                repositorio.guardarNivelCompletarPalabraModo(1, ejercicioActualFacil.intValue)
                if (ejercicioActualFacil.intValue > poolFacil.size) modoCompletado = true
            }
            2 -> {
                ejercicioActualMedio.intValue++
                repositorio.guardarNivelCompletarPalabraModo(2, ejercicioActualMedio.intValue)
                if (ejercicioActualMedio.intValue > poolMedio.size) modoCompletado = true
            }
            3 -> {
                ejercicioActualDificil.intValue++
                repositorio.guardarNivelCompletarPalabraModo(3, ejercicioActualDificil.intValue)
                if (ejercicioActualDificil.intValue > poolDificil.size) modoCompletado = true
            }
        }
        prepararEjercicio()
    }

    fun reiniciarModo() {
        when(modoActual.intValue) {
            1 -> { ejercicioActualFacil.intValue = 1; repositorio.guardarNivelCompletarPalabraModo(1, 1) }
            2 -> { ejercicioActualMedio.intValue = 1; repositorio.guardarNivelCompletarPalabraModo(2, 1) }
            3 -> { ejercicioActualDificil.intValue = 1; repositorio.guardarNivelCompletarPalabraModo(3, 1) }
        }
        modoCompletado = false
        prepararEjercicio()
    }
}
