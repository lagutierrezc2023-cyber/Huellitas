package com.example.huellitas.repository

import com.example.huellitas.data.dao.AppointmentDao
import com.example.huellitas.data.entity.Appointment
import kotlinx.coroutines.flow.Flow

class AppointmentRepository(private val appointmentDao: AppointmentDao) {

    fun getByOwner(ownerId: Long): Flow<List<Appointment>> = appointmentDao.getByOwner(ownerId)

    fun getAll(): Flow<List<Appointment>> = appointmentDao.getAll()

    fun countByDate(date: String): Flow<Int> = appointmentDao.countByDate(date)

    suspend fun getById(id: Long): Appointment? = appointmentDao.getById(id)

    suspend fun getTakenTimes(date: String): List<String> = appointmentDao.getTakenTimes(date)

    suspend fun insert(appointment: Appointment): Long = appointmentDao.insert(appointment)

    suspend fun updateStatus(id: Long, status: String) = appointmentDao.updateStatus(id, status)
}