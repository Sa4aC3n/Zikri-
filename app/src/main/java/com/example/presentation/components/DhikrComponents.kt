package com.example.presentation.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import com.example.ui.designsystem.ZikriRadius
import com.example.ui.designsystem.ZikriSpacing
import com.example.ui.theme.BadgeGeneralBg
import com.example.ui.theme.BadgeGeneralGray
import com.example.ui.theme.BadgeHasanBg
import com.example.ui.theme.BadgeHasanYellow
import com.example.ui.theme.BadgeQuranBg
import com.example.ui.theme.BadgeQuranBlue
import com.example.ui.theme.BadgeSahihBg
import com.example.ui.theme.BadgeSahihGreen

@Composable
fun AuthenticityBadge(
    authenticity: Authenticity,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null
) {
    val (bgColor, textColor, label) = when (authenticity) {
        Authenticity.SAHIH -> Triple(BadgeSahihBg, BadgeSahihGreen, "🟢 حديث صحيح")
        Authenticity.QURANIC -> Triple(BadgeQuranBg, BadgeQuranBlue, "🔵 من القرآن الكريم")
        Authenticity.HASAN -> Triple(BadgeHasanBg, BadgeHasanYellow, "🟡 حديث حسن")
        Authenticity.MUTHAR -> Triple(BadgeGeneralBg, BadgeGeneralGray, "⚪ أثر مأثور")
        Authenticity.GENERAL -> Triple(BadgeGeneralBg, BadgeGeneralGray, "⚪ دعاء عام مباح")
        Authenticity.DAIF -> Triple(Color(0xFFFFEBEE), Color(0xFFC62828), "🔴 ضعيف (للبيان)")
    }

    Surface(
        color = bgColor,
        shape = RoundedCornerShape(12.dp),
        modifier = modifier.then(
            if (onClick != null) Modifier.clickable { onClick() } else Modifier
        )
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
        ) {
            Text(
                text = label,
                color = textColor,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold
            )
            if (onClick != null) {
                Spacer(modifier = Modifier.width(4.dp))
                Icon(
                    imageVector = Icons.Default.Info,
                    contentDescription = "تفاصيل التوثيق",
                    tint = textColor,
                    modifier = Modifier.size(14.dp)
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
    var showVerificationSheet by remember { mutableStateOf(false) }

    Card(
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.55f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        shape = RoundedCornerShape(ZikriRadius.lg),
        modifier = modifier
            .fillMaxWidth()
            .then(if (onCardClick != null) Modifier.clickable { onCardClick() } else Modifier)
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

            // Main Arabic text (smart scannable preview for very long duas inside lists)
            val isLongInList = onCardClick != null && item.arabicText.length > 340
            val dynamicCardFont = if (item.arabicText.length > 260) 16.5f else 18f
            Text(
                text = item.arabicText,
                fontSize = (dynamicCardFont * fontSizeMultiplier).sp,
                lineHeight = (dynamicCardFont * 1.72f * fontSizeMultiplier).sp,
                color = MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.Medium,
                textAlign = TextAlign.Right,
                maxLines = if (isLongInList) 6 else Int.MAX_VALUE,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.fillMaxWidth()
            )
            if (isLongInList) {
                Spacer(modifier = Modifier.height(ZikriSpacing.xs))
                Text(
                    text = "اضغط لقراءة الدعاء كاملًا ←",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            // Benefit / Explanation preview
            item.benefit?.let { benefit ->
                Spacer(modifier = Modifier.height(10.dp))
                Surface(
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "✨ $benefit",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(10.dp),
                        textAlign = TextAlign.Right
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))
            Spacer(modifier = Modifier.height(10.dp))

            // Bottom Actions & Repeat Count
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Left side: Interactive Repeat counter pill
                val targetRepeat = item.repeatCount.coerceAtLeast(1)
                val isCompleted = item.completedTodayCount >= targetRepeat
                Surface(
                    color = if (isCompleted)
                        BadgeSahihBg else MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f),
                    shape = RoundedCornerShape(20.dp),
                    modifier = Modifier
                        .clip(RoundedCornerShape(20.dp))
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
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        if (isCompleted) {
                            Icon(
                                imageVector = Icons.Default.CheckCircle,
                                contentDescription = "تم إكماله",
                                tint = BadgeSahihGreen,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "مكتمل (${item.completedTodayCount}/$targetRepeat)",
                                color = BadgeSahihGreen,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        } else {
                            val counterText = if (item.completedTodayCount > 0) {
                                "العدّاد: ${item.completedTodayCount} / $targetRepeat"
                            } else {
                                "التكرار: $targetRepeat (0/$targetRepeat)"
                            }
                            Text(
                                text = counterText,
                                color = MaterialTheme.colorScheme.primary,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                // Right side: Action icons
                Row(verticalAlignment = Alignment.CenterVertically) {
                    // Copy
                    IconButton(
                        onClick = { ShareHelper.copyToClipboard(context, item) },
                        modifier = Modifier.size(36.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.ContentCopy,
                            contentDescription = "نسخ الذكر",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(18.dp)
                        )
                    }

                    // Share
                    IconButton(
                        onClick = { ShareHelper.shareText(context, item) },
                        modifier = Modifier.size(36.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Share,
                            contentDescription = "مشاركة الذكر",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(18.dp)
                        )
                    }

                    // Favorite
                    if (onToggleFavorite != null) {
                        IconButton(
                            onClick = onToggleFavorite,
                            modifier = Modifier.size(36.dp)
                        ) {
                            Icon(
                                imageVector = if (item.isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                                contentDescription = "المفضلة",
                                tint = if (item.isFavorite) Color(0xFFEF4444) else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(20.dp)
                            )
                        }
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
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 12.dp)
        ) {
            // Header
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(
                    imageVector = Icons.Default.Verified,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(28.dp)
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
                        text = "نظام التحقق العلمي لتطبيق ذِكري",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(modifier = Modifier.height(18.dp))
            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))
            Spacer(modifier = Modifier.height(16.dp))

            // Text Preview
            Surface(
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "«${item.arabicText}»",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.Right,
                    modifier = Modifier.padding(14.dp)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Verification Fields
            VerificationFieldRow(label = "نوع النص", value = item.sourceType.titleAr)
            VerificationFieldRow(label = "المصدر المعتمد", value = item.sourceName)

            item.bookName?.let {
                VerificationFieldRow(label = "اسم الكتاب", value = it)
            }
            item.chapterName?.let {
                VerificationFieldRow(label = "اسم الباب", value = it)
            }
            item.hadithNumber?.let {
                VerificationFieldRow(label = "رقم الحديث", value = it)
            }
            item.narrator?.let {
                VerificationFieldRow(label = "راوي الحديث", value = it)
            }
            if (item.sourceType == SourceType.QURAN) {
                item.quranSurah?.let {
                    VerificationFieldRow(label = "السورة الكريمة", value = it)
                }
                item.quranVerse?.let {
                    VerificationFieldRow(label = "رقم الآية", value = it)
                }
            }

            VerificationFieldRow(
                label = "درجة التوثيق",
                value = item.authenticity.titleAr,
                badge = { AuthenticityBadge(authenticity = item.authenticity) }
            )

            item.explanation?.let {
                Spacer(modifier = Modifier.height(8.dp))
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

            Spacer(modifier = Modifier.height(24.dp))

            TextButton(
                onClick = onDismiss,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
            ) {
                Text("إغلاق", fontWeight = FontWeight.Bold, fontSize = 16.sp)
            }

            Spacer(modifier = Modifier.height(16.dp))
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
