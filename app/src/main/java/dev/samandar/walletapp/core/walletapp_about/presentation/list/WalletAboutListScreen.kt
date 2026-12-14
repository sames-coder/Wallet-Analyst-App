package dev.samandar.walletapp.core.walletapp_about.presentation.list

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.LocalOverscrollConfiguration
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import dev.samandar.walletapp.R
import dev.samandar.walletapp.app.navigation.Screen
import dev.samandar.walletapp.core.designsystem.components.topbar.CustomTopBar
import dev.samandar.walletapp.core.walletapp_about.domain.model.WalletAboutArea
import dev.samandar.walletapp.core.walletapp_about.domain.model.WalletAboutFeature
import dev.samandar.walletapp.core.walletapp_about.presentation.list.components.CatalogHero
import dev.samandar.walletapp.core.walletapp_about.presentation.viewmodel.WalletAboutViewModel

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun WalletAboutListScreen(
    navController: NavController,
    accentColor: Color,
    viewModel: WalletAboutViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val openFeature: (WalletAboutFeature) -> Unit = { feature ->
        navController.navigate(
            Screen.WalletAboutDetail.createRoute(feature.name),
        )
    }

    Scaffold(
        topBar = {
            CustomTopBar(
                title = stringResource(R.string.about_screen_title),
                onBackClick = navController::popBackStack,
                accentColor = accentColor,
            )
        },
        containerColor = MaterialTheme.colorScheme.background,
    ) { padding ->
        CompositionLocalProvider(
            LocalOverscrollConfiguration provides null
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                val overview = state.sections.firstOrNull { it.area == WalletAboutArea.START }
                    ?.topics
                    ?.firstOrNull()
                item {
                    CatalogHero(
                        appVersion = state.appVersion,
                        accentColor = accentColor,
                        onClick = overview?.let { { openFeature(it.feature) } },
                    )
                }
                items(state.sections, key = { it.area.name }) { section ->
                    if (section.area != WalletAboutArea.START) {
                        WalletAboutCatalogSection(
                            section = section,
                            accentColor = accentColor,
                            onFeatureClick = openFeature,
                        )
                    }
                }
            }
        }
    }
}