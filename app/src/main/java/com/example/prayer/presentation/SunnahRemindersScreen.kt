package com.example.prayer.presentation

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.NightsStay
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.prayer.domain.ArabicPrayerFormatter
import com.example.prayer.domain.DailySunnahWindows
import com.example.prayer.domain.PrayerSoundMode
import com.example.prayer.domain.QiyamReminderMode
import com.example.prayer.domain.SunnahAlarmSlot
import com.example.prayer.domain.SunnahReminderSettings
import com.example.prayer.domain.SunnahTimeValidation
import com.example.prayer.domain.VerifiedPrayerContentCatalog
import com.example.tracker.reminders.TrackerReminderScheduler
import com.example.ui.theme.BadgeSahihBg
import com.example.ui.theme.BadgeSahihGreen

private enum class SunnahTimePickerTarget(val titleAr: String) {
    DUHA_PRIMARY("وقت تذكير صلاة الضحى"),
    DUHA_SECOND("وقت تذكير الضحى الإضافي"),
    QIYAM_CUSTOM("وقت تذكير قيام الليل المخصص"),
    WITR("وقت تذكير صلاة الوتر")
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun SunnahRemindersScreen(
    viewModel: SunnahRemindersViewModel,
    onBackClick: () -> Unit,
    onOpenCitySettingsClick: () -> Unit,
    onPreviewContentClick: (contentId: String) -> Unit,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val sunnah = uiState.sunnahSettings
    val windows = uiState.dailyWindows
    val snackbarHostState = remember { SnackbarHostState() }
    var activeTimePicker by remember { mutableStateOf<SunnahTimePickerTarget?>(null) }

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
                                text = "الضحى وقيام الليل والنوافل ✨",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "تخصيص يدوي اختياري • مرتبط بمواقيت مدينتك يوميًا",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    },
                    navigationIcon = {
                        IconButton(
                            onClick = onBackClick,
                            modifier = Modifier.testTag("sunnah_back_button")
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
            modifier = modifier.testTag("sunnah_reminders_screen")
        ) { paddingValues ->
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .background(MaterialTheme.colorScheme.background)
                    .testTag("sunnah_reminders_list"),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // 1. Live Calculated Sharia Windows Summary
                item {
                    if (windows == null) {
                        Card(
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Text(
                                    text = "اختر مدينتك أولًا لحساب نافذة الضحى والثلث الأخير بدقة",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold
                                )
                                Button(onClick = onOpenCitySettingsClick, shape = RoundedCornerShape(12.dp)) {
                                    Text("اختيار المدينة")
                                }
                            }
                        }
                    } else {
                        SunnahCalculatedWindowsCard(
                            cityDisplayAr = uiState.prayerSettings.displayLocationAr,
                            windows = windows
                        )
                    }
                }

                // 2. Duha Prayer Card
                item {
                    DuhaConfigCard(
                        sunnah = sunnah,
                        windows = windows,
                        primaryValidation = uiState.duhaPrimaryValidation,
                        secondValidation = uiState.duhaSecondValidation,
                        onToggleEnabled = viewModel::setDuhaEnabled,
                        onPickPrimaryTime = { activeTimePicker = SunnahTimePickerTarget.DUHA_PRIMARY },
                        onAdjustIntoWindow = viewModel::adjustDuhaPrimaryIntoLegalWindow,
                        onToggleSecondEnabled = viewModel::setDuhaSecondEnabled,
                        onPickSecondTime = { activeTimePicker = SunnahTimePickerTarget.DUHA_SECOND },
                        onSelectSoundMode = viewModel::setDuhaSoundMode,
                        onToggleVibrate = viewModel::setDuhaVibrate,
                        onPreviewHadith = {
                            VerifiedPrayerContentCatalog.selectNextVerifiedSunnahContent(SunnahAlarmSlot.DUHA_PRIMARY)
                                ?.let { onPreviewContentClick(it.id) }
                        }
                    )
                }

                // 3. Qiyam & Dynamic Last Third Card
                item {
                    QiyamConfigCard(
                        sunnah = sunnah,
                        windows = windows,
                        qiyamValidation = uiState.qiyamValidation,
                        onToggleEnabled = viewModel::setQiyamEnabled,
                        onSelectMode = viewModel::setQiyamMode,
                        onSelectBeforeMinutes = viewModel::setQiyamMinutesBeforeLastThird,
                        onPickCustomTime = { activeTimePicker = SunnahTimePickerTarget.QIYAM_CUSTOM },
                        onSelectSoundMode = viewModel::setQiyamSoundMode,
                        onToggleVibrate = viewModel::setQiyamVibrate,
                        onPreviewHadith = {
                            VerifiedPrayerContentCatalog.selectNextVerifiedSunnahContent(SunnahAlarmSlot.QIYAM)
                                ?.let { onPreviewContentClick(it.id) }
                        }
                    )
                }

                // 4. Witr Prayer Card
                item {
                    WitrConfigCard(
                        sunnah = sunnah,
                        windows = windows,
                        witrValidation = uiState.witrValidation,
                        onToggleEnabled = viewModel::setWitrEnabled,
                        onPickTime = { activeTimePicker = SunnahTimePickerTarget.WITR },
                        onSelectSoundMode = viewModel::setWitrSoundMode,
                        onToggleVibrate = viewModel::setWitrVibrate,
                        onPreviewHadith = {
                            VerifiedPrayerContentCatalog.selectNextVerifiedSunnahContent(SunnahAlarmSlot.WITR)
                                ?.let { onPreviewContentClick(it.id) }
                        }
                    )
                }

                // 5. Rawatib (Sunnah Prayers) Card
                item {
                    RawatibConfigCard(
                        sunnah = sunnah,
                        onToggleEnabled = viewModel::setRawatibEnabled,
                        onToggleFajrBefore = { viewModel.setRawatibSlot(fajrBefore = it) },
                        onToggleDhuhrBefore = { viewModel.setRawatibSlot(dhuhrBefore = it) },
                        onToggleDhuhrAfter = { viewModel.setRawatibSlot(dhuhrAfter = it) },
                        onToggleMaghribAfter = { viewModel.setRawatibSlot(maghribAfter = it) },
                        onToggleIshaAfter = { viewModel.setRawatibSlot(ishaAfter = it) },
                        onSelectSoundMode = viewModel::setRawatibSoundMode,
                        onToggleVibrate = viewModel::setRawatibVibrate,
                        onPreviewHadith = {
                            VerifiedPrayerContentCatalog.selectNextVerifiedSunnahContent(SunnahAlarmSlot.RAWATIB_FAJR_BEFORE)
                                ?.let { onPreviewContentClick(it.id) }
                        }
                    )
                }

                item { Spacer(modifier = Modifier.height(72.dp)) }
            }
        }

        // Manual Time Picker Dialog
        activeTimePicker?.let { target ->
            val currentHHmm = when (target) {
                SunnahTimePickerTarget.DUHA_PRIMARY -> sunnah.duhaPrimaryTimeHHmm
                SunnahTimePickerTarget.DUHA_SECOND -> sunnah.duhaSecondTimeHHmm
                SunnahTimePickerTarget.QIYAM_CUSTOM -> sunnah.qiyamCustomTimeHHmm
                SunnahTimePickerTarget.WITR -> sunnah.witrTimeHHmm
            }
            val parsed = TrackerReminderScheduler.parseTimeHHmm(currentHHmm)
            SunnahManualTimeDialog(
                titleAr = target.titleAr,
                initialHour = parsed.hour,
                initialMinute = parsed.minute,
                onDismiss = { activeTimePicker = null },
                onConfirm = { h, m ->
                    when (target) {
                        SunnahTimePickerTarget.DUHA_PRIMARY -> viewModel.setDuhaPrimaryTime(h, m)
                        SunnahTimePickerTarget.DUHA_SECOND -> viewModel.setDuhaSecondTime(h, m)
                        SunnahTimePickerTarget.QIYAM_CUSTOM -> viewModel.setQiyamCustomTime(h, m)
                        SunnahTimePickerTarget.WITR -> viewModel.setWitrTime(h, m)
                    }
                    activeTimePicker = null
                }
            )
        }
    }
}

