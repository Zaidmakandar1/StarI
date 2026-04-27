package com.example.inventory.ui.auth

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.example.inventory.InventoryTopAppBar
import com.example.inventory.R
import com.example.inventory.ui.navigation.NavigationDestination
import com.google.firebase.FirebaseException
import com.google.firebase.auth.FirebaseAuth
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.Lock
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

object AuthDestination : NavigationDestination {
    override val route = "auth"
    override val titleRes: Int = R.string.app_name
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AuthScreen(
    onAuthSuccess: () -> Unit,
    onGoogleAuthClick: () -> Unit,
    onOtpAuthClick: () -> Unit,
    onRecaptchaConfigMissing: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var isLoginMode by rememberSaveable { mutableStateOf(true) }
    var email by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }
    var message by rememberSaveable { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(false) }

    val auth = remember { FirebaseAuth.getInstance() }
    val scope = rememberCoroutineScope()

    fun validateInput(): Boolean {
        if (email.isBlank() || password.isBlank()) {
            message = "Email and password are required"
            return false
        }
        if (password.length < 6) {
            message = "Password must be at least 6 characters"
            return false
        }
        return true
    }

    Scaffold(
        modifier = modifier,
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            InventoryTopAppBar(
                title = if (isLoginMode) "Welcome Back" else "Create Account",
                canNavigateBack = false,
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .padding(16.dp)
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(
                            MaterialTheme.colorScheme.background,
                            MaterialTheme.colorScheme.surface.copy(alpha = 0.45f),
                        )
                    )
                ),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Spacer(modifier = Modifier.height(8.dp))
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = MaterialTheme.colorScheme.primaryContainer,
                modifier = Modifier.size(72.dp).align(Alignment.CenterHorizontally),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text("SI", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onPrimaryContainer)
                }
            }
            Text(
                text = "StarI Optics",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.align(Alignment.CenterHorizontally),
            )
            Text(
                text = "Premium eye care experience",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.align(Alignment.CenterHorizontally),
            )
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.9f)),
                elevation = CardDefaults.cardElevation(defaultElevation = 6.dp),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    OutlinedTextField(
                        value = email,
                        onValueChange = { email = it },
                        label = { Text("Email") },
                        leadingIcon = { Icon(Icons.Outlined.Email, contentDescription = "Email") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        enabled = !isLoading,
                    )
                    OutlinedTextField(
                        value = password,
                        onValueChange = { password = it },
                        label = { Text("Password") },
                        leadingIcon = { Icon(Icons.Outlined.Lock, contentDescription = "Password") },
                        singleLine = true,
                        visualTransformation = PasswordVisualTransformation(),
                        modifier = Modifier.fillMaxWidth(),
                        enabled = !isLoading,
                    )

                    if (message.isNotBlank()) {
                        Text(
                            text = message,
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodySmall,
                        )
                    }

                    Button(
                        onClick = {
                            if (!validateInput()) return@Button
                            scope.launch {
                                isLoading = true
                                message = ""
                                try {
                                    if (isLoginMode) {
                                        auth.signInWithEmailAndPassword(email.trim(), password).await()
                                    } else {
                                        auth.createUserWithEmailAndPassword(email.trim(), password).await()
                                    }
                                    onAuthSuccess()
                                } catch (e: FirebaseException) {
                                    val rawMessage = e.message.orEmpty()
                                    if (rawMessage.contains("CONFIGURATION_NOT_FOUND", ignoreCase = true)) {
                                        message = "Firebase reCAPTCHA is not configured for this app. Continuing in dev session mode."
                                        onRecaptchaConfigMissing()
                                    } else {
                                        message = if (rawMessage.isNotBlank()) rawMessage else "Authentication failed"
                                    }
                                } catch (e: Exception) {
                                    message = e.message ?: "Authentication failed"
                                } finally {
                                    isLoading = false
                                }
                            }
                        },
                        enabled = !isLoading,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp),
                    ) {
                        if (isLoading) {
                            CircularProgressIndicator(
                                modifier = Modifier.padding(2.dp),
                                strokeWidth = 2.dp,
                            )
                        } else {
                            Text(if (isLoginMode) "Login" else "Create Account")
                        }
                    }

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        OutlinedButton(
                            onClick = onGoogleAuthClick,
                            enabled = !isLoading,
                            modifier = Modifier.weight(1f),
                        ) {
                            Text("Google")
                        }

                        OutlinedButton(
                            onClick = onOtpAuthClick,
                            enabled = !isLoading,
                            modifier = Modifier.weight(1f),
                        ) {
                            Text("OTP")
                        }
                    }
                }
            }

            if (isLoginMode) {
                TextButton(
                    onClick = {
                        if (email.isBlank()) {
                            message = "Enter your email first"
                            return@TextButton
                        }
                        scope.launch {
                            isLoading = true
                            message = ""
                            try {
                                auth.sendPasswordResetEmail(email.trim()).await()
                                message = "Password reset email sent"
                            } catch (e: Exception) {
                                message = e.message ?: "Unable to send reset email"
                            } finally {
                                isLoading = false
                            }
                        }
                    },
                    enabled = !isLoading,
                ) {
                    Text("Forgot Password?")
                }
            }

            TextButton(
                onClick = {
                    isLoginMode = !isLoginMode
                    message = ""
                },
                enabled = !isLoading,
            ) {
                Text(
                    if (isLoginMode) "New user? Create an account" else "Already have an account? Login"
                )
            }
        }
    }
}
