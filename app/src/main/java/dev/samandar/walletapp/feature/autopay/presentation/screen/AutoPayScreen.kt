package dev.samandar.walletapp.feature.autopay.presentation.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Autorenew
import androidx.compose.material.icons.outlined.MoreVert
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import dev.samandar.walletapp.R
import dev.samandar.walletapp.core.designsystem.components.AmountText
import dev.samandar.walletapp.core.designsystem.components.emptystate.EmptyStateScreen
import dev.samandar.walletapp.core.designsystem.components.topbar.CustomTopBar
import dev.samandar.walletapp.core.designsystem.theme.walletTypography
import dev.samandar.walletapp.feature.autopay.domain.model.AutoPay
import dev.samandar.walletapp.feature.autopay.domain.model.AutoPaySchedule
import dev.samandar.walletapp.feature.autopay.presentation.model.AutoPayUiState
import dev.samandar.walletapp.feature.autopay.presentation.viewmodel.AutoPayViewModel
import dev.samandar.walletapp.feature.accounts.domain.model.Account
import dev.samandar.walletapp.feature.transactions.domain.model.Category
import dev.samandar.walletapp.feature.statistics.presentation.ui.expenseListComponents.DeleteConfirmationDialog
import java.text.DateFormat
import java.util.Date
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.material3.*
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.platform.LocalHapticFeedback
import dev.samandar.walletapp.core.designsystem.components.CompactSwitch
import dev.samandar.walletapp.core.designsystem.components.actions.DeleteSheet

@Composable
fun AutoPayScreen(
    onBack: () -> Unit,
    onOpenEditor: () -> Unit,
    accentColor: Color,
    viewModel: AutoPayViewModel = hiltViewModel(),
) {
    val state = viewModel.uiState

    var pendingDelete by remember { mutableStateOf<AutoPay?>(null) }
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(state.message, state.isEditorVisible) {
        if (state.isEditorVisible) return@LaunchedEffect
        state.message?.let { message ->
            snackbarHostState.showSnackbar(message)
            viewModel.clearMessage()
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.primaryContainer,
        topBar = {
            CustomTopBar(
                title = stringResource(R.string.autopay_title),
                onBackClick = onBack,
                accentColor = accentColor,
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    viewModel.openCreate()
                    onOpenEditor()
                },
                containerColor = accentColor,
                contentColor = Color.White,
                shape = CircleShape,
                elevation = FloatingActionButtonDefaults.elevation(defaultElevation = 2.dp),
                content = { Icon(Icons.Outlined.Add, contentDescription = null) },
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
    ) { padding ->
        AutoPayContent(
            state = state,
            contentPadding = padding,
            accentColor = accentColor,
            onEdit = {
                viewModel.openEdit(it)
                onOpenEditor()
            },
            onToggle = viewModel::setEnabled,
            onDelete = { pendingDelete = it },
        )
    }

    pendingDelete?.let { autoPay ->
        DeleteSheet(
            onDismiss = {pendingDelete = null},
            onConfirmDelete = { viewModel.delete(autoPay) },
            title = stringResource(R.string.autopay_delete_title),
            text = stringResource(R.string.autopay_delete_body, autoPay.title),

        )
    }
}

@Composable
private fun AutoPayContent(
    state: AutoPayUiState,
    contentPadding: PaddingValues,
    accentColor: Color,
    onEdit: (AutoPay) -> Unit,
    onToggle: (AutoPay, Boolean) -> Unit,
    onDelete: (AutoPay) -> Unit,
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            start = 16.dp,
            end = 16.dp,
            top = contentPadding.calculateTopPadding() + 12.dp,
            bottom = 100.dp,
        ),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        if (state.items.isNotEmpty()) {
            item { AutoPayIntro(accentColor) }
        }

        if (state.items.isEmpty() && !state.isLoading) {
            item {
                Box(
                    modifier = Modifier.fillParentMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    EmptyStateScreen(
                        modifier = Modifier,
                        title = stringResource(R.string.autopay_empty_title),
                        subtitle = stringResource(R.string.autopay_empty_body),
                        iconRes = R.drawable.ic_calendar,
                        accentColor = accentColor
                    )
                }
            }
        } else {
            items(state.items, key = { it.id }) { autoPay ->
                AutoPayItem(
                    autoPay = autoPay,
                    account = state.accounts.firstOrNull { it.id == autoPay.accountId },
                    category = state.categories.firstOrNull { it.id == autoPay.categoryId },
                    accentColor = accentColor,
                    onEdit = { onEdit(autoPay) },
                    onToggle = { onToggle(autoPay, it) },
                    onDelete = { onDelete(autoPay) },
                )
            }
        }
    }
}

@Composable
private fun AutoPayIntro(accentColor: Color) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = accentColor.copy(alpha = 0.10f),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 13.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Surface(
                modifier = Modifier.size(40.dp),
                shape = RoundedCornerShape(14.dp),
                color = accentColor.copy(alpha = 0.16f),
            ) {
                Icon(
                    imageVector = Icons.Outlined.Autorenew,
                    contentDescription = null,
                    modifier = Modifier.padding(9.dp),
                    tint = accentColor,
                )
            }
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(stringResource(R.string.autopay_intro_title), style = MaterialTheme.walletTypography.title)
                Text(
                    stringResource(R.string.autopay_intro_body),
                    style = MaterialTheme.walletTypography.label,
                    color = MaterialTheme.colorScheme.onTertiary.copy(alpha = 0.5f),
                    lineHeight = 14.sp
                )
            }
        }
    }
}