@Composable
private fun SunnahCalculatedWindowsCard(
    cityDisplayAr: String,
    windows: DailySunnahWindows
) {
    val nightHours = windows.nightQiyamWindow.totalNightDuration.toHours()
    val nightMins = windows.nightQiyamWindow.totalNightDuration.toMinutes() % 60

    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("sunnah_windows_summary_card")
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = "المواقيت الشرعية المحسوبة اليوم • $cityDisplayAr",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )

            WindowRow(
                label = "نافذة صلاة الضحى",
                value = "${ArabicPrayerFormatter.formatTime12HourAr(windows.duhaWindow.start)} – ${ArabicPrayerFormatter.formatTime12HourAr(windows.duhaWindow.end)}"
            )
            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.14f))
            WindowRow(
                label = "بداية الثلث الأخير من الليل",
                value = "${ArabicPrayerFormatter.formatTime12HourAr(windows.nightQiyamWindow.lastThirdStart)} (حتى الفجر)"
            )
            WindowRow(
                label = "منتصف الليل الشرعي • طول الليل",
                value = "${ArabicPrayerFormatter.formatTime12HourAr(windows.nightQiyamWindow.islamicMidnight)} • ${nightHours} س ${nightMins} د"
            )
            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.14f))
            WindowRow(
                label = "نافذة صلاة الوتر",
                value = "${ArabicPrayerFormatter.formatTime12HourAr(windows.witrWindow.startIsha)} – ${ArabicPrayerFormatter.formatTime12HourAr(windows.witrWindow.endFajr)}"
            )
        }
    }
}

