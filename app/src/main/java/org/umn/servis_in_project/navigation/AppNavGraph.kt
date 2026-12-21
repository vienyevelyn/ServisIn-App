package org.umn.servis_in_project.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.navArgument
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import org.umn.servis_in_project.data.UserSessionStore
import org.umn.servis_in_project.data.local.ServisInDatabase
import org.umn.servis_in_project.data.model.BookingDraft
import org.umn.servis_in_project.data.repository.OrderRepository
import org.umn.servis_in_project.di.SupabaseModule
import org.umn.servis_in_project.ui.screens.Auth.LoginRoute
import org.umn.servis_in_project.ui.screens.Auth.SignupRoute
import org.umn.servis_in_project.ui.screens.Auth.WorkerLoginRoute
import org.umn.servis_in_project.ui.screens.Camera.CameraScreen
import org.umn.servis_in_project.ui.screens.Location.LocationRoute
import org.umn.servis_in_project.ui.screens.Onboarding.OnboardingScreen
import org.umn.servis_in_project.ui.screens.Order.BookingScreen
import org.umn.servis_in_project.ui.screens.Order.OrderDetailHistoryScreen
import org.umn.servis_in_project.ui.screens.Order.OrderDetailScreen
import org.umn.servis_in_project.ui.screens.Order.OrderScreen
import org.umn.servis_in_project.ui.screens.Order.PaymentScreen
import org.umn.servis_in_project.ui.screens.User.Category.CategoryRoute
import org.umn.servis_in_project.ui.screens.User.Worker.WorkerProfileScreen
import org.umn.servis_in_project.ui.screens.User.Worker.WorkerRoute
import org.umn.servis_in_project.ui.screens.WorkerUser.WorkerHomeRoute
import org.umn.servis_in_project.ui.screens.WorkerUser.WorkerHomeScreen
import org.umn.servis_in_project.ui.screens.home.HomeRoute
import org.umn.servis_in_project.viewmodel.Auth.AuthSessionState
import org.umn.servis_in_project.viewmodel.Auth.SessionViewModel
import org.umn.servis_in_project.viewmodel.Order.OrderViewModel
import org.umn.servis_in_project.viewmodel.Order.OrderViewModelFactory
import org.umn.servis_in_project.viewmodel.Worker.WorkerProfileViewModel

private const val SESSION_SPLASH_ROUTE = "session_splash"

