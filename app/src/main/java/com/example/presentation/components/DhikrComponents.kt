package com.example.presentation.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.core.util.FeedbackHelper
import com.example.core.util.ShareHelper
import com.example.domain.model.Authenticity
import com.example.domain.model.DhikrItem
import com.example.domain.model.SourceType
import com.example.ui.designsystem.LocalZikriColors
import com.example.ui.designsystem.ZikriFavoriteButton
import com.example.ui.designsystem.ZikriIconButton
import com.example.ui.designsystem.ZikriRadius
import com.example.ui.designsystem.ZikriSpacing
import com.example.ui.designsystem.zikriPressScale
import com.example.ui.theme.BadgeGeneralBg
import com.example.ui.theme.BadgeGeneralGray
import com.example.ui.theme.BadgeHasanBg
import com.example.ui.theme.BadgeHasanYellow
import com.example.ui.theme.BadgeQuranBg
import com.example.ui.theme.BadgeQuranBlue
import com.example.ui.theme.BadgeSahihBg
import com.example.ui.theme.BadgeSahihGreen
import com.example.ui.theme.LocalGlowColor
import com.example.ui.theme.LocalGlowingEnabled
import com.example.ui.theme.ZikriReadingFontFamily
import com.example.ui.theme.spiritualGlowBorder

private data class AuthenticityBadgeStyle(
    val bgColor: Color,
    val contentColor: Color,
    val label: String,
    val icon: ImageVector
)

@Composable
fun AuthenticityBadge(
    authenticity: Authenticity,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null
) {
    val isDark = MaterialTheme.colorScheme.background.luminance() < 0.5f
    val style = when (authenticity) {
        Authenticity.SAHIH -> AuthenticityBadgeStyle(
            if (isDark) Color(0xFF10372B) else BadgeSahihBg,
            if (isDark) Color(0xFF5EEAD4) else BadgeSahihGreen,
            "حديث صحيح",
            Icons.Default.Verified
        )
        Authenticity.QURANIC -> AuthenticityBadgeStyle(
            if (isDark) Color(0xFF132C4A) else BadgeQuranBg,
            if (isDark) Color(0xFF7CB6F6) else BadgeQuranBlue,
            "من القرآن الكريم",
            Icons.AutoMirrored.Filled.MenuBook
        )
        Authenticity.HASAN -> AuthenticityBadgeStyle(
            if (isDark) Color(0xFF3A280E) else BadgeHasanBg,
            if (isDark) Color(0xFFF3C66E) else BadgeHasanYellow,
            "حديث حسن",
            Icons.Default.Star
        )
        Authenticity.MUTHAR -> AuthenticityBadgeStyle(
            if (isDark) Color(0xFF1C2C27) else BadgeGeneralBg,
            if (isDark) Color(0xFFAEC3BC) else BadgeGeneralGray,
            "أثر مأثور",
            Icons.Default.AutoAwesome
        )
        Authenticity.GENERAL -> AuthenticityBadgeStyle(
            if (isDark) Color(0xFF1C2C27) else BadgeGeneralBg,
            if (isDark) Color(0xFFAEC3BC) else BadgeGeneralGray,
            "دعاء عام مباح",
            Icons.Default.AutoAwesome
        )
        Authenticity.DAIF -> AuthenticityBadgeStyle(
            if (isDark) Color(0xFF3F1619) else Color(0xFFFDECEC),
            if (isDark) Color(0xFFFCA5A5) else Color(0xFFB91C1C),
            "ضعيف (للبيان)",
            Icons.Default.Info
        )
    }

    Surface(
        color = style.bgColor,
        shape = RoundedCornerShape(ZikriRadius.pill),
        border = BorderStroke(0.6.dp, style.contentColor.copy(alpha = 0.22f)),
        modifier = modifier.then(
            if (onClick != null) Modifier.clickable { onClick() } else Modifier
        )
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
        ) {
            Icon(
                imageVector = style.icon,
                contentDescription = null,
                tint = style.contentColor,
                modifier = Modifier.size(13.dp)
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = style.label,
                color = style.contentColor,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                maxLines = 1
            )
            if (onClick != null) {
                Spacer(modifier = Modifier.width(3.dp))
                Icon(
                    imageVector = Icons.Default.Info,
                    contentDescription = "تفاصيل التوثيق",
                    tint = style.contentColor.copy(alpha = 0.78f),
                    modifier = Modifier.size(12.dp)
                )
            }
        }
    }
}

