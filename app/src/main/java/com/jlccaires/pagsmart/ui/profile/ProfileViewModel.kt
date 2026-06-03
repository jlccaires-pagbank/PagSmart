package com.jlccaires.pagsmart.ui.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.jlccaires.pagsmart.data.session.SessionManager
import com.jlccaires.pagsmart.domain.common.Result
import com.jlccaires.pagsmart.domain.model.User
import com.jlccaires.pagsmart.domain.usecase.GetProfileUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import org.koin.android.annotation.KoinViewModel

data class ProfileUiState(
    val user: User? = null,
    val isLoading: Boolean = false,
    val showLogoutDialog: Boolean = false
)

@KoinViewModel
class ProfileViewModel(
    private val getProfileUseCase: GetProfileUseCase,
    private val sessionManager: SessionManager
) : ViewModel() {

    private val _uiState = MutableStateFlow(ProfileUiState())
    val uiState: StateFlow<ProfileUiState> = _uiState.asStateFlow()

    init {
        loadProfile()
    }

    private fun loadProfile() {
        _uiState.value = _uiState.value.copy(isLoading = true)
        viewModelScope.launch {
            when (val result = getProfileUseCase()) {
                is Result.Success -> _uiState.value = _uiState.value.copy(user = result.data, isLoading = false)
                is Result.Error -> _uiState.value = _uiState.value.copy(user = sessionManager.currentUser, isLoading = false)
            }
        }
    }

    fun showLogoutDialog() {
        _uiState.value = _uiState.value.copy(showLogoutDialog = true)
    }

    fun dismissLogoutDialog() {
        _uiState.value = _uiState.value.copy(showLogoutDialog = false)
    }

    fun logout(onLogout: () -> Unit) {
        sessionManager.clear()
        _uiState.value = _uiState.value.copy(showLogoutDialog = false)
        onLogout()
    }
}
