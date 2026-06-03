package com.jlccaires.pagsmart.navigation

import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.LocalViewModelStoreOwner
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.jlccaires.pagsmart.ui.checkout.CheckoutViewModel
import com.jlccaires.pagsmart.ui.conclusion.ConclusionScreen
import com.jlccaires.pagsmart.ui.confirmation.ProductConfirmationScreen
import com.jlccaires.pagsmart.ui.delivery.DeliveryAddressScreen
import com.jlccaires.pagsmart.ui.home.HomeScreen
import com.jlccaires.pagsmart.ui.login.LoginScreen
import com.jlccaires.pagsmart.ui.machines.MachinesViewModel
import org.koin.androidx.compose.koinViewModel

object Routes {
    const val LOGIN = "login"
    const val HOME = "home"
    const val CONFIRMATION = "confirmation/{machineId}"
    const val DELIVERY = "delivery"
    const val CONCLUSION = "conclusion"

    fun confirmation(machineId: String) = "confirmation/$machineId"
}

@Composable
fun AppNavGraph(
    navController: NavHostController = rememberNavController()
) {
    // Shared ViewModel scoped to the Activity (survives navigation)
    val viewModelStoreOwner = checkNotNull(LocalViewModelStoreOwner.current)
    val checkoutViewModel: CheckoutViewModel = koinViewModel(viewModelStoreOwner = viewModelStoreOwner)
    val machinesViewModel: MachinesViewModel = koinViewModel(viewModelStoreOwner = viewModelStoreOwner)

    NavHost(
        navController = navController,
        startDestination = Routes.LOGIN
    ) {
        composable(Routes.LOGIN) {
            LoginScreen(
                onLoginSuccess = {
                    navController.navigate(Routes.HOME) {
                        popUpTo(Routes.LOGIN) { inclusive = true }
                    }
                }
            )
        }

        composable(Routes.HOME) {
            HomeScreen(
                onProductSelected = { machineId ->
                    navController.navigate(Routes.confirmation(machineId))
                },
                onLogout = {
                    navController.navigate(Routes.LOGIN) {
                        popUpTo(0) { inclusive = true }
                    }
                }
            )
        }

        composable(
            route = Routes.CONFIRMATION,
            arguments = listOf(navArgument("machineId") { type = NavType.StringType })
        ) { backStackEntry ->
            val machineId = backStackEntry.arguments?.getString("machineId") ?: return@composable
            ProductConfirmationScreen(
                machineId = machineId,
                checkoutViewModel = checkoutViewModel,
                machinesViewModel = machinesViewModel,
                onBack = { navController.popBackStack() },
                onContinue = { navController.navigate(Routes.DELIVERY) }
            )
        }

        composable(Routes.DELIVERY) {
            DeliveryAddressScreen(
                checkoutViewModel = checkoutViewModel,
                onBack = { navController.popBackStack() },
                onContinue = { navController.navigate(Routes.CONCLUSION) }
            )
        }

        composable(Routes.CONCLUSION) {
            ConclusionScreen(
                checkoutViewModel = checkoutViewModel,
                onBackToHome = {
                    checkoutViewModel.reset()
                    navController.navigate(Routes.HOME) {
                        popUpTo(Routes.HOME) { inclusive = true }
                    }
                }
            )
        }
    }
}