@Composable
fun DhikrCard(
    item: DhikrItem,
    modifier: Modifier = Modifier,
    fontSizeMultiplier: Float = 1.0f,
    onCardClick: (() -> Unit)? = null,
    onToggleFavorite: (() -> Unit)? = null,
    onIncrementCounter: (() -> Unit)? = null
) {
    val context = LocalContext.current
    val isGlowing = LocalGlowingEnabled.current
    val glowColor = LocalGlowColor.current
    val zikriColors = LocalZikriColors.current
    var showVerificationSheet by remember { mutableStateOf(false) }
    val shape = RoundedCornerShape(ZikriRadius.lg)

    Card(
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        shape = shape,
        modifier = modifier
            .fillMaxWidth()
            .then(if (onCardClick != null) Modifier.clickable { onCardClick() } else Modifier)
            .spiritualGlowBorder(
                isGlowing = isGlowing,
                glowColor = glowColor,
                baseOutline = MaterialTheme.colorScheme.outline,
                shape = shape
            )
            .testTag("dhikr_card_${item.id}")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(ZikriSpacing.lg)
        ) {
            // Top Row: Title & Authenticity Badge
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = item.title,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )

                Spacer(modifier = Modifier.width(ZikriSpacing.sm))

                AuthenticityBadge(
                    authenticity = item.authenticity,
                    onClick = { showVerificationSheet = true }
                )
            }

            Spacer(modifier = Modifier.height(ZikriSpacing.md))

            // Primary Classical Arabic Reading Text (Amiri)
            val isLongInList = onCardClick != null && item.arabicText.length > 340
            val dynamicCardFont = if (item.arabicText.length > 260) 18.5f else 20.5f
            Text(
                text = item.arabicText,
                fontFamily = ZikriReadingFontFamily,
                fontSize = (dynamicCardFont * fontSizeMultiplier).sp,
                lineHeight = (dynamicCardFont * 1.82f * fontSizeMultiplier).sp,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Right,
                maxLines = if (isLongInList) 6 else Int.MAX_VALUE,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.fillMaxWidth()
            )
            if (isLongInList) {
                Spacer(modifier = Modifier.height(ZikriSpacing.xs))
                Text(
                    text = "اضغط لقراءة الدعاء كاملًا ←",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            // Editorial Benefit / Fadl callout
            item.benefit?.let { benefit ->
                Spacer(modifier = Modifier.height(ZikriSpacing.md))
                Surface(
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.72f),
                    shape = RoundedCornerShape(ZikriRadius.sm),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        verticalAlignment = Alignment.Top,
                        modifier = Modifier.padding(horizontal = ZikriSpacing.md, vertical = 9.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.AutoAwesome,
                            contentDescription = null,
                            tint = zikriColors.accent,
                            modifier = Modifier
                                .padding(top = 2.dp)
                                .size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = benefit,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Right
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(ZikriSpacing.md))
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant, thickness = 0.8.dp)
            Spacer(modifier = Modifier.height(10.dp))

            // Bottom Actions & Interactive Repeat Counter Pill
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                val targetRepeat = item.repeatCount.coerceAtLeast(1)
                val isCompleted = item.completedTodayCount >= targetRepeat
                Surface(
                    color = if (isCompleted) {
                        zikriColors.successContainer
                    } else {
                        MaterialTheme.colorScheme.primaryContainer
                    },
                    shape = RoundedCornerShape(ZikriRadius.pill),
                    modifier = Modifier
                        .clip(RoundedCornerShape(ZikriRadius.pill))
                        .zikriPressScale(enabled = onIncrementCounter != null, pressedScale = 0.94f)
                        .then(
                            if (onIncrementCounter != null) {
                                Modifier.clickable {
                                    FeedbackHelper.triggerVibration(
                                        context,
                                        isStrong = (item.completedTodayCount + 1 >= targetRepeat)
                                    )
                                    onIncrementCounter()
                                }
                            } else {
                                Modifier
                            }
                        )
                        .testTag("dhikr_card_counter_${item.id}")
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 13.dp, vertical = 7.dp)
                    ) {
                        if (isCompleted) {
                            Icon(
                                imageVector = Icons.Default.CheckCircle,
                                contentDescription = "تم إكماله",
                                tint = zikriColors.success,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(5.dp))
                            Text(
                                text = "مكتمل (${item.completedTodayCount}/$targetRepeat)",
                                color = zikriColors.success,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold
                            )
                        } else {
                            Text(
                                text = "العدّاد: ${item.completedTodayCount} / $targetRepeat",
                                color = MaterialTheme.colorScheme.primary,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                // Action icons
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    ZikriIconButton(
                        icon = Icons.Default.ContentCopy,
                        contentDescription = "نسخ الذكر",
                        onClick = { ShareHelper.copyToClipboard(context, item) },
                        modifier = Modifier.size(40.dp)
                    )
                    ZikriIconButton(
                        icon = Icons.Default.Share,
                        contentDescription = "مشاركة الذكر",
                        onClick = { ShareHelper.shareText(context, item) },
                        modifier = Modifier.size(40.dp)
                    )
                    if (onToggleFavorite != null) {
                        ZikriFavoriteButton(
                            isFavorite = item.isFavorite,
                            onClick = onToggleFavorite,
                            modifier = Modifier.size(40.dp)
                        )
                    }
                }
            }
        }
    }

    if (showVerificationSheet) {
        VerificationBottomSheet(
            item = item,
            onDismiss = { showVerificationSheet = false }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VerificationBottomSheet(
    item: DhikrItem,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(topStart = ZikriRadius.xl, topEnd = ZikriRadius.xl)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = ZikriSpacing.xxl, vertical = ZikriSpacing.md)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(
                    imageVector = Icons.Default.Verified,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(26.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text(
                        text = "توثيق وصحة النص الشرعي",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "منهج التحقق العلمي لتطبيق ذِكري",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(modifier = Modifier.height(ZikriSpacing.lg))
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            Spacer(modifier = Modifier.height(ZikriSpacing.lg))

            Surface(
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
                shape = RoundedCornerShape(ZikriRadius.md),
                border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "«${item.arabicText}»",
                    fontFamily = ZikriReadingFontFamily,
                    fontSize = 19.sp,
                    lineHeight = 33.sp,
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.Right,
                    modifier = Modifier.padding(ZikriSpacing.md)
                )
            }

            Spacer(modifier = Modifier.height(ZikriSpacing.lg))

            VerificationFieldRow(label = "نوع النص", value = item.sourceType.titleAr)
            VerificationFieldRow(label = "المصدر المعتمد", value = item.sourceName)

            item.bookName?.let { VerificationFieldRow(label = "اسم الكتاب", value = it) }
            item.chapterName?.let { VerificationFieldRow(label = "اسم الباب", value = it) }
            item.hadithNumber?.let { VerificationFieldRow(label = "رقم الحديث", value = it) }
            item.narrator?.let { VerificationFieldRow(label = "راوي الحديث", value = it) }
            if (item.sourceType == SourceType.QURAN) {
                item.quranSurah?.let { VerificationFieldRow(label = "السورة الكريمة", value = it) }
                item.quranVerse?.let { VerificationFieldRow(label = "رقم الآية", value = it) }
            }

            VerificationFieldRow(
                label = "درجة التوثيق",
                value = item.authenticity.titleAr,
                badge = { AuthenticityBadge(authenticity = item.authenticity) }
            )

            item.explanation?.let {
                Spacer(modifier = Modifier.height(ZikriSpacing.sm))
                Text(
                    text = "شرح وغريب الحديث:",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = it,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Spacer(modifier = Modifier.height(ZikriSpacing.xl))

            TextButton(
                onClick = onDismiss,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
            ) {
                Text("إغلاق", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
            }

            Spacer(modifier = Modifier.height(ZikriSpacing.md))
        }
    }
}

@Composable
private fun VerificationFieldRow(
    label: String,
    value: String,
    badge: (@Composable () -> Unit)? = null
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            fontWeight = FontWeight.Medium
        )
        if (badge != null) {
            badge()
        } else {
            Text(
                text = value,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Left
            )
        }
    }
}
