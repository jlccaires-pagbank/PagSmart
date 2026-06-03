package com.jlccaires.pagsmart.unit

import com.jlccaires.pagsmart.data.model.Address
import com.jlccaires.pagsmart.data.model.Machine
import com.jlccaires.pagsmart.data.model.PaymentMethod
import com.jlccaires.pagsmart.ui.checkout.CheckoutViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test

class CheckoutViewModelTest {

    private lateinit var viewModel: CheckoutViewModel

    private val testMachine = Machine(
        id = "1",
        name = "Minizinha Chip 3",
        price = 24.90,
        image = "https://example.com/img.png",
        features = listOf("Chip integrado", "Bluetooth"),
        installments = 12,
        installmentPrice = 2.08,
        taxRate = "1,99%"
    )

    private val testAddress = Address(
        id = "1",
        name = "Casa",
        street = "Rua das Flores",
        number = "123",
        complement = "Apto 45",
        neighborhood = "Jardim Paulista",
        city = "São Paulo",
        state = "SP",
        zipCode = "01234-567"
    )

    @Before
    fun setup() {
        viewModel = CheckoutViewModel()
    }

    @Test
    fun `initial state has no machine selected`() {
        val state = viewModel.state.value
        assertNull(state.machine)
        assertEquals(1, state.quantity)
        assertEquals(PaymentMethod.Credit, state.paymentMethod)
        assertEquals(0.0, state.total, 0.001)
    }

    @Test
    fun `selectMachine sets machine and calculates totals`() {
        viewModel.selectMachine(testMachine)
        val state = viewModel.state.value

        assertEquals(testMachine, state.machine)
        assertEquals(1, state.quantity)
        assertEquals(PaymentMethod.Credit, state.paymentMethod)
        assertEquals(24.90, state.subtotal, 0.001)
        assertEquals(0.0, state.discount, 0.001)
        assertEquals(24.90, state.total, 0.001)
    }

    @Test
    fun `incrementQuantity increases quantity and recalculates`() {
        viewModel.selectMachine(testMachine)
        viewModel.incrementQuantity()
        val state = viewModel.state.value

        assertEquals(2, state.quantity)
        assertEquals(49.80, state.subtotal, 0.001)
        assertEquals(49.80, state.total, 0.001)
    }

    @Test
    fun `incrementQuantity does not exceed 10`() {
        viewModel.selectMachine(testMachine)
        repeat(15) { viewModel.incrementQuantity() }
        assertEquals(10, viewModel.state.value.quantity)
    }

    @Test
    fun `decrementQuantity decreases quantity`() {
        viewModel.selectMachine(testMachine)
        viewModel.incrementQuantity()
        viewModel.incrementQuantity()
        viewModel.decrementQuantity()
        assertEquals(2, viewModel.state.value.quantity)
    }

    @Test
    fun `decrementQuantity does not go below 1`() {
        viewModel.selectMachine(testMachine)
        viewModel.decrementQuantity()
        assertEquals(1, viewModel.state.value.quantity)
    }

    @Test
    fun `selectPaymentMethod pix applies 5 percent discount`() {
        viewModel.selectMachine(testMachine)
        viewModel.incrementQuantity() // qty = 2, subtotal = 49.80
        viewModel.selectPaymentMethod(PaymentMethod.Pix)
        val state = viewModel.state.value

        assertEquals(PaymentMethod.Pix, state.paymentMethod)
        assertEquals(49.80, state.subtotal, 0.001)
        assertEquals(49.80 * 0.05, state.discount, 0.001)
        assertEquals(49.80 - (49.80 * 0.05), state.total, 0.001)
    }

    @Test
    fun `selectPaymentMethod credit has no discount`() {
        viewModel.selectMachine(testMachine)
        viewModel.selectPaymentMethod(PaymentMethod.Pix)
        viewModel.selectPaymentMethod(PaymentMethod.Credit)
        val state = viewModel.state.value

        assertEquals(0.0, state.discount, 0.001)
        assertEquals(24.90, state.total, 0.001)
    }

    @Test
    fun `selectAddress updates state`() {
        viewModel.selectAddress(testAddress)
        assertEquals(testAddress, viewModel.state.value.selectedAddress)
    }

    @Test
    fun `setOrderNumber updates state`() {
        viewModel.setOrderNumber("#123456")
        assertEquals("#123456", viewModel.state.value.orderNumber)
    }

    @Test
    fun `reset clears all state`() {
        viewModel.selectMachine(testMachine)
        viewModel.incrementQuantity()
        viewModel.selectPaymentMethod(PaymentMethod.Pix)
        viewModel.selectAddress(testAddress)
        viewModel.setOrderNumber("#123")

        viewModel.reset()
        val state = viewModel.state.value

        assertNull(state.machine)
        assertEquals(1, state.quantity)
        assertEquals(PaymentMethod.Credit, state.paymentMethod)
        assertEquals(0.0, state.total, 0.001)
        assertNull(state.selectedAddress)
        assertNull(state.orderNumber)
    }
}
