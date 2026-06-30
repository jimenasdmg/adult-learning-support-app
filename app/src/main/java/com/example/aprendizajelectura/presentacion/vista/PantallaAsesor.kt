package com.example.aprendizajelectura.presentacion.vista

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.*
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.compose.foundation.Image
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.core.graphics.toColorInt
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.aprendizajelectura.R
import com.example.aprendizajelectura.datos.modelo.Usuario
import com.example.aprendizajelectura.datos.repositorio.ProgresoRepositorio
import com.example.aprendizajelectura.presentacion.viewmodel.AuthViewModel
import com.example.aprendizajelectura.utilidades.Abecedario
import com.example.aprendizajelectura.utilidades.GeneradorPDF
import com.example.aprendizajelectura.utilidades.ReproductorAudio
import com.github.mikephil.charting.charts.PieChart
import com.github.mikephil.charting.data.PieData
import com.github.mikephil.charting.data.PieDataSet
import com.github.mikephil.charting.data.PieEntry
import kotlinx.coroutines.launch

@Composable
fun PantallaAsesor(navController: NavController) {
    val context = LocalContext.current
    val clipboardManager = LocalClipboardManager.current
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    
    val authViewModel: AuthViewModel = viewModel()
    val progresoRepositorio = remember { ProgresoRepositorio() }
    val generadorPDF = remember { GeneradorPDF(context) }
    val reproductor = remember { ReproductorAudio(context) }
    
    var asesor by remember { mutableStateOf<Usuario?>(null) }
    var aprendices by remember { mutableStateOf<List<Usuario>>(emptyList()) }
    var aprendizSeleccionado by remember { mutableStateOf<Usuario?>(null) }
    var progresoAprendiz by remember { mutableStateOf<Map<String, Any>?>(null) }
    
    var nivelDetalleVisible by remember { mutableIntStateOf(0) } 

    val backgroundGradient = Brush.verticalGradient(
        colors = listOf(
            Color(0xFF0F172A), 
            Color(0xFF1E293B), 
            Color(0xFF020617)  
        )
    )

    LaunchedEffect(Unit) {
        authViewModel.obtenerUsuarioActual { user ->
            asesor = user
            user?.let {
                authViewModel.obtenerAprendices(it.id) { lista ->
                    aprendices = lista
                }
            }
        }
    }

    DisposableEffect(Unit) {
        onDispose { reproductor.detener() }
    }

    Scaffold(
        containerColor = Color.Transparent,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        modifier = Modifier.fillMaxSize().background(backgroundGradient).systemBarsPadding()
    ) { paddingValues ->
        Box(modifier = Modifier.fillMaxSize().padding(paddingValues)) {
            // Capa de bloqueo
            if (reproductor.estaReproduciendo) {
                Box(modifier = Modifier.fillMaxSize().zIndex(100f).pointerInput(Unit) { detectTapGestures { } }.background(Color.Black.copy(alpha = 0.01f)))
            }

            Column(modifier = Modifier.fillMaxSize().padding(horizontal = 20.dp)) {
                
                // Top Bar Refinada
                Row(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.logotipo),
                        contentDescription = "Logo",
                        modifier = Modifier.height(35.dp),
                        contentScale = ContentScale.Fit
                    )

                    Row {
                        if (aprendizSeleccionado != null) {
                            IconButton(
                                onClick = { aprendizSeleccionado?.let { generadorPDF.generarYVerReporte(it, progresoAprendiz) } },
                                modifier = Modifier.size(42.dp).background(Color.White.copy(alpha = 0.1f), CircleShape)
                            ) {
                                Icon(Icons.Default.PictureAsPdf, null, tint = Color.White, modifier = Modifier.size(20.dp))
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            IconButton(
                                onClick = { 
                                    if (nivelDetalleVisible != 0) nivelDetalleVisible = 0 
                                    else { aprendizSeleccionado = null; progresoAprendiz = null }
                                },
                                modifier = Modifier.size(42.dp).background(Color.White.copy(alpha = 0.1f), CircleShape)
                            ) {
                                Icon(Icons.Default.Home, null, tint = Color.White, modifier = Modifier.size(20.dp))
                            }
                        } else {
                            IconButton(
                                onClick = {
                                    authViewModel.cerrarSesion()
                                    reproductor.reproducir("cerrado", esInstruccion = true)
                                    navController.navigate("login") { popUpTo(0) { inclusive = true } }
                                },
                                modifier = Modifier.size(42.dp).background(Color.White.copy(alpha = 0.1f), CircleShape)
                            ) {
                                Icon(Icons.AutoMirrored.Filled.ExitToApp, null, tint = Color.White, modifier = Modifier.size(20.dp))
                            }
                        }
                    }
                }

                if (aprendizSeleccionado == null) {
                    // Dashboard Header con Saludo Personalizado
                    Text(
                        text = "¡Hola, ${asesor?.nombre?.split(" ")?.firstOrNull() ?: "Asesor"}!",
                        color = Color.White,
                        fontSize = 32.sp,
                        fontWeight = FontWeight.Black,
                        letterSpacing = (-1).sp
                    )
                    Text(
                        text = "Panel de Control de Aprendizaje",
                        color = Color.White.copy(alpha = 0.6f),
                        fontSize = 15.sp
                    )

                    Spacer(modifier = Modifier.height(28.dp))

                    // Linking Code Card
                    Surface(
                        modifier = Modifier.fillMaxWidth().shadow(20.dp, RoundedCornerShape(28.dp)),
                        color = Color.White,
                        shape = RoundedCornerShape(28.dp)
                    ) {
                        Column(modifier = Modifier.padding(24.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(Color(
                                    0xFFF16363
                                )
                                ))
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    "Comparte este código para compartirlo con tus aprendices",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = Color.Gray,
                                    letterSpacing = 1.5.sp
                                )
                            }
                            Spacer(modifier = Modifier.height(12.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = asesor?.codigoAsesor ?: "------",
                                    fontSize = 44.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Color(0xFF0F172A),
                                    letterSpacing = 4.sp
                                )
                                Surface(
                                    color = Color(0xFFF1F5F9),
                                    shape = RoundedCornerShape(16.dp),
                                    modifier = Modifier
                                        .size(56.dp)
                                        .clickable {
                                            asesor?.codigoAsesor?.let { code ->
                                                clipboardManager.setText(AnnotatedString(code))
                                                scope.launch {
                                                    snackbarHostState.showSnackbar("Código copiado al portapapeles")
                                                }
                                            }
                                        }
                                ) {
                                    Icon(
                                        Icons.Default.ContentCopy, 
                                        contentDescription = "Copiar código", 
                                        modifier = Modifier.padding(16.dp), 
                                        tint = Color(0xFF64748B)
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(32.dp))

                    // Apprentices Section Header
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "Mis Aprendices",
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 22.sp
                            )
                            Text(
                                text = "${aprendices.size} estudiantes registrados",
                                color = Color.White.copy(alpha = 0.5f),
                                fontSize = 14.sp
                            )
                        }

                        IconButton(
                            onClick = { 
                                asesor?.let { authViewModel.obtenerAprendices(it.id) { lista -> aprendices = lista } }
                            },
                            modifier = Modifier
                                .size(42.dp)
                                .background(Color.White.copy(alpha = 0.1f), CircleShape)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Refresh, 
                                contentDescription = "Actualizar", 
                                tint = Color.White,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    if (aprendices.isEmpty()) {
                        Box(
                            modifier = Modifier.weight(1f).fillMaxWidth().background(Color.White.copy(alpha = 0.05f), RoundedCornerShape(24.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Icon(Icons.Default.GroupAdd, null, modifier = Modifier.size(48.dp), tint = Color.White.copy(alpha = 0.1f))
                                Spacer(modifier = Modifier.height(16.dp))
                                Text("No hay alumnos vinculados", color = Color.White.copy(alpha = 0.3f), fontSize = 14.sp)
                            }
                        }
                    } else {
                        LazyColumn(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(16.dp),
                            contentPadding = PaddingValues(bottom = 32.dp)
                        ) {
                            items(aprendices) { aprendiz ->
                                ItemAprendiz(aprendiz) {
                                    aprendizSeleccionado = aprendiz
                                    nivelDetalleVisible = 0
                                    progresoRepositorio.obtenerProgresoDeUsuario(aprendiz.id) { data -> progresoAprendiz = data }
                                }
                            }
                        }
                    }
                } else {
                    // Apprentice Detail View
                    Card(
                        modifier = Modifier.fillMaxSize(),
                        shape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        elevation = CardDefaults.cardElevation(8.dp)
                    ) {
                        Column(modifier = Modifier.padding(24.dp).verticalScroll(rememberScrollState())) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier.size(48.dp).clip(CircleShape).background(Color(0xFFF1F5F9)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(aprendizSeleccionado?.nombre?.take(1)?.uppercase() ?: "", fontWeight = FontWeight.Bold, color = Color(0xFF6366F1))
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column {
                                    Text(text = aprendizSeleccionado?.nombre ?: "", fontSize = 20.sp, fontWeight = FontWeight.Black, color = Color(0xFF0F172A))
                                    Text(text = "Reporte de actividad", fontSize = 13.sp, color = Color.Gray)
                                }
                            }
                            
                            Spacer(modifier = Modifier.height(28.dp))

                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceAround) {
                                NivelProgressBtn("BÁSICO", (progresoAprendiz?.get("nivelBasico") as? Long)?.toInt() ?: 0, 27, Color(0xFF6366F1), nivelDetalleVisible == 1) { nivelDetalleVisible = 1 }
                                NivelProgressBtn("MEDIO", (progresoAprendiz?.get("nivelMedio") as? Long)?.toInt() ?: 0, 102, Color(0xFF8B5CF6), nivelDetalleVisible == 2) { nivelDetalleVisible = 2 }
                                NivelProgressBtn("AVANZADO", (progresoAprendiz?.get("nivelAvanzado") as? Long)?.toInt() ?: 0, 30, Color(0xFFEC4899), nivelDetalleVisible == 3) { nivelDetalleVisible = 3 }
                                
                                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.clickable { nivelDetalleVisible = 4 }) {
                                    Box(contentAlignment = Alignment.Center, modifier = Modifier.size(56.dp).clip(CircleShape).background(if(nivelDetalleVisible == 4) Color(0xFFF59E0B) else Color(0xFFF59E0B).copy(alpha = 0.1f))) {
                                        Icon(Icons.Default.VideogameAsset, null, tint = if(nivelDetalleVisible == 4) Color.White else Color(0xFFF59E0B), modifier = Modifier.size(24.dp))
                                    }
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text("JUEGOS", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = if(nivelDetalleVisible == 4) Color(0xFFF59E0B) else Color.Gray)
                                }
                            }

                            Spacer(modifier = Modifier.height(32.dp))
                            
                            AnimatedContent(targetState = nivelDetalleVisible, label = "detail_anim") { targetNivel ->
                                when(targetNivel) {
                                    1 -> SeccionDetalleNivel("Letras", progresoAprendiz?.get("aciertosDetalladosBasico") as? Map<String, Long> ?: emptyMap(), Abecedario.letras, Color(0xFF6366F1), 7)
                                    2 -> SeccionDetalleNivel("Sílabas", progresoAprendiz?.get("aciertosDetalladosMedio") as? Map<String, Long> ?: emptyMap(), silabasMedio, Color(0xFF8B5CF6), 10, true)
                                    3 -> SeccionAvanzado((progresoAprendiz?.get("nivelAvanzado") as? Long)?.toInt() ?: 0, progresoAprendiz)
                                    4 -> SeccionJuegosDetallada(progresoAprendiz)
                                    else -> {
                                        Box(modifier = Modifier.fillMaxWidth().height(200.dp), contentAlignment = Alignment.Center) {
                                            Text("Selecciona una sección superior", color = Color.LightGray, fontSize = 14.sp)
                                        }
                                    }
                                }
                            }
                            Spacer(modifier = Modifier.height(40.dp))
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ItemAprendiz(aprendiz: Usuario, onClick: () -> Unit) {
    Surface(
        modifier = Modifier.fillMaxWidth().clickable { onClick() },
        color = Color.White.copy(alpha = 0.08f),
        shape = RoundedCornerShape(20.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(alpha = 0.1f))
    ) {
        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier.size(48.dp).clip(CircleShape).background(Brush.linearGradient(listOf(Color(0xFF818CF8), Color(0xFFC084FC)))),
                contentAlignment = Alignment.Center
            ) {
                Text(text = aprendiz.nombre.take(1).uppercase(), color = Color.White, fontWeight = FontWeight.Black, fontSize = 18.sp)
            }
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(text = aprendiz.nombre, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Color.White)
                Text(text = aprendiz.correo, fontSize = 12.sp, color = Color.White.copy(alpha = 0.5f))
            }
            Icon(Icons.Default.ChevronRight, null, tint = Color.White.copy(alpha = 0.3f))
        }
    }
}

@Composable
fun NivelProgressBtn(titulo: String, actual: Int, total: Int, color: Color, activo: Boolean, onClick: () -> Unit) {
    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.clickable { onClick() }) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.size(56.dp)) {
            CircularProgressIndicator(
                progress = { if (total > 0) actual.toFloat() / total.toFloat() else 0f },
                modifier = Modifier.fillMaxSize(),
                color = if (activo) color else color.copy(alpha = 0.2f),
                strokeWidth = 6.dp,
                trackColor = color.copy(alpha = 0.05f)
            )
            Text(
                text = if (total > 0) "${(actual * 100 / total)}%" else "0%", 
                fontSize = 11.sp, 
                fontWeight = FontWeight.Black, 
                color = if (activo) color else color.copy(alpha = 0.4f)
            )
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(text = titulo, fontSize = 9.sp, fontWeight = FontWeight.Bold, color = if (activo) color else Color.Gray)
    }
}

