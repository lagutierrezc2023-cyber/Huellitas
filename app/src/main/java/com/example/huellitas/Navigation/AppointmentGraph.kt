package com.vetclinic.app.navigation

import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.vetclinic.app.ui.screens.common.NotificationsScreen
import com.vetclinic.app.ui.screens.owner.BookAppointmentScreen
import com.vetclinic.app.ui.screens.owner.MyAppointmentsScreen
import com.vetclinic.app.ui.screens.veterinary.AppointmentDetailScreen
import com.vetclinic.app.ui.screens.veterinary.AppointmentScheduleScreen
import com.vetclinic.app.viewmodel.AppointmentViewModel
import com.vetclinic.app.viewmodel.NotificationViewModel

/**
 * Rutas de citas y notificaciones:
 * Book appointment, My appointments, Schedule, Appointment detail y Notifications.
 *
 * Los datos del usuario (id, nombre y mascotas) los pasa AppNavigation
 * porque vienen de AuthViewModel y PetViewModel.
 *
 * @param pets lista de mascotas del dueño como pares (id, nombre)
 */
fun NavGraphBuilder.appointmentGraph(
    navController: NavHostController,
    appointmentViewModel: AppointmentViewModel,
    notificationViewModel: NotificationViewModel,
    userId: Long,
    userName: String,
    pets: List<Pair<Long, String>>,
    onOwnerNavigate: (Int) -> Unit,
    onVetNavigate: (Int) -> Unit
) {

    composable(Routes.NOTIFICATIONS) {
        LaunchedEffect(userId) { notificationViewModel.load(userId) }
        val notifications by notificationViewModel.notifications.collectAsState()

        NotificationsScreen(
            notifications = notifications,
            onMarkRead = { id -> notificationViewModel.markAsRead(id) },
            onMarkAllRead = { notificationViewModel.markAllAsRead(userId) },
            onBack = { navController.popBackStack() }
        )
    }

    composable(Routes.BOOK_APPOINTMENT) {
        val takenTimes by appointmentViewModel.takenTimes.collectAsState()
        val error by appointmentViewModel.error.collectAsState()

        BookAppointmentScreen(
            pets = pets.map { it.second },
            takenTimes = takenTimes,
            errorMessage = error,
            onDateSelected = { date -> appointmentViewModel.loadTakenTimes(date) },
            onBack = {
                appointmentViewModel.clearError()
                navController.popBackStack()
            },
            onConfirm = { petName, reason, date, time, notes ->
                val petId = pets.firstOrNull { it.second == petName }?.first ?: 0L
                appointmentViewModel.bookAppointment(
                    ownerId = userId,
                    petId = petId,
                    petName = petName,
                    ownerName = userName,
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
        LaunchedEffect(userId) { appointmentViewModel.loadOwnerAppointments(userId) }
        val appointments by appointmentViewModel.appointments.collectAsState()

        MyAppointmentsScreen(
            appointments = appointments,
            onBookAppointment = { navController.navigate(Routes.BOOK_APPOINTMENT) },
            onCancelAppointment = { appointment -> appointmentViewModel.cancelAppointment(appointment) },
            onNavigate = onOwnerNavigate
        )
    }

    composable(Routes.APPOINTMENT_SCHEDULE) {
        LaunchedEffect(Unit) { appointmentViewModel.loadAllAppointments() }
        val appointments by appointmentViewModel.appointments.collectAsState()

        AppointmentScheduleScreen(
            appointments = appointments,
            onAppointmentClick = { appointment ->
                navController.navigate(Routes.appointmentDetail(appointment.id))
            },
            onNavigate = onVetNavigate
        )
    }

    composable(
        route = Routes.APPOINTMENT_DETAIL,
        arguments = listOf(navArgument("appointmentId") { type = NavType.LongType })
    ) { entry ->
        val appointmentId = entry.arguments?.getLong("appointmentId") ?: 0L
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
