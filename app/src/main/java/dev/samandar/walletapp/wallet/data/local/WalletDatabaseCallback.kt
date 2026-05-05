package dev.samandar.walletapp.wallet.data.local

import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import dev.samandar.walletapp.R
import dev.samandar.walletapp.wallet.data.local.entity.account.AccountEntity
import dev.samandar.walletapp.wallet.data.local.entity.account.AccountType
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class WalletDatabaseCallback @Inject constructor() : RoomDatabase.Callback() {

    override fun onCreate(db: SupportSQLiteDatabase) {
        super.onCreate(db)
        db.beginTransaction()
        val currentTime = System.currentTimeMillis()

        try {
            // --- DEFAULT ACCOUNTS ---
            val defaultAccounts = listOf(
                AccountEntity(
                    id = "default_cash",
                    userId = "guest",
                    name = "Cash",
                    type = AccountType.CASH,
                    balance = 0.0,
                    amountCurrencyKonverter = 0.0,
                    currencyCode = "UZS",
                    colorHex = "#009688",
                    iconResId = R.drawable.cash_icon2,
                    isDefault = true,
                    createdAt = currentTime,
                    isSynced = false,
                    lastUpdatedAt = currentTime,
                    isDeleted = false
                ),
                AccountEntity(
                    id = "default_card",
                    userId = "guest",
                    name = "Card",
                    type = AccountType.CARD,
                    balance = 0.0,
                    amountCurrencyKonverter = 0.0,
                    currencyCode = "UZS",
                    colorHex = "#2980B9",
                    iconResId = R.drawable.card_default_icon,
                    isDefault = false,
                    cardProvider = "UZCARD",
                    createdAt = currentTime,
                    isSynced = false,
                    lastUpdatedAt = currentTime,
                    isDeleted = false
                )
            )

            defaultAccounts.forEach { account ->
                val values = android.content.ContentValues().apply {
                    put("id", account.id)
                    put("userId", account.userId)
                    put("name", account.name)
                    put("type", account.type.name)
                    put("balance", account.balance)
                    put("amountCurrencyKonverter", account.amountCurrencyKonverter)
                    put("currencyCode", account.currencyCode)
                    put("colorHex", account.colorHex)
                    put("iconResId", account.iconResId)
                    put("cardProvider", account.cardProvider)
                    put("isDefault", if (account.isDefault) 1 else 0)
                    put("createdAt", account.createdAt)
                    put("isSynced", 0) // Yangi flag
                    put("lastUpdatedAt", account.lastUpdatedAt) // Yangi flag
                    put("isDeleted", 0) // Eng muhimi: UI'da ko'rinishi uchun 0 bo'lishi shart
                }
                db.insert("accounts", android.database.sqlite.SQLiteDatabase.CONFLICT_IGNORE, values)
            }

            // --- DEFAULT CATEGORIES WITH STATIC IDS ---
            // Formati: ID, Name, Type, Icon, Color
            val categories = listOf(
                // 1. Food & Drink
                listOf("cat_groceries", "Groceries", "EXPENSE", R.drawable.groceries_ic2, 0xFF098B7C),
                listOf("cat_dining", "Dining out", "EXPENSE", R.drawable.dining_out_ic2, 0xFFD24D47),
                listOf("cat_drinks", "Drinks & Coffee", "EXPENSE", R.drawable.drink_ic2, 0xFFC19238),
                listOf("cat_restaurant", "Restaurant", "EXPENSE", R.drawable.restourant_ic2, 0xFFC2425D),

                // 2. Home & Living
                listOf("cat_housing", "Housing", "EXPENSE", R.drawable.housing_ic2, 0xFF494993),
                listOf("cat_utilities", "Utilities", "EXPENSE", R.drawable.utilities_ic2, 0xFF3F44D4),
                listOf("cat_rent", "Rent", "EXPENSE", R.drawable.rent_ic2, 0xFF196DCD),
                listOf("cat_appliances", "Home Appliances", "EXPENSE", R.drawable.home_appliance_ic2, 0xFF4958BA),

                // 3. Transport
                listOf("cat_transport", "Transport", "EXPENSE", R.drawable.transport_ic2, 0xFF619E36),
                listOf("cat_taxi", "Taxi", "EXPENSE", R.drawable.taxi_ic2, 0xFFAAAA29),
                listOf("cat_fuel", "Fuel", "EXPENSE", R.drawable.fuel_ic2, 0xFFAA4039),
                listOf("cat_car_main", "Car Maintenance", "EXPENSE", R.drawable.car_service_ic2, 0xFF2B6A9A),

                // 4. Lifestyle
                listOf("cat_entert", "Entertainment", "EXPENSE", R.drawable.entertainment_ic2, 0xFF924180),
                listOf("cat_subs", "Subscriptions", "EXPENSE", R.drawable.subscriptions_ic2, 0xFFB12C6B),
                listOf("cat_selfcare", "Self-Care", "EXPENSE", R.drawable.self_care_ic2, 0xFFAF53A6),
                listOf("cat_hobbies", "Hobbies", "EXPENSE", R.drawable.hobbies_ic2, 0xFF20839C),

                // 5. Education
                listOf("cat_edu", "Education", "EXPENSE", R.drawable.education_ic2, 0xFFAA813F),
                listOf("cat_books", "Books", "EXPENSE", R.drawable.books_ic2, 0xFFEA8530),
                listOf("cat_courses", "Courses", "EXPENSE", R.drawable.courses_ic2, 0xFF20AFAA),
                listOf("cat_cert", "Certifications", "EXPENSE", R.drawable.certificate_ic2, 0xFFCB5B33),

                // 6. Shopping
                listOf("cat_shopping", "Shopping", "EXPENSE", R.drawable.shopping_ic2, 0xFFAC2861),
                listOf("cat_clothing", "Clothing", "EXPENSE", R.drawable.clothing_ic2, 0xFFB3495B),
                listOf("cat_electronics", "Electronics", "EXPENSE", R.drawable.electronics_ic2, 0xFF4774A1),
                listOf("cat_invest", "Investment", "EXPENSE", R.drawable.investment_ic2, 0xFF0CA03E),

                // 7. Health
                listOf("cat_health", "Health", "EXPENSE", R.drawable.health_ic2, 0xFFCD242A),
                listOf("cat_fitness", "Fitness", "EXPENSE", R.drawable.fitness_ic2, 0xFF0652DD),
                listOf("cat_pharmacy", "Pharmacy", "EXPENSE", R.drawable.pharmacy_ic2, 0xFFBA6A47),
                listOf("cat_dental", "Dental", "EXPENSE", R.drawable.dental_ic2, 0xFF5656AA),

                // 8. Financial & Other
                listOf("cat_debt", "Debt & Loans", "EXPENSE", R.drawable.debt_ic2, 0xFF3C4082),
                listOf("cat_gifts", "Gifts & Donation", "EXPENSE", R.drawable.gifts_ic2, 0xFFEB4D4B),
                listOf("cat_other", "Other", "EXPENSE", R.drawable.other_ic2, 0xFF566E7D),

                // 9. Income
                listOf("cat_salary", "Main Salary", "INCOME", R.drawable.salary_ic2, 0xFF2A8655),
                listOf("cat_side_job", "Side Job", "INCOME", R.drawable.side_job_ic2, 0xFF2EC176),
                listOf("cat_business", "Business", "INCOME", R.drawable.business_ic2, 0xFF53A530),
                listOf("cat_passive", "Passive Income", "INCOME", R.drawable.passive_income_ic2, 0xFF298E89),
                listOf("cat_dividends", "Dividends", "INCOME", R.drawable.dividends_ic2, 0xFF1B9CFC),
                listOf("cat_bonus", "Bonus", "INCOME", R.drawable.bonus_ic2, 0xFFA38B2B),
                listOf("cat_cashback", "Cashback", "INCOME", R.drawable.cashback_ic2, 0xFF3481B1),
                listOf("cat_grants", "Grants", "INCOME", R.drawable.grants_ic2, 0xFF5E3E74),
                listOf("cat_other_inc", "Other Income", "INCOME", R.drawable.other_income_ic2, 0xFF496DBF)
            )

            categories.forEach { cat ->
                val id = cat[0] as String
                val name = (cat[1] as String).replace("'", "''")
                val type = cat[2] as String
                val icon = cat[3] as Int
                val color = cat[4] as Long

                db.execSQL(
                    """
                    INSERT OR IGNORE INTO categories (id, name, type, iconResId, colorArgb) 
                    VALUES ('$id', '$name', '$type', $icon, $color)
                    """.trimIndent()
                )
            }

            db.setTransactionSuccessful()
        } finally {
            db.endTransaction()
        }
    }
}