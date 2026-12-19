package com.example.tracker.presentation

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Archive
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CreateNewFolder
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.NotificationsOff
import androidx.compose.material.icons.filled.Restore
import androidx.compose.material3.AlertDialog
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
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.tracker.domain.TrackerCategory
import com.example.tracker.domain.TrackerInputType
import com.example.tracker.domain.TrackerTask
import com.example.tracker.reminders.TrackerReminderScheduler
import com.example.tracker.reminders.TrackerReminderType
import com.example.ui.theme.BadgeSahihBg
import com.example.ui.theme.BadgeSahihGreen

private val selectableIconKeys = listOf(
    "star",
    "check_circle",
    "mosque",
    "auto_awesome",
    "spa",
    "menu_book",
    "nights_stay",
    "volunteer_activism",
    "favorite",
    "edit_note"
)

private val selectableColorHexes = listOf(
    "#0F766E",
    "#0D9488",
    "#15803D",
    "#6366F1",
    "#D97706",
    "#EA580C",
    "#0284C7",
    "#9333EA"
)

private data class CurrencyChoice(val code: String, val symbolAr: String, val labelAr: String)

private val supportedCurrencies = listOf(
    CurrencyChoice("EGP", "ج.م", "جنيه مصري"),
    CurrencyChoice("SAR", "ر.س", "ريال سعودي"),
    CurrencyChoice("AED", "د.إ", "درهم إماراتي"),
    CurrencyChoice("KWD", "د.ك", "دينار كويتي"),
    CurrencyChoice("JOD", "د.أ", "دينار أردني"),
    CurrencyChoice("USD", "\$", "دولار")
)

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun TrackerManageScreen(
    viewModel: TrackerManageViewModel,
    onBackClick: () -> Unit,
    initialTab: Int = 0,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    var selectedTab by remember { mutableIntStateOf(initialTab.coerceIn(0, 1)) }

    var showAddCategoryDialog by remember { mutableStateOf(false) }
    var editingCategory by remember { mutableStateOf<TrackerCategory?>(null) }
    var showAddTaskDialog by remember { mutableStateOf(false) }
    var preselectedCategoryIdForNewTask by remember { mutableStateOf<String?>(null) }
    var editingTask by remember { mutableStateOf<TrackerTask?>(null) }
    var pickingTimeForReminder by remember { mutableStateOf<TrackerReminderType?>(null) }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { _ ->
        viewModel.refreshPermissionState()
    }

    LaunchedEffect(uiState.statusMessage) {
        uiState.statusMessage?.let { msg ->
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
                                text = "تخصيص محاسبتي والتذكيرات ⚙️",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "إدارة المهام والأقسام والتذكيرات الاختيارية المستقلة",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    },
                    navigationIcon = {
                        IconButton(
                            onClick = onBackClick,
                            modifier = Modifier.testTag("manage_back_button")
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
            modifier = modifier.testTag("tracker_manage_screen")
        ) { paddingValues ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .background(MaterialTheme.colorScheme.background)
            ) {
                TabRow(
                    selectedTabIndex = selectedTab,
                    containerColor = MaterialTheme.colorScheme.surface
                ) {
                    Tab(
                        selected = selectedTab == 0,
                        onClick = { selectedTab = 0 },
                        text = { Text("المهام والأقسام", fontWeight = FontWeight.Bold) },
                        modifier = Modifier.testTag("manage_tab_tasks")
                    )
                    Tab(
                        selected = selectedTab == 1,
                        onClick = { selectedTab = 1 },
                        text = { Text("التذكيرات والإعدادات", fontWeight = FontWeight.Bold) },
                        modifier = Modifier.testTag("manage_tab_reminders")
                    )
                }

                if (selectedTab == 0) {
                    TasksAndCategoriesManageTab(
                        uiState = uiState,
                        onAddCategoryClick = { showAddCategoryDialog = true },
                        onAddTaskClick = { catId ->
                            preselectedCategoryIdForNewTask = catId
                            showAddTaskDialog = true
                        },
                        onEditCategory = { editingCategory = it },
                        onToggleCategoryEnabled = viewModel::setCategoryEnabled,
                        onArchiveCategory = viewModel::archiveCustomCategory,
                        onRestoreCategory = viewModel::restoreCustomCategory,
                        onEditTask = { editingTask = it },
                        onToggleTaskEnabled = viewModel::setTaskEnabled,
                        onArchiveTask = viewModel::archiveCustomTask,
                        onRestoreTask = viewModel::restoreCustomTask,
                        onMoveTask = viewModel::moveTaskInCategory
                    )
                } else {
                    RemindersAndPreferencesTab(
                        uiState = uiState,
                        onRequestNotificationPermission = {
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                            }
                        },
                        onSelectCurrency = viewModel::updateCurrency,
                        onChangeHijriOffset = viewModel::setHijriDayOffset,
                        onToggleCharityVisibility = viewModel::setShowCharityAmountInStats,
                        onToggleReminder = viewModel::setReminderEnabled,
                        onPickReminderTime = { pickingTimeForReminder = it },
                        onSendTestReminder = { viewModel.sendTestReminder() }
                    )
                }
            }
        }

        // Dialog: Add or Edit Category
        if (showAddCategoryDialog || editingCategory != null) {
            val target = editingCategory
            AddEditCategoryDialog(
                existing = target,
                onDismiss = {
                    showAddCategoryDialog = false
                    editingCategory = null
                },
                onSave = { name, icon, colorHex ->
                    if (target == null) {
                        viewModel.addCustomCategory(name, icon, colorHex)
                    } else {
                        viewModel.updateCategoryDisplay(target.id, name, icon, colorHex)
                    }
                    showAddCategoryDialog = false
                    editingCategory = null
                }
            )
        }

        // Dialog: Add or Edit Task
        if (showAddTaskDialog || editingTask != null) {
            val target = editingTask
            val categories = uiState.activeGroups.map { it.category }
            if (categories.isNotEmpty()) {
                AddEditTaskDialog(
                    existing = target,
                    categories = categories,
                    initialCategoryId = target?.categoryId
                        ?: preselectedCategoryIdForNewTask
                        ?: categories.first().id,
                    onDismiss = {
                        showAddTaskDialog = false
                        editingTask = null
                        preselectedCategoryIdForNewTask = null
                    },
                    onSaveNew = { catId, title, inputType, icon, unit, choices ->
                        viewModel.addCustomTask(
                            categoryId = catId,
                            titleAr = title,
                            inputType = inputType,
                            iconName = icon,
                            defaultUnitAr = unit,
                            choiceOptions = choices
                        )
                        showAddTaskDialog = false
                        preselectedCategoryIdForNewTask = null
                    },
                    onSaveEdit = { taskId, title, icon, unit ->
                        viewModel.updateTaskDisplay(taskId, title, icon, unit)
                        editingTask = null
                    }
                )
            }
        }

        // Dialog: Pick Reminder Time (HH:mm)
        pickingTimeForReminder?.let { type ->
            val currentTime = TrackerReminderScheduler.parseTimeHHmm(type.timeIn(uiState.settings))
            ReminderTimePickerDialog(
                reminderType = type,
                initialHour = currentTime.hour,
                initialMinute = currentTime.minute,
                onDismiss = { pickingTimeForReminder = null },
                onConfirm = { h, m ->
                    viewModel.setReminderTime(type, h, m)
                    pickingTimeForReminder = null
                }
            )
        }
    }
}