@Composable
fun SeccionJuegosDetallada(progreso: Map<String, Any>?) {
    val gradSopa = listOf(Color(0xFF4F46E5), Color(0xFF6366F1))
    val gradCruci = listOf(Color(0xFF2563EB), Color(0xFF3B82F6))
    val gradMemo = listOf(Color(0xFF7C3AED), Color(0xFF8B5CF6))
    val gradComp = listOf(Color(0xFF0284C7), Color(0xFF0EA5E9))
    val gradRela = listOf(Color(0xFF4338CA), Color(0xFF4F46E5))

    Column {
        HeaderNivel("Rendimiento en Juegos", Color(0xFFF59E0B))
        Text("Desglose por ejercicios y modos específicos", fontSize = 12.sp, color = Color.Gray, modifier = Modifier.padding(bottom = 16.dp))

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            CardJuegoSimple("Sopa de letras", (progreso?.get("nivelSopaLetras") as? Long)?.toInt() ?: 0, 30, Icons.Default.Search, gradSopa, Modifier.weight(1f))
            CardJuegoSimple("Crucigrama", (progreso?.get("nivelCrucigrama") as? Long)?.toInt() ?: 0, 5, Icons.Default.GridOn, gradCruci, Modifier.weight(1f))
        }

        Spacer(modifier = Modifier.height(16.dp))

        AcordeonJuego(
            titulo = "Memorama",
            icono = Icons.Default.Style,
            gradiente = gradMemo,
            modos = listOf(
                Triple("Modo fácil", (progreso?.get("nivelMemorama1") as? Long)?.toInt() ?: 0, 5),
                Triple("Modo medio", (progreso?.get("nivelMemorama2") as? Long)?.toInt() ?: 0, 5),
                Triple("Modo difícil", (progreso?.get("nivelMemorama3") as? Long)?.toInt() ?: 0, 5)
            )
        )

        Spacer(modifier = Modifier.height(12.dp))

        AcordeonJuego(
            titulo = "Completar palabra",
            icono = Icons.Default.Edit,
            gradiente = gradComp,
            modos = listOf(
                Triple("Modo fácil", (progreso?.get("nivelCompletarFacil") as? Long)?.toInt() ?: 0, 20),
                Triple("Modo medio", (progreso?.get("nivelCompletarMedio") as? Long)?.toInt() ?: 0, 20),
                Triple("Modo difícil", (progreso?.get("nivelCompletarDificil") as? Long)?.toInt() ?: 0, 12)
            )
        )

        Spacer(modifier = Modifier.height(12.dp))

        AcordeonJuego(
            titulo = "Relacionar",
            icono = Icons.Default.Audiotrack,
            gradiente = gradRela,
            modos = listOf(
                Triple("Modo audio", (progreso?.get("nivelRelacionarAudio1") as? Long)?.toInt() ?: 0, 5),
                Triple("Modo imagen", (progreso?.get("nivelRelacionarAudio2") as? Long)?.toInt() ?: 0, 5),
                Triple("Modo escritura", (progreso?.get("nivelRelacionarAudio3") as? Long)?.toInt() ?: 0, 5)
            )
        )
    }
}

