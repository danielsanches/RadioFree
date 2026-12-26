package com.radiofree.wave.ui.search

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BookmarkAdded
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.radiofree.wave.di.AppViewModelProvider
import com.radiofree.wave.domain.model.LibraryStation
import com.radiofree.wave.domain.model.Station
import com.radiofree.wave.ui.components.GradientButton
import com.radiofree.wave.ui.components.HardwareButton
import com.radiofree.wave.ui.components.HardwareButtonStyle
import com.radiofree.wave.ui.components.HardwareCard
import com.radiofree.wave.ui.components.HardwareIconButton
import com.radiofree.wave.ui.components.LedDot
import com.radiofree.wave.ui.components.StationAvatar
import com.radiofree.wave.ui.components.hardwarePanelBrush
import com.radiofree.wave.ui.components.hardwareTextFieldColors
import com.radiofree.wave.ui.theme.LocalRadioFreeColors

@Composable
fun SearchRoute(
    modifier: Modifier = Modifier,
    viewModel: SearchViewModel = viewModel(factory = AppViewModelProvider.Factory),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    SearchScreen(
        uiState = uiState,
        onSelectTab = viewModel::selectTab,
        onNameQueryChange = viewModel::onNameQueryChange,
        onCountryQueryChange = viewModel::onCountryQueryChange,
        onSearch = viewModel::search,
        onLoadPopular = { viewModel.loadPopular() },
        onClearSearch = viewModel::clearSearch,
        onTogglePreview = viewModel::togglePreview,
        onSaveStation = viewModel::saveStation,
        onManualNameChange = viewModel::onManualNameChange,
        onManualUrlChange = viewModel::onManualUrlChange,
        onAddManual = viewModel::addManualStation,
        onStartEditManual = viewModel::startEditManual,
        onEditNameChange = viewModel::onEditNameChange,
        onEditUrlChange = viewModel::onEditUrlChange,
        onDismissEditManual = viewModel::dismissEditManual,
        onConfirmEditManual = viewModel::confirmEditManual,
        onDeleteManual = viewModel::deleteManualStation,
        onDismissError = viewModel::dismissError,
        modifier = modifier,
    )
}

@Composable
fun SearchScreen(
    uiState: SearchUiState,
    onSelectTab: (SearchTab) -> Unit,
    onNameQueryChange: (String) -> Unit,
    onCountryQueryChange: (String) -> Unit,
    onSearch: () -> Unit,
    onLoadPopular: () -> Unit,
    onClearSearch: () -> Unit,
    onTogglePreview: (Station) -> Unit,
    onSaveStation: (Station) -> Unit,
    onManualNameChange: (String) -> Unit,
    onManualUrlChange: (String) -> Unit,
    onAddManual: () -> Unit,
    onStartEditManual: (LibraryStation) -> Unit,
    onEditNameChange: (String) -> Unit,
    onEditUrlChange: (String) -> Unit,
    onDismissEditManual: () -> Unit,
    onConfirmEditManual: () -> Unit,
    onDeleteManual: (String) -> Unit,
    onDismissError: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            HardwareTab(
                text = "Lista padrão",
                selected = uiState.activeTab == SearchTab.DEFAULT,
                onClick = { onSelectTab(SearchTab.DEFAULT) },
                modifier = Modifier.weight(1f),
            )
            HardwareTab(
                text = "Lista personalizada",
                selected = uiState.activeTab == SearchTab.CUSTOM,
                onClick = { onSelectTab(SearchTab.CUSTOM) },
                modifier = Modifier.weight(1f),
            )
        }

        when (uiState.activeTab) {
            SearchTab.DEFAULT -> SearchDefaultTab(
                uiState = uiState,
                onNameQueryChange = onNameQueryChange,
                onCountryQueryChange = onCountryQueryChange,
                onSearch = onSearch,
                onLoadPopular = onLoadPopular,
                onClearSearch = onClearSearch,
                onTogglePreview = onTogglePreview,
                onSaveStation = onSaveStation,
                onDismissError = onDismissError,
            )

            SearchTab.CUSTOM -> SearchCustomTab(
                uiState = uiState,
                onManualNameChange = onManualNameChange,
                onManualUrlChange = onManualUrlChange,
                onAddManual = onAddManual,
                onTogglePreview = onTogglePreview,
                onStartEditManual = onStartEditManual,
                onDeleteManual = onDeleteManual,
                onDismissError = onDismissError,
            )
        }
    }

    if (uiState.editingManualStation != null) {
        EditManualStationDialog(
            name = uiState.editNameInput,
            url = uiState.editUrlInput,
            errorMessage = uiState.editErrorMessage,
            onNameChange = onEditNameChange,
            onUrlChange = onEditUrlChange,
            onDismiss = onDismissEditManual,
            onConfirm = onConfirmEditManual,
        )
    }
}

