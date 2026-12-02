package com.vetclinic.app.navigation

import android.Manifest
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.example.huellitas.data.entity.UserRole
import com.example.huellitas.utils.CodeNotifier
import com.example.huellitas.viewmodel.AuthViewModel
import com.example.huellitas.viewmodel.rememberViewModelFactory
import com.vetclinic.app.ui.screens.auth.ChangePasswordScreen
import com.vetclinic.app.ui.screens.auth.ForgotPasswordScreen
import com.vetclinic.app.ui.screens.auth.LoginScreen
import com.vetclinic.app.ui.screens.auth.RegisterOwnerScreen
import com.vetclinic.app.ui.screens.auth.SplashScreen
import com.vetclinic.app.ui.screens.common.ProfileScreen
import com.vetclinic.app.ui.screens.common.SettingsScreen
import com.vetclinic.app.ui.screens.veterinary.OwnerDetailInfo
import com.vetclinic.app.ui.screens.veterinary.OwnerDetailScreen
import com.vetclinic.app.ui.screens.veterinary.OwnerListScreen
import com.vetclinic.app.ui.screens.veterinary.OwnerPetInfo
import com.vetclinic.app.ui.screens.veterinary.OwnerSummary
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

fun NavGraphBuilder.authGraph(navController: NavHostController) {

    composable(Routes.SPLASH) {
        val vm: AuthViewModel = viewModel(factory = rememberViewModelFactory())
        SplashScreen(
            onFinished = {
                // si ya habia sesion entra directo
                val destino = when (vm.savedRole) {
                    UserRole.VET -> Routes.DASHBOARD
                    UserRole.OWNER -> Routes.HOME
                    else -> Routes.LOGIN
                }
                navController.navigate(destino) {
                    popUpTo(Routes.SPLASH) { inclusive = true }
                }
            }
        )
    }

    composable(Routes.LOGIN) {
        val vm: AuthViewModel = viewModel(factory = rememberViewModelFactory())
        val error by vm.error.collectAsStateWithLifecycle()

        LoginScreen(
            errorMessage = error,
            onLogin = { email, password ->
                vm.login(email, password) { role ->
                    val destino = if (role == UserRole.VET) Routes.DASHBOARD else Routes.HOME
                    navController.navigate(destino) {
                        popUpTo(Routes.LOGIN) { inclusive = true }
                    }
                }
            },
            onForgotPassword = { navController.navigate(Routes.FORGOT_PASSWORD) },
            onRegister = { navController.navigate(Routes.REGISTER_OWNER) }
        )
    }

    composable(Routes.REGISTER_OWNER) {
        val vm: AuthViewModel = viewModel(factory = rememberViewModelFactory())
        val error by vm.error.collectAsStateWithLifecycle()

        RegisterOwnerScreen(
            externalError = error,
            onBack = { navController.popBackStack() },
            onRegister = { name, email, phone, password ->
                vm.register(name, email, phone, password) {
                    navController.navigate(Routes.HOME) {
                        popUpTo(Routes.LOGIN) { inclusive = true }
                    }
                }
            },
            onSignIn = { navController.popBackStack() }
        )
    }

    // recuperar contraseña: no hay servidor de correo,
    // el codigo llega como notificacion del telefono (simula el email)
    composable(Routes.FORGOT_PASSWORD) {
        val context = LocalContext.current
        val vm: AuthViewModel = viewModel(factory = rememberViewModelFactory())
        val error by vm.error.collectAsStateWithLifecycle()
        val codeSent by vm.codeSent.collectAsStateWithLifecycle()
        val passwordChanged by vm.passwordChanged.collectAsStateWithLifecycle()

        // pide el codigo y lo muestra; si no hay permiso de notificaciones lo muestra en un Toast
        val sendCode: (String) -> Unit = { email ->
            vm.requestPasswordReset(email) { code ->
                val shown = CodeNotifier.showCode(context, email, code)
                if (!shown) {
                    Toast.makeText(context, "Your code is $code", Toast.LENGTH_LONG).show()
                }
            }
        }

        // en Android 13+ se pide permiso de notificaciones antes de mandar el codigo
        var pendingEmail by remember { mutableStateOf("") }
        val permissionLauncher = rememberLauncherForActivityResult(
            ActivityResultContracts.RequestPermission()
        ) { _ -> sendCode(pendingEmail) }

        ForgotPasswordScreen(
            codeSent = codeSent,
            passwordChanged = passwordChanged,
            errorMessage = error,
            onBack = { navController.popBackStack() },
            onSendCode = { email ->
                if (CodeNotifier.needsPermission(context)) {
                    pendingEmail = email
                    permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                } else {
                    sendCode(email)
                }
            },
            onResetPassword = { email, code, newPassword -> vm.resetPassword(email, code, newPassword) },
            onUseDifferentEmail = { vm.restartPasswordReset() },
            onBackToLogin = { navController.popBackStack() }
        )
    }

    // cambiar contraseña desde Ajustes
    composable(Routes.CHANGE_PASSWORD) {
        val context = LocalContext.current
        val vm: AuthViewModel = viewModel(factory = rememberViewModelFactory())
        val error by vm.error.collectAsStateWithLifecycle()

        ChangePasswordScreen(
            errorMessage = error,
            onBack = { navController.popBackStack() },
            onSave = { current, newPassword ->
                vm.changePassword(current, newPassword) {
                    Toast.makeText(context, "Password updated", Toast.LENGTH_SHORT).show()
                    navController.popBackStack()
                }
            }
        )
    }

    composable(
        route = Routes.PROFILE,
        arguments = listOf(navArgument("isVet") {
            type = NavType.BoolType
            defaultValue = false
        })
    ) { entry ->
        val vm: AuthViewModel = viewModel(factory = rememberViewModelFactory())
        val user by vm.currentUser.collectAsStateWithLifecycle()
        val isVet = entry.arguments?.getBoolean("isVet") ?: false

        ProfileScreen(
            isVet = isVet,
            userName = user?.fullName ?: "",
            userEmail = user?.email ?: "",
            onBack = { navController.popBackStack() },
            onSettingsClick = { navController.navigate(Routes.SETTINGS) },
            onNavigate = { i ->
                if (isVet) navController.navigateTab(vetTabRoute(i), Routes.DASHBOARD)
                else navController.navigateTab(ownerTabRoute(i), Routes.HOME)
            },
            onLogout = {
                vm.logout()
                navController.irAlLogin()
            }
        )
    }

    composable(Routes.SETTINGS) {
        val vm: AuthViewModel = viewModel(factory = rememberViewModelFactory())
        val user by vm.currentUser.collectAsStateWithLifecycle()

        SettingsScreen(
            userName = user?.fullName ?: "",
            userEmail = user?.email ?: "",
            onBack = { navController.popBackStack() },
            onProfileClick = { navController.navigate(Routes.profile(user?.role == UserRole.VET)) },
            onChangePassword = { navController.navigate(Routes.CHANGE_PASSWORD) },
            onLogout = {
                vm.logout()
                navController.irAlLogin()
            }
        )
    }

    composable(Routes.OWNER_LIST) {
        val vm: AuthViewModel = viewModel(factory = rememberViewModelFactory())
        val owners by vm.owners.collectAsStateWithLifecycle()

        OwnerListScreen(
            owners = owners.map { OwnerSummary(it.fullName, it.email, it.phone, it.petsCount) },
            onBack = { navController.popBackStack() },
            onOwnerClick = { owner -> navController.navigate(Routes.ownerDetail(owner.name)) }
        )
    }

    composable(
        route = Routes.OWNER_DETAIL,
        arguments = listOf(navArgument("ownerName") {
            type = NavType.StringType
            defaultValue = ""
        })
    ) { entry ->
        val ownerName = entry.arguments?.getString("ownerName") ?: ""
        val context = LocalContext.current
        val vm: AuthViewModel = viewModel(factory = rememberViewModelFactory())
        val data by remember(ownerName) { vm.ownerDetail(ownerName) }.collectAsStateWithLifecycle(initialValue = null)

        // se arma el detalle con lo que viene de la base de datos
        val detail = data?.let { d ->
            OwnerDetailInfo(
                email = d.owner.email.ifBlank { "—" },
                phone = d.owner.phone.ifBlank { "—" },
                address = d.owner.address.ifBlank { "—" },
                clientSince = SimpleDateFormat("MMM yyyy", Locale.ENGLISH).format(Date(d.owner.createdAt)),
                visits = d.owner.visits,
                pets = d.pets.map { OwnerPetInfo(it.name, it.breed.ifBlank { "—" }, it.vaccinesUpToDate) }
            )
        }

        OwnerDetailScreen(
            ownerName = ownerName,
            detail = detail,
            onBack = { navController.popBackStack() },
            onPetClick = { petName, petBreed ->
                navController.navigate(Routes.newConsultation(petName, petBreed, ownerName))
            },
            onCall = {
                // abre el marcador del telefono con el numero del dueño
                val phone = data?.owner?.phone.orEmpty()
                if (phone.isNotBlank()) {
                    context.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:$phone")))
                }
            }
        )
    }
}

private fun NavHostController.irAlLogin() {
    navigate(Routes.LOGIN) {
        popUpTo(graph.id) { inclusive = true }
    }
}