@Composable
fun CardJuegoSimple(titulo: String, ejercicio: Int, total: Int, icono: ImageVector, colores: List<Color>, modifier: Modifier = Modifier) {
    val ejercicioReal = ejercicio.coerceAtMost(total).coerceAtLeast(if(ejercicio > 0) 1 else 0)
    
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = RoundedCornerShape(20.dp),
        border = androidx.compose.foundation.BorderStroke(1.5.dp, Brush.horizontalGradient(colores.map { it.copy(alpha = 0.3f) }))
    ) {
        Column(modifier = Modifier.padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Surface(color = colores[0].copy(alpha = 0.1f), shape = CircleShape, modifier = Modifier.size(36.dp)) {
                Icon(icono, null, tint = colores[0], modifier = Modifier.padding(8.dp))
            }
            Spacer(modifier = Modifier.height(10.dp))
            Text(titulo, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.Gray)
            Text("Ejercicio $ejercicioReal/$total", fontSize = 14.sp, color = Color(0xFF1E293B), fontWeight = FontWeight.Black)
        }
    }
}

@Composable
fun AcordeonJuego(titulo: String, icono: ImageVector, gradiente: List<Color>, modos: List<Triple<String, Int, Int>>) {
    var expandido by remember { mutableStateOf(false) }
    val colorPrincipal = gradiente[0]
    
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = RoundedCornerShape(20.dp),
        border = androidx.compose.foundation.BorderStroke(
            width = 1.5.dp, 
            brush = Brush.horizontalGradient(gradiente.map { it.copy(alpha = if (expandido) 0.6f else 0.2f) })
        )
    ) {
        Column {
            Row(
                modifier = Modifier.fillMaxWidth().clickable { expandido = !expandido }.padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(color = colorPrincipal.copy(alpha = 0.1f), shape = CircleShape, modifier = Modifier.size(40.dp)) {
                    Icon(icono, null, tint = colorPrincipal, modifier = Modifier.padding(10.dp))
                }
                Spacer(modifier = Modifier.width(14.dp))
                Text(titulo, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Color(0xFF1E293B), modifier = Modifier.weight(1f))
                Icon(
                    imageVector = if (expandido) Icons.Default.ExpandLess else Icons.Default.ExpandMore, 
                    contentDescription = null, 
                    tint = colorPrincipal.copy(alpha = 0.5f)
                )
            }
            
            AnimatedVisibility(visible = expandido) {
                Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
                    modos.forEach { (modo, nivel, total) ->
                        val nivelReal = nivel.coerceAtMost(total).coerceAtLeast(if(nivel > 0) 1 else 0)
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(modo, fontSize = 13.sp, color = Color.Gray, fontWeight = FontWeight.Medium)
                            Surface(
                                color = colorPrincipal.copy(alpha = 0.05f), 
                                shape = RoundedCornerShape(8.dp), 
                                border = androidx.compose.foundation.BorderStroke(1.dp, colorPrincipal.copy(alpha = 0.1f))
                            ) {
                                Text(
                                    text = "Ejercicio $nivelReal/$total", 
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp), 
                                    fontSize = 12.sp, 
                                    fontWeight = FontWeight.Bold, 
                                    color = colorPrincipal
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SeccionDetalleNivel(titulo: String, aciertos: Map<String, Long>, items: List<String>, color: Color, cols: Int, compact: Boolean = false) {
    Column {
        HeaderNivel("Evaluación $titulo", color)
        Surface(color = Color(0xFFF8FAFC), shape = RoundedCornerShape(20.dp), modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp)) {
                GraficaPastelDominio(aciertos, items.size, 10)
                Spacer(modifier = Modifier.height(16.dp))
                SimbologiaMapa()
                Spacer(modifier = Modifier.height(12.dp))
                MapaCalorGenerico(aciertos, items, cols, compact, 10)
                Spacer(modifier = Modifier.height(16.dp))
                SeccionRefuerzo(aciertos, items, titulo, 6)
            }
        }
    }
}

@Composable
fun SeccionAvanzado(nivel: Int, progreso: Map<String, Any>?) {
    Column {
        HeaderNivel("Evaluación Avanzada", Color(0xFFEC4899))
        
        Surface(color = Color(0xFFF8FAFC), shape = RoundedCornerShape(20.dp), modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp)) {
                
                Text("Sílabas Compuestas", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Color(0xFFEC4899))
                Spacer(modifier = Modifier.height(8.dp))
                val aciertosComp = progreso?.get("aciertosDetalladosCompuestas") as? Map<String, Long> ?: emptyMap()
                GraficaPastelDominio(aciertosComp, silabasCompuestas.size, 5)
                Spacer(modifier = Modifier.height(12.dp))
                SimbologiaMapa()
                Spacer(modifier = Modifier.height(12.dp))
                MapaCalorGenerico(aciertosComp, silabasCompuestas, 7, meta = 5)
                Spacer(modifier = Modifier.height(16.dp))
                SeccionRefuerzo(aciertosComp, silabasCompuestas, "Sílabas Compuestas", meta = 3)
                
                Spacer(modifier = Modifier.height(32.dp))
                
                Text("Sílabas Inversas", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Color(0xFFEC4899))
                Spacer(modifier = Modifier.height(8.dp))
                val aciertosInv = progreso?.get("aciertosDetalladosInversas") as? Map<String, Long> ?: emptyMap()
                GraficaPastelDominio(aciertosInv, silabasInversas.size, 5)
                Spacer(modifier = Modifier.height(12.dp))
                SimbologiaMapa()
                Spacer(modifier = Modifier.height(12.dp))
                MapaCalorGenerico(aciertosInv, silabasInversas, 7, meta = 5)
                Spacer(modifier = Modifier.height(16.dp))
                SeccionRefuerzo(aciertosInv, silabasInversas, "Sílabas Inversas", meta = 3)

                Spacer(modifier = Modifier.height(32.dp))

                Text("Dictado (Oraciones)", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Color(0xFFEC4899))
                ProgresoAvanzadoVisual(nivel)
                SeccionRefuerzoOraciones(nivel)
            }
        }
    }
}

@Composable
fun HeaderNivel(titulo: String, color: Color) {
    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(bottom = 12.dp)) {
        Box(modifier = Modifier.size(4.dp, 20.dp).clip(CircleShape).background(color))
        Spacer(modifier = Modifier.width(10.dp))
        Text(text = titulo.uppercase(), fontSize = 14.sp, fontWeight = FontWeight.Black, color = color, letterSpacing = 1.sp)
    }
}

