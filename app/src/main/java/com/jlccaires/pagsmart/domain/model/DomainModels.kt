package com.jlccaires.pagsmart.domain.model

/**
 * Domain entities — desacoplados da camada de dados (API/JSON).
 */

data class User(
    val id: Int,
    val name: String,
    val email: String,
    val phone: String,
    val cpf: String
)

data class Machine(
    val id: String,
    val name: String,
    val price: Double,
    val image: String,
    val features: List<String>,
    val installments: Int,
    val installmentPrice: Double,
    val taxRate: String,
    val description: String? = null
)

data class Address(
    val id: String,
    val name: String,
    val street: String,
    val number: String,
    val complement: String,
    val neighborhood: String,
    val city: String,
    val state: String,
    val zipCode: String,
    val isDefault: Boolean = false
)

data class Order(
    val id: Int,
    val orderNumber: String,
    val status: String,
    val total: Double,
    val discount: Double,
    val finalTotal: Double,
    val paymentMethod: String,
    val createdAt: String
)

data class ZipCodeInfo(
    val zipCode: String,
    val street: String,
    val neighborhood: String,
    val city: String,
    val state: String
)

sealed class PaymentMethod(val apiValue: String) {
    object Credit : PaymentMethod("credit")
    object Pix : PaymentMethod("pix")
}

data class CheckoutState(
    val machine: Machine? = null,
    val quantity: Int = 1,
    val paymentMethod: PaymentMethod = PaymentMethod.Credit,
    val subtotal: Double = 0.0,
    val discount: Double = 0.0,
    val total: Double = 0.0,
    val selectedAddress: Address? = null,
    val orderNumber: String? = null
)
