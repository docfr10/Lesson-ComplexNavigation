package com.example.lesson_complexnavigation.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBox
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.lesson_complexnavigation.model.Course
import com.example.lesson_complexnavigation.util.IntentActions

// Шаг 1 — Экран CatalogScreen отображает прокручиваемый список всех курсов через LazyColumn.
// Экран не зависит от NavController и отдаёт клики наружу через лямбды (паттерн State Hoisting).
// Можно перейти в AppShell.kt (маршрут CatalogRoute) для просмотра обработки перехода по клику
@Composable
fun CatalogScreen(
    courses: List<Course>,
    favoriteIds: Set<Int>,
    onCourseClick: (Int) -> Unit,
    onToggleFavorite: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(items = courses, key = { it.id }) { course ->
            CourseCard(
                course = course,
                isFavorite = course.id in favoriteIds,
                onClick = { onCourseClick(course.id) },
                onToggleFavorite = { onToggleFavorite(course.id) }
            )
        }
    }
}

// Шаг 2 — Карточка одного курса CourseCard показывает заголовок, категорию и иконку избранного.
// Нажатие на сердечко сохраняет или удаляет ID курса в DataStore через AppViewModel
@Composable
private fun CourseCard(
    course: Course,
    isFavorite: Boolean,
    onClick: () -> Unit,
    onToggleFavorite: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = course.title,
                    style = MaterialTheme.typography.titleMedium
                )
                Text(
                    text = "${course.category} • ${course.durationHours} ч.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            IconButton(onClick = onToggleFavorite) {
                Icon(
                    imageVector = if (isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                    contentDescription = "Избранное",
                    tint = if (isFavorite) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    }
                )
            }
        }
    }
}

// Шаг 3 — Вложенный экран CourseDetailsScreen выводит полную информацию о курсе и демонстрирует
// два неявных Intent: отправку текста курса через меню «Поделиться» и открытие документации в браузере.
// Можно перейти в IntentActions.kt (функции shareCourse и openWebPage) для просмотра устройства этих Intent
@Composable
fun CourseDetailsScreen(
    course: Course?,
    isFavorite: Boolean,
    onToggleFavorite: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current

    if (course == null) {
        Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("Курс не найден")
        }
        return
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(text = course.title, style = MaterialTheme.typography.headlineSmall)
        Text(
            text = "Категория: ${course.category} | Длительность: ${course.durationHours} ч.",
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.primary
        )
        Text(text = course.description, style = MaterialTheme.typography.bodyLarge)

        Button(
            onClick = onToggleFavorite,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(if (isFavorite) "Убрать из избранного" else "Добавить в избранное")
        }

        HorizontalDivider()
        Text(
            text = "Действия через неявный Intent:",
            style = MaterialTheme.typography.titleSmall
        )

        OutlinedButton(
            onClick = { IntentActions.shareCourse(context, course) },
            modifier = Modifier.fillMaxWidth()
        ) {
            Icon(Icons.Default.Share, contentDescription = null)
            Text(" Поделиться курсом (ACTION_SEND)")
        }

        OutlinedButton(
            onClick = { IntentActions.openWebPage(context, course.docUrl) },
            modifier = Modifier.fillMaxWidth()
        ) {
            Icon(Icons.Default.Info, contentDescription = null)
            Text(" Открыть документацию в браузере")
        }
    }
}

// Шаг 4 — Экран FavoritesScreen показывает сохранённые в DataStore курсы (или заглушку, если список пуст),
// переиспользуя уже готовый компонент CatalogScreen
@Composable
fun FavoritesScreen(
    favoriteCourses: List<Course>,
    onCourseClick: (Int) -> Unit,
    onToggleFavorite: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    if (favoriteCourses.isEmpty()) {
        Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text(
                text = "В избранном пока пусто.\nОтметьте сердечком любой курс!",
                style = MaterialTheme.typography.bodyLarge
            )
        }
    } else {
        CatalogScreen(
            courses = favoriteCourses,
            favoriteIds = favoriteCourses.map { it.id }.toSet(),
            onCourseClick = onCourseClick,
            onToggleFavorite = onToggleFavorite,
            modifier = modifier
        )
    }
}

