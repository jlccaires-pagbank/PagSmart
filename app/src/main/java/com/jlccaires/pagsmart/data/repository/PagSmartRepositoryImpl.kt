package com.jlccaires.pagsmart.data.repository

import com.jlccaires.pagsmart.data.mapper.toDomain
import com.jlccaires.pagsmart.data.mapper.toDto
import com.jlccaires.pagsmart.data.model.CreateOrderRequestDto
import com.jlccaires.pagsmart.data.model.LoginRequestDto
import com.jlccaires.pagsmart.data.model.OrderItemDto
import com.jlccaires.pagsmart.data.network.ApiService
import com.jlccaires.pagsmart.domain.common.Result
import com.jlccaires.pagsmart.domain.model.Address
import com.jlccaires.pagsmart.domain.model.Machine
import com.jlccaires.pagsmart.domain.model.Order
import com.jlccaires.pagsmart.domain.model.User
import com.jlccaires.pagsmart.domain.model.ZipCodeInfo
import com.jlccaires.pagsmart.domain.repository.PagSmartRepository
import org.koin.core.annotation.Single

@Single(binds = [PagSmartRepository::class])
class PagSmartRepositoryImpl(private val api: ApiService) : PagSmartRepository {

    override suspend fun login(email: String, password: String): Result<Pair<String, User>> {
        return safeApiCall {
            val response = api.login(LoginRequestDto(email, password))
            if (response.isSuccessful) {
                val body = response.body()
                if (body?.success == true && body.token != null && body.user != null) {
                    Result.Success(body.token to body.user.toDomain())
                } else {
                    Result.Error(body?.message ?: "Credenciais inválidas")
                }
            } else {
                Result.Error(
                    if (response.code() == 401) "E-mail ou senha inválidos"
                    else "Erro ao fazer login. Tente novamente."
                )
            }
        }
    }

    override suspend fun getMachines(): Result<List<Machine>> {
        return safeApiCall {
            val response = api.getMachines()
            if (response.isSuccessful && response.body()?.success == true) {
                Result.Success(response.body()!!.data.map { it.toDomain() })
            } else {
                Result.Error("Não foi possível carregar as maquininhas")
            }
        }
    }

    override suspend fun getMachine(id: String): Result<Machine> {
        return safeApiCall {
            val response = api.getMachine(id)
            val data = response.body()?.data
            if (response.isSuccessful && data != null) {
                Result.Success(data.toDomain())
            } else {
                Result.Error("Maquininha não encontrada")
            }
        }
    }

    override suspend fun getUserProfile(token: String): Result<User> {
        return safeApiCall {
            val response = api.getUserProfile("Bearer $token")
            val data = response.body()?.data
            if (response.isSuccessful && data != null) {
                Result.Success(data.toDomain())
            } else {
                Result.Error("Erro ao carregar perfil")
            }
        }
    }

    override suspend fun getAddresses(token: String): Result<List<Address>> {
        return safeApiCall {
            val response = api.getAddresses("Bearer $token")
            if (response.isSuccessful && response.body()?.success == true) {
                Result.Success(response.body()!!.data.map { it.toDomain() })
            } else {
                Result.Error("Erro ao carregar endereços")
            }
        }
    }

    override suspend fun addAddress(token: String, address: Address): Result<Address> {
        return safeApiCall {
            val response = api.addAddress("Bearer $token", address.toDto())
            val data = response.body()?.data
            if (response.isSuccessful && data != null) {
                Result.Success(data.toDomain())
            } else {
                Result.Error("Erro ao adicionar endereço")
            }
        }
    }

    override suspend fun createOrder(
        token: String,
        machineId: String,
        quantity: Int,
        paymentMethod: String,
        addressId: String
    ): Result<Order> {
        return safeApiCall {
            val request = CreateOrderRequestDto(
                items = listOf(OrderItemDto(machineId = machineId, quantity = quantity)),
                paymentMethod = paymentMethod,
                addressId = addressId
            )
            val response = api.createOrder("Bearer $token", request)
            val data = response.body()?.data
            if (response.isSuccessful && data != null) {
                Result.Success(data.toDomain())
            } else {
                Result.Error("Erro ao criar pedido")
            }
        }
    }

    override suspend fun getZipCode(cep: String): Result<ZipCodeInfo> {
        return safeApiCall {
            val response = api.getZipCode(cep)
            val data = response.body()?.data
            if (response.isSuccessful && data != null) {
                Result.Success(data.toDomain())
            } else {
                Result.Error("CEP não encontrado")
            }
        }
    }

    private inline fun <T> safeApiCall(call: () -> Result<T>): Result<T> {
        return try {
            call()
        } catch (e: Exception) {
            Result.Error("Erro de conexão. Verifique sua internet.", e)
        }
    }
}
