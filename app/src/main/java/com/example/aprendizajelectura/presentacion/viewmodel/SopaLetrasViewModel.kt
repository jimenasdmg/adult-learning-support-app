package com.example.aprendizajelectura.presentacion.viewmodel

import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import com.example.aprendizajelectura.datos.repositorio.ProgresoRepositorio
import kotlin.random.Random

data class CeldaSopa(
    val letra: Char,
    val fila: Int,
    val columna: Int,
    var seleccionada: Boolean = false,
    var encontrada: Boolean = false
)

class SopaLetrasViewModel : ViewModel() {

    private val repositorio = ProgresoRepositorio()
    private val MAX_EJERCICIOS = 30

    private val palabrasFaciles = listOf(
        "SOL", "PAN", "MAR", "OJO", "SAL", "MAMA", "PAPA", "LUNA", "CASA", "MESA",
        "DADO", "PALA", "PINO", "LUPA", "BOTA", "MAPA", "TASA", "VELA", "SOFA", "PERA"
    )

    private val palabrasMedias = listOf(
        "LIBRO", "ARBOL", "FRUTA", "QUESO", "RATON", "CEBRA", "GLOBO", "HUEVO", "JABON", "LECHE",
        "NUBE", "PLUMA", "RADIO", "TIGRE", "ZORRO", "PIANO", "FUEGO", "LIMON", "MANOS", "NIEVE"
    ).map { it.uppercase() }
    
    private val palabrasDificiles = listOf(
        "ESCUELA", "MAESTRA", "ESTRELLA", "MANZANA", "NARANJA", "ELEFANTE", "JIRAFA", "PLANTAS",
        "AVESTRUZ", "BALLENA", "CAMALEON", "DORMIR", "ESCRITO", "FAMILIA", "GUITARRA", "HELADO",
        "IGLESIA", "JARDIN", "KILOGRAMO", "LAMPARA", "MONTAÑA", "NEVERA", "ORQUESTA", "PELICULA"
    ).map { it.uppercase() }

    val nivelActual = mutableIntStateOf(1)
    val tamanoCuadricula = mutableIntStateOf(6)
    
    val palabrasJuego = mutableStateListOf<String>()
    val palabrasEncontradas = mutableStateListOf<String>()
    val cuadricula = mutableStateListOf<CeldaSopa>()
    
    val mensaje = mutableStateOf("¡Encuentra las palabras!")
    val juegoTerminado = mutableStateOf(false)
    val modoCompletado = mutableStateOf(false)
    val palabraParaPronunciar = mutableStateOf<String?>(null)

    private val seleccionActual = mutableStateListOf<CeldaSopa>()

    init {
        cargarProgreso()
    }

