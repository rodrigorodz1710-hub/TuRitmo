package com.example.turitmo.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.turitmo.di.AppContainer
import com.example.turitmo.ui.screens.login.LoginScreen
import com.example.turitmo.ui.screens.login.LoginViewModel
import com.example.turitmo.ui.screens.progress.ProgressScreen
import com.example.turitmo.ui.screens.progress.ProgressViewModel
import com.example.turitmo.ui.screens.register.RegisterScreen
import com.example.turitmo.ui.screens.register.RegisterViewModel
import com.example.turitmo.ui.screens.routine.RoutineFormScreen
import com.example.turitmo.ui.screens.routine.RoutineFormViewModel
import com.example.turitmo.ui.screens.today.TodayScreen
import com.example.turitmo.ui.screens.today.TodayViewModel

@Composable
fun RitmoNavGraph(
    container: AppContainer,
    modifier: Modifier = Modifier,
    navController: NavHostController = rememberNavController()
) {
    val startDestination = if (container.authRepository.isUserLoggedIn) {
        Screen.Today.route
    } else {
        Screen.Login.route
    }

    NavHost(
        navController = navController,
        startDestination = startDestination,
        modifier = modifier
    ) {
        // Login Screen
        composable(Screen.Login.route) {
            val viewModel: LoginViewModel = viewModel(
                factory = LoginViewModel.Factory(
                    authRepository = container.authRepository,
                    userPreferences = container.userPreferences
                )
            )
            LoginScreen(
                viewModel = viewModel,
                onLoginSuccess = {
                    navController.navigate(Screen.Today.route) {
                        popUpTo(0) { inclusive = true }
                    }
                },
                onNavigateToRegister = {
                    navController.navigate(Screen.Register.route)
                }
            )
        }

        // Register Screen
        composable(Screen.Register.route) {
            val viewModel: RegisterViewModel = viewModel(
                factory = RegisterViewModel.Factory(
                    authRepository = container.authRepository,
                    userPreferences = container.userPreferences
                )
            )
            RegisterScreen(
                viewModel = viewModel,
                onRegisterSuccess = {
                    navController.navigate(Screen.Today.route) {
                        popUpTo(0) { inclusive = true }
                    }
                },
                onNavigateToLogin = {
                    navController.popBackStack()
                }
            )
        }

        // Today Screen
        composable(Screen.Today.route) {
            val viewModel: TodayViewModel = viewModel(
                factory = TodayViewModel.Factory(
                    authRepository = container.authRepository,
                    routineRepository = container.routineRepository
                )
            )
            TodayScreen(
                viewModel = viewModel,
                onAddRoutineClick = {
                    navController.navigate(Screen.RoutineForm.createRoute(0))
                },
                onEditRoutineClick = { routineId ->
                    navController.navigate(Screen.RoutineForm.createRoute(routineId))
                },
                onNavigateToRoute = { route ->
                    if (route != Screen.Today.route) {
                        navController.navigate(route) {
                            popUpTo(Screen.Today.route) { saveState = true }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                },
                onLogoutClick = {
                    navController.navigate(Screen.Login.route) {
                        popUpTo(0) { inclusive = true }
                    }
                }
            )
        }

        // Progress Screen
        composable(Screen.Progress.route) {
            val viewModel: ProgressViewModel = viewModel(
                factory = ProgressViewModel.Factory(
                    authRepository = container.authRepository,
                    routineRepository = container.routineRepository
                )
            )
            ProgressScreen(
                viewModel = viewModel,
                onNavigateToRoute = { route ->
                    if (route != Screen.Progress.route) {
                        navController.navigate(route) {
                            popUpTo(Screen.Today.route) { saveState = true }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                },
                onLogoutClick = {
                    navController.navigate(Screen.Login.route) {
                        popUpTo(0) { inclusive = true }
                    }
                }
            )
        }

        // Create / Edit Routine Screen
        composable(
            route = Screen.RoutineForm.route,
            arguments = listOf(
                navArgument(Screen.RoutineForm.ARG_ROUTINE_ID) {
                    type = NavType.LongType
                    defaultValue = 0L
                }
            )
        ) { backStackEntry ->
            val routineId = backStackEntry.arguments?.getLong(Screen.RoutineForm.ARG_ROUTINE_ID) ?: 0L
            val viewModel: RoutineFormViewModel = viewModel(
                factory = RoutineFormViewModel.Factory(
                    routineId = routineId,
                    authRepository = container.authRepository,
                    routineRepository = container.routineRepository,
                    reminderManager = container.reminderManager
                )
            )
            RoutineFormScreen(
                viewModel = viewModel,
                onBackClick = {
                    navController.popBackStack()
                }
            )
        }
    }
}