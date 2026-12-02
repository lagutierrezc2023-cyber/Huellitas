package com.example.huellitas

import android.app.Application
import android.content.Context
import com.example.huellitas.data.database.AppDatabase
import com.example.huellitas.data.session.SessionManager
import com.example.huellitas.repository.AppointmentRepository
import com.example.huellitas.repository.AuthRepository
import com.example.huellitas.repository.MedicalRecordRepository
import com.example.huellitas.repository.NotificationRepository
import com.example.huellitas.repository.OwnerRepository
import com.example.huellitas.repository.PetRepository
import com.example.huellitas.repository.VaccinationRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class HuellitasApplication : Application() {

    lateinit var container: AppContainer
        private set

    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
        appScope.launch {
            container.authRepository.ensureDefaultVet()
            container.authRepository.validateSession()
        }
    }
}

class AppContainer(context: Context) {
    private val db = AppDatabase.getInstance(context)
    val session = SessionManager(context)

    val authRepository = AuthRepository(db.userDao(), session)
    val ownerRepository = OwnerRepository(db.userDao())
    val petRepository = PetRepository(db.petDao(), db.userDao(), session)
    val appointmentRepository = AppointmentRepository(
        db.appointmentDao(), db.petDao(), db.notificationDao(), session
    )
    val medicalRecordRepository = MedicalRecordRepository(
        db.medicalRecordDao(), db.petDao(), db.appointmentDao(), db.notificationDao(), session
    )
    val vaccinationRepository = VaccinationRepository(
        db.vaccinationDao(), db.petDao(), db.notificationDao(), session
    )
    val notificationRepository = NotificationRepository(db.notificationDao(), session)
}