package com.example.aprendizajelectura.presentacion.vista

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.automirrored.filled.StarHalf
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import androidx.navigation.NavController
import com.example.aprendizajelectura.R
import com.example.aprendizajelectura.presentacion.viewmodel.ProgresoViewModel
import com.example.aprendizajelectura.utilidades.ReproductorAudio

@Composable
fun PantallaProgreso(navController: NavController) {
    val context = LocalContext.current
    val reproductor = remember { ReproductorAudio(context) }
    val viewModel = remember { ProgresoViewModel() }

    val basico by viewModel.progresoBasico
    val medio by viewModel.progresoMedio
    val avanzado by viewModel.progresoAvanzado

    LaunchedEffect(Unit) {
        viewModel.cargarProgreso()
        reproductor.reproducir("progreso_aprendizaje", esInstruccion = true)
    }

    DisposableEffect(Unit) {
        onDispose { reproductor.detener() }
    }

    // Fondo gradiente azul marino profundo a violeta oscuro según la imagen
    val backgroundGradient = Brush.verticalGradient(
        colors = listOf(
            Color(0xFF101633), // Azul noche
            Color(0xFF1A1F4D), // Azul profundo
            Color(0xFF251B5A)  // Violeta oscuro
        )
    )

    Box(modifier = Modifier.fillMaxSize().background(backgroundGradient)) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding() // Asegura espacio para la barra de navegación
                .padding(horizontal = 24.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Header con Logo y Botón Home
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Image(
                    painter = painterResource(id = R.drawable.logotipo),
                    contentDescription = "Vozzy Logo",
                    modifier = Modifier.height(45.dp),
                    contentScale = ContentScale.Fit
                )

                IconButton(
                    onClick = { 
                        navController.navigate("menu") {
                            popUpTo("menu") { inclusive = true }
                        }
                    },
                    modifier = Modifier
                        .size(42.dp)
                        .background(Color.White.copy(alpha = 0.15f), CircleShape)
                ) {
                    Icon(
                        imageVector = Icons.Default.Home,
                        contentDescription = "Inicio",
                        tint = Color.White,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Título Principal
            Text(
                text = "Progreso",
                fontSize = 32.sp,
                fontWeight = FontWeight.Black,
                color = Color.White,
                letterSpacing = 0.sp
            )
            
            Text(
                text = "Mira todo lo que has avanzado",
                fontSize = 16.sp,
                color = Color.White.copy(alpha = 0.7f),
                fontWeight = FontWeight.Medium
            )

            Spacer(modifier = Modifier.height(40.dp))

            // Tarjetas de Nivel
            TarjetaNivelVozzy(
                titulo = "Nivel Básico",
                subtitulo = "Letras y sonidos iniciales",
                progreso = basico,
                total = 27,
                icono = Icons.AutoMirrored.Filled.MenuBook,
                reproductor = reproductor
            )

            TarjetaNivelVozzy(
                titulo = "Nivel Medio",
                subtitulo = "Formación de palabras cortas",
                progreso = medio,
                total = 50,
                icono = Icons.Default.Stars,
                reproductor = reproductor
            )

            TarjetaNivelVozzy(
                titulo = "Nivel Avanzado",
                subtitulo = "Lectura de frases completas",
                progreso = avanzado,
                total = 20,
                icono = Icons.Default.EmojiEvents,
                reproductor = reproductor
            )

            Spacer(modifier = Modifier.height(130.dp)) // Espacio generoso al final
        }

        // Capa de bloqueo durante audio
        if (reproductor.estaReproduciendo) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .zIndex(10f)
                    .pointerInput(Unit) {
                        detectTapGestures { }
                    }
                    .background(Color.Transparent)
            )
        }
    }
}

@Composable
fun TarjetaNivelVozzy(
    titulo: String,
    subtitulo: String,
    progreso: Int,
    total: Int,
    icono: ImageVector,
    reproductor: ReproductorAudio
) {
    val porcentaje = if (total > 0) (progreso.toFloat() / total.toFloat()) else 0f
    
    // Configuración de estado según el progreso
    val (mensaje, colorEstado, iconoEstado, audio) = when {
        porcentaje >= 1f -> {
            TripleProgreso("¡DOMINADO!", Color(0xFF4CAF50), Icons.Default.CheckCircle, "dominado")
        }
        porcentaje >= 0.5f -> {
            TripleProgreso("¡VAS A LA MITAD!", Color(0xFFF97316), Icons.AutoMirrored.Filled.StarHalf, "vasalamitad")
        }
        progreso > 0 -> {
            TripleProgreso("EMPEZANDO", Color(0xFF6C63FF), Icons.Default.PlayArrow, "empezando")
        }
        else -> {
            TripleProgreso("AÚN FALTA", Color(0xFF94A3B8), Icons.Default.Lock, "aun_falta")
        }
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 10.dp)
            .height(140.dp) // Tamaño mediano, equilibrio entre lo anterior y lo nuevo
            .clickable { audio?.let { reproductor.reproducir(it) } },
        shape = RoundedCornerShape(32.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp, vertical = 12.dp), // Padding moderado
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Icono del Nivel con fondo circular suave
            Surface(
                modifier = Modifier.size(56.dp),
                color = Color(0xFFF1F5F9),
                shape = RoundedCornerShape(16.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = icono,
                        contentDescription = null,
                        tint = Color(0xFF475569),
                        modifier = Modifier.size(28.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.width(16.dp))

            // Información Central (Textos y Barra)
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = titulo,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 18.sp,
                    color = Color(0xFF1E293B)
                )
                Text(
                    text = subtitulo,
                    fontSize = 12.sp,
                    color = Color(0xFF64748B),
                    lineHeight = 14.sp
                )
                
                Spacer(modifier = Modifier.height(12.dp))
                
                Row(verticalAlignment = Alignment.CenterVertically) {
                    LinearProgressIndicator(
                        progress = { porcentaje.coerceIn(0f, 1f) },
                        modifier = Modifier
                            .weight(1f)
                            .height(6.dp)
                            .clip(CircleShape),
                        color = Color(0xFF6C63FF),
                        trackColor = Color(0xFFF1F5F9)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "${(porcentaje * 100).toInt()}%",
                        color = Color(0xFF64748B),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            // Indicador de Estado (Candado/Check)
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.width(65.dp)
            ) {
                Icon(
                    imageVector = iconoEstado,
                    contentDescription = null,
                    tint = colorEstado,
                    modifier = Modifier.size(26.dp)
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = mensaje,
                    fontSize = 8.sp,
                    fontWeight = FontWeight.Black,
                    color = colorEstado,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

private data class TripleProgreso(
    val mensaje: String,
    val color: Color,
    val icono: ImageVector,
    val audio: String
)
