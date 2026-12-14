package dev.samandar.walletapp.core.database.migrations

import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

object DatabaseMigrations {

    val MIGRATION_1_2 = object : Migration(1, 2) {
        override fun migrate(db: SupportSQLiteDatabase) {
            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS `currency_rates` (
                    `code` TEXT NOT NULL, 
                    `rate` REAL NOT NULL, 
                    `lastUpdated` INTEGER NOT NULL, 
                    PRIMARY KEY(`code`)
                )
                """.trimIndent()
            )
        }
    }
    val MIGRATION_2_3 = object : Migration(2, 3) {
        override fun migrate(db: SupportSQLiteDatabase) {
            // 1. originalAmount - REAL (Double) turi, default 0.0
            db.execSQL("ALTER TABLE transactions ADD COLUMN originalAmount REAL NOT NULL DEFAULT 0.0")

            // 2. originalCurrency - TEXT (String) turi, default 'UZS'
            db.execSQL("ALTER TABLE transactions ADD COLUMN originalCurrency TEXT NOT NULL DEFAULT 'UZS'")

            // 3. exchangeRate - REAL (Double) turi, default 1.0
            db.execSQL("ALTER TABLE transactions ADD COLUMN exchangeRate REAL NOT NULL DEFAULT 1.0")
        }
    }

    val MIGRATION_3_4 = object : Migration(3, 4) {
        override fun migrate(db: SupportSQLiteDatabase) {
            // 1. Yangi ustunlar qo'shilgan eski jadvalni vaqtinchalik saqlaymiz
            // Avval yangi ustunlarni qo'shib olamiz (Crash bermasligi uchun)
            db.execSQL("ALTER TABLE accounts ADD COLUMN type TEXT NOT NULL DEFAULT 'CASH'")
            db.execSQL("ALTER TABLE accounts ADD COLUMN currencyCode TEXT NOT NULL DEFAULT 'UZS'")
            db.execSQL("ALTER TABLE accounts ADD COLUMN isDefault INTEGER NOT NULL DEFAULT 0")
            db.execSQL("ALTER TABLE accounts ADD COLUMN createdAt INTEGER NOT NULL DEFAULT 0")
            db.execSQL("ALTER TABLE accounts ADD COLUMN cardNumber TEXT")
            db.execSQL("ALTER TABLE accounts ADD COLUMN cardProvider TEXT")
            db.execSQL("ALTER TABLE accounts ADD COLUMN bankName TEXT")

            // 2. Yangi sxema bo'yicha vaqtinchalik jadval yaratamiz
            db.execSQL("""
            CREATE TABLE accounts_new (
                id TEXT NOT NULL PRIMARY KEY,
                name TEXT NOT NULL,
                balance REAL NOT NULL,
                colorHex TEXT NOT NULL DEFAULT '#4CAF50',
                iconResId INTEGER,
                type TEXT NOT NULL DEFAULT 'CASH',
                currencyCode TEXT NOT NULL DEFAULT 'UZS',
                isDefault INTEGER NOT NULL DEFAULT 0,
                createdAt INTEGER NOT NULL DEFAULT 0,
                cardNumber TEXT,
                cardProvider TEXT,
                bankName TEXT
            )
        """.trimIndent())

            // 3. Ma'lumotlarni ko'chiramiz (NULL colorHex'larni default rangga almashtiramiz)
            db.execSQL("""
            INSERT INTO accounts_new (id, name, balance, colorHex, iconResId, type, currencyCode, isDefault, createdAt, cardNumber, cardProvider, bankName)
            SELECT id, name, balance, IFNULL(colorHex, '#4CAF50'), iconResId, type, currencyCode, isDefault, createdAt, cardNumber, cardProvider, bankName
            FROM accounts
        """.trimIndent())

            // 4. Eski jadvalni o'chirib, yangisini nomini o'zgartiramiz
            db.execSQL("DROP TABLE accounts")
            db.execSQL("ALTER TABLE accounts_new RENAME TO accounts")
        }
    }

    val MIGRATION_4_5 = object : Migration(4, 5) {
        override fun migrate(db: SupportSQLiteDatabase) {
            // Transactions jadvaliga statistika uchun amountInBase ustunini qo'shamiz
            // REAL (Double) turi, null bo'lmasligi uchun DEFAULT 0.0 beramiz
            db.execSQL("ALTER TABLE transactions ADD COLUMN amountInBase REAL NOT NULL DEFAULT 0.0")
        }
    }

    val MIGRATION_5_6 = object : Migration(5, 6) { // 1 dan 2 ga o'tayotgan bo'lsang
        override fun migrate(db: SupportSQLiteDatabase) {
            // accounts jadvaliga yangi Double (REAL) ustun qo'shish
            db.execSQL(
                "ALTER TABLE accounts ADD COLUMN amountCurrencyKonverter REAL NOT NULL DEFAULT 0.0"
            )
        }
    }

    val MIGRATION_6_7 = object : Migration(6, 7) {
        override fun migrate(database: SupportSQLiteDatabase) {
            // 1. bills jadvali (isScanned va fiscalSign bilan)
            database.execSQL("""
            CREATE TABLE IF NOT EXISTS `bills` (
                `id` TEXT NOT NULL, 
                `title` TEXT NOT NULL, 
                `date` INTEGER NOT NULL, 
                `serviceChargePercent` REAL NOT NULL, 
                `taxPercent` REAL NOT NULL, 
                `discountAmount` REAL NOT NULL, 
                `totalAmount` REAL NOT NULL, 
                `currency` TEXT NOT NULL, 
                `fiscalSign` TEXT, 
                `isScanned` INTEGER NOT NULL, 
                PRIMARY KEY(`id`)
            )
        """.trimIndent())

            // 2. bill_items jadvali (splitStrategy qo'shildi)
            database.execSQL("""
            CREATE TABLE IF NOT EXISTS `bill_items` (
                `id` TEXT NOT NULL, 
                `billId` TEXT NOT NULL, 
                `itemName` TEXT NOT NULL, 
                `price` REAL NOT NULL, 
                `quantity` REAL NOT NULL, 
                `splitStrategy` TEXT NOT NULL, 
                PRIMARY KEY(`id`),
                FOREIGN KEY(`billId`) REFERENCES `bills`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE 
            )
        """.trimIndent())

            // 3. participants jadvali
            database.execSQL("""
            CREATE TABLE IF NOT EXISTS `participants` (
                `id` TEXT NOT NULL, 
                `billId` TEXT NOT NULL, 
                `name` TEXT NOT NULL, 
                PRIMARY KEY(`id`),
                FOREIGN KEY(`billId`) REFERENCES `bills`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE 
            )
        """.trimIndent())

            // 4. item_assignments jadvali (id Long autoGenerate bo'lgani uchun INTEGER PRIMARY KEY AUTOINCREMENT)
            database.execSQL("""
            CREATE TABLE IF NOT EXISTS `item_assignments` (
                `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, 
                `itemId` TEXT NOT NULL, 
                `participantId` TEXT NOT NULL, 
                `share` REAL NOT NULL, 
                FOREIGN KEY(`itemId`) REFERENCES `bill_items`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE, 
                FOREIGN KEY(`participantId`) REFERENCES `participants`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE 
            )
        """.trimIndent())

            // Indekslar (Entity klasslaringizda ko'rsatilganidek)
            database.execSQL("CREATE INDEX IF NOT EXISTS `index_bill_items_billId` ON `bill_items` (`billId`)")
            database.execSQL("CREATE INDEX IF NOT EXISTS `index_participants_billId` ON `participants` (`billId`)")
            database.execSQL("CREATE INDEX IF NOT EXISTS `index_item_assignments_itemId` ON `item_assignments` (`itemId`)")
            database.execSQL("CREATE INDEX IF NOT EXISTS `index_item_assignments_participantId` ON `item_assignments` (`participantId`)")
        }
    }
    val MIGRATION_7_8 = object : Migration(5, 6) {
        override fun migrate(db: SupportSQLiteDatabase) {
            // 1. userId - foydalanuvchini aniqlash uchun (Default 'guest' berib turamiz)
            db.execSQL("ALTER TABLE transactions ADD COLUMN userId TEXT NOT NULL DEFAULT 'guest'")

            // 2. isSynced - bulutga chiqqanini tekshirish uchun (Boolean SQLite da INTEGER 0 yoki 1)
            db.execSQL("ALTER TABLE transactions ADD COLUMN isSynced INTEGER NOT NULL DEFAULT 0")

            // 3. lastUpdatedAt - oxirgi tahrir vaqti (Sinxronizatsiya tartibi uchun)
            db.execSQL("ALTER TABLE transactions ADD COLUMN lastUpdatedAt INTEGER NOT NULL DEFAULT ${System.currentTimeMillis()}")

            // 4. isDeleted - 'Soft delete' uchun (O'chirilganini bulutdan ham o'chirish uchun)
            db.execSQL("ALTER TABLE transactions ADD COLUMN isDeleted INTEGER NOT NULL DEFAULT 0")
        }
    }

    val MIGRATION_8_9 = object : Migration(1, 2) {
        override fun migrate(db: SupportSQLiteDatabase) {
            // userId ustunini qo'shish
            db.execSQL("ALTER TABLE transactions ADD COLUMN userId TEXT NOT NULL DEFAULT 'guest'")
            // isSynced ustunini qo'shish (INTEGER chunki SQLite'da Boolean yo'q, 0 = false)
            db.execSQL("ALTER TABLE transactions ADD COLUMN isSynced INTEGER NOT NULL DEFAULT 0")
        }
    }

    /**
     * Accountlarni foydalanuvchi yaratadigan yangi modelga o'tkazadi.
     * Eski cardProvider/bankName qiymatlari mos ravishda katalog ID sifatida
     * saqlanadi; keyingi UI katalog nomini shu ID orqali chiqaradi.
     */
    val MIGRATION_10_11 = object : Migration(10, 11) {
        override fun migrate(db: SupportSQLiteDatabase) {
            db.execSQL("PRAGMA foreign_keys=OFF")
            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS accounts_new (
                    id TEXT NOT NULL PRIMARY KEY,
                    userId TEXT NOT NULL,
                    name TEXT NOT NULL,
                    type TEXT NOT NULL,
                    balance REAL NOT NULL,
                    amountCurrencyKonverter REAL NOT NULL,
                    currencyCode TEXT NOT NULL,
                    colorHex TEXT NOT NULL,
                    paymentNetworkId TEXT,
                    bankId TEXT,
                    ownerName TEXT,
                    cardNumber TEXT,
                    expiryMonth INTEGER,
                    expiryYear INTEGER,
                    sortOrder INTEGER NOT NULL,
                    createdAt INTEGER NOT NULL,
                    lastUpdatedAt INTEGER NOT NULL,
                    isSynced INTEGER NOT NULL
                )
                """.trimIndent()
            )
            db.execSQL(
                """
                INSERT INTO accounts_new (
                    id, userId, name, type, balance, amountCurrencyKonverter,
                    currencyCode, colorHex, paymentNetworkId, bankId, ownerName,
                    cardNumber, expiryMonth, expiryYear, sortOrder, createdAt,
                    lastUpdatedAt, isSynced
                )
                SELECT
                    id, COALESCE(userId, 'guest'), name, type, balance,
                    amountCurrencyKonverter, currencyCode, colorHex,
                    LOWER(cardProvider), LOWER(REPLACE(bankName, ' ', '')),
                    NULL, cardNumber, NULL, NULL, 0, createdAt,
                    lastUpdatedAt, isSynced
                FROM accounts
                """.trimIndent()
            )
            db.execSQL("DROP TABLE accounts")
            db.execSQL("ALTER TABLE accounts_new RENAME TO accounts")
            db.execSQL("PRAGMA foreign_keys=ON")
        }
    }

    /** Keeps budget spending queries indexed as the transaction history grows. */
    val MIGRATION_11_12 = object : Migration(11, 12) {
        override fun migrate(db: SupportSQLiteDatabase) {
            db.execSQL(
                "CREATE INDEX IF NOT EXISTS `index_transactions_categoryId_type_date` " +
                    "ON `transactions` (`categoryId`, `type`, `date`)"
            )
        }
    }

    /** Makes history-based calculator amount suggestions inexpensive as the ledger grows. */
    val MIGRATION_12_13 = object : Migration(12, 13) {
        override fun migrate(db: SupportSQLiteDatabase) {
            db.execSQL(
                "CREATE INDEX IF NOT EXISTS `index_transactions_type_originalCurrency_date_originalAmount` " +
                    "ON `transactions` (`type`, `originalCurrency`, `date`, `originalAmount`)"
            )
        }
    }

    val MIGRATION_13_14 = object : Migration(13, 14) {
        override fun migrate(db: SupportSQLiteDatabase) {
            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS `app_notifications` (
                    `id` TEXT NOT NULL,
                    `category` TEXT NOT NULL,
                    `type` TEXT NOT NULL,
                    `title` TEXT NOT NULL,
                    `body` TEXT NOT NULL,
                    `createdAt` INTEGER NOT NULL,
                    `readAt` INTEGER,
                    `archivedAt` INTEGER,
                    `deepLink` TEXT,
                    `deduplicationKey` TEXT,
                    PRIMARY KEY(`id`)
                )
                """.trimIndent()
            )
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_app_notifications_archivedAt_category_createdAt` ON `app_notifications` (`archivedAt`, `category`, `createdAt`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_app_notifications_readAt` ON `app_notifications` (`readAt`)")
        }
    }

    /**
     * Keeps the exact account-currency delta applied to each ledger entry.
     * Existing entries remain nullable and are handled through a legacy fallback.
     */
    val MIGRATION_14_15 = object : Migration(14, 15) {
        override fun migrate(db: SupportSQLiteDatabase) {
            db.execSQL("ALTER TABLE transactions ADD COLUMN accountAmount REAL")
            db.execSQL("ALTER TABLE transactions ADD COLUMN accountCurrency TEXT")
        }
    }

    /** Separate transfer ledger: transfers must not be counted as income or expense. */
    val MIGRATION_15_16 = object : Migration(15, 16) {
        override fun migrate(db: SupportSQLiteDatabase) {
            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS `transfers` (
                    `id` TEXT NOT NULL,
                    `userId` TEXT NOT NULL,
                    `fromAccountId` TEXT NOT NULL,
                    `toAccountId` TEXT NOT NULL,
                    `sourceAmount` REAL NOT NULL,
                    `destinationAmount` REAL NOT NULL,
                    `feePercent` REAL NOT NULL,
                    `feeAmount` REAL NOT NULL,
                    `transferredAmountInBase` REAL NOT NULL,
                    `feeAmountInBase` REAL NOT NULL,
                    `fromCurrencyCode` TEXT NOT NULL,
                    `toCurrencyCode` TEXT NOT NULL,
                    `note` TEXT,
                    `date` INTEGER NOT NULL,
                    `isSynced` INTEGER NOT NULL,
                    `lastUpdatedAt` INTEGER NOT NULL,
                    PRIMARY KEY(`id`)
                )
                """.trimIndent(),
            )
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_transfers_fromAccountId` ON `transfers` (`fromAccountId`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_transfers_toAccountId` ON `transfers` (`toAccountId`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_transfers_date` ON `transfers` (`date`)")
        }
    }

    /**
     * Replaces persisted floating-point monetary values with explicit minor units.
     *
     * UZS values keep scale 0; other currencies retain two fraction digits. The
     * old columns are copied exactly once into replacement tables so existing
     * user balances and ledger history survive the release update.
     */
    val MIGRATION_16_17 = object : Migration(16, 17) {
        override fun migrate(db: SupportSQLiteDatabase) {
            db.execSQL("PRAGMA foreign_keys=OFF")

            db.execSQL(
                """
                CREATE TABLE accounts_new (
                    id TEXT NOT NULL PRIMARY KEY, userId TEXT NOT NULL, name TEXT NOT NULL,
                    type TEXT NOT NULL, colorHex TEXT NOT NULL, paymentNetworkId TEXT,
                    bankId TEXT, ownerName TEXT, cardNumber TEXT, expiryMonth INTEGER,
                    expiryYear INTEGER, sortOrder INTEGER NOT NULL, createdAt INTEGER NOT NULL,
                    lastUpdatedAt INTEGER NOT NULL, isSynced INTEGER NOT NULL,
                    base_balance_minor_units INTEGER NOT NULL,
                    base_balance_scale INTEGER NOT NULL,
                    base_balance_currency_code TEXT NOT NULL,
                    account_balance_minor_units INTEGER NOT NULL,
                    account_balance_scale INTEGER NOT NULL,
                    account_balance_currency_code TEXT NOT NULL
                )
                """.trimIndent(),
            )
            db.execSQL(
                """
                INSERT INTO accounts_new
                SELECT id, userId, name, type, colorHex, paymentNetworkId, bankId, ownerName,
                    cardNumber, expiryMonth, expiryYear, sortOrder, createdAt, lastUpdatedAt, isSynced,
                    ROUND(balance), 0, 'UZS',
                    CASE WHEN UPPER(COALESCE(NULLIF(currencyCode, ''), 'UZS')) = 'UZS' THEN ROUND(amountCurrencyKonverter)
                         ELSE ROUND(amountCurrencyKonverter * 100) END,
                    CASE WHEN UPPER(COALESCE(NULLIF(currencyCode, ''), 'UZS')) = 'UZS' THEN 0 ELSE 2 END,
                    UPPER(COALESCE(NULLIF(currencyCode, ''), 'UZS'))
                FROM accounts
                """.trimIndent(),
            )
            db.execSQL("DROP TABLE accounts")
            db.execSQL("ALTER TABLE accounts_new RENAME TO accounts")

            db.execSQL(
                """
                CREATE TABLE transactions_new (
                    id TEXT NOT NULL PRIMARY KEY, userId TEXT NOT NULL, exchangeRate REAL NOT NULL,
                    type TEXT NOT NULL, categoryId TEXT NOT NULL, accountId TEXT NOT NULL,
                    note TEXT, date INTEGER NOT NULL, originalUrl TEXT, isSynced INTEGER NOT NULL,
                    lastUpdatedAt INTEGER NOT NULL, isDeleted INTEGER NOT NULL,
                    original_amount_minor_units INTEGER NOT NULL, original_amount_scale INTEGER NOT NULL,
                    original_amount_currency_code TEXT NOT NULL,
                    base_amount_minor_units INTEGER NOT NULL, base_amount_scale INTEGER NOT NULL,
                    base_amount_currency_code TEXT NOT NULL,
                    account_amount_minor_units INTEGER, account_amount_scale INTEGER,
                    account_amount_currency_code TEXT,
                    FOREIGN KEY(accountId) REFERENCES accounts(id) ON UPDATE NO ACTION ON DELETE CASCADE
                )
                """.trimIndent(),
            )
            db.execSQL(
                """
                INSERT INTO transactions_new
                SELECT id, userId, exchangeRate, type, categoryId, accountId, note, date, originalUrl,
                    isSynced, lastUpdatedAt, isDeleted,
                    CASE WHEN UPPER(COALESCE(NULLIF(originalCurrency, ''), 'UZS')) = 'UZS' THEN ROUND(originalAmount)
                         ELSE ROUND(originalAmount * 100) END,
                    CASE WHEN UPPER(COALESCE(NULLIF(originalCurrency, ''), 'UZS')) = 'UZS' THEN 0 ELSE 2 END,
                    UPPER(COALESCE(NULLIF(originalCurrency, ''), 'UZS')),
                    ROUND(amountInBase), 0, 'UZS',
                    CASE WHEN accountAmount IS NULL THEN NULL
                         WHEN UPPER(COALESCE(NULLIF(accountCurrency, ''), 'UZS')) = 'UZS' THEN ROUND(accountAmount)
                         ELSE ROUND(accountAmount * 100) END,
                    CASE WHEN accountAmount IS NULL THEN NULL
                         WHEN UPPER(COALESCE(NULLIF(accountCurrency, ''), 'UZS')) = 'UZS' THEN 0 ELSE 2 END,
                    CASE WHEN accountAmount IS NULL THEN NULL
                         ELSE UPPER(COALESCE(NULLIF(accountCurrency, ''), 'UZS')) END
                FROM transactions
                """.trimIndent(),
            )
            db.execSQL("DROP TABLE transactions")
            db.execSQL("ALTER TABLE transactions_new RENAME TO transactions")
            db.execSQL("CREATE INDEX IF NOT EXISTS index_transactions_accountId ON transactions(accountId)")
            db.execSQL("CREATE INDEX IF NOT EXISTS index_transactions_categoryId_type_date ON transactions(categoryId, type, date)")
            db.execSQL("CREATE INDEX IF NOT EXISTS index_transactions_type_original_amount_currency_code_date_original_amount_minor_units ON transactions(type, original_amount_currency_code, date, original_amount_minor_units)")

            db.execSQL(
                """
                CREATE TABLE transfers_new (
                    id TEXT NOT NULL PRIMARY KEY, userId TEXT NOT NULL, fromAccountId TEXT NOT NULL,
                    toAccountId TEXT NOT NULL, feePercent REAL NOT NULL, note TEXT, date INTEGER NOT NULL,
                    isSynced INTEGER NOT NULL, lastUpdatedAt INTEGER NOT NULL,
                    source_amount_minor_units INTEGER NOT NULL, source_amount_scale INTEGER NOT NULL,
                    source_amount_currency_code TEXT NOT NULL,
                    destination_amount_minor_units INTEGER NOT NULL, destination_amount_scale INTEGER NOT NULL,
                    destination_amount_currency_code TEXT NOT NULL,
                    fee_amount_minor_units INTEGER NOT NULL, fee_amount_scale INTEGER NOT NULL,
                    fee_amount_currency_code TEXT NOT NULL,
                    transferred_base_minor_units INTEGER NOT NULL, transferred_base_scale INTEGER NOT NULL,
                    transferred_base_currency_code TEXT NOT NULL,
                    fee_base_minor_units INTEGER NOT NULL, fee_base_scale INTEGER NOT NULL,
                    fee_base_currency_code TEXT NOT NULL
                )
                """.trimIndent(),
            )
            db.execSQL(
                """
                INSERT INTO transfers_new
                SELECT id, userId, fromAccountId, toAccountId, feePercent, note, date, isSynced, lastUpdatedAt,
                    CASE WHEN UPPER(COALESCE(NULLIF(fromCurrencyCode, ''), 'UZS')) = 'UZS' THEN ROUND(sourceAmount) ELSE ROUND(sourceAmount * 100) END,
                    CASE WHEN UPPER(COALESCE(NULLIF(fromCurrencyCode, ''), 'UZS')) = 'UZS' THEN 0 ELSE 2 END, UPPER(COALESCE(NULLIF(fromCurrencyCode, ''), 'UZS')),
                    CASE WHEN UPPER(COALESCE(NULLIF(toCurrencyCode, ''), 'UZS')) = 'UZS' THEN ROUND(destinationAmount) ELSE ROUND(destinationAmount * 100) END,
                    CASE WHEN UPPER(COALESCE(NULLIF(toCurrencyCode, ''), 'UZS')) = 'UZS' THEN 0 ELSE 2 END, UPPER(COALESCE(NULLIF(toCurrencyCode, ''), 'UZS')),
                    CASE WHEN UPPER(COALESCE(NULLIF(fromCurrencyCode, ''), 'UZS')) = 'UZS' THEN ROUND(feeAmount) ELSE ROUND(feeAmount * 100) END,
                    CASE WHEN UPPER(COALESCE(NULLIF(fromCurrencyCode, ''), 'UZS')) = 'UZS' THEN 0 ELSE 2 END, UPPER(COALESCE(NULLIF(fromCurrencyCode, ''), 'UZS')),
                    ROUND(transferredAmountInBase), 0, 'UZS', ROUND(feeAmountInBase), 0, 'UZS'
                FROM transfers
                """.trimIndent(),
            )
            db.execSQL("DROP TABLE transfers")
            db.execSQL("ALTER TABLE transfers_new RENAME TO transfers")
            db.execSQL("CREATE INDEX IF NOT EXISTS index_transfers_fromAccountId ON transfers(fromAccountId)")
            db.execSQL("CREATE INDEX IF NOT EXISTS index_transfers_toAccountId ON transfers(toAccountId)")
            db.execSQL("CREATE INDEX IF NOT EXISTS index_transfers_date ON transfers(date)")

            db.execSQL("PRAGMA foreign_keys=ON")
        }
    }

    /** Moves the remaining persisted budget and debt values from SQLite REAL to exact minor units. */
    val MIGRATION_17_18 = object : Migration(17, 18) {
        override fun migrate(db: SupportSQLiteDatabase) {
            db.execSQL("PRAGMA foreign_keys=OFF")

            db.execSQL(
                """
                CREATE TABLE budgets_new (
                    id TEXT NOT NULL PRIMARY KEY, categoryId TEXT NOT NULL,
                    limit_amount_minor_units INTEGER NOT NULL,
                    limit_amount_scale INTEGER NOT NULL,
                    limit_amount_currency_code TEXT NOT NULL,
                    period TEXT NOT NULL, startDate INTEGER NOT NULL, endDate INTEGER,
                    isActive INTEGER NOT NULL, createdAt INTEGER NOT NULL
                )
                """.trimIndent(),
            )
            db.execSQL(
                """
                INSERT INTO budgets_new
                SELECT id, categoryId, ROUND(maxAmount), 0, 'UZS', period, startDate,
                    endDate, isActive, createdAt
                FROM budgets
                """.trimIndent(),
            )
            db.execSQL("DROP TABLE budgets")
            db.execSQL("ALTER TABLE budgets_new RENAME TO budgets")

            db.execSQL(
                """
                CREATE TABLE debts_new (
                    id TEXT NOT NULL PRIMARY KEY, personName TEXT NOT NULL,
                    total_amount_minor_units INTEGER NOT NULL,
                    total_amount_scale INTEGER NOT NULL,
                    total_amount_currency_code TEXT NOT NULL,
                    remaining_amount_minor_units INTEGER NOT NULL,
                    remaining_amount_scale INTEGER NOT NULL,
                    remaining_amount_currency_code TEXT NOT NULL,
                    type TEXT NOT NULL, startDate INTEGER NOT NULL, dueDate INTEGER,
                    createdAt INTEGER NOT NULL, isSettled INTEGER NOT NULL,
                    description TEXT, accountId TEXT NOT NULL
                )
                """.trimIndent(),
            )
            db.execSQL(
                """
                INSERT INTO debts_new
                SELECT id, personName, ROUND(totalAmount), 0, 'UZS',
                    ROUND(remainingAmount), 0, 'UZS', type, startDate, dueDate,
                    createdAt, isSettled, description, accountId
                FROM debts
                """.trimIndent(),
            )
            db.execSQL("DROP TABLE debts")
            db.execSQL("ALTER TABLE debts_new RENAME TO debts")

            db.execSQL(
                """
                CREATE TABLE debt_transactions_new (
                    id TEXT NOT NULL PRIMARY KEY, debtId TEXT NOT NULL,
                    payment_amount_minor_units INTEGER NOT NULL,
                    payment_amount_scale INTEGER NOT NULL,
                    payment_amount_currency_code TEXT NOT NULL,
                    date INTEGER NOT NULL, note TEXT, accountId TEXT,
                    FOREIGN KEY(debtId) REFERENCES debts(id) ON UPDATE NO ACTION ON DELETE CASCADE
                )
                """.trimIndent(),
            )
            db.execSQL(
                """
                INSERT INTO debt_transactions_new
                SELECT id, debtId, ROUND(amount), 0, 'UZS', date, note, accountId
                FROM debt_transactions
                """.trimIndent(),
            )
            db.execSQL("DROP TABLE debt_transactions")
            db.execSQL("ALTER TABLE debt_transactions_new RENAME TO debt_transactions")
            db.execSQL("CREATE INDEX IF NOT EXISTS index_debt_transactions_debtId ON debt_transactions(debtId)")
            db.execSQL("PRAGMA foreign_keys=ON")
        }
    }

    /** Shopping item prices use the same exact UZS minor-unit representation as the ledger. */
    val MIGRATION_18_19 = object : Migration(18, 19) {
        override fun migrate(db: SupportSQLiteDatabase) {
            db.execSQL("PRAGMA foreign_keys=OFF")
            db.execSQL(
                """
                CREATE TABLE shopping_items_new (
                    id TEXT NOT NULL PRIMARY KEY, listId TEXT NOT NULL, name TEXT NOT NULL,
                    price_amount_minor_units INTEGER NOT NULL,
                    price_amount_scale INTEGER NOT NULL,
                    price_amount_currency_code TEXT NOT NULL,
                    isChecked INTEGER NOT NULL,
                    FOREIGN KEY(listId) REFERENCES shopping_lists(id) ON UPDATE NO ACTION ON DELETE CASCADE
                )
                """.trimIndent(),
            )
            db.execSQL(
                """
                INSERT INTO shopping_items_new
                SELECT id, listId, name, ROUND(price), 0, 'UZS', isChecked
                FROM shopping_items
                """.trimIndent(),
            )
            db.execSQL("DROP TABLE shopping_items")
            db.execSQL("ALTER TABLE shopping_items_new RENAME TO shopping_items")
            db.execSQL("CREATE INDEX IF NOT EXISTS index_shopping_items_listId ON shopping_items(listId)")
            db.execSQL("PRAGMA foreign_keys=ON")
        }
    }

    /** Receipt totals and scanned item prices are persisted as exact UZS minor units. */
    val MIGRATION_19_20 = object : Migration(19, 20) {
        override fun migrate(db: SupportSQLiteDatabase) {
            db.execSQL("PRAGMA foreign_keys=OFF")
            db.execSQL(
                """
                CREATE TABLE scanned_receipts_new (
                    id TEXT NOT NULL PRIMARY KEY, transactionId TEXT NOT NULL, originalUrl TEXT NOT NULL,
                    merchantName TEXT, merchantAddress TEXT, date INTEGER NOT NULL,
                    total_amount_minor_units INTEGER NOT NULL, total_amount_scale INTEGER NOT NULL,
                    total_amount_currency_code TEXT NOT NULL,
                    tax_amount_minor_units INTEGER, tax_amount_scale INTEGER,
                    tax_amount_currency_code TEXT, paymentMethod TEXT, fiscalSign TEXT, rawText TEXT,
                    FOREIGN KEY(transactionId) REFERENCES transactions(id) ON UPDATE NO ACTION ON DELETE CASCADE
                )
                """.trimIndent(),
            )
            db.execSQL("""INSERT INTO scanned_receipts_new SELECT id, transactionId, originalUrl, merchantName, merchantAddress, date, ROUND(totalAmount), 0, 'UZS', CASE WHEN taxAmount IS NULL THEN NULL ELSE ROUND(taxAmount) END, CASE WHEN taxAmount IS NULL THEN NULL ELSE 0 END, CASE WHEN taxAmount IS NULL THEN NULL ELSE 'UZS' END, paymentMethod, fiscalSign, rawText FROM scanned_receipts""")
            db.execSQL("DROP TABLE scanned_receipts")
            db.execSQL("ALTER TABLE scanned_receipts_new RENAME TO scanned_receipts")
            db.execSQL("CREATE INDEX IF NOT EXISTS index_scanned_receipts_transactionId ON scanned_receipts(transactionId)")
            db.execSQL(
                """
                CREATE TABLE receipt_details_new (
                    id TEXT NOT NULL PRIMARY KEY, receiptId TEXT NOT NULL, productName TEXT NOT NULL,
                    quantity REAL NOT NULL, unit_price_minor_units INTEGER NOT NULL,
                    unit_price_scale INTEGER NOT NULL, unit_price_currency_code TEXT NOT NULL,
                    total_price_minor_units INTEGER NOT NULL, total_price_scale INTEGER NOT NULL,
                    total_price_currency_code TEXT NOT NULL, categoryId TEXT,
                    FOREIGN KEY(receiptId) REFERENCES scanned_receipts(id) ON UPDATE NO ACTION ON DELETE CASCADE
                )
                """.trimIndent(),
            )
            db.execSQL("""INSERT INTO receipt_details_new SELECT id, receiptId, productName, quantity, ROUND(unitPrice), 0, 'UZS', ROUND(totalPrice), 0, 'UZS', categoryId FROM receipt_details""")
            db.execSQL("DROP TABLE receipt_details")
            db.execSQL("ALTER TABLE receipt_details_new RENAME TO receipt_details")
            db.execSQL("CREATE INDEX IF NOT EXISTS index_receipt_details_receiptId ON receipt_details(receiptId)")
            db.execSQL("PRAGMA foreign_keys=ON")
        }
    }

    /**
     * Debts keep their original currency. The existing stored UZS values remain valid with a
     * rate of one; payment history receives a parallel original-amount snapshot.
     */
    val MIGRATION_20_21 = object : Migration(20, 21) {
        override fun migrate(db: SupportSQLiteDatabase) {
            db.execSQL("ALTER TABLE debts ADD COLUMN exchangeRate REAL NOT NULL DEFAULT 1.0")

            db.execSQL("ALTER TABLE debt_transactions ADD COLUMN original_amount_minor_units INTEGER NOT NULL DEFAULT 0")
            db.execSQL("ALTER TABLE debt_transactions ADD COLUMN original_amount_scale INTEGER NOT NULL DEFAULT 0")
            db.execSQL("ALTER TABLE debt_transactions ADD COLUMN original_amount_currency_code TEXT NOT NULL DEFAULT 'UZS'")
            db.execSQL(
                """
                UPDATE debt_transactions
                SET original_amount_minor_units = payment_amount_minor_units,
                    original_amount_scale = payment_amount_scale,
                    original_amount_currency_code = payment_amount_currency_code
                """.trimIndent(),
            )
        }
    }

    /** Adds AutoPay templates and the idempotency link on generated ledger entries. */
    val MIGRATION_21_22 = object : Migration(21, 22) {
        override fun migrate(db: SupportSQLiteDatabase) {
            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS auto_payments (
                    id TEXT NOT NULL PRIMARY KEY,
                    userId TEXT NOT NULL,
                    title TEXT NOT NULL,
                    amount_minor_units INTEGER NOT NULL,
                    amount_scale INTEGER NOT NULL,
                    amount_currency_code TEXT NOT NULL,
                    categoryId TEXT NOT NULL,
                    accountId TEXT NOT NULL,
                    note TEXT,
                    schedule TEXT NOT NULL,
                    dayOfWeek INTEGER,
                    dayOfMonth INTEGER,
                    hourOfDay INTEGER NOT NULL,
                    minute INTEGER NOT NULL,
                    timeZoneId TEXT NOT NULL,
                    startAt INTEGER NOT NULL,
                    nextRunAt INTEGER NOT NULL,
                    isEnabled INTEGER NOT NULL,
                    createdAt INTEGER NOT NULL,
                    lastUpdatedAt INTEGER NOT NULL,
                    isSynced INTEGER NOT NULL,
                    isDeleted INTEGER NOT NULL,
                    FOREIGN KEY(accountId) REFERENCES accounts(id) ON UPDATE NO ACTION ON DELETE CASCADE
                )
                """.trimIndent(),
            )
            db.execSQL("CREATE INDEX IF NOT EXISTS index_auto_payments_accountId ON auto_payments(accountId)")
            db.execSQL("CREATE INDEX IF NOT EXISTS index_auto_payments_categoryId ON auto_payments(categoryId)")
            db.execSQL(
                "CREATE INDEX IF NOT EXISTS index_auto_payments_isEnabled_isDeleted_nextRunAt " +
                    "ON auto_payments(isEnabled, isDeleted, nextRunAt)",
            )
            db.execSQL("ALTER TABLE transactions ADD COLUMN autoPayId TEXT")
            db.execSQL("ALTER TABLE transactions ADD COLUMN autoPayOccurrenceKey TEXT")
            db.execSQL(
                "CREATE UNIQUE INDEX IF NOT EXISTS index_transactions_autoPayId_autoPayOccurrenceKey " +
                    "ON transactions(autoPayId, autoPayOccurrenceKey)",
            )
        }
    }

    fun getAllMigrations(): Array<Migration> {
        return arrayOf(MIGRATION_1_2,MIGRATION_2_3,MIGRATION_3_4,MIGRATION_4_5,MIGRATION_5_6,MIGRATION_6_7,MIGRATION_7_8,MIGRATION_8_9,MIGRATION_10_11,MIGRATION_11_12,MIGRATION_12_13,MIGRATION_13_14,MIGRATION_14_15,MIGRATION_15_16,MIGRATION_16_17,MIGRATION_17_18,MIGRATION_18_19,MIGRATION_19_20,MIGRATION_20_21,MIGRATION_21_22)
    }
}
