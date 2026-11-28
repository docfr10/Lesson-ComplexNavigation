package com.example.lesson_complexnavigation.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.core.IOException
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map

// Шаг 1 — Объявляем единственный экземпляр Preferences DataStore на уровне файла через делегат preferencesDataStore.
// Данные будут храниться в файле "student_preferences" во внутренней памяти устройства и не пропадут при закрытии приложения
val Context.userPreferencesDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "student_preferences"
)

// Шаг 2 — Описываем модель настроек пользователя, в которую собираются все значения из хранилища.
// Значение isDarkTheme = null означает «использовать системную тему телефона, пока пользователь сам не переключил тумблер»
data class UserSettings(
    val studentName: String = "Студент 1 курса",
    val isDarkTheme: Boolean? = null,
    val favoriteCourseIds: Set<Int> = emptySet()
)

class UserPreferencesRepository(
    private val dataStore: DataStore<Preferences>
) {
    // Шаг 3 — Создаём типизированные ключи, по которым значения читаются и записываются в DataStore
    private companion object {
        val STUDENT_NAME_KEY = stringPreferencesKey("student_name")
        val DARK_THEME_KEY = booleanPreferencesKey("dark_theme")
        val FAVORITE_IDS_KEY = stringSetPreferencesKey("favorite_course_ids")
    }

    // Шаг 4 — Формируем поток чтения settingsFlow: перехватываем ошибки файловой системы через catch
    // и преобразуем сырые Preferences в удобный объект UserSettings.
    // Можно перейти в AppViewModel.kt для просмотра того, как этот Flow превращается в StateFlow для экранов
    val settingsFlow: Flow<UserSettings> = dataStore.data
        .catch { exception ->
            if (exception is IOException) {
                emit(emptyPreferences())
            } else {
                throw exception
            }
        }
        .map { prefs ->
            val rawIds = prefs[FAVORITE_IDS_KEY] ?: emptySet()
            UserSettings(
                studentName = prefs[STUDENT_NAME_KEY] ?: "Студент 1 курса",
                isDarkTheme = prefs[DARK_THEME_KEY],
                favoriteCourseIds = rawIds.mapNotNull { it.toIntOrNull() }.toSet()
            )
        }

    // Шаг 5 — Записываем новое имя студента на диск внутри транзакционного блока dataStore.edit.
    // После завершения edit поток settingsFlow автоматически отправит обновлённые данные в интерфейс
    suspend fun saveStudentName(name: String) {
        dataStore.edit { prefs ->
            prefs[STUDENT_NAME_KEY] = name.trim().ifBlank { "Студент 1 курса" }
        }
    }

    // Шаг 6 — Сохраняем выбранный режим темы (тёмная или светлая)
    suspend fun setDarkTheme(enabled: Boolean) {
        dataStore.edit { prefs ->
            prefs[DARK_THEME_KEY] = enabled
        }
    }

    // Шаг 7 — Добавляем или удаляем ID курса из множества избранных курсов
    suspend fun toggleFavoriteCourse(courseId: Int) {
        dataStore.edit { prefs ->
            val key = courseId.toString()
            val current = prefs[FAVORITE_IDS_KEY] ?: emptySet()
            prefs[FAVORITE_IDS_KEY] = if (key in current) current - key else current + key
        }
    }

    // Шаг 8 — Полностью очищаем все сохранённые настройки в DataStore.
    // Можно перейти в AppScreens.kt (функция ProfileScreen) для просмотра кнопок, вызывающих эти операции
    suspend fun clearAll() {
        dataStore.edit { prefs ->
            prefs.clear()
        }
    }
}
