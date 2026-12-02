package com.vetclinic.app.navigation

import android.net.Uri
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.example.huellitas.data.entity.MedicalRecord as MedicalRecordEntity
import com.example.huellitas.data.entity.Vaccination
import com.example.huellitas.utils.DateUtils
import com.example.huellitas.viewmodel.DashboardViewModel
import com.example.huellitas.viewmodel.MedicalRecordViewModel
import com.example.huellitas.viewmodel.VaccinationViewModel
import com.example.huellitas.viewmodel.rememberViewModelFactory
import com.vetclinic.app.ui.screens.common.MedicalHistoryScreen
import com.vetclinic.app.ui.screens.common.MedicalRecord as MedicalRecordUi
import com.vetclinic.app.ui.screens.owner.VaccinationHistoryScreen
import com.vetclinic.app.ui.screens.owner.VaccineHistoryEntry
import com.vetclinic.app.ui.screens.veterinary.DashboardScreen
import com.vetclinic.app.ui.screens.veterinary.NewConsultationScreen
import com.vetclinic.app.ui.screens.veterinary.VaccinationRecordScreen

// TODO: cambiar por el nombre del veterinario que inició sesión (SessionManager)
private const val VET_NAME = "Dr. Laura Martínez"

// Rutas con parámetros (para usarlas desde otras pantallas)
fun medicalHistoryRoute(petName: String) =
    "${Routes.MEDICAL_HISTORY}?petName=${Uri.encode(petName)}"

fun vaccinationRecordRoute(petName: String, ownerName: String = "") =
    "${Routes.VACCINATION_RECORD}?petName=${Uri.encode(petName)}&ownerName=${Uri.encode(ownerName)}"

