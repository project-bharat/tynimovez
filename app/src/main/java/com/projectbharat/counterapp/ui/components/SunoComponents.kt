package com.projectbharat.counterapp.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.RadioButtonChecked
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.projectbharat.counterapp.ui.theme.BilanTheme
import kotlin.math.sin

enum class AppDestination {
    TRACK,
    TIMELINE,
    CARE,
    HISTORY,
    MORE,
    REMINDERS,
    BACKUP
}

@Composable
fun AuraBackdrop(
    modifier: Modifier = Modifier,
    intensity: Float = 1f,
    active: Boolean = false
) {
    val palette = BilanTheme.palette
    val transition = rememberInfiniteTransition(label = "auraBreath")
    val drift by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = if (active) 3600 else 7200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "auraDrift"
    )
    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        val baseAlpha = (if (palette.isDark) 0.30f else 0.14f) * intensity * (0.90f + drift * 0.18f)

        // Warm magenta-rose glow upper-right
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(palette.auraPink.copy(alpha = baseAlpha), Color.Transparent),
                center = Offset(w * (0.76f - drift * 0.08f), h * (0.20f + drift * 0.04f)),
                radius = w * 0.82f
            ),
            center = Offset(w * (0.76f - drift * 0.08f), h * (0.20f + drift * 0.04f)),
            radius = w * 0.82f
        )

        // Amber-orange listening-room aura lower-left
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(palette.auraOrange.copy(alpha = baseAlpha * 0.85f), Color.Transparent),
                center = Offset(w * (0.22f + drift * 0.09f), h * (0.34f - drift * 0.05f)),
                radius = w * 0.78f
            ),
            center = Offset(w * (0.22f + drift * 0.09f), h * (0.34f - drift * 0.05f)),
            radius = w * 0.78f
        )

        // Soft gold crest behind focal orb
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(palette.auraGold.copy(alpha = baseAlpha * 0.45f), Color.Transparent),
                center = Offset(w * 0.50f, h * 0.12f),
                radius = w * 0.65f
            ),
            center = Offset(w * 0.50f, h * 0.12f),
            radius = w * 0.65f
        )
    }
}

@Composable
fun SunoCard(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(24.dp),
    containerColor: Color = BilanTheme.palette.surface,
    borderColor: Color = BilanTheme.palette.hairline,
    contentPadding: PaddingValues = PaddingValues(18.dp),
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val clickModifier = if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier
    Surface(
        modifier = modifier.clip(shape).then(clickModifier),
        shape = shape,
        color = containerColor,
        border = BorderStroke(1.dp, borderColor),
        tonalElevation = 0.dp,
        shadowElevation = 0.dp
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(contentPadding),
            content = content
        )
    }
}

