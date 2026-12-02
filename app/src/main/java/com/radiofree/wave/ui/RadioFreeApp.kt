package com.radiofree.wave.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.radiofree.wave.di.AppViewModelProvider
import com.radiofree.wave.domain.model.AppTheme
import com.radiofree.wave.ui.components.TopBar
import com.radiofree.wave.ui.home.HomeRoute
import com.radiofree.wave.ui.main.MainViewModel
import com.radiofree.wave.ui.theme.RadioFreeTheme

object RadioRoutes {
    const val HOME = "home"
    const val SEARCH = "search"
}

@Composable
fun RadioFreeApp(
    onThemeChanged: (Boolean) -> Unit = {},
    mainViewModel: MainViewModel = viewModel(factory = AppViewModelProvider.Factory),
) {
    val mainState by mainViewModel.uiState.collectAsStateWithLifecycle()
    val isDarkTheme = mainState.theme == AppTheme.DARK

    LaunchedEffect(isDarkTheme) {
        onThemeChanged(isDarkTheme)
    }

    RadioFreeTheme(darkTheme = isDarkTheme) {
        val navController = rememberNavController()
        val backStackEntry by navController.currentBackStackEntryAsState()
        val currentRoute = backStackEntry?.destination?.route ?: RadioRoutes.HOME
        val isSearchRoute = currentRoute == RadioRoutes.SEARCH

        Scaffold(
            containerColor = MaterialTheme.colorScheme.background,
            topBar = {
                TopBar(
                    isSearchRoute = isSearchRoute,
                    currentTheme = mainState.theme,
                    onNavigateToSearch = {
                        navController.navigate(RadioRoutes.SEARCH) {
                            launchSingleTop = true
                        }
                    },
                    onNavigateBack = {
                        navController.popBackStack(RadioRoutes.HOME, inclusive = false)
                    },
                    onToggleTheme = mainViewModel::toggleTheme,
                )
            },
        ) { innerPadding ->
            NavHost(
                navController = navController,
                startDestination = RadioRoutes.HOME,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
            ) {
                composable(RadioRoutes.HOME) {
                    HomeRoute(
                        onNavigateToSearch = {
                            navController.navigate(RadioRoutes.SEARCH) {
                                launchSingleTop = true
                            }
                        },
                    )
                }
                composable(RadioRoutes.SEARCH) {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = "Tela de busca (Passo 06)",
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }
    }
}