@Composable
fun SimbologiaMapa() {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly, verticalAlignment = Alignment.CenterVertically) {
        LeyendaItem("Lograda", Color(0xFF10B981))
        LeyendaItem("En proceso", Color(0xFFFBBF24))
        LeyendaItem("Pendiente", Color(0xFFE2E8F0))
    }
}

@Composable
fun LeyendaItem(texto: String, color: Color) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(color))
        Spacer(modifier = Modifier.width(6.dp))
        Text(texto, fontSize = 10.sp, color = Color.Gray, fontWeight = FontWeight.Bold)
    }
}

@Composable
fun SeccionRefuerzo(aciertos: Map<String, Long>, items: List<String>, tipo: String, meta: Int) {
    val necesitanRefuerzo = items.mapIndexed { index, item ->
        item to (aciertos[index.toString()] ?: 0L)
    }.filter { it.second < meta }.sortedBy { it.second }
    var mostrarDialogo by remember { mutableStateOf(false) }
    if (necesitanRefuerzo.isNotEmpty()) {
        Card(modifier = Modifier.fillMaxWidth().clickable { mostrarDialogo = true }, colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF1F2)), shape = RoundedCornerShape(16.dp)) {
            Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Warning, null, tint = Color(0xFFE11D48), modifier = Modifier.size(20.dp))
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text("Sugerencia de Refuerzo", fontWeight = FontWeight.Bold, color = Color(0xFFE11D48), fontSize = 13.sp)
                    Text("Toca para ver ${necesitanRefuerzo.size} items con bajo acierto.", fontSize = 11.sp, color = Color(0xFFE11D48).copy(alpha = 0.7f))
                }
            }
        }
        if (mostrarDialogo) DialogRefuerzoDetalle("Refuerzo: $tipo", necesitanRefuerzo) { mostrarDialogo = false }
    } else {
        Surface(color = Color(0xFFF0FDF4), shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()) {
            Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.CheckCircle, null, tint = Color(0xFF10B981), modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Progreso excelente en $tipo.", fontSize = 12.sp, color = Color(0xFF166534), fontWeight = FontWeight.Medium)
            }
        }
    }
}

