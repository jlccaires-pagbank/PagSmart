package com.jlccaires.pagsmart.unit

import com.jlccaires.pagsmart.data.model.Address
import com.jlccaires.pagsmart.data.model.AddressesResponse
import com.jlccaires.pagsmart.data.model.ZipCodeData
import com.jlccaires.pagsmart.data.model.ZipCodeResponse
import com.jlccaires.pagsmart.data.repository.PagSmartRepository
import com.jlccaires.pagsmart.data.session.SessionManager
import com.jlccaires.pagsmart.ui.delivery.DeliveryViewModel
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import retrofit2.Response

@OptIn(ExperimentalCoroutinesApi::class)
class DeliveryViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private lateinit var repository: PagSmartRepository
    private lateinit var sessionManager: SessionManager

    private val testAddresses = listOf(
        Address(id = "1", name = "Casa", street = "Rua A", number = "1", complement = "", neighborhood = "Centro", city = "SP", state = "SP", zipCode = "01000-000", isDefault = true),
        Address(id = "2", name = "Trabalho", street = "Av B", number = "2", complement = "Sala 1", neighborhood = "Bela Vista", city = "SP", state = "SP", zipCode = "01310-100", isDefault = false)
    )

    @Before
    fun setup() {
        repository = mockk()
        sessionManager = SessionManager()
        sessionManager.token = "test_token"
    }

    @Test
    fun `loadAddresses success updates state with addresses`() = runTest {
        coEvery { repository.getAddresses(any()) } returns Response.success(
            AddressesResponse(success = true, data = testAddresses)
        )

        val viewModel = DeliveryViewModel(repository, sessionManager)
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertEquals(2, state.addresses.size)
        assertEquals("1", state.selectedAddressId)
        assertFalse(state.isLoading)
    }

    @Test
    fun `loadAddresses failure falls back to mock addresses`() = runTest {
        coEvery { repository.getAddresses(any()) } throws RuntimeException("Error")

        val viewModel = DeliveryViewModel(repository, sessionManager)
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertEquals(2, state.addresses.size)
        assertEquals("1", state.selectedAddressId)
    }

    @Test
    fun `selectAddress updates selectedAddressId`() = runTest {
        coEvery { repository.getAddresses(any()) } returns Response.success(
            AddressesResponse(success = true, data = testAddresses)
        )

        val viewModel = DeliveryViewModel(repository, sessionManager)
        advanceUntilIdle()

        viewModel.selectAddress("2")
        assertEquals("2", viewModel.uiState.value.selectedAddressId)
    }

    @Test
    fun `toggleAddForm shows and hides form`() = runTest {
        coEvery { repository.getAddresses(any()) } returns Response.success(
            AddressesResponse(success = true, data = testAddresses)
        )

        val viewModel = DeliveryViewModel(repository, sessionManager)
        advanceUntilIdle()

        assertFalse(viewModel.uiState.value.showAddForm)
        viewModel.toggleAddForm()
        assertTrue(viewModel.uiState.value.showAddForm)
        viewModel.toggleAddForm()
        assertFalse(viewModel.uiState.value.showAddForm)
    }

    @Test
    fun `saveAddress with empty fields shows validation errors`() = runTest {
        coEvery { repository.getAddresses(any()) } returns Response.success(
            AddressesResponse(success = true, data = testAddresses)
        )

        val viewModel = DeliveryViewModel(repository, sessionManager)
        advanceUntilIdle()

        viewModel.saveAddress()

        val form = viewModel.uiState.value.form
        assertNotNull(form.typeError)
        assertNotNull(form.zipCodeError)
        assertNotNull(form.streetError)
        assertNotNull(form.numberError)
        assertNotNull(form.neighborhoodError)
        assertNotNull(form.cityError)
        assertNotNull(form.stateError)
    }

    @Test
    fun `lookupZipCode updates form fields on success`() = runTest {
        coEvery { repository.getAddresses(any()) } returns Response.success(
            AddressesResponse(success = true, data = testAddresses)
        )
        coEvery { repository.getZipCode("01310100") } returns Response.success(
            ZipCodeResponse(success = true, data = ZipCodeData(zipCode = "01310-100", street = "Av Paulista", neighborhood = "Bela Vista", city = "São Paulo", state = "SP"), message = null)
        )

        val viewModel = DeliveryViewModel(repository, sessionManager)
        advanceUntilIdle()

        viewModel.lookupZipCode("01310100")
        advanceUntilIdle()

        val form = viewModel.uiState.value.form
        assertEquals("Av Paulista", form.street)
        assertEquals("Bela Vista", form.neighborhood)
        assertEquals("São Paulo", form.city)
        assertEquals("SP", form.state)
        assertFalse(viewModel.uiState.value.isLoadingZip)
    }

    @Test
    fun `getSelectedAddress returns correct address`() = runTest {
        coEvery { repository.getAddresses(any()) } returns Response.success(
            AddressesResponse(success = true, data = testAddresses)
        )

        val viewModel = DeliveryViewModel(repository, sessionManager)
        advanceUntilIdle()

        viewModel.selectAddress("2")
        val selected = viewModel.getSelectedAddress()
        assertNotNull(selected)
        assertEquals("Trabalho", selected?.name)
    }

    @Test
    fun `loadAddresses does nothing without token`() = runTest {
        sessionManager.token = null

        val viewModel = DeliveryViewModel(repository, sessionManager)
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertTrue(state.addresses.isEmpty())
        assertFalse(state.isLoading)
    }
}
