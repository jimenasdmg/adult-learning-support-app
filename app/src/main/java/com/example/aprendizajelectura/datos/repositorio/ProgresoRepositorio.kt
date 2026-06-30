package com.example.aprendizajelectura.datos.repositorio

import com.example.aprendizajelectura.datos.firebase.FirebaseCliente
import com.google.firebase.firestore.SetOptions

class ProgresoRepositorio {

    private val db = FirebaseCliente.firestore
    private val auth = FirebaseCliente.auth

    fun guardarProgresoBasico(progreso: Int) {
        val usuarioId = auth.currentUser?.uid ?: return
        db.collection("progreso").document(usuarioId).set(mapOf("nivelBasico" to progreso), SetOptions.merge())
    }

    fun guardarProgresoMedio(progreso: Int) {
        val usuarioId = auth.currentUser?.uid ?: return
        db.collection("progreso").document(usuarioId).set(mapOf("nivelMedio" to progreso), SetOptions.merge())
    }

    fun guardarProgresoAvanzado(progreso: Int) {
        val usuarioId = auth.currentUser?.uid ?: return
        db.collection("progreso").document(usuarioId).set(mapOf("nivelAvanzado" to progreso), SetOptions.merge())
    }

    fun guardarAciertosDetalladosBasico(mapa: Map<Int, Int>) {
        val usuarioId = auth.currentUser?.uid ?: return
        val mapaString = mapa.mapKeys { it.key.toString() }
        db.collection("progreso").document(usuarioId).set(mapOf("aciertosDetalladosBasico" to mapaString), SetOptions.merge())
    }

    fun guardarAciertosDetalladosMedio(mapa: Map<Int, Int>) {
        val usuarioId = auth.currentUser?.uid ?: return
        val mapaString = mapa.mapKeys { it.key.toString() }
        db.collection("progreso").document(usuarioId).set(mapOf("aciertosDetalladosMedio" to mapaString), SetOptions.merge())
    }

    fun guardarAciertosDetalladosCompuestas(mapa: Map<Int, Int>) {
        val usuarioId = auth.currentUser?.uid ?: return
        val mapaString = mapa.mapKeys { it.key.toString() }
        db.collection("progreso").document(usuarioId).set(mapOf("aciertosDetalladosCompuestas" to mapaString), SetOptions.merge())
    }

    fun guardarAciertosDetalladosInversas(mapa: Map<Int, Int>) {
        val usuarioId = auth.currentUser?.uid ?: return
        val mapaString = mapa.mapKeys { it.key.toString() }
        db.collection("progreso").document(usuarioId).set(mapOf("aciertosDetalladosInversas" to mapaString), SetOptions.merge())
    }

    fun guardarAciertosDetalladosDictado(mapa: Map<Int, Int>) {
        val usuarioId = auth.currentUser?.uid ?: return
        val mapaString = mapa.mapKeys { it.key.toString() }
        db.collection("progreso").document(usuarioId).set(mapOf("aciertosDetalladosDictado" to mapaString), SetOptions.merge())
    }

    // --- FUNCIONES PARA JUEGOS ---

    fun guardarNivelSopaLetras(nivel: Int) {
        val usuarioId = auth.currentUser?.uid ?: return
        db.collection("progreso").document(usuarioId).set(mapOf("nivelSopaLetras" to nivel), SetOptions.merge())
    }

    fun guardarNivelCompletarPalabra(nivel: Int) {
        val usuarioId = auth.currentUser?.uid ?: return
        db.collection("progreso").document(usuarioId).set(mapOf("nivelCompletarPalabra" to nivel), SetOptions.merge())
    }

    fun guardarNivelCompletarPalabraModo(modo: Int, nivel: Int) {
        val usuarioId = auth.currentUser?.uid ?: return
        val clave = when(modo) {
            1 -> "nivelCompletarFacil"
            2 -> "nivelCompletarMedio"
            else -> "nivelCompletarDificil"
        }
        db.collection("progreso").document(usuarioId).set(mapOf(clave to nivel), SetOptions.merge())
    }

    fun guardarNivelCrucigrama(nivel: Int) {
        val usuarioId = auth.currentUser?.uid ?: return
        db.collection("progreso").document(usuarioId).set(mapOf("nivelCrucigrama" to nivel), SetOptions.merge())
    }

    fun guardarNivelRelacionarAudio(modo: Int, nivel: Int) {
        val usuarioId = auth.currentUser?.uid ?: return
        db.collection("progreso").document(usuarioId).set(mapOf("nivelRelacionarAudio$modo" to nivel), SetOptions.merge())
    }

    fun guardarNivelMemorama(modo: Int, nivel: Int) {
        val usuarioId = auth.currentUser?.uid ?: return
        db.collection("progreso").document(usuarioId).set(mapOf( "nivelMemorama$modo" to nivel), SetOptions.merge())
    }

    fun obtenerProgreso(callback: (Map<String, Any>?) -> Unit) {
        val usuarioId = auth.currentUser?.uid ?: return callback(null)
        obtenerProgresoDeUsuario(usuarioId, callback)
    }

    fun obtenerProgresoDeUsuario(usuarioId: String, callback: (Map<String, Any>?) -> Unit) {
        db.collection("progreso").document(usuarioId).get()
            .addOnSuccessListener { document -> callback(document.data) }
            .addOnFailureListener { callback(null) }
    }
}