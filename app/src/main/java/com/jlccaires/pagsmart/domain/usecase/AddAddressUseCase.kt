package com.jlccaires.pagsmart.domain.usecase

import com.jlccaires.pagsmart.data.session.SessionManager
import com.jlccaires.pagsmart.domain.common.Result
import com.jlccaires.pagsmart.domain.model.Address
import com.jlccaires.pagsmart.domain.repository.PagSmartRepository
import org.koin.core.annotation.Factory

@Factory
class AddAddressUseCase(
    private val repository: PagSmartRepository,
    private val sessionManager: SessionManager
) {
    suspend operator fun invoke(address: Address): Result<Address> {
        val token = sessionManager.token
            ?: return Result.Error("Usuário não autenticado")
        return repository.addAddress(token, address)
    }
}