    private fun cargarProgreso() {
        repositorio.obtenerProgreso { datos ->
            val nivelGuardado = (datos?.get("nivelSopaLetras") as? Long)?.toInt() ?: 1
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

        palabrasJuego.clear()
        palabrasEncontradas.clear()
        cuadricula.clear()
        seleccionActual.clear()
        juegoTerminado.value = false
        palabraParaPronunciar.value = null
        
        val seed = nivelActual.intValue.toLong()
        val random = Random(seed)
        
        val cantidadPalabras: Int
        val listaPalabras: List<String>
        
        when {
            nivelActual.intValue <= 5 -> { tamanoCuadricula.intValue = 6; cantidadPalabras = 3; listaPalabras = palabrasFaciles }
            nivelActual.intValue <= 10 -> { tamanoCuadricula.intValue = 7; cantidadPalabras = 4; listaPalabras = palabrasFaciles + palabrasMedias }
            nivelActual.intValue <= 15 -> { tamanoCuadricula.intValue = 8; cantidadPalabras = 5; listaPalabras = palabrasMedias }
            nivelActual.intValue <= 20 -> { tamanoCuadricula.intValue = 9; cantidadPalabras = 6; listaPalabras = palabrasMedias + palabrasDificiles }
            else -> { tamanoCuadricula.intValue = 10; cantidadPalabras = 7; listaPalabras = palabrasDificiles }
        }

        mensaje.value = "Ejercicio ${nivelActual.intValue}: Busca $cantidadPalabras palabras"

        val seleccion = listaPalabras.shuffled(random).take(cantidadPalabras)
        palabrasJuego.addAll(seleccion)

        val matriz = Array(tamanoCuadricula.intValue) { CharArray(tamanoCuadricula.intValue) { ' ' } }

        for (palabra in seleccion) {
            var colocada = false
            var intentos = 0
            while (!colocada && intentos < 200) {
                val horizontal = random.nextBoolean()
                val fila = random.nextInt(tamanoCuadricula.intValue)
                val col = random.nextInt(tamanoCuadricula.intValue)

                if (puedeColocar(matriz, palabra, fila, col, horizontal)) {
                    colocarPalabra(matriz, palabra, fila, col, horizontal)
                    colocada = true
                }
                intentos++
            }
        }

        val letrasPosibles = ('A'..'Z').toList()
        for (f in 0 until tamanoCuadricula.intValue) {
            for (c in 0 until tamanoCuadricula.intValue) {
                val letra = if (matriz[f][c] == ' ') letrasPosibles.random(random) else matriz[f][c]
                cuadricula.add(CeldaSopa(letra, f, c))
            }
        }
    }

    private fun puedeColocar(matriz: Array<CharArray>, palabra: String, fila: Int, col: Int, horizontal: Boolean): Boolean {
        if (horizontal) {
            if (col + palabra.length > tamanoCuadricula.intValue) return false
            for (i in palabra.indices) {
                if (matriz[fila][col + i] != ' ' && matriz[fila][col + i] != palabra[i]) return false
            }
        } else {
            if (fila + palabra.length > tamanoCuadricula.intValue) return false
            for (i in palabra.indices) {
                if (matriz[fila + i][col] != ' ' && matriz[fila + i][col] != palabra[i]) return false
            }
        }
        return true
    }

    private fun colocarPalabra(matriz: Array<CharArray>, palabra: String, fila: Int, col: Int, horizontal: Boolean) {
        for (i in palabra.indices) {
            if (horizontal) matriz[fila][col + i] = palabra[i]
            else matriz[fila + i][col] = palabra[i]
        }
    }

    fun onCeldaClick(celda: CeldaSopa) {
        if (juegoTerminado.value || modoCompletado.value) return

        val index = cuadricula.indexOf(celda)
        if (index == -1) return

        val nuevaCelda = celda.copy(seleccionada = !celda.seleccionada)
        cuadricula[index] = nuevaCelda

        if (nuevaCelda.seleccionada) {
            seleccionActual.add(nuevaCelda)
        } else {
            seleccionActual.removeIf { it.fila == celda.fila && it.columna == celda.columna }
        }

        verificarSeleccion()
    }

    private fun verificarSeleccion() {
        if (seleccionActual.isEmpty()) return

        val letrasH = seleccionActual.sortedWith(compareBy({ it.fila }, { it.columna }))
        val palabraH = letrasH.map { it.letra }.joinToString("")

        val letrasV = seleccionActual.sortedWith(compareBy({ it.columna }, { it.fila }))
        val palabraV = letrasV.map { it.letra }.joinToString("")
        
        for (palabra in palabrasJuego) {
            if (palabra !in palabrasEncontradas) {
                if (palabraH.contains(palabra) || palabraV.contains(palabra)) {
                    marcarComoEncontrada(palabra, palabraH, letrasH, palabraV, letrasV)
                    return
                }
            }
        }
    }

    private fun marcarComoEncontrada(palabra: String, pH: String, lH: List<CeldaSopa>, pV: String, lV: List<CeldaSopa>) {
        palabrasEncontradas.add(palabra)
        palabraParaPronunciar.value = palabra
        
        val celdasAEliminar = if (pH.contains(palabra)) {
            val start = pH.indexOf(palabra)
            lH.subList(start, start + palabra.length)
        } else {
            val start = pV.indexOf(palabra)
            lV.subList(start, start + palabra.length)
        }

        celdasAEliminar.forEach { sel ->
            val index = cuadricula.indexOfFirst { it.fila == sel.fila && it.columna == sel.columna }
            if (index != -1) {
                cuadricula[index] = cuadricula[index].copy(seleccionada = false, encontrada = true)
            }
        }

        deseleccionarTodo()
        mensaje.value = "¡Excelente!"

        if (palabrasEncontradas.size == palabrasJuego.size) {
            juegoTerminado.value = true
            if (nivelActual.intValue < MAX_EJERCICIOS) {
                nivelActual.intValue++
                repositorio.guardarNivelSopaLetras(nivelActual.intValue)
            } else {
                nivelActual.intValue++ // Para el contador visual
                repositorio.guardarNivelSopaLetras(nivelActual.intValue)
                // Se activará modoCompletado al intentar siguiente
            }
        }
    }

    private fun deseleccionarTodo() {
        seleccionActual.forEach { sel ->
            val index = cuadricula.indexOfFirst { it.fila == sel.fila && it.columna == sel.columna }
            if (index != -1) {
                cuadricula[index] = cuadricula[index].copy(seleccionada = false)
            }
        }
        seleccionActual.clear()
    }

    fun siguienteNivel() {
        if (nivelActual.intValue > MAX_EJERCICIOS) {
            modoCompletado.value = true
        } else {
            prepararNivel()
        }
    }

    fun reiniciarJuegoCompleto() {
        nivelActual.intValue = 1
        modoCompletado.value = false
        repositorio.guardarNivelSopaLetras(1)
        prepararNivel()
    }
}
