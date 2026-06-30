package com.example.aprendizajelectura.presentacion.vista

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Backspace
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Stars
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import com.example.aprendizajelectura.R
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.aprendizajelectura.presentacion.viewmodel.CompletarPalabraViewModel
import com.example.aprendizajelectura.utilidades.PreferenciasManager
import com.example.aprendizajelectura.utilidades.ReproductorAudio

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PantallaCompletarPalabra(navController: NavController) {
    val context = LocalContext.current
    val viewModel: CompletarPalabraViewModel = viewModel()
    val reproductor = remember { ReproductorAudio(context) }
    val prefs = remember { PreferenciasManager(context) }
    
    val modo by viewModel.modoActual
    val ejercicioFacil by viewModel.ejercicioActualFacil
    val ejercicioMedio by viewModel.ejercicioActualMedio
    val ejercicioDificil by viewModel.ejercicioActualDificil
    val modoCompletado = viewModel.modoCompletado

    val modo1Completado = ejercicioFacil > 20
    val modo2Completado = ejercicioMedio > 20

    val nivelDisplay = when(modo) {
        1 -> ejercicioFacil
        2 -> ejercicioMedio
        else -> ejercicioDificil
    }
    
    val modoTexto = when(modo) {
        1 -> "Modo fácil"
        2 -> "Modo medio"
        else -> "Modo difícil"
    }
    
    val retoActual = viewModel.retoActivo
    val letrasLlenadas = viewModel.letrasLlenadas
    val colorTematico = when(modo) {
        1 -> Color(0xFF02477E)
        2 -> Color(0xFF5B2E91)
        else -> Color(0xFF1B5E20)
    }
    
    val backgroundGradient = Brush.verticalGradient(
        colors = listOf(colorTematico, colorTematico.copy(alpha = 0.8f), Color(0xFF121212))
    )

    var esPrimerInicio by remember { mutableStateOf(true) }
    var instruccionEnProgreso by remember { mutableStateOf(true) } // Iniciamos en true para dar prioridad

    // Manejo de Instrucciones
    LaunchedEffect(modo) {
        instruccionEnProgreso = true
        reproductor.detener()
        
        // Siempre reproducir completar_palabra al iniciar o cambiar de modo
        val compExito = reproductor.reproducir("completar_palabra", esInstruccion = true)
        if (compExito) {
            reproductor.onCompletion = {
                instruccionEnProgreso = false
                reproductor.onCompletion = null
            }
        } else {
            instruccionEnProgreso = false
        }
        
        if (esPrimerInicio) {
            esPrimerInicio = false
        }
    }

    // Manejo del Audio del Reto (Palabra actual)
    LaunchedEffect(retoActual, instruccionEnProgreso) {
        // Solo reproducir si las instrucciones terminaron
        if (!modoCompletado && retoActual != null && !instruccionEnProgreso) {
            reproductor.reproducir(retoActual.palabraCompleta.lowercase())
        }
    }

    DisposableEffect(Unit) { onDispose { reproductor.detener() } }

    Box(modifier = Modifier.fillMaxSize().background(backgroundGradient)) {
        if (viewModel.cargandoDatos) {
            CircularProgressIndicator(modifier = Modifier.align(Alignment.Center), color = Color.White)
        } else {
            Column(
                modifier = Modifier.fillMaxSize().statusBarsPadding().padding(horizontal = 20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth().padding(top = 8.dp, bottom = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = { viewModel.reiniciarModo() },
                        modifier = Modifier.background(Color.White.copy(alpha = 0.2f), CircleShape)
                    ) {
                        Icon(Icons.Default.Refresh, contentDescription = "Reiniciar", tint = Color.White)
                    }
                    
                    Text("COMPLETAR PALABRA", color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 22.sp)

                    IconButton(
                        onClick = { navController.popBackStack() },
                        modifier = Modifier.background(Color.White.copy(alpha = 0.2f), CircleShape)
                    ) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver", tint = Color.White)
                    }
                }

                // Selector de Modos
                Surface(
                    color = Color.White.copy(alpha = 0.15f),
                    shape = RoundedCornerShape(24.dp),
                    modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp)
                ) {
                    Row(modifier = Modifier.padding(6.dp), horizontalArrangement = Arrangement.SpaceEvenly) {
                        listOf("Modo fácil" to 1, "Modo medio" to 2, "Modo difícil" to 3).forEach { (label, m) ->
                            val seleccionado = modo == m
                            val estaBloqueado = prefs.restriccionNiveles && (
                                    (m == 2 && !modo1Completado) ||
                                    (m == 3 && !modo2Completado)
                            )
                            Surface(
                                onClick = { 
                                    if (!estaBloqueado) {
                                        viewModel.cambiarModo(m)
                                    } else {
                                        reproductor.reproducir("nivel_bloqueado")
                                    }
                                },
                                color = if (seleccionado) Color.White else Color.Transparent,
                                shape = RoundedCornerShape(18.dp),
                                modifier = Modifier.weight(1f).height(36.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        if (estaBloqueado) {
                                            Icon(
                                                imageVector = Icons.Default.Lock,
                                                contentDescription = null,
                                                tint = Color.White.copy(alpha = 0.5f),
                                                modifier = Modifier.size(12.dp).padding(end = 4.dp)
                                            )
                                        }
                                        Text(
                                            label, 
                                            color = if (seleccionado) colorTematico else if (estaBloqueado) Color.White.copy(alpha = 0.5f) else Color.White, 
                                            fontWeight = FontWeight.Bold, 
                                            fontSize = 11.sp
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Contenido Principal
                Card(
                    modifier = Modifier.fillMaxWidth().weight(1f).padding(vertical = 8.dp),
                    shape = RoundedCornerShape(32.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 12.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White)
                ) {
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize().padding(16.dp)) {
                        if (modoCompletado) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center,
                                modifier = Modifier.verticalScroll(rememberScrollState())
                            ) {
                                Icon(Icons.Default.Stars, contentDescription = null, tint = Color(0xFFFFD93D), modifier = Modifier.size(100.dp))
                                Spacer(modifier = Modifier.height(24.dp))
                                Text("¡FELICIDADES!", color = colorTematico, fontWeight = FontWeight.Black, fontSize = 28.sp)
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    "Has completado todos los ejercicios del $modoTexto.",
                                    textAlign = TextAlign.Center,
                                    fontSize = 18.sp,
                                    color = Color.DarkGray,
                                    modifier = Modifier.padding(horizontal = 16.dp)
                                )
                            }
                        } else if (retoActual != null) {
                            Column(
                                modifier = Modifier.fillMaxSize(), 
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Top
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Surface(
                                        color = colorTematico.copy(alpha = 0.1f),
                                        shape = RoundedCornerShape(16.dp)
                                    ) {
                                        Text(
                                            text = "Ejercicio $nivelDisplay",
                                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                                            color = colorTematico,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 16.sp
                                        )
                                    }

                                    Image(
                                        painter = painterResource(id = R.drawable.logotipo),
                                        contentDescription = "Logo",
                                        modifier = Modifier.height(30.dp),
                                        contentScale = ContentScale.Fit
                                    )
                                }

                                Card(
                                    shape = RoundedCornerShape(28.dp),
                                    elevation = CardDefaults.cardElevation(6.dp),
                                    modifier = Modifier
                                        .size(if (retoActual.esFrase) 160.dp else 200.dp)
                                        .clickable { 
                                            if (!instruccionEnProgreso) {
                                                reproductor.reproducir(retoActual.palabraCompleta.lowercase()) 
                                            }
                                        },
                                    colors = CardDefaults.cardColors(containerColor = Color.White)
                                ) {
                                    val imageId = LocalContext.current.resources.getIdentifier(retoActual.imagenRes, "raw", LocalContext.current.packageName)
                                    if (imageId != 0) Image(painter = painterResource(imageId), contentDescription = null, modifier = Modifier.fillMaxSize().padding(12.dp), contentScale = ContentScale.Fit)
                                }
                                
                                Spacer(modifier = Modifier.height(24.dp))
                                
                                val palabras = retoActual.palabraCompleta.split(" ")
                                var idx = 0
                                FlowRow(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center, verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                    palabras.forEach { palabra ->
                                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                            palabra.forEach { _ ->
                                                if (idx < letrasLlenadas.size) {
                                                    val L = letrasLlenadas[idx]
                                                    val esHueco = retoActual.indicesFaltantes.contains(idx)
                                                    Box(
                                                        modifier = Modifier
                                                            .size(if(retoActual.esFrase) 34.dp else 46.dp)
                                                            .clip(RoundedCornerShape(10.dp))
                                                            .background(if (esHueco && L.isEmpty()) Color(0xFFF1F5F9) else colorTematico.copy(alpha = 0.1f))
                                                            .border(2.dp, if (esHueco && L.isNotEmpty()) colorTematico else Color.Transparent, RoundedCornerShape(10.dp)),
                                                        contentAlignment = Alignment.Center
                                                    ) { 
                                                        Text(text = if (L.isEmpty()) "_" else L, fontSize = if(retoActual.esFrase) 18.sp else 26.sp, fontWeight = FontWeight.ExtraBold, color = if (esHueco) colorTematico else Color.DarkGray) 
                                                    }
                                                }
                                                idx++
                                            }
                                        }
                                        idx++ // espacio
                                        Spacer(modifier = Modifier.width(8.dp))
                                    }
                                }
                                
                                Spacer(modifier = Modifier.weight(1f))
                                
                                FlowRow(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
                                    retoActual.opciones.forEach { letra ->
                                        Surface(
                                            onClick = { 
                                                reproductor.reproducir(letra.toString().lowercase())
                                                viewModel.agregarLetra(letra) 
                                            }, 
                                            modifier = Modifier.padding(4.dp).size(52.dp), 
                                            shape = RoundedCornerShape(12.dp), 
                                            color = colorTematico.copy(alpha = 0.1f)
                                        ) {
                                            Box(contentAlignment = Alignment.Center) {
                                                Text(letra.toString(), color = colorTematico, fontSize = 22.sp, fontWeight = FontWeight.ExtraBold)
                                            }
                                        }
                                    }
                                    Surface(
                                        onClick = { viewModel.borrarUltimaLetra() }, 
                                        modifier = Modifier.padding(4.dp).size(52.dp), 
                                        shape = RoundedCornerShape(12.dp),
                                        color = Color(0xFFF43F5E).copy(alpha = 0.1f)
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(Icons.AutoMirrored.Filled.Backspace, contentDescription = null, tint = Color(0xFFF43F5E), modifier = Modifier.size(24.dp))
                                        }
                                    }
                                }
                                Spacer(modifier = Modifier.height(16.dp))
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(24.dp))
            }
        }

        // CAPA DE BLOQUEO: Impide interacción mientras se reproduce audio
        if (reproductor.estaReproduciendo) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .zIndex(100f)
                    .pointerInput(Unit) {
                        detectTapGestures { }
                    }
                    .background(Color.Black.copy(alpha = 0.01f))
            )
        }
    }
}
