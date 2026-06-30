package com.example.aprendizajelectura.presentacion.vista

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Stars
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.foundation.Image
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import com.example.aprendizajelectura.R
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.aprendizajelectura.presentacion.viewmodel.CrucigramaViewModel
import com.example.aprendizajelectura.utilidades.ReproductorAudio
import kotlinx.coroutines.delay

@Composable
fun PantallaCrucigrama(navController: NavController) {
    val context = LocalContext.current
    val viewModel: CrucigramaViewModel = viewModel()
    val reproductor = remember { ReproductorAudio(context) }
    
    val nivel by viewModel.nivelActual
    val tamano by viewModel.tamanoGrid
    val celdas = viewModel.celdas
    val pistas = viewModel.pistas
    val terminado by viewModel.juegoTerminado
    val modoCompletado by viewModel.modoCompletado

    val colorTematico = Color(0xD7012CA8)
    val backgroundGradient = Brush.verticalGradient(
        colors = listOf(colorTematico, colorTematico.copy(alpha = 0.8f), Color(0xFF121212))
    )

    LaunchedEffect(Unit) {
        reproductor.reproducir("crucigrama", esInstruccion = true)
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
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = { viewModel.reiniciarJuego() },
                    modifier = Modifier.background(Color.White.copy(alpha = 0.2f), CircleShape)
                ) {
                    Icon(Icons.Default.Refresh, contentDescription = "Reiniciar", tint = Color.White)
                }
                
                Text("CRUCIGRAMA", color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 22.sp)

                IconButton(
                    onClick = { navController.popBackStack() },
                    modifier = Modifier.background(Color.White.copy(alpha = 0.2f), CircleShape)
                ) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver", tint = Color.White)
                }
            }

            // Tablero o Pantalla de Éxito
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1.2f, fill = false),
                shape = RoundedCornerShape(28.dp),
                elevation = CardDefaults.cardElevation(12.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White)
            ) {
                Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize().padding(16.dp)) {
                    if (modoCompletado) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(Icons.Default.Stars, null, tint = Color(0xFFFFD93D), modifier = Modifier.size(100.dp))
                            Spacer(modifier = Modifier.height(24.dp))
                            Text("¡EXCELENTE!", color = colorTematico, fontWeight = FontWeight.Black, fontSize = 28.sp)
                            Text("Has completado todos los crucigramas.", textAlign = TextAlign.Center, fontSize = 16.sp, color = Color.Gray)
                        }
                    } else {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally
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
                                        text = "Ejercicio $nivel",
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

                            Box(modifier = Modifier.fillMaxWidth().aspectRatio(1f)) {
                                LazyVerticalGrid(
                                    columns = GridCells.Fixed(tamano),
                                    modifier = Modifier.fillMaxSize(),
                                    userScrollEnabled = false
                                ) {
                                    itemsIndexed(celdas) { _, celda ->
                                        if (celda.esBloqueada) {
                                            Box(modifier = Modifier.aspectRatio(1f))
                                        } else {
                                            Box(
                                                modifier = Modifier
                                                    .aspectRatio(1f)
                                                    .padding(1.dp)
                                                    .background(if (celda.esCorrecta) Color(0xFFC8E6C9) else Color(0xFFF8FAFC), RoundedCornerShape(4.dp))
                                                    .border(1.dp, if (celda.esCorrecta) Color(0xFF2E7D32) else Color(0xFFE2E8F0), RoundedCornerShape(4.dp)),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                if (celda.numeroPista != null) {
                                                    Text(
                                                        text = celda.numeroPista.toString(),
                                                        fontSize = 9.sp,
                                                        fontWeight = FontWeight.Bold,
                                                        modifier = Modifier.align(Alignment.TopStart).padding(2.dp),
                                                        color = colorTematico
                                                    )
                                                }
                                                BasicTextField(
                                                    value = celda.letraUsuario,
                                                    onValueChange = { nuevoValor ->
                                                        viewModel.onCeldaChange(celda, nuevoValor)
                                                    },
                                                    textStyle = TextStyle(
                                                        textAlign = TextAlign.Center,
                                                        fontSize = if(tamano > 8) 12.sp else 16.sp,
                                                        fontWeight = FontWeight.Black,
                                                        color = if (celda.esCorrecta) Color(0xFF2E7D32) else Color.Black
                                                    ),
                                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text),
                                                    singleLine = true,
                                                    enabled = !terminado && !celda.esLetraPista,
                                                    modifier = Modifier.fillMaxWidth()
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Pistas
            if (!modoCompletado) {
                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    shape = RoundedCornerShape(28.dp),
                    color = Color.White.copy(alpha = 0.12f),
                    border = androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(alpha = 0.1f))
                ) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Text(
                            "PISTAS PARA RESOLVER", 
                            fontWeight = FontWeight.ExtraBold, 
                            color = Color.White, 
                            fontSize = 15.sp,
                            letterSpacing = 0.5.sp
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                            contentPadding = PaddingValues(bottom = 8.dp)
                        ) {
                            items(pistas) { pista ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(12.dp))
                                        .clickable { reproductor.reproducir(pista.audioClave.lowercase()) }
                                        .padding(vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        modifier = Modifier.width(36.dp)
                                    ) {
                                        Icon(
                                            imageVector = if(pista.esHorizontal) Icons.AutoMirrored.Filled.ArrowForward else Icons.Default.ArrowDownward,
                                            contentDescription = null,
                                            modifier = Modifier.size(14.dp),
                                            tint = Color.White.copy(alpha = 0.8f)
                                        )
                                        Text("${pista.numero}", fontSize = 16.sp, fontWeight = FontWeight.ExtraBold, color = Color.White)
                                    }
                                    
                                    Spacer(modifier = Modifier.width(12.dp))
                                    
                                    Text(
                                        text = pista.descripcion, 
                                        fontSize = 14.sp, 
                                        color = Color.White, 
                                        modifier = Modifier.weight(1f),
                                        lineHeight = 18.sp
                                    )
                                    
                                    Surface(
                                        onClick = { reproductor.reproducir(pista.audioClave.lowercase()) },
                                        color = Color.White.copy(alpha = 0.2f),
                                        shape = CircleShape,
                                        modifier = Modifier.size(36.dp)
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(
                                                Icons.Default.PlayArrow, 
                                                contentDescription = "Reproducir", 
                                                tint = Color.White, 
                                                modifier = Modifier.size(20.dp)
                                            )
                                        }
                                    }
                                }
                                HorizontalDivider(modifier = Modifier.padding(top = 4.dp), color = Color.White.copy(alpha = 0.15f))
                            }
                        }
                    }
                }
            }
            
            Spacer(modifier = Modifier.height(8.dp))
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
