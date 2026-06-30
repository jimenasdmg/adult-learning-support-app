package com.example.aprendizajelectura.presentacion.vista

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.unit.dp
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.sp
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.foundation.Image
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.navigation.NavController
import com.example.aprendizajelectura.R
import com.example.aprendizajelectura.utilidades.ReproductorAudio

@Composable
fun PantallaReforzamiento(navController: NavController){

    val context = LocalContext.current
    val reproductor = remember { ReproductorAudio(context) }

    // Reproducir audio de bienvenida
    LaunchedEffect(Unit) {
        reproductor.reproducir("juegos_reforzamiento", esInstruccion = true)
    }

    DisposableEffect(Unit) {
        onDispose { reproductor.detener() }
    }

    // Degradado profesional oscuro (Deep Navy / Slate)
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
    ){
        // Top Bar con Logo a la izquierda y Home a la derecha
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 24.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Logo a la izquierda
            Image(
                painter = painterResource(id = R.drawable.logotipo),
                contentDescription = "Logotipo",
                modifier = Modifier.height(38.dp)
            )

            // Botón Home
            IconButton(
                onClick = { navController.navigate("menu") {
                    popUpTo("menu") { inclusive = true }
                }},
                modifier = Modifier
                    .size(40.dp)
                    .background(Color.White.copy(alpha = 0.15f), CircleShape)
            ) {
                Icon(
                    imageVector = Icons.Default.Home,
                    contentDescription = "Volver al inicio",
                    tint = Color.White,
                    modifier = Modifier.size(20.dp)
                )
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ){
            Spacer(modifier = Modifier.statusBarsPadding())
            Spacer(modifier = Modifier.height(70.dp))

            Text(
                text = "Área de reforzamiento",
                style = TextStyle(
                    fontSize = 32.sp,
                    fontWeight = FontWeight.Black,
                    color = Color.White,
                    textAlign = TextAlign.Center
                )
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = "Mejora tus habilidades jugando",
                fontSize = 16.sp,
                color = Color.White.copy(alpha = 0.7f),
                textAlign = TextAlign.Center,
                fontWeight = FontWeight.Medium
            )

            // Usamos fillMaxSize y Arrangement.Center para equilibrar el espacio vertical
            LazyColumn(
                verticalArrangement = Arrangement.Center,
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(vertical = 32.dp)
            ) {
                item {
                    JuegoCardModerna(
                        titulo = "Sopa de letras",
                        descripcion = "Encuentra palabras ocultas",
                        icono = Icons.Default.Search,
                        gradient = Brush.horizontalGradient(listOf(Color(0xFF4F46E5), Color(0xFF6366F1))),
                        onClick = { navController.navigate("sopa_letras") }
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                }
                item {
                    JuegoCardModerna(
                        titulo = "Crucigrama",
                        descripcion = "Resuelve el reto de letras",
                        icono = Icons.Default.GridOn,
                        gradient = Brush.horizontalGradient(listOf(Color(0xFF2563EB), Color(0xFF3B82F6))),
                        onClick = { navController.navigate("crucigrama") }
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                }
                item {
                    JuegoCardModerna(
                        titulo = "Memorama",
                        descripcion = "Entrena tu memoria visual",
                        icono = Icons.Default.Style,
                        gradient = Brush.horizontalGradient(listOf(Color(0xFF7C3AED), Color(0xFF8B5CF6))),
                        onClick = { navController.navigate("memorama") }
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                }
                item {
                    JuegoCardModerna(
                        titulo = "Completar palabra",
                        descripcion = "Rellena los espacios vacíos",
                        icono = Icons.Default.Edit,
                        gradient = Brush.horizontalGradient(listOf(Color(0xFF0284C7), Color(0xFF0EA5E9))),
                        onClick = { navController.navigate("completar_palabra") }
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                }
                item {
                    JuegoCardModerna(
                        titulo = "Relacionar",
                        descripcion = "Escucha y asocia correctamente",
                        icono = Icons.Default.Audiotrack,
                        gradient = Brush.horizontalGradient(listOf(Color(0xFF4338CA), Color(0xFF4F46E5))),
                        onClick = { navController.navigate("relacionar_audio") }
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

@Composable
fun JuegoCardModerna(
    titulo: String,
    descripcion: String,
    icono: ImageVector,
    gradient: Brush,
    onClick: () -> Unit
){
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(100.dp)
            .clickable { onClick() },
        shape = RoundedCornerShape(24.dp),
        elevation = CardDefaults.cardElevation(0.dp),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent)
    ){
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(gradient)
                .padding(horizontal = 20.dp),
            contentAlignment = Alignment.CenterStart
        ){
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxSize()
            ) {
                Surface(
                    modifier = Modifier.size(56.dp),
                    shape = RoundedCornerShape(16.dp),
                    color = Color.White.copy(alpha = 0.15f)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = icono,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(28.dp)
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
                        fontSize = 13.sp,
                        color = Color.White.copy(alpha = 0.7f),
                        fontWeight = FontWeight.Normal
                    )
                }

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
