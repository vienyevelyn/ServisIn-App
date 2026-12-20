
package org.umn.servis_in_project.navigation

import android.net.Uri

sealed class Screen(val route: String) {

    // Authentication and main navigation
    data object Onboarding : Screen("onboarding")
    data object Login : Screen("login")
    data object WorkerLogin : Screen("worker_login")
    data object Signup : Screen("signup")
    data object Home : Screen("home")
    data object WorkerHome : Screen("worker_home")
    data object Category : Screen("category")

    // Workers
    data object WorkersByCategory : Screen("workers/{categoryId}") {
        fun createRoute(categoryId: Int?): String =
            "workers/${categoryId ?: -1}"
    }

    data object WorkerProfile : Screen("worker_profile/{workerId}") {
        fun createRoute(workerId: String): String =
            "worker_profile/${Uri.encode(workerId)}"
    }

    // Booking and orders
    data object Booking : Screen("booking/{workerId}") {
        fun createRoute(workerId: Int): String =
            "booking/$workerId"
    }

    data object Order : Screen("order")

    data object OrderDetail : Screen("order_detail")

    data object OrderDetailHistory : Screen("order_detail_history/{bookingId}") {
        fun createRoute(bookingId: Int): String =
            "order_detail_history/$bookingId"
    }

    data object Payment : Screen("payment")

    // Camera
    data object Camera : Screen("camera")

    // Location
    data object LocationPick : Screen("Location_pick")
}
