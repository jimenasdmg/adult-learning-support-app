package com.example.aprendizajelectura.presentacion.viewmodel

import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.aprendizajelectura.datos.repositorio.ProgresoRepositorio
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.random.Random

data class CartaMemorama(
    val id: Int, // ID compartido para la pareja
    val uniqueId: Int, // ID único para esta carta física
    val contenido: String,
    val imagen: String = "",
    val esImagen: Boolean = false,
    var bocaArriba: Boolean = false,
    var emparejada: Boolean = false,
    val audio: String
)

class MemoramaViewModel : ViewModel() {

    private val repositorio = ProgresoRepositorio()
    private val MAX_EJERCICIOS = 5

    val modoActual = mutableIntStateOf(1)
    val nivelModo1 = mutableIntStateOf(1)
    val nivelModo2 = mutableIntStateOf(1)
    val nivelModo3 = mutableIntStateOf(1)
    
    val cartas = mutableStateListOf<CartaMemorama>()
    val cartasSeleccionadas = mutableStateListOf<CartaMemorama>()
    
    val mensaje = mutableStateOf("")
    val juegoTerminado = mutableStateOf(false)
    val modoCompletado = mutableStateOf(false)

    init {
        cargarProgreso()
    }

    private fun cargarProgreso() {
        repositorio.obtenerProgreso { datos ->
            nivelModo1.intValue = (datos?.get("nivelMemorama1") as? Long)?.toInt() ?: 1
            nivelModo2.intValue = (datos?.get("nivelMemorama2") as? Long)?.toInt() ?: 1
            nivelModo3.intValue = (datos?.get("nivelMemorama3") as? Long)?.toInt() ?: 1
            prepararNivel()
        }
    }

    fun cambiarModo(nuevoModo: Int) {
        modoActual.intValue = nuevoModo
        modoCompletado.value = false
        prepararNivel()
    }

    fun prepararNivel() {
        val nivelActual = when(modoActual.intValue) {
            1 -> nivelModo1.intValue
            2 -> nivelModo2.intValue
            else -> nivelModo3.intValue
        }

        if (nivelActual > MAX_EJERCICIOS) {
            modoCompletado.value = true
            mensaje.value = "¡Has completado este modo!"
            cartas.clear()
            return
        }

        modoCompletado.value = false
        cartas.clear()
        cartasSeleccionadas.clear()
        juegoTerminado.value = false
        
        val numParejas = if (nivelActual >= 5) 6 else 4
        
        val pool = when(modoActual.intValue) {
            1 -> generarAbecedario(numParejas)
            2 -> generarPalabras(numParejas)
            else -> generarFiguraPalabra(numParejas)
        }
        
        cartas.addAll(pool.shuffled())
        mensaje.value = "Ejercicio $nivelActual: ¡A jugar!"
    }

    private fun generarAbecedario(num: Int): List<CartaMemorama> {
        val letras = ('A'..'Z').toList().shuffled().take(num)
        val lista = mutableListOf<CartaMemorama>()
        var uid = 0
        letras.forEach { letra ->
            lista.add(CartaMemorama(letra.hashCode(), uid++, letra.toString(), audio = letra.toString()))
            lista.add(CartaMemorama(letra.hashCode(), uid++, letra.toString(), audio = letra.toString()))
        }
        return lista
    }

    private fun generarPalabras(num: Int): List<CartaMemorama> {
        val palabras = listOf("GATO", "PERRO", "CASA", "LUNA", "SOL", "PATO", "MESA", "BOLA").shuffled().take(num)
        val lista = mutableListOf<CartaMemorama>()
        var uid = 0
        palabras.forEach { pal ->
            lista.add(CartaMemorama(pal.hashCode(), uid++, pal, audio = pal))
            lista.add(CartaMemorama(pal.hashCode(), uid++, pal, audio = pal))
        }
        return lista
    }

    private fun generarFiguraPalabra(num: Int): List<CartaMemorama> {
        val palabras = listOf("GATO", "PERRO", "CASA", "LUNA", "SOL", "PATO", "MESA", "BOLA").shuffled().take(num)
        
        val lista = mutableListOf<CartaMemorama>()
        var uid = 0
        palabras.forEach { pal ->
            val audRes = pal.lowercase()
            val img = "memorama_${pal.lowercase()}"
            lista.add(CartaMemorama(pal.hashCode(), uid++, pal, audio = audRes))
            lista.add(CartaMemorama(pal.hashCode(), uid++, "", imagen = img, esImagen = true, audio = audRes))
        }
        return lista
    }

    fun onCartaClick(carta: CartaMemorama, onAudio: (String) -> Unit) {
        if (carta.bocaArriba || carta.emparejada || cartasSeleccionadas.size >= 2 || juegoTerminado.value || modoCompletado.value) return

        val index = cartas.indexOfFirst { it.uniqueId == carta.uniqueId }
        if (index != -1) {
            val nuevaCarta = cartas[index].copy(bocaArriba = true)
            cartas[index] = nuevaCarta
            cartasSeleccionadas.add(nuevaCarta)
            onAudio(nuevaCarta.audio)

            if (cartasSeleccionadas.size == 2) {
                verificarPareja()
            }
        }
    }

    private fun verificarPareja() {
        viewModelScope.launch {
            delay(1200)
            if (cartasSeleccionadas.size < 2) return@launch
            val c1 = cartasSeleccionadas[0]
            val c2 = cartasSeleccionadas[1]

            if (c1.id == c2.id) {
                marcarEmparejadas(c1.id)
                mensaje.value = "¡Muy bien!"
                if (cartas.all { it.emparejada || it.id == c1.id }) {
                    finalizarNivel()
                }
            } else {
                ocultarCartas(c1.uniqueId, c2.uniqueId)
                mensaje.value = "¡Intenta de nuevo!"
            }
            cartasSeleccionadas.clear()
        }
    }

    private fun marcarEmparejadas(idPareja: Int) {
        cartas.forEachIndexed { index, carta ->
            if (carta.id == idPareja) {
                cartas[index] = cartas[index].copy(emparejada = true, bocaArriba = true)
            }
        }
    }

    private fun ocultarCartas(uid1: Int, uid2: Int) {
        cartas.forEachIndexed { index, carta ->
            if (carta.uniqueId == uid1 || carta.uniqueId == uid2) {
                cartas[index] = cartas[index].copy(bocaArriba = false)
            }
        }
    }

    private fun finalizarNivel() {
        juegoTerminado.value = true
        mensaje.value = "¡Ejercicio Superado!"
        
        when(modoActual.intValue) {
            1 -> { 
                nivelModo1.intValue++
                repositorio.guardarNivelMemorama(1, nivelModo1.intValue)
            }
            2 -> { 
                nivelModo2.intValue++
                repositorio.guardarNivelMemorama(2, nivelModo2.intValue)
            }
            3 -> { 
                nivelModo3.intValue++
                repositorio.guardarNivelMemorama(3, nivelModo3.intValue)
            }
        }
    }

    fun siguienteNivel() {
        prepararNivel()
    }

    fun reiniciarJuego() {
        when(modoActual.intValue) {
            1 -> { nivelModo1.intValue = 1; repositorio.guardarNivelMemorama(1, 1) }
            2 -> { nivelModo2.intValue = 1; repositorio.guardarNivelMemorama(2, 1) }
            3 -> { nivelModo3.intValue = 1; repositorio.guardarNivelMemorama(3, 1) }
        }
        modoCompletado.value = false
        prepararNivel()
    }
}