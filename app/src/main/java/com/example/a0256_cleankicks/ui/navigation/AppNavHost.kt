package com.example.a0256_cleankicks.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.a0256_cleankicks.data.remote.RetrofitClient
import com.example.a0256_cleankicks.ui.screen.admin.AdminOrderDetailScreen
import com.example.a0256_cleankicks.ui.screen.admin.ServiceFormScreen
import com.example.a0256_cleankicks.ui.screen.admin.TrackingFormScreen
import com.example.a0256_cleankicks.ui.screen.auth.LoginScreen
import com.example.a0256_cleankicks.ui.screen.auth.RegisterScreen
import com.example.a0256_cleankicks.ui.screen.home.AdminHomeScreen
import com.example.a0256_cleankicks.ui.screen.home.CustomerHomeScreen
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
    const val ADMIN_ORDER = "admin_order/{orderId}"
    const val SERVICE_FORM = "service_form/{serviceId}"
    const val TRACKING_FORM = "tracking_form/{orderId}/{logId}"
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
    val intArg = { name: String -> navArgument(name) { type = NavType.IntType } }

    NavHost(navController = nav, startDestination = start) {
        // ---------- AUTH ----------
        composable(Routes.LOGIN) {
            LoginScreen(onLoginSuccess = { goHome(it) }, onGoRegister = { nav.navigate(Routes.REGISTER) })
        }
        composable(Routes.REGISTER) {
            RegisterScreen(onRegistered = { nav.popBackStack() }, onBack = { nav.popBackStack() })
        }
        composable(Routes.PROFILE) {
            ProfileScreen(onBack = { nav.popBackStack() }, onLogout = { goLogin() })
        }

        // ---------- CUSTOMER ----------
        composable(Routes.CUSTOMER_HOME) {
            CustomerHomeScreen(
                onOrderService = { nav.navigate("order_create/$it") },
                onOpenOrder = { nav.navigate("order_detail/$it") },
                onProfile = { nav.navigate(Routes.PROFILE) }
            )
        }
        composable(Routes.ORDER_CREATE, arguments = listOf(intArg("serviceId"))) { e ->
            CreateOrderScreen(
                serviceId = e.arguments!!.getInt("serviceId"),
                onBack = { nav.popBackStack() },
                onDone = { nav.popBackStack() }
            )
        }
        composable(Routes.ORDER_DETAIL, arguments = listOf(intArg("orderId"))) { e ->
            OrderDetailScreen(orderId = e.arguments!!.getInt("orderId"), onBack = { nav.popBackStack() })
        }

        // ---------- ADMIN ----------
        composable(Routes.ADMIN_HOME) {
            AdminHomeScreen(
                onOpenOrder = { nav.navigate("admin_order/$it") },
                onServiceForm = { nav.navigate("service_form/$it") },
                onProfile = { nav.navigate(Routes.PROFILE) }
            )
        }
        composable(Routes.SERVICE_FORM, arguments = listOf(intArg("serviceId"))) { e ->
            ServiceFormScreen(
                serviceId = e.arguments!!.getInt("serviceId"),
                onBack = { nav.popBackStack() },
                onDone = { nav.popBackStack() }
            )
        }
        composable(Routes.ADMIN_ORDER, arguments = listOf(intArg("orderId"))) { e ->
            val orderId = e.arguments!!.getInt("orderId")
            AdminOrderDetailScreen(
                orderId = orderId,
                onBack = { nav.popBackStack() },
                onTrackingForm = { logId -> nav.navigate("tracking_form/$orderId/$logId") }
            )
        }
        composable(Routes.TRACKING_FORM, arguments = listOf(intArg("orderId"), intArg("logId"))) { e ->
            TrackingFormScreen(
                orderId = e.arguments!!.getInt("orderId"),
                logId = e.arguments!!.getInt("logId"),
                onBack = { nav.popBackStack() },
                onDone = { nav.popBackStack() }
            )
        }
    }
}