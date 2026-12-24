package dev.samandar.walletapp.feature.accounts.presentation.accountScreen

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import dev.samandar.walletapp.R
import dev.samandar.walletapp.app.navigation.Screen
import dev.samandar.walletapp.core.designsystem.components.buttons.PremiumButton
import dev.samandar.walletapp.core.designsystem.components.topbar.CustomTopBar
import dev.samandar.walletapp.core.designsystem.theme.walletTypography
import dev.samandar.walletapp.feature.accounts.domain.model.Account
import dev.samandar.walletapp.feature.accounts.presentation.AccountViewModel
import dev.samandar.walletapp.feature.accounts.presentation.accountDetail.AccountDetailBottomSheet
import dev.samandar.walletapp.feature.accounts.presentation.addAccount.component.SelectAccountTypeBottomSheet
import kotlinx.coroutines.launch

const val MAX_ACCOUNTS = 3

@Composable
fun WalletScreen(
    accounts: List<Account>,
    navController: NavController,
    accountViewModel: AccountViewModel,
    accentColor: Color,
) {
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    var selectedAccount by remember { mutableStateOf<Account?>(null) }
    val limitReachedMessage = stringResource(R.string.add_account_limit_reached, MAX_ACCOUNTS)

    LaunchedEffect(accountViewModel) {
        accountViewModel.deleteError.collect { message ->
            snackbarHostState.currentSnackbarData?.dismiss()
            snackbarHostState.showSnackbar(message)
        }
    }

    var showTypeSelectionSheet by remember { mutableStateOf(false) }
    Scaffold(
        containerColor = MaterialTheme.colorScheme.primaryContainer,
        topBar = {
            CustomTopBar(
                title = stringResource(R.string.title_account),
                onBackClick = { navController.popBackStack() },
                actions = {
                    PremiumButton(
                        onClick = {
                            if (accounts.size < MAX_ACCOUNTS) {
                                showTypeSelectionSheet = true
                            } else {
                                scope.launch {
                                    snackbarHostState.currentSnackbarData?.dismiss()
                                    snackbarHostState.showSnackbar(limitReachedMessage)
                                }
                            }
                        },
                        modifier = Modifier.padding(end = 12.dp),
                        icon = R.drawable.ic_plus,
                        color = accentColor.copy(0.8f),
                        isNotBack = true,
                        isNotHome = true,
                        iconSize = 20.dp
                    )
                    if (showTypeSelectionSheet) {
                        SelectAccountTypeBottomSheet(
                            onTypeSelected = { type ->
                                showTypeSelectionSheet = false
                                navController.navigate("${Screen.addAccound.route}/${type.name}")
                            },
                            onDismiss = { showTypeSelectionSheet = false },
                            accentColor = accentColor
                        )
                    }
                },
                accentColor = accentColor
            )
        },
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) }
    ) { paddingValues ->

        if (accounts.isEmpty()) {
            EmptyAccountsState()
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
                contentPadding = PaddingValues(vertical = 16.dp),
            ) {
                itemsIndexed(
                    items = accounts,
                    key = { _, account -> account.id }
                ) { index, account ->
                    AnimatedAppearance(index = index) {
                        WalletCardItem(
                            account = account,
                            onClick = { selectedAccount = it }
                        )
                    }
                }
            }
        }
        selectedAccount?.let { account ->
            AccountDetailBottomSheet(
                account = account,
                onDismiss = { selectedAccount = null },
                onUpdate = { acc ->
                    selectedAccount = null
                    navController.navigate(Screen.editAccount.route + "/${acc.id}")
                },
                onDelete = { acc ->
                    accountViewModel.deleteAccount(acc)
                    selectedAccount = null
                },
                navController = navController,
            )
        }
    }
}

@Composable
fun EmptyAccountsState() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Hozircha hisoblar mavjud emas",
            style = MaterialTheme.walletTypography.body,
            color = Color.Gray
        )
    }
}

@Composable
fun AnimatedAppearance(index: Int, content: @Composable () -> Unit) {
    val visibleState = remember {
        MutableTransitionState(false).apply { targetState = true }
    }
    val delay = index * 60

    AnimatedVisibility(
        visibleState = visibleState,
        enter = fadeIn(animationSpec = tween(500, delayMillis = delay)) +
                slideInVertically(
                    initialOffsetY = { it / 4 },
                    animationSpec = tween(500, delayMillis = delay)
                ),
        exit = fadeOut()
    ) {
        content()
    }
}
