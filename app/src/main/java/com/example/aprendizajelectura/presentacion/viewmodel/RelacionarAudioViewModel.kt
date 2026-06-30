package com.example.aprendizajelectura.presentacion.viewmodel

import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.aprendizajelectura.datos.repositorio.ProgresoRepositorio
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

data class ElementoRelacion(
    val id: Int,
    val palabra: String,
    val imagen: String,
    val audio: String,
    var unido: Boolean = false,
    var seleccionado: Boolean = false
)

class RelacionarAudioViewModel : ViewModel() {

    private val repositorio = ProgresoRepositorio()
    private val MAX_EJERCICIOS = 5

    val modoJuego = mutableIntStateOf(1) 
    
    // Ejercicios individuales por modo
    val ejercicioModo1 = mutableIntStateOf(1)
    val ejercicioModo2 = mutableIntStateOf(1)
    val ejercicioModo3 = mutableIntStateOf(1)
    
    val mensaje = mutableStateOf("¡Relaciona los elementos!")
    val modoCompletado = mutableStateOf(false)

    val elementosIzquierda = mutableStateListOf<ElementoRelacion>()
    val elementosDerecha = mutableStateListOf<ElementoRelacion>()
    val elementosCentro = mutableStateListOf<ElementoRelacion>()
    val itemSeleccionadoCentro = mutableStateOf<ElementoRelacion?>(null)

    private val poolCompleto = listOf(
        ElementoRelacion(1, "GATO", "ria_gato", "gato"),
        ElementoRelacion(2, "PERRO", "ria_perro", "perro"),
        ElementoRelacion(3, "CASA", "ria_casa", "casa"),
        ElementoRelacion(4, "LUNA", "ria_luna", "luna"),
        ElementoRelacion(5, "SOL", "ria_sol", "sol"),
        ElementoRelacion(6, "PATO", "ria_pato", "pato"),
        ElementoRelacion(7, "MESA", "ria_mesa", "mesa"),
        ElementoRelacion(8, "BOLA", "ria_bola", "bola"),
        ElementoRelacion(9, "CEBRA", "ria_cebra", "ceb_ra"),
        ElementoRelacion(10, "DADO", "ria_dado", "dado"),
        ElementoRelacion(11, "NARANJA", "ria_naranja", "naranja"),
        ElementoRelacion(12, "UVA", "ria_uvas", "uva"),
        ElementoRelacion(13, "ROSA", "ria_rosa", "rosa"),
        ElementoRelacion(14, "ZAPATO", "ria_zapato", "zapato"),
        ElementoRelacion(15, "QUESO", "ria_queso", "queso")
    )

    init {
        cargarProgreso()
    }

    private fun cargarProgreso() {
        repositorio.obtenerProgreso { datos ->
            ejercicioModo1.intValue = (datos?.get("nivelRelacionarAudio1") as? Long)?.toInt() ?: 1
            ejercicioModo2.intValue = (datos?.get("nivelRelacionarAudio2") as? Long)?.toInt() ?: 1
            ejercicioModo3.intValue = (datos?.get("nivelRelacionarAudio3") as? Long)?.toInt() ?: 1
            verificarModoCompletado()
            prepararEjercicio()
        }
    }

    private fun verificarModoCompletado() {
        val ejercicioActual = when(modoJuego.intValue) {
            1 -> ejercicioModo1.intValue
            2 -> ejercicioModo2.intValue
            else -> ejercicioModo3.intValue
        }
        modoCompletado.value = ejercicioActual > MAX_EJERCICIOS
    }

    fun cambiarModo(nuevoModo: Int) {
        modoJuego.intValue = nuevoModo
        verificarModoCompletado()
        prepararEjercicio()
    }

    fun prepararEjercicio() {
        if (modoCompletado.value) {
            mensaje.value = "¡Has completado este modo!"
            return
        }

        elementosIzquierda.clear()
        elementosDerecha.clear()
        elementosCentro.clear()
        itemSeleccionadoCentro.value = null
        
        val ejercicioActual = when(modoJuego.intValue) {
            1 -> ejercicioModo1.intValue
            2 -> ejercicioModo2.intValue
            else -> ejercicioModo3.intValue
        }

        val poolFiltrado = when(modoJuego.intValue) {
            1 -> poolCompleto.shuffled().take(12)
            2 -> poolCompleto.reversed().take(12)
            else -> poolCompleto.sortedBy { it.palabra }.take(12)
        }

        val cantidad = if (ejercicioActual >= 3) 4 else 3
        val seleccion = poolFiltrado.shuffled().take(cantidad).map { it.copy(unido = false) }

        elementosCentro.addAll(seleccion.map { it.copy() })
        
        val mitad = seleccion.size / 2
        elementosIzquierda.addAll(seleccion.take(mitad).shuffled().map { it.copy() })
        elementosDerecha.addAll(seleccion.drop(mitad).shuffled().map { it.copy() })
        
        mensaje.value = "¡Relaciona los elementos!"
    }

    fun seleccionarCentro(item: ElementoRelacion) {
        if (item.unido || modoCompletado.value) return
        itemSeleccionadoCentro.value = item
    }

    fun intentarUnir(itemLateral: ElementoRelacion): Boolean {
        val centro = itemSeleccionadoCentro.value ?: return false
        if (itemLateral.unido || modoCompletado.value) return false

        return if (centro.id == itemLateral.id) {
            itemLateral.unido = true
            elementosCentro.find { it.id == itemLateral.id }?.unido = true
            
            mensaje.value = "¡Lo hiciste muy bien!"
            itemSeleccionadoCentro.value = null
            verificarFinEjercicio()
            true
        } else {
            mensaje.value = "Lo siento, vuelve a intentarlo"
            false
        }
    }

    private fun verificarFinEjercicio() {
        if (elementosCentro.all { it.unido }) {
            viewModelScope.launch {
                delay(1500)
                
                when(modoJuego.intValue) {
                    1 -> {
                        ejercicioModo1.intValue++
                        repositorio.guardarNivelRelacionarAudio(1, ejercicioModo1.intValue)
                    }
                    2 -> {
                        ejercicioModo2.intValue++
                        repositorio.guardarNivelRelacionarAudio(2, ejercicioModo2.intValue)
                    }
                    3 -> {
                        ejercicioModo3.intValue++
                        repositorio.guardarNivelRelacionarAudio(3, ejercicioModo3.intValue)
                    }
                }
                verificarModoCompletado()
                prepararEjercicio()
            }
        }
    }

    fun reiniciarJuego() {
        when(modoJuego.intValue) {
            1 -> { ejercicioModo1.intValue = 1; repositorio.guardarNivelRelacionarAudio(1, 1) }
            2 -> { ejercicioModo2.intValue = 1; repositorio.guardarNivelRelacionarAudio(2, 1) }
            3 -> { ejercicioModo3.intValue = 1; repositorio.guardarNivelRelacionarAudio(3, 1) }
        }
        modoCompletado.value = false
        prepararEjercicio()
    }
}
