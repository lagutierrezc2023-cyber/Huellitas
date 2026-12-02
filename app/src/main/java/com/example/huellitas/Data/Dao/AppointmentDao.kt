package com.example.huellitas.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.example.huellitas.data.entity.Appointment
import kotlinx.coroutines.flow.Flow

@Dao
interface AppointmentDao {

    @Insert
    suspend fun insert(appointment: Appointment): Long

    @Update
    suspend fun update(appointment: Appointment)

    @Query("SELECT * FROM appointments WHERE id = :id")
    suspend fun getById(id: Long): Appointment?

    // Citas de un dueño (para "My appointments")
    @Query("SELECT * FROM appointments WHERE ownerId = :ownerId ORDER BY id DESC")
    fun getByOwner(ownerId: Long): Flow<List<Appointment>>

    // Todas las citas (para la agenda del veterinario)
    @Query("SELECT * FROM appointments ORDER BY id")
    fun getAll(): Flow<List<Appointment>>

    // Horas ya ocupadas en un día (las canceladas no cuentan)
    @Query("SELECT time FROM appointments WHERE date = :date AND status != 'Cancelled'")
    suspend fun getTakenTimes(date: String): List<String>

    @Query("UPDATE appointments SET status = :status WHERE id = :id")
    suspend fun updateStatus(id: Long, status: String)

    // Cantidad de citas de un día (lo puede usar el Dashboard)
    @Query("SELECT COUNT(*) FROM appointments WHERE date = :date AND status != 'Cancelled'")
    fun countByDate(date: String): Flow<Int>
}