package com.example.prayer.presentation

import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.NightsStay
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.NotificationsNone
import androidx.compose.material.icons.filled.NotificationsOff
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material.icons.filled.WbTwilight
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.app.NotificationManagerCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.prayer.data.OfflineLocationHelper
import com.example.prayer.domain.ArabicPrayerFormatter
import com.example.prayer.domain.EgyptCity
import com.example.prayer.domain.PrayerDaySchedule
import com.example.prayer.domain.PrayerEntry
import com.example.prayer.domain.PrayerNotificationConfig
import com.example.prayer.domain.PrayerSettings
import com.example.prayer.domain.PrayerSoundMode
import com.example.prayer.domain.PrayerType
import com.example.ui.designsystem.LocalZikriColors
import com.example.ui.designsystem.ZikriAdaptiveContainer
import com.example.ui.designsystem.ZikriRadius
import com.example.ui.designsystem.ZikriSpacing
import com.example.ui.designsystem.zikriPressScale
import com.example.ui.theme.AccentGold
import com.example.ui.theme.IslamicArabesqueWatermark
import com.example.ui.theme.LocalGlowColor
import com.example.ui.theme.LocalGlowingEnabled
import com.example.ui.theme.spiritualGlowBorder

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PrayerTimesScreen(
    viewModel: PrayerTimesViewModel,
    onBackClick: () -> Unit,
    onOpenSettingsClick: () -> Unit,
    onOpenNotificationsClick: () -> Unit = {},
    onOpenSunnahRemindersClick: () -> Unit = {},
    onOpenFastingCalendarClick: () -> Unit = {},
    onOpenIslamicLibraryClick: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val isGlowing = LocalGlowingEnabled.current
    val glowColor = LocalGlowColor.current
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }

    val locationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            viewModel.detectLocationViaGps(context)
        } else {
            viewModel.reportLocationPermissionDenied()
        }
    }

    LaunchedEffect(uiState.statusMessageAr) {
        uiState.statusMessageAr?.let { message ->
            snackbarHostState.showSnackbar(message)
            viewModel.clearStatusMessage()
        }
    }

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = {
                        Column {
                            Text(
                                text = "مواقيت الصلاة",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "الصلاة والصيام • يعمل دون إنترنت",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    },
                    navigationIcon = {
                        IconButton(
                            onClick = onBackClick,
                            modifier = Modifier.testTag("prayer_back_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "رجوع"
                            )
                        }
                    },
                    actions = {
                        IconButton(
                            onClick = onOpenNotificationsClick,
                            modifier = Modifier.testTag("prayer_notifications_action")
                        ) {
                            Icon(
                                imageVector = Icons.Default.NotificationsActive,
                                contentDescription = "إشعارات الصلاة",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                        IconButton(
                            onClick = onOpenSettingsClick,
                            modifier = Modifier.testTag("prayer_settings_action")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Settings,
                                contentDescription = "إعدادات المواقيت",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.background
                    )
                )
            },
            snackbarHost = { SnackbarHost(snackbarHostState) },
            modifier = modifier.testTag("prayer_times_screen")
        ) { paddingValues ->
            when {
                uiState.isLoading -> {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(paddingValues),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                    }
                }

                !uiState.settings.isCitySelected || uiState.schedule == null -> {
                    EgyptCityOnboardingView(
                        searchQuery = uiState.citySearchQuery,
                        filteredCities = uiState.filteredCities,
                        isLocatingGps = uiState.isLocatingGps,
                        onSearchQueryChange = viewModel::onCitySearchQueryChanged,
                        onSelectCity = viewModel::selectManualCity,
                        onRequestGps = {
                            if (OfflineLocationHelper.hasCoarseLocationPermission(context)) {
                                viewModel.detectLocationViaGps(context)
                            } else {
                                locationPermissionLauncher.launch(Manifest.permission.ACCESS_COARSE_LOCATION)
                            }
                        },
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(paddingValues)
                    )
                }

                else -> {
                    val schedule = uiState.schedule!!
                    val systemNotificationsEnabled = remember(context) {
                        NotificationManagerCompat.from(context).areNotificationsEnabled()
                    }
                    PrayerScheduleContent(
                        settings = uiState.settings,
                        schedule = schedule,
                        countdownText = uiState.countdownText,
                        remainingReadableAr = uiState.remainingReadableAr,
                        sunriseCountdownText = uiState.sunriseCountdownText,
                        notificationConfigs = uiState.notificationConfigs,
                        enabledNotificationsCount = uiState.enabledNotificationsCount,
                        systemNotificationsEnabled = systemNotificationsEnabled,
                        isGlowing = isGlowing,
                        glowColor = glowColor,
                        onOpenSettingsClick = onOpenSettingsClick,
                        onOpenNotificationsClick = onOpenNotificationsClick,
                        onOpenSunnahRemindersClick = onOpenSunnahRemindersClick,
                        onOpenFastingCalendarClick = onOpenFastingCalendarClick,
                        onOpenIslamicLibraryClick = onOpenIslamicLibraryClick,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(paddingValues)
                    )
                }
            }
        }
    }
}

