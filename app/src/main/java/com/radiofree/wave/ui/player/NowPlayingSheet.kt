package com.radiofree.wave.ui.player

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.radiofree.wave.domain.model.PlaybackStatus
import com.radiofree.wave.ui.components.StationAvatar
import com.radiofree.wave.ui.theme.LocalRadioFreeColors

/**
 * Painel expandido stateless com controles completos e histórico de faixas ICY.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NowPlayingSheet(
    uiState: PlayerUiState,
    onDismiss: () -> Unit,
    onTogglePlayPause: () -> Unit,
    onStopAndClear: () -> Unit,
    onRetry: () -> Unit,
    onToggleTrackHistoryExpanded: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val station = uiState.currentStation ?: return
    val extraColors = LocalRadioFreeColors.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val isPlayingOrBuffering = uiState.status == PlaybackStatus.PLAYING ||
        uiState.status == PlaybackStatus.BUFFERING

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surfaceVariant,
        modifier = modifier,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 24.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            StationAvatar(
                name = station.name,
                imageUrl = station.favicon,
                size = 108.dp,
            )

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = station.name,
                style = MaterialTheme.typography.headlineSmall,
                textAlign = TextAlign.Center,
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = station.technicalSubtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )

            if (uiState.status == PlaybackStatus.ERROR && !uiState.errorMessage.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(14.dp))
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.errorContainer,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Text(
                            text = uiState.errorMessage,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onErrorContainer,
                            textAlign = TextAlign.Center,
                        )
                        OutlinedButton(onClick = onRetry) {
                            Text("Tentar novamente")
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            Row(
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Button(
                    onClick = onTogglePlayPause,
                    shape = RoundedCornerShape(50),
                ) {
                    if (uiState.status == PlaybackStatus.BUFFERING) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            strokeWidth = 2.dp,
                            color = MaterialTheme.colorScheme.onPrimary,
                        )
                    } else {
                        Icon(
                            imageVector = if (isPlayingOrBuffering) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                            contentDescription = null,
                        )
                    }
                    Spacer(modifier = Modifier.size(8.dp))
                    Text(
                        text = when (uiState.status) {
                            PlaybackStatus.BUFFERING -> "Conectando…"
                            PlaybackStatus.PLAYING -> "Pausar"
                            else -> "Reproduzir"
                        },
                    )
                }

                FilledTonalIconButton(onClick = onStopAndClear) {
                    Icon(
                        imageVector = Icons.Filled.Stop,
                        contentDescription = "Parar reprodução",
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))
            HorizontalDivider(color = extraColors.border, thickness = 1.dp)
            Spacer(modifier = Modifier.height(12.dp))

            if (uiState.trackHistory.isEmpty()) {
                Text(
                    text = "Músicas identificadas pelos metadados do stream (ICY/Shoutcast) aparecem aqui. Streams HLS ou sem metadados podem ficar vazios.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                )
            } else {
                val visibleTracks = if (uiState.isTrackHistoryExpanded) {
                    uiState.trackHistory
                } else {
                    uiState.trackHistory.take(1)
                }

                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 220.dp),
                ) {
                    items(visibleTracks) { track ->
                        Column(modifier = Modifier.fillMaxWidth()) {
                            Text(
                                text = track,
                                style = MaterialTheme.typography.bodyMedium,
                                modifier = Modifier.padding(vertical = 8.dp),
                            )
                            HorizontalDivider(
                                color = extraColors.border.copy(alpha = 0.5f),
                                thickness = 0.5.dp,
                            )
                        }
                    }
                }

                if (uiState.trackHistory.size > 1) {
                    Spacer(modifier = Modifier.height(4.dp))
                    TextButton(onClick = onToggleTrackHistoryExpanded) {
                        Text(if (uiState.isTrackHistoryExpanded) "Exibir menos" else "Exibir mais")
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}