@Composable
fun AppNavGraph(
    navController: NavHostController,
    modifier: Modifier = Modifier,
    sessionViewModel: SessionViewModel = viewModel(factory = SessionViewModel.factory())
) {
    val sessionState by sessionViewModel.sessionState.collectAsState()
    val isWorkerMode by sessionViewModel.isWorkerMode.collectAsState()
    val requiresLocationSetup by sessionViewModel.requiresLocationSetup.collectAsState()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route

    LaunchedEffect(
        sessionState,
        isWorkerMode,
        requiresLocationSetup,
        currentRoute
    ) {
        if (currentRoute == null) return@LaunchedEffect

        when (val state = sessionState) {
            is AuthSessionState.Loading -> {
                val isAuthOrSetupRoute = currentRoute == SESSION_SPLASH_ROUTE ||
                        currentRoute == Screen.Onboarding.route ||
                        currentRoute == Screen.Login.route ||
                        currentRoute == Screen.Signup.route ||
                        currentRoute == Screen.WorkerLogin.route ||
                        currentRoute == Screen.LocationPick.route

                if (!isAuthOrSetupRoute) {
                    navController.navigate(SESSION_SPLASH_ROUTE) {
                        popUpTo(navController.graph.id) { inclusive = true }
                        launchSingleTop = true
                    }
                }
            }

            is AuthSessionState.Unauthenticated -> {
                val isAllowedWithoutSession =
                    currentRoute == Screen.Onboarding.route ||
                            currentRoute == Screen.Login.route ||
                            currentRoute == Screen.Signup.route ||
                            currentRoute == Screen.WorkerLogin.route

                if (!isAllowedWithoutSession) {
                    val destination = if (isWorkerMode) Screen.WorkerLogin.route else Screen.Login.route
                    navController.navigate(destination) {
                        popUpTo(navController.graph.id) { inclusive = true }
                        launchSingleTop = true
                    }
                }
            }

            is AuthSessionState.Authenticated -> {
                val isWorkerProfile = state.profile.userRole.equals("worker", ignoreCase = true)

                // Non-worker accounts can never stay in worker mode or on WorkerHome
                if (!isWorkerProfile && (isWorkerMode || currentRoute == Screen.WorkerHome.route)) {
                    sessionViewModel.signOut()
                    if (currentRoute != Screen.Login.route) {
                        navController.navigate(Screen.Login.route) {
                            popUpTo(navController.graph.id) { inclusive = true }
                            launchSingleTop = true
                        }
                    }
                    return@LaunchedEffect
                }

                // Workers bypass user location setup and go straight to WorkerHome
                if (isWorkerProfile) {
                    if (currentRoute != Screen.WorkerHome.route) {
                        navController.navigate(Screen.WorkerHome.route) {
                            popUpTo(navController.graph.id) { inclusive = true }
                            launchSingleTop = true
                        }
                    }
                    return@LaunchedEffect
                }

                if (state.hasLocation == null && !requiresLocationSetup) {
                    return@LaunchedEffect
                }

                val mustPickLocation = requiresLocationSetup || state.hasLocation == false
                if (mustPickLocation) {
                    if (currentRoute != Screen.LocationPick.route) {
                        navController.navigate(Screen.LocationPick.route) {
                            popUpTo(navController.graph.id) { inclusive = true }
                            launchSingleTop = true
                        }
                    }
                    return@LaunchedEffect
                }

                val isOnAuthOrSetup = currentRoute == SESSION_SPLASH_ROUTE ||
                        currentRoute == Screen.Onboarding.route ||
                        currentRoute == Screen.Login.route ||
                        currentRoute == Screen.Signup.route ||
                        currentRoute == Screen.WorkerLogin.route ||
                        currentRoute == Screen.LocationPick.route

                if (isOnAuthOrSetup && currentRoute != Screen.Home.route) {
                    navController.navigate(Screen.Home.route) {
                        popUpTo(navController.graph.id) { inclusive = true }
                        launchSingleTop = true
                    }
                }
            }
        }
    }

    NavHost(
        navController = navController,
        startDestination = SESSION_SPLASH_ROUTE,
        modifier = modifier
    ) {
        composable(route = SESSION_SPLASH_ROUTE) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        }
        

        composable(route = Screen.Onboarding.route) {
            OnboardingScreen(
                onNavigateToLogin = {
                    navController.navigate(Screen.Login.route) {
                        popUpTo(Screen.Onboarding.route) { inclusive = true }
                        launchSingleTop = true
                    }
                }
            )
        }

        composable(route = Screen.Login.route) {
            LoginRoute(
                sessionViewModel = sessionViewModel,
                onLoginSuccess = {
                    sessionViewModel.resetHomeSession()
                    navController.navigate(SESSION_SPLASH_ROUTE) {
                        popUpTo(Screen.Login.route) { inclusive = true }
                        launchSingleTop = true
                    }
                    sessionViewModel.refreshProfile(forceRefresh = true)
                },
                onNavigateToRegister = {
                    navController.navigate(Screen.Signup.route) {
                        launchSingleTop = true
                    }
                },
                onNavigatetoWorker = {
                    navController.navigate(Screen.WorkerLogin.route) {
                        launchSingleTop = true
                    }
                }
            )
        }

        composable(route = Screen.WorkerLogin.route) {
            WorkerLoginRoute(
                sessionViewModel = sessionViewModel,
                onLoginSuccess = {
                    sessionViewModel.enterWorkerMode()
                    sessionViewModel.resetHomeSession()
                    navController.navigate(Screen.WorkerHome.route) {
                        popUpTo(Screen.WorkerLogin.route) { inclusive = true }
                        launchSingleTop = true
                    }
                    sessionViewModel.refreshProfile(forceRefresh = true)
                },
                onNavigatetoUser = {
                    sessionViewModel.exitWorkerMode()
                    val popped = navController.popBackStack(
                        route = Screen.Login.route,
                        inclusive = false
                    )
                    if (!popped) {
                        navController.navigate(Screen.Login.route) {
                            popUpTo(Screen.WorkerLogin.route) { inclusive = true }
                            launchSingleTop = true
                        }
                    }
                }
            )
        }

        composable(route = Screen.WorkerHome.route) {
            LaunchedEffect(Unit) {
                sessionViewModel.markHomeSessionStarted()
            }
            val authedProfile = (sessionState as? AuthSessionState.Authenticated)?.profile
            val workerName = authedProfile?.name
                ?: UserSessionStore.profile.collectAsState().value?.name
                ?: "Worker"

            WorkerHomeRoute(
                userName = workerName,
                onExitClick = {
                    sessionViewModel.signOut()
                    sessionViewModel.exitWorkerMode()
                    navController.navigate(Screen.WorkerLogin.route) {
                        popUpTo(navController.graph.id) { inclusive = true }
                        launchSingleTop = true
                    }
                }
            )
        }

        composable(route = Screen.Signup.route) {
            SignupRoute(
                onSignupSuccess = {
                    sessionViewModel.markLocationSetupRequired()
                    navController.navigate(Screen.LocationPick.route) {
                        popUpTo(navController.graph.id) { inclusive = true }
                        launchSingleTop = true
                    }
                },
                onNavigateToLogin = {
                    navController.popBackStack()
                }
            )
        }

        composable(route = Screen.Home.route) {
            LaunchedEffect(Unit) {
                sessionViewModel.markHomeSessionStarted()
            }
            HomeRoute(
                onNavigateToCategory = {
                    navController.navigate(Screen.Category.route) {
                        launchSingleTop = true
                    }
                },
                onNavigateToWorkersByCategory = { categoryId ->
                    navController.navigate(Screen.WorkersByCategory.createRoute(categoryId)) {
                        launchSingleTop = true
                    }
                },
                onNavigateToLocation = {
                    navController.navigate(Screen.LocationPick.route) {
                        launchSingleTop = true
                    }
                },
                onNavigateToOrder = {
                    navController.navigate(Screen.Order.route) {
                        launchSingleTop = true
                    }
                },
                onNavigateToLogin = {
                    sessionViewModel.signOut()
                    navController.navigate(Screen.Login.route) {
                        popUpTo(navController.graph.id) { inclusive = true }
                        launchSingleTop = true
                    }
                }
            )
        }

        composable(route = Screen.Category.route) {
            CategoryRoute(
                onBackClick = { navController.popBackStack() },
                onNavigateToWorkersByCategory = { categoryId ->
                    navController.navigate(Screen.WorkersByCategory.createRoute(categoryId)) {
                        launchSingleTop = true
                    }
                }
            )
        }

        composable(
            route = Screen.WorkersByCategory.route,
            arguments = listOf(
                navArgument("categoryId") { type = NavType.IntType }
            )
        ) { backStackEntry ->
            val rawId = backStackEntry.arguments?.getInt("categoryId") ?: -1
            val categoryId = rawId.takeIf { it != -1 }

            WorkerRoute(
                categoryId = categoryId,
                onBackClick = { navController.popBackStack() },
                onWorkerClick = { worker ->
                    navController.navigate(Screen.WorkerProfile.createRoute(worker.id.toString())) {
                        launchSingleTop = true
                    }
                }
            )
        }

        composable(
            route = Screen.WorkerProfile.route,
            arguments = listOf(
                navArgument("workerId") { type = NavType.StringType }
            )
        ) { backStackEntry ->
            val viewModel: WorkerProfileViewModel = viewModel(
                viewModelStoreOwner = backStackEntry
            )
            val workerId = backStackEntry.arguments
                ?.getString("workerId")
                ?.toIntOrNull()

            WorkerProfileScreen(
                onBackClick = { navController.popBackStack() },
                onJadwalkanClick = {
                    workerId?.let {
                        navController.navigate(Screen.Booking.createRoute(it)) {
                            launchSingleTop = true
                        }
                    }
                },
                viewModel = viewModel
            )
        }

        composable(
            route = Screen.Booking.route,
            arguments = listOf(
                navArgument("workerId") { type = NavType.IntType }
            )
        ) { backStackEntry ->
            val workerId = backStackEntry.arguments?.getInt("workerId")

            if (workerId != null) {
                BookingScreen(
                    navController = navController,
                    workerId = workerId,
                    onBackClick = { navController.popBackStack() },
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

        composable(route = Screen.Order.route) {
            OrderScreen(
                onBackClick = {
                    navController.navigate(Screen.Home.route) {
                        popUpTo(Screen.Home.route) { inclusive = true }
                        launchSingleTop = true
                    }
                },
                onDetailsClick = { bookingId ->
                    navController.navigate(Screen.OrderDetailHistory.createRoute(bookingId)) {
                        launchSingleTop = true
                    }
                }
            )
        }

        composable(
            route = Screen.OrderDetailHistory.route,
            arguments = listOf(
                navArgument("bookingId") { type = NavType.IntType }
            )
        ) { backStackEntry ->
            val bookingId = backStackEntry.arguments?.getInt("bookingId")

            if (bookingId != null) {
                val context = LocalContext.current
                val orderEntry = remember(backStackEntry) {
                    navController.getBackStackEntry(Screen.Order.route)
                }
                val orderViewModel: OrderViewModel = viewModel(
                    viewModelStoreOwner = orderEntry,
                    factory = OrderViewModelFactory(
                        OrderRepository(
                            supabase = SupabaseModule.client,
                            orderCacheDao = ServisInDatabase.getInstance(context.applicationContext).orderCacheDao()
                        )
                    )
                )
                val orderState by orderViewModel.uiState.collectAsState()

                LaunchedEffect(Unit) {
                    if (orderState.bookings.isEmpty()) orderViewModel.loadBookings(context)
                }

                OrderDetailHistoryScreen(
                    bookingId = bookingId,
                    booking = orderState.bookings.firstOrNull {
                        it.booking.bookingId == bookingId
                    },
                    isBookingLoading = orderState.isLoading ||
                            (orderState.bookings.isEmpty() && orderState.error == null),
                    bookingError = orderState.error,
                    onBackClick = { navController.popBackStack() }
                )
            }
        }

        composable(route = Screen.OrderDetail.route) {
            val bookingJson = navController.previousBackStackEntry
                ?.savedStateHandle
                ?.get<String>("booking_draft")

            val bookingDraft = bookingJson?.let {
                Json.decodeFromString<BookingDraft>(it)
            }

            if (bookingDraft != null) {
                OrderDetailScreen(
                    booking = bookingDraft,
                    onBackClick = { navController.popBackStack() },
                    onBayarClick = {
                        navController.currentBackStackEntry
                            ?.savedStateHandle
                            ?.set("booking_draft", bookingJson)
                        navController.navigate(Screen.Payment.route)
                    }
                )
            }
        }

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
                    onBackClick = { navController.popBackStack() },
                    onOrderClick = { _, _ ->
                        navController.navigate(Screen.Order.route) {
                            popUpTo(Screen.Home.route) { inclusive = false }
                            launchSingleTop = true
                        }
                    }
                )
            }
        }

        composable(route = Screen.Camera.route) {
            CameraScreen(
                onBackClick = { navController.popBackStack() },
                onPhotoCaptured = { photoUri ->
                    navController.previousBackStackEntry
                        ?.savedStateHandle
                        ?.set("captured_photo", photoUri)
                    navController.popBackStack()
                }
            )
        }

        composable(route = Screen.LocationPick.route) {
            LocationRoute(
                onBackClick = {
                    val authed = sessionState as? AuthSessionState.Authenticated
                    if (!requiresLocationSetup && authed?.hasLocation == true) {
                        navController.popBackStack()
                    } else {
                        sessionViewModel.signOut()
                    }
                },
                onConfirmLocation = {
                    sessionViewModel.clearLocationSetupRequired()
                    sessionViewModel.refreshProfile(forceRefresh = true)
                }
            )
        }
    }
}