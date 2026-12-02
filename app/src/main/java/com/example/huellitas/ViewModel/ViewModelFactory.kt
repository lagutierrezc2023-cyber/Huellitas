package com.example.huellitas.viewmodel

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.huellitas.AppContainer
import com.example.huellitas.HuellitasApplication

class ViewModelFactory(private val container: AppContainer) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T = when {
        modelClass.isAssignableFrom(AuthViewModel::class.java) ->
            AuthViewModel(container.authRepository, container.ownerRepository) as T

        modelClass.isAssignableFrom(PetViewModel::class.java) ->
            PetViewModel(container.petRepository) as T

        modelClass.isAssignableFrom(AppointmentViewModel::class.java) ->
            AppointmentViewModel(container.appointmentRepository, container.notificationRepository) as T

        modelClass.isAssignableFrom(NotificationViewModel::class.java) ->
            NotificationViewModel(container.notificationRepository) as T

        modelClass.isAssignableFrom(MedicalRecordViewModel::class.java) ->
            MedicalRecordViewModel(container.medicalRecordRepository) as T

        modelClass.isAssignableFrom(VaccinationViewModel::class.java) ->
            VaccinationViewModel(container.vaccinationRepository) as T

        modelClass.isAssignableFrom(DashboardViewModel::class.java) ->
            DashboardViewModel(
                container.petRepository,
                container.medicalRecordRepository,
                container.vaccinationRepository,
                container.appointmentRepository
            ) as T

        else -> throw IllegalArgumentException("ViewModel desconocido: ${modelClass.name}")
    }
}

// uso en una pantalla:  val vm: PetViewModel = viewModel(factory = rememberViewModelFactory())
@Composable
fun rememberViewModelFactory(): ViewModelProvider.Factory {
    val app = LocalContext.current.applicationContext as HuellitasApplication
    return remember(app) { ViewModelFactory(app.container) }
}