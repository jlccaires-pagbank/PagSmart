package com.jlccaires.pagsmart.unit

import com.jlccaires.pagsmart.data.model.User
import com.jlccaires.pagsmart.data.session.SessionManager
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class SessionManagerTest {

    private lateinit var sessionManager: SessionManager

    @Before
    fun setup() {
        sessionManager = SessionManager()
    }

    @Test
    fun `initial state is not logged in`() {
        assertFalse(sessionManager.isLoggedIn())
        assertNull(sessionManager.token)
        assertNull(sessionManager.currentUser)
    }

    @Test
    fun `setting token marks as logged in`() {
        sessionManager.token = "test_token"
        assertTrue(sessionManager.isLoggedIn())
    }

    @Test
    fun `setting user stores user data`() {
        val user = User(id = 1, name = "Test", email = "test@test.com", phone = "123", cpf = "000")
        sessionManager.currentUser = user
        assertEquals(user, sessionManager.currentUser)
    }

    @Test
    fun `clear removes token and user`() {
        sessionManager.token = "token"
        sessionManager.currentUser = User(id = 1, name = "Test", email = "t@t.com", phone = "1", cpf = "0")

        sessionManager.clear()

        assertFalse(sessionManager.isLoggedIn())
        assertNull(sessionManager.token)
        assertNull(sessionManager.currentUser)
    }

    @Test
    fun `isLoggedIn returns false after clear`() {
        sessionManager.token = "abc"
        assertTrue(sessionManager.isLoggedIn())

        sessionManager.clear()
        assertFalse(sessionManager.isLoggedIn())
    }
}
