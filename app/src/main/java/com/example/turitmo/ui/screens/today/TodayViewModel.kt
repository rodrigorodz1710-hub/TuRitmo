package com.example.turitmo.ui.screens.today

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.turitmo.data.repository.AuthRepository
import com.example.turitmo.data.repository.RoutineRepository
import com.example.turitmo.domain.model.Routine
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate

data class TodayUiState(
    val selectedDate: LocalDate = LocalDate.now(),
    val totalUserRoutinesCount: Int = 0,
    val scheduledRoutines: List<Routine> = emptyList(),
    val completedCount: Int = 0,
    val scheduledCount: Int = 0,
    val userEmail: String? = null,
    val errorMessage: String? = null
)

@OptIn(ExperimentalCoroutinesApi::class)
class TodayViewModel(
    private val authRepository: AuthRepository,
    private val routineRepository: RoutineRepository
) : ViewModel() {

    private val currentUserId: String
        get() = authRepository.currentUserId ?: ""

    private val _selectedDate = MutableStateFlow(LocalDate.now())
    val selectedDate: StateFlow<LocalDate> = _selectedDate.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)

    val uiState: StateFlow<TodayUiState> = combine(
        _selectedDate,
        _selectedDate.flatMapLatest { date ->
            if (currentUserId.isNotEmpty()) {
                routineRepository.getRoutinesForUserAndDate(currentUserId, date)
            } else {
                flowOf(emptyList())
            }
        },
        if (currentUserId.isNotEmpty()) {
            routineRepository.getRoutinesForUser(currentUserId)
        } else {
            flowOf(emptyList())
        },
        _errorMessage
    ) { date, scheduled, totalRoutines, errorMsg ->
        val completedCount = scheduled.count { it.isCompletedForDate }
        TodayUiState(
            selectedDate = date,
            totalUserRoutinesCount = totalRoutines.size,
            scheduledRoutines = scheduled,
            completedCount = completedCount,
            scheduledCount = scheduled.size,
            userEmail = authRepository.currentUserEmail,
            errorMessage = errorMsg
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = TodayUiState()
    )

    fun onDateSelected(date: LocalDate) {
        _selectedDate.value = date
    }

    fun toggleCompletion(routine: Routine) {
        val selectedDate = _selectedDate.value
        val today = LocalDate.now()

        if (selectedDate.isAfter(today)) {
            _errorMessage.value = "No se pueden completar rutinas de fechas futuras."
            return
        }

        val targetCompletion = !routine.isCompletedForDate
        viewModelScope.launch {
            routineRepository.toggleRoutineCompletion(
                routineId = routine.id,
                userId = currentUserId,
                date = selectedDate,
                completed = targetCompletion
            )
        }
    }

    fun clearError() {
        _errorMessage.value = null
    }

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
            return TodayViewModel(authRepository, routineRepository) as T
        }
    }
}