package com.example.huellitas.repository

import com.example.huellitas.data.dao.AppointmentDao
import com.example.huellitas.data.dao.MedicalRecordDao
import com.example.huellitas.data.dao.NotificationDao
import com.example.huellitas.data.dao.PetDao
import com.example.huellitas.data.entity.MedicalRecord
import com.example.huellitas.data.session.SessionManager
import com.example.huellitas.utils.DateUtils
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow

class MedicalRecordRepository(
    private val medicalRecordDao: MedicalRecordDao,
    private val petDao: PetDao,
    @Suppress("unused") private val appointmentDao: AppointmentDao,
    @Suppress("unused") private val notificationDao: NotificationDao,
    @Suppress("unused") private val session: SessionManager
) {

    fun getRecordsByPet(petName: String): Flow<List<MedicalRecord>> {
        return medicalRecordDao.getByPet(petName)
    }

    suspend fun countVisitsToday(): Int {
        val now = DateUtils.now()
        return medicalRecordDao.countBetween(DateUtils.startOfDay(now), DateUtils.endOfDay(now))
    }

    suspend fun addConsultation(record: MedicalRecord, ownerName: String): Result<Unit> {
        return try {
            val petId = medicalRecordDao.findPetId(record.petName, ownerName) ?: 0L
            medicalRecordDao.insert(record.copy(petId = petId))
            if (petId > 0) {
                petDao.updateLastVisit(petId, record.date)
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}