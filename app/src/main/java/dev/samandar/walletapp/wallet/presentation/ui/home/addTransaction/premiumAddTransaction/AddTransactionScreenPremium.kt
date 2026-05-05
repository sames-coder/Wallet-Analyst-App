package dev.samandar.walletapp.wallet.presentation.ui.home.addTransaction.premiumAddTransaction

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import dev.samandar.walletapp.navigation.Screen
import dev.samandar.walletapp.premium.billing.data.SubscriptionStatus
import dev.samandar.walletapp.premium.billing.presentation.PaywallViewModel
import dev.samandar.walletapp.utils.Strings
import dev.samandar.walletapp.wallet.domain.model.TransactionType
import dev.samandar.walletapp.wallet.presentation.ui.home.addTransaction.kalkulator.PremiumCalculatorSheet
import dev.samandar.walletapp.wallet.presentation.ui.home.addTransaction.premiumAddTransaction.account.AccountSelectionDialog
import dev.samandar.walletapp.wallet.presentation.ui.home.addTransaction.premiumAddTransaction.categories.CategorySelectionBottomSheet
import dev.samandar.walletapp.wallet.presentation.ui.home.addTransaction.premiumAddTransaction.currency.AddTransactionCurrencyManager
import dev.samandar.walletapp.wallet.presentation.ui.home.addTransaction.premiumAddTransaction.currency.CurrencySelectionBottomSheet
import dev.samandar.walletapp.wallet.presentation.ui.home.addTransaction.premiumAddTransaction.dateTimePicker.PremiumDateTimePickerBottomSheet
import dev.samandar.walletapp.wallet.presentation.ui.home.addTransaction.premiumAddTransaction.helperFunctions.ZoomDialog
import dev.samandar.walletapp.wallet.presentation.ui.home.addTransaction.premiumAddTransaction.inputSelector.SmartInputActions
import dev.samandar.walletapp.wallet.presentation.ui.home.addTransaction.premiumAddTransaction.inputSelector.TransactionFormInputs
import dev.samandar.walletapp.wallet.presentation.ui.home.addTransaction.premiumAddTransaction.note.NoteSelectionBottomSheet
import dev.samandar.walletapp.wallet.presentation.ui.home.addTransaction.premiumAddTransaction.snackbar.ModernSnackbar
import dev.samandar.walletapp.wallet.presentation.ui.home.addTransaction.premiumAddTransaction.snackbar.MySnackbarVisuals
import dev.samandar.walletapp.wallet.presentation.viewmodel.AccountViewModel
import dev.samandar.walletapp.wallet.presentation.viewmodel.AddTransactionViewModel
import dev.samandar.walletapp.wallet.presentation.viewmodel.TransactionEvent
import dev.samandar.walletapp.wallet.smartScannQR.ScannerViewModel
import java.time.Instant
import java.time.ZoneId

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun AddTransactionScreenPremium(
    viewModel: AddTransactionViewModel = hiltViewModel(),
    accountViewModel: AccountViewModel = hiltViewModel(),
    scannerViewModel: ScannerViewModel = hiltViewModel(),
    paywallViewModel: PaywallViewModel = hiltViewModel(),
    navController: NavController,
    onSuccess: (String) -> Unit,
    onBack: () -> Unit,
    accentColor: Color,
) {
    val snackbarHostState = remember { SnackbarHostState() }
    val state = viewModel.uiState

    val accountCardState by accountViewModel.uiState.collectAsStateWithLifecycle()
    val displaySelectedAccount = remember(accountCardState.accounts, state.selectedAccount) {
        accountCardState.accounts.find { it.id == state.selectedAccount?.id }
    }
    val localCurrency by AddTransactionCurrencyManager.localCurrency

    // O'zgartirish
    val premiumState by paywallViewModel.uiState.collectAsStateWithLifecycle()
    val isPremium = premiumState.subscriptionStatus is SubscriptionStatus.Premium


    var showCalculatorSheet by remember { mutableStateOf(false) }
    var showNoteDialog by remember { mutableStateOf(false) }
    var showDateTimePicker by remember { mutableStateOf(false) }
    var showAccountDialog by remember { mutableStateOf(false) }
    var currentDisplayString by remember { mutableStateOf("0") }
    var showCategorySheet by remember { mutableStateOf(false) }
    var showCurrencySheet by remember { mutableStateOf(false) }


    val successMessageSave = stringResource(Strings.snackbar_transaction_saved_success)
    val errorCategory = stringResource(Strings.snackbar_error_select_category)
    val errorAmount = stringResource(Strings.snackbar_error_max_amount_zero)

    var searchQuery by remember { mutableStateOf("") }

    val allCategories = if (state.selectedType == TransactionType.EXPENSE)
        state.expenseCategories else state.incomeCategories

    val filteredCategories = remember(searchQuery, allCategories) {
        if (searchQuery.isEmpty()) {
            allCategories
        } else {
            allCategories.filter {
                // Agar getTranslatedName funksiyang bo'lsa, shuni ishlat
                it.name.contains(searchQuery, ignoreCase = true)
            }
        }
    }


    /*

    // 1. Kamera launcher
        val cameraLauncher = rememberLauncherForActivityResult(
            contract = ActivityResultContracts.TakePicture()
        ) { success ->
            if (success) {
                tempImageUri?.let {
                    scannerViewModel.onImageSelected(
                        it,
                        defaultItemName = defaultItemName
                    )
                }
            }
        }
        // Kamera URI yaratish funksiyasi
        fun createTempUri(): Uri {
            val tempFile = File.createTempFile("receipt_", ".jpg", context.cacheDir).apply {
                createNewFile()
                deleteOnExit()
            }
            return FileProvider.getUriForFile(
                context,
                "${context.packageName}.provider",
                tempFile
            )
        }*/

    LaunchedEffect(Unit) {
        viewModel.eventFlow.collect { event ->
            when (event) {
                is TransactionEvent.ShowSnackbar -> {

                    val displayMessage = when (event.message) {
                        Strings.snackbar_error_select_category.toString() -> errorCategory
                        Strings.snackbar_error_max_amount_zero.toString() -> errorAmount
                        else -> event.message
                    }

                    snackbarHostState.currentSnackbarData?.dismiss()
                    snackbarHostState.showSnackbar(
                        visuals = MySnackbarVisuals(
                            message = displayMessage,
                            isError = true
                        )
                    )
                }

                is TransactionEvent.Success -> {
                    onSuccess(successMessageSave)
                }
            }
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            topBar = {
                AddTransactionHeaderPremium(
                    onClose = onBack,
                    accentColor = accentColor
                )
            },
            containerColor = MaterialTheme.colorScheme.primaryContainer
        ) { paddingValues ->

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(top = paddingValues.calculateTopPadding())
            ) {
                TransactionTypeTabRowPremium(
                    selected = state.selectedType,
                    onSelect = viewModel::onTypeChange,
                    accentColor = accentColor
                )
                LazyColumn(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentPadding = PaddingValues(vertical = 24.dp),
                    verticalArrangement = Arrangement.spacedBy(0.dp)
                ) {
                    item {
                        TransactionFormInputs(
                            amount = currentDisplayString,
                            localCurrency = localCurrency,
                            selectedCategory = state.selectedCategory,
                            selectedAccount = displaySelectedAccount,
                            selectedDate = state.selectedDate.let {
                                Instant.ofEpochMilli(it)
                                    .atZone(ZoneId.systemDefault())
                                    .toLocalDateTime()
                            },
                            note = state.note,
                            accentColor = accentColor,
                            onAmountClick = { showCalculatorSheet = true },
                            onCurrencyClick = { showCurrencySheet = true },
                            onCategoryClick = { showCategorySheet = true },
                            onAccountClick = { showAccountDialog = true },
                            onDateClick = { showDateTimePicker = true },
                            onNoteClick = { showNoteDialog = true }
                        )
                    }
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 10.dp)
                                .padding(vertical = 12.dp, horizontal = 32.dp)
                                .height(1.dp)
                                .background(
                                    brush = Brush.horizontalGradient(
                                        colors = listOf(
                                            Color.Transparent,
                                            MaterialTheme.colorScheme.onTertiary.copy(0.1f),
                                            Color.Transparent
                                        )
                                    )
                                )
                        )
                    }
                    item {
                        SmartInputActions(
                            accentColor = accentColor,
                            onQrScannerClick = {
                                navController.navigate(Screen.SCANNER.route)
                            },
                            onOcrScannerClick = {
                                /*  val uri = createTempUri()
                                  tempImageUri = uri
                                  cameraLauncher.launch(uri)*/
                            },
                            isPremium = isPremium,
                            onNavigateToPaywall = {
                                navController.navigate(Screen.PayWallScreen.route)
                            }
                        )
                    }
                    item { Spacer(modifier = Modifier.height(20.dp)) }
                }


                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(horizontal = 20.dp, vertical = 16.dp)
                ) {
                    val isFormValid = remember(
                        currentDisplayString,
                        state.selectedCategory,
                        displaySelectedAccount
                    ) {
                        val amount = currentDisplayString.toDoubleOrNull() ?: 0.0
                        // Shartlar: Summa > 0, Kategoriya bor, Account bor
                        amount > 0 && state.selectedCategory != null && displaySelectedAccount != null
                    }
                    PremiumSaveButton(
                        accentColor = accentColor,
                        isEnabled = isFormValid,
                        onClick = {
                            val finalAmount = currentDisplayString.toDoubleOrNull() ?: 0.0

                            // Agar hamma narsa to'g'ri bo'lsa saqlaymiz
                            if (isFormValid) {
                                viewModel.saveTransaction(finalAmount)
                            } else {
                                // Agar biror narsa xato bo'lsa, ViewModel-ga 0 yuboramiz
                                // yoki maxsus xato eventini chaqiramiz
                                viewModel.saveTransaction(0.0)
                            }
                        }
                    )
                }

                if (showCurrencySheet) {
                    CurrencySelectionBottomSheet(
                        onDismiss = { showCurrencySheet = false },
                        accentColor = accentColor
                    )
                }

                if (showNoteDialog) {
                    ZoomDialog(onDismiss = { showNoteDialog = false }) { animateOut ->
                        NoteSelectionBottomSheet(
                            viewModel = viewModel,
                            accentColor = accentColor,
                            onDismiss = { showNoteDialog = false }
                        )
                    }
                }


                if (showDateTimePicker) {
                    PremiumDateTimePickerBottomSheet(
                        initialDateTime = state.selectedDate,
                        accentColor = accentColor, // ViewModel dan kelayotgan rang
                        onConfirm = { newDate ->
                            viewModel.onDateChange(newDate)
                            showDateTimePicker = false
                        },
                        onDismiss = { showDateTimePicker = false }
                    )
                }

                if (showCategorySheet) {
                    CategorySelectionBottomSheet(
                        categories = filteredCategories,
                        selectedCategory = state.selectedCategory,
                        onCategorySelect = { viewModel.onCategorySelect(it) },
                        onDismiss = { showCategorySheet = false },
                        accentColor = accentColor
                    )
                }

                if (showAccountDialog) {
                    AccountSelectionDialog(
                        accounts = accountCardState.accounts,
                        selectedAccountId = displaySelectedAccount?.id,
                        onAccountSelect = { account ->
                            viewModel.onAccountSelect(account)
                            showAccountDialog = false
                        },
                        onDismiss = { showAccountDialog = false },
                        navController = navController
                    )
                }

                if (showCalculatorSheet) {
                    PremiumCalculatorSheet(
                        initialValue = currentDisplayString,
                        onConfirm = { finalCalculatedAmount ->
                            currentDisplayString = finalCalculatedAmount
                            showCalculatorSheet = false
                        },
                        onDismiss = { showCalculatorSheet = false },
                        accentColor = accentColor,
                    )
                }
            }

            SnackbarHost(
                hostState = snackbarHostState,
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .statusBarsPadding()
                    .padding(top = 8.dp)
                    .zIndex(1f),
                snackbar = { data ->
                    AnimatedContent(
                        targetState = data,
                        transitionSpec = {
                            (slideInVertically(initialOffsetY = { -it }) + fadeIn() + scaleIn(
                                initialScale = 0.8f
                            ))
                                .togetherWith(slideOutVertically(targetOffsetY = { -it }) + fadeOut())
                                .using(SizeTransform(clip = false))
                        },
                        label = "PremiumSnackbarAnimation"
                    ) { targetData ->
                        ModernSnackbar(snackbarData = targetData, accentColor)
                    }
                }
            )
        }
    }
}


