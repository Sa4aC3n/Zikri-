package com.example.presentation.settings

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.BrightnessAuto
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.FormatSize
import androidx.compose.material.icons.filled.Gavel
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.NightsStay
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.PrivacyTip
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.SystemUpdate
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.Vibration
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.BuildConfig
import com.example.R
import com.example.core.notifications.DhikrNotificationSoundCatalog
import com.example.core.notifications.DhikrNotificationTone
import com.example.core.notifications.SmartNotificationSoundEngine
import com.example.core.notifications.SoundSelectionMode
import com.example.fasting.notifications.FastingReminderScheduler
import com.example.prayer.notifications.PrayerNotificationScheduler
import com.example.tracker.reminders.TrackerReminderScheduler
import com.example.ui.designsystem.ZikriAdaptiveContainer
import com.example.ui.designsystem.rememberZikriLayoutMetrics
import com.example.ui.theme.AccentGold
import com.example.ui.theme.EmeraldPrimaryLight
import com.example.ui.theme.GoldPrimaryLight
import com.example.ui.theme.IslamicArabesqueWatermark
import com.example.ui.theme.LocalGlowColor
import com.example.ui.theme.LocalGlowingEnabled
import com.example.ui.theme.RosePrimaryLight
import com.example.ui.theme.SapphirePrimaryLight
import com.example.ui.theme.TurquoisePrimaryLight
import com.example.ui.theme.spiritualGlowBorder

data class PaletteOption(
    val id: String,
    val title: String,
    val subtitle: String,
    val primaryColor: Color,
    val glowColor: Color
)

