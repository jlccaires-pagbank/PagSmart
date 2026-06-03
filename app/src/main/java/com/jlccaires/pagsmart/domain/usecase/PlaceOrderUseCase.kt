package com.jlccaires.pagsmart.domain.usecase

import com.jlccaires.pagsmart.data.session.SessionManager
import com.jlccaires.pagsmart.domain.common.Result
import com.jlccaires.pagsmart.domain.model.CheckoutState
import com.jlccaires.pagsmart.domain.model.Order
import com.jlccaires.pagsmart.domain.repository.PagSmartRepository
import org.koin.core.annotation.Factory

@Factory
class PlaceOrderUseCase(
    private val repository: PagSmartRepository,
    private val sessionManager: SessionManager
) {
    suspend operator fun invoke(checkoutState: CheckoutState): Result<Order> {
        val token = sessionManager.token
            ?: return Result.Error("Usuário não autenticado")
        val machine = checkoutState.machine
            ?: return Result.Error("Nenhum produto selecionado")
        val address = checkoutState.selectedAddress
            ?: return Result.Error("Nenhum endereço selecionado")

        return repository.createOrder(
            token = token,
            machineId = machine.id,
            quantity = checkoutState.quantity,
            paymentMethod = checkoutState.paymentMethod.apiValue,
            addressId = address.id
        )
    }
}
