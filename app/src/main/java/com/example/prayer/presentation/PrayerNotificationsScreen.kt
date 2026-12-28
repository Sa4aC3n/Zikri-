package com.example.prayer.presentation

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Alarm
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.NotificationsOff
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.core.notifications.DhikrNotificationSoundCatalog
import com.example.core.notifications.DhikrNotificationTone
import com.example.fasting.notifications.FastingReminderScheduler
import com.example.prayer.domain.PrayerContentPreference
import com.example.prayer.domain.PrayerNotificationConfig
import com.example.prayer.domain.PrayerSoundMode
import com.example.prayer.domain.PrayerType
import com.example.prayer.domain.VerifiedPrayerContentCatalog
import com.example.prayer.notifications.PrayerNotificationScheduler
import com.example.tracker.reminders.TrackerReminderScheduler
import com.example.ui.theme.BadgeSahihBg
import com.example.ui.theme.BadgeSahihGreen

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PrayerNotificationsScreen(
    viewModel: PrayerNotificationsViewModel,
    onBackClick: () -> Unit,
    onOpenCitySettingsClick: () -> Unit,
    onPreviewContentClick: (contentId: String, prayerType: PrayerType) -> Unit,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val expandedPrayers = remember { mutableStateMapOf(PrayerType.FAJR to true) }
    var selectedDhikrTone by remember {
        mutableStateOf(DhikrNotificationSoundCatalog.getSelectedTone(context))
    }

    DisposableEffect(Unit) {
        onDispose { DhikrNotificationSoundCatalog.stopPreview() }
    }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { _ ->
        viewModel.refreshPermissionsAndResync()
    }

    // Automatically detect permission grant/revocation when user returns from system settings
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                viewModel.refreshPermissionsAndResync()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    LaunchedEffect(uiState.statusMessageAr) {
        uiState.statusMessageAr?.let { msg ->
            snackbarHostState.showSnackbar(msg)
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
                                text = "إشعارات الصلوات الخمس 🔔",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "تخصيص مستقل لكل صلاة • يعمل دون إنترنت",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    },
                    navigationIcon = {
                        IconButton(
                            onClick = onBackClick,
                            modifier = Modifier.testTag("prayer_notifications_back")
                        ) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "رجوع")
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.background
                    )
                )
            },
            snackbarHost = { SnackbarHost(snackbarHostState) },
            modifier = modifier.testTag("prayer_notifications_screen")
        ) { paddingValues ->
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .background(MaterialTheme.colorScheme.background)
                    .testTag("prayer_notifications_list"),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // 1. City & Permissions Health Card
                item {
                    PrayerPermissionsStatusCard(
                        citySelected = uiState.prayerSettings.isCitySelected,
                        cityDisplayNameAr = uiState.prayerSettings.displayLocationAr,
                        enabledCount = uiState.enabledPrayersCount,
                        hasNotificationPermission = uiState.hasNotificationPermission,
                        canScheduleExactAlarms = uiState.canScheduleExactAlarms,
                        onOpenCitySettings = onOpenCitySettingsClick,
                        onRequestNotificationPermission = {
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                            }
                        },
                        onOpenExactAlarmSettings = {
                            viewModel.buildExactAlarmSettingsIntent()?.let { intent ->
                                try {
                                    context.startActivity(intent)
                                } catch (_: Exception) {
                                }
                            }
                        }
                    )
                }

                // 1.5. Bundled Dhikr Audio Tone Selector
                item {
                    Card(
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("prayer_dhikr_tone_card")
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "نغمة إشعار الذكر الصوتي المدمجة",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            DhikrNotificationTone.entries.forEach { tone ->
                                val isSelected = selectedDhikrTone == tone
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = if (isSelected) {
                                        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f)
                                    } else {
                                        MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
                                    },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable {
                                            selectedDhikrTone = tone
                                            DhikrNotificationSoundCatalog.setSelectedTone(context, tone)
                                            PrayerNotificationScheduler(context).ensureNotificationChannels(tone)
                                            FastingReminderScheduler(context).ensureNotificationChannel(tone)
                                            TrackerReminderScheduler(context).ensureNotificationChannel(tone)
                                        }
                                        .testTag("prayer_tone_option_${tone.id}")
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 12.dp, vertical = 8.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = tone.titleAr,
                                                style = MaterialTheme.typography.bodyMedium,
                                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                                color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                                            )
                                            Text(
                                                text = tone.subtitleAr,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                        IconButton(
                                            onClick = { DhikrNotificationSoundCatalog.playPreview(context, tone) },
                                            modifier = Modifier.size(34.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                                                contentDescription = "معاينة النغمة",
                                                tint = MaterialTheme.colorScheme.primary,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // 2. Test Prayer Notification CTA
                item {
                    OutlinedButton(
                        onClick = { viewModel.sendTestNotification(PrayerType.FAJR) },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("btn_test_prayer_notification")
                    ) {
                        Icon(
                            imageVector = Icons.Default.NotificationsActive,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("تجربة إشعار صلاة بمحتوى موثق الآن", fontWeight = FontWeight.Bold)
                    }
                }

                // 3. Independent Cards for the 5 Obligatory Prayers (Sunrise excluded)
                items(uiState.configs, key = { it.prayerType.name }) { config ->
                    val expanded = expandedPrayers[config.prayerType] ?: false
                    PrayerNotificationConfigCard(
                        config = config,
                        isExpanded = expanded,
                        onToggleExpand = { expandedPrayers[config.prayerType] = !expanded },
                        onToggleEnabled = { viewModel.setPrayerEnabled(config.prayerType, it) },
                        onToggleNotifyAtTime = { viewModel.setNotifyAtTime(config.prayerType, it) },
                        onSelectPreMinutes = { viewModel.setPreReminderMinutes(config.prayerType, it) },
                        onSelectSoundMode = { viewModel.setSoundMode(config.prayerType, it) },
                        onToggleVibrate = { viewModel.setVibrate(config.prayerType, it) },
                        onSelectContentPref = { viewModel.setContentPreference(config.prayerType, it) },
                        onPreviewVerifiedContent = {
                            val sample = VerifiedPrayerContentCatalog.selectNextVerifiedContent(
                                prayerType = config.prayerType,
                                preference = if (config.contentPreference == PrayerContentPreference.NONE) {
                                    PrayerContentPreference.AUTO_ROTATE
                                } else {
                                    config.contentPreference
                                },
                                recentContentIds = emptyList()
                            )
                            if (sample != null) {
                                onPreviewContentClick(sample.id, config.prayerType)
                            }
                        }
                    )
                }

                // 4. Honest System & Battery Reliability Notice
                item {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("prayer_notifications_reliability_card")
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Icon(
                                imageVector = Icons.Default.Info,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "تُجدول الإشعارات محليًا دون إنترنت وتُعاد جدولتها تلقائيًا عند إعادة تشغيل الجهاز أو تغير التاريخ والتوقيت الصيفي. يحترم التطبيق وضع عدم الإزعاج، ولا يمكن لأي تطبيق إرسال إشعارات أثناء إيقاف تشغيل الهاتف تمامًا.",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                lineHeight = 18.sp
                            )
                        }
                    }
                }

                item { Spacer(modifier = Modifier.height(72.dp)) }
            }
        }
    }
}

