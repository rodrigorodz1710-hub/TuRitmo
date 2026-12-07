package com.example.turitmo

import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.example.turitmo.data.repository.LocalAuthRepository
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import java.util.UUID

@RunWith(AndroidJUnit4::class)
class LocalAuthRepositoryTest {

    private val repository = LocalAuthRepository(
        InstrumentationRegistry.getInstrumentation().targetContext.applicationContext
    )

    @Test
    fun registerLoginAndLogoutWithoutFirebase() = runBlocking {
        val email = "test-${UUID.randomUUID()}@turitmo.test"
        val password = "clave1234"

        assertTrue(repository.register(email, password).isSuccess)
        assertTrue(repository.isUserLoggedIn)
        assertEquals(email, repository.currentUserEmail)

        repository.logout()
        assertFalse(repository.isUserLoggedIn)

        assertTrue(repository.login(email, password).isSuccess)
        assertTrue(repository.isUserLoggedIn)
        assertTrue(repository.login(email, "clave-incorrecta").isFailure)
    }
}
