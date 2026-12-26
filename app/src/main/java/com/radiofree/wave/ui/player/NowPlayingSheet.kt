package com.radiofree.wave.ui.player

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.radiofree.wave.domain.model.PlaybackStatus
import com.radiofree.wave.playback.AudioSpectrumBus
import com.radiofree.wave.ui.components.EqualizerBars
import com.radiofree.wave.ui.components.HardwareButton
import com.radiofree.wave.ui.components.HardwareCard
import com.radiofree.wave.ui.components.HardwareIconButton
import com.radiofree.wave.ui.components.LedDot
import com.radiofree.wave.ui.components.SpectrumDisplay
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
    val isBuffering = uiState.status == PlaybackStatus.BUFFERING
    val spectrumBands by AudioSpectrumBus.bands.collectAsStateWithLifecycle()

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surfaceVariant,
        modifier = modifier,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
                .padding(horizontal = 20.dp)
                .padding(bottom = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 10.dp),
                contentAlignment = Alignment.Center,
            ) {
                Row(
                    modifier = Modifier.align(Alignment.CenterStart),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    LedDot(color = MaterialTheme.colorScheme.primary, size = 7.dp)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "AO VIVO",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = 1.5.sp,
                    )
                }
                Text(
                    text = "TOCANDO AGORA",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    letterSpacing = 2.5.sp,
                )
                HardwareIconButton(
                    imageVector = Icons.Filled.KeyboardArrowDown,
                    contentDescription = "Fechar",
                    onClick = onDismiss,
                    modifier = Modifier.align(Alignment.CenterEnd),
                    size = 34.dp,
                    iconSize = 20.dp,
                    iconTint = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            SpectrumDisplay(
                stationName = station.name,
                stationSubtitle = station.technicalSubtitle,
                bands = spectrumBands,
                isPlaying = uiState.status == PlaybackStatus.PLAYING,
            )

            Spacer(modifier = Modifier.height(14.dp))

            StationAvatar(
                name = station.name,
                imageUrl = station.favicon,
                size = 88.dp,
            )

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = station.name,
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center,
            )

            Spacer(modifier = Modifier.height(2.dp))

            Text(
                text = station.technicalSubtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )

            if (uiState.status == PlaybackStatus.ERROR && !uiState.errorMessage.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(12.dp))
                Surface(
                    shape = RoundedCornerShape(14.dp),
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
                        HardwareButton(
                            text = "Tentar novamente",
                            onClick = onRetry,
                            height = 40.dp,
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Row(
                horizontalArrangement = Arrangement.spacedBy(28.dp),
                verticalAlignment = Alignment.Top,
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    HardwareIconButton(
                        imageVector = if (isPlayingOrBuffering) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                        contentDescription = if (isPlayingOrBuffering) "Pausar" else "Reproduzir",
                        onClick = onTogglePlayPause,
                        size = 62.dp,
                        iconSize = 28.dp,
                        iconTint = MaterialTheme.colorScheme.onSurface,
                        loading = isBuffering,
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = when (uiState.status) {
                            PlaybackStatus.BUFFERING -> "CONECTANDO…"
                            PlaybackStatus.PLAYING -> "PAUSAR"
                            else -> "REPRODUZIR"
                        },
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = 2.sp,
                    )
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    HardwareIconButton(
                        imageVector = Icons.Filled.Stop,
                        contentDescription = "Parar reprodução",
                        onClick = onStopAndClear,
                        size = 62.dp,
                        iconSize = 26.dp,
                        iconTint = MaterialTheme.colorScheme.onSurface,
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "PARAR",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = 2.sp,
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
            HorizontalDivider(color = extraColors.border, thickness = 1.dp)
            Spacer(modifier = Modifier.height(14.dp))

            HardwareCard(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "HISTÓRICO DE FAIXAS",
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            letterSpacing = 2.sp,
                            modifier = Modifier.weight(1f),
                        )
                        if (uiState.trackHistory.isNotEmpty()) {
                            Text(
                                text = "${uiState.trackHistory.size} faixas",
                                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.85f),
                                style = MaterialTheme.typography.bodySmall,
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    HorizontalDivider(
                        color = extraColors.border.copy(alpha = 0.7f),
                        thickness = 1.dp,
                    )

                    if (uiState.trackHistory.isEmpty()) {
                        Text(
                            text = "Músicas identificadas pelos metadados do stream (ICY/Shoutcast) aparecem aqui. Streams HLS ou sem metadados podem ficar vazios.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 12.dp, horizontal = 4.dp),
                        )
                    } else {
                        val visibleTracks = if (uiState.isTrackHistoryExpanded) {
                            uiState.trackHistory
                        } else {
                            uiState.trackHistory.take(1)
                        }
                        val currentTrack = uiState.trackHistory.first()

                        LazyColumn(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(max = 220.dp),
                        ) {
                            items(visibleTracks) { track ->
                                val isCurrent = track == currentTrack
                                Column(modifier = Modifier.fillMaxWidth()) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        LedDot(
                                            color = if (isCurrent) {
                                                MaterialTheme.colorScheme.primary
                                            } else {
                                                extraColors.border
                                            },
                                            size = if (isCurrent) 7.dp else 6.dp,
                                        )
                                        Spacer(modifier = Modifier.width(10.dp))
                                        Text(
                                            text = track,
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontWeight = if (isCurrent) FontWeight.SemiBold else FontWeight.Normal,
                                            color = if (isCurrent) {
                                                MaterialTheme.colorScheme.onSurface
                                            } else {
                                                MaterialTheme.colorScheme.onSurfaceVariant
                                            },
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.weight(1f),
                                        )
                                        if (isCurrent) {
                                            Spacer(modifier = Modifier.width(8.dp))
                                            EqualizerBars(
                                                modifier = Modifier.size(width = 26.dp, height = 18.dp),
                                                barCount = 4,
                                                barWidth = 2.5.dp,
                                                gap = 2.dp,
                                            )
                                        }
                                    }
                                    HorizontalDivider(
                                        color = extraColors.border.copy(alpha = 0.5f),
                                        thickness = 0.5.dp,
                                    )
                                }
                            }
                        }

                        if (uiState.trackHistory.size > 1) {
                            Spacer(modifier = Modifier.height(8.dp))
                            HardwareButton(
                                text = if (uiState.isTrackHistoryExpanded) "Exibir menos" else "Exibir mais",
                                onClick = onToggleTrackHistoryExpanded,
                                modifier = Modifier.fillMaxWidth(),
                                height = 44.dp,
                            )
                        }
                    }
                }
            }
        }
    }
}
