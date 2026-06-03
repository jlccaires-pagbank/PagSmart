package com.jlccaires.pagsmart.ui

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.jlccaires.pagsmart.data.model.LoginResponse
import com.jlccaires.pagsmart.data.network.ApiService
import com.jlccaires.pagsmart.data.repository.PagSmartRepository
import com.jlccaires.pagsmart.ui.login.LoginScreen
import com.jlccaires.pagsmart.ui.login.LoginViewModel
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

class LoginScreenTest : KoinTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private val testModule = module {
        single<ApiService> {
            object : ApiService {
                override suspend fun login(request: com.jlccaires.pagsmart.data.model.LoginRequest) =
                    Response.success(LoginResponse(success = true, token = "token", user = null, message = null))
                override suspend fun getMachines() = throw NotImplementedError()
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
        viewModel { LoginViewModel(get(), get()) }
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
    fun loginScreen_displaysWelcomeText() {
        composeTestRule.setContent {
            PagSmartTheme { LoginScreen(onLoginSuccess = {}) }
        }
        composeTestRule.onNodeWithText("Bem-vindo!").assertIsDisplayed()
    }

    @Test
    fun loginScreen_displaysSubtitle() {
        composeTestRule.setContent {
            PagSmartTheme { LoginScreen(onLoginSuccess = {}) }
        }
        composeTestRule.onNodeWithText("Faça login para comprar sua maquininha").assertIsDisplayed()
    }

    @Test
    fun loginScreen_displaysLoginButton() {
        composeTestRule.setContent {
            PagSmartTheme { LoginScreen(onLoginSuccess = {}) }
        }
        composeTestRule.onNodeWithText("Entrar").assertIsDisplayed()
        composeTestRule.onNodeWithText("Entrar").assertIsEnabled()
    }

    @Test
    fun loginScreen_displaysSignUpLink() {
        composeTestRule.setContent {
            PagSmartTheme { LoginScreen(onLoginSuccess = {}) }
        }
        composeTestRule.onNodeWithText("Não tem uma conta?").assertIsDisplayed()
        composeTestRule.onNodeWithText("Cadastre-se").assertIsDisplayed()
    }

    @Test
    fun loginScreen_displaysForgotPasswordLink() {
        composeTestRule.setContent {
            PagSmartTheme { LoginScreen(onLoginSuccess = {}) }
        }
        composeTestRule.onNodeWithText("Esqueceu a senha?").assertIsDisplayed()
    }

    @Test
    fun loginScreen_showsEmailError_whenEmptySubmit() {
        composeTestRule.setContent {
            PagSmartTheme { LoginScreen(onLoginSuccess = {}) }
        }
        composeTestRule.onNodeWithText("Entrar").performClick()
        composeTestRule.onNodeWithText("E-mail é obrigatório").assertIsDisplayed()
    }

    @Test
    fun loginScreen_showsPasswordError_whenEmptySubmit() {
        composeTestRule.setContent {
            PagSmartTheme { LoginScreen(onLoginSuccess = {}) }
        }
        composeTestRule.onNodeWithText("Entrar").performClick()
        composeTestRule.onNodeWithText("Senha é obrigatória").assertIsDisplayed()
    }
}
