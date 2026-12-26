package com.radiofree.wave.ui.home

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.radiofree.wave.R
import com.radiofree.wave.di.AppViewModelProvider
import com.radiofree.wave.domain.model.LibraryStation
import com.radiofree.wave.ui.components.EqualizerBars
import com.radiofree.wave.ui.components.GradientButton
import com.radiofree.wave.ui.components.HardwareCard
import com.radiofree.wave.ui.components.HardwareIconButton
import com.radiofree.wave.ui.components.StationAvatar

@Composable
fun HomeRoute(
    onNavigateToSearch: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: HomeViewModel = viewModel(factory = AppViewModelProvider.Factory),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    HomeScreen(
        uiState = uiState,
        onPlayStation = viewModel::playStation,
        onRemoveStation = viewModel::removeStation,
        onSync = viewModel::syncLibrary,
        onNavigateToSearch = onNavigateToSearch,
        onDismissError = viewModel::dismissError,
        modifier = modifier,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    uiState: HomeUiState,
    onPlayStation: (LibraryStation) -> Unit,
    onRemoveStation: (String) -> Unit,
    onSync: () -> Unit,
    onNavigateToSearch: () -> Unit,
    onDismissError: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var stationToRemove by remember { mutableStateOf<LibraryStation?>(null) }

    Box(modifier = modifier.fillMaxSize()) {
        when {
            uiState.isLoading && uiState.stations.isEmpty() -> {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center,
                ) {
                    CircularProgressIndicator()
                }
            }

            uiState.stations.isEmpty() -> {
                EmptyLibraryContent(
                    onNavigateToSearch = onNavigateToSearch,
                    modifier = Modifier.fillMaxSize(),
                )
            }

            else -> {
                PullToRefreshBox(
                    isRefreshing = uiState.isSyncing,
                    onRefresh = onSync,
                    modifier = Modifier.fillMaxSize(),
                ) {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        if (!uiState.errorMessage.isNullOrBlank()) {
                            item(key = "home-error") {
                                ErrorBanner(
                                    message = uiState.errorMessage,
                                    onDismiss = onDismissError,
                                )
                            }
                        }

                        items(
                            items = uiState.stations,
                            key = { it.uuid },
                        ) { station ->
                            val isPlaying = uiState.playingStationUuid != null &&
                                uiState.playingStationUuid.equals(station.uuid, ignoreCase = true)
                            LibraryStationRow(
                                station = station,
                                isPlaying = isPlaying,
                                onClick = { onPlayStation(station) },
                                onRemove = { stationToRemove = station },
                            )
                        }
                    }
                }
            }
        }

        stationToRemove?.let { station ->
            val stationName = station.metadata.name.ifBlank { station.uuid }
            AlertDialog(
                onDismissRequest = { stationToRemove = null },
                containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                title = { Text("Remover estação") },
                text = { Text("Deseja remover \"$stationName\" da sua biblioteca?") },
                confirmButton = {
                    TextButton(
                        onClick = {
                            onRemoveStation(station.uuid)
                            stationToRemove = null
                        },
                        colors = ButtonDefaults.textButtonColors(
                            contentColor = MaterialTheme.colorScheme.error,
                        ),
                    ) {
                        Text("Remover")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { stationToRemove = null }) {
                        Text("Cancelar")
                    }
                },
            )
        }
    }
}

@Composable
private fun EmptyLibraryContent(
    onNavigateToSearch: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.padding(horizontal = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Image(
            painter = painterResource(id = R.drawable.app_icon),
            contentDescription = null,
            modifier = Modifier.size(144.dp),
        )
        Spacer(modifier = Modifier.height(20.dp))
        Text(
            text = "Bem-vindo ao Radio Free Wave",
            style = MaterialTheme.typography.headlineSmall,
            textAlign = TextAlign.Center,
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "Estações favoritas aparecerão aqui.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
        Spacer(modifier = Modifier.height(24.dp))
        GradientButton(
            text = "Buscar estação",
            onClick = onNavigateToSearch,
        )
    }
}

@Composable
private fun LibraryStationRow(
    station: LibraryStation,
    isPlaying: Boolean,
    onClick: () -> Unit,
    onRemove: () -> Unit,
) {
    val md = station.metadata
    val country = md.country?.trim()?.takeIf { it.isNotEmpty() } ?: "—"
    val codec = md.codec?.trim()?.takeIf { it.isNotEmpty() } ?: "—"

    HardwareCard(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        highlight = isPlaying,
        onClick = onClick,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            StationAvatar(
                name = md.name,
                imageUrl = md.favicon,
                size = 52.dp,
            )

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = md.name.ifBlank { station.uuid },
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = "$country · $codec",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                if (station.isOrphaned) {
                    Text(
                        text = "Indisponível no diretório",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.error,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }

            if (isPlaying) {
                EqualizerBars(
                    modifier = Modifier.size(width = 28.dp, height = 22.dp),
                    barCount = 4,
                    barWidth = 2.5.dp,
                    gap = 2.dp,
                )
            }

            HardwareIconButton(
                imageVector = Icons.Filled.DeleteOutline,
                contentDescription = "Remover da biblioteca",
                onClick = onRemove,
                size = 40.dp,
                iconSize = 20.dp,
                iconTint = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun ErrorBanner(
    message: String,
    onDismiss: () -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.errorContainer,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = message,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onErrorContainer,
                modifier = Modifier.weight(1f),
            )
            IconButton(onClick = onDismiss) {
                Icon(
                    imageVector = Icons.Filled.Close,
                    contentDescription = "Fechar erro",
                    tint = MaterialTheme.colorScheme.onErrorContainer,
                )
            }
        }
    }
}
