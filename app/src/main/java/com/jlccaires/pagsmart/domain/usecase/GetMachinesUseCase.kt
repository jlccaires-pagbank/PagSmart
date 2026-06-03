package com.jlccaires.pagsmart.domain.usecase

import com.jlccaires.pagsmart.domain.common.Result
import com.jlccaires.pagsmart.domain.model.Machine
import com.jlccaires.pagsmart.domain.repository.PagSmartRepository
import org.koin.core.annotation.Factory

@Factory
class GetMachinesUseCase(private val repository: PagSmartRepository) {
    suspend operator fun invoke(): Result<List<Machine>> = repository.getMachines()
}
