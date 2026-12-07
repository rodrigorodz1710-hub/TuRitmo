package com.example.turitmo.ui.screens.routine

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.turitmo.data.repository.AuthRepository
import com.example.turitmo.data.repository.RoutineRepository
import com.example.turitmo.domain.model.DayOfWeek
import com.example.turitmo.domain.model.Routine
import com.example.turitmo.domain.model.RoutineSchedule
import com.example.turitmo.notification.ReminderManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.LocalTime

data class RoutineFormUiState(
    val routineId: Long = 0,
    val isEditing: Boolean = false,
    val name: String = "",
    val nameError: String? = null,
    val description: String = "",
    val iconName: String = "fitness",
    val colorHex: String = "#2864E8",
    val selectedDays: Set<DayOfWeek> = DayOfWeek.entries.toSet(),
    val daysError: String? = null,
    val time: LocalTime = LocalTime.of(9, 0),
    val reminderEnabled: Boolean = true,
    val isLoading: Boolean = false,
    val showDeleteDialog: Boolean = false,
    val isSaveSuccess: Boolean = false
)

class RoutineFormViewModel(
    private val routineId: Long,
    private val authRepository: AuthRepository,
    private val routineRepository: RoutineRepository,
    private val reminderManager: ReminderManager
) : ViewModel() {

    private val currentUserId: String
        get() = authRepository.currentUserId ?: ""

    private val _uiState = MutableStateFlow(RoutineFormUiState(routineId = routineId, isEditing = routineId != 0L))
    val uiState: StateFlow<RoutineFormUiState> = _uiState.asStateFlow()

    private var originalCreatedAt: LocalDate = LocalDate.now()
    private var originalScheduleId: Long = 0

    init {
        if (routineId != 0L) {
            loadExistingRoutine()
        }
    }

    private fun loadExistingRoutine() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            val existing = routineRepository.getRoutineById(routineId)
            if (existing != null) {
                originalCreatedAt = existing.createdAtDate
                originalScheduleId = existing.schedule.id
                _uiState.update {
                    it.copy(
                        routineId = existing.id,
                        isEditing = true,
                        name = existing.name,
                        description = existing.description,
                        iconName = existing.iconName,
                        colorHex = existing.colorHex,
                        selectedDays = existing.schedule.daysOfWeek,
                        time = existing.schedule.time,
                        reminderEnabled = existing.schedule.reminderEnabled,
                        isLoading = false
                    )
                }
            } else {
                _uiState.update { it.copy(isLoading = false) }
            }
        }
    }

    fun onNameChanged(name: String) {
        _uiState.update { it.copy(name = name, nameError = null) }
    }

    fun onDescriptionChanged(description: String) {
        _uiState.update { it.copy(description = description) }
    }

    fun onIconSelected(iconName: String) {
        _uiState.update { it.copy(iconName = iconName) }
    }

    fun onColorSelected(colorHex: String) {
        _uiState.update { it.copy(colorHex = colorHex) }
    }

    fun onDayToggle(day: DayOfWeek) {
        _uiState.update { state ->
            val current = state.selectedDays.toMutableSet()
            if (current.contains(day)) {
                current.remove(day)
            } else {
                current.add(day)
            }
            state.copy(selectedDays = current, daysError = null)
        }
    }

    fun onTimeChanged(hour: Int, minute: Int) {
        _uiState.update { it.copy(time = LocalTime.of(hour, minute)) }
    }

    fun onReminderToggle(enabled: Boolean) {
        _uiState.update { it.copy(reminderEnabled = enabled) }
    }

    fun showDeleteDialog(show: Boolean) {
        _uiState.update { it.copy(showDeleteDialog = show) }
    }

    fun saveRoutine() {
        val state = _uiState.value
        val trimmedName = state.name.trim()

        var hasError = false
        var nameError: String? = null
        var daysError: String? = null

        if (trimmedName.isEmpty()) {
            nameError = "Escribe un nombre para tu rutina."
            hasError = true
        }

        if (state.selectedDays.isEmpty()) {
            daysError = "Selecciona al menos un día de la semana."
            hasError = true
        }

        if (hasError) {
            _uiState.update { it.copy(nameError = nameError, daysError = daysError) }
            return
        }

        _uiState.update { it.copy(isLoading = true) }

        viewModelScope.launch {
            val routineToSave = Routine(
                id = state.routineId,
                userId = currentUserId,
                name = trimmedName,
                description = state.description.trim(),
                iconName = state.iconName,
                colorHex = state.colorHex,
                createdAtDate = if (state.isEditing) originalCreatedAt else LocalDate.now(),
                deletedAtDate = null,
                schedule = RoutineSchedule(
                    id = originalScheduleId,
                    routineId = state.routineId,
                    daysOfWeek = state.selectedDays,
                    time = state.time,
                    reminderEnabled = state.reminderEnabled
                )
            )

            val savedId = routineRepository.saveRoutine(routineToSave)
            val finalRoutine = routineToSave.copy(id = savedId)

            // Update local reminder
            if (finalRoutine.schedule.reminderEnabled) {
                reminderManager.scheduleReminder(finalRoutine)
            } else {
                reminderManager.cancelReminder(finalRoutine.id)
            }

            _uiState.update { it.copy(isLoading = false, isSaveSuccess = true) }
        }
    }

    fun deleteRoutine() {
        if (routineId == 0L) return
        _uiState.update { it.copy(isLoading = true, showDeleteDialog = false) }

        viewModelScope.launch {
            val today = LocalDate.now()
            routineRepository.softDeleteRoutine(routineId, today)
            reminderManager.cancelReminder(routineId)
            _uiState.update { it.copy(isLoading = false, isSaveSuccess = true) }
        }
    }

    class Factory(
        private val routineId: Long,
        private val authRepository: AuthRepository,
        private val routineRepository: RoutineRepository,
        private val reminderManager: ReminderManager
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return RoutineFormViewModel(routineId, authRepository, routineRepository, reminderManager) as T
        }
    }
}