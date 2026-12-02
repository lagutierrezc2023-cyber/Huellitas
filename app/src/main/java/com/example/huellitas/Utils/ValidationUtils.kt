package com.example.huellitas.utils

object ValidationUtils {

    const val MIN_PASSWORD_LENGTH = 6
    const val MAX_PET_AGE = 40
    const val MAX_PET_WEIGHT_KG = 200.0
    const val MICROCHIP_LENGTH = 15

    private val EMAIL_REGEX = Regex("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")

    fun validateEmail(email: String): String? = when {
        email.isBlank() -> "Email is required"
        !EMAIL_REGEX.matches(email.trim()) -> "Enter a valid email"
        else -> null
    }

    fun validatePassword(password: String): String? = when {
        password.isBlank() -> "Password is required"
        password.length < MIN_PASSWORD_LENGTH -> "Use at least $MIN_PASSWORD_LENGTH characters"
        else -> null
    }

    fun validatePasswordMatch(password: String, confirm: String): String? =
        if (password == confirm) null else "Passwords don't match"

    fun validateRequired(value: String, field: String): String? =
        if (value.isBlank()) "$field is required" else null

    fun validatePersonName(name: String): String? = when {
        name.isBlank() -> "Name is required"
        name.trim().length < 2 -> "Name is too short"
        else -> null
    }

    fun validatePhone(phone: String): String? {
        if (phone.isBlank()) return null
        val digits = phone.filter { it.isDigit() }
        return if (digits.length in 7..15) null else "Enter a valid phone number"
    }

    fun validatePetName(name: String): String? = when {
        name.isBlank() -> "Pet name is required"
        name.trim().length > 30 -> "Pet name is too long"
        else -> null
    }

    fun validatePetSpecies(species: String): String? =
        if (species in PetOptions.species) null else "Select a species"

    fun validatePetSex(sex: String): String? =
        if (sex in PetOptions.sexes) null else "Select the sex"

    fun validatePetAge(age: String): String? {
        val value = age.trim().toIntOrNull() ?: return "Enter the age in years"
        return if (value in 0..MAX_PET_AGE) null else "Age must be between 0 and $MAX_PET_AGE"
    }

    fun validatePetWeight(weight: String): String? {
        if (weight.isBlank()) return null
        val value = weight.trim().toDoubleOrNull() ?: return "Enter a valid weight"
        return if (value > 0 && value <= MAX_PET_WEIGHT_KG) null else "Weight must be between 0 and ${MAX_PET_WEIGHT_KG.toInt()} kg"
    }

    fun validateMicrochip(chip: String): String? {
        if (chip.isBlank()) return null
        val trimmed = chip.trim()
        return if (trimmed.length == MICROCHIP_LENGTH && trimmed.all { it.isDigit() }) null
        else "Microchip must have $MICROCHIP_LENGTH digits"
    }
}

object PetOptions {
    val species = listOf("Dog", "Cat", "Bird", "Other")
    val sexes = listOf("Male", "Female")
}

// error con un mensaje listo para mostrar en pantalla
class AppException(message: String) : Exception(message)