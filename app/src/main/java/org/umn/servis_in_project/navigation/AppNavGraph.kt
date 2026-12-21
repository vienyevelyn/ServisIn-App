package org.umn.servis_in_project.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.navArgument
import org.umn.servis_in_project.data.UserSessionStore
import org.umn.servis_in_project.ui.screens.Auth.LoginRoute
import org.umn.servis_in_project.ui.screens.Auth.SignupRoute
import org.umn.servis_in_project.ui.screens.Auth.WorkerLoginRoute
import org.umn.servis_in_project.ui.screens.Location.LocationRoute
import org.umn.servis_in_project.ui.screens.Onboarding.OnboardingScreen
import org.umn.servis_in_project.ui.screens.User.Category.CategoryRoute
import org.umn.servis_in_project.ui.screens.User.Worker.WorkerRoute
import org.umn.servis_in_project.ui.screens.WorkerUser.WorkerHomeRoute
import org.umn.servis_in_project.ui.screens.WorkerUser.WorkerHomeScreen
import org.umn.servis_in_project.ui.screens.home.HomeRoute
import org.umn.servis_in_project.viewmodel.Auth.AuthSessionState
import org.umn.servis_in_project.viewmodel.Auth.SessionViewModel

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
        startDestination = Screen.Onboarding.route,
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
                onBackClick = { navController.popBackStack() }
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