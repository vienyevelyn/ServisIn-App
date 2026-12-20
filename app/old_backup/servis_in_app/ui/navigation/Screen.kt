package org.umn.servis_in_app.ui.navigation

sealed class Screen(val route: String) {
    object Onboarding : Screen("onboarding")
    object Login : Screen("login")
    object Signup : Screen("signup")

    object Home : Screen("Home")

    object Category : Screen("Category")

    object Worker : Screen("Worker")

    object WorkerProfile : Screen("WorkerProfile/{workerId}") {
        fun createRoute(workerId: String) = "WorkerProfile/$workerId"
    }

    object Booking : Screen("Booking/{workerId}") {
        fun createRoute(workerId: String) = "booking/$workerId"
    }

    object Order : Screen("Order")

    object OrderDetail : Screen("OrderDetail")
    
    object OrderDetailHistory : Screen("OrderDetailHistory/{bookingId}") {
        fun createRoute(bookingId: Int) = "OrderDetailHistory/$bookingId"
    }

    object OrderSummary : Screen("OrderSummary/{bookingId}") {
        fun createRoute(bookingId: Int) = "OrderSummary/$bookingId"
    }

    object Payment : Screen("Payment")

    object WorkerLogin : Screen("WorkerLogin")

    object Camera : Screen("CameraScreen")

}