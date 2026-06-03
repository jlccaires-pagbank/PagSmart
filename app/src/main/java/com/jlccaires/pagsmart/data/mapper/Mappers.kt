package com.jlccaires.pagsmart.data.mapper

import com.jlccaires.pagsmart.data.model.AddressDto
import com.jlccaires.pagsmart.data.model.MachineDto
import com.jlccaires.pagsmart.data.model.OrderDto
import com.jlccaires.pagsmart.data.model.UserDto
import com.jlccaires.pagsmart.data.model.ZipCodeDataDto
import com.jlccaires.pagsmart.domain.model.Address
import com.jlccaires.pagsmart.domain.model.Machine
import com.jlccaires.pagsmart.domain.model.Order
import com.jlccaires.pagsmart.domain.model.User
import com.jlccaires.pagsmart.domain.model.ZipCodeInfo

fun UserDto.toDomain() = User(
    id = id, name = name, email = email, phone = phone, cpf = cpf
)

fun MachineDto.toDomain() = Machine(
    id = id, name = name, price = price, image = image,
    features = features, installments = installments,
    installmentPrice = installmentPrice, taxRate = taxRate,
    description = description
)

fun AddressDto.toDomain() = Address(
    id = id, name = name, street = street, number = number,
    complement = complement, neighborhood = neighborhood,
    city = city, state = state, zipCode = zipCode, isDefault = isDefault
)

fun Address.toDto() = com.jlccaires.pagsmart.data.model.AddAddressRequestDto(
    name = name, street = street, number = number,
    complement = complement, neighborhood = neighborhood,
    city = city, state = state, zipCode = zipCode, isDefault = isDefault
)

fun OrderDto.toDomain() = Order(
    id = id, orderNumber = orderNumber, status = status,
    total = total, discount = discount, finalTotal = finalTotal,
    paymentMethod = paymentMethod, createdAt = createdAt
)

fun ZipCodeDataDto.toDomain() = ZipCodeInfo(
    zipCode = zipCode, street = street,
    neighborhood = neighborhood, city = city, state = state
)