@Composable
fun SeccionRefuerzoOraciones(nivelActual: Int) {
    val total = oracionesAvanzadas.size
    val pendientes = total - nivelActual
    var mostrarDialogo by remember { mutableStateOf(false) }
    if (pendientes > 0) {
        Card(modifier = Modifier.fillMaxWidth().padding(top = 8.dp).clickable { mostrarDialogo = true }, colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF1F2)), shape = RoundedCornerShape(16.dp)) {
            Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.AutoMirrored.Filled.Assignment, null, tint = Color(0xFFE11D48), modifier = Modifier.size(20.dp))
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text("Oraciones Pendientes", fontWeight = FontWeight.Bold, color = Color(0xFFE11D48), fontSize = 13.sp)
                    Text("Toca para ver las $pendientes oraciones restantes.", fontSize = 11.sp, color = Color(0xFFE11D48).copy(alpha = 0.7f))
                }
            }
        }
    }
    if (mostrarDialogo) DialogOracionesPendientes(nivelActual) { mostrarDialogo = false }
}

@Composable
fun DialogOracionesPendientes(oracionesCompletadas: Int, onDismiss: () -> Unit) {
    Dialog(onDismissRequest = onDismiss) {
        Card(modifier = Modifier.fillMaxWidth().fillMaxHeight(0.7f), shape = RoundedCornerShape(28.dp), colors = CardDefaults.cardColors(containerColor = Color.White)) {
            Column(modifier = Modifier.padding(24.dp)) {
                Text("Pendientes", fontSize = 20.sp, fontWeight = FontWeight.Black, color = Color(0xFF1E293B))
                Spacer(modifier = Modifier.height(16.dp))
                LazyColumn(modifier = Modifier.weight(1f)) {
                    items(oracionesAvanzadas.drop(oracionesCompletadas)) { oracion ->
                        Text("• $oracion", modifier = Modifier.padding(vertical = 6.dp), fontSize = 14.sp, color = Color.DarkGray)
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
                Button(onClick = onDismiss, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF6366F1))) { Text("Entendido") }
            }
        }
    }
}

