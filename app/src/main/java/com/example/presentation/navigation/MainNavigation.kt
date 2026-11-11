package com.example.presentation.navigation

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.core.AppContainer
import com.example.presentation.ai.AiAssistantScreen
import com.example.presentation.ai.AiAssistantViewModel
import com.example.presentation.detail.DhikrDetailPagerScreen
import com.example.presentation.detail.DhikrDetailViewModel
import com.example.presentation.favorites.FavoritesScreen
import com.example.presentation.favorites.FavoritesViewModel
import com.example.presentation.home.HomeScreen
import com.example.presentation.home.HomeViewModel
import com.example.presentation.list.DhikrListScreen
import com.example.presentation.list.DhikrListViewModel
import com.example.presentation.quran.QuranDuasScreen
import com.example.presentation.quran.QuranDuasViewModel
import com.example.presentation.sebha.DigitalSebhaScreen
import com.example.presentation.sebha.DigitalSebhaViewModel
import com.example.presentation.settings.SettingsScreen
import com.example.presentation.settings.SettingsViewModel
import com.example.presentation.settings.VerificationPolicyScreen
import com.example.presentation.stats.StatsScreen
import java.net.URLDecoder
import java.net.URLEncoder
import java.nio.charset.StandardCharsets

sealed class Screen(val route: String, val titleAr: String, val iconFilled: ImageVector, val iconOutlined: ImageVector) {
    data object Home : Screen("home", "الرئيسية", Icons.Filled.Home, Icons.Outlined.Home)
    data object Quran : Screen("quran", "القرآن", Icons.Filled.MenuBook, Icons.Outlined.MenuBook)
    data object Ai : Screen("ai", "رفيق الذكر", Icons.Filled.AutoAwesome, Icons.Outlined.AutoAwesome)
    data object Favorites : Screen("favorites", "المفضلة", Icons.Filled.Favorite, Icons.Outlined.FavoriteBorder)
    data object Stats : Screen("stats", "إنجازاتي", Icons.Filled.BarChart, Icons.Outlined.BarChart)
    data object Settings : Screen("settings", "الإعدادات", Icons.Filled.Settings, Icons.Outlined.Settings)
}

val bottomNavItems = listOf(
    Screen.Home,
    Screen.Quran,
    Screen.Ai,
    Screen.Favorites,
    Screen.Stats,
    Screen.Settings
)

