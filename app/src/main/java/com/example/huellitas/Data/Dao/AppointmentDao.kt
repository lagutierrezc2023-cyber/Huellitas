package com.vetclinic.app.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.vetclinic.app.data.entity.Appointment
import kotlinx.coroutines.flow.Flow

@Dao
interface AppointmentDao {

    @Insert
    suspend fun insert(appointment: Appointment): Long

    @Update
    suspend fun update(appointment: Appointment)

    @Query("SELECT * FROM appointments WHERE id = :id")
    suspend fun getById(id: Long): Appointment?


    @Query("SELECT * FROM appointments WHERE ownerId = :ownerId ORDER BY id DESC")
    fun getByOwner(ownerId: Long): Flow<List<Appointment>>


    @Query("SELECT * FROM appointments ORDER BY id")
    fun getAll(): Flow<List<Appointment>>


    @Query("SELECT time FROM appointments WHERE date = :date AND status != 'Cancelled'")
    suspend fun getTakenTimes(date: String): List<String>

    @Query("UPDATE appointments SET status = :status WHERE id = :id")
    suspend fun updateStatus(id: Long, status: String)


    @Query("SELECT COUNT(*) FROM appointments WHERE date = :date AND status != 'Cancelled'")
    fun countByDate(date: String): Flow<Int>
}