@Composable
private fun TasksAndCategoriesManageTab(
    uiState: TrackerManageUiState,
    onAddCategoryClick: () -> Unit,
    onAddTaskClick: (String?) -> Unit,
    onEditCategory: (TrackerCategory) -> Unit,
    onToggleCategoryEnabled: (String, Boolean) -> Unit,
    onArchiveCategory: (String) -> Unit,
    onRestoreCategory: (String) -> Unit,
    onEditTask: (TrackerTask) -> Unit,
    onToggleTaskEnabled: (String, Boolean) -> Unit,
    onArchiveTask: (String) -> Unit,
    onRestoreTask: (String) -> Unit,
    onMoveTask: (String, String, Boolean) -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("manage_tasks_list"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Quick Action Row
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = { onAddTaskClick(null) },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("btn_add_custom_task")
                ) {
                    Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("مهمة جديدة", fontWeight = FontWeight.Bold)
                }

                OutlinedButton(
                    onClick = onAddCategoryClick,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("btn_add_custom_category")
                ) {
                    Icon(Icons.Default.CreateNewFolder, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("قسم جديد", fontWeight = FontWeight.Bold)
                }
            }
        }

        // Data Preservation Reassurance
        item {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "تُحفظ السجلات السابقة كاملةً عند تعديل أو تعطيل أو أرشفة أي مهمة. المهام الافتراضية محمية من الحذف ويمكن تعطيلها مؤقتًا.",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                )
            }
        }

        // Active Categories & Tasks
        items(uiState.activeGroups, key = { it.category.id }) { group ->
            val accent = parseSectionAccentColor(group.category.colorHex, MaterialTheme.colorScheme.primary)
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("manage_cat_${group.category.id}")
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    // Category Header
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
                                shape = RoundedCornerShape(10.dp),
                                color = accent.copy(alpha = 0.16f),
                                modifier = Modifier.size(34.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = trackerCategoryIcon(group.category.id, group.category.iconName),
                                        contentDescription = null,
                                        tint = accent,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = group.category.nameAr,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = if (group.category.isDefault) "قسم افتراضي • ${group.tasks.size} مهمة"
                                    else "قسم مخصص • ${group.tasks.size} مهمة",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(
                                onClick = { onAddTaskClick(group.category.id) },
                                modifier = Modifier.size(32.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Add,
                                    contentDescription = "إضافة مهمة لهذا القسم",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            if (!group.category.isDefault) {
                                IconButton(
                                    onClick = { onEditCategory(group.category) },
                                    modifier = Modifier.size(32.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Edit,
                                        contentDescription = "تعديل القسم",
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                                IconButton(
                                    onClick = { onArchiveCategory(group.category.id) },
                                    modifier = Modifier
                                        .size(32.dp)
                                        .testTag("archive_cat_${group.category.id}")
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Archive,
                                        contentDescription = "أرشفة القسم",
                                        tint = MaterialTheme.colorScheme.error,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                            Switch(
                                checked = group.category.isEnabled,
                                onCheckedChange = { onToggleCategoryEnabled(group.category.id, it) }
                            )
                        }
                    }

                    if (group.tasks.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(8.dp))
                        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.16f))

                        group.tasks.forEachIndexed { idx, task ->
                            ManageTaskRow(
                                task = task,
                                canMoveUp = idx > 0,
                                canMoveDown = idx < group.tasks.lastIndex,
                                onMoveUp = { onMoveTask(group.category.id, task.id, true) },
                                onMoveDown = { onMoveTask(group.category.id, task.id, false) },
                                onToggleEnabled = { onToggleTaskEnabled(task.id, it) },
                                onEdit = { onEditTask(task) },
                                onArchive = { onArchiveTask(task.id) }
                            )
                            if (idx < group.tasks.lastIndex) {
                                HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.10f))
                            }
                        }
                    }
                }
            }
        }

        // Archived Custom Categories & Tasks (Restore anytime)
        if (uiState.archivedCategories.isNotEmpty() || uiState.archivedTasks.isNotEmpty()) {
            item {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("archived_section_card")
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "الأرشيف (السجلات السابقة محفوظة بالكامل)",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )

                        uiState.archivedCategories.forEach { cat ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("قسم: ${cat.nameAr}", style = MaterialTheme.typography.bodySmall)
                                TextButton(
                                    onClick = { onRestoreCategory(cat.id) },
                                    modifier = Modifier.testTag("restore_cat_${cat.id}")
                                ) {
                                    Icon(Icons.Default.Restore, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("استعادة")
                                }
                            }
                        }

                        uiState.archivedTasks.forEach { task ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("مهمة: ${task.titleAr}", style = MaterialTheme.typography.bodySmall)
                                TextButton(
                                    onClick = { onRestoreTask(task.id) },
                                    modifier = Modifier.testTag("restore_task_${task.id}")
                                ) {
                                    Icon(Icons.Default.Restore, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("استعادة")
                                }
                            }
                        }
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(24.dp)) }
    }
}

