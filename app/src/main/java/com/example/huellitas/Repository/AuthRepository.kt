package com.example.huellitas.repository

import com.example.huellitas.data.dao.UserDao
import com.example.huellitas.data.entity.UserEntity
import com.example.huellitas.data.entity.UserRole
import com.example.huellitas.data.session.PasswordHasher
import com.example.huellitas.data.session.SessionManager
import com.example.huellitas.utils.AppException
import com.example.huellitas.utils.ValidationUtils
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf

class AuthRepository(
    private val userDao: UserDao,
    private val session: SessionManager
) {

    // usuario logueado, se actualiza solo
    @OptIn(ExperimentalCoroutinesApi::class)
    val currentUser: Flow<UserEntity?> = session.session.flatMapLatest { s ->
        if (s == null) flowOf(null) else userDao.observeById(s.userId)
    }

    val currentRole: String?
        get() = session.session.value?.role

    suspend fun login(email: String, password: String): Result<UserEntity> = runCatching {
        if (email.isBlank() || password.isBlank()) throw AppException("Enter your email and password")

        val user = userDao.findByEmail(email.trim())
            ?: throw AppException("No account found with that email")

        if (!PasswordHasher.verify(password, user.passwordHash)) throw AppException("Incorrect password")

        session.login(user.id, user.role)
        user
    }

    suspend fun registerOwner(name: String, email: String, phone: String, password: String): Result<UserEntity> =
        runCatching {
            val correo = email.trim().lowercase()

            if (name.isBlank()) throw AppException("Name is required")
            if (!ValidationUtils.isValidEmail(correo)) throw AppException("Enter a valid email")
            if (!ValidationUtils.isValidPhone(phone)) throw AppException("Enter a valid phone")
            if (!ValidationUtils.isValidPassword(password)) throw AppException("Password must have at least 6 characters")
            if (userDao.findByEmail(correo) != null) throw AppException("That email is already registered")

            val user = UserEntity(
                fullName = name.trim(),
                email = correo,
                phone = phone.trim(),
                passwordHash = PasswordHasher.hash(password),
                role = UserRole.OWNER
            )
            val id = userDao.insert(user)
            session.login(id, UserRole.OWNER)
            user.copy(id = id)
        }

    fun logout() {
        session.logout()
    }

    // si el usuario guardado ya no existe (se borro la bd) cierra la sesion
    suspend fun validateSession() {
        val s = session.session.value ?: return
        if (userDao.getById(s.userId) == null) session.logout()
    }

    // crea el veterinario de prueba la primera vez
    // correo: laura.gomez@clinic.com  clave: huellitas123
    suspend fun ensureDefaultVet() {
        if (userDao.countVets() > 0) return
        userDao.insert(
            UserEntity(
                fullName = "Laura Gómez",
                email = "laura.gomez@clinic.com",
                phone = "+57 300 000 0000",
                passwordHash = PasswordHasher.hash("huellitas123"),
                role = UserRole.VET
            )
        )
    }
}