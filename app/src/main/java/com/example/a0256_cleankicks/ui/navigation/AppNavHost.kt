package com.example.a0256_cleankicks.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.a0256_cleankicks.data.remote.RetrofitClient
import com.example.a0256_cleankicks.ui.screen.auth.LoginScreen
import com.example.a0256_cleankicks.ui.screen.auth.RegisterScreen
import com.example.a0256_cleankicks.ui.screen.home.CustomerHomeScreen
import com.example.a0256_cleankicks.ui.screen.home.HomePlaceholder
import com.example.a0256_cleankicks.ui.screen.order.CreateOrderScreen
import com.example.a0256_cleankicks.ui.screen.order.OrderDetailScreen
import com.example.a0256_cleankicks.ui.screen.profil.ProfileScreen

object Routes {
    const val LOGIN = "login"
    const val REGISTER = "register"
    const val CUSTOMER_HOME = "customer_home"
    const val ADMIN_HOME = "admin_home"
    const val PROFILE = "profile"
    const val ORDER_CREATE = "order_create/{serviceId}"
    const val ORDER_DETAIL = "order_detail/{orderId}"
}

@Composable
fun AppNavHost() {
    val nav = rememberNavController()
    val tm = RetrofitClient.tokenManager

    val start = when {
        !tm.isLoggedIn -> Routes.LOGIN
        tm.role == "ADMIN" -> Routes.ADMIN_HOME
        else -> Routes.CUSTOMER_HOME
    }

    fun goHome(role: String) {
        val dest = if (role == "ADMIN") Routes.ADMIN_HOME else Routes.CUSTOMER_HOME
        nav.navigate(dest) { popUpTo(nav.graph.id) { inclusive = true } }
    }
    fun goLogin() {
        nav.navigate(Routes.LOGIN) { popUpTo(nav.graph.id) { inclusive = true } }
    }

    NavHost(navController = nav, startDestination = start) {
        composable(Routes.LOGIN) {
            LoginScreen(onLoginSuccess = { goHome(it) }, onGoRegister = { nav.navigate(Routes.REGISTER) })
        }
        composable(Routes.REGISTER) {
            RegisterScreen(onRegistered = { nav.popBackStack() }, onBack = { nav.popBackStack() })
        }
        composable(Routes.CUSTOMER_HOME) {
            CustomerHomeScreen(
                onOrderService = { nav.navigate("order_create/$it") },
                onOpenOrder = { nav.navigate("order_detail/$it") },
                onProfile = { nav.navigate(Routes.PROFILE) }
            )
        }
        composable(
            Routes.ORDER_CREATE,
            arguments = listOf(navArgument("serviceId") { type = NavType.IntType })
        ) { e ->
            CreateOrderScreen(
                serviceId = e.arguments!!.getInt("serviceId"),
                onBack = { nav.popBackStack() },
                onDone = { nav.popBackStack() }
            )
        }
        composable(
            Routes.ORDER_DETAIL,
            arguments = listOf(navArgument("orderId") { type = NavType.IntType })
        ) { e ->
            OrderDetailScreen(
                orderId = e.arguments!!.getInt("orderId"),
                onBack = { nav.popBackStack() }
            )
        }
        composable(Routes.ADMIN_HOME) {
            HomePlaceholder("Dashboard Admin", onProfile = { nav.navigate(Routes.PROFILE) })
        }
        composable(Routes.PROFILE) {
            ProfileScreen(onBack = { nav.popBackStack() }, onLogout = { goLogin() })
        }
    }
}