package com.jlccaires.pagsmart.domain.usecase

import com.jlccaires.pagsmart.data.session.SessionManager
import com.jlccaires.pagsmart.domain.common.Result
import com.jlccaires.pagsmart.domain.model.User
import com.jlccaires.pagsmart.domain.repository.PagSmartRepository
import org.koin.core.annotation.Factory

@Factory
class LoginUseCase(
    private val repository: PagSmartRepository,
    private val sessionManager: SessionManager
) {
    suspend operator fun invoke(email: String, password: String): Result<User> {
        return when (val result = repository.login(email, password)) {
            is Result.Success -> {
                val (token, user) = result.data
                sessionManager.token = token
                sessionManager.currentUser = user
                Result.Success(user)
            }
            is Result.Error -> result
        }
    }
}
