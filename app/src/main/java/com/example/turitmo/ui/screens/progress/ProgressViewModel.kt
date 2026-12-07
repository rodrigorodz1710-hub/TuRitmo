package com.example.turitmo.ui.screens.progress

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.turitmo.data.repository.AuthRepository
import com.example.turitmo.data.repository.RoutineRepository
import com.example.turitmo.domain.model.ProgressStats
import com.example.turitmo.domain.usecase.StatsCalculator
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate

data class ProgressUiState(
    val userEmail: String? = null,
    val stats: ProgressStats? = null,
    val isLoading: Boolean = false
)

class ProgressViewModel(
    private val authRepository: AuthRepository,
    private val routineRepository: RoutineRepository
) : ViewModel() {

    private val currentUserId: String
        get() = authRepository.currentUserId ?: ""

    val uiState: StateFlow<ProgressUiState> = combine(
        if (currentUserId.isNotEmpty()) {
            routineRepository.getRoutinesForUser(currentUserId)
        } else {
            flowOf(emptyList())
        },
        if (currentUserId.isNotEmpty()) {
            routineRepository.getCompletionsForUser(currentUserId)
        } else {
            flowOf(emptyList())
        }
    ) { routines, completions ->
        val today = LocalDate.now()
        val calculatedStats = StatsCalculator.calculateStats(
            routines = routines,
            completions = completions,
            today = today
        )
        ProgressUiState(
            userEmail = authRepository.currentUserEmail,
            stats = calculatedStats,
            isLoading = false
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = ProgressUiState(isLoading = true)
    )

    fun logout(onLogoutDone: () -> Unit) {
        viewModelScope.launch {
            authRepository.logout()
            onLogoutDone()
        }
    }

    class Factory(
        private val authRepository: AuthRepository,
        private val routineRepository: RoutineRepository
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return ProgressViewModel(authRepository, routineRepository) as T
        }
    }
}