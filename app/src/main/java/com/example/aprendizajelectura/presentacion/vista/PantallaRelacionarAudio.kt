package com.example.aprendizajelectura.presentacion.vista

import androidx.compose.animation.*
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
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Stars
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ArrowBack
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
import com.example.aprendizajelectura.presentacion.viewmodel.ElementoRelacion
import com.example.aprendizajelectura.presentacion.viewmodel.RelacionarAudioViewModel
import com.example.aprendizajelectura.utilidades.PreferenciasManager
import com.example.aprendizajelectura.utilidades.ReproductorAudio

@Composable
fun PantallaRelacionarAudio(navController: NavController) {
    val context = LocalContext.current
    val viewModel: RelacionarAudioViewModel = viewModel()
    val reproductor = remember { ReproductorAudio(context) }
    val prefs = remember { PreferenciasManager(context) }
    
    val modo by viewModel.modoJuego
    val ejercicio = when(modo) {
        1 -> viewModel.ejercicioModo1.intValue
        2 -> viewModel.ejercicioModo2.intValue
        else -> viewModel.ejercicioModo3.intValue
    }
    
    val modoTexto = when(modo) {
        1 -> "Modo audio"
        2 -> "Modo imagen"
        else -> "Modo escritura"
    }

    val modo1Completado = viewModel.ejercicioModo1.intValue > 5
    val modo2Completado = viewModel.ejercicioModo2.intValue > 5
    
    val mensaje by viewModel.mensaje
    val modoCompletado by viewModel.modoCompletado
    val seleccionadoCentro by viewModel.itemSeleccionadoCentro
    var textoEscritura by remember { mutableStateOf("") }

    LaunchedEffect(mensaje) {
        when (mensaje) {
            "¡Lo hiciste muy bien!" -> reproductor.reproducir("bien")
            "Lo siento, vuelve a intentarlo" -> reproductor.reproducir("vuelve_a_intentarlo")
        }
    }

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
            val introExito = reproductor.reproducir("juegos_reforzamiento", esInstruccion = true)
            if (introExito) {
                reproductor.onCompletion = {
                    val audioModo = when (modo) {
                        1 -> "relacionar_modo_audio"
                        2 -> "relacionar_modo_imagen"
                        else -> "relacionar_modo_escritura"
                    }
                    reproductor.reproducir(audioModo, esInstruccion = true)
                    reproductor.onCompletion = null
                }
            } else {
                val audioModo = when (modo) {
                    1 -> "relacionar_modo_audio"
                    2 -> "relacionar_modo_imagen"
                    else -> "relacionar_modo_escritura"
                }
                reproductor.reproducir(audioModo, esInstruccion = true)
            }
            esPrimerInicio = false
        } else {
            val audioModo = when (modo) {
                1 -> "relacionar_modo_audio"
                2 -> "relacionar_modo_imagen"
                else -> "relacionar_modo_escritura"
            }
            reproductor.reproducir(audioModo, esInstruccion = true)
        }
    }

    DisposableEffect(Unit) { onDispose { reproductor.detener() } }

    Box(modifier = Modifier.fillMaxSize().background(backgroundGradient)) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .padding(horizontal = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth().padding(top = 8.dp, bottom = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = { viewModel.reiniciarJuego() }, modifier = Modifier.background(Color.White.copy(alpha = 0.2f), CircleShape)) {
                    Icon(Icons.Default.Refresh, contentDescription = "Reiniciar", tint = Color.White)
                }

                Text("RELACIONAR", color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 20.sp)

                IconButton(onClick = { navController.popBackStack() }, modifier = Modifier.background(Color.White.copy(alpha = 0.2f), CircleShape) ) {
                    Icon(Icons.Default.ArrowBack, contentDescription = "Volver", tint = Color.White)
                }
            }

            // Selector de Modos (Tabs)
            Surface(
                color = Color.White.copy(alpha = 0.15f),
                shape = RoundedCornerShape(24.dp),
                modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp)
            ) {
                Row(modifier = Modifier.padding(6.dp), horizontalArrangement = Arrangement.SpaceEvenly) {
                    listOf("Modo audio" to 1, "Modo imagen" to 2, "Modo escritura" to 3).forEach { (label, m) ->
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
                                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(horizontal = 4.dp)) {
                                    if (estaBloqueado) {
                                        Icon(
                                            imageVector = Icons.Default.Lock,
                                            contentDescription = null,
                                            tint = Color.White.copy(alpha = 0.5f),
                                            modifier = Modifier.size(10.dp).padding(end = 2.dp)
                                        )
                                    }
                                    Text(
                                        label, 
                                        color = if (seleccionado) colorTematico else if (estaBloqueado) Color.White.copy(alpha = 0.5f) else Color.White, 
                                        fontWeight = FontWeight.Bold, 
                                        fontSize = 10.sp, 
                                        textAlign = TextAlign.Center
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Tarjeta Principal
            Card(
                modifier = Modifier.fillMaxWidth().weight(1f, fill = false),
                shape = RoundedCornerShape(32.dp),
                elevation = CardDefaults.cardElevation(12.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White)
            ) {
                Column(
                    modifier = Modifier.padding(24.dp).fillMaxSize(), 
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Top
                ) {
                    if (modoCompletado) {
                        Column(modifier = Modifier.fillMaxWidth().fillMaxHeight(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                            Icon(Icons.Default.Stars, contentDescription = null, tint = Color(0xFFFFD93D), modifier = Modifier.size(80.dp))
                            Spacer(modifier = Modifier.height(16.dp))
                            Text("¡FELICIDADES!", fontWeight = FontWeight.Black, fontSize = 24.sp, color = colorTematico)
                            Text("Has completado este modo.", textAlign = TextAlign.Center, modifier = Modifier.padding(16.dp))
                        }
                    } else {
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
                                    text = "Ejercicio $ejercicio",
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

                        if (modo == 3) {
                            Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                                viewModel.elementosCentro.forEach { item ->
                                    val esSeleccionado = seleccionadoCentro == item
                                    val bgColor = if (item.unido) Color(0xFFC8E6C9) else if (esSeleccionado) colorTematico.copy(alpha = 0.1f) else Color(0xFFF8FAFC)
                                    Row(
                                        modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp).clip(RoundedCornerShape(16.dp)).background(bgColor)
                                            .border(2.dp, if (esSeleccionado) colorTematico else Color.Transparent, RoundedCornerShape(16.dp))
                                            .clickable { viewModel.seleccionarCentro(item); reproductor.reproducir(item.audio) }.padding(14.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(Icons.Default.VolumeUp, contentDescription = null, tint = if(item.unido) Color(0xFF2E7D32) else colorTematico)
                                        Spacer(modifier = Modifier.width(12.dp))
                                        val imageId = context.resources.getIdentifier(item.imagen, "raw", context.packageName)
                                        if (imageId != 0) Image(painter = painterResource(imageId), contentDescription = null, modifier = Modifier.size(50.dp).clip(RoundedCornerShape(8.dp)), contentScale = ContentScale.Fit)
                                        Spacer(modifier = Modifier.width(16.dp))
                                        Text(text = if (item.unido) item.palabra else "________", color = if (item.unido) Color(0xFF2E7D32) else Color.Gray, fontWeight = FontWeight.Bold, fontSize = 18.sp, modifier = Modifier.weight(1f))
                                        if (item.unido) Icon(Icons.Default.CheckCircle, contentDescription = null, tint = Color(0xFF2E7D32))
                                    }
                                }
                            }
                        } else {
                            Row(modifier = Modifier.fillMaxWidth().weight(1f), horizontalArrangement = Arrangement.SpaceEvenly, verticalAlignment = Alignment.CenterVertically) {
                                Column(verticalArrangement = Arrangement.SpaceEvenly, modifier = Modifier.fillMaxHeight().weight(1f), horizontalAlignment = Alignment.CenterHorizontally) { 
                                    viewModel.elementosIzquierda.forEach { item -> ItemLateralRelacion(item, modo, colorTematico, viewModel, reproductor) } 
                                }
                                Column(verticalArrangement = Arrangement.SpaceEvenly, modifier = Modifier.fillMaxHeight().weight(1f), horizontalAlignment = Alignment.CenterHorizontally) { 
                                    viewModel.elementosCentro.forEach { item -> ItemCentroRelacion(item, modo, seleccionadoCentro == item, colorTematico, viewModel, reproductor) } 
                                }
                                Column(verticalArrangement = Arrangement.SpaceEvenly, modifier = Modifier.fillMaxHeight().weight(1f), horizontalAlignment = Alignment.CenterHorizontally) { 
                                    viewModel.elementosDerecha.forEach { item -> ItemLateralRelacion(item, modo, colorTematico, viewModel, reproductor) } 
                                }
                            }
                        }
                    }
                }
            }

            Column(modifier = Modifier.padding(vertical = 16.dp)) {
                if (modo == 3 && seleccionadoCentro != null && !seleccionadoCentro!!.unido && !modoCompletado) {
                    Surface(color = Color.White.copy(alpha = 0.15f), shape = RoundedCornerShape(24.dp), modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp)) {
                        Column(modifier = Modifier.padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                            OutlinedTextField(value = textoEscritura, onValueChange = { textoEscritura = it.uppercase() }, modifier = Modifier.fillMaxWidth(), placeholder = { Text("Escribe la palabra...", color = Color.White.copy(alpha = 0.5f)) }, shape = RoundedCornerShape(12.dp), singleLine = true, colors = OutlinedTextFieldDefaults.colors(focusedTextColor = Color.White, unfocusedTextColor = Color.White, focusedBorderColor = Color.White, unfocusedBorderColor = Color.White.copy(alpha = 0.5f)))
                            Spacer(modifier = Modifier.height(10.dp))
                            Button(onClick = { val itemAValidar = seleccionadoCentro; if (itemAValidar != null && textoEscritura.trim().uppercase() == itemAValidar.palabra.uppercase()) { if (viewModel.intentarUnir(itemAValidar)) reproductor.reproducir(itemAValidar.audio); textoEscritura = "" } else { viewModel.mensaje.value = "Lo siento, vuelve a intentarlo" } }, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFC62828)), shape = RoundedCornerShape(12.dp)) { Text("VALIDAR", color = Color.White, fontWeight = FontWeight.Bold) }
                        }
                    }
                }

                Surface(color = Color.White.copy(alpha = 0.2f), shape = RoundedCornerShape(24.dp), modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp)) {
                    Text(text = mensaje, modifier = Modifier.padding(16.dp), color = if (mensaje == "¡Lo hiciste muy bien!") Color(0xFF4CAF50) else Color.White, fontWeight = FontWeight.ExtraBold, textAlign = TextAlign.Center, fontSize = 18.sp)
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

@Composable
fun ItemCentroRelacion(item: ElementoRelacion, modo: Int, seleccionado: Boolean, colorBase: Color, viewModel: RelacionarAudioViewModel, reproductor: ReproductorAudio) {
    val context = LocalContext.current
    val bgColor = if (item.unido) Color(0xFFC8E6C9) else if (seleccionado) Color(0xFFFFD93D) else Color(0xFFF1F5F9)
    Box(modifier = Modifier.size(80.dp).clip(RoundedCornerShape(18.dp)).background(bgColor).border(2.5.dp, if (seleccionado) colorBase else Color.Transparent, RoundedCornerShape(18.dp)).clickable { viewModel.seleccionarCentro(item); if (modo == 1 || modo == 3) reproductor.reproducir(item.audio) }, contentAlignment = Alignment.Center) {
        if (modo == 1) {
            Icon(Icons.Default.VolumeUp, contentDescription = null, tint = if (item.unido) Color(0xFF2E7D32) else colorBase, modifier = Modifier.size(36.dp))
        } else {
            val imageId = context.resources.getIdentifier(item.imagen, "raw", context.packageName)
            if (imageId != 0) Image(painter = painterResource(imageId), contentDescription = null, modifier = Modifier.padding(10.dp).fillMaxSize(), contentScale = ContentScale.Fit)
        }
    }
}

@Composable
fun ItemLateralRelacion(item: ElementoRelacion, modo: Int, colorBase: Color, viewModel: RelacionarAudioViewModel, reproductor: ReproductorAudio) {
    val bgColor = if (item.unido) Color(0xFFC8E6C9) else Color(0xFFF1F5F9)
    Box(modifier = Modifier.size(75.dp).clip(RoundedCornerShape(18.dp)).background(bgColor).clickable { 
        val fueCorrecto = viewModel.intentarUnir(item)
        if (modo != 1 && (fueCorrecto || item.unido)) {
            reproductor.reproducir(item.audio)
        }
    }, contentAlignment = Alignment.Center) {
        Text(item.palabra, fontWeight = FontWeight.ExtraBold, color = if (item.unido) Color(0xFF2E7D32) else Color.DarkGray, fontSize = 12.sp, textAlign = TextAlign.Center, modifier = Modifier.padding(4.dp))
    }
}