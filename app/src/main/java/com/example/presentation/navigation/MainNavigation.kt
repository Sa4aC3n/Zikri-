package com.example.presentation.navigation

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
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
import com.example.ui.designsystem.LocalReducedMotion
import com.example.ui.designsystem.ZikriMotion
import com.example.ui.designsystem.rememberZikriLayoutMetrics
import com.example.fasting.presentation.FastingCalendarScreen
import com.example.fasting.presentation.FastingCalendarViewModel
import com.example.islamiccontent.presentation.IslamicLibraryDetailScreen
import com.example.islamiccontent.presentation.IslamicLibraryScreen
import com.example.islamiccontent.presentation.IslamicLibraryViewModel
import com.example.prayer.presentation.PrayerContentDetailScreen
import com.example.prayer.presentation.PrayerNotificationsScreen
import com.example.prayer.presentation.PrayerNotificationsViewModel
import com.example.prayer.presentation.PrayerSettingsScreen
import com.example.prayer.presentation.PrayerTimesScreen
import com.example.prayer.presentation.PrayerTimesViewModel
import com.example.prayer.presentation.SunnahRemindersScreen
import com.example.prayer.presentation.SunnahRemindersViewModel
import com.example.tracker.presentation.DailyTrackerViewModel
import com.example.tracker.presentation.DailyWorshipTrackerScreen
import com.example.tracker.presentation.TrackerManageScreen
import com.example.tracker.presentation.TrackerManageViewModel
import com.example.tracker.presentation.WorshipStatsScreen
import java.time.LocalDate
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
    data object Quran : Screen("quran", "القرآن", Icons.AutoMirrored.Filled.MenuBook, Icons.AutoMirrored.Outlined.MenuBook)
    data object Tracker : Screen("worship_tracker_tab", "محاسبتي", Icons.Filled.CheckCircle, Icons.Outlined.CheckCircle)
    data object Favorites : Screen("favorites", "المفضلة", Icons.Filled.Favorite, Icons.Outlined.FavoriteBorder)
    data object Stats : Screen("stats", "إنجازاتي", Icons.Filled.BarChart, Icons.Outlined.BarChart)
    data object Settings : Screen("settings", "الإعدادات", Icons.Filled.Settings, Icons.Outlined.Settings)
}

val bottomNavItems = listOf(
    Screen.Home,
    Screen.Quran,
    Screen.Tracker,
    Screen.Favorites,
    Screen.Stats,
    Screen.Settings
)

