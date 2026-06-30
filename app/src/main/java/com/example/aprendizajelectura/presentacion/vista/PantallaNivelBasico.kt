package com.example.aprendizajelectura.presentacion.vista

import android.Manifest
import android.app.Activity
import android.content.pm.PackageManager
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.SpeechRecognizer
import android.speech.RecognizerIntent
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.compose.ui.Alignment
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.input.pointer.pointerInput
import com.example.aprendizajelectura.R
import com.example.aprendizajelectura.presentacion.viewmodel.NivelBasicoViewModel
import com.example.aprendizajelectura.utilidades.AudioRecorderWhisper
import com.example.aprendizajelectura.utilidades.ReconocedorVoz
import com.example.aprendizajelectura.utilidades.ReproductorAudio
import com.example.aprendizajelectura.utilidades.WhisperEngine
import kotlinx.coroutines.launch

@Composable
fun PantallaNivelBasico(navController: NavController) {

    val context = LocalContext.current.applicationContext
    val activityContext = LocalContext.current as Activity
    val scope = rememberCoroutineScope()

    val viewModel = remember { NivelBasicoViewModel() }

    val letra by viewModel.letraActual
    val progreso by viewModel.progreso
    val aciertos by viewModel.aciertosLetraActual

    val reproductor = remember { ReproductorAudio(context) }
    val reconocedorUtil = remember { ReconocedorVoz(context) }
    val whisperEngine = remember { WhisperEngine(context) }
    val audioRecorder = remember { AudioRecorderWhisper() }

    var resultado by remember { mutableStateOf("") }
    var textoDetectado by remember { mutableStateOf("") }
    var procesandoIA by remember { mutableStateOf(false) }

    LaunchedEffect(resultado) {
        when (resultado) {
            "¡Lo hiciste muy bien!" -> reproductor.reproducir("bien")
            "Te estoy escuchando" -> reproductor.reproducir("te_estoy_escuchando")
            "Lo siento, vuelve a intentarlo" -> reproductor.reproducir("vuelve_a_intentarlo")
        }
    }

    LaunchedEffect(Unit) {
        reproductor.reproducir("nivel_basico", esInstruccion = true)
    }

    val speechRecognizer = remember(context) {
        SpeechRecognizer.createSpeechRecognizer(context)
    }

    DisposableEffect(Unit) {
        speechRecognizer.setRecognitionListener(object : RecognitionListener {
            override fun onReadyForSpeech(params: Bundle?) { resultado = "" }
            override fun onBeginningOfSpeech() { resultado = "Te estoy escuchando" }
            override fun onResults(results: Bundle?) {
                if (resultado == "¡Lo hiciste muy bien!") return
                val datos = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                
                var acierto = false
                var mejorIntento = ""
                datos?.forEachIndexed { index, texto ->
                    if (index == 0) mejorIntento = texto
                    if (viewModel.verificarPronunciacion(texto)) acierto = true
                }
                textoDetectado = mejorIntento
                if (acierto) {
                    resultado = "¡Lo hiciste muy bien!"
                    viewModel.registrarAcierto()
                } else {
                    resultado = "Lo siento, vuelve a intentarlo"
                }
            }

            override fun onPartialResults(partialResults: Bundle?) {
                val datos = partialResults?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                datos?.forEach { texto ->
                    if (viewModel.verificarPronunciacion(texto) && resultado != "¡Lo hiciste muy bien!") {
                        resultado = "¡Lo hiciste muy bien!"
                        viewModel.registrarAcierto()
                        speechRecognizer.stopListening()
                    }
                }
            }

            override fun onError(error: Int) {
                if (resultado == "¡Lo hiciste muy bien!") return
                resultado = "Lo siento, vuelve a intentarlo"
            }
            override fun onEndOfSpeech() { if (resultado != "¡Lo hiciste muy bien!") resultado = "Procesando..." }
            override fun onRmsChanged(rmsdB: Float) {}
            override fun onBufferReceived(buffer: ByteArray?) {}
            override fun onEvent(eventType: Int, params: Bundle?) {}
        })
        onDispose {
            reproductor.detener()
            speechRecognizer.destroy()
            whisperEngine.cerrar()
        }
    }

    // Color temático: Morado-Azul Profundo (Muted / No brilloso)
    val colorTematico = Color(0xFF150E75)
    
    // Degradado armonizado: De un azul-morado serio a negro
    val backgroundGradient = Brush.verticalGradient(
        colors = listOf(
            colorTematico,
            colorTematico.copy(alpha = 0.8f),
            Color(0xFF121212) // Fondo oscuro unificado
        )
    )

    LaunchedEffect(Unit) {
        if (ContextCompat.checkSelfPermission(activityContext, Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(activityContext, arrayOf(Manifest.permission.RECORD_AUDIO), 1)
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            reproductor.detener()
            speechRecognizer.destroy()
            whisperEngine.cerrar()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(backgroundGradient)
    ) {
        IconButton(
            onClick = { navController.navigate("menu") {
                popUpTo("menu") { inclusive = true }
            }},
            modifier = Modifier
                .statusBarsPadding()
                .align(Alignment.TopEnd)
                .padding(16.dp)
                .size(46.dp)
                .background(Color.White.copy(alpha = 0.2f), CircleShape)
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
                text = "Nivel Básico",
                fontSize = 34.sp,
                fontWeight = FontWeight.Black,
                color = Color.White,
                letterSpacing = (-1).sp,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(16.dp))

            Card(
                modifier = Modifier.fillMaxWidth().weight(1f, fill = false),
                shape = RoundedCornerShape(32.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 12.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White)
            ) {
                Column(
                    modifier = Modifier.padding(24.dp).verticalScroll(rememberScrollState()),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Fila superior con Aciertos y Logo
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            color = colorTematico.copy(alpha = 0.1f),
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Text(
                                text = "Aciertos: $aciertos / 10",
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

                    Spacer(modifier = Modifier.height(20.dp))

                    val imageResId = remember(letra) {
                        val nombreImagen = if (letra.uppercase() == "Ñ") "letra_nenye" else "letra_${letra.lowercase()}"
                        context.resources.getIdentifier(nombreImagen, "raw", context.packageName)
                    }

                    Box(
                        modifier = Modifier.size(220.dp).padding(10.dp),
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
                            Text(
                                text = letra,
                                fontSize = 120.sp, // Reducido un poco para evitar desbordamientos extremos
                                fontWeight = FontWeight.Black,
                                color = Color(0xFF0F172A)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        LinearProgressIndicator(
                            progress = { progreso / 27f },
                            modifier = Modifier.fillMaxWidth().height(12.dp).clip(CircleShape),
                            color = colorTematico,
                            trackColor = Color(0xFFF1F5F9)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Progreso: $progreso de 27 letras",
                            fontSize = 13.sp,
                            color = Color(0xFF64748B),
                            fontWeight = FontWeight.SemiBold
                        )
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    Button(
                        onClick = { reproductor.reproducir(letra, esInstruccion = false) },
                        shape = RoundedCornerShape(20.dp),
                        modifier = Modifier.fillMaxWidth().height(56.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF6B8E23)),
                        elevation = ButtonDefaults.buttonElevation(defaultElevation = 4.dp)
                    ) {
                        Text("ESCUCHAR LETRA", fontWeight = FontWeight.ExtraBold, fontSize = 15.sp)
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Button(
                        onClick = {
                            if (!SpeechRecognizer.isRecognitionAvailable(context)) return@Button
                            reproductor.detener()
                            resultado = "Preparando..."
                            textoDetectado = ""
                            speechRecognizer.cancel()
                            val intent = reconocedorUtil.crearIntento().apply {
                                putExtra(RecognizerIntent.EXTRA_LANGUAGE, "es-MX")
                            }
                            speechRecognizer.startListening(intent)
                        },
                        shape = RoundedCornerShape(20.dp),
                        modifier = Modifier.fillMaxWidth().height(56.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFC62828)),
                        elevation = ButtonDefaults.buttonElevation(defaultElevation = 4.dp)
                    ) {
                        Text("PRONUNCIAR LETRA", fontWeight = FontWeight.ExtraBold, fontSize = 15.sp)
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = { viewModel.regresarLetra(); resultado = "" },
                            modifier = Modifier.weight(1f).height(44.dp),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF757575))
                        ) {
                            Text("Anterior", fontWeight = FontWeight.Bold, color = Color.White)
                        }

                        Button(
                            onClick = { viewModel.avanzarLetra(); resultado = "" },
                            modifier = Modifier.weight(1f).height(44.dp),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFBA68C8))
                        ) {
                            Text("Siguiente", fontWeight = FontWeight.Bold, color = Color.White)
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
                    Text(
                        text = resultado,
                        color = if (resultado == "¡Lo hiciste muy bien!") Color(0xFF4CAF50) else Color.White,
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