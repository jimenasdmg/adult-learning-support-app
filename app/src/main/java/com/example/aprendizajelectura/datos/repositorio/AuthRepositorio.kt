package com.example.aprendizajelectura.datos.repositorio

import com.example.aprendizajelectura.datos.firebase.FirebaseCliente
import com.example.aprendizajelectura.datos.modelo.Usuario
import com.google.firebase.Timestamp
import com.google.firebase.firestore.FirebaseFirestore
import kotlin.random.Random

class AuthRepositorio {

    private val auth = FirebaseCliente.auth
    private val db = FirebaseCliente.firestore

    fun registrarUsuario(
        nombre: String,
        correo: String,
        password: String,
        rol: String,
        codigoAsesorIngresado: String = "",
        resultado: (Boolean, String?) -> Unit
    ) {
        if (rol == "ASESOR") {
            // Generar código único antes de crear la cuenta
            generarCodigoUnico { codigo ->
                if (codigo != null) {
                    crearCuentaFirebase(nombre, correo, password, rol, codigo, "", resultado)
                } else {
                    resultado(false, "Error al generar el código de asesor")
                }
            }
        } else {
            // Es APRENDIZ, buscar al asesor por el código ingresado
            db.collection("usuarios")
                .whereEqualTo("rol", "ASESOR")
                .whereEqualTo("codigoAsesor", codigoAsesorIngresado)
                .get()
                .addOnSuccessListener { documents ->
                    if (!documents.isEmpty) {
                        val asesorId = documents.documents[0].id
                        crearCuentaFirebase(nombre, correo, password, rol, "", asesorId, resultado)
                    } else {
                        resultado(false, "El código de asesor no es válido o no existe")
                    }
                }
                .addOnFailureListener {
                    resultado(false, "Error al validar el código")
                }
        }
    }

    private fun crearCuentaFirebase(
        nombre: String,
        correo: String,
        password: String,
        rol: String,
        codigoAsesor: String,
        asesorId: String,
        resultado: (Boolean, String?) -> Unit
    ) {
        auth.createUserWithEmailAndPassword(correo, password)
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    val firebaseUser = auth.currentUser
                    if (firebaseUser != null) {
                        val usuario = Usuario(
                            id = firebaseUser.uid,
                            nombre = nombre,
                            correo = correo,
                            rol = rol,
                            codigoAsesor = codigoAsesor,
                            asesorAsociadoId = asesorId,
                            fechaRegistro = Timestamp.now()
                        )

                        db.collection("usuarios")
                            .document(firebaseUser.uid)
                            .set(usuario)
                            .addOnSuccessListener {
                                resultado(true, null)
                            }
                            .addOnFailureListener {
                                resultado(false, "Error al guardar datos de usuario")
                            }
                    } else {
                        resultado(false, "Error al obtener usuario")
                    }
                } else {
                    resultado(false, task.exception?.message ?: "Error en el registro")
                }
            }
    }

    fun generarCodigoUnico(callback: (String?) -> Unit) {
        val codigo = (100000..999999).random().toString()
        db.collection("usuarios")
            .whereEqualTo("codigoAsesor", codigo)
            .get()
            .addOnSuccessListener { documents ->
                if (documents.isEmpty) {
                    callback(codigo)
                } else {
                    generarCodigoUnico(callback) // Reintentar si ya existe
                }
            }
            .addOnFailureListener {
                callback(null)
            }
    }

    fun login(
        correo: String,
        password: String,
        resultado: (Boolean, String?) -> Unit
    ) {
        auth.signInWithEmailAndPassword(correo, password)
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    obtenerUsuarioActual { usuario ->
                        if (usuario != null) {
                            resultado(true, usuario.rol)
                        } else {
                            resultado(false, null)
                        }
                    }
                } else {
                    resultado(false, null)
                }
            }
    }

    fun obtenerUsuarioActual(callback: (Usuario?) -> Unit) {
        val uid = auth.currentUser?.uid
        if (uid != null) {
            db.collection("usuarios").document(uid).get()
                .addOnSuccessListener { document ->
                    callback(document.toObject(Usuario::class.java))
                }
                .addOnFailureListener {
                    callback(null)
                }
        } else {
            callback(null)
        }
    }

    fun obtenerAprendicesDeAsesor(asesorId: String, callback: (List<Usuario>) -> Unit) {
        db.collection("usuarios")
            .whereEqualTo("rol", "APRENDIZ")
            .whereEqualTo("asesorAsociadoId", asesorId)
            .get()
            .addOnSuccessListener { documents ->
                val lista = documents.toObjects(Usuario::class.java)
                callback(lista)
            }
            .addOnFailureListener {
                callback(emptyList())
            }
    }

    fun cerrarSesion() {
        auth.signOut()
    }
}