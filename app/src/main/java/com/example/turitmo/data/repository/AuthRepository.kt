package com.example.turitmo.data.repository

import android.content.Context
import android.content.SharedPreferences
import android.util.Base64
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.security.MessageDigest
import java.security.SecureRandom
import java.util.UUID

interface AuthRepository {
    val currentUserId: String?
    val currentUserEmail: String?
    val isUserLoggedIn: Boolean
    val authState: Flow<Boolean>

    suspend fun login(email: String, password: String): Result<Unit>
    suspend fun register(email: String, password: String): Result<Unit>
    suspend fun logout()
}

/**
 * Autenticación 100% local: no necesita Firebase ni conexión a internet.
 * Las contraseñas se guardan como hash SHA-256 con salt, nunca en texto plano.
 * Está pensado para uso local/demo; para producción se debería usar Keystore + biometría o un backend.
 */
class LocalAuthRepository(context: Context) : AuthRepository {

    private val prefs: SharedPreferences = context.applicationContext
        .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private val _currentUserId = MutableStateFlow(prefs.getString(KEY_CURRENT_ID, null))
    private val _currentUserEmail = MutableStateFlow(prefs.getString(KEY_CURRENT_EMAIL, null))
    private val _authState = MutableStateFlow(_currentUserId.value != null)

    override val currentUserId: String?
        get() = _currentUserId.value

    override val currentUserEmail: String?
        get() = _currentUserEmail.value

    override val isUserLoggedIn: Boolean
        get() = currentUserId != null

    override val authState: Flow<Boolean> = _authState.asStateFlow()

    override suspend fun login(email: String, password: String): Result<Unit> {
        val key = normalizeEmail(email)
        val id = prefs.getString(idKey(key), null)
            ?: return Result.failure(Exception("Correo o contraseña incorrectos."))
        val salt = prefs.getString(saltKey(key), null)
            ?: return Result.failure(Exception("Correo o contraseña incorrectos."))
        val hash = prefs.getString(hashKey(key), null)
            ?: return Result.failure(Exception("Correo o contraseña incorrectos."))

        if (!passwordMatches(password, salt, hash)) {
            return Result.failure(Exception("Correo o contraseña incorrectos."))
        }

        saveSession(id, key)
        return Result.success(Unit)
    }

    override suspend fun register(email: String, password: String): Result<Unit> {
        val key = normalizeEmail(email)
        if (prefs.getString(idKey(key), null) != null) {
            return Result.failure(Exception("Este correo electrónico ya está registrado."))
        }

        val salt = newSalt()
        val id = UUID.randomUUID().toString()
        val users = (prefs.getStringSet(KEY_USERS, emptySet()) ?: emptySet()) + key

        prefs.edit()
            .putStringSet(KEY_USERS, users)
            .putString(idKey(key), id)
            .putString(saltKey(key), salt)
            .putString(hashKey(key), hashPassword(password, salt))
            .apply()

        saveSession(id, key)
        return Result.success(Unit)
    }

    override suspend fun logout() {
        prefs.edit()
            .remove(KEY_CURRENT_ID)
            .remove(KEY_CURRENT_EMAIL)
            .apply()

        _currentUserId.value = null
        _currentUserEmail.value = null
        _authState.value = false
    }

    private fun saveSession(id: String, email: String) {
        prefs.edit()
            .putString(KEY_CURRENT_ID, id)
            .putString(KEY_CURRENT_EMAIL, email)
            .apply()

        _currentUserId.value = id
        _currentUserEmail.value = email
        _authState.value = true
    }

    private fun normalizeEmail(email: String): String = email.trim().lowercase()

    private fun idKey(email: String) = "${KEY_PREFIX_ID}$email"
    private fun saltKey(email: String) = "${KEY_PREFIX_SALT}$email"
    private fun hashKey(email: String) = "${KEY_PREFIX_HASH}$email"

    private fun newSalt(): String {
        val bytes = ByteArray(16)
        SecureRandom().nextBytes(bytes)
        return Base64.encodeToString(bytes, Base64.NO_WRAP)
    }

    private fun hashPassword(password: String, salt: String): String {
        val digest = MessageDigest.getInstance("SHA-256")
            .digest((salt + password).toByteArray(Charsets.UTF_8))
        return Base64.encodeToString(digest, Base64.NO_WRAP)
    }

    private fun passwordMatches(password: String, salt: String, expectedHash: String): Boolean {
        val actual = hashPassword(password, salt).toByteArray(Charsets.UTF_8)
        val expected = expectedHash.toByteArray(Charsets.UTF_8)
        return MessageDigest.isEqual(actual, expected)
    }

    private companion object {
        const val PREFS_NAME = "ritmo_local_auth"
        const val KEY_USERS = "key_users"
        const val KEY_CURRENT_ID = "key_current_id"
        const val KEY_CURRENT_EMAIL = "key_current_email"
        const val KEY_PREFIX_ID = "id_"
        const val KEY_PREFIX_SALT = "salt_"
        const val KEY_PREFIX_HASH = "hash_"
    }
}
