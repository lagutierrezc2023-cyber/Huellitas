package com.vetclinic.app.navigation

import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.example.huellitas.viewmodel.AppointmentViewModel
import com.example.huellitas.viewmodel.AuthViewModel
import com.example.huellitas.viewmodel.NotificationViewModel
import com.example.huellitas.viewmodel.PetViewModel
import com.example.huellitas.viewmodel.rememberViewModelFactory
import com.vetclinic.app.ui.screens.common.NotificationsScreen
import com.vetclinic.app.ui.screens.owner.BookAppointmentScreen
import com.vetclinic.app.ui.screens.owner.MyAppointmentsScreen
import com.vetclinic.app.ui.screens.veterinary.AppointmentDetailScreen
import com.vetclinic.app.ui.screens.veterinary.AppointmentScheduleScreen

/**
 * Rutas de citas y notificaciones:
 * Book appointment, My appointments, Schedule, Appointment detail y Notifications.
 * El usuario que inició sesión sale de AuthViewModel y sus mascotas de PetViewModel.
 */
fun NavGraphBuilder.appointmentGraph(navController: NavHostController) {

    composable(Routes.NOTIFICATIONS) {
        val factory = rememberViewModelFactory()
        val authViewModel: AuthViewModel = viewModel(factory = factory)
        val notificationViewModel: NotificationViewModel = viewModel(factory = factory)

        val user by authViewModel.currentUser.collectAsState()
        val userId = user?.id ?: 0L

        LaunchedEffect(userId) {
            if (userId > 0) notificationViewModel.load(userId)
        }
        val notifications by notificationViewModel.notifications.collectAsState()

        NotificationsScreen(
            notifications = notifications,
            onMarkRead = { id -> notificationViewModel.markAsRead(id) },
            onMarkAllRead = { notificationViewModel.markAllAsRead(userId) },
            onBack = { navController.popBackStack() }
        )
    }

    composable(Routes.BOOK_APPOINTMENT) {
        val factory = rememberViewModelFactory()
        val authViewModel: AuthViewModel = viewModel(factory = factory)
        val petViewModel: PetViewModel = viewModel(factory = factory)
        val appointmentViewModel: AppointmentViewModel = viewModel(factory = factory)

        val user by authViewModel.currentUser.collectAsState()
        val myPets by petViewModel.myPets.collectAsState()
        val takenTimes by appointmentViewModel.takenTimes.collectAsState()
        val error by appointmentViewModel.error.collectAsState()

        BookAppointmentScreen(
            pets = myPets.map { it.name },
            takenTimes = takenTimes,
            errorMessage = error,
            onDateSelected = { date -> appointmentViewModel.loadTakenTimes(date) },
            onBack = {
                appointmentViewModel.clearError()
                navController.popBackStack()
            },
            onConfirm = { petName, reason, date, time, notes ->
                val pet = myPets.firstOrNull { it.name == petName }
                appointmentViewModel.bookAppointment(
                    ownerId = user?.id ?: 0L,
                    petId = pet?.id ?: 0L,
                    petName = petName,
                    ownerName = user?.fullName ?: "",
                    reason = reason,
                    date = date,
                    time = time,
                    notes = notes,
                    onSuccess = { navController.popBackStack() }
                )
            }
        )
    }

    composable(Routes.MY_APPOINTMENTS) {
        val factory = rememberViewModelFactory()
        val authViewModel: AuthViewModel = viewModel(factory = factory)
        val appointmentViewModel: AppointmentViewModel = viewModel(factory = factory)

        val user by authViewModel.currentUser.collectAsState()
        val userId = user?.id ?: 0L

        LaunchedEffect(userId) {
            if (userId > 0) appointmentViewModel.loadOwnerAppointments(userId)
        }
        val appointments by appointmentViewModel.appointments.collectAsState()

        MyAppointmentsScreen(
            appointments = appointments,
            onBookAppointment = { navController.navigate(Routes.BOOK_APPOINTMENT) },
            onCancelAppointment = { appointment -> appointmentViewModel.cancelAppointment(appointment) },
            onNavigate = { index -> navController.navigateTab(ownerTabRoute(index), Routes.HOME) }
        )
    }

    composable(Routes.APPOINTMENT_SCHEDULE) {
        val appointmentViewModel: AppointmentViewModel = viewModel(factory = rememberViewModelFactory())

        LaunchedEffect(Unit) { appointmentViewModel.loadAllAppointments() }
        val appointments by appointmentViewModel.appointments.collectAsState()

        AppointmentScheduleScreen(
            appointments = appointments,
            onAppointmentClick = { appointment ->
                navController.navigate(Routes.appointmentDetail(appointment.id))
            },
            onNavigate = { index -> navController.navigateTab(vetTabRoute(index), Routes.DASHBOARD) }
        )
    }

    composable(
        route = Routes.APPOINTMENT_DETAIL,
        arguments = listOf(navArgument("appointmentId") { type = NavType.LongType })
    ) { entry ->
        val appointmentId = entry.arguments?.getLong("appointmentId") ?: 0L
        val appointmentViewModel: AppointmentViewModel = viewModel(factory = rememberViewModelFactory())

        LaunchedEffect(appointmentId) { appointmentViewModel.loadAppointment(appointmentId) }
        val appointment by appointmentViewModel.selected.collectAsState()

        appointment?.let { a ->
            AppointmentDetailScreen(
                petName = a.petName,
                ownerName = a.ownerName,
                date = a.date,
                time = a.time,
                reason = a.reason,
                status = a.status,
                notes = a.notes,
                onBack = { navController.popBackStack() },
                onConfirm = { appointmentViewModel.confirmAppointment(a) },
                onViewOwner = { navController.navigate(Routes.ownerDetail(a.ownerName)) },
                onStartConsultation = { petName, petBreed, ownerName ->
                    navController.navigate(Routes.newConsultation(petName, petBreed, ownerName))
                },
                onCancel = {
                    appointmentViewModel.cancelAppointment(a)
                    navController.popBackStack()
                }
            )
        }
    }
}