@Composable
private fun ManageTaskRow(
    task: TrackerTask,
    canMoveUp: Boolean,
    canMoveDown: Boolean,
    onMoveUp: () -> Unit,
    onMoveDown: () -> Unit,
    onToggleEnabled: (Boolean) -> Unit,
    onEdit: () -> Unit,
    onArchive: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp)
            .testTag("manage_task_${task.id}"),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.weight(1f)
        ) {
            Icon(
                imageVector = trackerIconForName(task.iconName),
                contentDescription = null,
                tint = if (task.isEnabled) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Column {
                Text(
                    text = task.titleAr,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = if (task.isEnabled) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = buildString {
                        append(task.inputType.titleAr)
                        if (task.isDefault) append(" • افتراضية") else append(" • مخصصة")
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = 10.sp
                )
            }
        }

        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(
                onClick = onMoveUp,
                enabled = canMoveUp,
                modifier = Modifier
                    .size(28.dp)
                    .testTag("move_up_${task.id}")
            ) {
                Icon(Icons.Default.ArrowUpward, contentDescription = "أعلى", modifier = Modifier.size(15.dp))
            }
            IconButton(
                onClick = onMoveDown,
                enabled = canMoveDown,
                modifier = Modifier
                    .size(28.dp)
                    .testTag("move_down_${task.id}")
            ) {
                Icon(Icons.Default.ArrowDownward, contentDescription = "أسفل", modifier = Modifier.size(15.dp))
            }
            IconButton(
                onClick = onEdit,
                modifier = Modifier
                    .size(28.dp)
                    .testTag("edit_task_${task.id}")
            ) {
                Icon(Icons.Default.Edit, contentDescription = "تعديل", modifier = Modifier.size(15.dp))
            }
            if (!task.isDefault) {
                IconButton(
                    onClick = onArchive,
                    modifier = Modifier
                        .size(28.dp)
                        .testTag("archive_task_${task.id}")
                ) {
                    Icon(
                        Icons.Default.Archive,
                        contentDescription = "أرشفة",
                        tint = MaterialTheme.colorScheme.error,
                        modifier = Modifier.size(15.dp)
                    )
                }
            }
            Switch(
                checked = task.isEnabled,
                onCheckedChange = onToggleEnabled,
                modifier = Modifier.testTag("toggle_task_${task.id}")
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun RemindersAndPreferencesTab(
    uiState: TrackerManageUiState,
    onRequestNotificationPermission: () -> Unit,
    onSelectCurrency: (String, String) -> Unit,
    onChangeHijriOffset: (Int) -> Unit,
    onToggleCharityVisibility: (Boolean) -> Unit,
    onToggleReminder: (TrackerReminderType, Boolean) -> Unit,
    onPickReminderTime: (TrackerReminderType) -> Unit,
    onSendTestReminder: () -> Unit
) {
    val settings = uiState.settings

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("manage_reminders_list"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // 1. Optional Gentle Reminders Banner + Permission Check
        item {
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
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.NotificationsActive,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text(
                                text = "التذكيرات اليومية الاختيارية",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "مستقلة تمامًا عن إشعارات مواقيت الصلاة • تعمل دون إنترنت • لا تكرر الإشعار في نفس اليوم",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    if (!uiState.hasNotificationPermission) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.55f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.NotificationsOff,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.error,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "إذن الإشعارات غير مفعّل حاليًا؛ لن تظهر التذكيرات حتى تسمح به.",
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

                    TrackerReminderType.entries.forEachIndexed { idx, type ->
                        val isEnabled = type.isEnabledIn(settings)
                        val timeStr = type.timeIn(settings)
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = type.titleAr,
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = type.subtitleAr,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Switch(
                                    checked = isEnabled,
                                    onCheckedChange = { onToggleReminder(type, it) },
                                    modifier = Modifier.testTag("reminder_switch_${type.name}")
                                )
                            }

                            Spacer(modifier = Modifier.height(6.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "«${type.notificationBodyAr}»",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.weight(1f)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = if (isEnabled) BadgeSahihBg else MaterialTheme.colorScheme.surfaceVariant,
                                    modifier = Modifier
                                        .clickable { onPickReminderTime(type) }
                                        .testTag("reminder_time_${type.name}")
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.AccessTime,
                                            contentDescription = "ضبط الوقت",
                                            tint = if (isEnabled) BadgeSahihGreen else MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = TrackerReminderScheduler.formatTimeArabic12h(timeStr),
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = if (isEnabled) BadgeSahihGreen else MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                }
                            }
                        }

                        if (idx < TrackerReminderType.entries.lastIndex) {
                            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.14f))
                        }
                    }

                    OutlinedButton(
                        onClick = onSendTestReminder,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("btn_test_tracker_reminder")
                    ) {
                        Icon(Icons.Default.NotificationsActive, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("تجربة إشعار لطيف الآن", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // 2. General Tracker Preferences (Currency, Hijri Offset, Charity Privacy)
        item {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Text(
                        text = "إعدادات الجدول والخصوصية",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )

                    // Currency Selector
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = "عملة الصدقة الاختيارية",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.SemiBold
                        )
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            supportedCurrencies.forEach { cur ->
                                FilterChip(
                                    selected = settings.currencyCode == cur.code,
                                    onClick = { onSelectCurrency(cur.code, cur.symbolAr) },
                                    label = { Text("${cur.symbolAr} (${cur.labelAr})", fontSize = 11.sp) },
                                    modifier = Modifier.testTag("currency_chip_${cur.code}")
                                )
                            }
                        }
                    }

                    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.14f))

                    // Hijri Day Offset (-2 .. +2)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "تصحيح التاريخ الهجري",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = "تقديم أو تأخير لمراعاة الرؤية المحلية (حاليًا: ${if (settings.hijriDayOffset > 0) "+${settings.hijriDayOffset}" else "${settings.hijriDayOffset}"} يوم)",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            listOf(-2, -1, 0, 1, 2).forEach { offset ->
                                val selected = settings.hijriDayOffset == offset
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                                    modifier = Modifier
                                        .clickable { onChangeHijriOffset(offset) }
                                        .testTag("hijri_offset_$offset")
                                ) {
                                    Text(
                                        text = if (offset > 0) "+$offset" else "$offset",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp)
                                    )
                                }
                            }
                        }
                    }

                    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.14f))

                    // Charity Privacy Toggle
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
                                imageVector = Icons.Default.Lock,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Column {
                                Text(
                                    text = "إظهار إجمالي مبالغ الصدقة في الإحصائيات",
                                    style = MaterialTheme.typography.bodySmall,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "مخفي افتراضيًا حفاظًا على الخصوصية، ولا يظهر أبدًا في أي إشعار.",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Switch(
                            checked = settings.showCharityAmountInStats,
                            onCheckedChange = onToggleCharityVisibility,
                            modifier = Modifier.testTag("manage_charity_privacy_switch")
                        )
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(24.dp)) }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AddEditCategoryDialog(
    existing: TrackerCategory?,
    onDismiss: () -> Unit,
    onSave: (name: String, iconName: String, colorHex: String) -> Unit
) {
    var name by remember { mutableStateOf(existing?.nameAr ?: "") }
    var iconName by remember { mutableStateOf(existing?.iconName ?: "star") }
    var colorHex by remember { mutableStateOf(existing?.colorHex ?: selectableColorHexes.first()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = if (existing == null) "إضافة قسم جديد" else "تعديل القسم",
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.verticalScroll(rememberScrollState())
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("اسم القسم") },
                    placeholder = { Text("مثال: طلب العلم، الرياضة، صلة الأهل") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("input_category_name")
                )

                Text("الأيقونة", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    selectableIconKeys.forEach { key ->
                        val selected = iconName == key
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
                            border = if (selected) BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary) else null,
                            modifier = Modifier
                                .size(38.dp)
                                .clickable { iconName = key }
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = trackerIconForName(key),
                                    contentDescription = key,
                                    tint = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }
                }

                Text("اللون المميز", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    selectableColorHexes.forEach { hex ->
                        val color = parseSectionAccentColor(hex, MaterialTheme.colorScheme.primary)
                        val selected = colorHex.equals(hex, ignoreCase = true)
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(CircleShape)
                                .background(color)
                                .border(
                                    width = if (selected) 2.5.dp else 0.dp,
                                    color = if (selected) MaterialTheme.colorScheme.onSurface else Color.Transparent,
                                    shape = CircleShape
                                )
                                .clickable { colorHex = hex },
                            contentAlignment = Alignment.Center
                        ) {
                            if (selected) {
                                Icon(Icons.Default.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(name, iconName, colorHex) },
                enabled = name.trim().isNotEmpty(),
                modifier = Modifier.testTag("btn_save_category")
            ) {
                Text("حفظ")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("إلغاء") }
        }
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AddEditTaskDialog(
    existing: TrackerTask?,
    categories: List<TrackerCategory>,
    initialCategoryId: String,
    onDismiss: () -> Unit,
    onSaveNew: (
        categoryId: String,
        titleAr: String,
        inputType: TrackerInputType,
        iconName: String,
        unitAr: String?,
        choiceOptions: List<String>
    ) -> Unit,
    onSaveEdit: (taskId: String, titleAr: String, iconName: String, unitAr: String?) -> Unit
) {
    var selectedCategoryId by remember { mutableStateOf(initialCategoryId) }
    var title by remember { mutableStateOf(existing?.titleAr ?: "") }
    var inputType by remember { mutableStateOf(existing?.inputType ?: TrackerInputType.CHECKBOX) }
    var iconName by remember { mutableStateOf(existing?.iconName ?: "check_circle") }
    var unitText by remember { mutableStateOf(existing?.defaultUnitAr ?: "") }
    var choicesText by remember {
        mutableStateOf(
            existing?.choiceOptions?.joinToString("، ")
                ?: "مكتمل، جزئي، لم يتم"
        )
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = if (existing == null) "إضافة مهمة جديدة" else "تعديل المهمة",
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.verticalScroll(rememberScrollState())
            ) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("اسم المهمة") },
                    placeholder = { Text("مثال: قراءة كتاب نافع، ركعتا توبة...") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("input_task_title")
                )

                if (existing == null) {
                    Text("القسم", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        categories.forEach { cat ->
                            FilterChip(
                                selected = selectedCategoryId == cat.id,
                                onClick = { selectedCategoryId = cat.id },
                                label = { Text(cat.nameAr, fontSize = 11.sp) }
                            )
                        }
                    }

                    Text("نوع التسجيل", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        TrackerInputType.entries.forEach { type ->
                            FilterChip(
                                selected = inputType == type,
                                onClick = { inputType = type },
                                label = { Text(type.titleAr, fontSize = 11.sp) },
                                modifier = Modifier.testTag("input_type_${type.name}")
                            )
                        }
                    }

                    if (inputType == TrackerInputType.CHOICE) {
                        OutlinedTextField(
                            value = choicesText,
                            onValueChange = { choicesText = it },
                            label = { Text("خيارات الحالة (مفصولة بفاصلة)") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }

                if ((existing == null || !existing.isDefault) && inputType == TrackerInputType.QUANTITY) {
                    OutlinedTextField(
                        value = unitText,
                        onValueChange = { unitText = it },
                        label = { Text("وحدة القياس (اختياري)") },
                        placeholder = { Text("مثال: صفحة، دقيقة، ج.م") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                Text("الأيقونة", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    selectableIconKeys.forEach { key ->
                        val selected = iconName == key
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
                            border = if (selected) BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary) else null,
                            modifier = Modifier
                                .size(36.dp)
                                .clickable { iconName = key }
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = trackerIconForName(key),
                                    contentDescription = key,
                                    tint = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (existing == null) {
                        val parsedChoices = choicesText
                            .split("،", ",")
                            .map { it.trim() }
                            .filter { it.isNotEmpty() }
                        onSaveNew(
                            selectedCategoryId,
                            title,
                            inputType,
                            iconName,
                            unitText.trim().takeIf { it.isNotEmpty() },
                            parsedChoices
                        )
                    } else {
                        onSaveEdit(
                            existing.id,
                            title,
                            iconName,
                            unitText.trim().takeIf { it.isNotEmpty() }
                        )
                    }
                },
                enabled = title.trim().isNotEmpty(),
                modifier = Modifier.testTag("btn_save_task")
            ) {
                Text("حفظ")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("إلغاء") }
        }
    )
}

@Composable
private fun ReminderTimePickerDialog(
    reminderType: TrackerReminderType,
    initialHour: Int,
    initialMinute: Int,
    onDismiss: () -> Unit,
    onConfirm: (hour: Int, minute: Int) -> Unit
) {
    var hour by remember { mutableIntStateOf(initialHour) }
    var minute by remember { mutableIntStateOf(initialMinute) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "وقت ${reminderType.titleAr}",
                fontWeight = FontWeight.Bold
            )
        },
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
                    // Hour stepper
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

                    // Minute stepper (steps of 5 min)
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
            Button(
                onClick = { onConfirm(hour, minute) },
                modifier = Modifier.testTag("btn_confirm_reminder_time")
            ) {
                Text("حفظ الوقت")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("إلغاء") }
        }
    )
}
