package com.example.turitmo.ui.navigation

sealed class Screen(val route: String) {
    object Login : Screen("login")
    object Register : Screen("register")
    object Today : Screen("today")
    object Progress : Screen("progress")
    object RoutineForm : Screen("routine_form/{routineId}") {
        const val ARG_ROUTINE_ID = "routineId"
        fun createRoute(routineId: Long = 0): String {
            return "routine_form/$routineId"
        }
    }
}