// Шаг 5 — Экран ProfileScreen совмещает работу с хранилищем DataStore (сохранение имени, тёмная тема, сброс)
// и переходы через Intent: открытие второй Activity и переход в системные настройки приложения.
// Можно перейти в UserPreferencesRepository.kt для просмотра записи на диск
// или в StudentCardActivity.kt для просмотра второй Activity
@Composable
fun ProfileScreen(
    currentName: String,
    isDarkTheme: Boolean,
    favoritesCount: Int,
    onSaveName: (String) -> Unit,
    onToggleDarkTheme: (Boolean) -> Unit,
    onClearStorage: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var nameInput by rememberSaveable(currentName) { mutableStateOf(currentName) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(text = "Настройки (DataStore)", style = MaterialTheme.typography.titleLarge)

        OutlinedTextField(
            value = nameInput,
            onValueChange = { nameInput = it },
            label = { Text("Имя студента (видно в боковом меню)") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        Button(
            onClick = { onSaveName(nameInput) },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Сохранить имя в DataStore")
        }

        HorizontalDivider()

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text("Тёмная тема", style = MaterialTheme.typography.titleMedium)
                Text(
                    text = "Сохраняется даже после перезапуска приложения",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Switch(
                checked = isDarkTheme,
                onCheckedChange = onToggleDarkTheme
            )
        }

        HorizontalDivider()

        Text(
            text = "Переходы через Intent:",
            style = MaterialTheme.typography.titleMedium
        )

        Button(
            onClick = {
                IntentActions.openStudentCardActivity(
                    context = context,
                    studentName = currentName,
                    favoritesCount = favoritesCount
                )
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Icon(Icons.Default.AccountBox, contentDescription = null)
            Text(" Открыть студенческий (Явный Intent)")
        }

        OutlinedButton(
            onClick = { IntentActions.openAppSystemSettings(context) },
            modifier = Modifier.fillMaxWidth()
        ) {
            Icon(Icons.Default.Settings, contentDescription = null)
            Text(" Системные настройки приложения")
        }

        HorizontalDivider()

        Text(
            text = "Сохранено избранных курсов: $favoritesCount",
            style = MaterialTheme.typography.bodyMedium
        )

        OutlinedButton(
            onClick = onClearStorage,
            modifier = Modifier.fillMaxWidth()
        ) {
            Icon(Icons.Default.Delete, contentDescription = null)
            Text(" Сбросить всё хранилище DataStore")
        }
    }
}

// Шаг 6 — Экран AboutScreen (открывается из бокового меню) показывает три коммуникационных неявных Intent:
// набор номера (tel:), отправку письма с именем студента (mailto:) и открытие точки на карте (geo:).
// Можно перейти в IntentActions.kt (функции dialPhone, sendSupportEmail, openCampusOnMap) для просмотра их реализации
@Composable
fun AboutScreen(
    studentName: String,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("О приложении и контакты", style = MaterialTheme.typography.headlineSmall)
        Text(
            text = "Учебный проект по Jetpack Compose:\n" +
                    "• Боковое меню ModalNavigationDrawer и нижний бар\n" +
                    "• Вложенный граф (@Serializable) и Preferences DataStore\n" +
                    "• Явные, неявные и входящие системные Intent",
            style = MaterialTheme.typography.bodyLarge
        )

        HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))

        Text(
            text = "Связь с кафедрой (неявные Intent):",
            style = MaterialTheme.typography.titleMedium
        )

        OutlinedButton(
            onClick = { IntentActions.dialPhone(context, "+79991234567") },
            modifier = Modifier.fillMaxWidth()
        ) {
            Icon(Icons.Default.Call, contentDescription = null)
            Text(" Позвонить в учебный отдел (tel:)")
        }

        OutlinedButton(
            onClick = { IntentActions.sendSupportEmail(context, studentName) },
            modifier = Modifier.fillMaxWidth()
        ) {
            Icon(Icons.Default.Email, contentDescription = null)
            Text(" Написать на почту (mailto:)")
        }

        OutlinedButton(
            onClick = { IntentActions.openCampusOnMap(context, "Москва, Кремль") },
            modifier = Modifier.fillMaxWidth()
        ) {
            Icon(Icons.Default.LocationOn, contentDescription = null)
            Text(" Показать кампус на карте (geo:)")
        }
    }
}
