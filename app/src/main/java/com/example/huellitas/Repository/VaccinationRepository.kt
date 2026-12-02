package com.example.huellitas.repository

import com.example.huellitas.data.dao.NotificationDao
import com.example.huellitas.data.dao.PetDao
import com.example.huellitas.data.dao.VaccinationDao
import com.example.huellitas.data.entity.Vaccination
import com.example.huellitas.data.session.SessionManager
import com.example.huellitas.utils.DateUtils
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow

class VaccinationRepository(
    private val vaccinationDao: VaccinationDao,
    private val petDao: PetDao,
    @Suppress("unused") private val notificationDao: NotificationDao,
    @Suppress("unused") private val session: SessionManager
) {

    fun getVaccinesByPet(petName: String): Flow<List<Vaccination>> {
        return vaccinationDao.getByPet(petName)
    }

    suspend fun countPending(): Int {
        return vaccinationDao.countPending("", DateUtils.now())
    }

    suspend fun addVaccination(vaccination: Vaccination, ownerName: String): Result<Unit> {
        return try {
            val petId = vaccinationDao.findPetId(vaccination.petName, ownerName) ?: 0L
            vaccinationDao.insert(vaccination.copy(petId = petId))
            if (petId > 0) {

                val pending = vaccinationDao.countPending(vaccination.petName, DateUtils.now())
                petDao.updateVaccinesUpToDate(petId, pending == 0)
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}