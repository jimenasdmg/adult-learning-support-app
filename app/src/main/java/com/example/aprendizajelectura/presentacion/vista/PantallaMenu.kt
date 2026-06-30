package com.example.aprendizajelectura.presentacion.vista

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.zIndex
import androidx.compose.ui.unit.dp
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.foundation.Image
import androidx.compose.ui.res.painterResource
import com.example.aprendizajelectura.R
import com.example.aprendizajelectura.datos.modelo.Usuario
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.aprendizajelectura.presentacion.viewmodel.AuthViewModel
import com.example.aprendizajelectura.presentacion.viewmodel.ProgresoViewModel
import com.example.aprendizajelectura.utilidades.PreferenciasManager
import com.example.aprendizajelectura.utilidades.ReproductorAudio

@Composable
fun PantallaMenu(navController: NavController) {

    val context = LocalContext.current
    val authViewModel: AuthViewModel = viewModel()
    val reproductor = remember { ReproductorAudio(context) }
    val prefs = remember { PreferenciasManager(context) }
    val progresoViewModel: ProgresoViewModel = viewModel()
    
    val basico by progresoViewModel.progresoBasico
    val medio by progresoViewModel.progresoMedio
    var usuario by remember { mutableStateOf<Usuario?>(null) }

    // Niveles totales (deben coincidir con los de PantallaProgreso)
    val totalBasico = 27
    val totalMedio = 50

    // Obtener el progreso y reproducir audio
    LaunchedEffect(Unit) {
        authViewModel.obtenerUsuarioActual { user ->
            usuario = user
        }
        progresoViewModel.cargarProgreso()
        reproductor.reproducir("bienvenido", esInstruccion = true)
    }

    DisposableEffect(Unit) {
        onDispose { reproductor.detener() }
    }

    // Degradado profesional profundo
    val backgroundGradient = Brush.verticalGradient(
        colors = listOf(
            Color(0xFF0F172A), 
            Color(0xFF1E293B), 
            Color(0xFF020617)  
        )
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(backgroundGradient)
    ) {
        Column(
            modifier = Modifier.fillMaxSize()
        ) {
            // --- TOP BAR: Logo + Botones de Acción ---
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 24.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Logotipo a la izquierda (misma altura que iconos)
                Image(
                    painter = painterResource(id = R.drawable.logotipo),
                    contentDescription = "Logotipo",
                    modifier = Modifier.height(42.dp)
                )

                // Botones de Ajustes y Salida
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = { navController.navigate("ajustes") },
                        modifier = Modifier.size(42.dp).background(Color.White.copy(alpha = 0.1f), CircleShape)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Settings,
                            contentDescription = "Ajustes",
                            tint = Color.White,
                            modifier = Modifier.size(22.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    IconButton(
                        onClick = {
                            authViewModel.cerrarSesion()
                            val reproducido = reproductor.reproducir("cerrado", esInstruccion = true)
                            if (reproducido) {
                                reproductor.onCompletion = {
                                    navController.navigate("login") {
                                        popUpTo(0) { inclusive = true }
                                    }
                                }
                            } else {
                                navController.navigate("login") {
                                    popUpTo(0) { inclusive = true }
                                }
                            }
                        },
                        modifier = Modifier.size(42.dp).background(Color.White.copy(alpha = 0.1f), CircleShape)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ExitToApp,
                            contentDescription = "Cerrar sesión",
                            tint = Color.White,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // --- SECCIÓN DE BIENVENIDA (Debajo del logo) ---
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 28.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Botón de Instrucciones (Voz)
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .clip(CircleShape)
                        .background(
                            brush = Brush.linearGradient(
                                colors = listOf(Color(0xFF818CF8), Color(0xFFC084FC))
                            )
                        )
                        .clickable { 
                            reproductor.reproducir("indicaciones_menu", esInstruccion = true)
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.RecordVoiceOver,
                        contentDescription = "Escuchar instrucciones",
                        tint = Color.White,
                        modifier = Modifier.size(32.dp)
                    )
                }

                Spacer(modifier = Modifier.width(16.dp))

                // Mensaje de Bienvenida
                Column {
                    Text(
                        text = "¡Hola, ${usuario?.nombre?.split(" ")?.firstOrNull() ?: "Estudiante"}!",
                        fontSize = 26.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Text(
                        text = "Comienza tu aventura de aprendizaje hoy",
                        fontSize = 15.sp,
                        color = Color.White.copy(alpha = 0.5f)
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // --- CUERPO DEL MENÚ ---
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 24.dp)
            ) {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    modifier = Modifier.weight(1f).fillMaxWidth(),
                    contentPadding = PaddingValues(bottom = 32.dp)
                ) {
                    item {
                        MenuCardModerna(
                            titulo = "Nivel Básico",
                            descripcion = "Primeros pasos con letras y sílabas",
                            icono = Icons.AutoMirrored.Filled.MenuBook,
                            gradient = Brush.horizontalGradient(listOf(Color(0xFF6366F1), Color(0xFF818CF8))),
                            onClick = { navController.navigate("nivel_basico") }
                        )
                    }
                    
                    item {
                        val bloqueado = prefs.restriccionNiveles && basico < totalBasico
                        MenuCardModerna(
                            titulo = "Nivel Medio",
                            descripcion = if (bloqueado) "Completa el nivel básico para desbloquear" else "Formación de palabras y oraciones",
                            icono = if (bloqueado) Icons.Default.Lock else Icons.Default.AutoStories,
                            gradient = if (bloqueado) Brush.horizontalGradient(listOf(Color(0xFF475569), Color(0xFF64748B))) 
                                       else Brush.horizontalGradient(listOf(Color(0xFF3B82F6), Color(0xFF60A5FA))),
                            bloqueado = bloqueado,
                            onClick = { if (!bloqueado) navController.navigate("nivel_medio") }
                        )
                    }
                    
                    item {
                        val bloqueado = prefs.restriccionNiveles && medio < totalMedio
                        MenuCardModerna(
                            titulo = "Nivel Avanzado",
                            descripcion = if (bloqueado) "Completa el nivel medio para desbloquear" else "Lectura de frases y textos largos",
                            icono = if (bloqueado) Icons.Default.Lock else Icons.Default.School,
                            gradient = if (bloqueado) Brush.horizontalGradient(listOf(Color(0xFF475569), Color(0xFF64748B))) 
                                       else Brush.horizontalGradient(listOf(Color(0xFF7C3AED), Color(0xFF8B5CF6))),
                            bloqueado = bloqueado,
                            onClick = { if (!bloqueado) navController.navigate("nivel_avanzado") }
                        )
                    }
                    
                    item {
                        MenuCardModerna(
                            titulo = "Juegos de reforzamiento",
                            descripcion = "Juegos interactivos y divertidos",
                            icono = Icons.Default.SportsEsports,
                            gradient = Brush.horizontalGradient(listOf(Color(0xFF0284C7), Color(0xFF0EA5E9))),
                            onClick = { navController.navigate("reforzamiento") }
                        )
                    }
                    
                    item {
                        MenuCardModerna(
                            titulo = "Progreso de aprendizaje",
                            descripcion = "Mira tus estadísticas y logros",
                            icono = Icons.Default.BarChart,
                            gradient = Brush.horizontalGradient(listOf(Color(0xFF4338CA), Color(0xFF4F46E5))),
                            onClick = { navController.navigate("progreso") }
                        )
                    }
                }
            }
        }

        // CAPA DE BLOQUEO
        if (reproductor.estaReproduciendo) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .zIndex(100f)
                    .pointerInput(Unit) { detectTapGestures { } }
                    .background(Color.Black.copy(alpha = 0.01f))
            )
        }
    }
}

@Composable
fun MenuCardModerna(
    titulo: String,
    descripcion: String,
    icono: ImageVector,
    gradient: Brush,
    bloqueado: Boolean = false,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(95.dp)
            .alpha(if (bloqueado) 0.6f else 1f)
            .clickable(enabled = !bloqueado) { onClick() },
        shape = RoundedCornerShape(24.dp),
        elevation = CardDefaults.cardElevation(0.dp),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(gradient)
                .padding(horizontal = 20.dp),
            contentAlignment = Alignment.CenterStart
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxSize()
            ) {
                Surface(
                    modifier = Modifier.size(52.dp),
                    shape = RoundedCornerShape(16.dp),
                    color = Color.White.copy(alpha = 0.15f)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = icono,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(26.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.width(16.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = titulo,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Text(
                        text = descripcion,
                        fontSize = 12.sp,
                        color = Color.White.copy(alpha = 0.75f),
                        fontWeight = FontWeight.Normal
                    )
                }

                if (!bloqueado) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                        contentDescription = null,
                        tint = Color.White.copy(alpha = 0.4f),
                        modifier = Modifier.size(24.dp)
                    )
                }
            }
        }
    }
}