@Composable
fun DialogRefuerzoDetalle(titulo: String, items: List<Pair<String, Long>>, onDismiss: () -> Unit) {
    Dialog(onDismissRequest = onDismiss) {
        Card(modifier = Modifier.fillMaxWidth().fillMaxHeight(0.7f), shape = RoundedCornerShape(28.dp), colors = CardDefaults.cardColors(containerColor = Color.White)) {
            Column(modifier = Modifier.padding(24.dp)) {
                Text(titulo, fontSize = 20.sp, fontWeight = FontWeight.Black, color = Color(0xFF1E293B))
                Spacer(modifier = Modifier.height(16.dp))
                LazyVerticalGrid(columns = GridCells.Adaptive(70.dp), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.weight(1f)) {
                    items(items) { (item, acierto) ->
                        Surface(color = Color(0xFFF8FAFC), shape = RoundedCornerShape(12.dp), border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFE2E8F0))) {
                            Column(modifier = Modifier.padding(8.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(item, fontWeight = FontWeight.Black, fontSize = 14.sp, color = Color(0xFFE11D48))
                                Text("$acierto", fontSize = 10.sp, color = Color.Gray)
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
                Button(onClick = onDismiss, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF6366F1))) { Text("Cerrar") }
            }
        }
    }
}

@Composable
fun MapaCalorGenerico(aciertos: Map<String, Long>, items: List<String>, columns: Int, compact: Boolean = false, meta: Int) {
    val rows = (items.size + columns - 1) / columns
    Column(modifier = Modifier.fillMaxWidth()) {
        for (i in 0 until rows) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(if(compact) 2.dp else 4.dp)) {
                for (j in 0 until columns) {
                    val index = i * columns + j
                    if (index < items.size) {
                        val acierto = aciertos[index.toString()] ?: 0L
                        val color = when {
                            acierto >= meta -> Color(0xFF10B981)
                            acierto >= 1 -> Color(0xFFFBBF24)
                            else -> Color(0xFFE2E8F0)
                        }
                        Box(modifier = Modifier.weight(1f).aspectRatio(1f).clip(RoundedCornerShape(if(compact) 2.dp else 6.dp)).background(color), contentAlignment = Alignment.Center) {
                            Text(items[index], fontSize = if(compact) 6.sp else 9.sp, fontWeight = FontWeight.Bold, color = if (acierto > 0) Color.White else Color.Gray.copy(alpha = 0.5f))
                        }
                    } else { Spacer(modifier = Modifier.weight(1f)) }
                }
            }
            Spacer(modifier = Modifier.height(if(compact) 2.dp else 4.dp))
        }
    }
}

