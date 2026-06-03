package com.jlccaires.pagsmart.ui

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import com.jlccaires.pagsmart.data.model.Machine
import com.jlccaires.pagsmart.data.model.MachinesResponse
import com.jlccaires.pagsmart.data.network.ApiService
import com.jlccaires.pagsmart.data.repository.PagSmartRepository
import com.jlccaires.pagsmart.ui.checkout.CheckoutViewModel
import com.jlccaires.pagsmart.ui.confirmation.ProductConfirmationScreen
import com.jlccaires.pagsmart.ui.machines.MachinesViewModel
import com.jlccaires.pagsmart.ui.theme.PagSmartTheme
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.koin.core.context.startKoin
import org.koin.core.context.stopKoin
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module
import org.koin.test.KoinTest
import retrofit2.Response

class ProductConfirmationScreenTest : KoinTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private val testMachine = Machine(
        id = "1", name = "Minizinha Chip 3", price = 24.90, image = "https://i.imgur.com/MNjQctm.png",
        features = listOf("Chip integrado", "Bluetooth", "Bateria de longa duração"),
        installments = 12, installmentPrice = 2.08, taxRate = "1,99%"
    )

    private lateinit var checkoutViewModel: CheckoutViewModel
    private lateinit var machinesViewModel: MachinesViewModel

    private val testModule = module {
        single<ApiService> {
            object : ApiService {
                override suspend fun login(request: com.jlccaires.pagsmart.data.model.LoginRequest) = throw NotImplementedError()
                override suspend fun getMachines() = Response.success(MachinesResponse(success = true, data = listOf(testMachine)))
                override suspend fun getMachine(id: String) = throw NotImplementedError()
                override suspend fun getUserProfile(token: String) = throw NotImplementedError()
                override suspend fun getAddresses(token: String) = throw NotImplementedError()
                override suspend fun addAddress(token: String, request: com.jlccaires.pagsmart.data.model.AddAddressRequest) = throw NotImplementedError()
                override suspend fun createOrder(token: String, request: com.jlccaires.pagsmart.data.model.CreateOrderRequest) = throw NotImplementedError()
                override suspend fun getZipCode(cep: String) = throw NotImplementedError()
            }
        }
        single { PagSmartRepository(get()) }
        viewModel { MachinesViewModel(get()) }
        viewModel { CheckoutViewModel() }
    }

    @Before
    fun setup() {
        try { stopKoin() } catch (_: Exception) {}
        startKoin { modules(testModule) }
        checkoutViewModel = CheckoutViewModel()
        checkoutViewModel.selectMachine(testMachine)
        machinesViewModel = MachinesViewModel(PagSmartRepository(org.koin.java.KoinJavaComponent.get(ApiService::class.java)))
    }

    @After
    fun tearDown() {
        stopKoin()
    }

    @Test
    fun confirmationScreen_displaysProductName() {
        composeTestRule.setContent {
            PagSmartTheme {
                ProductConfirmationScreen(
                    machineId = "1",
                    checkoutViewModel = checkoutViewModel,
                    machinesViewModel = machinesViewModel,
                    onBack = {},
                    onContinue = {}
                )
            }
        }
        composeTestRule.onNodeWithText("Minizinha Chip 3").assertIsDisplayed()
    }

    @Test
    fun confirmationScreen_displaysQuantitySection() {
        composeTestRule.setContent {
            PagSmartTheme {
                ProductConfirmationScreen(
                    machineId = "1",
                    checkoutViewModel = checkoutViewModel,
                    machinesViewModel = machinesViewModel,
                    onBack = {},
                    onContinue = {}
                )
            }
        }
        composeTestRule.onNodeWithText("Quantidade").assertIsDisplayed()
    }

    @Test
    fun confirmationScreen_displaysPaymentMethods() {
        composeTestRule.setContent {
            PagSmartTheme {
                ProductConfirmationScreen(
                    machineId = "1",
                    checkoutViewModel = checkoutViewModel,
                    machinesViewModel = machinesViewModel,
                    onBack = {},
                    onContinue = {}
                )
            }
        }
        composeTestRule.onNodeWithText("Forma de Pagamento").assertIsDisplayed()
        composeTestRule.onNodeWithText("Cartão de Crédito").assertIsDisplayed()
        composeTestRule.onNodeWithText("PIX").assertIsDisplayed()
    }

    @Test
    fun confirmationScreen_displaysOrderSummary() {
        composeTestRule.setContent {
            PagSmartTheme {
                ProductConfirmationScreen(
                    machineId = "1",
                    checkoutViewModel = checkoutViewModel,
                    machinesViewModel = machinesViewModel,
                    onBack = {},
                    onContinue = {}
                )
            }
        }
        composeTestRule.onNodeWithText("Resumo do Pedido").assertIsDisplayed()
        composeTestRule.onNodeWithText("Continuar").assertIsDisplayed()
    }
}
