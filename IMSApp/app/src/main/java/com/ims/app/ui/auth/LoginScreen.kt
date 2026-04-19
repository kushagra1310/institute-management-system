package com.ims.app.ui.auth

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.*
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.ims.app.data.repository.AuthRepository
import com.ims.app.ui.navigation.Screen
import com.ims.app.ui.theme.*

@Composable
fun LoginScreen(authRepo: AuthRepository, navController: NavController) {
    val vm: AuthViewModel = viewModel(factory = object : androidx.lifecycle.ViewModelProvider.Factory {
        override fun <T : androidx.lifecycle.ViewModel> create(c: Class<T>): T {
            @Suppress("UNCHECKED_CAST") return AuthViewModel(authRepo) as T
        }
    })
    val state by vm.uiState.collectAsState()
    var passwordVisible by remember { mutableStateOf(false) }

    LaunchedEffect(state.navigateTo) {
        when (state.navigateTo) {
            "TEACHER" -> { navController.navigate(Screen.TeacherDashboard.route) { popUpTo(0) }; vm.clearNavigation() }
            "STUDENT" -> { navController.navigate(Screen.StudentDashboard.route) { popUpTo(0) }; vm.clearNavigation() }
        }
    }

    Column(
        Modifier.fillMaxSize().background(Background).verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            Modifier.fillMaxWidth().height(220.dp)
                .background(Brush.verticalGradient(listOf(PrimaryDark, Primary))),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(Icons.Default.School, null, tint = Color.White, modifier = Modifier.size(56.dp))
                Spacer(Modifier.height(8.dp))
                Text("IMS", style = MaterialTheme.typography.headlineLarge, color = Color.White)
                Text("Institute Management System", style = MaterialTheme.typography.bodyMedium, color = Color.White.copy(0.85f))
            }
        }

        Card(
            Modifier.fillMaxWidth().padding(24.dp),
            shape = RoundedCornerShape(20.dp),
            elevation = CardDefaults.cardElevation(4.dp),
            colors = CardDefaults.cardColors(containerColor = SurfaceColor)
        ) {
            Column(Modifier.padding(24.dp), verticalArrangement = Arrangement.spacedBy(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Text("Login", style = MaterialTheme.typography.headlineMedium)

                OutlinedTextField(
                    value = state.email, onValueChange = vm::onEmailChange,
                    label = { Text("Email") }, modifier = Modifier.fillMaxWidth(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                    singleLine = true, shape = RoundedCornerShape(12.dp)
                )

                OutlinedTextField(
                    value = state.password, onValueChange = vm::onPasswordChange,
                    label = { Text("Password") }, modifier = Modifier.fillMaxWidth(),
                    visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    trailingIcon = {
                        IconButton(onClick = { passwordVisible = !passwordVisible }) {
                            Icon(if (passwordVisible) Icons.Default.Visibility else Icons.Default.VisibilityOff, null)
                        }
                    },
                    singleLine = true, shape = RoundedCornerShape(12.dp)
                )

                Text("Forgot Password?", style = MaterialTheme.typography.labelMedium, color = Primary, modifier = Modifier.align(Alignment.End).clickable { })

                if (state.error != null) {
                    Text(state.error!!, color = ErrorColor, style = MaterialTheme.typography.bodyMedium)
                }

                Button(
                    onClick = vm::login,
                    enabled = state.email.isNotBlank() && state.password.isNotBlank() && !state.isLoading,
                    modifier = Modifier.fillMaxWidth().height(52.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Primary)
                ) {
                    if (state.isLoading) CircularProgressIndicator(Modifier.size(20.dp), color = Color.White, strokeWidth = 2.dp)
                    else Text("Login", style = MaterialTheme.typography.titleMedium, color = Color.White)
                }

                HorizontalDivider()
                Text("Demo — Teacher: ananya@ims.edu / teacher123", style = MaterialTheme.typography.labelSmall)
                Text("Demo — Student: aarav@ims.edu / student123", style = MaterialTheme.typography.labelSmall)
            }
        }
    }
}