@Composable
fun ProgresoAvanzadoVisual(nivel: Int) {
    val oracionesTotales = oracionesAvanzadas.size
    Column(modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp)) {
        LinearProgressIndicator(
            progress = { if (oracionesTotales > 0) nivel.toFloat() / oracionesTotales.toFloat() else 0f },
            modifier = Modifier.fillMaxWidth().height(8.dp).clip(CircleShape),
            color = Color(0xFFEC4899),
            trackColor = Color(0xFFFCE7F3)
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text("$nivel de $oracionesTotales oraciones listas", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.Gray)
    }
}

@Composable
fun GraficaPastelDominio(aciertos: Map<String, Long>, totalItems: Int, meta: Int) {
    val aprendidas = (0 until totalItems).filter { (aciertos[it.toString()] ?: 0L) >= meta }.size
    val enProceso = (0 until totalItems).filter { (aciertos[it.toString()] ?: 0L) in 1 until meta }.size
    val noIniciadas = totalItems - aprendidas - enProceso
    
    AndroidView(modifier = Modifier.fillMaxWidth().height(180.dp), factory = { context ->
        PieChart(context).apply {
            description.isEnabled = false; setUsePercentValues(true); holeRadius = 75f; transparentCircleRadius = 0f
            setHoleColor(android.graphics.Color.TRANSPARENT); legend.isEnabled = true; setDrawEntryLabels(false)
        }
    }, update = { chart ->
        val entries = mutableListOf<PieEntry>()
        val colorsList = mutableListOf<Int>()
        
        if (aprendidas > 0) {
            entries.add(PieEntry(aprendidas.toFloat(), "Dominadas"))
            colorsList.add("#10B981".toColorInt())
        }
        if (enProceso > 0) {
            entries.add(PieEntry(enProceso.toFloat(), "En Proceso"))
            colorsList.add("#FBBF24".toColorInt())
        }
        if (noIniciadas > 0) {
            entries.add(PieEntry(noIniciadas.toFloat(), "Pendientes"))
            colorsList.add("#E2E8F0".toColorInt())
        }
        
        val dataSet = PieDataSet(entries, "").apply {
            colors = colorsList
            sliceSpace = 3f; valueTextSize = 0f 
        }
        chart.data = PieData(dataSet); chart.invalidate()
    })
}