@Composable
fun MainAppNavigation(
    appContainer: AppContainer,
    modifier: Modifier = Modifier
) {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    val showBottomBar = bottomNavItems.any { it.route == currentRoute }

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        Scaffold(
            bottomBar = {
                if (showBottomBar) {
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surface,
                        tonalElevation = 0.dp,
                        modifier = Modifier.testTag("main_bottom_nav")
                    ) {
                        bottomNavItems.forEach { screen ->
                            val isSelected = currentRoute == screen.route
                            NavigationBarItem(
                                icon = {
                                    Icon(
                                        imageVector = if (isSelected) screen.iconFilled else screen.iconOutlined,
                                        contentDescription = screen.titleAr,
                                        modifier = Modifier.size(22.dp)
                                    )
                                },
                                label = {
                                    Text(
                                        text = screen.titleAr,
                                        fontSize = 11.sp,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                                    )
                                },
                                selected = isSelected,
                                onClick = {
                                    if (currentRoute != screen.route) {
                                        navController.navigate(screen.route) {
                                            popUpTo(navController.graph.findStartDestination().id) {
                                                saveState = true
                                            }
                                            launchSingleTop = true
                                            restoreState = true
                                        }
                                    }
                                },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = MaterialTheme.colorScheme.primary,
                                    selectedTextColor = MaterialTheme.colorScheme.primary,
                                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                    indicatorColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f)
                                ),
                                modifier = Modifier.testTag("nav_item_${screen.route}")
                            )
                        }
                    }
                }
            },
            modifier = modifier.fillMaxSize()
        ) { innerPadding ->
            NavHost(
                navController = navController,
                startDestination = Screen.Home.route,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                // 1. Home
                composable(Screen.Home.route) {
                    val homeViewModel: HomeViewModel = viewModel(
                        factory = HomeViewModel.Factory(
                            appContainer.dhikrRepository,
                            appContainer.preferencesRepository
                        )
                    )
                    HomeScreen(
                        viewModel = homeViewModel,
                        onCategoryClick = { categoryId, categoryTitle ->
                            val encodedTitle = URLEncoder.encode(categoryTitle, StandardCharsets.UTF_8.toString())
                            navController.navigate("category/$categoryId/$encodedTitle")
                        },
                        onDhikrClick = { dhikrId ->
                            navController.navigate("dhikr_detail?dhikrId=$dhikrId")
                        },
                        onOpenAiClick = {
                            navController.navigate(Screen.Ai.route)
                        },
                        onOpenSebhaClick = {
                            navController.navigate("sebha")
                        }
                    )
                }

                // 2. Quran Duas
                composable(Screen.Quran.route) {
                    val quranViewModel: QuranDuasViewModel = viewModel(
                        factory = QuranDuasViewModel.Factory(
                            appContainer.dhikrRepository,
                            appContainer.preferencesRepository
                        )
                    )
                    QuranDuasScreen(
                        viewModel = quranViewModel,
                        onDhikrClick = { dhikrId ->
                            navController.navigate("dhikr_detail?dhikrId=$dhikrId")
                        }
                    )
                }

                // 3. AI Assistant
                composable(Screen.Ai.route) {
                    val aiViewModel: AiAssistantViewModel = viewModel(
                        factory = AiAssistantViewModel.Factory(
                            appContainer.aiAssistantRepository,
                            appContainer.dhikrRepository
                        )
                    )
                    AiAssistantScreen(
                        viewModel = aiViewModel,
                        onDhikrClick = { dhikrId ->
                            navController.navigate("dhikr_detail?dhikrId=$dhikrId")
                        }
                    )
                }

                // 4. Favorites
                composable(Screen.Favorites.route) {
                    val favoritesViewModel: FavoritesViewModel = viewModel(
                        factory = FavoritesViewModel.Factory(
                            appContainer.dhikrRepository,
                            appContainer.preferencesRepository
                        )
                    )
                    FavoritesScreen(
                        viewModel = favoritesViewModel,
                        onDhikrClick = { dhikrId ->
                            navController.navigate("dhikr_detail?dhikrId=$dhikrId")
                        }
                    )
                }

                // 5. Stats
                composable(Screen.Stats.route) {
                    val homeViewModel: HomeViewModel = viewModel(
                        factory = HomeViewModel.Factory(
                            appContainer.dhikrRepository,
                            appContainer.preferencesRepository
                        )
                    )
                    StatsScreen(viewModel = homeViewModel)
                }

                // 6. Settings
                composable(Screen.Settings.route) {
                    val settingsViewModel: SettingsViewModel = viewModel(
                        factory = SettingsViewModel.Factory(
                            appContainer.preferencesRepository
                        )
                    )
                    SettingsScreen(
                        viewModel = settingsViewModel,
                        onOpenPolicyClick = {
                            navController.navigate("verification_policy")
                        }
                    )
                }

                // 7. Policy
                composable("verification_policy") {
                    VerificationPolicyScreen(
                        onBackClick = { navController.popBackStack() }
                    )
                }

                // 8. Category Dhikr List
                composable(
                    route = "category/{categoryId}/{categoryTitle}",
                    arguments = listOf(
                        navArgument("categoryId") { type = NavType.StringType },
                        navArgument("categoryTitle") { type = NavType.StringType }
                    )
                ) { backStackEntry ->
                    val categoryId = backStackEntry.arguments?.getString("categoryId") ?: ""
                    val encodedTitle = backStackEntry.arguments?.getString("categoryTitle") ?: ""
                    val categoryTitle = URLDecoder.decode(encodedTitle, StandardCharsets.UTF_8.toString())

                    val listViewModel: DhikrListViewModel = viewModel(
                        factory = DhikrListViewModel.Factory(
                            appContainer.dhikrRepository,
                            appContainer.preferencesRepository,
                            categoryId,
                            categoryTitle
                        )
                    )
                    DhikrListScreen(
                        viewModel = listViewModel,
                        onBackClick = { navController.popBackStack() },
                        onDhikrClick = { dhikrId ->
                            navController.navigate("dhikr_detail?categoryId=$categoryId&dhikrId=$dhikrId")
                        },
                        onStartFullWird = {
                            navController.navigate("dhikr_detail?categoryId=$categoryId")
                        }
                    )
                }

                // 9. Dhikr Detail Pager
                composable(
                    route = "dhikr_detail?categoryId={categoryId}&dhikrId={dhikrId}",
                    arguments = listOf(
                        navArgument("categoryId") {
                            type = NavType.StringType
                            nullable = true
                            defaultValue = null
                        },
                        navArgument("dhikrId") {
                            type = NavType.LongType
                            defaultValue = -1L
                        }
                    )
                ) { backStackEntry ->
                    val categoryId = backStackEntry.arguments?.getString("categoryId")
                    val rawDhikrId = backStackEntry.arguments?.getLong("dhikrId") ?: -1L
                    val dhikrId = if (rawDhikrId == -1L) null else rawDhikrId

                    val detailViewModel: DhikrDetailViewModel = viewModel(
                        factory = DhikrDetailViewModel.Factory(
                            appContainer.dhikrRepository,
                            appContainer.preferencesRepository,
                            categoryId,
                            dhikrId
                        )
                    )
                    DhikrDetailPagerScreen(
                        viewModel = detailViewModel,
                        onBackClick = { navController.popBackStack() }
                    )
                }

                // 10. Futuristic Digital Sebha
                composable("sebha") {
                    val sebhaViewModel: DigitalSebhaViewModel = viewModel(
                        factory = DigitalSebhaViewModel.Factory(
                            appContainer.dhikrRepository,
                            appContainer.preferencesRepository
                        )
                    )
                    DigitalSebhaScreen(
                        viewModel = sebhaViewModel,
                        onBackClick = { navController.popBackStack() }
                    )
                }
            }
        }
    }
}
