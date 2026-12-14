package dev.samandar.walletapp.feature.statistics.presentation.viewmodel

import androidx.compose.ui.graphics.Color
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import dev.samandar.walletapp.R
import dev.samandar.walletapp.feature.settings.data.repository.SettingsRepository
import dev.samandar.walletapp.feature.transactions.domain.model.TransactionType
import dev.samandar.walletapp.feature.transactions.domain.usecase.transaction.GetAllTransactions
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

data class CategoryData(
    val categoryName: String,
    val amount: Double,
    val color: Color,
    val iconResId: Int? = null,
)

private val categoryIcons = mapOf(
    "Groceries" to R.drawable.groceries_ic2,
    "Dining out" to R.drawable.dining_out_ic2,
    "Drinks & Coffee" to R.drawable.drink_ic2,
    "Restaurant" to R.drawable.restourant_ic2,
    "Housing" to R.drawable.housing_ic2,
    "Utilities" to R.drawable.utilities_ic2,
    "Rent" to R.drawable.rent_ic2,
    "Home Appliances" to R.drawable.home_appliance_ic2,
    "Transport" to R.drawable.transport_ic2,
    "Taxi" to R.drawable.taxi_ic2,
    "Fuel" to R.drawable.fuel_ic2,
    "Car Maintenance" to R.drawable.car_service_ic2,
    "Entertainment" to R.drawable.entertainment_ic2,
    "Subscriptions" to R.drawable.subscriptions_ic2,
    "Self-Care" to R.drawable.self_care_ic2,
    "Hobbies" to R.drawable.hobbies_ic2,
    "Education" to R.drawable.education_ic2,
    "Books" to R.drawable.book_ic,
    "Courses" to R.drawable.courses_ic2,
    "Certifications" to R.drawable.certificate_ic2,
    "Shopping" to R.drawable.shopping_ic2,
    "Clothing" to R.drawable.clothing_ic2,
    "Electronics" to R.drawable.electronics_ic2,
    "Health" to R.drawable.health_ic2,
    "Pharmacy" to R.drawable.pharmacy_ic2,
    "Dental" to R.drawable.dental_ic2,
    "Investment" to R.drawable.investment_ic2,
    "Debt & Loans" to R.drawable.debt_ic2,
    "Gifts & Donation" to R.drawable.gifts_ic2,
    "Other" to R.drawable.other_ic2,
    "Lent" to R.drawable.ic_debt,
    "Borrowed" to R.drawable.ic_debt,
    "Debt Payment" to R.drawable.debts_icons,
    "Main Salary" to R.drawable.salary_ic2,
    "Side Job" to R.drawable.side_job_ic2,
    "Business" to R.drawable.business_ic2,
    "Passive Income" to R.drawable.passive_income_ic2,
    "Dividends" to R.drawable.dividends_ic2,
    "Bonus" to R.drawable.bonus_ic,
    "Cashback" to R.drawable.cashback_ic2,
    "Grants" to R.drawable.grants_ic2,
    "Gifts" to R.drawable.gifts_ic2,
    "Other Income" to R.drawable.other_ic2,
)

fun getCategoryIcon(categoryName: String): Int {
    return categoryIcons[categoryName] ?: R.drawable.card_default_icon
}

@HiltViewModel
class ChartViewModel @Inject constructor(
    private val getAllTransactions: GetAllTransactions,
    settingsRepository: SettingsRepository,
) : ViewModel() {

    data class ChartUiState(
        val categoryData: List<CategoryData> = emptyList(),
        val totalAmount: Double = 0.0,
        val isLoading: Boolean = true,
    )

    /** Barcha category ranglari foydalanuvchi tanlagan yagona accent rangidan olinadi. */
    val chartUiState: StateFlow<ChartUiState> = combine(
        getAllTransactions(type = null),
        settingsRepository.accentColorFlow,
    ) { transactions, accentColorArgb ->
        val accentColor = Color(accentColorArgb)
        val expenses = transactions.filter { it.type == TransactionType.EXPENSE }
        val categories = expenses
            .groupBy { it.category?.name ?: "Other" }
            .map { (name, categoryTransactions) ->
                CategoryData(
                    categoryName = name,
                    amount = categoryTransactions.sumOf { it.amount },
                    color = accentColor,
                    iconResId = getCategoryIcon(name),
                )
            }
            .filter { it.amount > 0.0 }
            .sortedByDescending { it.amount }

        ChartUiState(
            categoryData = categories,
            totalAmount = expenses.sumOf { it.amount },
            isLoading = false,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = ChartUiState(),
    )
}
