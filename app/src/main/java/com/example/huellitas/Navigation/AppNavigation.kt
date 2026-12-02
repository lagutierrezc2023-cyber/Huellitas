package com.vetclinic.app.navigation

import android.net.Uri
import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.rememberNavController

object Routes {
    const val CHANGE_PASSWORD = "change_password"
    const val SPLASH = "splash"
    const val LOGIN = "login"
    const val FORGOT_PASSWORD = "forgot_password"
    const val REGISTER_OWNER = "register_owner"
    const val SETTINGS = "settings"
    const val PROFILE = "profile?isVet={isVet}"
    const val NOTIFICATIONS = "notifications"

    // dueño
    const val HOME = "home"
    const val MY_PETS = "my_pets"
    const val ADD_PET = "add_pet"
    const val PET_PROFILE = "pet_profile/{petName}"
    const val BOOK_APPOINTMENT = "book_appointment"
    const val MY_APPOINTMENTS = "my_appointments"
    const val MEDICAL_HISTORY = "medical_history?petName={petName}"
    const val VACCINATION_HISTORY = "vaccination_history?petName={petName}"

    // veterinario
    const val DASHBOARD = "dashboard"
    const val PET_LIST = "pet_list"
    const val PET_FORM = "pet_form"
    const val OWNER_LIST = "owner_list"
    const val OWNER_DETAIL = "owner_detail?ownerName={ownerName}"
    const val APPOINTMENT_SCHEDULE = "appointment_schedule"
    const val APPOINTMENT_DETAIL = "appointment_detail/{appointmentId}"
    const val NEW_CONSULTATION = "new_consultation/{petName}/{petBreed}/{ownerName}"
    const val VACCINATION_RECORD = "vaccination_record?petName={petName}&ownerName={ownerName}"

    fun profile(isVet: Boolean) = "profile?isVet=$isVet"
    fun petProfile(petName: String) = "pet_profile/${Uri.encode(petName)}"
    fun medicalHistory(petName: String) = "medical_history?petName=${Uri.encode(petName)}"
    fun vaccinationHistory(petName: String) = "vaccination_history?petName=${Uri.encode(petName)}"
    fun ownerDetail(ownerName: String) = "owner_detail?ownerName=${Uri.encode(ownerName)}"
    fun appointmentDetail(id: Long) = "appointment_detail/$id"
    fun vaccinationRecord(petName: String = "", ownerName: String = "") =
        "vaccination_record?petName=${Uri.encode(petName)}&ownerName=${Uri.encode(ownerName)}"

    fun newConsultation(petName: String, petBreed: String, ownerName: String): String {
        val raza = if (petBreed.isBlank()) "-" else petBreed
        return "new_consultation/${Uri.encode(petName)}/${Uri.encode(raza)}/${Uri.encode(ownerName)}"
    }
}

@Composable
fun AppNavigation(navController: NavHostController = rememberNavController()) {
    NavHost(navController = navController, startDestination = Routes.SPLASH) {
        authGraph(navController)        // lucho
        petGraph(navController)         // juju
        appointmentGraph(navController) // gabicioso
        healthGraph(navController)      // vanish
    }
}

// barra de abajo del dueño
internal fun ownerTabRoute(index: Int) = when (index) {
    0 -> Routes.HOME
    1 -> Routes.MY_PETS
    2 -> Routes.MY_APPOINTMENTS
    else -> Routes.profile(false)
}

// barra de abajo del veterinario
internal fun vetTabRoute(index: Int) = when (index) {
    0 -> Routes.DASHBOARD
    1 -> Routes.PET_LIST
    2 -> Routes.APPOINTMENT_SCHEDULE
    else -> Routes.profile(true)
}

internal fun NavHostController.navigateTab(route: String, startRoute: String) {
    if (currentDestination?.route == route) return
    navigate(route) {
        popUpTo(startRoute) { saveState = true }
        launchSingleTop = true
        restoreState = true
    }
}