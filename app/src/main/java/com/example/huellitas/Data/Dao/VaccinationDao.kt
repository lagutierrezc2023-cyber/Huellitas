package com.example.huellitas.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.example.huellitas.data.entity.Vaccination
import kotlinx.coroutines.flow.Flow

@Dao
interface VaccinationDao {

    @Insert
    suspend fun insert(vaccination: Vaccination): Long

    @Query("SELECT * FROM vaccinations WHERE petName = :petName ORDER BY dateApplied DESC")
    fun getByPet(petName: String): Flow<List<Vaccination>>

    @Query(
        """
        SELECT COUNT(*) FROM vaccinations AS v
        WHERE v.nextDose > 0 AND v.nextDose < :now
        AND (:petName = '' OR v.petName = :petName)
        AND NOT EXISTS (
            SELECT 1 FROM vaccinations AS newer
            WHERE newer.petName = v.petName
            AND newer.vaccineName = v.vaccineName
            AND newer.dateApplied > v.dateApplied
        )
        """
    )
    suspend fun countPending(petName: String, now: Long): Int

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