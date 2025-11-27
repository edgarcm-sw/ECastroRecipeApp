package com.pjasoft.recipeapp.ui.Screens.Auth

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.CreationExtras
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.pjasoft.recipeapp.ui.Screens.HomeScreenRoute
import com.pjasoft.recipeapp.ui.Screens.RegisterScreenRoute
import com.pjasoft.recipeapp.ui.viewModels.AuthViewModel
import kotlin.reflect.KClass

@Composable
fun RegisterScreen(navController: NavController) {
    val colors = MaterialTheme.colorScheme
    val viewModel: AuthViewModel = viewModel(
        factory = object : ViewModelProvider.Factory {
            override fun <T : ViewModel> create(modelClass: KClass<T>, extras: CreationExtras): T {
                return AuthViewModel() as T
            }
        }
    )

    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var errorMessage by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.background)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .clip(RoundedCornerShape(bottomStart = 50.dp, bottomEnd = 50.dp))
                    .background(colors.primary)
            )
            Spacer(modifier = Modifier.weight(2f))
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.Center)
                .height(600.dp)
                .padding(horizontal = 24.dp)
                .shadow(10.dp, RoundedCornerShape(20.dp))
                .clip(RoundedCornerShape(20.dp))
                .background(colors.surface)
                .padding(vertical = 20.dp, horizontal = 20.dp),
            verticalArrangement = Arrangement.SpaceAround,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "Crear cuenta",
                fontWeight = FontWeight.Bold,
                fontSize = 30.sp,
                color = colors.onSurface
            )

            OutlinedTextField(
                modifier = Modifier.fillMaxWidth(),
                value = name,
                shape = CircleShape,
                onValueChange = {
                    name = it
                    errorMessage = ""
                },
                singleLine = true,
                placeholder = { Text("Nombre") },
                enabled = !isLoading,
                isError = errorMessage.isNotEmpty() && name.isBlank()
            )

            OutlinedTextField(
                modifier = Modifier.fillMaxWidth(),
                value = email,
                shape = CircleShape,
                onValueChange = {
                    email = it
                    errorMessage = ""
                },
                singleLine = true,
                placeholder = { Text("Correo Electrónico") },
                enabled = !isLoading,
                isError = errorMessage.isNotEmpty() && email.isBlank()
            )

            OutlinedTextField(
                modifier = Modifier.fillMaxWidth(),
                value = password,
                shape = CircleShape,
                onValueChange = {
                    password = it
                    errorMessage = ""
                },
                singleLine = true,
                placeholder = { Text("Contraseña") },
                visualTransformation = PasswordVisualTransformation(),
                enabled = !isLoading,
                isError = errorMessage.isNotEmpty() && password.isBlank()
            )

            OutlinedTextField(
                modifier = Modifier.fillMaxWidth(),
                value = confirmPassword,
                shape = CircleShape,
                onValueChange = {
                    confirmPassword = it
                    errorMessage = ""
                },
                singleLine = true,
                placeholder = { Text("Confirmar contraseña") },
                visualTransformation = PasswordVisualTransformation(),
                enabled = !isLoading,
                isError = errorMessage.isNotEmpty() && confirmPassword.isBlank()
            )

            // Mensaje de error
            if (errorMessage.isNotEmpty()) {
                Text(
                    text = errorMessage,
                    color = colors.error,
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }

            Button(
                onClick = {
                    println("🔵 Botón Registrarse presionado")
                    println("📝 Datos: name=$name, email=$email")

                    // Validaciones
                    when {
                        name.isBlank() || email.isBlank() ||
                                password.isBlank() || confirmPassword.isBlank() -> {
                            errorMessage = "Todos los campos son obligatorios"
                            println("❌ Campos vacíos")
                        }
                        password != confirmPassword -> {
                            errorMessage = "Las contraseñas no coinciden"
                            println("❌ Contraseñas no coinciden")
                        }
                        password.length < 6 -> {
                            errorMessage = "La contraseña debe tener al menos 6 caracteres"
                            println("❌ Contraseña muy corta")
                        }
                        else -> {
                            println("✅ Validaciones pasadas, llamando a register()")
                            errorMessage = ""
                            isLoading = true

                            viewModel.register(
                                name = name,
                                email = email,
                                password = password
                            ) { result, message ->
                                isLoading = false
                                println("📥 Respuesta del servidor: result=$result, message=$message")

                                if (result) {
                                    println("✅ Registro exitoso, navegando a HomeScreen")
                                    navController.navigate(HomeScreenRoute) {
                                        popUpTo(RegisterScreenRoute) {
                                            inclusive = true
                                        }
                                    }
                                } else {
                                    println("❌ Error en registro: $message")
                                    errorMessage = message
                                }
                            }
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                enabled = !isLoading
            ) {
                if (isLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        color = colors.onPrimary,
                        strokeWidth = 2.dp
                    )
                } else {
                    Text("Registrarse")
                }
            }
        }
    }
}