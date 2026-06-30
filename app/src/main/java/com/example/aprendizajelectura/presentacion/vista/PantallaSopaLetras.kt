package com.example.aprendizajelectura.presentacion.vista

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Stars
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.foundation.Image
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import com.example.aprendizajelectura.R
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.aprendizajelectura.presentacion.viewmodel.SopaLetrasViewModel
import com.example.aprendizajelectura.utilidades.ReproductorAudio
import kotlinx.coroutines.delay

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PantallaSopaLetras(navController: NavController) {
    val context = LocalContext.current
    val viewModel: SopaLetrasViewModel = viewModel()
    val reproductor = remember { ReproductorAudio(context) }
    
    val tamano = viewModel.tamanoCuadricula.intValue
    val palabras = viewModel.palabrasJuego
    val palabrasEncontradas = viewModel.palabrasEncontradas
    val juegoTerminado by viewModel.juegoTerminado
    val modoCompletado by viewModel.modoCompletado
    val cuadricula = viewModel.cuadricula
    val palabraParaPronunciar by viewModel.palabraParaPronunciar
    val colorTematico = Color(0xFF15117C)
    val backgroundGradient = Brush.verticalGradient(
        colors = listOf(colorTematico, colorTematico.copy(alpha = 0.8f), Color(0xFF121212))
    )

    LaunchedEffect(Unit) {
        reproductor.reproducir("sopa_de_letras", esInstruccion = true)
    }

    LaunchedEffect(palabraParaPronunciar) {
        palabraParaPronunciar?.let {
            reproductor.reproducir(it.lowercase())
            viewModel.palabraParaPronunciar.value = null
        }
    }

    LaunchedEffect(juegoTerminado) {
        if (juegoTerminado) {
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
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = { viewModel.reiniciarJuegoCompleto() },
                    modifier = Modifier.background(Color.White.copy(alpha = 0.2f), CircleShape)
                ) {
                    Icon(Icons.Default.Refresh, contentDescription = "Reiniciar Todo", tint = Color.White)
                }
                
                Text("SOPA DE LETRAS", color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 22.sp)

                IconButton(
                    onClick = { navController.popBackStack() },
                    modifier = Modifier.background(Color.White.copy(alpha = 0.2f), CircleShape)
                ) {
                    Icon(Icons.Default.ArrowBack, contentDescription = "Volver", tint = Color.White)
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Cuadrícula o Pantalla de Éxito
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f, fill = false),
                shape = RoundedCornerShape(28.dp),
                elevation = CardDefaults.cardElevation(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White)
            ) {
                Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize().padding(20.dp)) {
                    if (modoCompletado) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(Icons.Default.Stars, null, tint = Color(0xFFFFD93D), modifier = Modifier.size(100.dp))
                            Spacer(modifier = Modifier.height(24.dp))
                            Text("¡EXCELENTE!", color = colorTematico, fontWeight = FontWeight.Black, fontSize = 28.sp)
                            Text("Has completado todas las sopas de letras.", textAlign = TextAlign.Center, fontSize = 16.sp, color = Color.Gray)
                        }
                    } else {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    color = colorTematico.copy(alpha = 0.1f),
                                    shape = RoundedCornerShape(16.dp)
                                ) {
                                    Text(
                                        text = "Ejercicio ${viewModel.nivelActual.intValue}",
                                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp),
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

                            Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxWidth()) {
                                LazyVerticalGrid(
                                    columns = GridCells.Fixed(tamano),
                                    modifier = Modifier.fillMaxWidth().aspectRatio(1f),
                                    userScrollEnabled = false
                                ) {
                                    items(cuadricula) { celda ->
                                        Box(
                                            modifier = Modifier
                                                .aspectRatio(1f)
                                                .padding(2.dp)
                                                .clip(RoundedCornerShape(8.dp))
                                                .background(
                                                    when {
                                                        celda.encontrada -> Color(0xFF4CAF50)
                                                        celda.seleccionada -> colorTematico.copy(alpha = 0.3f)
                                                        else -> Color(0xFFF5F5F5)
                                                    }
                                                )
                                                .clickable { viewModel.onCeldaClick(celda) },
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = celda.letra.toString(),
                                                fontSize = if(tamano > 8) 16.sp else 20.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = if (celda.encontrada) Color.White else Color(0xFF333333)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Palabras abajo
            if (!modoCompletado) {
                Surface(
                    color = Color.White.copy(alpha = 0.12f),
                    shape = RoundedCornerShape(24.dp),
                    modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)
                ) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Text(
                            "PALABRAS A ENCONTRAR:", 
                            color = Color.White, 
                            fontWeight = FontWeight.Bold, 
                            fontSize = 15.sp,
                            letterSpacing = 1.sp
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        FlowRow(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.Center,
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            palabras.forEach { palabra ->
                                val encontrada = palabrasEncontradas.contains(palabra)
                                Surface(
                                    color = if (encontrada) Color(0xFF4CAF50) else Color.White.copy(alpha = 0.25f),
                                    shape = RoundedCornerShape(14.dp),
                                    onClick = { reproductor.reproducir(palabra.lowercase()) },
                                    modifier = Modifier.padding(horizontal = 4.dp)
                                ) {
                                    Text(
                                        text = palabra,
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.sp,
                                        textDecoration = if (encontrada) androidx.compose.ui.text.style.TextDecoration.LineThrough else null
                                    )
                                }
                            }
                        }
                    }
                }
            }
            
            Spacer(modifier = Modifier.height(16.dp))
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
