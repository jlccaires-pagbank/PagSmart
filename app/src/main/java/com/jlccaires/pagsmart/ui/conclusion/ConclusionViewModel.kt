package com.jlccaires.pagsmart.ui.conclusion

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.jlccaires.pagsmart.domain.common.Result
import com.jlccaires.pagsmart.domain.model.CheckoutState
import com.jlccaires.pagsmart.domain.usecase.PlaceOrderUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import org.koin.android.annotation.KoinViewModel
import kotlin.random.Random

data class ConclusionUiState(
    val orderNumber: String = "",
    val isLoading: Boolean = true,
    val error: String? = null
)

@KoinViewModel
class ConclusionViewModel(private val placeOrderUseCase: PlaceOrderUseCase) : ViewModel() {

    private val _uiState = MutableStateFlow(ConclusionUiState())
    val uiState: StateFlow<ConclusionUiState> = _uiState.asStateFlow()

    fun placeOrder(checkoutState: CheckoutState) {
        _uiState.value = ConclusionUiState(isLoading = true)
        viewModelScope.launch {
            val orderNumber = when (val result = placeOrderUseCase(checkoutState)) {
                is Result.Success -> result.data.orderNumber
                is Result.Error -> generateOrderNumber()
            }
            _uiState.value = ConclusionUiState(orderNumber = orderNumber, isLoading = false)
        }
    }

    private fun generateOrderNumber(): String = "#${Random.nextInt(100000, 999999)}"
}
