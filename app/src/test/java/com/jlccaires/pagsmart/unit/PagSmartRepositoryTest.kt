package com.jlccaires.pagsmart.unit

import com.jlccaires.pagsmart.data.model.AddAddressRequest
import com.jlccaires.pagsmart.data.model.CreateOrderRequest
import com.jlccaires.pagsmart.data.model.LoginRequest
import com.jlccaires.pagsmart.data.model.LoginResponse
import com.jlccaires.pagsmart.data.model.MachinesResponse
import com.jlccaires.pagsmart.data.model.OrderItem
import com.jlccaires.pagsmart.data.network.ApiService
import com.jlccaires.pagsmart.data.repository.PagSmartRepository
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Before
import org.junit.Test
import retrofit2.Response

class PagSmartRepositoryTest {

    private lateinit var apiService: ApiService
    private lateinit var repository: PagSmartRepository

    @Before
    fun setup() {
        apiService = mockk()
        repository = PagSmartRepository(apiService)
    }

    @Test
    fun `login calls api with LoginRequest`() = runTest {
        val expectedResponse = Response.success(
            LoginResponse(success = true, token = "token", user = null, message = null)
        )
        coEvery { apiService.login(any()) } returns expectedResponse

        repository.login("test@email.com", "password123")

        coVerify { apiService.login(LoginRequest("test@email.com", "password123")) }
    }

    @Test
    fun `getMachines calls api getMachines`() = runTest {
        coEvery { apiService.getMachines() } returns Response.success(
            MachinesResponse(success = true, data = emptyList())
        )

        repository.getMachines()

        coVerify { apiService.getMachines() }
    }

    @Test
    fun `getUserProfile adds Bearer prefix to token`() = runTest {
        coEvery { apiService.getUserProfile(any()) } returns mockk()

        repository.getUserProfile("my_token")

        coVerify { apiService.getUserProfile("Bearer my_token") }
    }

    @Test
    fun `getAddresses adds Bearer prefix to token`() = runTest {
        coEvery { apiService.getAddresses(any()) } returns mockk()

        repository.getAddresses("my_token")

        coVerify { apiService.getAddresses("Bearer my_token") }
    }

    @Test
    fun `addAddress adds Bearer prefix to token`() = runTest {
        val request = AddAddressRequest(
            name = "Casa", street = "Rua", number = "1",
            complement = "", neighborhood = "Bairro",
            city = "SP", state = "SP", zipCode = "01000-000"
        )
        coEvery { apiService.addAddress(any(), any()) } returns mockk()

        repository.addAddress("token123", request)

        coVerify { apiService.addAddress("Bearer token123", request) }
    }

    @Test
    fun `createOrder adds Bearer prefix to token`() = runTest {
        val request = CreateOrderRequest(
            items = listOf(OrderItem(machineId = "1", quantity = 2)),
            paymentMethod = "pix",
            addressId = "1"
        )
        coEvery { apiService.createOrder(any(), any()) } returns mockk()

        repository.createOrder("order_token", request)

        coVerify { apiService.createOrder("Bearer order_token", request) }
    }

    @Test
    fun `getZipCode calls api with cep`() = runTest {
        coEvery { apiService.getZipCode(any()) } returns mockk()

        repository.getZipCode("01310100")

        coVerify { apiService.getZipCode("01310100") }
    }
}
