package com.radiofree.wave.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.SubcomposeAsyncImage

/**
 * Calcula até 2 iniciais a partir do nome da estação, replicando StationIcon.razor.
 */
fun computeStationInitials(name: String?): String {
    val trimmed = name.orEmpty().trim()
    if (trimmed.isEmpty()) return "?"

    val parts = trimmed.split(Regex("\\s+")).filter { it.isNotEmpty() }
    if (parts.size >= 2) {
        val c1 = parts[0].firstOrNull { it.isLetterOrDigit() } ?: '?'
        val c2 = parts[1].firstOrNull { it.isLetterOrDigit() } ?: '?'
        return "$c1$c2".uppercase()
    }

    val letters = trimmed.filter { it.isLetterOrDigit() }.take(2)
    return if (letters.isEmpty()) "?" else letters.uppercase()
}

private val StationAccentPalette = listOf(
    Color(0xFFFF8A3D),
    Color(0xFF8C6BFF),
    Color(0xFF5C8BFF),
    Color(0xFF3FB6C9),
    Color(0xFFFF6B8A),
    Color(0xFFFFB15C),
)

private fun stationAccent(name: String?): Color {
    val hash = name.orEmpty().trim().lowercase().hashCode() and 0x7fffffff
    return StationAccentPalette[hash % StationAccentPalette.size]
}

@Composable
fun StationAvatar(
    name: String?,
    imageUrl: String?,
    modifier: Modifier = Modifier,
    size: Dp = 44.dp,
) {
    val cleanUrl = imageUrl?.trim()?.takeIf { it.isNotEmpty() }
    val accent = stationAccent(name)
    val top = lerp(accent, Color.White, 0.22f)
    val bottom = lerp(accent, Color(0xFF161C26), 0.58f)
    val shape = RoundedCornerShape(size * 0.24f)

    Box(
        modifier = modifier
            .size(size)
            .shadow(4.dp, shape)
            .clip(shape)
            .background(Brush.verticalGradient(listOf(top, accent, bottom)))
            .border(1.dp, Color.White.copy(alpha = 0.28f), shape),
        contentAlignment = Alignment.Center,
    ) {
        if (cleanUrl != null) {
            SubcomposeAsyncImage(
                model = cleanUrl,
                contentDescription = name,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
                loading = { StationInitialsFallback(name = name, size = size) },
                error = { StationInitialsFallback(name = name, size = size) },
            )
        } else {
            StationInitialsFallback(name = name, size = size)
        }
    }
}

@Composable
private fun StationInitialsFallback(name: String?, size: Dp) {
    val style = MaterialTheme.typography.labelMedium.copy(
        fontSize = (size.value * 0.33f).sp,
        lineHeight = (size.value * 0.40f).sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = 0.5.sp,
        shadow = Shadow(
            color = Color.Black.copy(alpha = 0.45f),
            offset = Offset(0f, 1.5f),
            blurRadius = 2f,
        ),
    )
    Text(
        text = computeStationInitials(name),
        style = style,
        color = Color(0xFFFFFBF5),
        maxLines = 1,
        overflow = TextOverflow.Clip,
    )
}
