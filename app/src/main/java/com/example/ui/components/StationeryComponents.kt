package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AccentTheme
import com.example.data.BirthdayUtils
import com.example.data.FieldLimits
import com.example.ui.theme.FrauncesFontFamily
import com.example.ui.theme.LocalWishbookStyle
import com.example.ui.theme.WishbookStyle
import com.example.ui.theme.toPalette
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

@Composable
fun WaxSealAvatar(
    name: String,
    accentTheme: AccentTheme,
    modifier: Modifier = Modifier,
    size: Dp = 52.dp,
    showSparkle: Boolean = false,
) {
    val isDark = isSystemInDarkTheme()
    val palette = accentTheme.toPalette(isDark)
    Box(modifier = modifier.size(size), contentAlignment = Alignment.Center) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clip(CircleShape)
                .background(
                    Brush.linearGradient(
                        colors = listOf(palette.accent, palette.accent.copy(alpha = 0.80f))
                    )
                )
                .border(2.dp, palette.softBadge, CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = BirthdayUtils.initials(name),
                style = MaterialTheme.typography.titleMedium.copy(
                    fontFamily = FrauncesFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = (size.value * 0.34f).sp,
                ),
                color = palette.onAccent,
            )
        }
        if (showSparkle) {
            Surface(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .size((size.value * 0.34f).dp),
                shape = CircleShape,
                color = MaterialTheme.colorScheme.secondary,
                border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.surface),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Rounded.AutoAwesome,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSecondary,
                        modifier = Modifier.size((size.value * 0.2f).dp),
                    )
                }
            }
        }
    }
}

@Composable
fun CountdownBadge(
    daysUntil: Int,
    accentTheme: AccentTheme,
    modifier: Modifier = Modifier,
) {
    val isDark = isSystemInDarkTheme()
    val palette = accentTheme.toPalette(isDark)
    val isToday = daysUntil == 0
    val isSoon = daysUntil in 1..7

    val bgColor = when {
        isToday -> palette.accent
        isSoon -> palette.softBadge
        else -> MaterialTheme.colorScheme.surfaceContainer
    }
    val textColor = when {
        isToday -> palette.onAccent
        isSoon -> palette.accent
        else -> MaterialTheme.colorScheme.onSurfaceVariant
    }

    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(50),
        color = bgColor,
    ) {
        Text(
            text = when (daysUntil) {
                0 -> "TODAY!"
                1 -> "1 day left"
                else -> "$daysUntil days"
            },
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
            color = textColor,
        )
    }
}

@Composable
fun AlarmStatusPill(
    enabled: Boolean,
    timeText: String,
    accentTheme: AccentTheme,
    modifier: Modifier = Modifier,
) {
    val isDark = isSystemInDarkTheme()
    val palette = accentTheme.toPalette(isDark)
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(50),
        color = if (enabled) palette.softBadge else MaterialTheme.colorScheme.surfaceContainer,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Icon(
                imageVector = Icons.Rounded.NotificationsActive,
                contentDescription = null,
                tint = if (enabled) palette.accent else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(14.dp),
            )
            Text(
                text = if (enabled) timeText else "Muted",
                style = MaterialTheme.typography.labelSmall,
                color = if (enabled) palette.accent else MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
fun SectionHeader(
    title: String,
    subtitle: String? = null,
    modifier: Modifier = Modifier,
    action: (@Composable () -> Unit)? = null,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onBackground,
            )
            if (!subtitle.isNullOrBlank()) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        action?.invoke()
    }
}

