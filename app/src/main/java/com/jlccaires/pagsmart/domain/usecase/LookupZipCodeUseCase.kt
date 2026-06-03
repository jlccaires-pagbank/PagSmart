package com.jlccaires.pagsmart.domain.usecase

import com.jlccaires.pagsmart.domain.common.Result
import com.jlccaires.pagsmart.domain.model.ZipCodeInfo
import com.jlccaires.pagsmart.domain.repository.PagSmartRepository
import org.koin.core.annotation.Factory

@Factory
class LookupZipCodeUseCase(private val repository: PagSmartRepository) {
    suspend operator fun invoke(cep: String): Result<ZipCodeInfo> {
        val digits = cep.filter { it.isDigit() }
        if (digits.length != 8) return Result.Error("CEP inválido")
        return repository.getZipCode(digits)
    }
}
