package com.example.aprendizajelectura.presentacion.vista

import android.Manifest
import android.app.Activity
import androidx.compose.foundation.clickable
import android.content.pm.PackageManager
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextAlign
import com.example.aprendizajelectura.R
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.aprendizajelectura.presentacion.viewmodel.NivelAvanzadoViewModel
import com.example.aprendizajelectura.presentacion.viewmodel.TipoAvanzado
import com.example.aprendizajelectura.utilidades.ReconocedorVoz
import com.example.aprendizajelectura.utilidades.ReproductorAudio

@Composable
fun PantallaNivelAvanzado(navController: NavController) {
    val context = LocalContext.current
    val activityContext = LocalContext.current as Activity
    val viewModel: NivelAvanzadoViewModel = viewModel()
    
    val subNivel by viewModel.subNivelActual
    val indiceCompuesta by viewModel.indiceCompuesta
    val indiceInversa by viewModel.indiceInversa
    val indiceDictado by viewModel.indiceDictado
    val aciertosCompuesta by viewModel.aciertosCompuesta
    val aciertosInversa by viewModel.aciertosInversa
    val mensajeResultado by viewModel.mensajeResultado
    val progresoAvanzado by viewModel.progresoAvanzado

    val reproductor = remember { ReproductorAudio(context) }
    val reconocedorUtil = remember { ReconocedorVoz(context) }
    
    var textoEscrito by remember { mutableStateOf("") }
    var estadoEscucha by remember { mutableStateOf("") }
    var reproduciendoAudio by remember { mutableStateOf(false) }

    LaunchedEffect(estadoEscucha) {
        when (estadoEscucha) {
            "¡Lo hiciste muy bien!" -> reproductor.reproducir("bien")
            "Te estoy escuchando" -> reproductor.reproducir("te_estoy_escuchando")
            "Lo siento, vuelve a intentarlo" -> reproductor.reproducir("vuelve_a_intentarlo")
        }
    }

    LaunchedEffect(mensajeResultado) {
        when (mensajeResultado) {
            "¡Lo hiciste muy bien!" -> reproductor.reproducir("bien")
            "Lo siento, vuelve a intentarlo" -> reproductor.reproducir("vuelve_a_intentarlo")
        }
    }

    val colorSeccion = when(subNivel) {
        TipoAvanzado.COMPUESTAS -> Color(0xFF110A69)
        TipoAvanzado.INVERSAS -> Color(0xFF3B1481)
        TipoAvanzado.DICTADO -> Color(0xFF004942)
    }

    val backgroundGradient = Brush.verticalGradient(
        colors = listOf(
            colorSeccion,
            colorSeccion.copy(alpha = 0.8f),
            Color(0xFF121212)
        )
    )

    var esPrimerInicio by remember { mutableStateOf(true) }

    LaunchedEffect(subNivel) {
        if (esPrimerInicio) {
            val introJugada = reproductor.reproducir("nivel_avanzado", esInstruccion = true)
            if (introJugada) {
                reproductor.onCompletion = {
                    val audioArea = when (subNivel) {
                        TipoAvanzado.COMPUESTAS -> "area_de_silabas_compuestas"
                        TipoAvanzado.INVERSAS -> "area_de_silabas_inversas"
                        TipoAvanzado.DICTADO -> "area_de_dictado"
                    }
                    reproductor.reproducir(audioArea, esInstruccion = true)
                    reproductor.onCompletion = { reproduciendoAudio = false }
                }
            } else {
                val audioArea = when (subNivel) {
                    TipoAvanzado.COMPUESTAS -> "area_de_silabas_compuestas"
                    TipoAvanzado.INVERSAS -> "area_de_silabas_inversas"
                    TipoAvanzado.DICTADO -> "area_de_dictado"
                }
                reproductor.reproducir(audioArea, esInstruccion = true)
                reproductor.onCompletion = { reproduciendoAudio = false }
            }
            esPrimerInicio = false
        } else {
            val audioArea = when (subNivel) {
                TipoAvanzado.COMPUESTAS -> "area_de_silabas_compuestas"
                TipoAvanzado.INVERSAS -> "area_de_silabas_inversas"
                TipoAvanzado.DICTADO -> "area_de_dictado"
            }
            reproductor.reproducir(audioArea, esInstruccion = true)
            reproductor.onCompletion = { reproduciendoAudio = false }
        }

        if (subNivel == TipoAvanzado.DICTADO) {
            textoEscrito = ""
        }
    }

    val speechRecognizer = remember(context) {
        SpeechRecognizer.createSpeechRecognizer(context).apply {
            setRecognitionListener(object : RecognitionListener {
                override fun onReadyForSpeech(params: Bundle?) { estadoEscucha = "" }
                override fun onBeginningOfSpeech() { estadoEscucha = "Te estoy escuchando" }
                override fun onResults(results: Bundle?) {
                    val datos = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                    val texto = datos?.get(0) ?: ""
                    if (viewModel.verificarPronunciacionMultiple(datos)) {
                        estadoEscucha = "¡Lo hiciste muy bien!"
                        viewModel.registrarAcierto()
                    } else {
                        estadoEscucha = "Lo siento, vuelve a intentarlo"
                    }
                }
                override fun onError(error: Int) { estadoEscucha = "Lo siento, vuelve a intentarlo" }
                override fun onEndOfSpeech() { if (estadoEscucha != "¡Lo hiciste muy bien!") estadoEscucha = "Procesando..." }
                override fun onRmsChanged(rmsdB: Float) {}
                override fun onBufferReceived(buffer: ByteArray?) {}
                override fun onPartialResults(partialResults: Bundle?) {}
                override fun onEvent(eventType: Int, params: Bundle?) {}
            })
        }
    }

    LaunchedEffect(Unit) {
        if (ContextCompat.checkSelfPermission(activityContext, Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(activityContext, arrayOf(Manifest.permission.RECORD_AUDIO), 1)
        }
    }

    DisposableEffect(Unit) {
        onDispose { 
            reproductor.detener()
            speechRecognizer.destroy() 
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(backgroundGradient)
    ) {
        IconButton(
            onClick = { navController.navigate("menu") { popUpTo("menu") { inclusive = true } } },
            modifier = Modifier
                .statusBarsPadding()
                .align(Alignment.TopEnd)
                .padding(16.dp)
                .size(46.dp)
                .background(Color.White.copy(alpha = 0.3f), CircleShape)
        ) {
            Icon(
                imageVector = Icons.Default.Home,
                contentDescription = "Inicio",
                tint = Color.White,
                modifier = Modifier.size(24.dp)
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(60.dp))

            Text(
                text = "Nivel Avanzado",
                fontSize = 34.sp,
                fontWeight = FontWeight.Black,
                color = Color.White,
                letterSpacing = (-1).sp
            )

            Spacer(modifier = Modifier.height(16.dp))

            Surface(
                color = Color.White.copy(alpha = 0.15f),
                shape = RoundedCornerShape(24.dp),
                modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp)
            ) {
                Row(
                    modifier = Modifier.padding(6.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    val tabs = listOf(
                        "Área de compuestas" to TipoAvanzado.COMPUESTAS,
                        "Área de inversas" to TipoAvanzado.INVERSAS,
                        "Área de dictado" to TipoAvanzado.DICTADO
                    )
                    tabs.forEach { (label, tipo) ->
                        val seleccionado = subNivel == tipo
                        Surface(
                            onClick = { viewModel.cambiarSubNivel(tipo) },
                            color = if (seleccionado) Color.White else Color.Transparent,
                            shape = RoundedCornerShape(18.dp),
                            modifier = Modifier.weight(1f).height(40.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = label,
                                    color = if (seleccionado) colorSeccion else Color.White,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp
                                )
                            }
                        }
                    }
                }
            }

            Card(
                modifier = Modifier.fillMaxWidth().weight(1f, fill = false),
                shape = RoundedCornerShape(32.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 12.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White)
            ) {
                Box(modifier = Modifier.fillMaxWidth()) {
                    // ESTRELLITA INDICADORA EN LA PARTE SUPERIOR DERECHA si la oración actual ya fue completada antes
                    if (subNivel == TipoAvanzado.DICTADO && viewModel.mapaAciertosDictado.containsKey(indiceDictado)) {
                        Icon(
                            imageVector = Icons.Default.Stars,
                            contentDescription = "Completado",
                            tint = Color(0xFFFFD700),
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(16.dp)
                                .size(24.dp)
                        )
                    }

                    AnimatedContent(
                        targetState = subNivel,
                        transitionSpec = { fadeIn() togetherWith fadeOut() },
                        label = "content_anim"
                    ) { currentSub ->
                        Column(
                            modifier = Modifier.padding(24.dp).verticalScroll(rememberScrollState()),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            when(currentSub) {
                                TipoAvanzado.COMPUESTAS, TipoAvanzado.INVERSAS -> {
                                    val itemActual = if(currentSub == TipoAvanzado.COMPUESTAS) 
                                        viewModel.silabasCompuestas[indiceCompuesta] 
                                    else viewModel.silabasInversas[indiceInversa]
                                    
                                    val aciertosCount = if(currentSub == TipoAvanzado.COMPUESTAS) aciertosCompuesta else aciertosInversa

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Surface(
                                            color = colorSeccion.copy(alpha = 0.1f),
                                            shape = RoundedCornerShape(16.dp)
                                        ) {
                                            Text(
                                                text = "Aciertos: $aciertosCount / 5",
                                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp),
                                                color = colorSeccion,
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

                                    Spacer(modifier = Modifier.height(20.dp))

                                    val imageResId = context.resources.getIdentifier("silaba_${itemActual.lowercase()}", "raw", context.packageName)
                                    Box(
                                        modifier = Modifier.size(200.dp).padding(10.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        if (imageResId != 0) {
                                            Image(
                                                painter = painterResource(id = imageResId),
                                                contentDescription = null,
                                                modifier = Modifier.fillMaxSize(),
                                                contentScale = ContentScale.Fit
                                            )
                                        } else {
                                            Text(text = itemActual, fontSize = 90.sp, fontWeight = FontWeight.Black, color = colorSeccion)
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(24.dp))

                                    Button(
                                        onClick = { reproductor.reproducir(itemActual, esInstruccion = false) },
                                        shape = RoundedCornerShape(20.dp),
                                        modifier = Modifier.fillMaxWidth().height(56.dp),
                                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF6B8E23)),
                                        elevation = ButtonDefaults.buttonElevation(defaultElevation = 4.dp)
                                    ) {
                                        Text("ESCUCHAR SÍLABA", fontWeight = FontWeight.ExtraBold, fontSize = 15.sp)
                                    }

                                    Spacer(modifier = Modifier.height(12.dp))

                                    Button(
                                        onClick = {
                                            if (!SpeechRecognizer.isRecognitionAvailable(context)) return@Button
                                            reproductor.detener()
                                            estadoEscucha = "Preparando..."
                                            speechRecognizer.cancel()
                                            val intent = reconocedorUtil.crearIntento().apply { putExtra(RecognizerIntent.EXTRA_LANGUAGE, "es-MX") }
                                            speechRecognizer.startListening(intent)
                                        },
                                        shape = RoundedCornerShape(20.dp),
                                        modifier = Modifier.fillMaxWidth().height(56.dp),
                                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFC62828)),
                                        elevation = ButtonDefaults.buttonElevation(defaultElevation = 4.dp)
                                    ) {
                                        Text("PRONUNCIAR SÍLABA", fontWeight = FontWeight.ExtraBold, fontSize = 15.sp)
                                    }

                                    Spacer(modifier = Modifier.height(20.dp))

                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                        Button(
                                            onClick = { viewModel.regresarItem(); estadoEscucha = "" },
                                            modifier = Modifier.weight(1f).height(44.dp),
                                            shape = RoundedCornerShape(14.dp),
                                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF757575))
                                        ) {
                                            Text("Anterior", fontWeight = FontWeight.Bold, color = Color.White)
                                        }
                                        Button(
                                            onClick = { viewModel.avanzarItem(); estadoEscucha = "" },
                                            modifier = Modifier.weight(1f).height(44.dp),
                                            shape = RoundedCornerShape(14.dp),
                                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFBA68C8))
                                        ) {
                                            Text("Siguiente", fontWeight = FontWeight.Bold, color = Color.White)
                                        }
                                    }
                                }
                                TipoAvanzado.DICTADO -> {
                                    val oracion = viewModel.oraciones[indiceDictado]
                                    
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Surface(
                                            color = colorSeccion.copy(alpha = 0.1f),
                                            shape = RoundedCornerShape(16.dp)
                                        ) {
                                            Text(
                                                text = "Oración ${indiceDictado + 1} de ${viewModel.oraciones.size}",
                                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp),
                                                color = colorSeccion,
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
                                    
                                    Spacer(modifier = Modifier.height(25.dp))

                                    // REPRODUCTOR TIPO WHATSAPP
                                    val audioGradient = Brush.horizontalGradient(
                                        colors = listOf(Color(0xFF1E3A8A), Color(0xFF3B82F6))
                                    )

                                    Surface(
                                        modifier = Modifier.fillMaxWidth().height(100.dp),
                                        color = Color.Transparent,
                                        shape = RoundedCornerShape(24.dp),
                                    ) {
                                        Box(modifier = Modifier.fillMaxSize().background(audioGradient)) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 16.dp).fillMaxSize(),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Box(
                                                    contentAlignment = Alignment.Center,
                                                    modifier = Modifier
                                                        .size(60.dp)
                                                        .clip(CircleShape)
                                                        .background(Color.White.copy(alpha = 0.2f))
                                                        .clickable {
                                                            if (reproduciendoAudio) {
                                                                reproductor.pausar()
                                                                reproduciendoAudio = false
                                                            } else {
                                                                if (reproductor.estaReproduciendo) {
                                                                    reproductor.reanudar()
                                                                } else {
                                                                    val audioName = oracion.lowercase().replace(".", "").replace(" ", "_")
                                                                        .replace("á", "a").replace("é", "e").replace("í", "i").replace("ó", "o").replace("ú", "u").replace("ñ", "enye")
                                                                    reproductor.reproducir(audioName)
                                                                }
                                                                reproduciendoAudio = true
                                                            }
                                                        }
                                                ) {
                                                    Icon(
                                                        imageVector = if (reproduciendoAudio) Icons.Default.Pause else Icons.Default.PlayArrow,
                                                        contentDescription = null,
                                                        tint = Color.White,
                                                        modifier = Modifier.size(36.dp)
                                                    )
                                                }
                                                
                                                Spacer(modifier = Modifier.width(16.dp))
                                                
                                                // Ondas animadas
                                                Row(
                                                    modifier = Modifier.weight(1f),
                                                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    repeat(15) { index ->
                                                        val infiniteTransition = rememberInfiniteTransition(label = "wave")
                                                        val scale by infiniteTransition.animateFloat(
                                                            initialValue = 0.4f,
                                                            targetValue = 1.2f,
                                                            animationSpec = infiniteRepeatable(
                                                                animation = tween(400 + (index * 50), easing = FastOutSlowInEasing),
                                                                repeatMode = RepeatMode.Reverse
                                                            ),
                                                            label = "wave_anim"
                                                        )
                                                        
                                                        val finalHeight = if (reproduciendoAudio) (20..50).random().dp * scale else (20..30).random().dp
                                                        
                                                        Box(
                                                            modifier = Modifier
                                                                .width(4.dp)
                                                                .height(finalHeight)
                                                                .background(Color.White.copy(alpha = if(index % 3 == 0) 0.9f else 0.5f), CircleShape)
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(30.dp))

                                    val colorVerdeOliva = Color(0xFF6B8E23)
                                    OutlinedTextField(
                                        value = textoEscrito,
                                        onValueChange = { textoEscrito = it.uppercase().replace("\n", "") }, // Mayúsculas automáticas
                                        label = { Text("Escribe la oración") },
                                        modifier = Modifier.fillMaxWidth(),
                                        shape = RoundedCornerShape(16.dp),
                                        singleLine = true,
                                        colors = OutlinedTextFieldDefaults.colors(
                                            focusedBorderColor = colorVerdeOliva,
                                            unfocusedBorderColor = colorVerdeOliva.copy(alpha = 0.6f),
                                            focusedLabelColor = colorVerdeOliva,
                                            unfocusedLabelColor = colorVerdeOliva
                                        ),
                                        keyboardOptions = KeyboardOptions(
                                            imeAction = ImeAction.Done,
                                            capitalization = KeyboardCapitalization.Characters // Sugerir mayúsculas al teclado
                                        ),
                                        keyboardActions = KeyboardActions(onDone = { viewModel.verificarEscritura(textoEscrito) })
                                    )

                                    Spacer(modifier = Modifier.height(20.dp))

                                    Button(
                                        onClick = { viewModel.verificarEscritura(textoEscrito) },
                                        modifier = Modifier.fillMaxWidth().height(56.dp),
                                        shape = RoundedCornerShape(20.dp),
                                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFC62828)),
                                        elevation = ButtonDefaults.buttonElevation(defaultElevation = 4.dp)
                                    ) {
                                        Text("VERIFICAR ESCRITURA", fontWeight = FontWeight.ExtraBold, fontSize = 15.sp)
                                    }

                                    Spacer(modifier = Modifier.height(20.dp))

                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                        Button(
                                            onClick = { 
                                                reproductor.detener()
                                                reproduciendoAudio = false
                                                viewModel.regresarItem()
                                                textoEscrito = "" 
                                            },
                                            modifier = Modifier.weight(1f).height(44.dp),
                                            shape = RoundedCornerShape(14.dp),
                                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF757575))
                                        ) {
                                            Text("Anterior", fontWeight = FontWeight.Bold, color = Color.White)
                                        }
                                        Button(
                                            onClick = { 
                                                reproductor.detener()
                                                reproduciendoAudio = false
                                                viewModel.avanzarItem()
                                                textoEscrito = "" 
                                            },
                                            modifier = Modifier.weight(1f).height(44.dp),
                                            shape = RoundedCornerShape(14.dp),
                                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFBA68C8))
                                        ) {
                                            Text("Siguiente", fontWeight = FontWeight.Bold, color = Color.White)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Surface(
                color = Color.White.copy(alpha = 0.2f),
                shape = RoundedCornerShape(24.dp),
                modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    val feedback = if (subNivel == TipoAvanzado.DICTADO) mensajeResultado else estadoEscucha
                    Text(
                        text = feedback.ifEmpty { "¡Tú puedes!" },
                        color = if (feedback == "¡Lo hiciste muy bien!") Color(0xFF4CAF50) else Color.White,
                        fontWeight = FontWeight.ExtraBold,
                        textAlign = TextAlign.Center,
                        fontSize = 18.sp
                    )
                }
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