@Composable
fun StationeryEmptyState(
    imageRes: Int,
    title: String,
    message: String,
    ctaLabel: String? = null,
    onCtaClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Image(
            painter = painterResource(id = imageRes),
            contentDescription = title,
            modifier = Modifier
                .fillMaxWidth(0.78f)
                .clip(RoundedCornerShape(24.dp)),
            contentScale = ContentScale.Crop,
        )
        Spacer(Modifier.height(16.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.onBackground,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(6.dp))
        Text(
            text = message,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
        if (!ctaLabel.isNullOrBlank() && onCtaClick != null) {
            Spacer(Modifier.height(16.dp))
            Button(
                onClick = onCtaClick,
                shape = RoundedCornerShape(50),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
            ) {
                Text(text = ctaLabel, modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp))
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AlarmOffsetChipGroup(
    selectedOffsets: List<Long>,
    onToggleOffset: (Long) -> Unit,
    modifier: Modifier = Modifier,
) {
    FlowRow(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        FieldLimits.ALLOWED_ALARM_OFFSETS.forEach { offset ->
            val selected = offset in selectedOffsets
            FilterChip(
                selected = selected,
                onClick = { onToggleOffset(offset) },
                label = { Text(BirthdayUtils.offsetLabel(offset.toInt())) },
                shape = RoundedCornerShape(50),
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                    selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer,
                ),
            )
        }
    }
}

private data class ConfettiParticle(
    val startXFraction: Float,
    val startYFraction: Float,
    val angleRad: Float,
    val speed: Float,
    val sizeDp: Float,
    val rotationSpeed: Float,
    val color: Color,
    val isCircle: Boolean,
)

@Composable
fun ConfettiBurstOverlay(
    triggerId: Int,
    modifier: Modifier = Modifier,
) {
    if (triggerId == 0) return
    val progress = remember(triggerId) { Animatable(0f) }
    val activeStyle = LocalWishbookStyle.current
    val colors = remember(activeStyle) { activeStyle.confettiColors() }
    val particles = remember(triggerId) {
        val rng = Random(triggerId * 997)
        List(56) {
            ConfettiParticle(
                startXFraction = 0.25f + rng.nextFloat() * 0.5f,
                startYFraction = 0.20f + rng.nextFloat() * 0.12f,
                angleRad = (rng.nextFloat() * 2f * Math.PI).toFloat(),
                speed = 240f + rng.nextFloat() * 380f,
                sizeDp = 6f + rng.nextFloat() * 7f,
                rotationSpeed = (rng.nextFloat() - 0.5f) * 720f,
                color = colors[rng.nextInt(colors.size)],
                isCircle = rng.nextBoolean(),
            )
        }
    }

    LaunchedEffect(triggerId) {
        progress.snapTo(0f)
        progress.animateTo(1f, animationSpec = tween(durationMillis = 1500, easing = LinearEasing))
    }

    val t = progress.value
    if (t >= 1f) return

    Canvas(modifier = modifier.fillMaxSize()) {
        val alpha = (1f - t).coerceIn(0f, 1f)
        particles.forEach { p ->
            val x = size.width * p.startXFraction + cos(p.angleRad) * p.speed * t
            val y = size.height * p.startYFraction + sin(p.angleRad) * p.speed * 0.65f * t + 680f * t * t
            val px = p.sizeDp.dp.toPx()
            if (p.isCircle) {
                drawCircle(
                    color = p.color.copy(alpha = alpha),
                    radius = px * 0.5f,
                    center = Offset(x, y),
                )
            } else {
                rotate(degrees = p.rotationSpeed * t, pivot = Offset(x, y)) {
                    drawRoundRect(
                        color = p.color.copy(alpha = alpha),
                        topLeft = Offset(x - px * 0.6f, y - px * 0.35f),
                        size = Size(px * 1.2f, px * 0.7f),
                        cornerRadius = CornerRadius(3f, 3f),
                    )
                }
            }
        }
    }
}

@Composable
fun AccentColorSwatchRow(
    selected: AccentTheme,
    onSelect: (AccentTheme) -> Unit,
    modifier: Modifier = Modifier,
) {
    val isDark = isSystemInDarkTheme()
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        AccentTheme.entries.forEach { theme ->
            val palette = theme.toPalette(isDark)
            val isSelected = theme == selected
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .clickable { onSelect(theme) },
                contentAlignment = Alignment.Center,
            ) {
                Box(
                    modifier = Modifier
                        .size(if (isSelected) 36.dp else 30.dp)
                        .clip(CircleShape)
                        .background(palette.accent)
                        .border(
                            width = if (isSelected) 3.dp else 1.5.dp,
                            color = if (isSelected) MaterialTheme.colorScheme.onBackground else palette.softBadge,
                            shape = CircleShape,
                        )
                )
            }
        }
    }
}

/** Desaturates warm coral artwork smoothly for silver/neutral or navy/steel themes. */
fun styleArtworkColorFilter(style: WishbookStyle): ColorFilter? = when (style) {
    WishbookStyle.FEMALE -> null
    WishbookStyle.NEUTRAL -> {
        val matrix = ColorMatrix().apply { setToSaturation(0.08f) }
        ColorFilter.colorMatrix(matrix)
    }
    WishbookStyle.MALE -> {
        val matrix = ColorMatrix().apply { setToSaturation(0.22f) }
        ColorFilter.colorMatrix(matrix)
    }
}

@Composable
fun ThemeStyleSelector(
    selected: WishbookStyle,
    onSelect: (WishbookStyle) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        WishbookStyle.entries.forEach { style ->
            val isSelected = style == selected
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onSelect(style) }
                    .testTag("theme_option_${style.storageKey.lowercase()}"),
                shape = RoundedCornerShape(18.dp),
                color = if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainerLow,
                border = BorderStroke(
                    width = if (isSelected) 2.dp else 1.dp,
                    color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
                ),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Box(modifier = Modifier.width(42.dp).height(28.dp)) {
                        Box(
                            modifier = Modifier
                                .size(26.dp)
                                .clip(CircleShape)
                                .background(style.previewBg)
                                .border(1.dp, MaterialTheme.colorScheme.outlineVariant, CircleShape)
                                .align(Alignment.CenterStart)
                        )
                        Box(
                            modifier = Modifier
                                .size(26.dp)
                                .clip(CircleShape)
                                .background(style.previewPrimary)
                                .border(1.5.dp, MaterialTheme.colorScheme.surface, CircleShape)
                                .align(Alignment.CenterEnd)
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = style.label,
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            text = style.subtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    if (isSelected) {
                        Icon(
                            imageVector = Icons.Rounded.CheckCircle,
                            contentDescription = "Selected theme",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(22.dp),
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ThemeStyleCompactRow(
    selected: WishbookStyle,
    onSelect: (WishbookStyle) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        WishbookStyle.entries.forEach { style ->
            val isSelected = style == selected
            Surface(
                modifier = Modifier
                    .weight(1f)
                    .clickable { onSelect(style) }
                    .testTag("auth_theme_${style.storageKey.lowercase()}"),
                shape = RoundedCornerShape(16.dp),
                color = if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface,
                border = BorderStroke(
                    width = if (isSelected) 1.8.dp else 1.dp,
                    color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
                ),
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(5.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(22.dp)
                            .clip(CircleShape)
                            .background(style.previewPrimary)
                            .border(2.dp, style.previewBg, CircleShape)
                    )
                    Text(
                        text = style.shortLabel,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                        ),
                        color = if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ThemeStyleSheet(
    selected: WishbookStyle,
    onSelect: (WishbookStyle) -> Unit,
    onDismiss: () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.background,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                text = "App Color Style",
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onBackground,
            )
            Text(
                text = "Pick the look that feels most like you.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            ThemeStyleSelector(
                selected = selected,
                onSelect = { style ->
                    onSelect(style)
                    onDismiss()
                },
            )
        }
    }
}