@Composable
fun PremiumSaveButton(
    isEnabled: Boolean,
    onClick: () -> Unit,
    accentColor: Color,
    modifier: Modifier = Modifier,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    // 1. Alpha animatsiyasi - tanlanmaganda ham butunlay yo'qolmaydi (0.4f - 0.5f optimal)
    val buttonAlpha by animateFloatAsState(
        targetValue = if (isEnabled) 1f else 0.5f,
        animationSpec = tween(400),
        label = "alpha"
    )

    // 2. Rang animatsiyasi - tanlanmaganda xira ko'rinishi uchun
    // MaterialTheme.colorScheme.onTertiary dan foydalanish Dark Mode uchun ham mos keladi
    val containerColor by animateColorAsState(
        targetValue = if (isEnabled) accentColor else MaterialTheme.colorScheme.onTertiary.copy(
            0.12f
        ),
        animationSpec = tween(400),
        label = "color"
    )

    val scale by animateFloatAsState(
        targetValue = if (isPressed && isEnabled) 0.96f else 1f,
        animationSpec = spring(Spring.DampingRatioLowBouncy, Spring.StiffnessLow),
        label = "scale"
    )

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .height(58.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
                alpha = buttonAlpha // Tugma xiralashadi, lekin ko'rinadi
            },
        shape = RoundedCornerShape(20.dp),
        color = containerColor,
        // Click mantiqi
        onClick = onClick,
        interactionSource = interactionSource,
        // Soya faqat yoniq holatda (bu professional UX signali)
        shadowElevation = if (isEnabled) 6.dp else 0.dp
    ) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = stringResource(Strings.save),
                style = TextStyle(
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                    // Matn ham xira yoki yorqin bo'ladi
                    color = if (isEnabled) Color.White else MaterialTheme.colorScheme.onTertiary.copy(
                        0.4f
                    ),
                    letterSpacing = 0.5.sp
                )
            )
        }
    }
}