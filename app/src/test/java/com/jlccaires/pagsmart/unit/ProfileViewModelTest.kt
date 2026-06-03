package com.jlccaires.pagsmart.unit

import com.jlccaires.pagsmart.data.model.User
import com.jlccaires.pagsmart.data.model.UserProfileResponse
import com.jlccaires.pagsmart.data.repository.PagSmartRepository
import com.jlccaires.pagsmart.data.session.SessionManager
import com.jlccaires.pagsmart.ui.profile.ProfileViewModel
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import retrofit2.Response

@OptIn(ExperimentalCoroutinesApi::class)
class ProfileViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private lateinit var repository: PagSmartRepository
    private lateinit var sessionManager: SessionManager

    private val testUser = User(
        id = 1, name = "João Silva", email = "joao@email.com",
        phone = "(11) 98765-4321", cpf = "123.456.789-00"
    )

    @Before
    fun setup() {
        repository = mockk()
        sessionManager = SessionManager()
    }

    @Test
    fun `loadProfile without token uses SessionManager currentUser`() = runTest {
        sessionManager.token = null
        sessionManager.currentUser = testUser

        val viewModel = ProfileViewModel(repository, sessionManager)
        advanceUntilIdle()

        assertEquals(testUser, viewModel.uiState.value.user)
        assertFalse(viewModel.uiState.value.isLoading)
    }

    @Test
    fun `loadProfile with token fetches from API`() = runTest {
        sessionManager.token = "test_token"
        coEvery { repository.getUserProfile("test_token") } returns Response.success(
            UserProfileResponse(success = true, data = testUser)
        )

        val viewModel = ProfileViewModel(repository, sessionManager)
        advanceUntilIdle()

        assertEquals(testUser, viewModel.uiState.value.user)
        assertFalse(viewModel.uiState.value.isLoading)
    }

    @Test
    fun `loadProfile API failure falls back to SessionManager`() = runTest {
        sessionManager.token = "test_token"
        sessionManager.currentUser = testUser
        coEvery { repository.getUserProfile(any()) } throws RuntimeException("Network error")

        val viewModel = ProfileViewModel(repository, sessionManager)
        advanceUntilIdle()

        assertEquals(testUser, viewModel.uiState.value.user)
    }

    @Test
    fun `showLogoutDialog sets showLogoutDialog true`() = runTest {
        sessionManager.token = null
        val viewModel = ProfileViewModel(repository, sessionManager)
        advanceUntilIdle()

        viewModel.showLogoutDialog()
        assertTrue(viewModel.uiState.value.showLogoutDialog)
    }

    @Test
    fun `dismissLogoutDialog sets showLogoutDialog false`() = runTest {
        sessionManager.token = null
        val viewModel = ProfileViewModel(repository, sessionManager)
        advanceUntilIdle()

        viewModel.showLogoutDialog()
        viewModel.dismissLogoutDialog()
        assertFalse(viewModel.uiState.value.showLogoutDialog)
    }

    @Test
    fun `logout clears session and invokes callback`() = runTest {
        sessionManager.token = "token"
        sessionManager.currentUser = testUser
        val viewModel = ProfileViewModel(repository, sessionManager)
        advanceUntilIdle()

        var callbackInvoked = false
        viewModel.logout { callbackInvoked = true }

        assertTrue(callbackInvoked)
        assertNull(sessionManager.token)
        assertNull(sessionManager.currentUser)
        assertFalse(viewModel.uiState.value.showLogoutDialog)
    }
}
