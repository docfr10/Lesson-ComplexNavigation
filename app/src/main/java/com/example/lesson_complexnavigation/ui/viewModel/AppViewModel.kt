package com.example.lesson_complexnavigation.ui.viewModel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.lesson_complexnavigation.data.UserPreferencesRepository
import com.example.lesson_complexnavigation.data.userPreferencesDataStore
import com.example.lesson_complexnavigation.model.Course
import com.example.lesson_complexnavigation.model.sampleCourses
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

// Шаг 1 — Описываем единое состояние интерфейса AppUiState (паттерн UDF — однонаправленный поток данных)
// и вычисляемое свойство favoriteCourses, отбирающее только курсы из избранного
data class AppUiState(
    val studentName: String = "Студент 1 курса",
    val isDarkTheme: Boolean? = null,
    val courses: List<Course> = sampleCourses,
    val favoriteIds: Set<Int> = emptySet()
) {
    val favoriteCourses: List<Course>
        get() = courses.filter { it.id in favoriteIds }
}

class AppViewModel(
    private val preferencesRepository: UserPreferencesRepository
) : ViewModel() {

    // Шаг 2 — Подписываемся на поток settingsFlow из репозитория и через stateIn превращаем его
    // в горячий StateFlow, который переживает повороты экрана (WhileSubscribed(5_000)).
    // Можно перейти в UserPreferencesRepository.kt для просмотра чтения этих настроек с диска
    val uiState: StateFlow<AppUiState> = preferencesRepository.settingsFlow
        .map { settings ->
            AppUiState(
                studentName = settings.studentName,
                isDarkTheme = settings.isDarkTheme,
                courses = sampleCourses,
                favoriteIds = settings.favoriteCourseIds
            )
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = AppUiState()
        )

    // Шаг 3 — Обрабатываем события от UI: запускаем suspend-методы записи репозитория внутри viewModelScope.launch.
    // Можно перейти в AppShell.kt и AppScreens.kt для просмотра того, какие кнопки вызывают эти методы
    fun saveStudentName(newName: String) {
        viewModelScope.launch {
            preferencesRepository.saveStudentName(newName)
        }
    }

    fun setDarkTheme(enabled: Boolean) {
        viewModelScope.launch {
            preferencesRepository.setDarkTheme(enabled)
        }
    }

    fun toggleFavorite(courseId: Int) {
        viewModelScope.launch {
            preferencesRepository.toggleFavoriteCourse(courseId)
        }
    }

    fun clearPreferences() {
        viewModelScope.launch {
            preferencesRepository.clearAll()
        }
    }

    // Шаг 4 — Создаём фабрику Factory для передачи репозитория DataStore в конструктор AppViewModel
    // через системный ключ APPLICATION_KEY (рекомендованный способ Google без стороннего DI).
    // Можно перейти в MainActivity.kt для просмотра вызова viewModel(factory = AppViewModel.Factory)
    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val appContext = checkNotNull(this[APPLICATION_KEY]).applicationContext
                AppViewModel(
                    preferencesRepository = UserPreferencesRepository(
                        appContext.userPreferencesDataStore
                    )
                )
            }
        }
    }
}
