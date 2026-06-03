package com.jlccaires.pagsmart.data.model

import com.google.gson.annotations.SerializedName

// --- Auth DTOs ---

data class LoginRequestDto(
    val email: String,
    val password: String
)

data class LoginResponseDto(
    val success: Boolean,
    val token: String?,
    val user: UserDto?,
    val message: String?
)

data class UserDto(
    val id: Int,
    val name: String,
    val email: String,
    val phone: String,
    val cpf: String
)

// --- Machine DTOs ---

data class MachineDto(
    val id: String,
    val name: String,
    val price: Double,
    val image: String,
    val features: List<String>,
    val installments: Int,
    @SerializedName("installmentPrice") val installmentPrice: Double,
    @SerializedName("taxRate") val taxRate: String,
    val description: String? = null
)

data class MachinesResponseDto(
    val success: Boolean,
    val data: List<MachineDto>
)

data class MachineResponseDto(
    val success: Boolean,
    val data: MachineDto?
)

// --- Address DTOs ---

data class AddressDto(
    val id: String,
    val name: String,
    val street: String,
    val number: String,
    val complement: String,
    val neighborhood: String,
    val city: String,
    val state: String,
    @SerializedName("zipCode") val zipCode: String,
    @SerializedName("isDefault") val isDefault: Boolean = false
)

data class AddressesResponseDto(
    val success: Boolean,
    val data: List<AddressDto>
)

data class AddressResponseDto(
    val success: Boolean,
    val data: AddressDto?,
    val message: String?
)

data class AddAddressRequestDto(
    val name: String,
    val street: String,
    val number: String,
    val complement: String,
    val neighborhood: String,
    val city: String,
    val state: String,
    @SerializedName("zipCode") val zipCode: String,
    @SerializedName("isDefault") val isDefault: Boolean = false
)

// --- Order DTOs ---

data class OrderItemDto(
    @SerializedName("machineId") val machineId: String,
    val quantity: Int
)

data class CreateOrderRequestDto(
    val items: List<OrderItemDto>,
    @SerializedName("paymentMethod") val paymentMethod: String,
    @SerializedName("addressId") val addressId: String
)

data class OrderDto(
    val id: Int,
    @SerializedName("orderNumber") val orderNumber: String,
    val status: String,
    val total: Double,
    val discount: Double,
    @SerializedName("finalTotal") val finalTotal: Double,
    @SerializedName("paymentMethod") val paymentMethod: String,
    @SerializedName("pixCode") val pixCode: String?,
    @SerializedName("pixQrCode") val pixQrCode: String?,
    @SerializedName("createdAt") val createdAt: String
)

data class CreateOrderResponseDto(
    val success: Boolean,
    val message: String?,
    val data: OrderDto?
)

// --- ZipCode DTOs ---

data class ZipCodeDataDto(
    @SerializedName("zipCode") val zipCode: String,
    val street: String,
    val neighborhood: String,
    val city: String,
    val state: String
)

data class ZipCodeResponseDto(
    val success: Boolean,
    val data: ZipCodeDataDto?,
    val message: String?
)

// --- User Profile ---

data class UserProfileResponseDto(
    val success: Boolean,
    val data: UserDto?
)
