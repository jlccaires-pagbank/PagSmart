package com.jlccaires.pagsmart.ui

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.jlccaires.pagsmart.data.model.Machine
import com.jlccaires.pagsmart.data.model.MachinesResponse
import com.jlccaires.pagsmart.data.network.ApiService
import com.jlccaires.pagsmart.data.repository.PagSmartRepository
import com.jlccaires.pagsmart.ui.home.HomeScreen
import com.jlccaires.pagsmart.ui.machines.MachinesViewModel
import com.jlccaires.pagsmart.ui.profile.ProfileViewModel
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

class HomeScreenTest : KoinTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private val testMachines = listOf(
        Machine(id = "1", name = "Minizinha Chip 3", price = 24.90, image = "", features = listOf("Bluetooth"), installments = 12, installmentPrice = 2.08, taxRate = "1,99%")
    )

    private val testModule = module {
        single<ApiService> {
            object : ApiService {
                override suspend fun login(request: com.jlccaires.pagsmart.data.model.LoginRequest) = throw NotImplementedError()
                override suspend fun getMachines() = Response.success(MachinesResponse(success = true, data = testMachines))
                override suspend fun getMachine(id: String) = throw NotImplementedError()
                override suspend fun getUserProfile(token: String) = throw NotImplementedError()
                override suspend fun getAddresses(token: String) = throw NotImplementedError()
                override suspend fun addAddress(token: String, request: com.jlccaires.pagsmart.data.model.AddAddressRequest) = throw NotImplementedError()
                override suspend fun createOrder(token: String, request: com.jlccaires.pagsmart.data.model.CreateOrderRequest) = throw NotImplementedError()
                override suspend fun getZipCode(cep: String) = throw NotImplementedError()
            }
        }
        single { PagSmartRepository(get()) }
        single { com.jlccaires.pagsmart.data.session.SessionManager() }
        viewModel { MachinesViewModel(get()) }
        viewModel { ProfileViewModel(get(), get()) }
    }

    @Before
    fun setup() {
        try { stopKoin() } catch (_: Exception) {}
        startKoin { modules(testModule) }
    }

    @After
    fun tearDown() {
        stopKoin()
    }

    @Test
    fun homeScreen_displaysAppBarTitle() {
        composeTestRule.setContent {
            PagSmartTheme { HomeScreen(onProductSelected = {}, onLogout = {}) }
        }
        composeTestRule.onNodeWithText("PagBank").assertIsDisplayed()
        composeTestRule.onNodeWithText("Suas Maquininhas").assertIsDisplayed()
    }

    @Test
    fun homeScreen_displaysBottomTabs() {
        composeTestRule.setContent {
            PagSmartTheme { HomeScreen(onProductSelected = {}, onLogout = {}) }
        }
        composeTestRule.onNodeWithText("Maquininhas").assertIsDisplayed()
        composeTestRule.onNodeWithText("Perfil").assertIsDisplayed()
    }

    @Test
    fun homeScreen_showsMachinesListByDefault() {
        composeTestRule.setContent {
            PagSmartTheme { HomeScreen(onProductSelected = {}, onLogout = {}) }
        }
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("Escolha sua maquininha").assertIsDisplayed()
    }

    @Test
    fun homeScreen_switchesToProfileTab() {
        composeTestRule.setContent {
            PagSmartTheme { HomeScreen(onProductSelected = {}, onLogout = {}) }
        }
        composeTestRule.onNodeWithText("Perfil").performClick()
        composeTestRule.onNodeWithText("Sair").assertIsDisplayed()
    }
}