val spiritualPalettes = listOf(
    PaletteOption("EMERALD", "الزمرد", "أخضر نبوي وهدوء نعناعي", EmeraldPrimaryLight, Color(0xFF10B981)),
    PaletteOption("GOLD", "الذهب", "عنبري ملكي بنور الكعبة", GoldPrimaryLight, Color(0xFFF59E0B)),
    PaletteOption("SAPPHIRE", "الياقوت", "سماوي عميق وسكينة زرقاء", SapphirePrimaryLight, Color(0xFF3B82F6)),
    PaletteOption("ROSE", "الورد", "عنابي مخملي وراحة نفسية", RosePrimaryLight, Color(0xFFF43F5E)),
    PaletteOption("TURQUOISE", "الفيروز", "تركواز مشرق وطراز قصر الحمراء", TurquoisePrimaryLight, Color(0xFF06B6D4))
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    viewModel: SettingsViewModel,
    onOpenPolicyClick: () -> Unit,
    onOpenPrayerSettingsClick: () -> Unit = {},
    onOpenPrayerNotificationsClick: () -> Unit = {},
    onOpenSunnahRemindersClick: () -> Unit = {},
    onOpenFastingCalendarClick: () -> Unit = {},
    onOpenIslamicLibraryClick: () -> Unit = {},
    onOpenTrackerManageClick: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val themeMode by viewModel.themeMode.collectAsStateWithLifecycle()
    val themePalette by viewModel.themePalette.collectAsStateWithLifecycle()
    val isGlowingEnabled by viewModel.isGlowingEnabled.collectAsStateWithLifecycle()
    val fontSizeScale by viewModel.fontSizeScale.collectAsStateWithLifecycle()
    val isVibrationEnabled by viewModel.isVibrationEnabled.collectAsStateWithLifecycle()
    val isNotificationSoundEnabled by viewModel.isNotificationSoundEnabled.collectAsStateWithLifecycle()
    val soundModeId by viewModel.notificationSoundMode.collectAsStateWithLifecycle()
    val soundMode = remember(soundModeId) { SoundSelectionMode.fromId(soundModeId) }
    val avoidImmediateToneRepeat by viewModel.avoidImmediateToneRepeat.collectAsStateWithLifecycle()
    val selectedToneId by viewModel.notificationTone.collectAsStateWithLifecycle()
    val selectedTone = remember(selectedToneId) { DhikrNotificationTone.fromId(selectedToneId) }

    val currentGlowColor = LocalGlowColor.current
    val context = LocalContext.current
    val layoutMetrics = rememberZikriLayoutMetrics()
    var lastTestedToneTitle by remember {
        mutableStateOf(SmartNotificationSoundEngine.getSettings(context).lastUsedTone?.titleAr)
    }

    DisposableEffect(Unit) {
        onDispose { DhikrNotificationSoundCatalog.stopPreview() }
    }

    // Dialog states for user requested popups
    var showAboutDialog by remember { mutableStateOf(false) }
    var showUpdateDialog by remember { mutableStateOf(false) }
    var showTermsDialog by remember { mutableStateOf(false) }
    var showPrivacyDialog by remember { mutableStateOf(false) }

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = {
                        Text(
                            text = "الإعدادات والتخصيص ⚙️",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.background
                    )
                )
            },
            modifier = modifier.testTag("settings_screen")
        ) { paddingValues ->
            ZikriAdaptiveContainer(
                metrics = layoutMetrics,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .background(MaterialTheme.colorScheme.background)
            ) {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(MaterialTheme.colorScheme.background)
                        .testTag("settings_list"),
                    contentPadding = PaddingValues(horizontal = layoutMetrics.horizontalPadding, vertical = 12.dp)
                ) {
                // 1. Spiritual Themes & Glowing Aura (Compact, easy-to-pick layout)
                item {
                    SettingsSectionTitle(title = "المظهر والألوان الروحانية 🎨")
                    Card(
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .spiritualGlowBorder(
                                isGlowing = isGlowingEnabled,
                                glowColor = currentGlowColor,
                                baseOutline = MaterialTheme.colorScheme.outline
                            )
                    ) {
                        Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Palette,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = "سمات الألوان",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold
                                )
                            }

                            Spacer(modifier = Modifier.height(8.dp))

                            // Compact 5-in-one-row palette selector (no wide scrolling)
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("settings_palette_row"),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                spiritualPalettes.forEach { palette ->
                                    val isSelected = themePalette.equals(palette.id, ignoreCase = true)
                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = if (isSelected) {
                                            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.85f)
                                        } else {
                                            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
                                        },
                                        border = BorderStroke(
                                            width = if (isSelected) 1.8.dp else 1.dp,
                                            color = if (isSelected) palette.primaryColor else MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)
                                        ),
                                        modifier = Modifier
                                            .weight(1f)
                                            .clickable { viewModel.setThemePalette(palette.id) }
                                            .testTag("settings_palette_${palette.id}")
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(vertical = 8.dp, horizontal = 2.dp),
                                            horizontalAlignment = Alignment.CenterHorizontally
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(26.dp)
                                                    .clip(CircleShape)
                                                    .background(palette.primaryColor),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                if (isSelected) {
                                                    Icon(
                                                        imageVector = Icons.Default.Check,
                                                        contentDescription = null,
                                                        tint = Color.White,
                                                        modifier = Modifier.size(15.dp)
                                                    )
                                                }
                                            }
                                            Spacer(modifier = Modifier.height(4.dp))
                                            Text(
                                                text = palette.title,
                                                style = MaterialTheme.typography.labelSmall,
                                                fontSize = 10.sp,
                                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                                textAlign = TextAlign.Center,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                                color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                                            )
                                        }
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(10.dp))
                            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.14f))
                            Spacer(modifier = Modifier.height(8.dp))

                            // Glowing Aura Mode Switch (compact)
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
                                        imageVector = Icons.Default.AutoAwesome,
                                        contentDescription = null,
                                        tint = currentGlowColor,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Column {
                                        Text(
                                            text = "التوهج الروحاني ✨",
                                            fontWeight = FontWeight.Bold,
                                            style = MaterialTheme.typography.bodyMedium
                                        )
                                        Text(
                                            text = "هالات نورانية ناعمة حول البطاقات",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                                Switch(
                                    checked = isGlowingEnabled,
                                    onCheckedChange = viewModel::setGlowingEnabled
                                )
                            }

                            Spacer(modifier = Modifier.height(8.dp))
                            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.14f))
                            Spacer(modifier = Modifier.height(10.dp))

                            // Day / Night Theme Mode: 3 small compact squares side-by-side
                            Text(
                                text = "نمط الإضاءة",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Spacer(modifier = Modifier.height(8.dp))

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("settings_theme_mode_row"),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                ThemeModeTile(
                                    title = "تلقائي",
                                    icon = Icons.Default.BrightnessAuto,
                                    selected = themeMode == "SYSTEM",
                                    onClick = { viewModel.setThemeMode("SYSTEM") },
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("settings_theme_mode_SYSTEM")
                                )
                                ThemeModeTile(
                                    title = "فاتح",
                                    icon = Icons.Default.WbSunny,
                                    selected = themeMode == "LIGHT",
                                    onClick = { viewModel.setThemeMode("LIGHT") },
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("settings_theme_mode_LIGHT")
                                )
                                ThemeModeTile(
                                    title = "داكن",
                                    icon = Icons.Default.NightsStay,
                                    selected = themeMode == "DARK",
                                    onClick = { viewModel.setThemeMode("DARK") },
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("settings_theme_mode_DARK")
                                )
                            }
                        }
                    }
                }

                item { Spacer(modifier = Modifier.height(12.dp)) }

                // 2. Reading & Text Settings
                item {
                    SettingsSectionTitle(title = "العرض وتخصيص القراءة 📖")
                    Card(
                        shape = RoundedCornerShape(22.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .spiritualGlowBorder(
                                isGlowing = isGlowingEnabled,
                                glowColor = currentGlowColor,
                                baseOutline = MaterialTheme.colorScheme.outline
                            )
                    ) {
                        Column(modifier = Modifier.padding(18.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Default.FormatSize,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Text(
                                        text = "حجم خط الأذكار",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                Text(
                                    text = when {
                                        fontSizeScale <= 1.0f -> "عادي"
                                        fontSizeScale <= 1.2f -> "كبير"
                                        else -> "كبير جدًا"
                                    },
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.Bold
                                )
                            }

                            Spacer(modifier = Modifier.height(10.dp))

                            Slider(
                                value = fontSizeScale,
                                onValueChange = viewModel::setFontSizeScale,
                                valueRange = 0.9f..1.4f,
                                steps = 2
                            )

                            // Arabic text preview with Islamic arabesque background
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(
                                        brush = Brush.horizontalGradient(
                                            colors = listOf(
                                                MaterialTheme.colorScheme.primary.copy(alpha = 0.08f),
                                                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)
                                            )
                                        ),
                                        shape = RoundedCornerShape(16.dp)
                                    )
                                    .padding(18.dp)
                            ) {
                                IslamicArabesqueWatermark(
                                    modifier = Modifier
                                        .size(70.dp)
                                        .align(Alignment.CenterEnd),
                                    color = MaterialTheme.colorScheme.primary,
                                    alpha = 0.12f
                                )
                                Text(
                                    text = "«سُبْحَانَ اللَّهِ وَبِحَمْدِهِ»",
                                    fontSize = (22 * fontSizeScale).sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.align(Alignment.CenterStart)
                                )
                            }
                        }
                    }
                }

                item { Spacer(modifier = Modifier.height(18.dp)) }

                // 3.0 Haptic Feedback Card (compact separate card)
                item {
                    Card(
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .spiritualGlowBorder(
                                isGlowing = isGlowingEnabled,
                                glowColor = currentGlowColor,
                                baseOutline = MaterialTheme.colorScheme.outline
                            )
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Vibration,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Column {
                                    Text(text = "الاهتزاز التفاعلي اللمسي 📳", fontWeight = FontWeight.Bold)
                                    Text(
                                        text = "نبضة لمسية مريحة مع كل تسبيحة وإتمام الورد",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            Switch(
                                checked = isVibrationEnabled,
                                onCheckedChange = viewModel::setVibrationEnabled
                            )
                        }
                    }
                }

                item { Spacer(modifier = Modifier.height(14.dp)) }

                // 3. Dedicated Smart Notification Sounds Section
                item {
                    SettingsSectionTitle(title = "إعدادات أصوات الإشعارات 🔊")
                    Card(
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .spiritualGlowBorder(
                                isGlowing = isGlowingEnabled,
                                glowColor = currentGlowColor,
                                baseOutline = MaterialTheme.colorScheme.outline
                            )
                            .testTag("settings_sound_section_card")
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            // 3.1 Enable / Disable Notification Sounds Master Toggle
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
                                        imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Column {
                                        Text(
                                            text = "أصوات الإشعارات (${DhikrNotificationTone.entries.size} نغمة مدمجة)",
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = "يحترم الصامت وعدم الإزعاج ويعمل دون إنترنت",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                                Switch(
                                    checked = isNotificationSoundEnabled,
                                    onCheckedChange = viewModel::setNotificationSoundEnabled,
                                    modifier = Modifier.testTag("settings_sound_enabled_switch")
                                )
                            }

                            if (isNotificationSoundEnabled) {
                                Spacer(modifier = Modifier.height(10.dp))

                                // 3.2 Selection Mode: Smart Random vs Fixed Tone
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    ThemeModeTile(
                                        title = "عشوائي ذكي",
                                        icon = Icons.Default.Shuffle,
                                        selected = soundMode == SoundSelectionMode.SMART_RANDOM,
                                        onClick = { viewModel.setNotificationSoundMode(SoundSelectionMode.SMART_RANDOM) },
                                        modifier = Modifier
                                            .weight(1f)
                                            .testTag("settings_sound_mode_SMART_RANDOM")
                                    )
                                    ThemeModeTile(
                                        title = "نغمة ثابتة",
                                        icon = Icons.Default.MusicNote,
                                        selected = soundMode == SoundSelectionMode.FIXED,
                                        onClick = { viewModel.setNotificationSoundMode(SoundSelectionMode.FIXED) },
                                        modifier = Modifier
                                            .weight(1f)
                                            .testTag("settings_sound_mode_FIXED")
                                    )
                                }

                                // 3.3 Avoid immediate repeat toggle (in Smart Random mode)
                                if (soundMode == SoundSelectionMode.SMART_RANDOM) {
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = "عدم تكرار النغمة السابقة",
                                                style = MaterialTheme.typography.bodyMedium,
                                                fontWeight = FontWeight.Bold
                                            )
                                            Text(
                                                text = "توزيع متوازن (Shuffle Bag) يمنع التكرار المباشر",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                        Switch(
                                            checked = avoidImmediateToneRepeat,
                                            onCheckedChange = viewModel::setAvoidImmediateToneRepeat,
                                            modifier = Modifier.testTag("settings_avoid_repeat_switch")
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(8.dp))

                                // 3.4 Test Next Sound & Reset Defaults Action Row
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Button(
                                        onClick = {
                                            val nextTone = SmartNotificationSoundEngine.selectNextTone(context)
                                            lastTestedToneTitle = nextTone.titleAr
                                            PrayerNotificationScheduler(context).ensureNotificationChannels(nextTone)
                                            FastingReminderScheduler(context).ensureNotificationChannel(nextTone)
                                            TrackerReminderScheduler(context).ensureNotificationChannel(nextTone)
                                            DhikrNotificationSoundCatalog.playPreview(context, nextTone)
                                        },
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier
                                            .weight(1.3f)
                                            .testTag("settings_test_smart_sound_button")
                                    ) {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                                            contentDescription = null,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = if (soundMode == SoundSelectionMode.SMART_RANDOM) "تجربة الصوت الذكي" else "تجربة الصوت",
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.Bold,
                                            maxLines = 1
                                        )
                                    }
                                    OutlinedButton(
                                        onClick = {
                                            viewModel.resetNotificationSoundDefaults()
                                            lastTestedToneTitle = null
                                            DhikrNotificationSoundCatalog.stopPreview()
                                        },
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier
                                            .weight(0.9f)
                                            .testTag("settings_reset_sound_defaults_button")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Refresh,
                                            contentDescription = null,
                                            modifier = Modifier.size(15.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = "افتراضي",
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.Bold,
                                            maxLines = 1
                                        )
                                    }
                                }

                                if (!lastTestedToneTitle.isNullOrBlank()) {
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(
                                        text = "آخر نغمة مُختارة: $lastTestedToneTitle",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.SemiBold,
                                        color = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.testTag("settings_last_tested_tone_label")
                                    )
                                }
                            }
                        }
                    }
                }

                // 3.6 Lazy-loaded Bundled 12-Tone Library (8 Dhikr Voices + 4 Calm Chimes)
                if (isNotificationSoundEnabled) {
                    item {
                        Spacer(modifier = Modifier.height(10.dp))
                        SettingsSectionTitle(title = "مكتبة النغمات المدمجة (${DhikrNotificationTone.entries.size} نغمة محلية) 🎵")
                    }
                    items(
                        count = DhikrNotificationTone.entries.size,
                        key = { idx -> "tone_row_${DhikrNotificationTone.entries[idx].id}" }
                    ) { idx ->
                        val tone = DhikrNotificationTone.entries[idx]
                        val isSelected = selectedTone == tone && soundMode == SoundSelectionMode.FIXED
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = if (isSelected) {
                                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
                            } else {
                                MaterialTheme.colorScheme.surface
                            },
                            border = BorderStroke(
                                width = if (isSelected) 1.5.dp else 1.dp,
                                color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 3.dp)
                                .clickable {
                                    viewModel.setNotificationSoundMode(SoundSelectionMode.FIXED)
                                    viewModel.setNotificationTone(tone)
                                    PrayerNotificationScheduler(context).ensureNotificationChannels(tone)
                                    FastingReminderScheduler(context).ensureNotificationChannel(tone)
                                    TrackerReminderScheduler(context).ensureNotificationChannel(tone)
                                }
                                .testTag("settings_tone_${tone.id}")
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    RadioButton(
                                        selected = isSelected,
                                        onClick = {
                                            viewModel.setNotificationSoundMode(SoundSelectionMode.FIXED)
                                            viewModel.setNotificationTone(tone)
                                            PrayerNotificationScheduler(context).ensureNotificationChannels(tone)
                                            FastingReminderScheduler(context).ensureNotificationChannel(tone)
                                            TrackerReminderScheduler(context).ensureNotificationChannel(tone)
                                        }
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Column {
                                        Text(
                                            text = tone.titleAr,
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = "${tone.category.titleAr} • ${tone.subtitleAr}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                                IconButton(
                                    onClick = {
                                        lastTestedToneTitle = tone.titleAr
                                        DhikrNotificationSoundCatalog.playPreview(context, tone)
                                    },
                                    modifier = Modifier.testTag("settings_tone_play_${tone.id}")
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                                        contentDescription = "معاينة نغمة ${tone.titleAr}",
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                        }
                    }
                }

                item { Spacer(modifier = Modifier.height(18.dp)) }

                // 3.5. Prayer Times & City Quick Settings
                item {
                    SettingsSectionTitle(title = "الصلاة والصيام 🕌")
                    Card(
                        shape = RoundedCornerShape(22.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .spiritualGlowBorder(
                                isGlowing = isGlowingEnabled,
                                glowColor = currentGlowColor,
                                baseOutline = MaterialTheme.colorScheme.outline
                            )
                            .testTag("settings_prayer_card")
                    ) {
                        Column(modifier = Modifier.padding(18.dp)) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onOpenPrayerSettingsClick() },
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Default.AccessTime,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column {
                                        Text(text = "إعدادات مواقيت الصلاة والمدينة", fontWeight = FontWeight.Bold)
                                        Text(
                                            text = "المحافظة، طريقة الحساب المصرية، المذهب، وضبط الدقائق",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                                Icon(
                                    imageVector = Icons.Default.ChevronLeft,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }

                            HorizontalDivider(
                                modifier = Modifier.padding(vertical = 12.dp),
                                color = MaterialTheme.colorScheme.outline.copy(alpha = 0.14f)
                            )

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onOpenPrayerNotificationsClick() }
                                    .testTag("settings_prayer_notifications_row"),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.NotificationsActive,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column {
                                        Text(text = "إشعارات الصلوات الخمس", fontWeight = FontWeight.Bold)
                                        Text(
                                            text = "تخصيص كل صلاة، التذكير المسبق، الصوت، الصامت، وتجربة الإشعار",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                                Icon(
                                    imageVector = Icons.Default.ChevronLeft,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }

                            HorizontalDivider(
                                modifier = Modifier.padding(vertical = 12.dp),
                                color = MaterialTheme.colorScheme.outline.copy(alpha = 0.14f)
                            )

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onOpenSunnahRemindersClick() }
                                    .testTag("settings_sunnah_reminders_row"),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.AutoAwesome,
                                        contentDescription = null,
                                        tint = AccentGold
                                    )
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column {
                                        Text(text = "الضحى وقيام الليل والسنن الرواتب", fontWeight = FontWeight.Bold)
                                        Text(
                                            text = "نافذة الضحى والثلث الأخير وتذكيرات النوافل المخصصة يدويًا",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                                Icon(
                                    imageVector = Icons.Default.ChevronLeft,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }

                            HorizontalDivider(
                                modifier = Modifier.padding(vertical = 12.dp),
                                color = MaterialTheme.colorScheme.outline.copy(alpha = 0.14f)
                            )

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onOpenFastingCalendarClick() }
                                    .testTag("settings_fasting_calendar_row"),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.NightsStay,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.secondary
                                    )
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column {
                                        Text(text = "الصيام والسنن والتقويم الهجري", fontWeight = FontWeight.Bold)
                                        Text(
                                            text = "الاثنين والخميس، الأيام البيض، وتصحيح التاريخ الهجري",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                                Icon(
                                    imageVector = Icons.Default.ChevronLeft,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }

                            HorizontalDivider(
                                modifier = Modifier.padding(vertical = 12.dp),
                                color = MaterialTheme.colorScheme.outline.copy(alpha = 0.14f)
                            )

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onOpenIslamicLibraryClick() }
                                    .testTag("settings_islamic_library_row"),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.MenuBook,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column {
                                        Text(text = "المكتبة الإسلامية الموثقة", fontWeight = FontWeight.Bold)
                                        Text(
                                            text = "آيات قرآنية، أحاديث صحيحة، آثار الصحابة والتابعين وأقوال العلماء",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                                Icon(
                                    imageVector = Icons.Default.ChevronLeft,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }

                            HorizontalDivider(
                                modifier = Modifier.padding(vertical = 12.dp),
                                color = MaterialTheme.colorScheme.outline.copy(alpha = 0.14f)
                            )

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onOpenTrackerManageClick() }
                                    .testTag("settings_tracker_manage_row"),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Check,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column {
                                        Text(text = "تخصيص محاسبتي اليومية وتذكيراتها", fontWeight = FontWeight.Bold)
                                        Text(
                                            text = "إدارة المهام والأقسام، العملة، التصحيح الهجري، والتذكيرات الاختيارية",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                                Icon(
                                    imageVector = Icons.Default.ChevronLeft,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }

                item { Spacer(modifier = Modifier.height(18.dp)) }

                // 4. Two small cards side-by-side: "عن التطبيق" & "تحديث التطبيق"
                item {
                    SettingsSectionTitle(title = "معلومات وتحديث التطبيق ℹ️")
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // Card 1: عن التطبيق (About App)
                        Card(
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                            modifier = Modifier
                                .weight(1f)
                                .clickable { showAboutDialog = true }
                                .spiritualGlowBorder(
                                    isGlowing = isGlowingEnabled,
                                    glowColor = currentGlowColor,
                                    baseOutline = MaterialTheme.colorScheme.outline,
                                    shape = RoundedCornerShape(18.dp)
                                )
                                .testTag("settings_about_app_card")
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Surface(
                                    shape = CircleShape,
                                    color = MaterialTheme.colorScheme.primaryContainer,
                                    modifier = Modifier.size(42.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = Icons.Default.Info,
                                            contentDescription = "عن التطبيق",
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(22.dp)
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.height(10.dp))
                                Text(
                                    text = "عن التطبيق",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = "المميزات والأهداف 🌿",
                                    style = MaterialTheme.typography.bodySmall,
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        // Card 2: تحديث التطبيق (Shows Version Popup Dialog with Play Store option)
                        Card(
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                            modifier = Modifier
                                .weight(1f)
                                .clickable { showUpdateDialog = true }
                                .spiritualGlowBorder(
                                    isGlowing = isGlowingEnabled,
                                    glowColor = currentGlowColor,
                                    baseOutline = MaterialTheme.colorScheme.outline,
                                    shape = RoundedCornerShape(18.dp)
                                )
                                .testTag("settings_update_app_card")
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Surface(
                                    shape = CircleShape,
                                    color = MaterialTheme.colorScheme.secondaryContainer,
                                    modifier = Modifier.size(42.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = Icons.Default.SystemUpdate,
                                            contentDescription = "تحديث التطبيق",
                                            tint = MaterialTheme.colorScheme.secondary,
                                            modifier = Modifier.size(22.dp)
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.height(10.dp))
                                Text(
                                    text = "تحديث التطبيق",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = "جلب آخر إصدار 🚀",
                                    style = MaterialTheme.typography.bodySmall,
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }

                item { Spacer(modifier = Modifier.height(18.dp)) }

                // 5. Container Card containing 2 sub-cards: "مشاركة التطبيق" & "تقييم التطبيق"
                item {
                    SettingsSectionTitle(title = "المشاركة والتقييم 🤲")
                    Card(
                        shape = RoundedCornerShape(22.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .spiritualGlowBorder(
                                isGlowing = isGlowingEnabled,
                                glowColor = currentGlowColor,
                                baseOutline = MaterialTheme.colorScheme.outline
                            )
                            .testTag("settings_share_rate_container")
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                // Sub-card 1: مشاركة التطبيق
                                Surface(
                                    shape = RoundedCornerShape(16.dp),
                                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)),
                                    modifier = Modifier
                                        .weight(1f)
                                        .clickable { shareApp(context) }
                                        .testTag("settings_share_app_card")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(12.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Surface(
                                            shape = CircleShape,
                                            color = MaterialTheme.colorScheme.primary.copy(alpha = 0.15f),
                                            modifier = Modifier.size(38.dp)
                                        ) {
                                            Box(contentAlignment = Alignment.Center) {
                                                Icon(
                                                    imageVector = Icons.Default.Share,
                                                    contentDescription = null,
                                                    tint = MaterialTheme.colorScheme.primary,
                                                    modifier = Modifier.size(18.dp)
                                                )
                                            }
                                        }
                                        Spacer(modifier = Modifier.width(10.dp))
                                        Column {
                                            Text(
                                                text = "مشاركة التطبيق",
                                                style = MaterialTheme.typography.bodyMedium,
                                                fontWeight = FontWeight.Bold
                                            )
                                            Text(
                                                text = "انشر تؤجر 🌿",
                                                style = MaterialTheme.typography.bodySmall,
                                                fontSize = 11.sp,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                }

                                // Sub-card 2: تقييم التطبيق
                                Surface(
                                    shape = RoundedCornerShape(16.dp),
                                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)),
                                    modifier = Modifier
                                        .weight(1f)
                                        .clickable { openGooglePlay(context) }
                                        .testTag("settings_rate_app_card")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(12.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Surface(
                                            shape = CircleShape,
                                            color = AccentGold.copy(alpha = 0.15f),
                                            modifier = Modifier.size(38.dp)
                                        ) {
                                            Box(contentAlignment = Alignment.Center) {
                                                Icon(
                                                    imageVector = Icons.Default.Star,
                                                    contentDescription = null,
                                                    tint = AccentGold,
                                                    modifier = Modifier.size(20.dp)
                                                )
                                            }
                                        }
                                        Spacer(modifier = Modifier.width(10.dp))
                                        Column {
                                            Text(
                                                text = "تقييم التطبيق",
                                                style = MaterialTheme.typography.bodyMedium,
                                                fontWeight = FontWeight.Bold
                                            )
                                            Text(
                                                text = "في متجر جوجل ⭐",
                                                style = MaterialTheme.typography.bodySmall,
                                                fontSize = 11.sp,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                item { Spacer(modifier = Modifier.height(18.dp)) }

                // 6. Methodology & Verification
                item {
                    SettingsSectionTitle(title = "الأمانة العلمية والتوثيق 📜")
                    Card(
                        shape = RoundedCornerShape(22.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .spiritualGlowBorder(
                                isGlowing = isGlowingEnabled,
                                glowColor = currentGlowColor,
                                baseOutline = MaterialTheme.colorScheme.outline
                            )
                    ) {
                        Column(modifier = Modifier.padding(18.dp)) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onOpenPolicyClick() },
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Default.Security,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.secondary
                                    )
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column {
                                        Text(text = "منهجية التوثيق والمصادر المعتمدة", fontWeight = FontWeight.Bold)
                                        Text(
                                            text = "معايير صحة الأحاديث والمصادر والدرر السنية",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                                Icon(
                                    imageVector = Icons.Default.ChevronLeft,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }

                item { Spacer(modifier = Modifier.height(18.dp)) }

                // 7. Legal: "شروط الاستخدام" & "سياسة الخصوصية" at the bottom of settings tab
                item {
                    SettingsSectionTitle(title = "الشروط والسياسات ⚖️")
                    Card(
                        shape = RoundedCornerShape(22.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .spiritualGlowBorder(
                                isGlowing = isGlowingEnabled,
                                glowColor = currentGlowColor,
                                baseOutline = MaterialTheme.colorScheme.outline
                            )
                    ) {
                        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)) {
                            // Row 1: شروط الاستخدام
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { showTermsDialog = true }
                                    .padding(vertical = 12.dp)
                                    .testTag("settings_terms_row"),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Default.Gavel,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(22.dp)
                                    )
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column {
                                        Text(
                                            text = "شروط الاستخدام",
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = "الضوابط الشرعية والاستخدام غير التجاري",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                                Icon(
                                    imageVector = Icons.Default.ChevronLeft,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }

                            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.15f))

                            // Row 2: سياسة الخصوصية
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { showPrivacyDialog = true }
                                    .padding(vertical = 12.dp)
                                    .testTag("settings_privacy_row"),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Default.PrivacyTip,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.secondary,
                                        modifier = Modifier.size(22.dp)
                                    )
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column {
                                        Text(
                                            text = "سياسة الخصوصية",
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = "أمان تام وعمل محلي 100% دون تتبع أو جمع بيانات",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                                Icon(
                                    imageVector = Icons.Default.ChevronLeft,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }

                item { Spacer(modifier = Modifier.height(24.dp)) }

                // 8. App Footer Info
                item {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.app_logo),
                            contentDescription = "شعار تطبيق ذِكري",
                            modifier = Modifier
                                .size(68.dp)
                                .clip(RoundedCornerShape(16.dp))
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = "تطبيق ذِكري | Zikri",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "الإصدار ${BuildConfig.VERSION_NAME} (بناء ${BuildConfig.VERSION_CODE}) • رفيقك للأذكار النبوية الموثقة\nمحلي 100% دون إنترنت أو سحابة أو تسجيل دخول 🔒",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center,
                            lineHeight = 20.sp
                        )
                    }
                }

                item { Spacer(modifier = Modifier.height(90.dp)) }
            }
            }
        }

        // ==========================================
        // 1. Popup Dialog: عن التطبيق (About App)
        // ==========================================
        if (showAboutDialog) {
            InfoPopupDialog(
                title = "عن تطبيق «ذِكري | Zikri»",
                icon = Icons.Default.Info,
                iconTint = MaterialTheme.colorScheme.primary,
                onDismiss = { showAboutDialog = false }
            ) {
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.app_logo),
                        contentDescription = "شعار تطبيق ذِكري",
                        modifier = Modifier
                            .size(88.dp)
                            .clip(RoundedCornerShape(20.dp))
                    )
                }
                Spacer(modifier = Modifier.height(14.dp))
                Text(
                    text = "«ذِكري» تطبيق إسلامي عصري صُمم ليكون رفيقك الدائم لذكر الله تعالى بصفاء وطمأنينة، جامعًا بين الأمانة العلمية والتوثيق الحديثي والجمال البصري، وفق أعلى معايير الخصوصية والأداء المحلي.",
                    style = MaterialTheme.typography.bodyMedium,
                    lineHeight = 24.sp,
                    color = MaterialTheme.colorScheme.onSurface
                )

                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = "🌟 أبرز المزايا والوظائف الحقيقية:",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.height(8.dp))

                FeatureBulletItem(
                    emoji = "📖",
                    title = "موسوعة أذكار وأدعية موثقة ومصنفة",
                    desc = "أكثر من 2,290 ذكرًا ودعاءً موثقًا ومفهرسًا في 33 تصنيفًا منتقاة من القرآن الكريم وصحيح البخاري ومسلم والسنن وموسوعات الأدعية الجامعة، مع خلو تام من الأحاديث الضعيفة أو الموضوعة."
                )

                FeatureBulletItem(
                    emoji = "🔒",
                    title = "عمل محلي كامل 100% (Offline-First)",
                    desc = "التطبيق لا يتطلب إنترنت إطلاقًا، ولا يطلب صلاحية الإنترنت، ولا يحتاج إلى إنشاء حساب أو تسجيل دخول، لحفظ أمنك وخصوصيتك."
                )

                FeatureBulletItem(
                    emoji = "🌿",
                    title = "وضع الخشوع والانغماس التام (Khushu' Mode)",
                    desc = "شاشة تأملية نقية خالية من المشتتات مع إمكانية التسبيح باللمس في أي موضع من الشاشة وهالة نورانية ناعمة."
                )

                FeatureBulletItem(
                    emoji = "📿",
                    title = "السبحة الإلكترونية الذكية المطورة",
                    desc = "قرص دائري تفاعلي بـ 33 حبة متوهجة واهتزاز تفاعلي وأهداف مخصصة (33، 100، 1000، حر) مربوطة بإحصائياتك اليومية."
                )

                FeatureBulletItem(
                    emoji = "⏰",
                    title = "محرك الورد الزمني الذكي",
                    desc = "يتعرف تلقائيًا على ساعة جهازك ليقترح الورد المناسب للحظتك الراهنة (الصباح، المساء، النوم، ما بعد الصلاة)."
                )

                FeatureBulletItem(
                    emoji = "🎨",
                    title = "5 سمات لونية إسلامية وهالات متوهجة",
                    desc = "خيارات مظهر روحانية (الزمرد، الذهب، الياقوت، الورد، الفيروز) مع تأثير التوهج النوراني وزخارف هندسية إجرائية."
                )
            }
        }

        // ==========================================
        // 2. Popup Dialog: شروط الاستخدام (Terms of Use)
        // ==========================================
        if (showTermsDialog) {
            InfoPopupDialog(
                title = "شروط الاستخدام والضوابط الشرعية",
                icon = Icons.Default.Gavel,
                iconTint = MaterialTheme.colorScheme.primary,
                onDismiss = { showTermsDialog = false }
            ) {
                Text(
                    text = "بسم الله الرحمن الرحيم، والصلاة والسلام على رسول الله الكريم. يرجى قراءة الشروط والضوابط المنظمة لاستخدام هذا التطبيق المبارك:",
                    style = MaterialTheme.typography.bodyMedium,
                    lineHeight = 24.sp,
                    color = MaterialTheme.colorScheme.onSurface
                )

                Spacer(modifier = Modifier.height(16.dp))

                LegalClauseItem(
                    number = "١",
                    title = "المجانية والوقف الخيري",
                    text = "تطبيق «ذِكري» متاح مجانًا لكافة المسلمين لوجه الله تعالى، وخالٍ تمامًا من أي إعلانات تجارية أو مشتريات داخل التطبيق، ويُحظر استغلال محتواه تجاريًا أو إعادة بيعه بأي شكل."
                )

                LegalClauseItem(
                    number = "٢",
                    title = "صيانة النصوص والأمانة العلمية",
                    text = "النصوص القرآنية والأحاديث النبوية وأحكام التوثيق مقدسة ومحققة بعناية؛ يُحظر نسخ المحتوى مع تحريفه أو إسقاط التشكيل أو عزو النصوص النبوية إلى غير رواتها ومصادرها المعتمدة."
                )

                LegalClauseItem(
                    number = "٣",
                    title = "الاستخدام الشخصي والدعوي",
                    text = "يُسمح ويُستحب نشر ومشاركة الأذكار والأدعية ومصادرها عبر وسائل التواصل الاجتماعي بنية الدعوة إلى الله والتماس الأجر والصدقة الجارية."
                )

                LegalClauseItem(
                    number = "٤",
                    title = "سلامة الملكية البرمجية",
                    text = "جميع الواجهات والتصميمات الهندسية والخوارزميات المحلية مصممة لخدمة المستخدمين، ولا يجوز تفكيك التطبيق لغرض الإضرار أو إضافة برمجيات تتبع خبيثة."
                )
            }
        }

        // ==========================================
        // 3. Popup Dialog: سياسة الخصوصية (Privacy Policy)
        // ==========================================
        if (showPrivacyDialog) {
            InfoPopupDialog(
                title = "سياسة الخصوصية والأمان الرقمي",
                icon = Icons.Default.PrivacyTip,
                iconTint = MaterialTheme.colorScheme.secondary,
                onDismiss = { showPrivacyDialog = false }
            ) {
                Text(
                    text = "نحن نؤمن بأن الذكر والعبادة حق خالص وسرّ بين العبد وخالقه، ولذلك بنينا تطبيق «ذِكري» على مبدأ الخصوصية المطلقة منذ السطر الأول:",
                    style = MaterialTheme.typography.bodyMedium,
                    lineHeight = 24.sp,
                    color = MaterialTheme.colorScheme.onSurface
                )

                Spacer(modifier = Modifier.height(16.dp))

                PrivacyPointItem(
                    emoji = "🛡️",
                    title = "خلو تام من صلاحية الإنترنت (No Internet Permission)",
                    text = "التطبيق لا يحتوي في ملفه التعريفي (Manifest) على صلاحية الإنترنت. هذا يعني أن نظام Android يمنع التطبيق تقنيًا وبرمجيًا من الاتصال بأي خادم أو شبكة خارجية."
                )

                PrivacyPointItem(
                    emoji = "👤",
                    title = "انعدام جمع البيانات الشخصية (Zero Data Collection)",
                    text = "لا نطلب ولا نجمع ولا نرسل اسمك أو بريدك الإلكتروني أو رقم هاتفك أو معرف جهازك. وفي حال اختيارك «تحديد مدينتي تلقائيًا» لمواقيت الصلاة، يُستخدم الموقع التقريبي محليًا على جهازك فقط لاختيار أقرب مدينة ولا يغادر جهازك أبدًا."
                )

                PrivacyPointItem(
                    emoji = "💾",
                    title = "تخزين محلي معزول 100% (Local-Only Storage)",
                    text = "كافة أذكارك المفضلة، وسجلات التسبيح، والسمات المختارة مخزنة حصريًا داخل قاعدة بيانات هاتفك المحلية (Room DB & DataStore)، ولا تغادر جهازك أبدًا."
                )

                PrivacyPointItem(
                    emoji = "🚫",
                    title = "بدون أدوات تتبع أو تحليلات (No Trackers / Analytics)",
                    text = "التطبيق خالٍ بنسبة 100% من حزم Google Analytics، وFirebase، وFacebook SDK، أو أي خدمات تحليلات سلوكية لأطراف ثالثة."
                )

                PrivacyPointItem(
                    emoji = "🔒",
                    title = "النسخ الاحتياطي السحابي معطل (Cloud Backup Disabled)",
                    text = "تم تعطيل خاصية Android Cloud Backup لضمان عدم رفع إحصائياتك وأذكارك إلى خوادم النسخ الاحتياطي السحابية العامة."
                )
            }
        }

        // ==========================================
        // 4. Popup Dialog: تحديث التطبيق ورقم الإصدار
        // ==========================================
        if (showUpdateDialog) {
            Dialog(
                onDismissRequest = { showUpdateDialog = false },
                properties = DialogProperties(usePlatformDefaultWidth = false)
            ) {
                Card(
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
                    modifier = Modifier
                        .fillMaxWidth(0.9f)
                        .spiritualGlowBorder(
                            isGlowing = isGlowingEnabled,
                            glowColor = currentGlowColor,
                            baseOutline = MaterialTheme.colorScheme.primary,
                            shape = RoundedCornerShape(24.dp)
                        )
                        .testTag("settings_update_dialog")
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.primaryContainer,
                            modifier = Modifier.size(56.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Default.Verified,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(30.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "لديك الآن آخر نسخة من التطبيق",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.65f)
                        ) {
                            Text(
                                text = "رقم الإصدار: ${BuildConfig.VERSION_NAME} (بناء ${BuildConfig.VERSION_CODE})",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier
                                    .padding(horizontal = 16.dp, vertical = 8.dp)
                                    .testTag("settings_update_version_text")
                            )
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = "يعمل التطبيق محليًا بالكامل دون إنترنت؛ يمكنك التحقق من توفر إصدارات أحدث عبر متجر Google Play في أي وقت.",
                            style = MaterialTheme.typography.bodySmall,
                            textAlign = TextAlign.Center,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            lineHeight = 19.sp
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OutlinedButton(
                                onClick = {
                                    showUpdateDialog = false
                                    openGooglePlay(context)
                                },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("settings_update_open_play_button")
                            ) {
                                Text("متجر جوجل", fontWeight = FontWeight.Bold)
                            }
                            Button(
                                onClick = { showUpdateDialog = false },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("settings_update_close_button")
                            ) {
                                Text("حسناً", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * Reusable Dialog for Settings popups (About, Terms, Privacy)
 */
@Composable
fun InfoPopupDialog(
    title: String,
    icon: ImageVector,
    iconTint: Color,
    onDismiss: () -> Unit,
    content: @Composable ColumnScope.() -> Unit
) {
    val isGlowing = LocalGlowingEnabled.current
    val glowColor = LocalGlowColor.current

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Card(
            shape = RoundedCornerShape(26.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
            modifier = Modifier
                .fillMaxWidth(0.92f)
                .fillMaxHeight(0.82f)
                .padding(vertical = 16.dp)
                .spiritualGlowBorder(
                    isGlowing = isGlowing,
                    glowColor = glowColor,
                    baseOutline = MaterialTheme.colorScheme.primary,
                    shape = RoundedCornerShape(26.dp)
                )
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                // Arabesque watermark in dialog background
                IslamicArabesqueWatermark(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.primary,
                    alpha = 0.04f
                )

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(20.dp)
                ) {
                    // Header
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = iconTint.copy(alpha = 0.15f),
                                modifier = Modifier.size(38.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = icon,
                                        contentDescription = null,
                                        tint = iconTint,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = title,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }

                        IconButton(onClick = onDismiss) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "إغلاق",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.15f))
                    Spacer(modifier = Modifier.height(14.dp))

                    // Body
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .verticalScroll(rememberScrollState())
                    ) {
                        content()
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Close Button
                    Surface(
                        onClick = onDismiss,
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(46.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = "إغلاق",
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun FeatureBulletItem(emoji: String, title: String, desc: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp)
    ) {
        Text(text = emoji, fontSize = 18.sp)
        Spacer(modifier = Modifier.width(10.dp))
        Column {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = desc,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                lineHeight = 18.sp
            )
        }
    }
}

@Composable
fun LegalClauseItem(number: String, title: String, text: String) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.primaryContainer,
                modifier = Modifier.size(24.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = number,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = text,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            lineHeight = 20.sp,
            modifier = Modifier.padding(start = 32.dp)
        )
    }
}

@Composable
fun PrivacyPointItem(emoji: String, title: String, text: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp)
    ) {
        Text(text = emoji, fontSize = 20.sp)
        Spacer(modifier = Modifier.width(10.dp))
        Column {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = text,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                lineHeight = 20.sp
            )
        }
    }
}

@Composable
fun SettingsSectionTitle(title: String) {
    Text(
        text = title,
        style = MaterialTheme.typography.titleSmall,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.padding(start = 6.dp, bottom = 8.dp)
    )
}

@Composable
fun ThemeModeTile(
    title: String,
    icon: ImageVector,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = if (selected) {
            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.85f)
        } else {
            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
        },
        border = BorderStroke(
            width = if (selected) 1.8.dp else 1.dp,
            color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)
        ),
        modifier = modifier.clickable { onClick() }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 10.dp, horizontal = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                maxLines = 1
            )
        }
    }
}

/**
 * Opens Google Play Store to fetch latest updates or rate the app.
 */
fun openGooglePlay(context: Context) {
    val packageName = context.packageName
    val playStoreUri = Uri.parse("market://details?id=$packageName")
    val playStoreIntent = Intent(Intent.ACTION_VIEW, playStoreUri).apply {
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED or Intent.FLAG_ACTIVITY_CLEAR_TOP)
    }
    try {
        context.startActivity(playStoreIntent)
    } catch (e: ActivityNotFoundException) {
        val webIntent = Intent(Intent.ACTION_VIEW, Uri.parse("https://play.google.com/store/apps/details?id=$packageName")).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        try {
            context.startActivity(webIntent)
        } catch (e2: Exception) {
            Toast.makeText(context, "تعذر فتح متجر جوجل، يرجى التأكد من توفر متجر أو متصفح", Toast.LENGTH_SHORT).show()
        }
    }
}

/**
 * Opens standard Android system share sheet to share the app with friends and family.
 */
fun shareApp(context: Context) {
    val packageName = context.packageName
    val shareIntent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_SUBJECT, "تطبيق ذِكري | Zikri")
        putExtra(
            Intent.EXTRA_TEXT,
            "🌿 تطبيق «ذِكري | Zikri» - رفيقك اليومي للأذكار والأدعية النبوية الصحيحة والموثقة 100% دون إنترنت:\nhttps://play.google.com/store/apps/details?id=$packageName"
        )
    }
    val chooser = Intent.createChooser(shareIntent, "مشاركة تطبيق ذِكري")
    chooser.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    try {
        context.startActivity(chooser)
    } catch (e: Exception) {
        Toast.makeText(context, "تعذر فتح نافذة المشاركة", Toast.LENGTH_SHORT).show()
    }
}