@Composable
private fun WindowRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun DuhaConfigCard(
    sunnah: SunnahReminderSettings,
    windows: DailySunnahWindows?,
    primaryValidation: SunnahTimeValidation?,
    secondValidation: SunnahTimeValidation?,
    onToggleEnabled: (Boolean) -> Unit,
    onPickPrimaryTime: () -> Unit,
    onAdjustIntoWindow: () -> Unit,
    onToggleSecondEnabled: (Boolean) -> Unit,
    onPickSecondTime: () -> Unit,
    onSelectSoundMode: (PrayerSoundMode) -> Unit,
    onToggleVibrate: (Boolean) -> Unit,
    onPreviewHadith: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("sunnah_duha_card")
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                    Icon(Icons.Default.WbSunny, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text("صلاة الضحى", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        Text(
                            text = windows?.let {
                                "الوقت الشرعي: ${ArabicPrayerFormatter.formatTime12HourAr(it.duhaWindow.start)} – ${ArabicPrayerFormatter.formatTime12HourAr(it.duhaWindow.end)}"
                            } ?: "تبدأ بعد ارتفاع الشمس وتنتهي قبل الزوال",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Switch(
                    checked = sunnah.duhaEnabled,
                    onCheckedChange = onToggleEnabled,
                    modifier = Modifier.testTag("sunnah_duha_switch")
                )
            }

            AnimatedVisibility(visible = sunnah.duhaEnabled) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.14f))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("موعد التذكير الأول", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                        TimeChipButton(
                            text = TrackerReminderScheduler.formatTimeArabic12h(sunnah.duhaPrimaryTimeHHmm),
                            onClick = onPickPrimaryTime,
                            tag = "sunnah_duha_primary_time"
                        )
                    }

                    if (primaryValidation != null && !primaryValidation.isValid) {
                        ValidationWarningBanner(
                            reasonAr = primaryValidation.reasonAr.orEmpty(),
                            actionLabelAr = "ضبط داخل النافذة",
                            onActionClick = onAdjustIntoWindow
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("تذكير ثانٍ اختياري خلال الضحى", style = MaterialTheme.typography.bodySmall)
                        Switch(
                            checked = sunnah.duhaSecondEnabled,
                            onCheckedChange = onToggleSecondEnabled,
                            modifier = Modifier.testTag("sunnah_duha_second_switch")
                        )
                    }

                    if (sunnah.duhaSecondEnabled) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("موعد التذكير الثاني", style = MaterialTheme.typography.bodySmall)
                            TimeChipButton(
                                text = TrackerReminderScheduler.formatTimeArabic12h(sunnah.duhaSecondTimeHHmm),
                                onClick = onPickSecondTime,
                                tag = "sunnah_duha_second_time"
                            )
                        }
                        if (secondValidation != null && !secondValidation.isValid) {
                            ValidationWarningBanner(reasonAr = secondValidation.reasonAr.orEmpty())
                        }
                    }

                    SoundAndVibrateSelector(
                        soundMode = sunnah.duhaSoundMode,
                        vibrate = sunnah.duhaVibrate,
                        onSelectSoundMode = onSelectSoundMode,
                        onToggleVibrate = onToggleVibrate
                    )

                    HadithPreviewButton(label = "فضل صلاة الضحى (حديث موثق)", onClick = onPreviewHadith)
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun QiyamConfigCard(
    sunnah: SunnahReminderSettings,
    windows: DailySunnahWindows?,
    qiyamValidation: SunnahTimeValidation?,
    onToggleEnabled: (Boolean) -> Unit,
    onSelectMode: (QiyamReminderMode) -> Unit,
    onSelectBeforeMinutes: (Int) -> Unit,
    onPickCustomTime: () -> Unit,
    onSelectSoundMode: (PrayerSoundMode) -> Unit,
    onToggleVibrate: (Boolean) -> Unit,
    onPreviewHadith: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("sunnah_qiyam_card")
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                    Icon(Icons.Default.NightsStay, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text("قيام الليل والثلث الأخير", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        Text(
                            text = windows?.let {
                                "بداية الثلث الأخير الليلة: ${ArabicPrayerFormatter.formatTime12HourAr(it.nightQiyamWindow.lastThirdStart)}"
                            } ?: "يُحسب ديناميكيًا يوميًا بين المغرب والفجر",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Switch(
                    checked = sunnah.qiyamEnabled,
                    onCheckedChange = onToggleEnabled,
                    modifier = Modifier.testTag("sunnah_qiyam_switch")
                )
            }

            AnimatedVisibility(visible = sunnah.qiyamEnabled) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.14f))

                    Text("طريقة تحديد التوقيت", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        QiyamReminderMode.entries.forEach { mode ->
                            FilterChip(
                                selected = sunnah.qiyamMode == mode,
                                onClick = { onSelectMode(mode) },
                                label = { Text(mode.titleAr, fontSize = 11.sp) },
                                modifier = Modifier.testTag("qiyam_mode_${mode.id}")
                            )
                        }
                    }

                    if (sunnah.qiyamMode == QiyamReminderMode.BEFORE_LAST_THIRD) {
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            SunnahReminderSettings.QIYAM_BEFORE_OPTIONS_MINUTES.forEach { mins ->
                                FilterChip(
                                    selected = sunnah.qiyamMinutesBeforeLastThird == mins,
                                    onClick = { onSelectBeforeMinutes(mins) },
                                    label = { Text("قبل $mins د", fontSize = 11.sp) }
                                )
                            }
                        }
                    }

                    if (sunnah.qiyamMode == QiyamReminderMode.CUSTOM_TIME) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("الوقت المخصص", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                            TimeChipButton(
                                text = TrackerReminderScheduler.formatTimeArabic12h(sunnah.qiyamCustomTimeHHmm),
                                onClick = onPickCustomTime,
                                tag = "sunnah_qiyam_custom_time"
                            )
                        }
                    }

                    if (qiyamValidation != null) {
                        if (qiyamValidation.isValid && qiyamValidation.candidateTime != null) {
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = BadgeSahihBg,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = "موعد التذكير المحسوب لليلة: ${ArabicPrayerFormatter.formatTime12HourAr(qiyamValidation.candidateTime)}",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = BadgeSahihGreen,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)
                                )
                            }
                        } else if (!qiyamValidation.isValid) {
                            ValidationWarningBanner(reasonAr = qiyamValidation.reasonAr.orEmpty())
                        }
                    }

                    SoundAndVibrateSelector(
                        soundMode = sunnah.qiyamSoundMode,
                        vibrate = sunnah.qiyamVibrate,
                        onSelectSoundMode = onSelectSoundMode,
                        onToggleVibrate = onToggleVibrate
                    )

                    HadithPreviewButton(label = "فضل قيام الليل والثلث الأخير (حديث موثق)", onClick = onPreviewHadith)
                }
            }
        }
    }
}

