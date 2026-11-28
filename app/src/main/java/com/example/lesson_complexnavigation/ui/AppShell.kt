package com.example.lesson_complexnavigation.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.NavigationDrawerItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.navigation
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.example.lesson_complexnavigation.ui.navigation.AboutRoute
import com.example.lesson_complexnavigation.ui.navigation.CatalogGraph
import com.example.lesson_complexnavigation.ui.navigation.CatalogRoute
import com.example.lesson_complexnavigation.ui.navigation.CourseDetailsRoute
import com.example.lesson_complexnavigation.ui.navigation.FavoritesRoute
import com.example.lesson_complexnavigation.ui.navigation.ProfileRoute
import com.example.lesson_complexnavigation.ui.navigation.bottomBarItems
import com.example.lesson_complexnavigation.ui.navigation.drawerItems
import com.example.lesson_complexnavigation.ui.screens.AboutScreen
import com.example.lesson_complexnavigation.ui.screens.CatalogScreen
import com.example.lesson_complexnavigation.ui.screens.CourseDetailsScreen
import com.example.lesson_complexnavigation.ui.screens.FavoritesScreen
import com.example.lesson_complexnavigation.ui.screens.ProfileScreen
import com.example.lesson_complexnavigation.ui.viewModel.AppUiState
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppShell(
    uiState: AppUiState,
    effectiveDarkTheme: Boolean,
    onSaveName: (String) -> Unit,
    onToggleDarkTheme: (Boolean) -> Unit,
    onToggleFavorite: (Int) -> Unit,
    onClearStorage: () -> Unit,
    modifier: Modifier = Modifier
) {
    // Шаг 1 — Создаём контроллер навигации navController, состояние бокового меню drawerState
    // и UI-скоуп scope для плавного открытия/закрытия боковой шторки
    val navController = rememberNavController()
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()

    // Шаг 2 — Отслеживаем текущий маршрут в стеке навигации (currentDestination), чтобы понимать,
    // показывать ли нижний бар, стрелку «Назад» и какой заголовок ставить в верхнюю панель.
    // Можно перейти в AppDestinations.kt для просмотра объявления всех маршрутов
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination

    val isDetailsScreen = currentDestination?.hasRoute<CourseDetailsRoute>() == true
    val showBottomBar = !isDetailsScreen && bottomBarItems.any { item ->
        currentDestination?.hierarchy?.any { it.hasRoute(item.route::class) } == true
    }

    val topBarTitle = when {
        isDetailsScreen -> "Детали курса"
        currentDestination?.hasRoute<FavoritesRoute>() == true -> "Избранное"
        currentDestination?.hasRoute<ProfileRoute>() == true -> "Профиль"
        currentDestination?.hasRoute<AboutRoute>() == true -> "О приложении"
        else -> "Курсы"
    }

    // Шаг 3 — Перехватываем системный жест «Назад»: если шторка меню сейчас открыта,
    // закрываем её вместо выхода из приложения
    BackHandler(enabled = drawerState.isOpen) {
        scope.launch { drawerState.close() }
    }

    // Шаг 4 — Оборачиваем экран в выдвижное боковое меню ModalNavigationDrawer:
    // выводим в шапке имя студента из DataStore и генерируем список пунктов меню drawerItems
    ModalNavigationDrawer(
        modifier = modifier,
        drawerState = drawerState,
        // На экране деталей отключаем жест свайпа шторки, чтобы он не конфликтовал с системным свайпом «Назад»
        gesturesEnabled = !isDetailsScreen,
        drawerContent = {
            ModalDrawerSheet {
                Column(modifier = Modifier.padding(horizontal = 24.dp, vertical = 20.dp)) {
                    Text(
                        text = uiState.studentName,
                        style = MaterialTheme.typography.titleLarge
                    )
                    Text(
                        text = "Избранных курсов: ${uiState.favoriteIds.size}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                HorizontalDivider()
                Spacer(modifier = Modifier.height(8.dp))

                drawerItems.forEach { item ->
                    val selected = currentDestination?.hierarchy?.any {
                        it.hasRoute(item.route::class)
                    } == true

                    NavigationDrawerItem(
                        label = { Text(item.title) },
                        icon = { Icon(item.icon, contentDescription = item.title) },
                        selected = selected,
                        onClick = {
                            scope.launch { drawerState.close() }
                            navController.navigateToTopLevel(item.route)
                        },
                        modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding)
                    )
                }
            }
        }
    ) {
        // Шаг 5 — Собираем Scaffold с верхней панелью CenterAlignedTopAppBar (переключает иконку «Меню»
        // и стрелку «Назад») и нижней панелью вкладок NavigationBar
        Scaffold(
            topBar = {
                CenterAlignedTopAppBar(
                    title = { Text(topBarTitle) },
                    navigationIcon = {
                        if (isDetailsScreen) {
                            IconButton(onClick = { navController.navigateUp() }) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                    contentDescription = "Назад"
                                )
                            }
                        } else {
                            IconButton(onClick = { scope.launch { drawerState.open() } }) {
                                Icon(
                                    imageVector = Icons.Default.Menu,
                                    contentDescription = "Открыть меню"
                                )
                            }
                        }
                    }
                )
            },
            bottomBar = {
                if (showBottomBar) {
                    NavigationBar {
                        bottomBarItems.forEach { item ->
                            val selected = currentDestination?.hierarchy?.any {
                                it.hasRoute(item.route::class)
                            } == true

                            NavigationBarItem(
                                selected = selected,
                                onClick = { navController.navigateToTopLevel(item.route) },
                                icon = { Icon(item.icon, contentDescription = item.title) },
                                label = { Text(item.title) }
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            // Шаг 6 — Описываем NavHost и вложенный граф navigation<CatalogGraph>:
            // при нажатии на курс передаём его ID в CourseDetailsRoute, а на экране деталей достаём аргумент через toRoute.
            // Можно перейти в AppScreens.kt для просмотра UI каждого экрана
            NavHost(
                navController = navController,
                startDestination = CatalogGraph,
                modifier = Modifier.padding(innerPadding)
            ) {
                navigation<CatalogGraph>(startDestination = CatalogRoute) {
                    composable<CatalogRoute> {
                        CatalogScreen(
                            courses = uiState.courses,
                            favoriteIds = uiState.favoriteIds,
                            onCourseClick = { id ->
                                navController.navigate(CourseDetailsRoute(courseId = id))
                            },
                            onToggleFavorite = onToggleFavorite
                        )
                    }

                    composable<CourseDetailsRoute> { backStackEntry ->
                        val args = backStackEntry.toRoute<CourseDetailsRoute>()
                        val course = uiState.courses.find { it.id == args.courseId }

                        CourseDetailsScreen(
                            course = course,
                            isFavorite = args.courseId in uiState.favoriteIds,
                            onToggleFavorite = { onToggleFavorite(args.courseId) }
                        )
                    }
                }

                // Шаг 7 — Подключаем остальные разделы верхнего уровня (Избранное, Профиль и О приложении)
                composable<FavoritesRoute> {
                    FavoritesScreen(
                        favoriteCourses = uiState.favoriteCourses,
                        onCourseClick = { id ->
                            navController.navigate(CourseDetailsRoute(courseId = id))
                        },
                        onToggleFavorite = onToggleFavorite
                    )
                }

                composable<ProfileRoute> {
                    ProfileScreen(
                        currentName = uiState.studentName,
                        isDarkTheme = effectiveDarkTheme,
                        favoritesCount = uiState.favoriteIds.size,
                        onSaveName = onSaveName,
                        onToggleDarkTheme = onToggleDarkTheme,
                        onClearStorage = onClearStorage
                    )
                }

                composable<AboutRoute> {
                    AboutScreen(studentName = uiState.studentName)
                }
            }
        }
    }
}

// Шаг 8 — Настраиваем правильный переход между главными разделами (рекомендация Google):
// очищаем стек до стартового экрана с сохранением состояния вкладки (saveState), не плодим дубликаты (launchSingleTop)
// и восстанавливаем скролл при возврате (restoreState)
private fun <T : Any> NavHostController.navigateToTopLevel(route: T) {
    navigate(route) {
        popUpTo(graph.findStartDestination().id) {
            saveState = true
        }
        launchSingleTop = true
        restoreState = true
    }
}
