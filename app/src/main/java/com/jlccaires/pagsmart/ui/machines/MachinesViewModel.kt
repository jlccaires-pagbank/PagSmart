package com.jlccaires.pagsmart.ui.machines

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.jlccaires.pagsmart.domain.common.Result
import com.jlccaires.pagsmart.domain.model.Machine
import com.jlccaires.pagsmart.domain.usecase.GetMachinesUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import org.koin.android.annotation.KoinViewModel

sealed class MachinesUiState {
    object Loading : MachinesUiState()
    data class Success(val machines: List<Machine>) : MachinesUiState()
    data class Error(val message: String) : MachinesUiState()
}

@KoinViewModel
class MachinesViewModel(private val getMachinesUseCase: GetMachinesUseCase) : ViewModel() {

    private val _uiState = MutableStateFlow<MachinesUiState>(MachinesUiState.Loading)
    val uiState: StateFlow<MachinesUiState> = _uiState.asStateFlow()

    init {
        loadMachines()
    }

    fun loadMachines() {
        _uiState.value = MachinesUiState.Loading
        viewModelScope.launch {
            when (val result = getMachinesUseCase()) {
                is Result.Success -> _uiState.value = MachinesUiState.Success(result.data)
                is Result.Error -> _uiState.value = MachinesUiState.Error(result.message)
            }
        }
    }
}
