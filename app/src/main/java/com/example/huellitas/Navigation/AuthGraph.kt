package com.vetclinic.app.navigation

import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.example.huellitas.data.entity.UserRole
import com.example.huellitas.viewmodel.AppViewModelProvider
import com.example.huellitas.viewmodel.AuthViewModel
import com.example.huellitas.viewmodel.PetViewModel
import com.vetclinic.app.ui.screens.auth.ForgotPasswordScreen
import com.vetclinic.app.ui.screens.auth.LoginScreen
import com.vetclinic.app.ui.screens.auth.RegisterOwnerScreen
import com.vetclinic.app.ui.screens.auth.SplashScreen
import com.vetclinic.app.ui.screens.common.ProfileScreen
import com.vetclinic.app.ui.screens.common.SettingsScreen
import com.vetclinic.app.ui.screens.veterinary.OwnerDetailScreen
import com.vetclinic.app.ui.screens.veterinary.OwnerListScreen
import com.vetclinic.app.ui.screens.veterinary.OwnerSummary

fun NavGraphBuilder.authGraph(navController: NavHostController) {

    composable(Routes.SPLASH) {
        val vm: AuthViewModel = viewModel(factory = AppViewModelProvider.Factory)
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
        val vm: AuthViewModel = viewModel(factory = AppViewModelProvider.Factory)
        val error by vm.message.collectAsStateWithLifecycle()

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
        val vm: AuthViewModel = viewModel(factory = AppViewModelProvider.Factory)
        val error by vm.message.collectAsStateWithLifecycle()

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

    // no hay servidor para mandar correos, solo muestra la pantalla
    composable(Routes.FORGOT_PASSWORD) {
        ForgotPasswordScreen(
            onBack = { navController.popBackStack() },
            onBackToLogin = { navController.popBackStack() }
        )
    }

    composable(
        route = Routes.PROFILE,
        arguments = listOf(navArgument("isVet") {
            type = NavType.BoolType
            defaultValue = false
        })
    ) { entry ->
        val vm: AuthViewModel = viewModel(factory = AppViewModelProvider.Factory)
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
        val vm: AuthViewModel = viewModel(factory = AppViewModelProvider.Factory)
        val user by vm.currentUser.collectAsStateWithLifecycle()

        SettingsScreen(
            userName = user?.fullName ?: "",
            userEmail = user?.email ?: "",
            onBack = { navController.popBackStack() },
            onProfileClick = { navController.navigate(Routes.profile(user?.role == UserRole.VET)) },
            onLogout = {
                vm.logout()
                navController.irAlLogin()
            }
        )
    }

    // la lista de dueños viene de PetViewModel (de juju)
    composable(Routes.OWNER_LIST) {
        val vm: PetViewModel = viewModel(factory = AppViewModelProvider.Factory)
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

        OwnerDetailScreen(
            ownerName = ownerName,
            onBack = { navController.popBackStack() },
            onPetClick = { petName, petBreed ->
                navController.navigate(Routes.newConsultation(petName, petBreed, ownerName))
            }
        )
    }
}

private fun NavHostController.irAlLogin() {
    navigate(Routes.LOGIN) {
        popUpTo(graph.id) { inclusive = true }
    }
}