package com.jlccaires.pagsmart.domain.repository

import com.jlccaires.pagsmart.domain.common.Result
import com.jlccaires.pagsmart.domain.model.Address
import com.jlccaires.pagsmart.domain.model.Machine
import com.jlccaires.pagsmart.domain.model.Order
import com.jlccaires.pagsmart.domain.model.User
import com.jlccaires.pagsmart.domain.model.ZipCodeInfo

interface PagSmartRepository {
    suspend fun login(email: String, password: String): Result<Pair<String, User>>
    suspend fun getMachines(): Result<List<Machine>>
    suspend fun getMachine(id: String): Result<Machine>
    suspend fun getUserProfile(token: String): Result<User>
    suspend fun getAddresses(token: String): Result<List<Address>>
    suspend fun addAddress(token: String, address: Address): Result<Address>
    suspend fun createOrder(token: String, machineId: String, quantity: Int, paymentMethod: String, addressId: String): Result<Order>
    suspend fun getZipCode(cep: String): Result<ZipCodeInfo>
}
