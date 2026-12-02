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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.compose.SubcomposeAsyncImage
import com.radiofree.wave.ui.theme.LocalRadioFreeColors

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

@Composable
fun StationAvatar(
    name: String?,
    imageUrl: String?,
    modifier: Modifier = Modifier,
    size: Dp = 44.dp,
) {
    val extraColors = LocalRadioFreeColors.current
    val shape = RoundedCornerShape(10.dp)
    val cleanUrl = imageUrl?.trim()?.takeIf { it.isNotEmpty() }

    Box(
        modifier = modifier
            .size(size)
            .clip(shape)
            .background(extraColors.stationIconBg)
            .border(1.dp, extraColors.border, shape),
        contentAlignment = Alignment.Center,
    ) {
        if (cleanUrl != null) {
            SubcomposeAsyncImage(
                model = cleanUrl,
                contentDescription = name,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
                loading = {
                    StationInitialsFallback(name = name)
                },
                error = {
                    StationInitialsFallback(name = name)
                },
            )
        } else {
            StationInitialsFallback(name = name)
        }
    }
}

@Composable
private fun StationInitialsFallback(name: String?) {
    val extraColors = LocalRadioFreeColors.current
    Text(
        text = computeStationInitials(name),
        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
        color = extraColors.stationFallbackText,
        maxLines = 1,
    )
}
