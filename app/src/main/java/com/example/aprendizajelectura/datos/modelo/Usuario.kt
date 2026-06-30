package com.example.aprendizajelectura.datos.modelo

import com.google.firebase.Timestamp

data class Usuario(
    val id: String = "",
    val nombre: String = "",
    val correo: String = "",
    val rol: String = "", // "ASESOR" o "APRENDIZ"
    val codigoAsesor: String = "", // Código generado si es ASESOR
    val asesorAsociadoId: String = "", // ID del asesor si es APRENDIZ
    val fechaRegistro: Timestamp? = null
)