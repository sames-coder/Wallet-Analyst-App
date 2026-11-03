package dev.samandar.walletapp.feature.shoppinglist.presentation.ui.shoppingListDetail

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FabPosition
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import dev.samandar.walletapp.R
import dev.samandar.walletapp.core.common.money.MoneyAmount
import dev.samandar.walletapp.core.designsystem.components.emptystate.EmptyStateScreen
import dev.samandar.walletapp.core.designsystem.components.topbar.topbars.topbarScreen.CustomTopBar
import dev.samandar.walletapp.feature.shoppinglist.domain.model.ShoppingItem
import dev.samandar.walletapp.feature.shoppinglist.presentation.ui.sheets.ConfirmShoppingDeletionSheet
import dev.samandar.walletapp.feature.shoppinglist.presentation.ui.sheets.EditShoppingItemSheet
import dev.samandar.walletapp.feature.shoppinglist.presentation.ui.sheets.ShoppingCheckoutSheet
import dev.samandar.walletapp.feature.shoppinglist.presentation.viewmodel.ShoppingViewModel
import dev.samandar.walletapp.feature.transactions.presentation.viewmodel.AddTransactionViewModel
import java.math.BigDecimal
import java.util.UUID

@Composable
fun ShoppingListDetailScreen(
    listId: String,
    navController: NavController,
    shoppingViewModel: ShoppingViewModel = hiltViewModel(),
    addTransactionViewModel: AddTransactionViewModel = hiltViewModel(),
    accentColor: Color,
) {
    val state by shoppingViewModel.state.collectAsStateWithLifecycle()
    val title by shoppingViewModel.listName.collectAsStateWithLifecycle()
    var itemName by remember(listId) { mutableStateOf("") }
    var priceInput by remember(listId) { mutableStateOf("") }
    var itemToEdit by remember { mutableStateOf<ShoppingItem?>(null) }
    var itemToDelete by remember { mutableStateOf<ShoppingItem?>(null) }
    var checkoutItems by remember { mutableStateOf<List<ShoppingItem>>(emptyList()) }

    LaunchedEffect(listId) { shoppingViewModel.loadItems(listId) }
    DisposableEffect(listId) { onDispose(shoppingViewModel::clearLoadedList) }

    val checkedItems = state.items.filter(ShoppingItem::isChecked)
    val checkedTotal =
        checkedItems.fold(MoneyAmount.zero(state.currentCurrency)) { total, item -> total + item.price }
    val canCheckout = checkedItems.isNotEmpty()
    val shoppingNotePrefix = stringResource(R.string.shopping_list_note_prefix)

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            CustomTopBar(
                title = title.ifBlank { stringResource(R.string.shopping_lists) },
                onBackClick = navController::popBackStack,
                accentColor = accentColor,
            )
        },
        floatingActionButton = {
            AnimatedVisibility(
                visible = canCheckout,
                enter = fadeIn() + slideInVertically { it / 2 },
                exit = fadeOut() + slideOutVertically { it / 2 },
            ) {
                ExtendedFloatingActionButton(
                    onClick = {
                        checkoutItems = checkedItems
                        addTransactionViewModel.setupForShoppingList(
                            totalAmount = checkedTotal.toDouble(),
                            note = shoppingNotePrefix + checkedItems.joinToString(", ") { it.name },
                        )
                    },
                    icon = { Icon(Icons.Default.ShoppingCart, contentDescription = null) },
                    text = {
                        Text(
                            stringResource(
                                R.string.detail_screen_transaction_button,
                                checkedItems.size
                            )
                        )
                    },
                    containerColor = accentColor,
                    contentColor = Color.White,
                    shape = RoundedCornerShape(16.dp),
                )
            }
        },
        floatingActionButtonPosition = FabPosition.Center,
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
        ) {
            // 1. Kiritish paneli
            TopInputBar(
                itemName = itemName,
                onItemNameChange = { itemName = it },
                priceInput = priceInput,
                onPriceChange = { priceInput = it },
                currencyCode = state.currentCurrency,
                accentColor = accentColor,
                onAddItem = {
                    val price = priceInput.toBigDecimalOrNull() ?: BigDecimal.ZERO
                    if (itemName.isNotBlank()) {
                        shoppingViewModel.addItem(
                            ShoppingItem(
                                id = UUID.randomUUID().toString(),
                                listId = listId,
                                name = itemName,
                                price = MoneyAmount.fromMajor(price, state.currentCurrency),
                                isChecked = false,
                            ),
                        )
                        itemName = ""
                        priceInput = ""
                    }
                },
            )
            if (state.items.isNotEmpty()) {
                PremiumDashedDivider(
                    color = MaterialTheme.colorScheme.onTertiary.copy(alpha = 0.12f),
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 6.dp),
                )
            }
            ShoppingSummaryBar(
                checkedCount = checkedItems.size,
                totalPrice = checkedTotal,
            )
            when {
                state.isLoading -> Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center,
                ) {
                    CircularProgressIndicator(color = accentColor, strokeWidth = 3.dp)
                }

                state.items.isEmpty() ->
                    EmptyStateScreen(
                        title = stringResource(R.string.detail_screen_empty_items),
                        subtitle = stringResource(R.string.shopping_empty_items_description),
                        iconRes = null,
                        accentColor = accentColor
                    )


                else -> LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(
                        start = 16.dp,
                        top = 8.dp,
                        end = 16.dp,
                        bottom = 100.dp, // FAB va pastki bo'shliq uchun optimal joy
                    ),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    items(state.items, key = ShoppingItem::id) { item ->
                        ShoppingListItem(
                            item = item,
                            onToggle = { shoppingViewModel.updateItem(item.copy(isChecked = !item.isChecked)) },
                            onEdit = { itemToEdit = item },
                            onDelete = { itemToDelete = item },
                            accentColor = accentColor,
                            modifier = Modifier.animateItem(),
                        )
                    }
                }
            }
        }
    }

    // Bottom Sheets
    itemToEdit?.let { item ->
        EditShoppingItemSheet(
            item = item,
            currencyCode = state.currentCurrency,
            onDismiss = { itemToEdit = null },
            onSave = { updated ->
                shoppingViewModel.updateItem(updated)
                itemToEdit = null
            },
            accentColor = accentColor,
        )
    }

    itemToDelete?.let { item ->
        ConfirmShoppingDeletionSheet(
            title = stringResource(R.string.dialog_delete_product_title),
            message = stringResource(R.string.dialog_delete_product_text),
            onDismiss = { itemToDelete = null },
            onConfirm = {
                shoppingViewModel.deleteItem(item.id)
                itemToDelete = null
            },
        )
    }

    if (checkoutItems.isNotEmpty()) {
        ShoppingCheckoutSheet(
            viewModel = addTransactionViewModel,
            onDismiss = {
                addTransactionViewModel.clearState()
                checkoutItems = emptyList()
            },
            onCompleted = {
                checkoutItems.forEach { item ->
                    shoppingViewModel.updateItem(item.copy(isChecked = false))
                }
            },
            accentColor = accentColor,
        )
    }
}

/**
 * Premium uzuk-uzuk (Dashed) horizontal ajratuvchi chiziq
 */
@Composable
private fun PremiumDashedDivider(
    color: Color,
    modifier: Modifier = Modifier,
    dashWidth: Float = 10f,
    gapWidth: Float = 10f,
    strokeWidth: Float = 3f,
) {
    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(1.dp),
    ) {
        val pathEffect = PathEffect.dashPathEffect(floatArrayOf(dashWidth, gapWidth), 0f)
        drawLine(
            color = color,
            start = Offset(0f, 0f),
            end = Offset(size.width, 0f),
            strokeWidth = strokeWidth,
            pathEffect = pathEffect,
        )
    }
}
