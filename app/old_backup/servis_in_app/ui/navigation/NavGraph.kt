package org.umn.servis_in_app.ui.navigation

import android.net.Uri
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import org.umn.kiara0866week09_a.ui.screens.CameraScreen
import androidx.navigation.navArgument
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import org.umn.servis_in_app.data.model.BookingDraft
import org.umn.servis_in_app.data.repository.OrderRepository
import org.umn.servis_in_app.di.SupabaseModule
import org.umn.servis_in_app.viewModel.OrderViewModel
import org.umn.servis_in_app.viewModel.OrderViewModelFactory
import org.umn.servis_in_app.ui.screens.Worker.WorkerProfileScreen
import org.umn.servis_in_app.ui.viewModel.WorkerRoute
import org.umn.servis_in_app.ui.screens.auth.LoginScreen
import org.umn.servis_in_app.ui.screens.auth.SignupScreen
import org.umn.servis_in_app.ui.screens.category.CategoryRoute
import org.umn.servis_in_app.ui.screens.home.HomeRoute
import org.umn.servis_in_app.ui.screens.order.BookingScreen
import org.umn.servis_in_app.ui.screens.order.OrderDetailHistoryScreen
import org.umn.servis_in_app.ui.screens.order.OrderDetailScreen
import org.umn.servis_in_app.ui.screens.order.OrderScreen
import org.umn.servis_in_app.ui.screens.order.PaymentScreen
import org.umn.servis_in_app.ui.screens.splash.OnboardingScreen
import org.umn.servis_in_app.ui.screens.worker_account.auth.WorkerLoginScreen
import org.umn.servis_in_app.ui.viewModel.WorkerProfileViewModel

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
                onNavigateToWorkersByCategory = { categoryId ->
                    if (categoryId != null) {
                        navController.navigate("${Screen.Worker.route}?categoryId=$categoryId")
                    } else {
                        navController.navigate(Screen.Worker.route)
                    }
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
            CategoryRoute(
                onBackClick = {
                    navController.popBackStack()
                },
                onBookNowClick = { categoryItem ->
                    val categoryId = categoryItem.categoryId
                    if (categoryId != null) {
                        navController.navigate("${Screen.Worker.route}?categoryId=$categoryId")
                    } else {
                        navController.navigate(Screen.Worker.route)
                    }
                }
            )
        }

        composable(
            route = "${Screen.Worker.route}?categoryId={categoryId}",
            arguments = listOf(
                navArgument("categoryId") {
                    type = NavType.IntType
                    defaultValue = -1
                }
            )
        ) { backStackEntry ->
            val categoryIdArg = backStackEntry.arguments?.getInt("categoryId") ?: -1
            val selectedCategoryId = categoryIdArg.takeIf { it != -1 }

            WorkerRoute(
                categoryId = selectedCategoryId,
                onBackClick = {
                    navController.popBackStack()
                },
                onWorkerClick = { worker ->
                    navController.navigate(
                        Screen.WorkerProfile.createRoute(
                            worker.id.toString()
                        )
                    )
                }
            )
        }

        composable(
            route = Screen.WorkerProfile.route,
            arguments = listOf(navArgument("workerId") { type = NavType.StringType })
        ) { backStackEntry ->
            val viewModel: WorkerProfileViewModel = viewModel(
                viewModelStoreOwner = backStackEntry
            )

            val workerId = backStackEntry.arguments
                ?.getString("workerId")

            WorkerProfileScreen(
                onBackClick = {
                    navController.popBackStack()
                },
                onJadwalkanClick = {
                    workerId?.let {
                        navController.navigate(
                            Screen.Booking.createRoute(it)
                        )
                    }
                },
                viewModel = viewModel
            )
        }


        // BOOKING SCREEN
        composable(
            route = Screen.Booking.route,
            arguments = listOf(
                navArgument("workerId") {
                    type = NavType.StringType
                }
            )
        ) { backStackEntry ->

            val workerId = backStackEntry.arguments
                ?.getString("workerId")
                ?.toIntOrNull()

            if (workerId != null) {
                BookingScreen(
                    navController = navController,
                    workerId = workerId,
                    onBackClick = {
                        navController.popBackStack()
                    },
                    onOrderClick = { bookingDraft ->
                        val bookingJson = Json.encodeToString(bookingDraft)

                        navController.currentBackStackEntry
                            ?.savedStateHandle
                            ?.set("booking_draft", bookingJson)

                        navController.navigate(Screen.OrderDetail.route)
                    }
                )
            }
        }

        // ORDER LIST
        composable(route = Screen.Order.route) {
            OrderScreen(
                onBackClick = {
                    navController.navigate(Screen.Home.route) {
                        popUpTo(Screen.Home.route) {
                            inclusive = true
                        }
                    }
                },
                onDetailsClick = { bookingId ->
                    navController.navigate(
                        Screen.OrderDetailHistory.createRoute(bookingId)
                    )
                }
            )
        }

        // ORDER DETAIL (saved order, opened from My Order list)
        composable(
            route = Screen.OrderDetailHistory.route,
            arguments = listOf(
                navArgument("bookingId") { type = NavType.IntType }
            )
        ) { backStackEntry ->
            val bookingId = backStackEntry.arguments?.getInt("bookingId")

            if (bookingId != null) {
                val orderEntry = remember(backStackEntry) {
                    navController.getBackStackEntry(Screen.Order.route)
                }
                val orderViewModel: OrderViewModel = viewModel(
                    viewModelStoreOwner = orderEntry,
                    factory = OrderViewModelFactory(OrderRepository(SupabaseModule.client))
                )
                val orderState by orderViewModel.uiState.collectAsState()

                LaunchedEffect(Unit) {
                    if (orderState.bookings.isEmpty()) orderViewModel.loadBookings()
                }

                OrderDetailHistoryScreen(
                    bookingId = bookingId,
                    booking = orderState.bookings.firstOrNull {
                        it.booking.bookingId == bookingId
                    },
                    isBookingLoading = orderState.isLoading ||
                            (orderState.bookings.isEmpty() && orderState.error == null),
                    bookingError = orderState.error,
                    onBackClick = {
                        navController.popBackStack()
                    }
                )
            }
        }


        // ORDER DETAIL
        composable(route = Screen.OrderDetail.route) {

            val bookingJson = navController.previousBackStackEntry
                ?.savedStateHandle
                ?.get<String>("booking_draft")

            val bookingDraft = bookingJson?.let {
                Json.decodeFromString<BookingDraft>(it)
            }

            val photoUri = bookingDraft?.photoUri?.let {
                Uri.parse(it)
            }

            if (bookingDraft != null) {
                OrderDetailScreen(
                    booking = bookingDraft,
                    onBackClick = {
                        navController.popBackStack()
                    },
                    onBayarClick = {
                        navController.currentBackStackEntry
                            ?.savedStateHandle
                            ?.set("booking_draft", bookingJson)

                        navController.navigate(Screen.Payment.route)
                    }
                )
            }
        }

        // PAYMENT
        composable(route = Screen.Payment.route) {

            val bookingJson = navController.previousBackStackEntry
                ?.savedStateHandle
                ?.get<String>("booking_draft")

            val bookingDraft = bookingJson?.let {
                Json.decodeFromString<BookingDraft>(it)
            }

            if (bookingDraft != null) {
                PaymentScreen(
                    booking = bookingDraft,
                    onBackClick = {
                        navController.popBackStack()
                    },
                    onOrderClick = { paymentMethod, total ->
                        navController.navigate(Screen.Order.route) {
                            // Remove Booking, OrderDetail, and Payment from the back stack
                            popUpTo(Screen.Home.route) {
                                inclusive = false
                            }
                            launchSingleTop = true
                        }
                    }
                )
            }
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