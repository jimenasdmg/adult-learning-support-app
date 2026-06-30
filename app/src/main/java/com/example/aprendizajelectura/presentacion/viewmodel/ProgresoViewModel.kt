package com.example.aprendizajelectura.presentacion.viewmodel

import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import com.example.aprendizajelectura.datos.firebase.FirebaseCliente

class ProgresoViewModel: ViewModel() {

    val progresoBasico = mutableStateOf(0)
    val progresoMedio = mutableStateOf(0)
    val progresoAvanzado = mutableStateOf(0)

    fun cargarProgreso(){

        val usuario =
            FirebaseCliente.auth.currentUser?.uid
                ?: return

        FirebaseCliente.firestore
            .collection("progreso")
            .document(usuario)
            .get()
            .addOnSuccessListener {

                progresoBasico.value =
                    it.getLong("nivelBasico")?.toInt() ?: 0

                progresoMedio.value =
                    it.getLong("nivelMedio")?.toInt() ?: 0

                progresoAvanzado.value =
                    it.getLong("nivelAvanzado")?.toInt() ?: 0

            }

    }

}