@Composable
private fun EgyptCityOnboardingView(
    searchQuery: String,
    filteredCities: List<EgyptCity>,
    isLocatingGps: Boolean,
    onSearchQueryChange: (String) -> Unit,
    onSelectCity: (EgyptCity) -> Unit,
    onRequestGps: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isGlowing = LocalGlowingEnabled.current
    val glowColor = LocalGlowColor.current

    LazyColumn(
        modifier = modifier
            .background(MaterialTheme.colorScheme.background)
            .testTag("egypt_city_onboarding"),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Card(
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .spiritualGlowBorder(
                        isGlowing = isGlowing,
                        glowColor = glowColor,
                        baseOutline = MaterialTheme.colorScheme.outline
                    )
            ) {
                Box(modifier = Modifier.fillMaxWidth()) {
                    IslamicArabesqueWatermark(
                        modifier = Modifier
                            .size(110.dp)
                            .align(Alignment.TopEnd),
                        color = MaterialTheme.colorScheme.primary,
                        alpha = 0.06f
                    )
                    Column(modifier = Modifier.padding(18.dp)) {
                        Text(
                            text = "اختر محافظتك أو مدينتك في مصر",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "تُحسب المواقيت محليًا بدقة وفق الهيئة المصرية العامة للمساحة ودون الحاجة للإنترنت. تحديد الموقع GPS اختياري تمامًا.",
                            style = MaterialTheme.typography.bodySmall,
                            lineHeight = 20.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(14.dp))
                        OutlinedButton(
                            onClick = onRequestGps,
                            enabled = !isLocatingGps,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("gps_detect_button")
                        ) {
                            if (isLocatingGps) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(18.dp),
                                    strokeWidth = 2.dp
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("جاري تحديد موقعك محليًا...")
                            } else {
                                Icon(
                                    imageVector = Icons.Default.MyLocation,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("تحديد موقعي تلقائيًا (GPS اختياري)", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }

        item {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = onSearchQueryChange,
                placeholder = { Text("ابحث باسم المحافظة أو المدينة (مثل: الإسكندرية، أسوان، المنصورة...)", fontSize = 13.sp) },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = "بحث",
                        tint = MaterialTheme.colorScheme.primary
                    )
                },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { onSearchQueryChange("") }) {
                            Icon(imageVector = Icons.Default.Clear, contentDescription = "مسح")
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = MaterialTheme.colorScheme.surface,
                    unfocusedContainerColor = MaterialTheme.colorScheme.surface
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("city_search_field")
            )
        }

        items(filteredCities, key = { it.id }) { city ->
            CityPickerRow(
                city = city,
                isSelected = false,
                onClick = { onSelectCity(city) }
            )
        }
    }
}

@Composable
private fun PrayerScheduleContent(
    settings: PrayerSettings,
    schedule: PrayerDaySchedule,
    countdownText: String,
    remainingReadableAr: String,
    sunriseCountdownText: String?,
    notificationConfigs: Map<PrayerType, PrayerNotificationConfig>,
    enabledNotificationsCount: Int,
    systemNotificationsEnabled: Boolean,
    isGlowing: Boolean,
    glowColor: Color,
    onOpenSettingsClick: () -> Unit,
    onOpenNotificationsClick: () -> Unit,
    onOpenSunnahRemindersClick: () -> Unit,
    onOpenFastingCalendarClick: () -> Unit,
    onOpenIslamicLibraryClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val zikriColors = LocalZikriColors.current
    ZikriAdaptiveContainer(modifier = modifier.background(MaterialTheme.colorScheme.background)) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(horizontal = ZikriSpacing.lg, vertical = ZikriSpacing.md),
        verticalArrangement = Arrangement.spacedBy(ZikriSpacing.md)
    ) {
        // 1. Location + Hijri & Gregorian Dates Header (clean CalendarMonth vector icon)
        item {
            Card(
                shape = RoundedCornerShape(ZikriRadius.lg),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.outline),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(ZikriSpacing.lg)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = Icons.Default.LocationOn,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = settings.displayLocationAr,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(ZikriRadius.pill),
                            color = MaterialTheme.colorScheme.primaryContainer,
                            modifier = Modifier
                                .zikriPressScale()
                                .clickable { onOpenSettingsClick() }
                        ) {
                            Text(
                                text = "تغيير المدينة",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 11.dp, vertical = 5.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.CalendarMonth,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = schedule.hijriDateAr,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = schedule.gregorianDateAr,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "طريقة الحساب: ${settings.calculationMethod.titleAr}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        // 2. Signature Deep Sanctuary Emerald Hero Card (Rich calm forest container in Dark Mode)
        item {
            val nextStatus = schedule.nextPrayerStatus
            val isDark = MaterialTheme.colorScheme.background.luminance() < 0.5f
            val heroStart = if (isDark) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.primary
            val heroEnd = if (isDark) Color(0xFF0C2B23) else MaterialTheme.colorScheme.secondary
            val heroContent = if (isDark) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onPrimary
            Card(
                shape = RoundedCornerShape(ZikriRadius.xl),
                colors = CardDefaults.cardColors(
                    containerColor = heroStart,
                    contentColor = heroContent
                ),
                border = if (isDark) BorderStroke(0.9.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)) else null,
                elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("next_prayer_hero_card")
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            brush = Brush.linearGradient(
                                colors = listOf(heroStart, heroEnd)
                            )
                        )
                        .padding(ZikriSpacing.xl)
                ) {
                    IslamicArabesqueWatermark(
                        modifier = Modifier
                            .size(140.dp)
                            .align(Alignment.CenterEnd),
                        color = heroContent,
                        alpha = 0.08f
                    )

                    Column(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                shape = RoundedCornerShape(ZikriRadius.pill),
                                color = heroContent.copy(alpha = 0.18f)
                            ) {
                                Text(
                                    text = if (nextStatus.isTomorrow) "الصلاة القادمة (غدًا)" else "الصلاة القادمة",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = heroContent,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 11.dp, vertical = 4.dp)
                                )
                            }

                            val currentLabel = if (nextStatus.currentObligatoryPrayer != null) {
                                "الحالية: ${nextStatus.currentObligatoryPrayer.titleAr}"
                            } else {
                                "بعد الشروق • قبل الظهر"
                            }
                            Surface(
                                shape = RoundedCornerShape(ZikriRadius.pill),
                                color = heroContent.copy(alpha = 0.12f)
                            ) {
                                Text(
                                    text = currentLabel,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = heroContent.copy(alpha = 0.9f),
                                    fontWeight = FontWeight.Medium,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(ZikriSpacing.lg))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Bottom
                        ) {
                            Column {
                                Text(
                                    text = nextStatus.nextPrayer.subtitleAr,
                                    style = MaterialTheme.typography.headlineMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = heroContent
                                )
                                Text(
                                    text = ArabicPrayerFormatter.formatTime12HourAr(nextStatus.nextPrayerTime),
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = heroContent.copy(alpha = 0.88f)
                                )
                            }

                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = countdownText,
                                    style = MaterialTheme.typography.headlineSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = heroContent
                                )
                                Text(
                                    text = remainingReadableAr,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = heroContent.copy(alpha = 0.82f)
                                )
                            }
                        }

                        if (nextStatus.upcomingSunriseTime != null && sunriseCountdownText != null) {
                            Spacer(modifier = Modifier.height(ZikriSpacing.md))
                            Surface(
                                shape = RoundedCornerShape(ZikriRadius.md),
                                color = heroContent.copy(alpha = 0.14f),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = ZikriSpacing.md, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.WbSunny,
                                        contentDescription = null,
                                        tint = zikriColors.accent,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "شروق الشمس (نهاية وقت الفجر): ${ArabicPrayerFormatter.formatTime12HourAr(nextStatus.upcomingSunriseTime)} • خلال $sunriseCountdownText",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = heroContent,
                                        fontWeight = FontWeight.Medium
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // 3. Six Prayer Times List
        item {
            Text(
                text = "مواقيت اليوم",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.padding(top = 4.dp)
            )
        }

        items(schedule.entries, key = { it.type.name }) { entry ->
            PrayerTimeEntryCard(
                entry = entry,
                notificationConfig = if (entry.type.isObligatoryPrayer) notificationConfigs[entry.type] else null,
                onNotificationIconClick = onOpenNotificationsClick,
                isGlowing = isGlowing,
                glowColor = glowColor
            )
        }

        // 4. Notification Status Summary + Direct Access to Full Prayer Notifications Settings
        item {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onOpenNotificationsClick() }
                    .testTag("prayer_notifications_status_card")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.primaryContainer,
                        modifier = Modifier.size(40.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = if (systemNotificationsEnabled && enabledNotificationsCount > 0) {
                                    Icons.Default.NotificationsActive
                                } else {
                                    Icons.Default.NotificationsNone
                                },
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (systemNotificationsEnabled) {
                                "إشعارات الصلاة: مفعّلة لـ $enabledNotificationsCount من 5 صلوات"
                            } else {
                                "إشعارات النظام غير مفعّلة حاليًا على الجهاز"
                            },
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "اضغط لتخصيص كل صلاة (الصوت، الاهتزاز، الصامت، التذكير المسبق، والمحتوى الموثق)",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        // 4.5. Duha, Qiyam (Last Third) & Nawafil Custom Reminders Shortcut (Phase 3)
        item {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onOpenSunnahRemindersClick() }
                    .testTag("prayer_open_sunnah_card")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = CircleShape,
                        color = AccentGold.copy(alpha = 0.16f),
                        modifier = Modifier.size(40.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Default.AutoAwesome,
                                contentDescription = null,
                                tint = AccentGold,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "صلاة الضحى وقيام الليل والسنن الرواتب",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "حساب نافذة الضحى والثلث الأخير ديناميكيًا وتخصيص تذكيرات النوافل يدويًا",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        // 4.6. Fasting & Hijri Calendar Shortcut (Phase 4)
        item {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onOpenFastingCalendarClick() }
                    .testTag("prayer_open_fasting_card")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.secondaryContainer,
                        modifier = Modifier.size(40.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Default.NightsStay,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.secondary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "الصيام والسنن والتقويم الهجري",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "الاثنين والخميس، الأيام البيض (13-15)، وتصحيح التاريخ الهجري دون إنترنت",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        // 4.7. Verified Islamic Content Library Shortcut (Phase 5)
        item {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onOpenIslamicLibraryClick() }
                    .testTag("prayer_open_library_card")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.85f),
                        modifier = Modifier.size(40.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.MenuBook,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "المكتبة الإسلامية الموثقة",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "آيات قرآنية، أحاديث صحيحة، آثار الصحابة والتابعين وأقوال العلماء موثقة دون إنترنت",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        item {
            Button(
                onClick = onOpenSettingsClick,
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("open_prayer_settings_button")
            ) {
                Icon(imageVector = Icons.Default.Settings, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("إعدادات المواقيت وطريقة الحساب والتعديلات اليدوية", fontWeight = FontWeight.Bold)
            }
        }

        item { Spacer(modifier = Modifier.height(24.dp)) }
    }
    }
}

@Composable
private fun PrayerTimeEntryCard(
    entry: PrayerEntry,
    notificationConfig: PrayerNotificationConfig?,
    onNotificationIconClick: () -> Unit,
    isGlowing: Boolean,
    glowColor: Color
) {
    val isHighlighted = entry.isCurrentObligatory || entry.isNextObligatory
    val isSunrise = !entry.type.isObligatoryPrayer

    val containerColor = when {
        entry.isCurrentObligatory -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f)
        entry.isNextObligatory -> MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.45f)
        isSunrise -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
        else -> MaterialTheme.colorScheme.surface
    }

    val cardModifier = if (isHighlighted) {
        Modifier
            .fillMaxWidth()
            .spiritualGlowBorder(
                isGlowing = isGlowing,
                glowColor = glowColor,
                baseOutline = MaterialTheme.colorScheme.primary,
                shape = RoundedCornerShape(16.dp)
            )
    } else {
        Modifier.fillMaxWidth()
    }

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = containerColor),
        border = if (!isHighlighted) BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)) else null,
        modifier = cardModifier.testTag("prayer_row_${entry.type.name.lowercase()}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Surface(
                    shape = CircleShape,
                    color = when {
                        isSunrise -> AccentGold.copy(alpha = 0.18f)
                        entry.isCurrentObligatory -> MaterialTheme.colorScheme.primary
                        else -> MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)
                    },
                    modifier = Modifier.size(38.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = if (isSunrise) Icons.Default.WbSunny else Icons.Default.AccessTime,
                            contentDescription = null,
                            tint = when {
                                isSunrise -> AccentGold
                                entry.isCurrentObligatory -> MaterialTheme.colorScheme.onPrimary
                                else -> MaterialTheme.colorScheme.primary
                            },
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = entry.type.titleAr,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        if (entry.isCurrentObligatory) {
                            Spacer(modifier = Modifier.width(8.dp))
                            SmallStatusTag(
                                text = "الوقت الحالي",
                                containerColor = MaterialTheme.colorScheme.primary,
                                contentColor = MaterialTheme.colorScheme.onPrimary
                            )
                        } else if (entry.isNextObligatory) {
                            Spacer(modifier = Modifier.width(8.dp))
                            SmallStatusTag(
                                text = "القادمة",
                                containerColor = MaterialTheme.colorScheme.secondary,
                                contentColor = MaterialTheme.colorScheme.onSecondary
                            )
                        } else if (isSunrise) {
                            Spacer(modifier = Modifier.width(8.dp))
                            SmallStatusTag(
                                text = "ليست صلاة مفروضة",
                                containerColor = AccentGold.copy(alpha = 0.2f),
                                contentColor = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }

                    if (isSunrise) {
                        Text(
                            text = entry.type.subtitleAr,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    } else if (entry.adjustmentMinutes != 0) {
                        val sign = if (entry.adjustmentMinutes > 0) "+" else ""
                        Text(
                            text = "تعديل يدوي: $sign${entry.adjustmentMinutes} دقيقة",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = ArabicPrayerFormatter.formatTime12HourAr(entry.time),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = if (entry.isCurrentObligatory || entry.isNextObligatory) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.onSurface
                    }
                )
                if (notificationConfig != null) {
                    Spacer(modifier = Modifier.width(6.dp))
                    IconButton(
                        onClick = onNotificationIconClick,
                        modifier = Modifier
                            .size(30.dp)
                            .testTag("prayer_row_notif_${entry.type.name.lowercase()}")
                    ) {
                        Icon(
                            imageVector = when {
                                !notificationConfig.enabled -> Icons.Default.NotificationsOff
                                notificationConfig.soundMode == PrayerSoundMode.SILENT -> Icons.AutoMirrored.Filled.VolumeOff
                                else -> Icons.Default.NotificationsActive
                            },
                            contentDescription = "تخصيص إشعار ${entry.type.titleAr}",
                            tint = if (notificationConfig.enabled) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.55f)
                            },
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SmallStatusTag(
    text: String,
    containerColor: Color,
    contentColor: Color
) {
    Surface(
        shape = RoundedCornerShape(8.dp),
        color = containerColor
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            color = contentColor,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
        )
    }
}

@Composable
internal fun CityPickerRow(
    city: EgyptCity,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = if (isSelected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f) else MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            width = if (isSelected) 1.5.dp else 1.dp,
            color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)
        ),
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .testTag("city_item_${city.id}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.LocationOn,
                    contentDescription = null,
                    tint = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text(
                        text = city.cityNameAr,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "محافظة ${city.governorateNameAr}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            if (isSelected) {
                Text(
                    text = "مختارة ✓",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}