@Composable
private fun WitrConfigCard(
    sunnah: SunnahReminderSettings,
    windows: DailySunnahWindows?,
    witrValidation: SunnahTimeValidation?,
    onToggleEnabled: (Boolean) -> Unit,
    onPickTime: () -> Unit,
    onSelectSoundMode: (PrayerSoundMode) -> Unit,
    onToggleVibrate: (Boolean) -> Unit,
    onPreviewHadith: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("sunnah_witr_card")
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                    Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text("صلاة الوتر", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        Text(
                            text = windows?.let {
                                "الوقت: ${ArabicPrayerFormatter.formatTime12HourAr(it.witrWindow.startIsha)} – ${ArabicPrayerFormatter.formatTime12HourAr(it.witrWindow.endFajr)}"
                            } ?: "بين صلاة العشاء وطلوع الفجر",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Switch(
                    checked = sunnah.witrEnabled,
                    onCheckedChange = onToggleEnabled,
                    modifier = Modifier.testTag("sunnah_witr_switch")
                )
            }

            AnimatedVisibility(visible = sunnah.witrEnabled) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.14f))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("وقت التذكير بالوتر", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                        TimeChipButton(
                            text = TrackerReminderScheduler.formatTimeArabic12h(sunnah.witrTimeHHmm),
                            onClick = onPickTime,
                            tag = "sunnah_witr_time"
                        )
                    }

                    if (witrValidation != null && !witrValidation.isValid) {
                        ValidationWarningBanner(reasonAr = witrValidation.reasonAr.orEmpty())
                    }

                    SoundAndVibrateSelector(
                        soundMode = sunnah.witrSoundMode,
                        vibrate = sunnah.witrVibrate,
                        onSelectSoundMode = onSelectSoundMode,
                        onToggleVibrate = onToggleVibrate
                    )

                    HadithPreviewButton(label = "فضل صلاة الوتر (حديث موثق)", onClick = onPreviewHadith)
                }
            }
        }
    }
}

