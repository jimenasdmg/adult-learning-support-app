package com.example.aprendizajelectura.presentacion.viewmodel

import androidx.lifecycle.ViewModel
import com.example.aprendizajelectura.datos.repositorio.AuthRepositorio
import com.example.aprendizajelectura.datos.modelo.Usuario

class AuthViewModel : ViewModel() {

    private val repositorio = AuthRepositorio()

    fun registrar(
        nombre: String,
        correo: String,
        password: String,
        rol: String,
        codigoAsesor: String = "",
        resultado: (Boolean, String?) -> Unit
    ) {
        repositorio.registrarUsuario(
            nombre,
            correo,
            password,
            rol,
            codigoAsesor,
            resultado
        )
    }

    fun login(
        correo: String,
        password: String,
        resultado: (Boolean, String?) -> Unit
    ) {
        repositorio.login(
            correo,
            password,
            resultado
        )
    }

    fun generarCodigoParaAsesor(onCodigoGenerado: (String) -> Unit) {
        repositorio.generarCodigoUnico { codigo ->
            if (codigo != null) {
                onCodigoGenerado(codigo)
            }
        }
    }

    fun obtenerUsuarioActual(callback: (Usuario?) -> Unit) {
        repositorio.obtenerUsuarioActual(callback)
    }

    fun obtenerAprendices(asesorId: String, callback: (List<Usuario>) -> Unit) {
        repositorio.obtenerAprendicesDeAsesor(asesorId, callback)
    }

    fun cerrarSesion() {
        repositorio.cerrarSesion()
    }

}