package com.jlccaires.pagsmart.domain.usecase

import com.jlccaires.pagsmart.data.session.SessionManager
import com.jlccaires.pagsmart.domain.common.Result
import com.jlccaires.pagsmart.domain.model.User
import com.jlccaires.pagsmart.domain.repository.PagSmartRepository
import org.koin.core.annotation.Factory

@Factory
class GetProfileUseCase(
    private val repository: PagSmartRepository,
    private val sessionManager: SessionManager
) {
    suspend operator fun invoke(): Result<User> {
        val token = sessionManager.token ?: run {
            val cached = sessionManager.currentUser
            return if (cached != null) Result.Success(cached) else Result.Error("Não autenticado")
        }
        return repository.getUserProfile(token)
    }
}