@Composable
fun SunoPillButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    enabled: Boolean = true,
    height: Dp = 48.dp,
    containerColor: Color = BilanTheme.palette.primaryPill,
    contentColor: Color = BilanTheme.palette.onPrimaryPill,
    border: BorderStroke? = null
) {
    val alpha = if (enabled) 1f else 0.42f
    Surface(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier.height(height),
        shape = CircleShape,
        color = containerColor.copy(alpha = containerColor.alpha * alpha),
        contentColor = contentColor.copy(alpha = alpha),
        border = border
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 22.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            if (icon != null) {
                Icon(icon, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
            }
            Text(
                text = text,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun SunoAuraPillButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    enabled: Boolean = true,
    height: Dp = 48.dp
) {
    val palette = BilanTheme.palette
    val alpha = if (enabled) 1f else 0.45f
    Box(
        modifier = modifier
            .height(height)
            .clip(CircleShape)
            .background(palette.auraBrush, CircleShape)
            .clickable(enabled = enabled, role = Role.Button, onClick = onClick)
            .padding(horizontal = 22.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            if (icon != null) {
                Icon(
                    icon,
                    contentDescription = null,
                    tint = Color.White.copy(alpha = alpha),
                    modifier = Modifier.size(18.dp)
                )
                Spacer(Modifier.width(8.dp))
            }
            Text(
                text = text,
                color = Color.White.copy(alpha = alpha),
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun SunoSecondaryPillButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    enabled: Boolean = true,
    height: Dp = 44.dp
) {
    val palette = BilanTheme.palette
    SunoPillButton(
        text = text,
        onClick = onClick,
        modifier = modifier,
        icon = icon,
        enabled = enabled,
        height = height,
        containerColor = palette.surfaceRaised,
        contentColor = palette.ink,
        border = BorderStroke(1.dp, palette.hairlineStrong)
    )
}

@Composable
fun SunoGhostPillButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    enabled: Boolean = true,
    height: Dp = 40.dp
) {
    val palette = BilanTheme.palette
    SunoPillButton(
        text = text,
        onClick = onClick,
        modifier = modifier,
        icon = icon,
        enabled = enabled,
        height = height,
        containerColor = Color.Transparent,
        contentColor = palette.ink,
        border = BorderStroke(1.dp, palette.hairlineStrong)
    )
}

@Composable
fun SunoStatusBadge(
    text: String,
    color: Color,
    backgroundColor: Color,
    modifier: Modifier = Modifier,
    showDot: Boolean = false
) {
    Row(
        modifier = modifier
            .clip(CircleShape)
            .background(backgroundColor)
            .padding(horizontal = 10.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        if (showDot) {
            Box(Modifier.size(6.dp).clip(CircleShape).background(color))
        }
        Text(
            text = text,
            color = color,
            style = MaterialTheme.typography.labelSmall.copy(
                fontSize = 10.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 0.5.sp
            ),
            maxLines = 1
        )
    }
}

@Composable
fun SunoWaveformMeter(
    active: Boolean,
    modifier: Modifier = Modifier,
    barCount: Int = 22
) {
    val palette = BilanTheme.palette
    val transition = rememberInfiniteTransition(label = "waveform")
    val phase by transition.animateFloat(
        initialValue = 0f,
        targetValue = (Math.PI * 2.0).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "wavePhase"
    )
    Canvas(modifier = modifier.height(26.dp)) {
        val gap = size.width / barCount
        val barWidth = (gap * 0.48f).coerceAtLeast(3f)
        val centerY = size.height / 2f
        for (i in 0 until barCount) {
            val normalized = i.toFloat() / barCount.coerceAtLeast(1)
            val envelope = sin(normalized * Math.PI).toFloat().coerceAtLeast(0.18f)
            val wave = if (active) {
                0.35f + 0.65f * ((sin(phase + i * 0.72f) + 1f) * 0.5f)
            } else {
                0.18f
            }
            val h = (size.height * envelope * wave).coerceAtLeast(4f)
            val x = i * gap + (gap - barWidth) / 2f
            val brush = if (active) palette.auraBrush else Brush.linearGradient(
                listOf(palette.inkDim.copy(alpha = 0.5f), palette.inkDim.copy(alpha = 0.5f))
            )
            drawRoundRect(
                brush = brush,
                topLeft = Offset(x, centerY - h / 2f),
                size = Size(barWidth, h),
                cornerRadius = CornerRadius(barWidth / 2f, barWidth / 2f)
            )
        }
    }
}

@Composable
fun <T> SunoSegmentedControl(
    options: List<Pair<T, String>>,
    selected: T,
    onSelect: (T) -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = BilanTheme.palette
    Row(
        modifier = modifier
            .clip(CircleShape)
            .background(palette.surface)
            .border(1.dp, palette.hairline, CircleShape)
            .padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        options.forEach { (value, label) ->
            val isSelected = value == selected
            val bg by animateColorAsState(
                targetValue = if (isSelected) palette.primaryPill else Color.Transparent,
                animationSpec = tween(180),
                label = "segBg"
            )
            val fg by animateColorAsState(
                targetValue = if (isSelected) palette.onPrimaryPill else palette.inkMuted,
                animationSpec = tween(180),
                label = "segFg"
            )
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(36.dp)
                    .clip(CircleShape)
                    .background(bg)
                    .clickable(role = Role.Tab) { onSelect(value) },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = label,
                    color = fg,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
fun SunoSectionHeader(
    title: String,
    modifier: Modifier = Modifier,
    trailing: (@Composable () -> Unit)? = null
) {
    val palette = BilanTheme.palette
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title.uppercase(),
            color = palette.inkMuted,
            style = MaterialTheme.typography.labelSmall.copy(
                letterSpacing = 1.1.sp,
                fontWeight = FontWeight.SemiBold
            )
        )
        trailing?.invoke()
    }
}

@Composable
fun FloatingPillNavBar(
    current: AppDestination,
    english: Boolean,
    sessionActive: Boolean,
    voiceActive: Boolean,
    onSelect: (AppDestination) -> Unit,
    onCenterAction: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = BilanTheme.palette
    val resolvedTab = when (current) {
        AppDestination.REMINDERS, AppDestination.BACKUP -> AppDestination.MORE
        else -> current
    }
    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            modifier = Modifier.fillMaxWidth().height(68.dp),
            shape = CircleShape,
            color = palette.navSurface,
            border = BorderStroke(1.dp, palette.hairlineStrong.copy(alpha = 0.7f)),
            shadowElevation = 0.dp,
            tonalElevation = 0.dp
        ) {
            Row(
                modifier = Modifier.fillMaxSize().padding(horizontal = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                NavPillItem(
                    icon = Icons.Default.RadioButtonChecked,
                    label = if (english) "Track" else "मोजणी",
                    selected = resolvedTab == AppDestination.TRACK,
                    modifier = Modifier.weight(1f),
                    onClick = { onSelect(AppDestination.TRACK) }
                )
                NavPillItem(
                    icon = Icons.Default.CalendarMonth,
                    label = if (english) "Timeline" else "कालरेषा",
                    selected = resolvedTab == AppDestination.TIMELINE,
                    modifier = Modifier.weight(1f),
                    onClick = { onSelect(AppDestination.TIMELINE) }
                )

                // Suno-style glowing center action pill
                Box(
                    modifier = Modifier
                        .padding(horizontal = 6.dp)
                        .size(width = 56.dp, height = 48.dp)
                        .clip(CircleShape)
                        .background(palette.auraBrush, CircleShape)
                        .border(
                            width = 1.dp,
                            color = Color.White.copy(alpha = 0.25f),
                            shape = CircleShape
                        )
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            role = Role.Button,
                            onClick = onCenterAction
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = when {
                            voiceActive -> Icons.Default.GraphicEq
                            sessionActive -> Icons.Default.Add
                            else -> Icons.Default.Mic
                        },
                        contentDescription = when {
                            voiceActive -> if (english) "Stop voice counting" else "आवाज मोजणी बंद करा"
                            sessionActive -> if (english) "Add movement" else "हालचाल जोडा"
                            else -> if (english) "Start session" else "सत्र सुरू करा"
                        },
                        tint = Color.White,
                        modifier = Modifier.size(24.dp)
                    )
                }

                NavPillItem(
                    icon = Icons.Default.FavoriteBorder,
                    label = if (english) "Care" else "काळजी",
                    selected = resolvedTab == AppDestination.CARE,
                    modifier = Modifier.weight(1f),
                    onClick = { onSelect(AppDestination.CARE) }
                )
                NavPillItem(
                    icon = Icons.Default.BarChart,
                    label = if (english) "History" else "इतिहास",
                    selected = resolvedTab == AppDestination.HISTORY,
                    modifier = Modifier.weight(1f),
                    onClick = { onSelect(AppDestination.HISTORY) }
                )
            }
        }
    }
}

@Composable
private fun NavPillItem(
    icon: ImageVector,
    label: String,
    selected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val palette = BilanTheme.palette
    val tint by animateColorAsState(
        targetValue = if (selected) palette.ink else palette.inkDim,
        animationSpec = tween(160),
        label = "navTint"
    )
    Column(
        modifier = modifier
            .height(52.dp)
            .clip(CircleShape)
            .clickable(role = Role.Tab, onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(icon, contentDescription = label, tint = tint, modifier = Modifier.size(20.dp))
        Spacer(Modifier.height(2.dp))
        Text(
            text = label,
            color = tint,
            style = MaterialTheme.typography.labelSmall.copy(
                fontSize = 10.sp,
                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium
            ),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun GlassCircleIconButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    size: Dp = 40.dp
) {
    val palette = BilanTheme.palette
    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(palette.surface)
            .border(1.dp, palette.hairline, CircleShape)
            .clickable(enabled = enabled, role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = palette.ink.copy(alpha = if (enabled) 1f else 0.35f),
            modifier = Modifier.size(18.dp)
        )
    }
}

@Composable
fun ScreenScaffoldHeader(
    title: String,
    subtitle: String? = null,
    onBack: (() -> Unit)? = null,
    trailing: (@Composable BoxScope.() -> Unit)? = null
) {
    val palette = BilanTheme.palette
    Row(
        modifier = Modifier.fillMaxWidth().padding(bottom = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (onBack != null) {
            GlassCircleIconButton(
                icon = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = "Back",
                onClick = onBack
            )
            Spacer(Modifier.width(12.dp))
        }
        Column(Modifier.weight(1f)) {
            Text(
                text = title,
                color = palette.ink,
                style = MaterialTheme.typography.headlineLarge
            )
            if (!subtitle.isNullOrBlank()) {
                Text(
                    text = subtitle,
                    color = palette.inkMuted,
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.padding(top = 2.dp)
                )
            }
        }
        if (trailing != null) {
            Box(content = trailing)
        }
    }
}
