package com.vetclinic.app.ui.screens.auth

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.vetclinic.app.ui.components.PrimaryButton
import com.vetclinic.app.ui.components.ScreenHeader
import com.vetclinic.app.ui.components.VetTextField
import com.vetclinic.app.ui.theme.VetColors

private val emailRegex = Regex("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$")

/**
 * Recuperar contraseña en 3 pasos:
 *  1. escribir el correo  -> la app manda un codigo de 6 digitos como notificacion
 *  2. escribir el codigo y la nueva contraseña
 *  3. listo
 * (no hay servidor de correo, la notificacion simula el email)
 */
@Composable
fun ForgotPasswordScreen(
    codeSent: Boolean = false,
    passwordChanged: Boolean = false,
    errorMessage: String? = null,
    onBack: () -> Unit = {},
    onSendCode: (email: String) -> Unit = {},
    onResetPassword: (email: String, code: String, newPassword: String) -> Unit = { _, _, _ -> },
    onUseDifferentEmail: () -> Unit = {},
    onBackToLogin: () -> Unit = {}
) {
    var email by rememberSaveable { mutableStateOf("") }
    var code by rememberSaveable { mutableStateOf("") }
    var newPassword by rememberSaveable { mutableStateOf("") }
    var confirmPassword by rememberSaveable { mutableStateOf("") }
    var localError by remember { mutableStateOf<String?>(null) }

    val shownError = localError ?: errorMessage

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .fillMaxSize()
            .background(VetColors.Background)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 24.dp)
    ) {
        ScreenHeader(title = "Forgot password", onBack = onBack)

        Spacer(Modifier.height(36.dp))

        Box(
            modifier = Modifier
                .size(84.dp)
                .clip(CircleShape)
                .background(if (passwordChanged) VetColors.Mint else VetColors.Accent),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = when {
                    passwordChanged -> Icons.Filled.CheckCircle
                    codeSent -> Icons.Filled.Lock
                    else -> Icons.Filled.Email
                },
                contentDescription = null,
                tint = if (passwordChanged) VetColors.Background else Color.White,
                modifier = Modifier.size(40.dp)
            )
        }

        Spacer(Modifier.height(24.dp))
        Text(
            text = when {
                passwordChanged -> "Password updated"
                codeSent -> "Enter your code"
                else -> "Reset your password"
            },
            color = Color.White,
            fontSize = 26.sp,
            fontWeight = FontWeight.ExtraBold
        )
        Spacer(Modifier.height(8.dp))
        Text(
            text = when {
                passwordChanged -> "You can now sign in with your new password"
                codeSent -> "We sent a 6-digit code to\n${email.trim()}\nCheck your notifications"
                else -> "Enter the email linked to your account and we'll send you a code to create a new password"
            },
            color = VetColors.TextSecondary,
            fontSize = 14.sp,
            textAlign = TextAlign.Center
        )

        Spacer(Modifier.height(32.dp))

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .background(VetColors.Surface)
                .padding(horizontal = 20.dp, vertical = 24.dp)
        ) {
            when {
                // Paso 3: listo
                passwordChanged -> {
                    PrimaryButton(text = "Back to sign in", onClick = onBackToLogin)
                }

                // Paso 2: codigo + nueva contraseña
                codeSent -> {
                    VetTextField(
                        value = code,
                        onValueChange = { input ->
                            code = input.filter { it.isDigit() }.take(6)
                            localError = null
                        },
                        label = "Code",
                        placeholder = "6 digits",
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                    )
                    Spacer(Modifier.height(14.dp))
                    VetTextField(
                        value = newPassword,
                        onValueChange = {
                            newPassword = it
                            localError = null
                        },
                        label = "New password",
                        placeholder = "At least 6 characters",
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                        visualTransformation = PasswordVisualTransformation()
                    )
                    Spacer(Modifier.height(14.dp))
                    VetTextField(
                        value = confirmPassword,
                        onValueChange = {
                            confirmPassword = it
                            localError = null
                        },
                        label = "Confirm password",
                        placeholder = "Repeat the password",
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                        visualTransformation = PasswordVisualTransformation()
                    )

                    shownError?.let {
                        Spacer(Modifier.height(10.dp))
                        Text(it, color = VetColors.AccentSoft, fontSize = 13.sp)
                    }

                    Spacer(Modifier.height(24.dp))
                    PrimaryButton(
                        text = "Change password",
                        onClick = {
                            localError = when {
                                code.length != 6 -> "The code has 6 digits"
                                newPassword.length < 6 -> "Use at least 6 characters"
                                newPassword != confirmPassword -> "Passwords don't match"
                                else -> null
                            }
                            if (localError == null) {
                                onResetPassword(email.trim(), code, newPassword)
                            }
                        }
                    )
                    Spacer(Modifier.height(12.dp))
                    Row(
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "Resend code",
                            color = VetColors.Mint,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier
                                .clickable { onSendCode(email.trim()) }
                                .padding(8.dp)
                        )
                        Text(
                            text = "Use a different email",
                            color = VetColors.Mint,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier
                                .clickable {
                                    code = ""
                                    newPassword = ""
                                    confirmPassword = ""
                                    onUseDifferentEmail()
                                }
                                .padding(8.dp)
                        )
                    }
                }

                // Paso 1: correo
                else -> {
                    VetTextField(
                        value = email,
                        onValueChange = {
                            email = it
                            localError = null
                        },
                        label = "Email",
                        placeholder = "name@email.com",
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email)
                    )

                    shownError?.let {
                        Spacer(Modifier.height(10.dp))
                        Text(it, color = VetColors.AccentSoft, fontSize = 13.sp)
                    }

                    Spacer(Modifier.height(24.dp))
                    PrimaryButton(
                        text = "Send code",
                        onClick = {
                            if (emailRegex.matches(email.trim())) {
                                onSendCode(email.trim())
                            } else {
                                localError = "Please enter a valid email address."
                            }
                        }
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true, widthDp = 390, heightDp = 844)
@Composable
fun ForgotPasswordScreenPreview() {
    ForgotPasswordScreen()
}