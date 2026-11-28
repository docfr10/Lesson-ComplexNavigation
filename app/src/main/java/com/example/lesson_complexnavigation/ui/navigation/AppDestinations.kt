package com.example.lesson_complexnavigation.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Person
import androidx.compose.ui.graphics.vector.ImageVector
import kotlinx.serialization.Serializable

// Шаг 1 — Описываем типобезопасные маршруты (@Serializable) для раздела «Курсы»:
// родительский вложенный граф CatalogGraph, экран списка CatalogRoute и экран деталей CourseDetailsRoute с аргументом courseId
@Serializable
data object CatalogGraph

@Serializable
data object CatalogRoute

@Serializable
data class CourseDetailsRoute(val courseId: Int)

// Шаг 2 — Описываем маршруты остальных разделов приложения.
// Маршрут AboutRoute намеренно не добавлен в нижний бар — попасть на него можно только из бокового меню
@Serializable
data object FavoritesRoute

@Serializable
data object ProfileRoute

@Serializable
data object AboutRoute

// Шаг 3 — Описываем универсальную модель пункта меню (заголовок, объект маршрута и иконка)
data class NavItem<T : Any>(
    val title: String,
    val route: T,
    val icon: ImageVector
)

// Шаг 4 — Формируем списки пунктов для нижнего бара (bottomBarItems) и бокового меню (drawerItems).
// Можно перейти в AppShell.kt для просмотра того, как по этим спискам отрисовываются оба меню и подсвечивается активный раздел
val bottomBarItems = listOf(
    NavItem(title = "Курсы", route = CatalogGraph, icon = Icons.Default.Home),
    NavItem(title = "Избранное", route = FavoritesRoute, icon = Icons.Default.Favorite),
    NavItem(title = "Профиль", route = ProfileRoute, icon = Icons.Default.Person)
)

val drawerItems = listOf(
    NavItem(title = "Каталог курсов", route = CatalogGraph, icon = Icons.Default.Home),
    NavItem(title = "Избранные курсы", route = FavoritesRoute, icon = Icons.Default.Favorite),
    NavItem(title = "Профиль и тема", route = ProfileRoute, icon = Icons.Default.Person),
    NavItem(title = "О приложении", route = AboutRoute, icon = Icons.Default.Info)
)