@Composable
private fun RawatibConfigCard(
    sunnah: SunnahReminderSettings,
    onToggleEnabled: (Boolean) -> Unit,
    onToggleFajrBefore: (Boolean) -> Unit,
    onToggleDhuhrBefore: (Boolean) -> Unit,
    onToggleDhuhrAfter: (Boolean) -> Unit,
    onToggleMaghribAfter: (Boolean) -> Unit,
    onToggleIshaAfter: (Boolean) -> Unit,
    onSelectSoundMode: (PrayerSoundMode) -> Unit,
    onToggleVibrate: (Boolean) -> Unit,
    onPreviewHadith: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("sunnah_rawatib_card")
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("السنن الرواتب (اثنتا عشرة ركعة)", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    Text(
                        text = "تذكيرات اختيارية مستقلة لكل سنة راتبة حسب مواقيت اليوم",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Switch(
                    checked = sunnah.rawatibEnabled,
                    onCheckedChange = onToggleEnabled,
                    modifier = Modifier.testTag("sunnah_rawatib_switch")
                )
            }

            AnimatedVisibility(visible = sunnah.rawatibEnabled) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.14f))

                    RawatibCheckRow("سنة الفجر القبلية (ركعتان بعد دخول الفجر)", sunnah.rawatibFajrBefore, onToggleFajrBefore)
                    RawatibCheckRow("سنة الظهر القبلية (أربع ركعات)", sunnah.rawatibDhuhrBefore, onToggleDhuhrBefore)
                    RawatibCheckRow("سنة الظهر البعدية (ركعتان)", sunnah.rawatibDhuhrAfter, onToggleDhuhrAfter)
                    RawatibCheckRow("سنة المغرب البعدية (ركعتان)", sunnah.rawatibMaghribAfter, onToggleMaghribAfter)
                    RawatibCheckRow("سنة العشاء البعدية (ركعتان)", sunnah.rawatibIshaAfter, onToggleIshaAfter)

                    Spacer(modifier = Modifier.height(6.dp))
                    SoundAndVibrateSelector(
                        soundMode = sunnah.rawatibSoundMode,
                        vibrate = sunnah.rawatibVibrate,
                        onSelectSoundMode = onSelectSoundMode,
                        onToggleVibrate = onToggleVibrate
                    )
                    HadithPreviewButton(label = "فضل السنن الرواتب (حديث موثق)", onClick = onPreviewHadith)
                }
            }
        }
    }
}

