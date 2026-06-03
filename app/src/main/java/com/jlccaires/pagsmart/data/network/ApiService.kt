package com.jlccaires.pagsmart.data.network

import com.jlccaires.pagsmart.data.model.AddAddressRequestDto
import com.jlccaires.pagsmart.data.model.AddressResponseDto
import com.jlccaires.pagsmart.data.model.AddressesResponseDto
import com.jlccaires.pagsmart.data.model.CreateOrderRequestDto
import com.jlccaires.pagsmart.data.model.CreateOrderResponseDto
import com.jlccaires.pagsmart.data.model.LoginRequestDto
import com.jlccaires.pagsmart.data.model.LoginResponseDto
import com.jlccaires.pagsmart.data.model.MachineResponseDto
import com.jlccaires.pagsmart.data.model.MachinesResponseDto
import com.jlccaires.pagsmart.data.model.UserProfileResponseDto
import com.jlccaires.pagsmart.data.model.ZipCodeResponseDto
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST
import retrofit2.http.Path

interface ApiService {

    @POST("auth/login")
    suspend fun login(@Body request: LoginRequestDto): Response<LoginResponseDto>

    @GET("machines")
    suspend fun getMachines(): Response<MachinesResponseDto>

    @GET("machines/{id}")
    suspend fun getMachine(@Path("id") id: String): Response<MachineResponseDto>

    @GET("user/profile")
    suspend fun getUserProfile(@Header("Authorization") token: String): Response<UserProfileResponseDto>

    @GET("user/addresses")
    suspend fun getAddresses(@Header("Authorization") token: String): Response<AddressesResponseDto>

    @POST("user/addresses")
    suspend fun addAddress(
        @Header("Authorization") token: String,
        @Body request: AddAddressRequestDto
    ): Response<AddressResponseDto>

    @POST("orders")
    suspend fun createOrder(
        @Header("Authorization") token: String,
        @Body request: CreateOrderRequestDto
    ): Response<CreateOrderResponseDto>

    @GET("zipcode/{cep}")
    suspend fun getZipCode(@Path("cep") cep: String): Response<ZipCodeResponseDto>
}
