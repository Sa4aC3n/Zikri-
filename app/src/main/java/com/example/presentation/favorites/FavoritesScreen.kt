package com.example.presentation.favorites

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.presentation.components.DhikrCard
import com.example.ui.designsystem.ZikriAdaptiveContainer
import com.example.ui.designsystem.ZikriEmptyState
import com.example.ui.designsystem.ZikriLoadingState
import com.example.ui.designsystem.ZikriSpacing
import com.example.ui.designsystem.ZikriTopBar
import com.example.ui.designsystem.rememberZikriLayoutMetrics
import kotlinx.coroutines.launch

@Composable
fun FavoritesScreen(
    viewModel: FavoritesViewModel,
    onDhikrClick: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val fontScale by viewModel.fontScale.collectAsStateWithLifecycle()
    val layoutMetrics = rememberZikriLayoutMetrics()
    val hPad = layoutMetrics.horizontalPadding
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        Scaffold(
            topBar = {
                ZikriTopBar(
                    title = "الأذكار المفضلة",
                    subtitle = if (uiState.favorites.isNotEmpty()) "${uiState.favorites.size} ذكر محفوظ" else null
                )
            },
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            modifier = modifier.testTag("favorites_screen")
        ) { paddingValues ->
            if (uiState.isLoading) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues)
                        .background(MaterialTheme.colorScheme.background),
                    contentAlignment = Alignment.Center
                ) {
                    ZikriLoadingState(label = "جارٍ تحميل المفضلة...")
                }
            } else if (uiState.favorites.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues)
                        .background(MaterialTheme.colorScheme.background),
                    contentAlignment = Alignment.Center
                ) {
                    ZikriEmptyState(
                        icon = Icons.Default.FavoriteBorder,
                        title = "لا توجد أذكار في المفضلة حتى الآن",
                        subtitle = "يمكنك حفظ أي ذكر أو دعاء عبر الضغط على رمز القلب لتصل إليه سريعًا في أي وقت."
                    )
                }
            } else {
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
                            .background(MaterialTheme.colorScheme.background),
                        contentPadding = PaddingValues(top = ZikriSpacing.sm, bottom = 92.dp)
                    ) {
                        items(uiState.favorites, key = { it.id }) { item ->
                            Box(modifier = Modifier.padding(horizontal = hPad, vertical = 6.dp)) {
                                DhikrCard(
                                    item = item,
                                    fontSizeMultiplier = fontScale,
                                    onCardClick = { onDhikrClick(item.id) },
                                    onToggleFavorite = {
                                        viewModel.toggleFavorite(item)
                                        scope.launch {
                                            snackbarHostState.currentSnackbarData?.dismiss()
                                            val result = snackbarHostState.showSnackbar(
                                                message = "تمت إزالة الذكر من المفضلة",
                                                actionLabel = "تراجع",
                                                duration = SnackbarDuration.Short
                                            )
                                            if (result == SnackbarResult.ActionPerformed) {
                                                viewModel.toggleFavorite(item.copy(isFavorite = false))
                                            }
                                        }
                                    },
                                    onIncrementCounter = { viewModel.incrementCounter(item) }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
