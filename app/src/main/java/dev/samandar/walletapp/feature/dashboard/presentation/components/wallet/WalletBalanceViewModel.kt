package dev.samandar.walletapp.feature.dashboard.presentation.components.wallet

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import dev.samandar.walletapp.R
import dev.samandar.walletapp.core.common.FilterKeys
import dev.samandar.walletapp.core.common.money.MoneyAmount
import dev.samandar.walletapp.core.currency.data.entity.CurrencyRateEntity
import dev.samandar.walletapp.core.currency.data.repository.CurrencyRepository
import dev.samandar.walletapp.feature.accounts.data.local.entity.AccountType
import dev.samandar.walletapp.feature.accounts.domain.model.Account
import dev.samandar.walletapp.feature.accounts.domain.model.CardCatalog
import dev.samandar.walletapp.feature.accounts.domain.usecase.GetAllAccounts
import dev.samandar.walletapp.feature.dashboard.presentation.overview.statistics.model.CategoryExpenseUi
import dev.samandar.walletapp.feature.dashboard.presentation.overview.statistics.model.ChartPointUi
import dev.samandar.walletapp.feature.dashboard.presentation.overview.statistics.model.StatisticsPeriod
import dev.samandar.walletapp.feature.settings.data.preferences.currency.CurrencyManager
import dev.samandar.walletapp.feature.settings.domain.currency.CurrencyEvaluator
import dev.samandar.walletapp.feature.transactions.domain.model.Transaction
import dev.samandar.walletapp.feature.transactions.domain.model.TransactionType
import dev.samandar.walletapp.feature.transactions.domain.usecase.transaction.GetAllTransactions
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.mapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import javax.inject.Inject

/** UI modeli: account currency'si display currency'ga aylantirilgan bo'ladi. */
data class WalletAccountUi(
    val id: String,
    val name: String,
    val balance: MoneyAmount,
    val colorHex: String,
    val type: AccountType,
    val iconResId: Int,
    val maskedCardNumber: String? = null,
    val paymentNetworkName: String? = null,
    val paymentNetworkLogoRes: Int? = null,
    val bankName: String? = null,
    val bankLogoRes: Int? = null,
) {
    val isCard: Boolean get() = type == AccountType.CARD
}

/** Dashboard wallet va statistics tablari uchun yagona, hisoblab bo'lingan holat. */
data class WalletBalanceUiState(
    val isLoading: Boolean = true,
    val totalBalance: MoneyAmount = MoneyAmount.zero("UZS", scale = 2),
    val displayCurrency: String = "UZS",
    val accountCards: List<WalletAccountUi> = emptyList(),
    val selectedPeriod: StatisticsPeriod = StatisticsPeriod.Month,
    val periodLabel: String = "",
    val totalIncome: Double = 0.0,
    val totalExpense: Double = 0.0,
    val chartPoints: List<ChartPointUi> = emptyList(),
    val categoryExpenses: List<CategoryExpenseUi> = emptyList(),
)

private data class WalletDataSource(
    val transactions: List<Transaction>,
    val accounts: List<Account>,
    val rates: List<CurrencyRateEntity>,
    val currency: String,
)

private data class WalletDashboardInput(
    val source: WalletDataSource,
    val period: StatisticsPeriod,
    val periodStart: Long,
)

