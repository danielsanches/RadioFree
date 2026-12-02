package com.radiofree.wave.ui.search

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.radiofree.wave.di.AppViewModelProvider
import com.radiofree.wave.domain.model.LibraryStation
import com.radiofree.wave.domain.model.Station
import com.radiofree.wave.ui.components.StationAvatar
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

@OptIn(ExperimentalMaterial3Api::class)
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
    val selectedIndex = if (uiState.activeTab == SearchTab.DEFAULT) 0 else 1

    Column(modifier = modifier.fillMaxSize()) {
        PrimaryTabRow(selectedTabIndex = selectedIndex) {
            Tab(
                selected = uiState.activeTab == SearchTab.DEFAULT,
                onClick = { onSelectTab(SearchTab.DEFAULT) },
                text = { Text("Lista padrão") },
            )
            Tab(
                selected = uiState.activeTab == SearchTab.CUSTOM,
                onClick = { onSelectTab(SearchTab.CUSTOM) },
                text = { Text("Lista personalizada") },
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
                modifier = Modifier.weight(1f),
            )
            OutlinedTextField(
                value = uiState.countryQuery,
                onValueChange = onCountryQueryChange,
                label = { Text("País") },
                placeholder = { Text("Ex: Brazil") },
                singleLine = true,
                modifier = Modifier.weight(1f),
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Button(
                onClick = onSearch,
                enabled = !uiState.isLoading,
                modifier = Modifier.weight(1f),
            ) {
                Text("Buscar")
            }
            OutlinedButton(
                onClick = onLoadPopular,
                enabled = !uiState.isLoading,
                modifier = Modifier.weight(1f),
            ) {
                Text("Populares")
            }
            OutlinedButton(
                onClick = onClearSearch,
                enabled = !uiState.isLoading,
            ) {
                Text("Limpar")
            }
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
                Text(
                    text = "${uiState.results.size} resultados",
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
    val extraColors = LocalRadioFreeColors.current

    Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, extraColors.border),
        modifier = Modifier.fillMaxWidth(),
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
            IconButton(onClick = onTogglePreview) {
                Icon(
                    imageVector = if (isCurrentPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                    contentDescription = if (isCurrentPlaying) "Pausar pré-escuta" else "Ouvir estação",
                    tint = MaterialTheme.colorScheme.primary,
                )
            }
            IconButton(onClick = onSave) {
                Icon(
                    imageVector = if (isSaved) Icons.Filled.BookmarkAdded else Icons.Filled.BookmarkBorder,
                    contentDescription = if (isSaved) "Salva na biblioteca" else "Salvar na biblioteca",
                    tint = if (isSaved) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    },
                )
            }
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
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(modifier = Modifier.height(8.dp))
        OutlinedTextField(
            value = uiState.manualUrlInput,
            onValueChange = onManualUrlChange,
            label = { Text("URL de stream") },
            placeholder = { Text("Ex: https://servidor/stream.mp3") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(modifier = Modifier.height(10.dp))
        Button(
            onClick = onAddManual,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text("Salvar URL")
        }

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
    val extraColors = LocalRadioFreeColors.current

    Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, extraColors.border),
        modifier = Modifier.fillMaxWidth(),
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
            IconButton(onClick = onTogglePreview) {
                Icon(
                    imageVector = if (isCurrentPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                    contentDescription = if (isCurrentPlaying) "Pausar" else "Reproduzir",
                    tint = MaterialTheme.colorScheme.primary,
                )
            }
            IconButton(onClick = onEdit) {
                Icon(
                    imageVector = Icons.Filled.Edit,
                    contentDescription = "Editar rádio personalizada",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            IconButton(onClick = onDelete) {
                Icon(
                    imageVector = Icons.Filled.DeleteOutline,
                    contentDescription = "Remover rádio personalizada",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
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
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = url,
                    onValueChange = onUrlChange,
                    label = { Text("URL de stream") },
                    singleLine = true,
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
            Button(onClick = onConfirm) {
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
        shape = RoundedCornerShape(10.dp),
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
