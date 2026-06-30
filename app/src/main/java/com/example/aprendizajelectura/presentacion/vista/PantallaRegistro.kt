package com.example.aprendizajelectura.presentacion.vista

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.navigation.NavController
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.compose.ui.Alignment
import androidx.compose.ui.draw.clip
import androidx.compose.ui.zIndex
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.foundation.Image
import androidx.compose.ui.res.painterResource
import com.example.aprendizajelectura.R
import com.example.aprendizajelectura.presentacion.viewmodel.AuthViewModel
import com.example.aprendizajelectura.utilidades.ReproductorAudio

@Composable
fun PantallaRegistro(navController: NavController) {

    var nombre by remember { mutableStateOf("") }
    var apellidoPaterno by remember { mutableStateOf("") }
    var apellidoMaterno by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    var confirmPasswordVisible by remember { mutableStateOf(false) }
    
    var rolSeleccionado by remember { mutableStateOf("APRENDIZ") } 
    var codigoAsesorInput by remember { mutableStateOf("") }
    
    var error by remember { mutableStateOf("") }
    var terminosAceptados by remember { mutableStateOf(false) }
    var mostrarDialogoTerminos by remember { mutableStateOf(false) }

    val context = LocalContext.current
    val reproductorAudio: ReproductorAudio = remember { ReproductorAudio(context) }
    val viewModel: AuthViewModel = viewModel<AuthViewModel>()
    val scrollState = rememberScrollState()
    
    val colorNavyFondo = Color(0xFF0F172A)
    val colorAccent = Color(0xFF3B82F6) 
    
    val backgroundGradient = Brush.verticalGradient(
        colors = listOf(
            Color(0xFF0F172A),
            Color(0xFF1E293B),
            Color(0xFF020617)
        )
    )

    if (mostrarDialogoTerminos) {
        AlertDialog(
            onDismissRequest = { mostrarDialogoTerminos = false },
            title = { Text(text = "Términos y Condiciones", fontWeight = FontWeight.Bold, fontSize = 20.sp) },
            text = {
                Text(
                    text = "Este documento es únicamente un ejemplo destinado a verificar el correcto funcionamiento de sistemas. No contiene información real ni compromisos legales.",
                    fontSize = 16.sp,
                    color = Color.DarkGray
                )
            },
            confirmButton = {
                TextButton(onClick = { terminosAceptados = true; mostrarDialogoTerminos = false }) {
                    Text("ACEPTAR", fontWeight = FontWeight.Bold, color = colorAccent)
                }
            }
        )
    }

    DisposableEffect(Unit) {
        onDispose {
            reproductorAudio.detener()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(backgroundGradient)
            .systemBarsPadding(),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            contentAlignment = Alignment.Center
        ) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 480.dp)
                    .wrapContentHeight(),
                shape = RoundedCornerShape(32.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 12.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White)
            ) {
                Column(
                    modifier = Modifier
                        .padding(horizontal = 24.dp, vertical = 24.dp)
                        .verticalScroll(scrollState),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Logo y Título en la misma fila para ahorrar espacio y que ambos suban al hacer scroll
                    Box(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = "Registro",
                            fontSize = 26.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = colorNavyFondo,
                            modifier = Modifier.align(Alignment.BottomStart)
                        )
                        Image(
                            painter = painterResource(id = R.drawable.logotipo),
                            contentDescription = "Logo",
                            modifier = Modifier
                                .size(60.dp)
                                .align(Alignment.TopEnd)
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Selector de Rol Moderno (Pill Selector)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(44.dp)
                            .clip(CircleShape)
                            .background(Color(0xFFF1F5F9))
                            .padding(4.dp)
                    ) {
                        val modifierAprendiz = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .clip(CircleShape)
                            .background(if (rolSeleccionado == "APRENDIZ") colorNavyFondo else Color.Transparent)
                            .clickable { rolSeleccionado = "APRENDIZ" }
                        
                        Box(modifier = modifierAprendiz, contentAlignment = Alignment.Center) {
                            Text(
                                "Aprendiz",
                                fontWeight = FontWeight.Bold,
                                color = if (rolSeleccionado == "APRENDIZ") Color.White else Color.Gray,
                                fontSize = 14.sp
                            )
                        }
                        
                        val modifierAsesor = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .clip(CircleShape)
                            .background(if (rolSeleccionado == "ASESOR") colorNavyFondo else Color.Transparent)
                            .clickable { rolSeleccionado = "ASESOR" }

                        Box(modifier = modifierAsesor, contentAlignment = Alignment.Center) {
                            Text(
                                "Asesor",
                                fontWeight = FontWeight.Bold,
                                color = if (rolSeleccionado == "ASESOR") Color.White else Color.Gray,
                                fontSize = 14.sp
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Campos de texto con más espacio entre ellos ( breathing room )
                    if (rolSeleccionado == "APRENDIZ") {
                        OutlinedTextField(
                            value = codigoAsesorInput,
                            onValueChange = { if (it.length <= 6) codigoAsesorInput = it },
                            label = { Text("Código de Asesor") },
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Next),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = colorAccent,
                                unfocusedBorderColor = Color(0xFFE2E8F0)
                            )
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                    }

                    OutlinedTextField(
                        value = nombre,
                        onValueChange = { nombre = it },
                        label = { Text("Nombre(s)") },
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = colorAccent,
                            unfocusedBorderColor = Color(0xFFE2E8F0)
                        )
                    )
                    
                    Spacer(modifier = Modifier.height(10.dp))

                    // Apellidos en una sola fila para ahorrar espacio vertical y que no se vea amontonado
                    Row(modifier = Modifier.fillMaxWidth()) {
                        OutlinedTextField(
                            value = apellidoPaterno,
                            onValueChange = { apellidoPaterno = it },
                            label = { Text("Ap. Paterno") },
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.weight(1f),
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = colorAccent,
                                unfocusedBorderColor = Color(0xFFE2E8F0)
                            )
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        OutlinedTextField(
                            value = apellidoMaterno,
                            onValueChange = { apellidoMaterno = it },
                            label = { Text("Ap. Materno") },
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.weight(1f),
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = colorAccent,
                                unfocusedBorderColor = Color(0xFFE2E8F0)
                            )
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    OutlinedTextField(
                        value = email,
                        onValueChange = { email = it },
                        label = { Text("Correo Electrónico") },
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = colorAccent,
                            unfocusedBorderColor = Color(0xFFE2E8F0)
                        )
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    OutlinedTextField(
                        value = password,
                        onValueChange = { password = it },
                        label = { Text("Contraseña") },
                        visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                        trailingIcon = {
                            val icon = if (passwordVisible) Icons.Filled.Visibility else Icons.Filled.VisibilityOff
                            IconButton(onClick = { passwordVisible = !passwordVisible }) { 
                                Icon(imageVector = icon, contentDescription = null, tint = Color.Gray) 
                            }
                        },
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = colorAccent,
                            unfocusedBorderColor = Color(0xFFE2E8F0)
                        )
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    OutlinedTextField(
                        value = confirmPassword,
                        onValueChange = { confirmPassword = it },
                        label = { Text("Confirmar") },
                        visualTransformation = if (confirmPasswordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                        trailingIcon = {
                            val icon = if (confirmPasswordVisible) Icons.Filled.Visibility else Icons.Filled.VisibilityOff
                            IconButton(onClick = { confirmPasswordVisible = !confirmPasswordVisible }) { 
                                Icon(imageVector = icon, contentDescription = null, tint = Color.Gray) 
                            }
                        },
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = colorAccent,
                            unfocusedBorderColor = Color(0xFFE2E8F0)
                        )
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { mostrarDialogoTerminos = true }
                    ) {
                        Checkbox(
                            checked = terminosAceptados, 
                            onCheckedChange = { mostrarDialogoTerminos = true }, 
                            colors = CheckboxDefaults.colors(checkedColor = colorAccent)
                        )
                        Text(
                            text = "Acepto términos y condiciones", 
                            fontSize = 13.sp, 
                            fontWeight = FontWeight.Medium,
                            color = if (terminosAceptados) colorAccent else Color.Gray
                        )
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    Button(
                        modifier = Modifier.fillMaxWidth().height(54.dp),
                        shape = RoundedCornerShape(16.dp),
                        enabled = terminosAceptados,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = colorNavyFondo,
                            disabledContainerColor = colorNavyFondo.copy(alpha = 0.3f)
                        ),
                        onClick = {
                            if (nombre.isEmpty() || apellidoPaterno.isEmpty() || email.isEmpty() || password.isEmpty()) {
                                error = "Completa los campos obligatorios"
                            } else if (password != confirmPassword) {
                                error = "Las contraseñas no coinciden"
                            } else if (rolSeleccionado == "APRENDIZ" && codigoAsesorInput.length < 6) {
                                error = "El código de asesor debe tener 6 dígitos"
                            } else {
                                val nombreCompleto = "$nombre $apellidoPaterno $apellidoMaterno".trim()
                                val codigoFinal = if(rolSeleccionado == "ASESOR") "" else codigoAsesorInput
                                viewModel.registrar(nombreCompleto, email, password, rolSeleccionado, codigoFinal) { exito, m ->
                                    if (exito) navController.navigate("login") { popUpTo("registro") { inclusive = true } }
                                    else error = m ?: "Error al registrar"
                                }
                            }
                        }
                    ) {
                        Text("CREAR CUENTA", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = Color.White)
                    }

                    if (error.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(text = error, color = MaterialTheme.colorScheme.error, fontSize = 12.sp)
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    TextButton(onClick = { navController.navigate("login") }) {
                        Text("¿Ya tienes cuenta? Inicia sesión", color = Color.Gray, fontSize = 13.sp)
                    }
                }
            }
        }

        // CAPA DE BLOQUEO: Impide interacción mientras se reproduce audio
        if (reproductorAudio.estaReproduciendo) {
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