@Composable
private fun RawatibCheckRow(label: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCheckedChange(!checked) },
        verticalAlignment = Alignment.CenterVertically
    ) {
        Checkbox(checked = checked, onCheckedChange = onCheckedChange)
        Text(text = label, style = MaterialTheme.typography.bodySmall)
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SoundAndVibrateSelector(
    soundMode: PrayerSoundMode,
    vibrate: Boolean,
    onSelectSoundMode: (PrayerSoundMode) -> Unit,
    onToggleVibrate: (Boolean) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text("الصوت والاهتزاز", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            PrayerSoundMode.entries.forEach { mode ->
                FilterChip(
                    selected = soundMode == mode,
                    onClick = { onSelectSoundMode(mode) },
                    label = { Text(mode.titleAr, fontSize = 11.sp) }
                )
            }
        }
        if (soundMode != PrayerSoundMode.SILENT) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("الاهتزاز", style = MaterialTheme.typography.bodySmall)
                Switch(checked = vibrate, onCheckedChange = onToggleVibrate)
            }
        }
    }
}

@Composable
private fun TimeChipButton(text: String, onClick: () -> Unit, tag: String) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = BadgeSahihBg,
        modifier = Modifier
            .clickable { onClick() }
            .testTag(tag)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
        ) {
            Icon(Icons.Default.AccessTime, contentDescription = null, tint = BadgeSahihGreen, modifier = Modifier.size(14.dp))
            Spacer(modifier = Modifier.width(4.dp))
            Text(text = text, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = BadgeSahihGreen)
        }
    }
}

@Composable
private fun ValidationWarningBanner(
    reasonAr: String,
    actionLabelAr: String? = null,
    onActionClick: (() -> Unit)? = null
) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.6f),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                Icon(Icons.Default.Warning, contentDescription = null, tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = reasonAr,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onErrorContainer
                )
            }
            if (actionLabelAr != null && onActionClick != null) {
                TextButton(onClick = onActionClick) {
                    Text(actionLabelAr, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                }
            }
        }
    }
}

@Composable
private fun HadithPreviewButton(label: String, onClick: () -> Unit) {
    TextButton(onClick = onClick) {
        Icon(Icons.AutoMirrored.Filled.MenuBook, contentDescription = null, modifier = Modifier.size(15.dp))
        Spacer(modifier = Modifier.width(6.dp))
        Text(text = label, fontSize = 12.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun SunnahManualTimeDialog(
    titleAr: String,
    initialHour: Int,
    initialMinute: Int,
    onDismiss: () -> Unit,
    onConfirm: (hour: Int, minute: Int) -> Unit
) {
    var hour by remember { mutableIntStateOf(initialHour) }
    var minute by remember { mutableIntStateOf(initialMinute) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(titleAr, fontWeight = FontWeight.Bold) },
        text = {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = TrackerReminderScheduler.formatTimeArabic12h(
                        TrackerReminderScheduler.formatTimeHHmm(hour, minute)
                    ),
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )

                Row(
                    horizontalArrangement = Arrangement.spacedBy(18.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("الساعة", style = MaterialTheme.typography.labelSmall)
                        IconButton(onClick = { hour = (hour + 1) % 24 }) {
                            Icon(Icons.Default.ArrowUpward, contentDescription = "زيادة الساعة")
                        }
                        Text(
                            text = String.format(java.util.Locale.US, "%02d", hour),
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center
                        )
                        IconButton(onClick = { hour = (hour + 23) % 24 }) {
                            Icon(Icons.Default.ArrowDownward, contentDescription = "إنقاص الساعة")
                        }
                    }

                    Text(":", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)

                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("الدقيقة", style = MaterialTheme.typography.labelSmall)
                        IconButton(onClick = { minute = (minute + 5) % 60 }) {
                            Icon(Icons.Default.ArrowUpward, contentDescription = "زيادة الدقائق")
                        }
                        Text(
                            text = String.format(java.util.Locale.US, "%02d", minute),
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center
                        )
                        IconButton(onClick = { minute = (minute + 55) % 60 }) {
                            Icon(Icons.Default.ArrowDownward, contentDescription = "إنقاص الدقائق")
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(onClick = { onConfirm(hour, minute) }) {
                Text("حفظ الوقت")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("إلغاء") }
        }
    )
}
