package com.example.myapplication

import androidx.compose.ui.graphics.Color
import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

enum class HabitCategory(
    val label: String,
    val emoji: String,
    val accentColor: Color,
    val bgColor: Color
) {
    HEALTH("Здоровье", "💧", Color(0xFF009688), Color(0xFFE0F2F1)),
    SPORT("Спорт", "🔥", Color(0xFFFF6D00), Color(0xFFFFF3E0)),
    STUDY("Учёба", "📚", Color(0xFF7C4DFF), Color(0xFFEDE7F6)),
    MIND("Осознанность", "🌿", Color(0xFF2E7D32), Color(0xFFE8F5E9))
}

enum class HabitFilter(val label: String) {
    ALL("Все"),
    ACTIVE("Активные"),
    COMPLETED("Выполненные")
}

data class Habit(
    val id: Int,
    val title: String,
    val category: HabitCategory = HabitCategory.HEALTH,
    val isCompleted: Boolean = false
)

data class HabitUiState(
    val habits: List<Habit> = emptyList(),
    val inputText: String = "",
    val selectedCategory: HabitCategory = HabitCategory.HEALTH,
    val activeFilter: HabitFilter = HabitFilter.ALL,
    val inputError: String? = null
) {
    val completedCount: Int get() = habits.count { it.isCompleted }
    val totalCount: Int get() = habits.size
    val progress: Float
        get() = if (totalCount == 0) 0f else completedCount.toFloat() / totalCount
    val progressPercent: Int get() = (progress * 100).toInt()

    val filteredHabits: List<Habit>
        get() = when (activeFilter) {
            HabitFilter.ALL -> habits
            HabitFilter.ACTIVE -> habits.filterNot { it.isCompleted }
            HabitFilter.COMPLETED -> habits.filter { it.isCompleted }
        }
}

sealed interface HabitEvent {
    data class InputChanged(val text: String) : HabitEvent
    data class CategorySelected(val category: HabitCategory) : HabitEvent
    data class FilterSelected(val filter: HabitFilter) : HabitEvent
    data object AddHabit : HabitEvent
    data class ToggleHabit(val id: Int) : HabitEvent
    data class DeleteHabit(val id: Int) : HabitEvent
    data object ResetAll : HabitEvent
}

class HabitViewModel : ViewModel() {

    private var nextId = 5

    private val _uiState = MutableStateFlow(
        HabitUiState(
            habits = listOf(
                Habit(1, "Выпить 2 литра воды", HabitCategory.HEALTH, isCompleted = true),
                Habit(2, "Утренняя зарядка 15 мин", HabitCategory.SPORT, isCompleted = true),
                Habit(3, "Читать книгу 30 минут", HabitCategory.STUDY, isCompleted = false),
                Habit(4, "Прогулка перед сном", HabitCategory.MIND, isCompleted = false)
            )
        )
    )
    val uiState: StateFlow<HabitUiState> = _uiState.asStateFlow()

    fun onEvent(event: HabitEvent) {
        when (event) {
            is HabitEvent.InputChanged -> {
                _uiState.update { it.copy(inputText = event.text, inputError = null) }
            }

            is HabitEvent.CategorySelected -> {
                _uiState.update { it.copy(selectedCategory = event.category) }
            }

            is HabitEvent.FilterSelected -> {
                _uiState.update { it.copy(activeFilter = event.filter) }
            }

            HabitEvent.AddHabit -> {
                val trimmed = _uiState.value.inputText.trim()
                if (trimmed.isEmpty()) {
                    _uiState.update { it.copy(inputError = "Введите название привычки") }
                    return
                }
                val newHabit = Habit(
                    id = nextId++,
                    title = trimmed,
                    category = _uiState.value.selectedCategory
                )
                _uiState.update { state ->
                    state.copy(
                        habits = listOf(newHabit) + state.habits,
                        inputText = "",
                        inputError = null,
                        activeFilter = HabitFilter.ALL
                    )
                }
            }

            is HabitEvent.ToggleHabit -> {
                _uiState.update { state ->
                    state.copy(
                        habits = state.habits.map { habit ->
                            if (habit.id == event.id) {
                                habit.copy(isCompleted = !habit.isCompleted)
                            } else {
                                habit
                            }
                        }
                    )
                }
            }

            is HabitEvent.DeleteHabit -> {
                _uiState.update { state ->
                    state.copy(habits = state.habits.filterNot { it.id == event.id })
                }
            }

            HabitEvent.ResetAll -> {
                _uiState.update { state ->
                    state.copy(habits = state.habits.map { it.copy(isCompleted = false) })
                }
            }
        }
    }
}