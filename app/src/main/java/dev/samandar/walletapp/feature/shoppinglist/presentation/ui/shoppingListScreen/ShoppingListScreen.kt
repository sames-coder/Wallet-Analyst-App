package dev.samandar.walletapp.feature.shoppinglist.presentation.ui.shoppingListScreen

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import dev.samandar.walletapp.R
import dev.samandar.walletapp.app.navigation.Screen
import dev.samandar.walletapp.core.designsystem.components.emptystate.EmptyStateScreen
import dev.samandar.walletapp.core.designsystem.components.topbar.topbars.topbarScreen.CustomTopBar
import dev.samandar.walletapp.feature.shoppinglist.domain.model.ShoppingList
import dev.samandar.walletapp.feature.shoppinglist.presentation.ui.sheets.ConfirmShoppingDeletionSheet
import dev.samandar.walletapp.feature.shoppinglist.presentation.ui.sheets.CreateShoppingListSheet
import dev.samandar.walletapp.feature.shoppinglist.presentation.ui.sheets.EditShoppingListSheet
import dev.samandar.walletapp.feature.shoppinglist.presentation.viewmodel.ShoppingViewModel

@Composable
fun ShoppingListScreen(
    navController: NavController,
    shoppingViewModel: ShoppingViewModel = hiltViewModel(),
    accentColor: Color,
) {
    val state by shoppingViewModel.overviewState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    var showCreateSheet by remember { mutableStateOf(false) }
    var listToEdit by remember { mutableStateOf<ShoppingList?>(null) }
    var listToDelete by remember { mutableStateOf<ShoppingList?>(null) }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            CustomTopBar(
                title = stringResource(R.string.title_shopping_lists),
                onBackClick = navController::popBackStack,
                accentColor = accentColor,
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showCreateSheet = true },
                containerColor = accentColor,
                contentColor = Color.White,
                shape = androidx.compose.foundation.shape.CircleShape,
                elevation = FloatingActionButtonDefaults.elevation(defaultElevation = 2.dp),
            ) {
                Icon(
                    Icons.Default.Add,
                    contentDescription = stringResource(R.string.list_row_add_list_desc)
                )
            }
        },
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentAlignment = Alignment.Center,
        ) {
            when {
                state.isLoading -> androidx.compose.material3.CircularProgressIndicator(color = accentColor)
                state.listsWithStats.isEmpty() ->
                    EmptyStateScreen(
                        modifier = Modifier.fillMaxSize(),
                        title = stringResource(R.string.empty_list_title),
                        subtitle = stringResource(R.string.empty_list_subtitle),
                        iconRes = R.drawable.ic_shoppinglist,
                        accentColor = accentColor
                    )

                else -> LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(
                        start = 16.dp,
                        top = 12.dp,
                        end = 16.dp,
                        bottom = 96.dp
                    ),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    items(state.listsWithStats, key = { it.list.id }) { listWithStats ->
                        val purchasedAmount = listWithStats.items
                            .filter { it.isChecked }
                            .fold(dev.samandar.walletapp.core.common.money.MoneyAmount.zero(state.currentCurrency)) { total, item -> total + item.price }
                        ShoppingListRow(
                            list = listWithStats.list,
                            totalItems = listWithStats.stats.totalItems,
                            boughtItems = listWithStats.stats.boughtItems,
                            boughtAmount = purchasedAmount,
                            onOpen = { navController.navigate("${Screen.ShoppingDetail.route}/${listWithStats.list.id}") },
                            onEdit = { listToEdit = listWithStats.list },
                            onShare = {
                                shareShoppingList(
                                    context = context,
                                    listName = listWithStats.list.title,
                                    totalAmount = listWithStats.stats.totalAmount,
                                    items = listWithStats.items,
                                )
                            },
                            onDelete = { listToDelete = listWithStats.list },
                            accentColor = accentColor,
                            modifier = Modifier.animateItem(
                                tween(
                                    220,
                                    easing = FastOutSlowInEasing
                                )
                            ),
                        )
                    }
                }
            }
        }
    }

    if (showCreateSheet) {
        CreateShoppingListSheet(
            onDismiss = { showCreateSheet = false },
            onCreate = { title ->
                shoppingViewModel.createList(title) { listId ->
                    showCreateSheet = false
                    navController.navigate("${Screen.ShoppingDetail.route}/$listId")
                }
            },
            accentColor = accentColor
        )
    }
    listToEdit?.let { list ->
        EditShoppingListSheet(
            initialName = list.title,
            onDismiss = { listToEdit = null },
            onSave = { title ->
                shoppingViewModel.updateList(list.copy(title = title))
                listToEdit = null
            },
            accentColor = accentColor
        )
    }
    listToDelete?.let { list ->
        ConfirmShoppingDeletionSheet(
            title = stringResource(R.string.list_row_delete_button),
            message = stringResource(R.string.shopping_delete_list_message),
            onDismiss = { listToDelete = null },
            onConfirm = {
                shoppingViewModel.deleteList(list.id)
                listToDelete = null
            },
        )
    }
}
