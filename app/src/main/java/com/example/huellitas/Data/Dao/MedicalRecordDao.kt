package com.example.huellitas.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.example.huellitas.data.entity.MedicalRecord
import kotlinx.coroutines.flow.Flow

@Dao
interface MedicalRecordDao {

    @Insert
    suspend fun insert(record: MedicalRecord): Long

    @Query("SELECT * FROM medical_records WHERE petName = :petName ORDER BY date DESC")
    fun getByPet(petName: String): Flow<List<MedicalRecord>>

    @Query("SELECT COUNT(*) FROM medical_records WHERE date BETWEEN :start AND :end")
    suspend fun countBetween(start: Long, end: Long): Int

    @Query(
        """
        SELECT pets.id FROM pets
        INNER JOIN users ON users.id = pets.ownerId
        WHERE pets.name = :petName COLLATE NOCASE
        AND (:ownerName = '' OR users.fullName = :ownerName)
        LIMIT 1
        """
    )
    suspend fun findPetId(petName: String, ownerName: String): Long?
}