package com.example.huellitas.repository

import com.example.huellitas.data.dao.PetDao
import com.example.huellitas.data.dao.UserDao
import com.example.huellitas.data.entity.Pet
import com.example.huellitas.data.model.OwnerOption
import com.example.huellitas.data.model.PetWithOwner
import com.example.huellitas.data.session.SessionManager
import com.example.huellitas.utils.ValidationUtils
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf

data class PetInput(
    val name: String,
    val species: String,
    val breed: String = "",
    val age: String,
    val sex: String,
    val weightKg: String = "",
    val microchip: String = "",
    val notes: String = "",
    val color: String = ""
)

class PetRepository(
    private val petDao: PetDao,
    @Suppress("unused") private val userDao: UserDao,
    private val session: SessionManager
) {

    private fun currentUserId(): Long = session.currentUserId

    // se actualiza solo cuando cambia el usuario que inicio sesion
    @OptIn(ExperimentalCoroutinesApi::class)
    fun observeMyPets(): Flow<List<Pet>> = session.session.flatMapLatest { s ->
        if (s == null) flowOf(emptyList()) else petDao.observeByOwner(s.userId)
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    fun observeMyPetByName(name: String): Flow<Pet?> = session.session.flatMapLatest { s ->
        if (s == null) flowOf(null) else petDao.observeByOwnerAndName(s.userId, name)
    }

    fun observePatients(): Flow<List<PetWithOwner>> = petDao.observeAllWithOwner()

    suspend fun getOwnerOptions(): List<OwnerOption> = petDao.getOwnerOptions()

    suspend fun getPet(petId: Long): Pet? = petDao.getById(petId)

    suspend fun addMyPet(input: PetInput): Result<Long> {
        val ownerId = currentUserId()
        if (ownerId <= 0) return Result.failure(IllegalStateException("No active session"))
        return createPet(ownerId, input)
    }

    suspend fun registerPetForOwner(ownerId: Long, input: PetInput): Result<Long> =
        createPet(ownerId, input)

    suspend fun updatePet(pet: Pet): Result<Unit> = safely { petDao.update(pet) }

    suspend fun deletePet(pet: Pet): Result<Unit> = safely { petDao.delete(pet) }

    private suspend fun createPet(ownerId: Long, input: PetInput): Result<Long> {
        validate(input)?.let { return Result.failure(IllegalArgumentException(it)) }

        val name = input.name.trim()
        if (petDao.countByOwnerAndName(ownerId, name) > 0) {
            return Result.failure(IllegalArgumentException("There is already a pet named $name"))
        }

        val pet = Pet(
            ownerId = ownerId,
            name = name,
            species = input.species,
            breed = input.breed.trim(),
            ageYears = input.age.trim().toInt(),
            sex = input.sex,
            weightKg = input.weightKg.trim().toDoubleOrNull(),
            color = input.color.trim(),
            microchip = input.microchip.trim(),
            notes = input.notes.trim()
        )
        return safely { petDao.insert(pet) }
    }

    private fun validate(input: PetInput): String? =
        ValidationUtils.validatePetName(input.name)
            ?: ValidationUtils.validatePetSpecies(input.species)
            ?: ValidationUtils.validatePetSex(input.sex)
            ?: ValidationUtils.validatePetAge(input.age)
            ?: ValidationUtils.validatePetWeight(input.weightKg)
            ?: ValidationUtils.validateMicrochip(input.microchip)

    private inline fun <T> safely(block: () -> T): Result<T> = try {
        Result.success(block())
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Result.failure(e)
    }
}