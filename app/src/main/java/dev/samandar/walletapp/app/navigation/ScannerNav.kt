package dev.samandar.walletapp.app.navigation

import android.Manifest
import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.composable
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.isGranted
import com.google.accompanist.permissions.rememberPermissionState
import dev.samandar.walletapp.app.navigation.motion.NavigationMotion
import dev.samandar.walletapp.feature.scanner.presentation.qr.PermissionRationaleUI
import dev.samandar.walletapp.feature.scanner.presentation.qr.ReviewViewModel
import dev.samandar.walletapp.feature.scanner.presentation.qr.ScannerViewModel
import dev.samandar.walletapp.feature.scanner.presentation.qr.scannScreen.ReceiptScannerScreen
import dev.samandar.walletapp.feature.scanner.presentation.qr.scanReviewScreen.ScanReviewScreen

@OptIn(ExperimentalPermissionsApi::class)
fun NavGraphBuilder.scannerGraph(navController: NavHostController) {
    composable(
        route = Screen.SCANNER.route,
        enterTransition = { NavigationMotion.modalEnter },
        exitTransition = { NavigationMotion.modalExit },
        popEnterTransition = { NavigationMotion.modalPopEnter },
        popExitTransition = { NavigationMotion.modalPopExit },
    ) {
        val context = LocalContext.current as ComponentActivity
        val scannerViewModel: ScannerViewModel = hiltViewModel()
        val reviewViewModel: ReviewViewModel = hiltViewModel(context)
        val uiState by scannerViewModel.uiState.collectAsState()
        val cameraPermissionState = rememberPermissionState(Manifest.permission.CAMERA)

        LaunchedEffect(Unit) { if (!cameraPermissionState.status.isGranted) cameraPermissionState.launchPermissionRequest() }
        LaunchedEffect(uiState.scanResult) {
            uiState.scanResult?.let { receipt ->
                reviewViewModel.setScannedReceipt(receipt)
                navController.navigate(Screen.REVIEW.route) {
                    // Scan natijasi kelganda navigation faqat shu layerda boshqariladi.
                    // launchSingleTop bir xil event review ekranini qayta ochishining oldini oladi.
                    launchSingleTop = true
                    popUpTo(Screen.SCANNER.route) { inclusive = true }
                }
            }
        }

        if (cameraPermissionState.status.isGranted) {
            ReceiptScannerScreen(
                viewModel = scannerViewModel,
                onClose = { navController.popBackStack() },
            )
        } else {
            PermissionRationaleUI(onRequestPermission = { cameraPermissionState.launchPermissionRequest() })
        }
    }

    composable(
        route = Screen.REVIEW.route,
        enterTransition = { NavigationMotion.modalEnter },
        exitTransition = { NavigationMotion.modalExit },
        popEnterTransition = { NavigationMotion.modalPopEnter },
        popExitTransition = { NavigationMotion.modalPopExit },
    ) {
        val context = LocalContext.current as ComponentActivity
        val reviewViewModel: ReviewViewModel = hiltViewModel(context)
        val state by reviewViewModel.uiState.collectAsState()
        state.receipt?.let {
            ScanReviewScreen(
                state = state,
                onConfirmed = {
                    reviewViewModel.saveFinalReceipt {
                        navController.navigate(Screen.Home.route) {
                            popUpTo(Screen.Home.route) { inclusive = true }
                        }
                    }
                },
                viewModel = reviewViewModel,
                onBack = {navController.popBackStack()}
            )
        } ?: Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
    }
}
