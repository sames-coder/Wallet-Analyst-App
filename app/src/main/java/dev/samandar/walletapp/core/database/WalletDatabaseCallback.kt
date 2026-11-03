package dev.samandar.walletapp.core.database

import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import dev.samandar.walletapp.R
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class WalletDatabaseCallback @Inject constructor() : RoomDatabase.Callback() {

    /**
     * Drawable resource ID'lari buildlar orasida o'zgarishi mumkin. Shu sabab
     * built-in category iconlarini har ochilishda joriy build qiymatlari bilan
     * sinxronlaymiz. Foydalanuvchi yaratgan categorylarga tegilmaydi.
     */
    override fun onOpen(db: SupportSQLiteDatabase) {
        super.onOpen(db)
        syncBuiltInCategoryIcons(db)
    }

    override fun onCreate(db: SupportSQLiteDatabase) {
        super.onCreate(db)
        db.beginTransaction()
        try {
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
                listOf("cat_books", "Books", "EXPENSE", R.drawable.book_ic, 0xFFEA8530),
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
                listOf("cat_bonus", "Bonus", "INCOME", R.drawable.bonus_ic, 0xFFA38B2B),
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

    private fun syncBuiltInCategoryIcons(db: SupportSQLiteDatabase) {
        val icons = listOf(
            "cat_groceries" to R.drawable.groceries_ic2,
            "cat_dining" to R.drawable.dining_out_ic2,
            "cat_drinks" to R.drawable.drink_ic2,
            "cat_restaurant" to R.drawable.restourant_ic2,
            "cat_housing" to R.drawable.housing_ic2,
            "cat_utilities" to R.drawable.utilities_ic2,
            "cat_rent" to R.drawable.rent_ic2,
            "cat_appliances" to R.drawable.home_appliance_ic2,
            "cat_transport" to R.drawable.transport_ic2,
            "cat_taxi" to R.drawable.taxi_ic2,
            "cat_fuel" to R.drawable.fuel_ic2,
            "cat_car_main" to R.drawable.car_service_ic2,
            "cat_entert" to R.drawable.entertainment_ic2,
            "cat_subs" to R.drawable.subscriptions_ic2,
            "cat_selfcare" to R.drawable.self_care_ic2,
            "cat_hobbies" to R.drawable.hobbies_ic2,
            "cat_edu" to R.drawable.education_ic2,
            "cat_books" to R.drawable.book_ic,
            "cat_courses" to R.drawable.courses_ic2,
            "cat_cert" to R.drawable.certificate_ic2,
            "cat_shopping" to R.drawable.shopping_ic2,
            "cat_clothing" to R.drawable.clothing_ic2,
            "cat_electronics" to R.drawable.electronics_ic2,
            "cat_invest" to R.drawable.investment_ic2,
            "cat_health" to R.drawable.health_ic2,
            "cat_fitness" to R.drawable.fitness_ic2,
            "cat_pharmacy" to R.drawable.pharmacy_ic2,
            "cat_dental" to R.drawable.dental_ic2,
            "cat_debt" to R.drawable.debt_ic2,
            "cat_gifts" to R.drawable.gifts_ic2,
            "cat_other" to R.drawable.other_ic2,
            "cat_salary" to R.drawable.salary_ic2,
            "cat_side_job" to R.drawable.side_job_ic2,
            "cat_business" to R.drawable.business_ic2,
            "cat_passive" to R.drawable.passive_income_ic2,
            "cat_dividends" to R.drawable.dividends_ic2,
            "cat_bonus" to R.drawable.bonus_ic,
            "cat_cashback" to R.drawable.cashback_ic2,
            "cat_grants" to R.drawable.grants_ic2,
            "cat_other_inc" to R.drawable.other_income_ic2,
        )

        db.beginTransaction()
        try {
            icons.forEach { (categoryId, iconResId) ->
                db.execSQL(
                    "UPDATE categories SET iconResId = ? WHERE id = ?",
                    arrayOf(iconResId, categoryId),
                )
            }
            db.setTransactionSuccessful()
        } finally {
            db.endTransaction()
        }
    }
}
