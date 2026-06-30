package com.example.aprendizajelectura.presentacion.vista

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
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
import androidx.compose.ui.zIndex
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.ui.platform.LocalContext
import androidx.compose.foundation.Image
import androidx.compose.ui.res.painterResource
import com.example.aprendizajelectura.R
import com.example.aprendizajelectura.utilidades.ReproductorAudio
import com.example.aprendizajelectura.presentacion.viewmodel.AuthViewModel

@Composable
fun PantallaLogin(navController: NavController) {

    val context = LocalContext.current
    val reproductor: ReproductorAudio = remember { ReproductorAudio(context) }

    LaunchedEffect(Unit) {
        reproductor.reproducir("inicio_sesion", esInstruccion = true)
    }

    DisposableEffect(Unit) {
        onDispose {
            reproductor.detener()
        }
    }

    val colorNavyFondo = Color(0xFF0F172A)
    val colorSlateBorde = Color(0xFF334155)
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf("") }

    val viewModel: AuthViewModel = viewModel<AuthViewModel>()
    val scrollState = rememberScrollState()

    val backgroundGradient = Brush.verticalGradient(
        colors = listOf(
            Color(0xFF0F172A), // Slate 900
            Color(0xFF1E293B), // Slate 800
            Color(0xFF020617)  // Black-Navy
        )
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(backgroundGradient),
        contentAlignment = Alignment.Center
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth(0.8f) // Reducido de 0.85f a 0.8f para hacerlo más estrecho
                .padding(vertical = 16.dp)
                .verticalScroll(scrollState),
            shape = RoundedCornerShape(32.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 12.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White)
        ) {

            Column(
                modifier = Modifier
                    .padding(horizontal = 20.dp, vertical = 20.dp) // Reducido padding interno
            ) {

                Image(
                    painter = painterResource(id = R.drawable.logotipo),
                    contentDescription = "Logotipo de Aprendizaje Lectura",
                    modifier = Modifier
                        .size(180.dp) // Logo más grande
                        .align(Alignment.CenterHorizontally)
                )

                Spacer(modifier = Modifier.height(16.dp))

                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it.replace("\n", "") },
                    label = { Text("Correo") },
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = colorNavyFondo,
                        unfocusedBorderColor = colorSlateBorde,
                        focusedLabelColor = colorNavyFondo
                    ),
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Email,
                        imeAction = ImeAction.Next
                    )
                )

                Spacer(modifier = Modifier.height(14.dp))

                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it.replace("\n", "") },
                    label = { Text("Contraseña") },
                    visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                    trailingIcon = {
                        val icon = if (passwordVisible) Icons.Filled.Visibility else Icons.Filled.VisibilityOff
                        IconButton(onClick = { passwordVisible = !passwordVisible }) {
                            Icon(imageVector = icon, contentDescription = "Toggle password visibility")
                        }
                    },
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = colorNavyFondo,
                        unfocusedBorderColor = colorSlateBorde,
                        focusedLabelColor = colorNavyFondo
                    ),
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Password,
                        imeAction = ImeAction.Done
                    )
                )

                Spacer(modifier = Modifier.height(24.dp))

                Button(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF0F172A),
                        disabledContainerColor = Color.LightGray
                    ),
                    elevation = ButtonDefaults.buttonElevation(defaultElevation = 4.dp),
                    onClick = {

                        if (email.isEmpty() || password.isEmpty()) {
                            error = "Completa todos los campos"
                        } else {
                            viewModel.login(
                                email,
                                password
                            ) { exito, rol ->
                                if (exito) {
                                    if (rol == "ASESOR") {
                                        navController.navigate("pantalla_asesor") {
                                            popUpTo("login") { inclusive = true }
                                        }
                                    } else {
                                        navController.navigate("menu") {
                                            popUpTo("login") { inclusive = true }
                                        }
                                    }
                                } else {
                                    error = "Correo o contraseña incorrectos"
                                }
                            }
                        }

                    }
                ) {
                    Text(
                        "Iniciar sesión",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                TextButton(
                    modifier = Modifier.align(Alignment.CenterHorizontally),
                    onClick = {
                        navController.navigate("registro")
                    }
                ) {
                    Text("¿No tienes cuenta? Regístrate aquí", color = Color(0xFF1E293B), fontWeight = FontWeight.SemiBold)
                }

                if (error.isNotEmpty()) {

                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = error,
                        color = MaterialTheme.colorScheme.error,
                        modifier = Modifier.align(Alignment.CenterHorizontally)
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
