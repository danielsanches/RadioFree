package com.radiofree.wave.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextFieldColors
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.radiofree.wave.ui.theme.LocalRadioFreeColors
import kotlin.math.PI
import kotlin.math.sin

@Composable
fun hardwarePanelBrush(): Brush {
    val colors = LocalRadioFreeColors.current
    return Brush.verticalGradient(listOf(colors.panelTop, colors.panelMid, colors.panelBottom))
}

@Composable
fun HardwareCard(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(20.dp),
    highlight: Boolean = false,
    highlightColor: Color = MaterialTheme.colorScheme.primary,
    onClick: (() -> Unit)? = null,
    content: @Composable BoxScope.() -> Unit,
) {
    val colors = LocalRadioFreeColors.current
    val borderColor = if (highlight) highlightColor else colors.border
    val borderWidth = if (highlight) 1.5.dp else 1.dp
    var base = modifier
        .shadow(if (highlight) 8.dp else 4.dp, shape)
        .clip(shape)
        .background(hardwarePanelBrush())
    if (onClick != null) {
        base = base.clickable(role = Role.Button, onClick = onClick)
    }
    base = base.border(borderWidth, borderColor, shape)
    Box(modifier = base, content = content)
}

@Composable
fun HardwareIconButton(
    imageVector: ImageVector,
    contentDescription: String?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    size: Dp = 40.dp,
    iconSize: Dp = size * 0.5f,
    iconTint: Color = MaterialTheme.colorScheme.onSurface,
    enabled: Boolean = true,
    accentRing: Color? = null,
    loading: Boolean = false,
) {
    val colors = LocalRadioFreeColors.current
    val shape = CircleShape
    val ring = accentRing ?: colors.border
    Box(
        modifier = modifier
            .size(size)
            .shadow(if (enabled) 4.dp else 0.dp, shape)
            .clip(shape)
            .background(Brush.verticalGradient(listOf(colors.metalTop, colors.metalMid, colors.metalBottom)))
            .border(if (accentRing != null) 1.5.dp else 1.dp, ring, shape)
            .clickable(enabled = enabled, role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        if (loading) {
            CircularProgressIndicator(
                modifier = Modifier.size(iconSize),
                strokeWidth = 2.dp,
                color = iconTint,
            )
        } else {
            Icon(
                imageVector = imageVector,
                contentDescription = contentDescription,
                tint = if (enabled) iconTint else iconTint.copy(alpha = 0.38f),
                modifier = Modifier.size(iconSize),
            )
        }
    }
}

@Composable
fun GradientButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    height: Dp = 48.dp,
) {
    val shape = RoundedCornerShape(16.dp)
    val primary = MaterialTheme.colorScheme.primary
    val alpha = if (enabled) 1f else 0.45f
    val top = androidx.compose.ui.graphics.lerp(primary, Color.White, 0.12f)
    val bottom = androidx.compose.ui.graphics.lerp(primary, Color.Black, 0.18f)
    Box(
        modifier = modifier
            .height(height)
            .shadow(if (enabled) 6.dp else 0.dp, shape)
            .clip(shape)
            .background(
                Brush.verticalGradient(
                    listOf(top.copy(alpha = alpha), primary.copy(alpha = alpha), bottom.copy(alpha = alpha)),
                ),
            )
            .border(1.dp, Color.White.copy(alpha = 0.26f * alpha), shape)
            .clickable(enabled = enabled, role = Role.Button, onClick = onClick)
            .padding(horizontal = 12.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.titleMedium,
            color = Color(0xFF24140A).copy(alpha = if (enabled) 1f else 0.6f),
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
        )
    }
}

enum class HardwareButtonStyle { Secondary, Ghost }

@Composable
fun HardwareButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    style: HardwareButtonStyle = HardwareButtonStyle.Secondary,
    height: Dp = 48.dp,
) {
    val colors = LocalRadioFreeColors.current
    val shape = RoundedCornerShape(16.dp)
    val brush = if (style == HardwareButtonStyle.Secondary) {
        Brush.verticalGradient(listOf(colors.metalTop, colors.metalMid, colors.metalBottom))
    } else {
        Brush.verticalGradient(listOf(colors.recessed, colors.recessed))
    }
    Box(
        modifier = modifier
            .height(height)
            .shadow(if (enabled && style == HardwareButtonStyle.Secondary) 4.dp else 0.dp, shape)
            .clip(shape)
            .background(brush)
            .border(1.dp, colors.border, shape)
            .clickable(enabled = enabled, role = Role.Button, onClick = onClick)
            .padding(horizontal = 10.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = if (enabled) 1f else 0.4f),
            maxLines = 1,
        )
    }
}

@Composable
fun LedDot(
    color: Color,
    modifier: Modifier = Modifier,
    size: Dp = 8.dp,
) {
    Box(
        modifier = modifier
            .size(size)
            .shadow(6.dp, CircleShape, ambientColor = color, spotColor = color)
            .background(
                Brush.radialGradient(
                    listOf(
                        Color.White.copy(alpha = 0.9f),
                        color.copy(alpha = 0.95f),
                        color.copy(alpha = 0.55f),
                    ),
                ),
                CircleShape,
            )
            .border(0.5.dp, Color.Black.copy(alpha = 0.35f), CircleShape),
    )
}

@Composable
fun EqualizerBars(
    modifier: Modifier = Modifier,
    color: Color = MaterialTheme.colorScheme.primary,
    altColor: Color = MaterialTheme.colorScheme.secondary,
    barCount: Int = 5,
    barWidth: Dp = 3.dp,
    gap: Dp = 2.dp,
) {
    val transition = rememberInfiniteTransition(label = "equalizer")
    val phase by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "equalizerPhase",
    )
    Canvas(modifier = modifier) {
        val bw = barWidth.toPx()
        val gp = gap.toPx()
        val total = barCount * bw + (barCount - 1) * gp
        val startX = (size.width - total) / 2f
        for (i in 0 until barCount) {
            val wave = (sin(phase * 2f * PI.toFloat() + i * 0.9f) * 0.5f) + 0.5f
            val fraction = 0.30f + 0.70f * wave
            val bh = size.height * fraction
            drawRoundRect(
                color = if (i % 2 == 0) color else altColor,
                topLeft = Offset(startX + i * (bw + gp), size.height - bh),
                size = Size(bw, bh),
                cornerRadius = CornerRadius(bw / 2f),
            )
        }
    }
}

@Composable
fun hardwareTextFieldColors(): TextFieldColors {
    val colors = LocalRadioFreeColors.current
    return OutlinedTextFieldDefaults.colors(
        focusedTextColor = MaterialTheme.colorScheme.onSurface,
        unfocusedTextColor = MaterialTheme.colorScheme.onSurface,
        disabledTextColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f),
        focusedContainerColor = colors.recessed,
        unfocusedContainerColor = colors.recessed,
        disabledContainerColor = colors.recessed,
        cursorColor = MaterialTheme.colorScheme.primary,
        focusedBorderColor = MaterialTheme.colorScheme.secondary,
        unfocusedBorderColor = colors.border,
        disabledBorderColor = colors.border.copy(alpha = 0.5f),
        focusedLabelColor = MaterialTheme.colorScheme.secondary,
        unfocusedLabelColor = MaterialTheme.colorScheme.onSurfaceVariant,
        focusedPlaceholderColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
        unfocusedPlaceholderColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
    )
}
