package com.jlccaires.pagsmart.ui.checkout

import androidx.lifecycle.ViewModel
import com.jlccaires.pagsmart.domain.model.Address
import com.jlccaires.pagsmart.domain.model.CheckoutState
import com.jlccaires.pagsmart.domain.model.Machine
import com.jlccaires.pagsmart.domain.model.PaymentMethod
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.koin.android.annotation.KoinViewModel

@KoinViewModel
class CheckoutViewModel : ViewModel() {

    private val _state = MutableStateFlow(CheckoutState())
    val state: StateFlow<CheckoutState> = _state.asStateFlow()

    fun selectMachine(machine: Machine) {
        _state.value = CheckoutState(machine = machine, quantity = 1, paymentMethod = PaymentMethod.Credit)
        recalculate()
    }

    fun incrementQuantity() {
        val current = _state.value
        if (current.quantity < 10) {
            _state.value = current.copy(quantity = current.quantity + 1)
            recalculate()
        }
    }

    fun decrementQuantity() {
        val current = _state.value
        if (current.quantity > 1) {
            _state.value = current.copy(quantity = current.quantity - 1)
            recalculate()
        }
    }

    fun selectPaymentMethod(method: PaymentMethod) {
        _state.value = _state.value.copy(paymentMethod = method)
        recalculate()
    }

    fun selectAddress(address: Address) {
        _state.value = _state.value.copy(selectedAddress = address)
    }

    fun setOrderNumber(orderNumber: String) {
        _state.value = _state.value.copy(orderNumber = orderNumber)
    }

    fun reset() {
        _state.value = CheckoutState()
    }

    private fun recalculate() {
        val current = _state.value
        val machine = current.machine ?: return
        val subtotal = machine.price * current.quantity
        val discount = if (current.paymentMethod is PaymentMethod.Pix) subtotal * 0.05 else 0.0
        val total = subtotal - discount
        _state.value = current.copy(subtotal = subtotal, discount = discount, total = total)
    }
}
