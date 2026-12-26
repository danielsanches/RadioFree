package com.radiofree.wave.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.radiofree.wave.R
import com.radiofree.wave.domain.model.AppTheme
import com.radiofree.wave.ui.theme.LocalRadioFreeColors

/**
 * Barra superior stateless compartilhada entre as telas do app.
 */
@Composable
fun TopBar(
    isSearchRoute: Boolean,
    currentTheme: AppTheme,
    onNavigateToSearch: () -> Unit,
    onNavigateBack: () -> Unit,
    onToggleTheme: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val extraColors = LocalRadioFreeColors.current
    val isDark = currentTheme == AppTheme.DARK

    Column(modifier = modifier.fillMaxWidth()) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        listOf(extraColors.panelTop, extraColors.topBarContainer),
                    ),
                )
                .statusBarsPadding(),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(64.dp),
            ) {
                HardwareIconButton(
                    imageVector = if (isSearchRoute) Icons.AutoMirrored.Filled.ArrowBack else Icons.Filled.Add,
                    contentDescription = if (isSearchRoute) "Voltar" else "Adicionar estações",
                    onClick = if (isSearchRoute) onNavigateBack else onNavigateToSearch,
                    iconTint = extraColors.topBarIcon,
                    size = 38.dp,
                    iconSize = 20.dp,
                    modifier = Modifier
                        .align(Alignment.CenterStart)
                        .padding(start = 14.dp),
                )

                Row(
                    modifier = Modifier.align(Alignment.Center),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.app_icon),
                        contentDescription = null,
                        modifier = Modifier.size(28.dp),
                    )
                    Text(
                        text = "Radio Free Wave",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }

                HardwareIconButton(
                    imageVector = if (isDark) Icons.Filled.LightMode else Icons.Filled.DarkMode,
                    contentDescription = if (isDark) "Tema claro" else "Tema escuro",
                    onClick = onToggleTheme,
                    iconTint = extraColors.topBarIcon,
                    size = 38.dp,
                    iconSize = 19.dp,
                    modifier = Modifier
                        .align(Alignment.CenterEnd)
                        .padding(end = 14.dp),
                )
            }
        }
        HorizontalDivider(color = extraColors.border, thickness = 1.dp)
    }
}