val oracionesAvanzadas = listOf(
    "EL CIELO ES AZUL",
    "EL PEZ NADA",
    "LA PELOTA ES REDONDA",
    "MI MAMA ME AMA",
    "EL SOL BRILLA",
    "EL ARBOL ES VERDE",
    "EL GATO HACE MIAU",
    "LA VACA DA LECHE",
    "EL PERRO LADRA",
    "LEO UN LIBRO",
    "EL AGUA ES FRIA",
    "MI PAPA TRABAJA"
)

val silabasMedio = listOf(
    "BA", "BE", "BI", "BO", "BU", "CA", "CE", "CI", "CO", "CU",
    "DA", "DE", "DI", "DO", "DU", "FA", "FE", "FI", "FO", "FU",
    "GA", "GE", "GI", "GO", "GU", "JA", "JE", "JI", "JO", "JU",
    "KA", "KE", "KI", "KO", "KU",
    "LA", "LE", "LI", "LO", "LU", "MA", "ME", "MI", "MO", "MU",
    "NA", "NE", "NI", "NO", "NU", "ÑA", "ÑE", "ÑI", "ÑO", "ÑU",
    "PA", "PE", "PI", "PO", "PU", "QUE", "QUI",
    "RA", "RE", "RI", "RO", "RU", "SA", "SE", "SI", "SO", "SU",
    "TA", "TE", "TI", "TO", "TU", "VA", "VE", "VI", "VO", "VU",
    "WA", "WE", "WI", "WO", "WU", "XA", "XE", "XI", "XO", "XU",
    "YA", "YE", "YI", "YO", "YU", "ZA", "ZE", "ZI", "ZO", "ZU"
)

val silabasCompuestas = listOf(
    "BRA", "BRE", "BRI", "BRO", "BRU",
    "CRA", "CRE", "CRI", "CRO", "CRU",
    "DRA", "DRE", "DRI", "DRO",
    "FRA", "FRE", "FRI", "FRO", "FRU",
    "GRA", "GRE", "GRI", "GRO", "GRU",
    "PRA", "PRE", "PRI", "PRO", "PRU",
    "TRA", "TRE", "TRI", "TRO", "TRU",
    "BLA", "BLE", "BLI", "BLO", "BLU",
    "CLA", "CLI", "CLO", "CLU",
    "FLA", "FLE", "FLI", "FLO", "FLU",
    "GLA", "GLO", "GLU",
    "PLA", "PLE", "PLI", "PLO", "PLU",
    "TLA", "TLE",
    "BAR", "BER", "BOR", "BUR",
    "BEL", "BOL", "BUL",
    "BAN", "BEN", "BON", "BUN",
    "BAS", "BES", "BOS", "BUS",
    "DAR", "DER",
    "DEL", "DUL",
    "DAN", "DEN", "DON",
    "GAS", "GES", "GIS", "GOS", "GUS",
    "GEL", "GIL", "GOL",
    "PAN", "PEN", "PIN", "PON", "PUN",
    "PAR", "PER", "POR", "PUR",
    "PAL", "POL", "PUL",
    "TAN", "TEN", "TIN", "TON",
    "TAR", "TER", "TOR", "TUR",
    "CAL", "COL", "CUL"
)

val silabasInversas = listOf(
    "AL", "OL", "UL",
    "AR", "IR", "OR", "UR",
    "AS", "ES", "IS", "OS", "US",
    "AN", "EN", "IN", "ON",
    "AD",
    "AM", "EM", "IM", "OM", "UM",
    "AC", "AP"
)
