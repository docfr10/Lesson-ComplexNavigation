package com.example.lesson_complexnavigation.activity

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.core.util.Consumer
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.lesson_complexnavigation.ui.AppShell
import com.example.lesson_complexnavigation.ui.theme.LessonComplexNavigationTheme
import com.example.lesson_complexnavigation.ui.viewModel.AppViewModel

/*
 * РЕКОМЕНДУЕМЫЙ ПОРЯДОК РАЗБОРА ПРОЕКТА:
 * 1. model/Course.kt — модель курса и стартовые данные
 * 2. data/UserPreferencesRepository.kt — локальное хранилище Preferences DataStore
 * 3. ui/viewModel/AppViewModel.kt — связь DataStore с состоянием UI (StateFlow)
 * 4. ui/navigation/AppDestinations.kt — типобезопасные маршруты (@Serializable) и пункты меню
 * 5. ui/AppShell.kt — боковое меню (Drawer), нижний бар (NavigationBar) и граф NavHost
 * 6. ui/screens/AppScreens.kt — вёрстка всех экранов приложения
 * 7. util/IntentActions.kt и StudentCardActivity.kt — работа с явными и неявными Intent
 * 8. AndroidManifest.xml и MainActivity.kt — точка входа и приём внешних Intent
 */

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        // Шаг 1 — Инициализируем Activity и включаем отрисовку интерфейса на весь экран (под системные бары)
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Шаг 2 — Проверяем, не открыто ли приложение через меню «Поделиться» из другого приложения.
        // Можно перейти в AndroidManifest.xml для просмотра настройки intent-filter (ACTION_SEND)
        val initialSharedText = consumeSharedText(intent)

        setContent {
            // Шаг 3 — Получаем AppViewModel через фабрику Factory, которая подключает хранилище DataStore.
            // Можно перейти в AppViewModel.kt для просмотра состояния AppUiState и устройства фабрики
            val appViewModel: AppViewModel = viewModel(factory = AppViewModel.Factory)

            // Шаг 4 — Подписываемся на поток состояния с учётом жизненного цикла (collectAsStateWithLifecycle)
            // и выбираем тему: из DataStore либо системную тему телефона, если переключатель ещё не трогали
            val uiState by appViewModel.uiState.collectAsStateWithLifecycle()
            val effectiveDarkTheme = uiState.isDarkTheme ?: isSystemInDarkTheme()

            var incomingSharedText by rememberSaveable { mutableStateOf(initialSharedText) }

            // Шаг 5 — Подписываемся на новые входящие Intent (срабатывает, когда приложение уже было открыто
            // в фоне и пользователь поделился с ним текстом из браузера или заметок)
            DisposableEffect(Unit) {
                val listener = Consumer<Intent> { newIntent ->
                    consumeSharedText(newIntent)?.let { text ->
                        incomingSharedText = text
                    }
                }
                addOnNewIntentListener(listener)
                onDispose { removeOnNewIntentListener(listener) }
            }

            // Шаг 6 — Применяем тему оформления и запускаем главный каркас навигации AppShell.
            // Можно перейти в AppShell.kt для просмотра бокового меню, нижнего бара и NavHost
            LessonComplexNavigationTheme(darkTheme = effectiveDarkTheme) {
                AppShell(
                    uiState = uiState,
                    effectiveDarkTheme = effectiveDarkTheme,
                    onSaveName = appViewModel::saveStudentName,
                    onToggleDarkTheme = appViewModel::setDarkTheme,
                    onToggleFavorite = appViewModel::toggleFavorite,
                    onClearStorage = appViewModel::clearPreferences
                )

                // Шаг 7 — Если из чужого приложения пришёл текст, показываем диалог с предложением
                // сразу сохранить полученную строку в DataStore как имя студента
                incomingSharedText?.let { sharedText ->
                    AlertDialog(
                        onDismissRequest = { incomingSharedText = null },
                        title = { Text("Получен внешний Intent (ACTION_SEND)") },
                        text = { Text("Другое приложение передало текст:\n\n«$sharedText»") },
                        confirmButton = {
                            TextButton(
                                onClick = {
                                    appViewModel.saveStudentName(sharedText.take(40))
                                    incomingSharedText = null
                                }
                            ) {
                                Text("Сохранить как имя")
                            }
                        },
                        dismissButton = {
                            TextButton(onClick = { incomingSharedText = null }) {
                                Text("Закрыть")
                            }
                        }
                    )
                }
            }
        }
    }

    // Шаг 8 — Достаём переданный текст по ключу EXTRA_TEXT и удаляем его из Intent,
    // чтобы диалоговое окно не всплывало повторно после поворота экрана
    private fun consumeSharedText(intent: Intent?): String? {
        if (intent?.action == Intent.ACTION_SEND && intent.type == "text/plain") {
            val text = intent.getStringExtra(Intent.EXTRA_TEXT)
            intent.removeExtra(Intent.EXTRA_TEXT)
            return text
        }
        return null
    }
}