@HiltViewModel
class WalletBalanceViewModel @Inject constructor(
    private val getAllTransactions: GetAllTransactions,
    private val getAllAccounts: GetAllAccounts,
    private val currencyRepository: CurrencyRepository,
    @ApplicationContext private val context: Context,
) : ViewModel() {

    private val selectedPeriod = MutableStateFlow(StatisticsPeriod.Month)
    private val currentPeriodStart = MutableStateFlow(
        calculatePeriodBounds(Calendar.getInstance(), StatisticsPeriod.Month.key).first,
    )
    private val allTimeLabel by lazy { context.getString(R.string.filter_all) }

    private val source = combine(
        getAllTransactions(type = null),
        getAllAccounts(),
        currencyRepository.allRates,
        CurrencyManager.getCurrencyFlow(),
    ) { transactions, accounts, rates, currency ->
        WalletDataSource(
            transactions = transactions,
            accounts = accounts,
            rates = rates,
            currency = currency.normalizedCurrency(),
        )
    }

    val uiState: StateFlow<WalletBalanceUiState> = combine(
        source,
        selectedPeriod,
        currentPeriodStart,
    ) { source, period, periodStart ->
        WalletDashboardInput(source, period, periodStart)
    }
        // Grouping every transaction and building the chart is data work, not Compose work.
        .mapLatest { input ->
            withContext(Dispatchers.Default) { calculateUiState(input) }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = WalletBalanceUiState(),
        )

    fun onFilterChange(period: StatisticsPeriod) {
        selectedPeriod.value = period
        currentPeriodStart.value = calculatePeriodBounds(Calendar.getInstance(), period.key).first
    }

    private fun calculateUiState(input: WalletDashboardInput): WalletBalanceUiState {
        val (transactions, accounts, rates, currency) = input.source
        val periodCalendar = Calendar.getInstance().apply { timeInMillis = input.periodStart }
        val (startTime, endTime, periodLabel) = calculatePeriodBounds(periodCalendar, input.period.key)
        val convertToDisplay: (Double) -> Double = { amount ->
            CurrencyEvaluator.convert(amount, currency, rates)
        }

        val selectedTransactions = transactions
        val periodTransactions = selectedTransactions.filter { it.date in startTime..endTime }

        val totalIncomeBase = periodTransactions
            .asSequence()
            .filter { it.type == TransactionType.INCOME }
            .sumOf(Transaction::amount)
        val totalExpenseBase = periodTransactions
            .asSequence()
            .filter { it.type == TransactionType.EXPENSE }
            .sumOf(Transaction::amount)

        val totalBalanceInBase = accounts.sumOf { it.balanceInBase.toDouble() }
        val totalBalance = MoneyAmount.fromLegacyDouble(
            value = convertToDisplay(totalBalanceInBase),
            currencyCode = currency,
            // Wallet stack intentionally always shows a stable fractional part: “.00”.
            scale = 2,
        )

        val categoryExpenses = periodTransactions
            .asSequence()
            .filter { it.type == TransactionType.EXPENSE }
            .groupBy { it.category.id }
            .map { (_, categoryTransactions) ->
                val category = categoryTransactions.first().category
                CategoryExpenseUi(
                    id = category.id,
                    name = category.name,
                    amount = convertToDisplay(categoryTransactions.sumOf(Transaction::amount)),
                    iconResId = category.iconResId,
                    colorArgb = category.colorArgb,
                )
            }
            .sortedByDescending(CategoryExpenseUi::amount)

        val allIncomeBase = selectedTransactions
            .asSequence()
            .filter { it.type == TransactionType.INCOME }
            .sumOf(Transaction::amount)
        val allExpenseBase = selectedTransactions
            .asSequence()
            .filter { it.type == TransactionType.EXPENSE }
            .sumOf(Transaction::amount)
        val openingBalance = totalBalanceInBase - (allIncomeBase - allExpenseBase)

        return WalletBalanceUiState(
            isLoading = false,
            totalBalance = totalBalance,
            displayCurrency = currency,
            accountCards = accounts.map { account -> account.toWalletAccountUi(currency, rates) },
            selectedPeriod = input.period,
            periodLabel = periodLabel,
            totalIncome = convertToDisplay(totalIncomeBase),
            totalExpense = convertToDisplay(totalExpenseBase),
            chartPoints = createCumulativeChartData(
                allTransactions = selectedTransactions,
                filter = input.period.key,
                startTime = startTime,
                endTime = endTime,
                openingBalance = openingBalance,
            ).map { point -> point.copy(value = convertToDisplay(point.value)) },
            categoryExpenses = categoryExpenses,
        )
    }

    private fun Account.toWalletAccountUi(
        displayCurrency: String,
        rates: List<CurrencyRateEntity>,
    ): WalletAccountUi {
        val displayBalance = CurrencyEvaluator.convert(
            amount = balanceInBase.toDouble(),
            currentCurrency = displayCurrency,
            rates = rates,
        )
        val card = this as? Account.Card
        val network = CardCatalog.network(card?.paymentNetworkId)
        val bank = CardCatalog.bank(card?.bankId)
        val lastFour = card?.cardNumber
            ?.filter(Char::isDigit)
            ?.takeLast(4)
            ?.takeIf(String::isNotEmpty)

        return WalletAccountUi(
            id = id,
            name = name,
            balance = MoneyAmount.fromLegacyDouble(displayBalance, displayCurrency, scale = 2),
            colorHex = colorHex,
            type = type,
            iconResId = iconResId,
            maskedCardNumber = lastFour?.let { "•••• $it" },
            paymentNetworkName = network?.name,
            paymentNetworkLogoRes = network?.logoResId,
            bankName = bank?.name,
            bankLogoRes = bank?.logoResId,
        )
    }

    private fun createCumulativeChartData(
        allTransactions: List<Transaction>,
        filter: String,
        startTime: Long,
        endTime: Long,
        openingBalance: Double,
    ): List<ChartPointUi> {
        val realStartTime = if (filter == FilterKeys.ALL) {
            allTransactions.minOfOrNull(Transaction::date) ?: System.currentTimeMillis()
        } else {
            startTime
        }
        var runningBalance = openingBalance + if (filter == FilterKeys.ALL) {
            0.0
        } else {
            allTransactions
                .asSequence()
                .filter { it.date < realStartTime }
                .sumOf { transactionDelta(it) }
        }
        val periodTransactions = allTransactions
            .asSequence()
            .filter { it.date in realStartTime..endTime }
            .sortedBy(Transaction::date)
            .toList()
        val calendar = Calendar.getInstance().apply { timeInMillis = realStartTime }
        val steps = chartStepCount(filter, calendar)
        val stepDuration = if (filter == FilterKeys.ALL) (endTime - realStartTime) / steps else 0L

        return List(steps) { index ->
            val stepStart = if (filter == FilterKeys.ALL) {
                realStartTime + stepDuration * index
            } else {
                calendar.timeInMillis
            }
            val stepEnd = if (filter == FilterKeys.ALL) {
                realStartTime + stepDuration * (index + 1)
            } else {
                advanceChartCalendar(calendar, filter)
                calendar.timeInMillis
            }
            runningBalance += periodTransactions
                .asSequence()
                .filter { it.date in stepStart until stepEnd }
                .sumOf(::transactionDelta)

            ChartPointUi(
                label = chartLabel(filter, stepStart),
                value = runningBalance,
            )
        }
    }

    private fun transactionDelta(transaction: Transaction): Double =
        if (transaction.type == TransactionType.INCOME) transaction.amount else -transaction.amount

    private fun chartStepCount(filter: String, calendar: Calendar): Int = when (filter) {
        FilterKeys.DAY -> 24
        FilterKeys.WEEK -> 7
        FilterKeys.MONTH -> calendar.getActualMaximum(Calendar.DAY_OF_MONTH)
        FilterKeys.YEAR, FilterKeys.ALL -> 12
        else -> 7
    }

    private fun advanceChartCalendar(calendar: Calendar, filter: String) {
        when (filter) {
            FilterKeys.DAY -> calendar.add(Calendar.HOUR_OF_DAY, 1)
            FilterKeys.WEEK, FilterKeys.MONTH -> calendar.add(Calendar.DAY_OF_YEAR, 1)
            FilterKeys.YEAR -> calendar.add(Calendar.MONTH, 1)
        }
    }

    private fun chartLabel(filter: String, timestamp: Long): String = when (filter) {
        FilterKeys.DAY -> SimpleDateFormat("HH:00", Locale.getDefault()).format(Date(timestamp))
        FilterKeys.WEEK -> SimpleDateFormat("EEE, d MMM", Locale.getDefault()).format(Date(timestamp))
        FilterKeys.MONTH -> SimpleDateFormat("d MMM", Locale.getDefault()).format(Date(timestamp))
        FilterKeys.YEAR -> SimpleDateFormat("MMM yyyy", Locale.getDefault()).format(Date(timestamp))
        FilterKeys.ALL -> SimpleDateFormat("MMM yy", Locale.getDefault()).format(Date(timestamp))
        else -> ""
    }

    private fun calculatePeriodBounds(calendar: Calendar, filter: String): Triple<Long, Long, String> {
        val start = (calendar.clone() as Calendar).apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val locale = Locale.getDefault()

        return when (filter) {
            FilterKeys.DAY -> {
                val startTime = start.timeInMillis
                start.add(Calendar.DAY_OF_YEAR, 1)
                Triple(startTime, start.timeInMillis - 1, SimpleDateFormat("dd MMMM, yyyy", locale).format(calendar.time))
            }
            FilterKeys.WEEK -> {
                start.set(Calendar.DAY_OF_WEEK, start.firstDayOfWeek)
                val startTime = start.timeInMillis
                start.add(Calendar.WEEK_OF_YEAR, 1)
                val endTime = start.timeInMillis - 1
                val format = SimpleDateFormat("dd MMM", locale)
                Triple(startTime, endTime, "${format.format(startTime)} - ${format.format(endTime)}")
            }
            FilterKeys.YEAR -> {
                start.set(Calendar.MONTH, Calendar.JANUARY)
                start.set(Calendar.DAY_OF_MONTH, 1)
                val startTime = start.timeInMillis
                start.add(Calendar.YEAR, 1)
                Triple(startTime, start.timeInMillis - 1, SimpleDateFormat("yyyy", locale).format(calendar.time))
            }
            FilterKeys.ALL -> Triple(0L, Long.MAX_VALUE, allTimeLabel)
            else -> {
                start.set(Calendar.DAY_OF_MONTH, 1)
                val startTime = start.timeInMillis
                start.add(Calendar.MONTH, 1)
                Triple(startTime, start.timeInMillis - 1, SimpleDateFormat("MMMM yyyy", locale).format(calendar.time))
            }
        }
    }
}

private fun String.normalizedCurrency(): String =
    trim().uppercase().takeIf { it.length == 3 && it.all(Char::isLetter) } ?: "UZS"