@Composable
private fun PrayerPermissionsStatusCard(
    citySelected: Boolean,
    cityDisplayNameAr: String,
    enabledCount: Int,
    hasNotificationPermission: Boolean,
    canScheduleExactAlarms: Boolean,
    onOpenCitySettings: () -> Unit,
    onRequestNotificationPermission: () -> Unit,
    onOpenExactAlarmSettings: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (citySelected) "المدينة: $cityDisplayNameAr" else "لم يتم تحديد المدينة بعد",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "الصلوات المفعّلة: $enabledCount من 5 صلوات",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                if (!citySelected) {
                    Button(onClick = onOpenCitySettings, shape = RoundedCornerShape(10.dp)) {
                        Text("اختيار المدينة", fontSize = 12.sp)
                    }
                }
            }

            if (!hasNotificationPermission) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.6f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                            Icon(
                                Icons.Default.NotificationsOff,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.error,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "إذن الإشعارات غير ممنوح؛ لن تصلك تنبيهات الصلاة حتى تسمح به.",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onErrorContainer
                            )
                        }
                        TextButton(onClick = onRequestNotificationPermission) {
                            Text("السماح", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            // Exact Alarm Transparency (Android 12+)
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = if (canScheduleExactAlarms) BadgeSahihBg else MaterialTheme.colorScheme.surfaceVariant,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("exact_alarm_status_banner")
            ) {
                Row(
                    modifier = Modifier.padding(10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        Icon(
                            imageVector = Icons.Default.Alarm,
                            contentDescription = null,
                            tint = if (canScheduleExactAlarms) BadgeSahihGreen else MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (canScheduleExactAlarms) {
                                "المنبهات الدقيقة مفعّلة: تصل إشعارات الصلاة في وقتها الدقيق."
                            } else {
                                "المنبهات الدقيقة غير مفعّلة: يستخدم التطبيق بديلًا غير دقيق قد يتأخر بضع دقائق حفاظًا على البطارية."
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = if (canScheduleExactAlarms) BadgeSahihGreen else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    if (!canScheduleExactAlarms && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                        TextButton(
                            onClick = onOpenExactAlarmSettings,
                            modifier = Modifier.testTag("btn_grant_exact_alarm")
                        ) {
                            Text("تفعيل", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun PrayerNotificationConfigCard(
    config: PrayerNotificationConfig,
    isExpanded: Boolean,
    onToggleExpand: () -> Unit,
    onToggleEnabled: (Boolean) -> Unit,
    onToggleNotifyAtTime: (Boolean) -> Unit,
    onSelectPreMinutes: (Int) -> Unit,
    onSelectSoundMode: (PrayerSoundMode) -> Unit,
    onToggleVibrate: (Boolean) -> Unit,
    onSelectContentPref: (PrayerContentPreference) -> Unit,
    onPreviewVerifiedContent: () -> Unit
) {
    val summaryText = when {
        !config.enabled -> "الإشعار متوقف"
        else -> buildString {
            if (config.notifyAtTime) append("عند الوقت")
            if (config.preReminderMinutes > 0) {
                if (isNotEmpty()) append(" • ")
                append("قبل ${config.preReminderMinutes} د")
            }
            if (isEmpty()) append("لم يتم تفعيل توقيت")
            append(" • ${config.soundMode.titleAr}")
        }
    }

    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(
            width = 1.dp,
            color = if (config.enabled) MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)
            else MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)
        ),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("prayer_notif_card_${config.prayerType.name}")
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onToggleExpand() },
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = if (config.enabled) MaterialTheme.colorScheme.primaryContainer
                        else MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier.size(36.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = when {
                                    !config.enabled -> Icons.Default.NotificationsOff
                                    config.soundMode == PrayerSoundMode.SILENT -> Icons.AutoMirrored.Filled.VolumeOff
                                    else -> Icons.AutoMirrored.Filled.VolumeUp
                                },
                                contentDescription = null,
                                tint = if (config.enabled) MaterialTheme.colorScheme.primary
                                else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = config.prayerType.subtitleAr,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = summaryText,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Switch(
                        checked = config.enabled,
                        onCheckedChange = onToggleEnabled,
                        modifier = Modifier.testTag("prayer_notif_switch_${config.prayerType.name}")
                    )
                    Icon(
                        imageVector = if (isExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                        contentDescription = if (isExpanded) "طي" else "تخصيص",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            AnimatedVisibility(visible = isExpanded && config.enabled) {
                Column(
                    modifier = Modifier.padding(top = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.16f))

                    // Notify at prayer time
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("إشعار عند دخول وقت الصلاة", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                        Switch(
                            checked = config.notifyAtTime,
                            onCheckedChange = onToggleNotifyAtTime,
                            modifier = Modifier.testTag("prayer_at_time_switch_${config.prayerType.name}")
                        )
                    }

                    // Pre-prayer reminder chips (OFF by default)
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = "تذكير قبل الصلاة (اختياري)",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold
                        )
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            PrayerNotificationConfig.PRE_REMINDER_OPTIONS_MINUTES.forEach { mins ->
                                FilterChip(
                                    selected = config.preReminderMinutes == mins,
                                    onClick = { onSelectPreMinutes(mins) },
                                    label = { Text(if (mins == 0) "إيقاف" else "قبل $mins د", fontSize = 11.sp) },
                                    modifier = Modifier.testTag("prayer_pre_${config.prayerType.name}_$mins")
                                )
                            }
                        }
                    }

                    // Sound mode chips
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = "الصوت والنمط",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold
                        )
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            PrayerSoundMode.entries.forEach { mode ->
                                FilterChip(
                                    selected = config.soundMode == mode,
                                    onClick = { onSelectSoundMode(mode) },
                                    label = { Text(mode.titleAr, fontSize = 11.sp) },
                                    modifier = Modifier.testTag("prayer_sound_${config.prayerType.name}_${mode.id}")
                                )
                            }
                        }
                    }

                    // Vibration switch (disabled when Silent)
                    if (config.soundMode != PrayerSoundMode.SILENT) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("الاهتزاز مع الإشعار", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                            Switch(
                                checked = config.vibrate,
                                onCheckedChange = onToggleVibrate
                            )
                        }
                    }

                    // Verified faith content preference
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = "المحتوى الإيماني الموثق في الإشعار",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold
                        )
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            PrayerContentPreference.entries.forEach { pref ->
                                FilterChip(
                                    selected = config.contentPreference == pref,
                                    onClick = { onSelectContentPref(pref) },
                                    label = { Text(pref.titleAr, fontSize = 11.sp) }
                                )
                            }
                        }
                    }

                    TextButton(
                        onClick = onPreviewVerifiedContent,
                        modifier = Modifier.testTag("preview_content_${config.prayerType.name}")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.MenuBook,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("معاينة النص الموثق والتخريج لهذه الصلاة", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}
