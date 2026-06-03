package com.jlccaires.pagsmart.ui.delivery

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.jlccaires.pagsmart.domain.common.Result
import com.jlccaires.pagsmart.domain.model.Address
import com.jlccaires.pagsmart.domain.usecase.AddAddressUseCase
import com.jlccaires.pagsmart.domain.usecase.GetAddressesUseCase
import com.jlccaires.pagsmart.domain.usecase.LookupZipCodeUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import org.koin.android.annotation.KoinViewModel

data class NewAddressForm(
    val type: String = "",
    val zipCode: String = "",
    val street: String = "",
    val number: String = "",
    val complement: String = "",
    val neighborhood: String = "",
    val city: String = "",
    val state: String = "",
    val typeError: String? = null,
    val zipCodeError: String? = null,
    val streetError: String? = null,
    val numberError: String? = null,
    val neighborhoodError: String? = null,
    val cityError: String? = null,
    val stateError: String? = null,
    val isSaving: Boolean = false
)

data class DeliveryUiState(
    val addresses: List<Address> = emptyList(),
    val selectedAddressId: String? = null,
    val showAddForm: Boolean = false,
    val isLoading: Boolean = false,
    val form: NewAddressForm = NewAddressForm(),
    val isLoadingZip: Boolean = false
)

@KoinViewModel
class DeliveryViewModel(
    private val getAddressesUseCase: GetAddressesUseCase,
    private val addAddressUseCase: AddAddressUseCase,
    private val lookupZipCodeUseCase: LookupZipCodeUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(DeliveryUiState())
    val uiState: StateFlow<DeliveryUiState> = _uiState.asStateFlow()

    init {
        loadAddresses()
    }

    fun loadAddresses() {
        _uiState.value = _uiState.value.copy(isLoading = true)
        viewModelScope.launch {
            when (val result = getAddressesUseCase()) {
                is Result.Success -> {
                    val addresses = result.data
                    val defaultId = addresses.firstOrNull { it.isDefault }?.id ?: addresses.firstOrNull()?.id
                    _uiState.value = _uiState.value.copy(addresses = addresses, selectedAddressId = defaultId, isLoading = false)
                }
                is Result.Error -> {
                    _uiState.value = _uiState.value.copy(addresses = emptyList(), isLoading = false)
                }
            }
        }
    }

    fun selectAddress(id: String) {
        _uiState.value = _uiState.value.copy(selectedAddressId = id)
    }

    fun toggleAddForm() {
        _uiState.value = _uiState.value.copy(showAddForm = !_uiState.value.showAddForm, form = NewAddressForm())
    }

    fun updateForm(update: NewAddressForm.() -> NewAddressForm) {
        _uiState.value = _uiState.value.copy(form = _uiState.value.form.update())
    }

    fun lookupZipCode(cep: String) {
        _uiState.value = _uiState.value.copy(isLoadingZip = true)
        viewModelScope.launch {
            when (val result = lookupZipCodeUseCase(cep)) {
                is Result.Success -> {
                    val data = result.data
                    _uiState.value = _uiState.value.copy(
                        isLoadingZip = false,
                        form = _uiState.value.form.copy(
                            street = data.street, neighborhood = data.neighborhood,
                            city = data.city, state = data.state
                        )
                    )
                }
                is Result.Error -> _uiState.value = _uiState.value.copy(isLoadingZip = false)
            }
        }
    }

    fun saveAddress() {
        val form = _uiState.value.form
        val typeError = if (form.type.isBlank()) "Obrigatório" else null
        val zipError = when {
            form.zipCode.isBlank() -> "Obrigatório"
            form.zipCode.filter { it.isDigit() }.length != 8 -> "CEP inválido"
            else -> null
        }
        val streetError = if (form.street.isBlank()) "Obrigatório" else null
        val numberError = if (form.number.isBlank()) "Obrigatório" else null
        val neighborhoodError = if (form.neighborhood.isBlank()) "Obrigatório" else null
        val cityError = if (form.city.isBlank()) "Obrigatório" else null
        val stateError = if (form.state.isBlank()) "Obrigatório" else null

        if (listOf(typeError, zipError, streetError, numberError, neighborhoodError, cityError, stateError).any { it != null }) {
            _uiState.value = _uiState.value.copy(form = form.copy(
                typeError = typeError, zipCodeError = zipError, streetError = streetError,
                numberError = numberError, neighborhoodError = neighborhoodError,
                cityError = cityError, stateError = stateError
            ))
            return
        }

        _uiState.value = _uiState.value.copy(form = form.copy(isSaving = true))
        viewModelScope.launch {
            val newAddress = Address(
                id = "", name = form.type, street = form.street, number = form.number,
                complement = form.complement, neighborhood = form.neighborhood,
                city = form.city, state = form.state, zipCode = form.zipCode
            )
            val result = addAddressUseCase(newAddress)
            val savedAddress = when (result) {
                is Result.Success -> result.data
                is Result.Error -> newAddress.copy(id = System.currentTimeMillis().toString())
            }
            val updatedList = _uiState.value.addresses + savedAddress
            _uiState.value = _uiState.value.copy(
                addresses = updatedList, selectedAddressId = savedAddress.id,
                showAddForm = false, form = NewAddressForm()
            )
        }
    }

    fun getSelectedAddress(): Address? {
        val state = _uiState.value
        return state.addresses.find { it.id == state.selectedAddressId }
    }
}
