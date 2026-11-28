package com.example.lesson_complexnavigation.model

// Шаг 1 — Описываем неизменяемую модель курса (data class Course), которая передаётся в списки и экран деталей.
// Поле docUrl хранит веб-адрес для демонстрации открытия браузера через неявный Intent
data class Course(
    val id: Int,
    val title: String,
    val category: String,
    val durationHours: Int,
    val description: String,
    val docUrl: String
)

// Шаг 2 — Создаём учебный список курсов (пока без базы данных и сети).
// Можно перейти в AppViewModel.kt для просмотра фильтрации избранных курсов,
// либо в IntentActions.kt (функция openWebPage) для просмотра открытия ссылки docUrl
val sampleCourses = listOf(
    Course(
        id = 1,
        title = "Основы Kotlin",
        category = "Язык",
        durationHours = 16,
        description = "Переменные, коллекции, null-безопасность, классы и интерфейсы.",
        docUrl = "https://kotlinlang.org/docs/basic-syntax.html"
    ),
    Course(
        id = 2,
        title = "Jetpack Compose UI",
        category = "Интерфейс",
        durationHours = 12,
        description = "Декларативная вёрстка, контейнеры Column/Row/Box, состояния и списки.",
        docUrl = "https://developer.android.com/compose"
    ),
    Course(
        id = 3,
        title = "Архитектура и Навигация",
        category = "Jetpack",
        durationHours = 10,
        description = "ViewModel, StateFlow, многоэкранная навигация с аргументами и DataStore.",
        docUrl = "https://developer.android.com/guide/navigation"
    ),
    Course(
        id = 4,
        title = "Интеграция с Android SDK",
        category = "Система",
        durationHours = 8,
        description = "Работа с системными Intent, разрешениями и уведомлениями.",
        docUrl = "https://developer.android.com/guide/components/intents-filters"
    )
)
