package com.radiofree.wave.ui.player

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.radiofree.wave.domain.model.PlaybackStatus
import com.radiofree.wave.ui.components.HardwareIconButton
import com.radiofree.wave.ui.components.StationAvatar
import com.radiofree.wave.ui.theme.LocalRadioFreeColors

/**
 * Barra de mini-player stateless exibida quando há estação ativa.
 */
@Composable
fun MiniPlayerBar(
    uiState: PlayerUiState,
    onOpenSheet: () -> Unit,
    onTogglePlayPause: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val station = uiState.currentStation ?: return
    val extraColors = LocalRadioFreeColors.current

    val secondaryText = when {
        uiState.status == PlaybackStatus.ERROR && !uiState.errorMessage.isNullOrBlank() ->
            uiState.errorMessage

        uiState.trackHistory.isNotEmpty() ->
            uiState.trackHistory.first()

        else -> station.technicalSubtitle
    }

    val isPlayingOrBuffering = uiState.status == PlaybackStatus.PLAYING ||
        uiState.status == PlaybackStatus.BUFFERING

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(
                Brush.verticalGradient(
                    listOf(extraColors.panelTop, extraColors.panelMid, extraColors.panelBottom),
                ),
            )
            .navigationBarsPadding(),
    ) {
        HorizontalDivider(color = extraColors.border, thickness = 1.dp)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = onOpenSheet)
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            StationAvatar(
                name = station.name,
                imageUrl = station.favicon,
                size = 46.dp,
            )

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = station.name,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = secondaryText,
                    style = MaterialTheme.typography.bodySmall,
                    color = if (uiState.status == PlaybackStatus.ERROR) {
                        MaterialTheme.colorScheme.error
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    },
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            if (uiState.status == PlaybackStatus.BUFFERING) {
                CircularProgressIndicator(
                    modifier = Modifier.size(22.dp),
                    strokeWidth = 2.dp,
                    color = MaterialTheme.colorScheme.primary,
                )
            }

            HardwareIconButton(
                imageVector = if (isPlayingOrBuffering) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                contentDescription = if (isPlayingOrBuffering) "Pausar" else "Reproduzir",
                onClick = onTogglePlayPause,
                size = 44.dp,
                iconSize = 22.dp,
                iconTint = MaterialTheme.colorScheme.primary,
            )
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(3.dp)
                .background(
                    Brush.horizontalGradient(
                        listOf(MaterialTheme.colorScheme.secondary, MaterialTheme.colorScheme.primary),
                    ),
                ),
        )
    }
}