@Composable
private fun AutoPayItem(
    autoPay: AutoPay,
    account: Account?,
    category: Category?,
    accentColor: Color,
    onEdit: () -> Unit,
    onToggle: (Boolean) -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val dateFormatter = remember {
        DateFormat.getDateTimeInstance(DateFormat.MEDIUM, DateFormat.SHORT)
    }
    var isMoreMenuVisible by remember { mutableStateOf(false) }

    // Bosish animatsiyasi uchun state'lar
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.97f else 1f,
        label = "AutoPayItemScale"
    )

    val haptic = LocalHapticFeedback.current

    // Aktiv/Nofaol holatiga ko'ra silliq rang o'zgarishi
    val containerColor by animateColorAsState(
        targetValue = if (autoPay.isEnabled) {
            MaterialTheme.colorScheme.onPrimaryContainer
        } else {
            MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.3f)
        },
        label = "AutoPayContainerColor"
    )

    Card(
        modifier = modifier
            .scale(scale)
            .fillMaxWidth()
            .animateContentSize(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = containerColor),
    ) {
        Column(
            modifier = Modifier
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Surface(
                    modifier = Modifier.size(36.dp),
                    shape = RoundedCornerShape(12.dp),
                    color = accentColor.copy(alpha = if (autoPay.isEnabled) 0.1f else 0.05f),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Outlined.Autorenew,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp),
                            tint = if (autoPay.isEnabled) accentColor else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.38f),
                        )
                    }
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(1.dp)
                ) {
                    Text(
                        text = autoPay.title,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        style = MaterialTheme.walletTypography.title,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = scheduleLabel(autoPay.schedule),
                        style = MaterialTheme.walletTypography.label,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f),
                    )
                }

                CompactSwitch(
                    checked = autoPay.isEnabled,
                    onCheckedChange = onToggle,
                    accentColor = accentColor
                )
            }

            HorizontalDivider(
                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f),
                thickness = 1.dp
            )

            // O'rta qism: Summa va Menyu tugmasi
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    AmountText(
                        amount = autoPay.amount,
                        style = MaterialTheme.walletTypography.heading,
                        color = if (autoPay.isEnabled) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f),
                    )
                    Text(
                        text = stringResource(R.string.autopay_next_run, dateFormatter.format(Date(autoPay.nextRunAt))),
                        style = MaterialTheme.walletTypography.body,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }

                Box {
                    val interactionSource = remember { MutableInteractionSource() }
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clickable(
                                interactionSource = interactionSource,
                                indication = null
                            ) { isMoreMenuVisible = true },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.MoreVert,
                            contentDescription = stringResource(R.string.autopay_more_actions),
                            modifier = Modifier.size(20.dp),
                            tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                        )
                    }

                    DropdownMenu(
                        expanded = isMoreMenuVisible,
                        onDismissRequest = { isMoreMenuVisible = false },
                        shape = RoundedCornerShape(14.dp),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 6.dp),
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable {
                                        isMoreMenuVisible = false
                                        onEdit()
                                    },
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    painter = painterResource(R.drawable.ic_edit),
                                    contentDescription = stringResource(R.string.autopay_edit),
                                    tint = accentColor,
                                    modifier = Modifier.size(20.dp),
                                )
                            }

                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable {
                                        isMoreMenuVisible = false
                                        onDelete()
                                    },
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    painter = painterResource(R.drawable.ic_delete),
                                    contentDescription = stringResource(R.string.autopay_delete_action),
                                    tint = MaterialTheme.colorScheme.error,
                                    modifier = Modifier.size(20.dp),
                                )
                            }
                        }
                    }
                }
            }

            // Pastki qism: Account va Category chiplari
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                AutoPaySourceChip(
                    label = account?.name ?: stringResource(R.string.autopay_unavailable_account),
                    iconRes = account?.iconResId ?: R.drawable.ic_account,
                    accentColor = accentColor,
                    modifier = Modifier.weight(1f),
                    isAccount = true
                )
                AutoPaySourceChip(
                    label = category?.name ?: stringResource(R.string.autopay_unavailable_category),
                    iconRes = category?.iconResId ?: R.drawable.ic_category,
                    accentColor = accentColor,
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

@Composable
private fun AutoPaySourceChip(
    label: String,
    iconRes: Int,
    accentColor: Color,
    modifier: Modifier = Modifier,
    isAccount: Boolean = false,
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(10.dp),
        color = accentColor.copy(alpha = 0.1f),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(5.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                painter = painterResource(iconRes),
                contentDescription = null,
                modifier = Modifier
                    .size(16.dp)
                    .clip(
                        if (isAccount) RoundedCornerShape(4.dp)
                        else RoundedCornerShape(0.dp)
                    ),
                tint = if (isAccount) Color.Unspecified else accentColor,
            )
            Text(
                text = label,
                style = MaterialTheme.walletTypography.body,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f) // Matn rangi biroz aniqroq bo'lishi uchun
            )
        }
    }
}

@Composable
private fun scheduleLabel(schedule: AutoPaySchedule): String = stringResource(
    when (schedule) {
        AutoPaySchedule.DAILY -> R.string.autopay_schedule_daily
        AutoPaySchedule.WORKDAYS -> R.string.autopay_schedule_weekdays
        AutoPaySchedule.WEEKLY -> R.string.autopay_schedule_weekly
        AutoPaySchedule.MONTHLY -> R.string.autopay_schedule_monthly
    },
)
