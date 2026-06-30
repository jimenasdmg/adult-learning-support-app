package com.example.aprendizajelectura.presentacion.vista

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Stars
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.aprendizajelectura.R
import com.example.aprendizajelectura.presentacion.viewmodel.CartaMemorama
import com.example.aprendizajelectura.presentacion.viewmodel.MemoramaViewModel
import com.example.aprendizajelectura.utilidades.PreferenciasManager
import com.example.aprendizajelectura.utilidades.ReproductorAudio
import kotlinx.coroutines.delay

@Composable
fun PantallaMemorama(navController: NavController) {
    val context = LocalContext.current
    val viewModel: MemoramaViewModel = viewModel()
    val reproductor = remember { ReproductorAudio(context) }
    val prefs = remember { PreferenciasManager(context) }
    
    val modo by viewModel.modoActual
    val nivel = when(modo) {
        1 -> viewModel.nivelModo1.intValue
        2 -> viewModel.nivelModo2.intValue
        else -> viewModel.nivelModo3.intValue
    }
    
    val modoTexto = when(modo) {
        1 -> "Modo fácil"
        2 -> "Modo medio"
        else -> "Modo difícil"
    }

    val modo1Completado = viewModel.nivelModo1.intValue > 5
    val modo2Completado = viewModel.nivelModo2.intValue > 5
    
    val terminado by viewModel.juegoTerminado
    val modoCompletado by viewModel.modoCompletado
    val cartas = viewModel.cartas

    val colorTematico = when(modo) {
        1 -> Color(0xFF110A69)
        2 -> Color(0xFF3B1481)
        3 -> Color(0xFF004942)
        else -> Color(0xFF2D248C)
    }

    val backgroundGradient = Brush.verticalGradient(
        colors = listOf(colorTematico, colorTematico.copy(alpha = 0.8f), Color(0xFF121212))
    )

    var esPrimerInicio by remember { mutableStateOf(true) }

    LaunchedEffect(modo) {
        if (esPrimerInicio) {
            val introExito = reproductor.reproducir("memorama", esInstruccion = true)
            if (introExito) {
                reproductor.onCompletion = {
                    val audioModo = when (modo) {
                        1 -> "memorama_modo_facil"
                        2 -> "memorama_modo_medio"
                        else -> "memorama_modo_dificil"
                    }
                    reproductor.reproducir(audioModo, esInstruccion = true)
                    reproductor.onCompletion = null
                }
            } else {
                val audioModo = when (modo) {
                    1 -> "memorama_modo_facil"
                    2 -> "memorama_modo_medio"
                    else -> "memorama_modo_dificil"
                }
                reproductor.reproducir(audioModo, esInstruccion = true)
            }
            esPrimerInicio = false
        } else {
            val audioModo = when (modo) {
                1 -> "memorama_modo_facil"
                2 -> "memorama_modo_medio"
                else -> "memorama_modo_dificil"
            }
            reproductor.reproducir(audioModo, esInstruccion = true)
        }
    }

    LaunchedEffect(terminado) {
        if (terminado) {
            delay(2000)
            viewModel.siguienteNivel()
        }
    }

    DisposableEffect(Unit) {
        onDispose { reproductor.detener() }
    }

    Box(modifier = Modifier.fillMaxSize().background(backgroundGradient)) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .padding(horizontal = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth().padding(top = 8.dp, bottom = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = { viewModel.reiniciarJuego() },
                    modifier = Modifier.background(Color.White.copy(alpha = 0.2f), CircleShape)
                ) {
                    Icon(Icons.Default.Refresh, contentDescription = "Reiniciar", tint = Color.White)
                }
                
                Text("MEMORAMA", color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 20.sp)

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

            Card(
                modifier = Modifier.fillMaxWidth().weight(1f),
                shape = RoundedCornerShape(32.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 12.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White)
            ) {
                Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize().padding(12.dp)) {
                    if (modoCompletado) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(Icons.Default.Stars, null, tint = Color(0xFFFFD93D), modifier = Modifier.size(100.dp))
                            Spacer(modifier = Modifier.height(24.dp))
                            Text("¡EXCELENTE!", color = colorTematico, fontWeight = FontWeight.Black, fontSize = 28.sp)
                            Text("Has completado este modo del memorama.", textAlign = TextAlign.Center, fontSize = 16.sp, color = Color.Gray)
                        }
                    } else {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    color = colorTematico.copy(alpha = 0.1f),
                                    shape = RoundedCornerShape(16.dp)
                                ) {
                                    Text(
                                        text = "Ejercicio $nivel",
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                        color = colorTematico,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.sp
                                    )
                                }

                                Image(
                                    painter = painterResource(id = R.drawable.logotipo),
                                    contentDescription = "Logo",
                                    modifier = Modifier.height(30.dp),
                                    contentScale = ContentScale.Fit
                                )
                            }

                            Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.Center) {
                                LazyVerticalGrid(
                                    columns = GridCells.Fixed(if (modo == 3) 4 else 3),
                                    modifier = Modifier.fillMaxWidth(),
                                    contentPadding = PaddingValues(4.dp),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp),
                                    userScrollEnabled = true
                                ) {
                                    items(cartas, key = { it.uniqueId }) { carta ->
                                        CartaItem(carta, colorTematico) { 
                                            viewModel.onCartaClick(carta) { audio -> reproductor.reproducir(audio) }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(24.dp))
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

@Composable
fun CartaItem(carta: CartaMemorama, colorBase: Color, onClick: () -> Unit) {
    val context = LocalContext.current
    val containerColor = when {
        carta.emparejada -> Color(0xFFC8E6C9) 
        carta.bocaArriba -> Color.White
        else -> colorBase
    }
    val contentColor = when {
        carta.emparejada -> Color(0xFF2E7D32) 
        else -> colorBase
    }
    Card(
        modifier = Modifier.aspectRatio(0.8f).clickable(enabled = !carta.emparejada && !carta.bocaArriba) { onClick() },
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(if (carta.bocaArriba || carta.emparejada) 0.dp else 6.dp),
        colors = CardDefaults.cardColors(containerColor = containerColor),
        border = if (carta.emparejada) BorderStroke(2.dp, Color(0xFF4CAF50) ) else null
    ) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            if (carta.bocaArriba || carta.emparejada) {
                if (carta.esImagen) {
                    val imageId = context.resources.getIdentifier(carta.imagen, "raw", context.packageName)
                    if (imageId != 0) Image(painter = painterResource(imageId), contentDescription = null, modifier = Modifier.padding(6.dp).fillMaxSize(), contentScale = ContentScale.Fit)
                } else {
                    Text(text = carta.contenido, fontSize = if (carta.contenido.length > 5) 11.sp else 20.sp, fontWeight = FontWeight.Black, color = contentColor, textAlign = TextAlign.Center, modifier = Modifier.padding(2.dp))
                }
            } else { Text("?", fontSize = 24.sp, color = Color.White, fontWeight = FontWeight.Black) }
        }
    }
}
