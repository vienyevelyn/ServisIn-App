package org.umn.servis_in_project.navigation

sealed class Screen(val route: String) {
    data object Onboarding : Screen("onboarding")
    data object Login : Screen("login")
    data object WorkerLogin : Screen("worker_login")
    data object Signup : Screen("signup")
    data object Home : Screen("home")
    data object WorkerHome : Screen("worker_home")
    data object Category : Screen("category")

    data object WorkersByCategory : Screen("workers/{categoryId}") {
        fun createRoute(categoryId: Int?): String = "workers/${categoryId ?: -1}"
    }

    data object LocationPick : Screen("Location_pick")
}