package org.umn.servis_in_app.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import org.umn.kiara0866week09_a.ui.screens.CameraScreen
import org.umn.servis_in_app.ui.screens.Worker.WorkerProfileScreen
import org.umn.servis_in_app.ui.screens.Worker.WorkerScreen
import org.umn.servis_in_app.ui.screens.auth.LoginScreen
import org.umn.servis_in_app.ui.screens.auth.SignupScreen
import org.umn.servis_in_app.ui.screens.category.CategoryScreen
import org.umn.servis_in_app.ui.screens.home.HomeRoute
import org.umn.servis_in_app.ui.screens.order.BookingScreen
import org.umn.servis_in_app.ui.screens.order.OrderDetailScreen
import org.umn.servis_in_app.ui.screens.order.OrderScreen
import org.umn.servis_in_app.ui.screens.order.PaymentScreen
import org.umn.servis_in_app.ui.screens.splash.OnboardingScreen
import org.umn.servis_in_app.ui.screens.worker_account.auth.WorkerLoginScreen

@Composable
fun AppNavGraph(navController: NavHostController) {
    NavHost(
        navController = navController,
        startDestination = Screen.Onboarding.route
    ) {
        composable(route = Screen.Onboarding.route) {
            OnboardingScreen(
                onNavigateToLogin = {
                    navController.navigate(Screen.Login.route) {
                        popUpTo(Screen.Onboarding.route) { inclusive = true }
                    }
                }
            )
        }

        composable(route = Screen.Login.route) {
            LoginScreen(
                onNavigateToRegister = {
                    navController.navigate(Screen.Signup.route)
                },
                onLoginSuccess = {
                    navController.navigate(Screen.Home.route) {
                        popUpTo(Screen.Login.route) { inclusive = true }
                    }
                }
            )
        }

        composable(route = Screen.Signup.route) {
            SignupScreen(
                onNavigateToLogin = {
                    navController.popBackStack()
                },
                onSignupSuccess = {
                    navController.popBackStack()
                }
            )
        }

        composable(route = Screen.Home.route) {
            HomeRoute(
                onNavigateToCategory = {
                    navController.navigate(Screen.Category.route)
                },
                onNavigateToCategoryRoute = {
                    navController.navigate(Screen.Category.route)
                },
                onNavigateToLocation = {
                    // Arahkan ke halaman lokasi jika sudah tersedia
                },
                onNavigateToOrder = {
                    navController.navigate(Screen.Order.route)
                },
                onNavigateToLogin = {
                    navController.navigate(Screen.Login.route) {
                        popUpTo(Screen.Home.route) { inclusive = true }
                    }
                }
            )
        }

        composable(route = Screen.Category.route) {
            CategoryScreen(
                onBackClick = {
                    navController.popBackStack()
                },
                onBookNowClick = {
                    navController.navigate(Screen.Worker.route)
                }
            )
        }

        composable(route = Screen.Worker.route) {
            WorkerScreen(
                onWorkerClick = {
                    navController.navigate(Screen.WorkerProfile.route)
                }
            )
        }

        composable(route = Screen.WorkerProfile.route) {
            WorkerProfileScreen(
                onBackClick = {
                    navController.popBackStack()
                },
                onJadwalkanClick = {
                    navController.navigate(Screen.Booking.route)
                }
            )
        }

        composable(route = Screen.Booking.route) {
            BookingScreen(
                navController = navController,
                onBackClick = {
                    navController.popBackStack()
                },
                onOrderClick = {
                    navController.navigate(Screen.Order.route)
                }
            )
        }

        composable(route = Screen.Order.route) {
            OrderScreen(
                onBackClick = {
                    navController.navigate(Screen.Home.route) {
                        popUpTo(Screen.Home.route) { inclusive = true }
                    }
                },
                onDetailsClick = {
                    navController.navigate(Screen.OrderDetail.route)
                }
            )
        }

        composable(route = Screen.OrderDetail.route) {
            OrderDetailScreen(
                onBackClick = {
                    navController.popBackStack()
                },
                onBayarClick = {
                    navController.navigate(Screen.Payment.route)
                }
            )
        }

        composable(route = Screen.Payment.route) {
            PaymentScreen(
                onBackClick = {
                    navController.popBackStack()
                },
                onOrderClick = {
                    navController.navigate(Screen.Home.route) {
                        popUpTo(Screen.Home.route) { inclusive = true }
                    }
                }
            )
        }

        composable(route = Screen.WorkerLogin.route) {
            WorkerLoginScreen(
                onNavigatetoUser = {
                    navController.navigate(Screen.Login.route)
                },
                onLoginSuccess = {
                    navController.navigate(Screen.Home.route) {
                        popUpTo(Screen.WorkerLogin.route) { inclusive = true }
                    }
                }
            )
        }

        composable(route = Screen.Camera.route) {
            CameraScreen(
                onBackClick = {
                    navController.popBackStack()
                },
                onPhotoCaptured = { photoUri ->
                    navController.previousBackStackEntry
                        ?.savedStateHandle
                        ?.set("captured_photo", photoUri)

                    navController.popBackStack()
                }
            )
        }


    }
}