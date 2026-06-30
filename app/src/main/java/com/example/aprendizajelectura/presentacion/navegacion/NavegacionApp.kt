package com.example.aprendizajelectura.presentacion.navegacion

import androidx.compose.runtime.Composable
import androidx.navigation.compose.*
import com.example.aprendizajelectura.presentacion.vista.*

@Composable
fun NavegacionApp(){

    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = "login"
    ){

        composable("login") {
            PantallaLogin(navController)
        }

        composable("registro") {
            PantallaRegistro(navController)
        }

        composable("menu") {
            PantallaMenu(navController)
        }

        composable("pantalla_asesor") {
            PantallaAsesor(navController)
        }

        composable("progreso") {
            PantallaProgreso(navController)
        }

        composable("nivel_basico") {
            PantallaNivelBasico(navController)
        }

        composable("nivel_medio") {
            PantallaNivelMedio(navController)
        }

        composable("nivel_avanzado") {
            PantallaNivelAvanzado(navController)
        }

        composable("reforzamiento") {
            PantallaReforzamiento(navController)
        }

        composable("ajustes") {
            PantallaAjustes(navController)
        }

        // Rutas para los 5 nuevos juegos
        composable("sopa_letras") {
            PantallaSopaLetras(navController)
        }

        composable("crucigrama") {
            PantallaCrucigrama(navController)
        }

        composable("memorama") {
            PantallaMemorama(navController)
        }

        composable("completar_palabra") {
            PantallaCompletarPalabra(navController)
        }

        composable("relacionar_audio") {
            PantallaRelacionarAudio(navController)
        }

    }

}