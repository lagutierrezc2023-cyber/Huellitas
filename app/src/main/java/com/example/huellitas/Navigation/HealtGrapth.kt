package com.vetclinic.app.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.example.huellitas.data.entity.Appointment
import com.example.huellitas.data.entity.Vaccination
import com.example.huellitas.utils.DateUtils
import com.example.huellitas.viewmodel.AuthViewModel
import com.example.huellitas.viewmodel.DashboardViewModel
import com.example.huellitas.viewmodel.MedicalRecordViewModel
import com.example.huellitas.viewmodel.VaccinationViewModel
import com.example.huellitas.viewmodel.rememberViewModelFactory
import com.vetclinic.app.ui.screens.common.MedicalHistoryScreen
import com.vetclinic.app.ui.screens.owner.VaccinationHistoryScreen
import com.vetclinic.app.ui.screens.owner.VaccineHistoryEntry
import com.vetclinic.app.ui.screens.veterinary.DashboardAppointment
import com.vetclinic.app.ui.screens.veterinary.DashboardScreen
import com.vetclinic.app.ui.screens.veterinary.NewConsultationScreen
import com.vetclinic.app.ui.screens.veterinary.VaccinationRecordScreen
import com.example.huellitas.data.entity.MedicalRecord as MedicalRecordEntity
import com.vetclinic.app.ui.screens.common.MedicalRecord as MedicalRecordUi

fun NavGraphBuilder.healthGraph(navController: NavHostController) {

    // Historial médico
    composable(
        route = Routes.MEDICAL_HISTORY,
        arguments = listOf(navArgument("petName") {
            type = NavType.StringType
            defaultValue = ""
        })
    ) { entry ->
        val petName = entry.arguments?.getString("petName") ?: ""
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
            defaultValue = ""
        })
    ) { entry ->
        val petName = entry.arguments?.getString("petName") ?: ""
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
        route = Routes.VACCINATION_RECORD,
        arguments = listOf(
            navArgument("petName") {
                type = NavType.StringType
                defaultValue = ""
            },
            navArgument("ownerName") {
                type = NavType.StringType
                defaultValue = ""
            }
        )
    ) { entry ->
        val petName = entry.arguments?.getString("petName") ?: ""
        val ownerName = entry.arguments?.getString("ownerName") ?: ""
        val viewModel = viewModel<VaccinationViewModel>(factory = rememberViewModelFactory())
        val vetName = loggedVetName()

        VaccinationRecordScreen(
            petName = petName,
            petBreed = "",
            ownerName = ownerName,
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
                    vetName = vetName,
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
        val vetName = loggedVetName()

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
                    vetName = vetName,
                    onSaved = { navController.popBackStack() }
                )
            }
        )
    }

    // Dashboard del veterinario
    composable(Routes.DASHBOARD) {
        val viewModel = viewModel<DashboardViewModel>(factory = rememberViewModelFactory())
        val stats by viewModel.stats.collectAsState()
        val todayAppointments by viewModel.todayAppointments.collectAsState()

        LaunchedEffect(Unit) { viewModel.loadStats() }

        DashboardScreen(
            vetName = loggedVetName(),
            todayVisits = stats.todayVisits,
            patients = stats.patients,
            pendingVaccines = stats.pendingVaccines,
            owners = stats.owners,
            todayAppointments = todayAppointments.map { it.toDashboard() },
            onNotificationsClick = { navController.navigate(Routes.NOTIFICATIONS) },
            onAppointmentClick = { navController.navigate(Routes.APPOINTMENT_SCHEDULE) },
            onRegisterPet = { navController.navigate(Routes.PET_FORM) },
            onOwners = { navController.navigate(Routes.OWNER_LIST) },
            onVaccinationRecord = { navController.navigate(Routes.vaccinationRecord()) },
            onNavigate = { index ->
                navController.navigateTab(vetTabRoute(index), Routes.DASHBOARD)
            }
        )
    }
}

/* ---------- Ayudas ---------- */

// nombre del veterinario que inició sesión
@Composable
private fun loggedVetName(): String {
    val authViewModel: AuthViewModel = viewModel(factory = rememberViewModelFactory())
    val user by authViewModel.currentUser.collectAsState()
    return user?.fullName?.let { "Dr. $it" } ?: "Dr."
}

private fun MedicalRecordEntity.toUi() = MedicalRecordUi(
    date = DateUtils.formatDateLong(date),
    reason = reason,
    diagnosis = diagnosis,
    treatment = treatment,
    vet = vetName,
    weight = "$weightKg kg",
    temperature = "$temperatureC °C"
)

private fun Appointment.toDashboard() = DashboardAppointment(
    time = time,
    pet = petName,
    owner = ownerName,
    reason = reason,
    confirmed = status == "Confirmed"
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