@Composable
private fun HardwareTab(
    text: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = LocalRadioFreeColors.current
    val shape = RoundedCornerShape(16.dp)
    val brush = if (selected) {
        hardwarePanelBrush()
    } else {
        Brush.verticalGradient(listOf(colors.recessed, colors.recessed))
    }
    Box(
        modifier = modifier
            .height(46.dp)
            .shadow(if (selected) 6.dp else 0.dp, shape)
            .clip(shape)
            .background(brush)
            .border(
                width = if (selected) 1.5.dp else 1.dp,
                color = if (selected) MaterialTheme.colorScheme.primary else colors.border,
                shape = shape,
            )
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (selected) {
                LedDot(color = MaterialTheme.colorScheme.primary, size = 6.dp)
                Spacer(modifier = Modifier.width(6.dp))
            }
            Text(
                text = text,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = if (selected) {
                    MaterialTheme.colorScheme.onSurface
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                },
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        if (selected) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth(0.55f)
                    .height(2.dp)
                    .background(MaterialTheme.colorScheme.primary, RoundedCornerShape(1.dp)),
            )
        }
    }
}

@Composable
private fun SearchDefaultTab(
    uiState: SearchUiState,
    onNameQueryChange: (String) -> Unit,
    onCountryQueryChange: (String) -> Unit,
    onSearch: () -> Unit,
    onLoadPopular: () -> Unit,
    onClearSearch: () -> Unit,
    onTogglePreview: (Station) -> Unit,
    onSaveStation: (Station) -> Unit,
    onDismissError: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 12.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            OutlinedTextField(
                value = uiState.nameQuery,
                onValueChange = onNameQueryChange,
                label = { Text("Nome") },
                placeholder = { Text("Ex: jazz") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                colors = hardwareTextFieldColors(),
                modifier = Modifier.weight(1f),
            )
            OutlinedTextField(
                value = uiState.countryQuery,
                onValueChange = onCountryQueryChange,
                label = { Text("País") },
                placeholder = { Text("Ex: Brazil") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                colors = hardwareTextFieldColors(),
                modifier = Modifier.weight(1f),
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            GradientButton(
                text = "Buscar",
                onClick = onSearch,
                enabled = !uiState.isLoading,
                modifier = Modifier.weight(1f),
            )
            HardwareButton(
                text = "Populares",
                onClick = onLoadPopular,
                enabled = !uiState.isLoading,
                modifier = Modifier.weight(1f),
            )
            HardwareButton(
                text = "Limpar",
                onClick = onClearSearch,
                enabled = !uiState.isLoading,
                style = HardwareButtonStyle.Ghost,
            )
        }

        if (!uiState.errorMessage.isNullOrBlank()) {
            Spacer(modifier = Modifier.height(10.dp))
            SearchErrorBanner(message = uiState.errorMessage, onDismiss = onDismissError)
        }

        Spacer(modifier = Modifier.height(10.dp))

        when {
            uiState.isLoading -> {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center,
                ) {
                    CircularProgressIndicator()
                }
            }

            uiState.results.isEmpty() -> {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = "Nenhuma estação encontrada.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            else -> {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "${uiState.results.size} resultados",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.weight(1f),
                    )
                    LedDot(color = MaterialTheme.colorScheme.secondary, size = 5.dp)
                    Spacer(modifier = Modifier.width(5.dp))
                    Text(
                        text = "Radio Browser",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.85f),
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(bottom = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    items(
                        items = uiState.results,
                        key = { it.stationUuid.ifBlank { "${it.name}-${it.preferredStreamUrl}" } },
                    ) { station ->
                        val isSaved = uiState.savedUuids.contains(station.stationUuid.lowercase())
                        val isCurrent = uiState.playingStationUuid != null &&
                            uiState.playingStationUuid.equals(station.stationUuid, ignoreCase = true)
                        SearchResultRow(
                            station = station,
                            isSaved = isSaved,
                            isCurrentPlaying = isCurrent && uiState.isPlaying,
                            onTogglePreview = { onTogglePreview(station) },
                            onSave = { onSaveStation(station) },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SearchResultRow(
    station: Station,
    isSaved: Boolean,
    isCurrentPlaying: Boolean,
    onTogglePreview: () -> Unit,
    onSave: () -> Unit,
) {
    HardwareCard(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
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
                    text = station.technicalSubtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            HardwareIconButton(
                imageVector = if (isCurrentPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                contentDescription = if (isCurrentPlaying) "Pausar pré-escuta" else "Ouvir estação",
                onClick = onTogglePreview,
                size = 40.dp,
                iconSize = 22.dp,
                iconTint = MaterialTheme.colorScheme.primary,
            )
            HardwareIconButton(
                imageVector = if (isSaved) Icons.Filled.BookmarkAdded else Icons.Filled.BookmarkBorder,
                contentDescription = if (isSaved) "Salva na biblioteca" else "Salvar na biblioteca",
                onClick = onSave,
                size = 40.dp,
                iconSize = 20.dp,
                iconTint = if (isSaved) {
                    MaterialTheme.colorScheme.secondary
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                },
                accentRing = if (isSaved) MaterialTheme.colorScheme.secondary else null,
            )
        }
    }
}

@Composable
private fun SearchCustomTab(
    uiState: SearchUiState,
    onManualNameChange: (String) -> Unit,
    onManualUrlChange: (String) -> Unit,
    onAddManual: () -> Unit,
    onTogglePreview: (Station) -> Unit,
    onStartEditManual: (LibraryStation) -> Unit,
    onDeleteManual: (String) -> Unit,
    onDismissError: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 12.dp),
    ) {
        OutlinedTextField(
            value = uiState.manualNameInput,
            onValueChange = onManualNameChange,
            label = { Text("Adicionar manualmente (nome)") },
            placeholder = { Text("Ex: Rádio Viola Caipira") },
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            colors = hardwareTextFieldColors(),
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(modifier = Modifier.height(8.dp))
        OutlinedTextField(
            value = uiState.manualUrlInput,
            onValueChange = onManualUrlChange,
            label = { Text("URL de stream") },
            placeholder = { Text("Ex: https://servidor/stream.mp3") },
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            colors = hardwareTextFieldColors(),
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(modifier = Modifier.height(10.dp))
        GradientButton(
            text = "Salvar URL",
            onClick = onAddManual,
            modifier = Modifier.fillMaxWidth(),
        )

        if (!uiState.errorMessage.isNullOrBlank()) {
            Spacer(modifier = Modifier.height(10.dp))
            SearchErrorBanner(message = uiState.errorMessage, onDismiss = onDismissError)
        }

        Spacer(modifier = Modifier.height(12.dp))

        if (uiState.manualStations.isEmpty()) {
            Text(
                text = "Nenhuma rádio personalizada cadastrada.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        } else {
            Text(
                text = "${uiState.manualStations.size} rádios personalizadas",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(modifier = Modifier.height(8.dp))
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(bottom = 16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                items(
                    items = uiState.manualStations,
                    key = { it.uuid },
                ) { station ->
                    val isCurrent = uiState.playingStationUuid != null &&
                        uiState.playingStationUuid.equals(station.uuid, ignoreCase = true)
                    ManualStationRow(
                        station = station,
                        isCurrentPlaying = isCurrent && uiState.isPlaying,
                        onTogglePreview = { onTogglePreview(station.metadata) },
                        onEdit = { onStartEditManual(station) },
                        onDelete = { onDeleteManual(station.uuid) },
                    )
                }
            }
        }
    }
}

@Composable
private fun ManualStationRow(
    station: LibraryStation,
    isCurrentPlaying: Boolean,
    onTogglePreview: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
) {
    HardwareCard(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            StationAvatar(
                name = station.metadata.name,
                imageUrl = null,
                size = 46.dp,
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = station.metadata.name,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = station.metadata.preferredStreamUrl.orEmpty(),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            HardwareIconButton(
                imageVector = if (isCurrentPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                contentDescription = if (isCurrentPlaying) "Pausar" else "Reproduzir",
                onClick = onTogglePreview,
                size = 40.dp,
                iconSize = 22.dp,
                iconTint = MaterialTheme.colorScheme.primary,
            )
            HardwareIconButton(
                imageVector = Icons.Filled.Edit,
                contentDescription = "Editar rádio personalizada",
                onClick = onEdit,
                size = 38.dp,
                iconSize = 18.dp,
                iconTint = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            HardwareIconButton(
                imageVector = Icons.Filled.DeleteOutline,
                contentDescription = "Remover rádio personalizada",
                onClick = onDelete,
                size = 38.dp,
                iconSize = 19.dp,
                iconTint = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun EditManualStationDialog(
    name: String,
    url: String,
    errorMessage: String?,
    onNameChange: (String) -> Unit,
    onUrlChange: (String) -> Unit,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Editar rádio personalizada") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = onNameChange,
                    label = { Text("Nome") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    colors = hardwareTextFieldColors(),
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = url,
                    onValueChange = onUrlChange,
                    label = { Text("URL de stream") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    colors = hardwareTextFieldColors(),
                    modifier = Modifier.fillMaxWidth(),
                )
                if (!errorMessage.isNullOrBlank()) {
                    Text(
                        text = errorMessage,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error,
                    )
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onConfirm) {
                Text("Salvar")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancelar")
            }
        },
    )
}

@Composable
private fun SearchErrorBanner(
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
