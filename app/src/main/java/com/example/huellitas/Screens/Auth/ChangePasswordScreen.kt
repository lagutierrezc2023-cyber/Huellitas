package com.vetclinic.app.ui.screens.auth

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.vetclinic.app.ui.components.PrimaryButton
import com.vetclinic.app.ui.components.ScreenHeader
import com.vetclinic.app.ui.components.VetTextField
import com.vetclinic.app.ui.theme.VetColors

// Cambiar contraseña desde Ajustes (el usuario ya inicio sesion)
@Composable
fun ChangePasswordScreen(
    errorMessage: String? = null,
    onBack: () -> Unit = {},
    onSave: (currentPassword: String, newPassword: String) -> Unit = { _, _ -> }
) {
    var current by remember { mutableStateOf("") }
    var newPassword by remember { mutableStateOf("") }
    var confirm by remember { mutableStateOf("") }
    var localError by remember { mutableStateOf<String?>(null) }

    val shownError = localError ?: errorMessage

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(VetColors.Background)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 24.dp)
    ) {
        ScreenHeader(title = "Change password", onBack = onBack)

        Spacer(Modifier.height(24.dp))

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .background(VetColors.Surface)
                .padding(horizontal = 20.dp, vertical = 24.dp)
        ) {
            VetTextField(
                value = current,
                onValueChange = {
                    current = it
                    localError = null
                },
                label = "Current password",
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                visualTransformation = PasswordVisualTransformation()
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
                value = confirm,
                onValueChange = {
                    confirm = it
                    localError = null
                },
                label = "Confirm new password",
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                visualTransformation = PasswordVisualTransformation()
            )

            shownError?.let {
                Spacer(Modifier.height(10.dp))
                Text(it, color = VetColors.AccentSoft, fontSize = 13.sp)
            }

            Spacer(Modifier.height(24.dp))
            PrimaryButton(
                text = "Save",
                onClick = {
                    localError = when {
                        current.isBlank() -> "Enter your current password"
                        newPassword.length < 6 -> "Use at least 6 characters"
                        newPassword != confirm -> "Passwords don't match"
                        else -> null
                    }
                    if (localError == null) onSave(current, newPassword)
                }
            )
        }
    }
}

@Preview(showBackground = true, widthDp = 390, heightDp = 844)
@Composable
fun ChangePasswordScreenPreview() {
    ChangePasswordScreen()
}