@Composable
fun MainAppNavigation(
    appContainer: AppContainer,
    modifier: Modifier = Modifier,
    pendingRoute: String? = null,
    onPendingRouteConsumed: () -> Unit = {}
) {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    LaunchedEffect(pendingRoute) {
        if (!pendingRoute.isNullOrBlank()) {
            navController.navigate(pendingRoute) {
                launchSingleTop = true
            }
            onPendingRouteConsumed()
        }
    }

    val showPrimaryNav = bottomNavItems.any { it.route == currentRoute }
    val layoutMetrics = rememberZikriLayoutMetrics()
    val useRail = layoutMetrics.useNavigationRail
    val reducedMotion = LocalReducedMotion.current

    fun navigateToTab(route: String) {
        if (currentRoute != route) {
            navController.navigate(route) {
                popUpTo(navController.graph.findStartDestination().id) {
                    saveState = true
                }
                launchSingleTop = true
                restoreState = true
            }
        }
    }

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        Scaffold(
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            bottomBar = {
                if (showPrimaryNav && !useRail) {
                    Column {
                        HorizontalDivider(
                            thickness = 0.8.dp,
                            color = MaterialTheme.colorScheme.outlineVariant
                        )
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
                                            fontSize = 10.sp,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                                        )
                                    },
                                    selected = isSelected,
                                    onClick = { navigateToTab(screen.route) },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = MaterialTheme.colorScheme.primary,
                                        selectedTextColor = MaterialTheme.colorScheme.primary,
                                        unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                        unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                        indicatorColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.88f)
                                    ),
                                    modifier = Modifier.testTag("nav_item_${screen.route}")
                                )
                            }
                        }
                    }
                }
            },
            modifier = modifier.fillMaxSize()
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (showPrimaryNav && useRail) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surface,
                        modifier = Modifier
                            .fillMaxHeight()
                            .statusBarsPadding()
                            .testTag("main_nav_rail")
                    ) {
                        bottomNavItems.forEach { screen ->
                            val isSelected = currentRoute == screen.route
                            NavigationRailItem(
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
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                                    )
                                },
                                selected = isSelected,
                                onClick = { navigateToTab(screen.route) },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = MaterialTheme.colorScheme.primary,
                                    selectedTextColor = MaterialTheme.colorScheme.primary,
                                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                    indicatorColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.88f)
                                ),
                                modifier = Modifier.testTag("nav_item_${screen.route}")
                            )
                        }
                    }
                    VerticalDivider(
                        thickness = 0.8.dp,
                        color = MaterialTheme.colorScheme.outlineVariant
                    )
                }

                NavHost(
                    navController = navController,
                    startDestination = Screen.Home.route,
                    enterTransition = { ZikriMotion.screenEnter(reducedMotion) },
                    exitTransition = { ZikriMotion.screenExit(reducedMotion) },
                    popEnterTransition = { ZikriMotion.screenPopEnter(reducedMotion) },
                    popExitTransition = { ZikriMotion.screenPopExit(reducedMotion) },
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                ) {
                // 1. Home
                composable(Screen.Home.route) {
                    val homeViewModel: HomeViewModel = viewModel(
                        factory = HomeViewModel.Factory(
                            appContainer.dhikrRepository,
                            appContainer.preferencesRepository
                        )
                    )
                    val prayerViewModel: PrayerTimesViewModel = viewModel(
                        factory = PrayerTimesViewModel.Factory(appContainer.prayerRepository)
                    )
                    val prayerUiState by prayerViewModel.uiState.collectAsStateWithLifecycle()

                    val trackerViewModel: DailyTrackerViewModel = viewModel(
                        factory = DailyTrackerViewModel.Factory(appContainer.trackerRepository)
                    )
                    val trackerUiState by trackerViewModel.uiState.collectAsStateWithLifecycle()

                    HomeScreen(
                        viewModel = homeViewModel,
                        onCategoryClick = { categoryId, categoryTitle ->
                            val encodedTitle = URLEncoder.encode(categoryTitle, StandardCharsets.UTF_8.toString())
                            navController.navigate("category/$categoryId/$encodedTitle")
                        },
                        onDhikrClick = { dhikrId ->
                            navController.navigate("dhikr_detail?dhikrId=$dhikrId")
                        },
                        onOpenSebhaClick = {
                            navController.navigate("sebha")
                        },
                        prayerUiState = prayerUiState,
                        onOpenPrayerClick = {
                            navController.navigate("prayer_times")
                        },
                        trackerUiState = trackerUiState,
                        onOpenTrackerClick = {
                            navigateToTab(Screen.Tracker.route)
                        },
                        onOpenFastingClick = {
                            navController.navigate("fasting_calendar")
                        },
                        onOpenLibraryClick = {
                            navController.navigate("islamic_library")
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

                // 3. Daily Worship Tracker Bottom Tab (replaces removed AI companion tab)
                composable(Screen.Tracker.route) {
                    val trackerViewModel: DailyTrackerViewModel = viewModel(
                        factory = DailyTrackerViewModel.Factory(appContainer.trackerRepository)
                    )
                    DailyWorshipTrackerScreen(
                        viewModel = trackerViewModel,
                        onBackClick = { navController.navigate(Screen.Home.route) },
                        onOpenStatsClick = { navController.navigate("worship_tracker_stats") },
                        onOpenManageClick = { navController.navigate("worship_tracker_manage?tab=0") },
                        showBackButton = false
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
                    StatsScreen(
                        viewModel = homeViewModel,
                        onOpenWorshipStatsClick = {
                            navController.navigate("worship_tracker_stats")
                        }
                    )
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
                        },
                        onOpenPrayerSettingsClick = {
                            navController.navigate("prayer_settings")
                        },
                        onOpenPrayerNotificationsClick = {
                            navController.navigate("prayer_notifications")
                        },
                        onOpenSunnahRemindersClick = {
                            navController.navigate("sunnah_reminders")
                        },
                        onOpenFastingCalendarClick = {
                            navController.navigate("fasting_calendar")
                        },
                        onOpenIslamicLibraryClick = {
                            navController.navigate("islamic_library")
                        },
                        onOpenTrackerManageClick = {
                            navController.navigate("worship_tracker_manage?tab=1")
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

                // 11. Prayer Times (Phase 1, 2 & 3: Prayer Times + Live Notifications + Sunnah Shortcut)
                composable("prayer_times") {
                    val prayerViewModel: PrayerTimesViewModel = viewModel(
                        factory = PrayerTimesViewModel.Factory(
                            prayerRepository = appContainer.prayerRepository,
                            notificationRepository = appContainer.prayerNotificationRepository,
                            notificationScheduler = appContainer.prayerNotificationScheduler,
                            sunnahReminderRepository = appContainer.sunnahReminderRepository
                        )
                    )
                    PrayerTimesScreen(
                        viewModel = prayerViewModel,
                        onBackClick = { navController.popBackStack() },
                        onOpenSettingsClick = { navController.navigate("prayer_settings") },
                        onOpenNotificationsClick = { navController.navigate("prayer_notifications") },
                        onOpenSunnahRemindersClick = { navController.navigate("sunnah_reminders") },
                        onOpenFastingCalendarClick = { navController.navigate("fasting_calendar") },
                        onOpenIslamicLibraryClick = { navController.navigate("islamic_library") }
                    )
                }

                // 12. Prayer Times Settings
                composable("prayer_settings") {
                    val prayerViewModel: PrayerTimesViewModel = viewModel(
                        factory = PrayerTimesViewModel.Factory(
                            prayerRepository = appContainer.prayerRepository,
                            notificationRepository = appContainer.prayerNotificationRepository,
                            notificationScheduler = appContainer.prayerNotificationScheduler,
                            sunnahReminderRepository = appContainer.sunnahReminderRepository
                        )
                    )
                    PrayerSettingsScreen(
                        viewModel = prayerViewModel,
                        onBackClick = { navController.popBackStack() },
                        onOpenNotificationsClick = { navController.navigate("prayer_notifications") }
                    )
                }

                // 12.7. Duha, Qiyam (Last Third), Witr & Rawatib Reminders (Phase 3)
                composable("sunnah_reminders") {
                    val sunnahViewModel: SunnahRemindersViewModel = viewModel(
                        factory = SunnahRemindersViewModel.Factory(
                            prayerRepository = appContainer.prayerRepository,
                            sunnahRepository = appContainer.sunnahReminderRepository,
                            sunnahCalculator = appContainer.sunnahTimesCalculator,
                            scheduler = appContainer.prayerNotificationScheduler
                        )
                    )
                    SunnahRemindersScreen(
                        viewModel = sunnahViewModel,
                        onBackClick = { navController.popBackStack() },
                        onOpenCitySettingsClick = { navController.navigate("prayer_settings") },
                        onPreviewContentClick = { contentId ->
                            navController.navigate("prayer_content_detail/$contentId?prayer=SUNNAH")
                        }
                    )
                }

                // 12.8. Fasting & Hijri Calendar Screen (Phase 4)
                composable("fasting_calendar") {
                    val fastingViewModel: FastingCalendarViewModel = viewModel(
                        factory = FastingCalendarViewModel.Factory(
                            fastingRepository = appContainer.fastingRepository,
                            prayerRepository = appContainer.prayerRepository,
                            fastingScheduler = appContainer.fastingReminderScheduler
                        )
                    )
                    FastingCalendarScreen(
                        viewModel = fastingViewModel,
                        onBackClick = { navController.popBackStack() },
                        onPreviewHadithClick = { contentId ->
                            navController.navigate("prayer_content_detail/$contentId?prayer=FASTING")
                        }
                    )
                }

                // 12.9. Verified Offline Islamic Content Library (Phase 5)
                composable("islamic_library") {
                    val libraryViewModel: IslamicLibraryViewModel = viewModel(
                        factory = IslamicLibraryViewModel.Factory(appContainer.islamicLibraryRepository)
                    )
                    IslamicLibraryScreen(
                        viewModel = libraryViewModel,
                        onBackClick = { navController.popBackStack() },
                        onItemClick = { itemId ->
                            navController.navigate("islamic_library_detail/$itemId")
                        }
                    )
                }

                // 12.10. Verified Islamic Content Detail Screen (Phase 5)
                composable(
                    route = "islamic_library_detail/{itemId}",
                    arguments = listOf(
                        navArgument("itemId") { type = NavType.StringType }
                    )
                ) { backStackEntry ->
                    val itemId = backStackEntry.arguments?.getString("itemId") ?: ""
                    val libraryViewModel: IslamicLibraryViewModel = viewModel(
                        factory = IslamicLibraryViewModel.Factory(appContainer.islamicLibraryRepository)
                    )
                    IslamicLibraryDetailScreen(
                        itemId = itemId,
                        viewModel = libraryViewModel,
                        onBackClick = { navController.popBackStack() }
                    )
                }

                // 12.5. Full Prayer Notifications Customization (Phase 2)
                composable("prayer_notifications") {
                    val notificationsViewModel: PrayerNotificationsViewModel = viewModel(
                        factory = PrayerNotificationsViewModel.Factory(
                            prayerRepository = appContainer.prayerRepository,
                            notificationRepository = appContainer.prayerNotificationRepository,
                            scheduler = appContainer.prayerNotificationScheduler
                        )
                    )
                    PrayerNotificationsScreen(
                        viewModel = notificationsViewModel,
                        onBackClick = { navController.popBackStack() },
                        onOpenCitySettingsClick = { navController.navigate("prayer_settings") },
                        onPreviewContentClick = { contentId, prayerType ->
                            navController.navigate("prayer_content_detail/$contentId?prayer=${prayerType.name}")
                        }
                    )
                }

                // 12.6. Verified Prayer Notification Content Detail Screen (Phase 2)
                composable(
                    route = "prayer_content_detail/{contentId}?prayer={prayer}",
                    arguments = listOf(
                        navArgument("contentId") { type = NavType.StringType },
                        navArgument("prayer") {
                            type = NavType.StringType
                            nullable = true
                            defaultValue = null
                        }
                    )
                ) { backStackEntry ->
                    val contentId = backStackEntry.arguments?.getString("contentId") ?: ""
                    val prayerName = backStackEntry.arguments?.getString("prayer")
                    PrayerContentDetailScreen(
                        contentId = contentId,
                        prayerName = prayerName,
                        onBackClick = { navController.popBackStack() },
                        onOpenPrayerTimesClick = {
                            navController.navigate("prayer_times") {
                                launchSingleTop = true
                            }
                        }
                    )
                }

                // 13. Daily Worship Tracker (Phase 2 & 3: محاسبتي اليومية والجدول الشهري)
                composable(
                    route = "worship_tracker?year={year}&month={month}",
                    arguments = listOf(
                        navArgument("year") {
                            type = NavType.IntType
                            defaultValue = -1
                        },
                        navArgument("month") {
                            type = NavType.IntType
                            defaultValue = -1
                        }
                    )
                ) { backStackEntry ->
                    val yearArg = backStackEntry.arguments?.getInt("year") ?: -1
                    val monthArg = backStackEntry.arguments?.getInt("month") ?: -1
                    val initialDate = if (yearArg > 0 && monthArg in 1..12) {
                        LocalDate.of(yearArg, monthArg, 1)
                    } else {
                        LocalDate.now()
                    }
                    val trackerViewModel: DailyTrackerViewModel = viewModel(
                        factory = DailyTrackerViewModel.Factory(appContainer.trackerRepository, initialDate)
                    )
                    DailyWorshipTrackerScreen(
                        viewModel = trackerViewModel,
                        onBackClick = { navController.popBackStack() },
                        onOpenStatsClick = { navController.navigate("worship_tracker_stats") },
                        onOpenManageClick = { navController.navigate("worship_tracker_manage?tab=0") }
                    )
                }

                // 14. Daily / Monthly / Annual Worship Stats (Phase 3)
                composable("worship_tracker_stats") {
                    val trackerViewModel: DailyTrackerViewModel = viewModel(
                        factory = DailyTrackerViewModel.Factory(appContainer.trackerRepository)
                    )
                    WorshipStatsScreen(
                        viewModel = trackerViewModel,
                        onBackClick = { navController.popBackStack() },
                        onOpenMonthInTracker = { year, month ->
                            navController.navigate("worship_tracker?year=$year&month=$month")
                        }
                    )
                }

                // 15. Custom Tasks, Categories & Independent Optional Reminders (Phase 4)
                composable(
                    route = "worship_tracker_manage?tab={tab}",
                    arguments = listOf(
                        navArgument("tab") {
                            type = NavType.IntType
                            defaultValue = 0
                        }
                    )
                ) { backStackEntry ->
                    val initialTab = backStackEntry.arguments?.getInt("tab") ?: 0
                    val manageViewModel: TrackerManageViewModel = viewModel(
                        factory = TrackerManageViewModel.Factory(
                            trackerRepository = appContainer.trackerRepository,
                            reminderScheduler = appContainer.trackerReminderScheduler
                        )
                    )
                    TrackerManageScreen(
                        viewModel = manageViewModel,
                        onBackClick = { navController.popBackStack() },
                        initialTab = initialTab
                    )
                }
            }
            }
        }
    }
}