fun NavGraphBuilder.healthGraph(navController: NavHostController) {

    // Historial médico
    composable(
        route = "${Routes.MEDICAL_HISTORY}?petName={petName}",
        arguments = listOf(navArgument("petName") {
            type = NavType.StringType
            defaultValue = "Charlie"
        })
    ) { entry ->
        val petName = entry.arguments?.getString("petName") ?: "Charlie"
        val viewModel = viewModel<MedicalRecordViewModel>(factory = rememberViewModelFactory())
        val records by viewModel.records.collectAsState()

        LaunchedEffect(petName) { viewModel.loadRecords(petName) }

        MedicalHistoryScreen(
            petName = petName,
            records = records.map { it.toUi() },
            onBack = { navController.popBackStack() }
        )
    }

    // Historial de vacunas
    composable(
        route = Routes.VACCINATION_HISTORY,
        arguments = listOf(navArgument("petName") {
            type = NavType.StringType
            defaultValue = "Charlie"
        })
    ) { entry ->
        val petName = entry.arguments?.getString("petName") ?: "Charlie"
        val viewModel = viewModel<VaccinationViewModel>(factory = rememberViewModelFactory())
        val vaccines by viewModel.vaccines.collectAsState()

        LaunchedEffect(petName) { viewModel.loadVaccines(petName) }

        VaccinationHistoryScreen(
            petName = petName,
            entries = vaccines.toUi(),
            onBack = { navController.popBackStack() },
            onBookAppointment = { navController.navigate(Routes.BOOK_APPOINTMENT) }
        )
    }

    // Registrar vacuna (veterinario)
    composable(
        route = "${Routes.VACCINATION_RECORD}?petName={petName}&ownerName={ownerName}",
        arguments = listOf(
            navArgument("petName") {
                type = NavType.StringType
                defaultValue = "Charlie"
            },
            navArgument("ownerName") {
                type = NavType.StringType
                defaultValue = ""
            }
        )
    ) { entry ->
        val petName = entry.arguments?.getString("petName") ?: "Charlie"
        val ownerName = entry.arguments?.getString("ownerName") ?: ""
        val viewModel = viewModel<VaccinationViewModel>(factory = rememberViewModelFactory())

        VaccinationRecordScreen(
            petName = petName,
            onBack = { navController.popBackStack() },
            onSave = { form ->
                viewModel.saveVaccination(
                    petName = petName,
                    ownerName = ownerName,
                    vaccineName = form.vaccine,
                    dateApplied = form.dateApplied,
                    nextDose = form.nextDose,
                    lotNumber = form.lotNumber,
                    notes = form.notes,
                    vetName = VET_NAME,
                    onSaved = { navController.popBackStack() }
                )
            }
        )
    }

    // Nueva consulta (veterinario)
    composable(
        route = Routes.NEW_CONSULTATION,
        arguments = listOf(
            navArgument("petName") { type = NavType.StringType },
            navArgument("petBreed") { type = NavType.StringType },
            navArgument("ownerName") { type = NavType.StringType }
        )
    ) { entry ->
        val args = entry.arguments
        val petName = args?.getString("petName").orEmpty()
        val ownerName = args?.getString("ownerName").orEmpty()
        val viewModel = viewModel<MedicalRecordViewModel>(factory = rememberViewModelFactory())

        NewConsultationScreen(
            petName = petName,
            petBreed = args?.getString("petBreed").orEmpty(),
            ownerName = ownerName,
            date = DateUtils.formatDate(DateUtils.now()),
            onBack = { navController.popBackStack() },
            onSave = { form ->
                viewModel.saveConsultation(
                    petName = petName,
                    ownerName = ownerName,
                    reason = form.reason,
                    weight = form.weightKg,
                    temperature = form.temperatureC,
                    diagnosis = form.diagnosis,
                    treatment = form.treatment,
                    vetName = VET_NAME,
                    onSaved = { navController.popBackStack() }
                )
            }
        )
    }

    // Dashboard del veterinario
    composable(Routes.DASHBOARD) {
        val viewModel = viewModel<DashboardViewModel>(factory = rememberViewModelFactory())
        val stats by viewModel.stats.collectAsState()

        LaunchedEffect(Unit) { viewModel.loadStats() }

        DashboardScreen(
            vetName = VET_NAME,
            todayVisits = stats.todayVisits,
            patients = stats.patients,
            pendingVaccines = stats.pendingVaccines,
            owners = stats.owners,
            onNotificationsClick = { navController.navigate(Routes.NOTIFICATIONS) },
            onAppointmentClick = { navController.navigate(Routes.APPOINTMENT_DETAIL) },
            onRegisterPet = { navController.navigate(Routes.PET_FORM) },
            onOwners = { navController.navigate(Routes.OWNER_LIST) },
            onVaccinationRecord = { navController.navigate(Routes.VACCINATION_RECORD) },
            onNavigate = { index ->
                navController.navigateTab(vetTabRoute(index), Routes.DASHBOARD)
            }
        )
    }
}

/* ---------- Ayudas ---------- */

private fun MedicalRecordEntity.toUi() = MedicalRecordUi(
    date = DateUtils.formatDateLong(date),
    reason = reason,
    diagnosis = diagnosis,
    treatment = treatment,
    vet = vetName,
    weight = "$weightKg kg",
    temperature = "$temperatureC °C"
)

// Una vacuna vencida deja de contar como pendiente si ya hay un refuerzo más nuevo
private fun List<Vaccination>.toUi(): List<VaccineHistoryEntry> {
    val now = DateUtils.now()
    return map { v ->
        val replaced = any { it.vaccineName == v.vaccineName && it.dateApplied > v.dateApplied }
        VaccineHistoryEntry(
            name = v.vaccineName,
            appliedOn = DateUtils.formatDateLong(v.dateApplied),
            nextDue = if (v.nextDose == 0L) "-" else DateUtils.formatDateLong(v.nextDose),
            applied = replaced || v.nextDose == 0L || v.nextDose > now,
            vet = v.vetName
        )
    }
}

private fun vetTabRoute(index: Int) = when (index) {
    0 -> Routes.DASHBOARD
    1 -> Routes.PET_LIST
    2 -> Routes.APPOINTMENT_SCHEDULE
    else -> Routes.profile(isVet = true)
}

private fun NavHostController.navigateTab(route: String, startRoute: String) {
    if (currentDestination?.route == route) return
    navigate(route) {
        popUpTo(startRoute) { saveState = true }
        launchSingleTop = true
        restoreState = true
    }
}