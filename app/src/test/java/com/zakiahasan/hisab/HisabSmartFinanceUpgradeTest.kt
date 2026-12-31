package com.zakiahasan.hisab

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasScrollAction
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.sqlite.db.SupportSQLiteDatabase
import androidx.sqlite.db.SupportSQLiteOpenHelper
import androidx.sqlite.db.framework.FrameworkSQLiteOpenHelperFactory
import androidx.test.core.app.ApplicationProvider
import com.zakiahasan.hisab.core.BudgetAnalyticsEngine
import com.zakiahasan.hisab.core.BudgetTrackStatus
import com.zakiahasan.hisab.core.ComparisonMode
import com.zakiahasan.hisab.core.ConfidenceLevel
import com.zakiahasan.hisab.core.ExceedRiskLevel
import com.zakiahasan.hisab.core.FinancialPeriodEngine
import com.zakiahasan.hisab.core.GreetingEngine
import android.graphics.Bitmap
import com.zakiahasan.hisab.core.HisabIdGenerator
import com.zakiahasan.hisab.core.MonthlyReportEngine
import com.zakiahasan.hisab.core.ProfilePictureHelper
import com.zakiahasan.hisab.core.ExpenseShareEntry
import com.zakiahasan.hisab.core.MemberRemovalError
import com.zakiahasan.hisab.core.SafeToSpendEngine
import com.zakiahasan.hisab.core.SharedExpenseEngine
import com.zakiahasan.hisab.core.TimeOfDayBucket
import com.zakiahasan.hisab.data.local.AccountEntity
import com.zakiahasan.hisab.data.local.BudgetEntity
import com.zakiahasan.hisab.data.local.CategoryEntity
import com.zakiahasan.hisab.data.local.HisabDatabase
import com.zakiahasan.hisab.data.local.MonthlyReportSnapshotEntity
import com.zakiahasan.hisab.data.local.RecurringBillEntity
import com.zakiahasan.hisab.data.local.SharedGroupAdjustmentEntity
import com.zakiahasan.hisab.data.local.SharedGroupEntity
import com.zakiahasan.hisab.data.local.SharedGroupExpenseEntity
import com.zakiahasan.hisab.data.local.SharedGroupMemberEntity
import com.zakiahasan.hisab.data.local.SharedGroupSettlementEntity
import com.zakiahasan.hisab.data.local.TransactionEntity
import com.zakiahasan.hisab.data.local.UserPreferences
import com.zakiahasan.hisab.data.remote.BudgetAiAdvice
import com.zakiahasan.hisab.data.remote.BudgetAiAssistant
import com.zakiahasan.hisab.data.remote.BudgetAiUiState
import com.zakiahasan.hisab.data.remote.MonitoringScope
import com.zakiahasan.hisab.data.remote.PublicProfileDoc
import com.zakiahasan.hisab.data.remote.SocialDomainRules
import com.zakiahasan.hisab.data.remote.SocialValidationError
import com.zakiahasan.hisab.i18n.AppLanguage
import com.zakiahasan.hisab.i18n.BanglaStrings
import com.zakiahasan.hisab.i18n.EnglishStrings
import com.zakiahasan.hisab.ui.HisabUiState
import com.zakiahasan.hisab.ui.screens.HomeDashboardScreen
import com.zakiahasan.hisab.ui.screens.InsightsScreen
import com.zakiahasan.hisab.ui.screens.PlanHubScreen
import com.zakiahasan.hisab.ui.screens.SettingsScreen
import com.zakiahasan.hisab.ui.screens.SharedSplitterScreen
import com.zakiahasan.hisab.ui.theme.HisabTheme
import com.zakiahasan.hisab.ui.theme.ThemeMode
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.util.Calendar
import java.util.TimeZone

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w360dp-h800dp-xxhdpi")
class HisabSmartFinanceUpgradeTest {

    @get:Rule
    val composeRule = createComposeRule()

    private fun utcMillis(
        year: Int,
        month1Based: Int,
        day: Int,
        hour: Int = 0,
        minute: Int = 0,
        tz: TimeZone = TimeZone.getTimeZone("Asia/Dhaka"),
    ): Long = Calendar.getInstance(tz).apply {
        clear()
        set(Calendar.YEAR, year)
        set(Calendar.MONTH, month1Based - 1)
        set(Calendar.DAY_OF_MONTH, day)
        set(Calendar.HOUR_OF_DAY, hour)
        set(Calendar.MINUTE, minute)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
    }.timeInMillis

    @Test
    fun greetingEngineCoversAllBucketsAcrossTimeZonesAndBangla() {
        val dhaka = TimeZone.getTimeZone("Asia/Dhaka")
        val ny = TimeZone.getTimeZone("America/New_York")

        // Morning 05..11
        assertEquals(TimeOfDayBucket.MORNING, GreetingEngine.bucketFor(utcMillis(2026, 6, 15, 5, 0, dhaka), dhaka))
        assertEquals("Good morning", GreetingEngine.greetingFor(EnglishStrings, utcMillis(2026, 6, 15, 11, 59, dhaka), dhaka))
        assertEquals("শুভ সকাল", GreetingEngine.greetingFor(BanglaStrings, utcMillis(2026, 6, 15, 8, 30, dhaka), dhaka))

        // Afternoon 12..16
        assertEquals(TimeOfDayBucket.AFTERNOON, GreetingEngine.bucketFor(utcMillis(2026, 6, 15, 12, 0, dhaka), dhaka))
        assertEquals("Good afternoon", GreetingEngine.greetingFor(EnglishStrings, utcMillis(2026, 6, 15, 16, 45, dhaka), dhaka))
        assertEquals("শুভ দুপুর", GreetingEngine.greetingFor(BanglaStrings, utcMillis(2026, 6, 15, 14, 0, dhaka), dhaka))

        // Evening 17..20
        assertEquals(TimeOfDayBucket.EVENING, GreetingEngine.bucketFor(utcMillis(2026, 6, 15, 17, 0, dhaka), dhaka))
        assertEquals("Good evening", GreetingEngine.greetingFor(EnglishStrings, utcMillis(2026, 6, 15, 20, 30, dhaka), dhaka))
        assertEquals("শুভ সন্ধ্যা", GreetingEngine.greetingFor(BanglaStrings, utcMillis(2026, 6, 15, 19, 0, dhaka), dhaka))

        // Night 21..04 (never Good morning!)
        assertEquals(TimeOfDayBucket.NIGHT, GreetingEngine.bucketFor(utcMillis(2026, 6, 15, 21, 0, dhaka), dhaka))
        assertEquals(TimeOfDayBucket.NIGHT, GreetingEngine.bucketFor(utcMillis(2026, 6, 15, 23, 59, dhaka), dhaka))
        assertEquals(TimeOfDayBucket.NIGHT, GreetingEngine.bucketFor(utcMillis(2026, 6, 16, 0, 0, dhaka), dhaka))
        assertEquals(TimeOfDayBucket.NIGHT, GreetingEngine.bucketFor(utcMillis(2026, 6, 16, 4, 59, dhaka), dhaka))
        val nightGreeting = GreetingEngine.greetingFor(EnglishStrings, utcMillis(2026, 6, 16, 1, 15, dhaka), dhaka)
        assertEquals("Good night", nightGreeting)
        assertNotEquals("Good morning", nightGreeting)
        assertEquals("শুভ রাত্রি", GreetingEngine.greetingFor(BanglaStrings, utcMillis(2026, 6, 15, 22, 10, dhaka), dhaka))

        // Timezone shift: 10:00 in Dhaka (UTC+6 = 04:00 UTC) is 00:00 EDT in New York (Night)
        val tenAmDhaka = utcMillis(2026, 6, 15, 10, 0, dhaka)
        assertEquals(TimeOfDayBucket.MORNING, GreetingEngine.bucketFor(tenAmDhaka, dhaka))
        assertEquals(TimeOfDayBucket.NIGHT, GreetingEngine.bucketFor(tenAmDhaka, ny))

        // Boundary wait calculation
        val waitFrom2330 = GreetingEngine.millisUntilNextBoundary(utcMillis(2026, 6, 15, 23, 30, dhaka), dhaka)
        assertEquals(30L * 60L * 1000L, waitFrom2330)
    }

    @Test
    fun financialPeriodEngineHandlesPartialInitialMonthLeapYearPaydayAndDst() {
        val dhaka = TimeZone.getTimeZone("Asia/Dhaka")
        val firstTrackDec28 = utcMillis(2026, 12, 28, 15, 20, dhaka)
        val dec30 = utcMillis(2026, 12, 30, 12, 0, dhaka)
        val decWin = FinancialPeriodEngine.currentCalendarMonthWindow(dec30, firstTrackDec28, dhaka)
        assertTrue(decWin.isPartialInitialMonth)
        assertEquals("2026-12", decWin.monthKey)
        assertEquals(utcMillis(2026, 12, 28, 0, 0, dhaka), decWin.startMillis)
        assertEquals(4, decWin.totalDaysInWindow)
        assertEquals(2, decWin.remainingDaysInWindow) // Dec 30, Dec 31

        // Rollover into Jan 1 -> Full calendar month automatically
        val jan1 = utcMillis(2027, 1, 1, 9, 0, dhaka)
        val janWin = FinancialPeriodEngine.currentCalendarMonthWindow(jan1, firstTrackDec28, dhaka)
        assertFalse(janWin.isPartialInitialMonth)
        assertEquals("2027-01", janWin.monthKey)
        assertEquals(utcMillis(2027, 1, 1, 0, 0, dhaka), janWin.startMillis)
        assertEquals(31, janWin.totalDaysInWindow)
        assertEquals(31, janWin.remainingDaysInWindow)

        // Leap year vs non-leap year February
        val feb2024 = FinancialPeriodEngine.calendarMonthWindow(2024, 2, null, utcMillis(2024, 2, 10, 8, 0, dhaka), dhaka)
        val feb2025 = FinancialPeriodEngine.calendarMonthWindow(2025, 2, null, utcMillis(2025, 2, 10, 8, 0, dhaka), dhaka)
        assertEquals(29, feb2024.totalDaysInWindow)
        assertEquals(28, feb2025.totalDaysInWindow)

        // Payday cycle (start day = 25) vs Calendar month independence
        val jan10 = utcMillis(2026, 1, 10, 12, 0, dhaka)
        val paydayWin = FinancialPeriodEngine.paydayBudgetCycleWindow(25, jan10, null, dhaka)
        assertTrue(paydayWin.isCustomPaydayCycle)
        assertEquals(utcMillis(2025, 12, 25, 0, 0, dhaka), paydayWin.startMillis)
        assertEquals(utcMillis(2026, 1, 25, 0, 0, dhaka), paydayWin.endExclusiveMillis)

        // DST Spring-Forward day count in New York (March 2026 full month must still be 31 days)
        val ny = TimeZone.getTimeZone("America/New_York")
        val mar2026 = FinancialPeriodEngine.calendarMonthWindow(2026, 3, null, utcMillis(2026, 3, 15, 12, 0, ny), ny)
        assertEquals(31, mar2026.totalDaysInWindow)
    }

    @Test
    fun safeToSpendAndBudgetAnalyticsDistinguishBasicVsAdjustedAndDateRanges() {
        val dhaka = TimeZone.getTimeZone("Asia/Dhaka")
        // Scenario: April 21 (10 days left in 30-day April: 21..30)
        // Budget limit = 10,000 BDT (1_000_000L minor), Spent = 6,000 BDT (600_000L minor) => Remaining = 4,000 BDT (400_000L)
        // Basic Daily = 400_000 / 10 = 40_000 (400 BDT/day)
        // Upcoming bill = 1,000 BDT (100_000L) due April 25 => Adjusted Daily = 300_000 / 10 = 30_000 (300 BDT/day)
        val now = utcMillis(2026, 4, 21, 10, 0, dhaka)
        val budget = BudgetEntity(
            id = "b_overall",
            name = "April Budget",
            categoryId = null,
            period = "MONTHLY",
            limitMinor = 1_000_000L,
            assignedMinor = 1_000_000L,
        )
        val txs = listOf(
            TransactionEntity(
                id = "tx_1",
                txType = "EXPENSE",
                amountMinor = 600_000L,
                reportingAmountMinor = 600_000L,
                accountId = "acc_cash",
                categoryId = "cat_food",
                txTimestampMillis = utcMillis(2026, 4, 5, 12, 0, dhaka),
            ),
        )
        val bills = listOf(
            RecurringBillEntity(
                id = "bill_wifi",
                title = "Internet",
                amountMinor = 100_000L,
                accountId = "acc_cash",
                categoryId = "cat_bills",
                schedule = "MONTHLY",
                nextDueMillis = utcMillis(2026, 4, 25, 10, 0, dhaka),
                active = true,
            ),
        )

        val metrics = BudgetAnalyticsEngine.computeBudgetMetrics(
            budget = budget,
            transactions = txs,
            bills = bills,
            nowMillis = now,
            timeZone = dhaka,
        )
        assertEquals(10, metrics.remainingDays)
        assertEquals(400_000L, metrics.remainingMinor)
        assertEquals(40_000L, metrics.basicDailySafeMinor)
        assertEquals(100_000L, metrics.upcomingBillsInWindowMinor)
        assertEquals(30_000L, metrics.adjustedDailySafeMinor)
        assertEquals(BudgetTrackStatus.ON_TRACK, metrics.trackStatus)

        val heroSafe = SafeToSpendEngine.calculate(
            liquidBalanceMinor = 2_000_000L,
            upcomingBillsMinor = 100_000L,
            savingsReserveMinor = 0L,
            overallBudgetRemainingMinor = 400_000L,
            nowMillis = now,
            daysRemainingOverride = 10,
            totalDaysOverride = 30,
            timeZone = dhaka,
        )
        assertEquals(40_000L, heroSafe.basicSafePerDayMinor)
        assertEquals(30_000L, heroSafe.adjustedSafePerDayMinor)

        // Custom date-range budget filtering
        val customBudget = BudgetEntity(
            id = "b_trip",
            name = "Eid Trip",
            categoryId = "cat_transport",
            period = "CUSTOM",
            limitMinor = 500_000L,
            startDateMillis = utcMillis(2026, 4, 15, 0, 0, dhaka),
            endDateMillis = utcMillis(2026, 4, 24, 0, 0, dhaka),
        )
        val tripTxs = listOf(
            TransactionEntity(
                id = "t_in",
                txType = "EXPENSE",
                amountMinor = 200_000L,
                reportingAmountMinor = 200_000L,
                accountId = "acc_cash",
                categoryId = "cat_transport",
                txTimestampMillis = utcMillis(2026, 4, 18, 12, 0, dhaka),
            ),
            TransactionEntity(
                id = "t_out",
                txType = "EXPENSE",
                amountMinor = 900_000L,
                reportingAmountMinor = 900_000L,
                accountId = "acc_cash",
                categoryId = "cat_transport",
                txTimestampMillis = utcMillis(2026, 4, 2, 12, 0, dhaka),
            ),
        )
        val tripMetrics = BudgetAnalyticsEngine.computeBudgetMetrics(
            budget = customBudget,
            transactions = tripTxs,
            bills = emptyList(),
            nowMillis = now,
            timeZone = dhaka,
        )
        assertEquals(10, tripMetrics.totalDays)
        assertEquals(4, tripMetrics.remainingDays) // Apr 21..24 inclusive
        assertEquals(200_000L, tripMetrics.spentMinor)
        assertEquals(300_000L, tripMetrics.remainingMinor)
        assertEquals(75_000L, tripMetrics.basicDailySafeMinor)

        // Deterministic analysis summary (sparse data -> LOW confidence & insufficient history)
        val sparseSummary = BudgetAnalyticsEngine.buildAnalysisSummary(
            budgets = listOf(budget),
            metrics = listOf(metrics),
            transactions = txs,
            categories = listOf(CategoryEntity("cat_food", "Food", "খাবার", "EXPENSE", "restaurant", 0xFFFF786E)),
            nowMillis = now,
            timeZone = dhaka,
        )
        assertEquals(ConfidenceLevel.LOW, sparseSummary.confidence)
        assertFalse(sparseSummary.hasSufficientHistory)

        // Prompt builder + JSON parser check
        val prompt = BudgetAiAssistant.buildGroundedPrompt(sparseSummary, "BDT", AppLanguage.BN, true)
        assertTrue(prompt.contains("sufficientHistory=false"))
        assertTrue(prompt.contains("April Budget"))
        val parsed = BudgetAiAssistant.parseAdviceJson(
            jsonString = """
                {
                  "headline": "বাজেট নিয়ন্ত্রণে আছে",
                  "patternSummary": "এ পর্যন্ত ৬,০০০ টাকা খরচ হয়েছে।",
                  "exceedRiskSummary": "কম ঝুঁকি।",
                  "dailyAllowanceNote": "মূল দৈনিক ৪০০ টাকা, বিল বাদে ৩০০ টাকা।",
                  "categoryRecommendations": ["খাবার খরচ নজরে রাখুন"],
                  "highSpendAlerts": [],
                  "confidenceExplanation": "সীমিত ইতিহাসের কারণে প্রাথমিক অনুমান।"
                }
            """.trimIndent(),
            fallbackRisk = ExceedRiskLevel.LOW,
            modelUsed = "gemini-4-hydrogen",
        )
        assertEquals("বাজেট নিয়ন্ত্রণে আছে", parsed.headline)
        assertEquals(1, parsed.categoryRecommendations.size)
        assertEquals("gemini-4-hydrogen", parsed.modelUsed)
    }

    @Test
    fun roomMigration2To3PreservesExistingDataAndAddsBudgetRangeAndSnapshots() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<android.content.Context>()
        val dbName = "hisab_migration_v2_v3_${System.nanoTime()}.db"

        val v2Config = SupportSQLiteOpenHelper.Configuration.builder(context)
            .name(dbName)
            .callback(object : SupportSQLiteOpenHelper.Callback(2) {
                override fun onCreate(db: SupportSQLiteDatabase) {
                    db.execSQL("CREATE TABLE IF NOT EXISTS `accounts` (`id` TEXT NOT NULL, `name` TEXT NOT NULL, `accountType` TEXT NOT NULL, `currency` TEXT NOT NULL, `openingBalanceMinor` INTEGER NOT NULL, `creditLimitMinor` INTEGER NOT NULL, `statementDay` INTEGER NOT NULL, `dueDay` INTEGER NOT NULL, `archived` INTEGER NOT NULL, `createdAtMillis` INTEGER NOT NULL, PRIMARY KEY(`id`))")
                    db.execSQL("CREATE TABLE IF NOT EXISTS `categories` (`id` TEXT NOT NULL, `nameEn` TEXT NOT NULL, `nameBn` TEXT NOT NULL, `kind` TEXT NOT NULL, `iconKey` TEXT NOT NULL, `colorHex` INTEGER NOT NULL, `parentId` TEXT, `isFavorite` INTEGER NOT NULL, `archived` INTEGER NOT NULL, PRIMARY KEY(`id`))")
                    db.execSQL("CREATE TABLE IF NOT EXISTS `transactions` (`id` TEXT NOT NULL, `txType` TEXT NOT NULL, `amountMinor` INTEGER NOT NULL, `originalCurrency` TEXT NOT NULL, `reportingAmountMinor` INTEGER NOT NULL, `reportingCurrency` TEXT NOT NULL, `exchangeRate` TEXT NOT NULL, `exchangeRateDate` TEXT NOT NULL, `categoryId` TEXT, `accountId` TEXT NOT NULL, `toAccountId` TEXT, `txTimestampMillis` INTEGER NOT NULL, `description` TEXT NOT NULL, `merchant` TEXT NOT NULL, `notes` TEXT NOT NULL, `tagsCsv` TEXT NOT NULL, `attachmentUri` TEXT, `status` TEXT NOT NULL, `syncState` TEXT NOT NULL, `createdAtMillis` INTEGER NOT NULL, `updatedAtMillis` INTEGER NOT NULL, PRIMARY KEY(`id`))")
                    db.execSQL("CREATE INDEX IF NOT EXISTS `index_transactions_txTimestampMillis` ON `transactions` (`txTimestampMillis`)")
                    db.execSQL("CREATE INDEX IF NOT EXISTS `index_transactions_accountId` ON `transactions` (`accountId`)")
                    db.execSQL("CREATE INDEX IF NOT EXISTS `index_transactions_categoryId` ON `transactions` (`categoryId`)")
                    db.execSQL("CREATE TABLE IF NOT EXISTS `budgets` (`id` TEXT NOT NULL, `name` TEXT NOT NULL, `categoryId` TEXT, `period` TEXT NOT NULL, `limitMinor` INTEGER NOT NULL, `assignedMinor` INTEGER NOT NULL, `groupType` TEXT NOT NULL, `rollover` INTEGER NOT NULL, `createdAtMillis` INTEGER NOT NULL, `updatedAtMillis` INTEGER NOT NULL, PRIMARY KEY(`id`))")
                    db.execSQL("CREATE INDEX IF NOT EXISTS `index_budgets_categoryId` ON `budgets` (`categoryId`)")
                    db.execSQL("CREATE TABLE IF NOT EXISTS `debts` (`id` TEXT NOT NULL, `personName` TEXT NOT NULL, `direction` TEXT NOT NULL, `originalMinor` INTEGER NOT NULL, `remainingMinor` INTEGER NOT NULL, `currency` TEXT NOT NULL, `dueDateMillis` INTEGER, `notes` TEXT NOT NULL, `settled` INTEGER NOT NULL, `createdAtMillis` INTEGER NOT NULL, PRIMARY KEY(`id`))")
                    db.execSQL("CREATE TABLE IF NOT EXISTS `recurring_bills` (`id` TEXT NOT NULL, `title` TEXT NOT NULL, `amountMinor` INTEGER NOT NULL, `currency` TEXT NOT NULL, `accountId` TEXT NOT NULL, `categoryId` TEXT, `schedule` TEXT NOT NULL, `billType` TEXT NOT NULL, `nextDueMillis` INTEGER NOT NULL, `active` INTEGER NOT NULL, `lastPaidMillis` INTEGER, PRIMARY KEY(`id`))")
                    db.execSQL("CREATE INDEX IF NOT EXISTS `index_recurring_bills_nextDueMillis` ON `recurring_bills` (`nextDueMillis`)")
                    db.execSQL("CREATE TABLE IF NOT EXISTS `savings_goals` (`id` TEXT NOT NULL, `title` TEXT NOT NULL, `targetMinor` INTEGER NOT NULL, `savedMinor` INTEGER NOT NULL, `currency` TEXT NOT NULL, `targetDateMillis` INTEGER, `categoryLabel` TEXT NOT NULL, `completed` INTEGER NOT NULL, `createdAtMillis` INTEGER NOT NULL, PRIMARY KEY(`id`))")
                    db.execSQL("CREATE TABLE IF NOT EXISTS `journal_entries` (`id` TEXT NOT NULL, `title` TEXT NOT NULL, `content` TEXT NOT NULL, `mood` TEXT NOT NULL, `entryDateMillis` INTEGER NOT NULL, `linkedTransactionId` TEXT, `createdAtMillis` INTEGER NOT NULL, PRIMARY KEY(`id`))")
                    db.execSQL("CREATE INDEX IF NOT EXISTS `index_journal_entries_entryDateMillis` ON `journal_entries` (`entryDateMillis`)")

                    db.execSQL("INSERT INTO `accounts` VALUES ('acc_legacy', 'Cash Wallet', 'CASH', 'BDT', 50000, 0, 1, 15, 0, 1700000000000)")
                    db.execSQL("INSERT INTO `budgets` VALUES ('b_legacy', 'Food Budget', 'cat_food', 'MONTHLY', 400000, 400000, 'FLEXIBLE', 0, 1700000000000, 1700000000000)")
                }

                override fun onUpgrade(db: SupportSQLiteDatabase, oldVersion: Int, newVersion: Int) = Unit
            })
            .build()

        FrameworkSQLiteOpenHelperFactory().create(v2Config).use { helper ->
            helper.writableDatabase.close()
        }

        val migratedDb = androidx.room.Room.databaseBuilder(context, HisabDatabase::class.java, dbName)
            .addMigrations(
                HisabDatabase.MIGRATION_1_2,
                HisabDatabase.MIGRATION_2_3,
                HisabDatabase.MIGRATION_3_4,
                HisabDatabase.MIGRATION_4_5,
            )
            .allowMainThreadQueries()
            .build()

        try {
            val dao = migratedDb.hisabDao()
            val accounts = dao.getAllAccountsOnce()
            val budgets = dao.getAllBudgetsOnce()
            assertEquals(1, accounts.size)
            assertEquals("Cash Wallet", accounts.first().name)
            assertEquals(1, budgets.size)
            assertEquals("Food Budget", budgets.first().name)
            assertEquals("", budgets.first().notes)

            dao.upsertMonthlySnapshots(
                listOf(
                    MonthlyReportSnapshotEntity(
                        monthKey = "2026-12",
                        year = 2026,
                        monthIndex = 12,
                        periodStartMillis = 1L,
                        periodEndMillis = 2L,
                        incomeMinor = 1000L,
                        expenseMinor = 400L,
                        netFlowMinor = 600L,
                    )
                )
            )
            assertEquals(1, dao.getAllMonthlySnapshotsOnce().size)
        } finally {
            migratedDb.close()
            context.deleteDatabase(dbName)
        }
    }

    @Test
    fun homeDashboardDisplaysNightGreetingAndBasicVsAdjustedSafeToSpend() {
        val dhaka = TimeZone.getTimeZone("Asia/Dhaka")
        val nightMs = utcMillis(2026, 12, 28, 22, 15, dhaka)
        val periodWin = FinancialPeriodEngine.currentCalendarMonthWindow(nightMs, nightMs, dhaka)
        val safeBreakdown = SafeToSpendEngine.calculate(
            liquidBalanceMinor = 2_000_000L,
            upcomingBillsMinor = 100_000L,
            savingsReserveMinor = 0L,
            overallBudgetRemainingMinor = 400_000L,
            nowMillis = nightMs,
            daysRemainingOverride = 4,
            totalDaysOverride = 4,
            activeBudgetName = "Monthly Budget",
            upcomingBillsCount = 1,
            timeZone = dhaka,
        )
        val state = HisabUiState(
            ready = true,
            strings = BanglaStrings,
            prefs = UserPreferences(
                language = AppLanguage.BN,
                themeMode = ThemeMode.DARK,
                useBanglaDigits = true,
                reducedMotion = true,
            ),
            clockNowMillis = nightMs,
            timeZoneId = dhaka.id,
            greetingText = GreetingEngine.greetingFor(BanglaStrings, nightMs, dhaka),
            activePeriodWindow = periodWin,
            safeToSpend = safeBreakdown,
            accounts = listOf(AccountEntity("acc_cash", "Cash", "CASH", "BDT", 2_000_000L)),
            accountBalances = mapOf("acc_cash" to 2_000_000L),
            liquidBalanceMinor = 2_000_000L,
        )

        composeRule.setContent {
            HisabTheme(themeMode = ThemeMode.DARK, isBangla = true, userReducedMotion = true) {
                HomeDashboardScreen(
                    state = state,
                    onTogglePrivacy = {},
                    onOpenSettings = {},
                    onQuickAdd = { _, _, _ -> },
                    onOpenLedger = {},
                    onOpenBudgets = {},
                    onEditTransaction = {},
                )
            }
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithText("শুভ রাত্রি").assertIsDisplayed()
        composeRule.onNodeWithTag("home_partial_month_badge").assertDoesNotExist()
        composeRule.onNodeWithText(BanglaStrings.partialFirstMonthBadge).assertDoesNotExist()
        composeRule.onNodeWithTag("home_today_date_badge").assertIsDisplayed()
        val expectedBanglaDate = FinancialPeriodEngine.formatShortDate(nightMs, isBangla = true, timeZone = dhaka)
        composeRule.onNodeWithText(expectedBanglaDate, useUnmergedTree = true).assertIsDisplayed()
        composeRule.onNodeWithTag("safe_to_spend_pill").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText(BanglaStrings.basicSafeToSpendLabel).assertIsDisplayed()
        composeRule.onNodeWithText(BanglaStrings.adjustedSafeToSpendLabel).assertIsDisplayed()
    }

    @Test
    fun planHubRendersSmartAiAnalysisAndDailyWeeklyMonthlyCustomPeriods() {
        val sampleBudget = BudgetEntity(
            id = "b_food",
            name = "Food",
            categoryId = "cat_food",
            period = "WEEKLY",
            limitMinor = 700_000L,
        )
        val metrics = BudgetAnalyticsEngine.computeBudgetMetrics(
            budget = sampleBudget,
            transactions = emptyList(),
            bills = emptyList(),
        )
        val deterministic = BudgetAnalyticsEngine.buildAnalysisSummary(
            budgets = listOf(sampleBudget),
            metrics = listOf(metrics),
            transactions = emptyList(),
            categories = listOf(CategoryEntity("cat_food", "Food", "খাবার", "EXPENSE", "restaurant", 0xFFFF786E)),
        )
        val state = HisabUiState(
            ready = true,
            strings = EnglishStrings,
            prefs = UserPreferences(language = AppLanguage.EN, themeMode = ThemeMode.DARK, reducedMotion = true),
            budgets = listOf(sampleBudget),
            budgetMetricsMap = mapOf(sampleBudget.id to metrics),
            deterministicBudgetAnalysis = deterministic,
            budgetAiState = BudgetAiUiState.Success(
                BudgetAiAdvice(
                    headline = "Food budget is well paced",
                    patternSummary = "No overspending detected this week.",
                    exceedRiskSummary = "Low risk of exceeding limit.",
                    dailyAllowanceNote = "Basic and adjusted daily limits align.",
                    categoryRecommendations = listOf("Keep daily food under ৳1,000."),
                    highSpendAlerts = emptyList(),
                    confidenceExplanation = "Early estimate based on limited history.",
                    modelUsed = "gemini-4-hydrogen",
                ),
                generatedAtMillis = 1000L,
            ),
            categories = listOf(CategoryEntity("cat_food", "Food", "খাবার", "EXPENSE", "restaurant", 0xFFFF786E)),
        )

        composeRule.setContent {
            HisabTheme(themeMode = ThemeMode.DARK, userReducedMotion = true) {
                PlanHubScreen(
                    state = state,
                    onToggleZeroBased = {},
                    onSaveBudget = {},
                    onDeleteBudget = {},
                    onAnalyzeBudgets = {},
                    onSaveBill = {},
                    onMarkBillPaid = {},
                    onDeleteBill = {},
                    onSaveDebt = {},
                    onRepayDebt = { _, _, _ -> },
                    onDeleteDebt = {},
                    onSaveGoal = {},
                    onAdjustGoal = { _, _ -> },
                    onDeleteGoal = {},
                )
            }
        }
        composeRule.waitForIdle()
        composeRule.onNode(hasScrollAction()).performScrollToNode(hasTestTag("smart_budget_analysis_card"))
        composeRule.onNodeWithTag("smart_budget_analysis_card").assertIsDisplayed()
        composeRule.onNodeWithText("Food budget is well paced").assertIsDisplayed()
        composeRule.onNodeWithText(EnglishStrings.aiBudgetInsufficientHistoryNote).assertIsDisplayed()

        // Scroll back to Add Budget button, open dialog and verify all 4 period chips (Daily, Weekly, Monthly, Custom)
        composeRule.onNode(hasScrollAction()).performScrollToNode(androidx.compose.ui.test.hasText(EnglishStrings.addBudget))
        composeRule.onNodeWithText(EnglishStrings.addBudget).performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("budget_period_DAILY").assertIsDisplayed()
        composeRule.onNodeWithTag("budget_period_WEEKLY").assertIsDisplayed()
        composeRule.onNodeWithTag("budget_period_MONTHLY").assertIsDisplayed()
        composeRule.onNodeWithTag("budget_period_CUSTOM").assertIsDisplayed()
    }

    @Test
    fun monthlyReportEngineComputesCalendarMonthsWithPartialFirstMonthAndSharedShare() {
        val dhaka = TimeZone.getTimeZone("Asia/Dhaka")
        val firstStart = utcMillis(2025, 12, 28, 10, 0, dhaka)
        val decTxMs = utcMillis(2025, 12, 29, 15, 0, dhaka)
        val janIncomeMs = utcMillis(2026, 1, 2, 9, 0, dhaka)
        val janExpMs = utcMillis(2026, 1, 10, 14, 0, dhaka)
        val nowMs = utcMillis(2026, 1, 20, 12, 0, dhaka)

        val cats = listOf(
            CategoryEntity("cat_food", "Food", "খাবার", "EXPENSE", "restaurant", 0xFFFF786E),
            CategoryEntity("cat_salary", "Salary", "বেতন", "INCOME", "work", 0xFF34C759),
        )
        val txs = listOf(
            TransactionEntity("t1", "EXPENSE", 40_000L, "BDT", 40_000L, "BDT", "1.00", "", "cat_food", "acc_cash", txTimestampMillis = decTxMs),
            TransactionEntity("t2", "INCOME", 500_000L, "BDT", 500_000L, "BDT", "1.00", "", "cat_salary", "acc_cash", txTimestampMillis = janIncomeMs),
            TransactionEntity("t3", "EXPENSE", 100_000L, "BDT", 100_000L, "BDT", "1.00", "", "cat_food", "acc_cash", txTimestampMillis = janExpMs),
        )
        val reports = MonthlyReportEngine.computeAllMonthlyReports(
            transactions = txs,
            budgets = listOf(BudgetEntity("b1", "Monthly Overall", null, "MONTHLY", 250_000L)),
            categories = cats,
            firstTrackingDateMillis = firstStart,
            nowMillis = nowMs,
            timeZone = dhaka,
            sharedExpenseUserShareInRange = { s, e -> if (janExpMs in s until e) 25_000L else 0L },
        )

        assertEquals(2, reports.size)
        val janReport = reports.first { it.monthKey == "2026-01" }
        val decReport = reports.first { it.monthKey == "2025-12" }

        assertFalse(janReport.window.isPartialInitialMonth)
        assertTrue(decReport.window.isPartialInitialMonth)
        assertEquals(4, decReport.window.totalDaysInWindow)

        assertEquals(500_000L, janReport.incomeMinor)
        assertEquals(100_000L, janReport.personalExpenseMinor)
        assertEquals(25_000L, janReport.sharedExpenseShareMinor)
        assertEquals(125_000L, janReport.totalExpenseMinor)
        assertEquals(375_000L, janReport.netFlowMinor)
        assertEquals(375_000L, janReport.savingsMinor)
        assertEquals("cat_food", janReport.highestCategory?.categoryId)
        assertEquals(31, janReport.dailySeries.size)
    }

    @Test
    fun periodComparisonHandlesZeroBaselineAndMultiMonthComparisons() {
        val dhaka = TimeZone.getTimeZone("Asia/Dhaka")
        val nowMs = utcMillis(2026, 4, 15, 12, 0, dhaka)
        val cats = listOf(CategoryEntity("cat_food", "Food", "খাবার", "EXPENSE", "restaurant", 0xFFFF786E))
        val txs = listOf(
            TransactionEntity("t1", "EXPENSE", 100_000L, "BDT", 100_000L, "BDT", "1.00", "", "cat_food", "acc_cash", txTimestampMillis = utcMillis(2026, 3, 10, 12, 0, dhaka)),
            TransactionEntity("t2", "EXPENSE", 150_000L, "BDT", 150_000L, "BDT", "1.00", "", "cat_food", "acc_cash", txTimestampMillis = utcMillis(2026, 4, 10, 12, 0, dhaka)),
        )
        val reports = MonthlyReportEngine.computeAllMonthlyReports(
            transactions = txs,
            budgets = emptyList(),
            categories = cats,
            firstTrackingDateMillis = utcMillis(2026, 3, 1, 0, 0, dhaka),
            nowMillis = nowMs,
            timeZone = dhaka,
        )
        val aprReport = reports.first { it.monthKey == "2026-04" }

        val vsLast = MonthlyReportEngine.buildComparison(
            mode = ComparisonMode.THIS_VS_LAST,
            selectedMonthReport = aprReport,
            allReports = reports,
            transactions = txs,
            categories = cats,
            isBangla = false,
            nowMillis = nowMs,
            timeZone = dhaka,
        )
        assertTrue(vsLast.hasBaselineData)
        assertEquals(50_000L, vsLast.expenseDiffMinor)
        assertEquals(500, vsLast.expensePercentChangeX10) // +50.0%
        assertEquals("+50%", MonthlyReportEngine.formatPercentX10(vsLast.expensePercentChangeX10, useBanglaDigits = false))

        val vsSameYear = MonthlyReportEngine.buildComparison(
            mode = ComparisonMode.PREV_VS_SAME_YEAR,
            selectedMonthReport = aprReport,
            allReports = reports,
            transactions = txs,
            categories = cats,
            isBangla = false,
            nowMillis = nowMs,
            timeZone = dhaka,
        )
        assertFalse(vsSameYear.hasBaselineData)
        assertNull(vsSameYear.expensePercentChangeX10)
    }

    @Test
    fun monthlyReportSnapshotsPersistInRoomAcrossReloads() {
        runBlocking {
            val context = ApplicationProvider.getApplicationContext<android.content.Context>()
            val db = androidx.room.Room.inMemoryDatabaseBuilder(context, HisabDatabase::class.java)
                .allowMainThreadQueries()
                .build()
            try {
                val dao = db.hisabDao()
                val dhaka = TimeZone.getTimeZone("Asia/Dhaka")
                val window = FinancialPeriodEngine.calendarMonthWindow(2026, 2, nowMillis = utcMillis(2026, 3, 5, 12, 0, dhaka), timeZone = dhaka)
                val rep = MonthlyReportEngine.buildMonthlyReport(
                    window = window,
                    windowTransactions = listOf(
                        TransactionEntity("t1", "EXPENSE", 45_000L, "BDT", 45_000L, "BDT", "1.00", "", "cat_food", "acc_cash", txTimestampMillis = utcMillis(2026, 2, 12, 12, 0, dhaka)),
                    ),
                    allBudgets = emptyList(),
                    catsById = mapOf("cat_food" to CategoryEntity("cat_food", "Food", "খাবার", "EXPENSE", "restaurant", 0xFFFF786E)),
                    timeZone = dhaka,
                )
                val snap = MonthlyReportEngine.toSnapshotEntity(rep, "BDT")
                assertTrue(MonthlyReportEngine.snapshotsDiffer(null, snap))
                dao.upsertMonthlySnapshots(listOf(snap))
                val saved = dao.getAllMonthlySnapshotsOnce()
                assertEquals(1, saved.size)
                assertEquals("2026-02", saved.first().monthKey)
                assertEquals(45_000L, saved.first().expenseMinor)
                assertFalse(MonthlyReportEngine.snapshotsDiffer(saved.first(), snap.copy(updatedAtMillis = snap.updatedAtMillis + 999L)))

                val restored = MonthlyReportEngine.fromSnapshotEntity(saved.first())
                assertTrue(restored.fromPersistedSnapshot)
                assertEquals(45_000L, restored.totalExpenseMinor)
                assertEquals(28, restored.dailySeries.size)
            } finally {
                db.close()
            }
        }
    }

    @Test
    fun insightsScreenRendersMonthlyReportHubComparisonAndDrilldownDialog() {
        val dhaka = TimeZone.getTimeZone("Asia/Dhaka")
        val nowMs = utcMillis(2026, 4, 15, 12, 0, dhaka)
        val cats = listOf(CategoryEntity("cat_food", "Food", "খাবার", "EXPENSE", "restaurant", 0xFFFF786E))
        val txs = listOf(
            TransactionEntity("t1", "EXPENSE", 80_000L, "BDT", 80_000L, "BDT", "1.00", "", "cat_food", "acc_cash", txTimestampMillis = utcMillis(2026, 3, 8, 12, 0, dhaka), merchant = "Bazaar"),
            TransactionEntity("t2", "EXPENSE", 120_000L, "BDT", 120_000L, "BDT", "1.00", "", "cat_food", "acc_cash", txTimestampMillis = utcMillis(2026, 4, 10, 12, 0, dhaka), merchant = "Cafe"),
        )
        val reports = MonthlyReportEngine.computeAllMonthlyReports(
            transactions = txs,
            budgets = emptyList(),
            categories = cats,
            firstTrackingDateMillis = utcMillis(2026, 3, 1, 0, 0, dhaka),
            nowMillis = nowMs,
            timeZone = dhaka,
        )
        val state = HisabUiState(
            ready = true,
            strings = EnglishStrings,
            prefs = UserPreferences(language = AppLanguage.EN, themeMode = ThemeMode.DARK, reducedMotion = true),
            categories = cats,
            transactions = txs,
            monthlyReports = reports,
            clockNowMillis = nowMs,
            timeZoneId = dhaka.id,
        )

        composeRule.setContent {
            HisabTheme(themeMode = ThemeMode.DARK, userReducedMotion = true) {
                InsightsScreen(
                    state = state,
                    onExportCsv = { "" },
                    onOpenSplitter = {},
                )
            }
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("insights_scroll_list").performScrollToNode(hasTestTag("monthly_report_hub"))
        composeRule.onNodeWithTag("monthly_report_hub").assertIsDisplayed()
        composeRule.onNodeWithTag("monthly_report_month_pill_2026-04").assertIsDisplayed()
        composeRule.onNodeWithTag("insights_scroll_list").performScrollToNode(hasTestTag("period_comparison_card"))
        composeRule.onNodeWithTag("period_comparison_card").assertIsDisplayed()
        composeRule.onNodeWithTag("compare_mode_CUSTOM_RANGE").performClick()
        composeRule.waitForIdle()

        // Tap category slice in Monthly Report Hub to inspect drilldown transactions dialog
        composeRule.onNodeWithTag("insights_scroll_list").performScrollToNode(hasTestTag("report_cat_slice_cat_food"))
        composeRule.onNodeWithTag("report_cat_slice_cat_food").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("report_drilldown_dialog").assertIsDisplayed()
        composeRule.onNodeWithText("Cafe").assertIsDisplayed()
    }

    @Test
    fun hisabIdGeneratorAndProfilePictureCompressWithinStrict60KbCap() {
        val ids = (1..25).map { HisabIdGenerator.generate() }.toSet()
        assertEquals(25, ids.size)
        ids.forEach { id ->
            assertTrue("Expected valid non-ambiguous 9-char ID: $id", HisabIdGenerator.isStrictGeneratedId(id))
            assertFalse(id.any { it in setOf('0', 'O', '1', 'I', 'L') })
        }
        assertEquals("ABCD23456", HisabIdGenerator.normalize(" abcd-23456 "))

        val largeBmp = Bitmap.createBitmap(1024, 768, Bitmap.Config.ARGB_8888).apply {
            eraseColor(android.graphics.Color.rgb(34, 150, 243))
        }
        try {
            val dataUri = ProfilePictureHelper.compressBitmapToDataUri(largeBmp)
            assertTrue(dataUri.startsWith("data:image/jpeg;base64,"))
            val approxBytes = ProfilePictureHelper.estimatedByteSize(dataUri)
            assertTrue("Avatar size $approxBytes exceeded 60 KB cap", approxBytes in 1..ProfilePictureHelper.MAX_AVATAR_BYTES)
            val decoded = ProfilePictureHelper.decodeDataUriBitmap(dataUri)
            assertTrue("Expected decodable bitmap", decoded != null && decoded.width == decoded.height)
            decoded?.recycle()
        } finally {
            largeBmp.recycle()
        }
        assertEquals("ER", ProfilePictureHelper.initialsFor("Edgar Rahman"))
    }

    @Test
    fun socialDomainRulesEnforceFriendMonitoringAndScopeSecurity() {
        // Self & blocked friend requests
        assertEquals(
            SocialValidationError.SELF_ACTION,
            SocialDomainRules.validateFriendRequest("u1", "u1", emptySet(), blockedEitherWay = false),
        )
        assertEquals(
            SocialValidationError.BLOCKED,
            SocialDomainRules.validateFriendRequest("u1", "u2", emptySet(), blockedEitherWay = true),
        )
        assertEquals(
            SocialValidationError.ALREADY_FRIENDS,
            SocialDomainRules.validateFriendRequest("u1", "u2", setOf("u2"), blockedEitherWay = false),
        )
        assertEquals(
            SocialValidationError.NONE,
            SocialDomainRules.validateFriendRequest("u1", "u2", emptySet(), blockedEitherWay = false),
        )

        // Monitoring requires friendship, owner monitoringEnabled = true, and valid non-private scopes
        val targetOff = PublicProfileDoc(uid = "u2", hisabId = "HSB234567", displayName = "Rafi", monitoringEnabled = false)
        assertEquals(
            SocialValidationError.MONITORING_DISABLED,
            SocialDomainRules.validateMonitoringRequest("u1", targetOff, setOf("u2"), blockedEitherWay = false, listOf(MonitoringScope.SHARED_GROUPS.key)),
        )
        val targetOn = targetOff.copy(monitoringEnabled = true)
        assertEquals(
            SocialValidationError.NOT_FRIENDS,
            SocialDomainRules.validateMonitoringRequest("u1", targetOn, emptySet(), blockedEitherWay = false, listOf(MonitoringScope.SHARED_GROUPS.key)),
        )
        // Sanitizing scopes strips private/unknown scopes (e.g. PRIVATE_WALLETS)
        assertEquals(
            SocialValidationError.NO_SCOPES_SELECTED,
            SocialDomainRules.validateMonitoringRequest("u1", targetOn, setOf("u2"), blockedEitherWay = false, listOf("PRIVATE_WALLETS")),
        )
        assertEquals(
            listOf(MonitoringScope.SHARED_BUDGETS.key),
            SocialDomainRules.sanitizeScopes(listOf("PRIVATE_WALLETS", "shared_budgets", "PERSONAL_INCOME")),
        )
        assertEquals(
            SocialValidationError.NONE,
            SocialDomainRules.validateMonitoringRequest("u1", targetOn, setOf("u2"), blockedEitherWay = false, listOf(MonitoringScope.SHARED_SUMMARIES.key)),
        )
    }

    @Test
    fun settingsScreenRendersAll8SectionsAndPaydaySwitchWithMonitoringOffByDefault() {
        val defaultPrefs = UserPreferences()
        assertFalse(defaultPrefs.monitoringEnabled)
        assertEquals(1, defaultPrefs.budgetCycleStartDay)

        var selectedPayday = 1
        var monitoringToggledTo: Boolean? = null
        val state = HisabUiState(
            ready = true,
            strings = EnglishStrings,
            prefs = defaultPrefs.copy(hisabId = "ABCD23456", displayName = "Tariq Hasan", reducedMotion = true),
        )

        composeRule.setContent {
            HisabTheme(themeMode = ThemeMode.DARK, userReducedMotion = true) {
                SettingsScreen(
                    state = state,
                    onBack = {},
                    onLanguageChange = {},
                    onCurrencyChange = {},
                    onThemeModeChange = {},
                    onAccentChange = {},
                    onBanglaDigitsChange = {},
                    onPrivacyModeChange = {},
                    onSetPin = {},
                    onRemovePin = {},
                    onSaveAccount = {},
                    onGoogleSignedIn = {},
                    onSignOutComplete = {},
                    onSyncNow = {},
                    onDeleteAllData = {},
                    onImportCsv = { _, _ -> },
                    onExportJsonBackup = { "" },
                    onBudgetCycleStartDayChange = { selectedPayday = it },
                    onToggleMonitoringEnabled = { monitoringToggledTo = it },
                )
            }
        }
        composeRule.waitForIdle()

        // All 8 top-level Settings sections present
        val sectionTags = listOf(
            "settings_section_profile",
            "settings_section_friends",
            "settings_section_appearance",
            "settings_section_budget_prefs",
            "settings_section_notifications",
            "settings_section_privacy",
            "settings_section_backup",
            "settings_section_about",
        )
        sectionTags.forEach { tag ->
            composeRule.onNodeWithTag("settings_screen").performScrollToNode(hasTestTag(tag))
            composeRule.onNodeWithTag(tag).assertIsDisplayed()
        }

        // Verify Payday chip updates callback
        composeRule.onNodeWithTag("settings_screen").performScrollToNode(hasTestTag("payday_chip_15"))
        composeRule.onNodeWithTag("payday_chip_15").performClick()
        composeRule.waitForIdle()
        assertEquals(15, selectedPayday)

        // Expand Friends & Permissions and confirm monitoring master switch toggles safely from OFF
        composeRule.onNodeWithTag("settings_screen").performScrollToNode(hasTestTag("friends_expand_toggle"))
        composeRule.onNodeWithTag("friends_expand_toggle").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("settings_screen").performScrollToNode(hasTestTag("monitoring_master_switch"))
        composeRule.onNodeWithTag("monitoring_master_switch").performClick()
        composeRule.waitForIdle()
        assertEquals(true, monitoringToggledTo)
    }

    @Test
    fun sharedExpenseEngineHandlesExactSplitsSettlementsAdjustmentsAndRoleGuards() {
        // Equal split preserves exact minor units
        val memberPairs = listOf("me" to "Me", "rafi" to "Rafi", "tina" to "Tina")
        val equal = SharedExpenseEngine.splitEqually(10_000L, memberPairs)
        assertEquals(3, equal.size)
        assertEquals(10_000L, equal.sumOf { it.shareMinor })
        assertEquals(3_334L, equal[0].shareMinor)
        assertEquals(3_333L, equal[1].shareMinor)
        assertEquals(3_333L, equal[2].shareMinor)

        // Custom split validation rejects mismatch and negative values
        assertFalse(
            SharedExpenseEngine.validateCustomShares(
                10_000L,
                listOf(ExpenseShareEntry("me", "Me", 5_000L), ExpenseShareEntry("rafi", "Rafi", 4_999L)),
            )
        )
        assertFalse(
            SharedExpenseEngine.validateCustomShares(
                10_000L,
                listOf(ExpenseShareEntry("me", "Me", 12_000L), ExpenseShareEntry("rafi", "Rafi", -2_000L)),
            )
        )
        assertTrue(
            SharedExpenseEngine.validateCustomShares(
                10_000L,
                listOf(ExpenseShareEntry("me", "Me", 6_000L), ExpenseShareEntry("rafi", "Rafi", 4_000L)),
            )
        )

        val me = SharedGroupMemberEntity(id = "m1", groupId = "grp_1", memberKey = "me", displayName = "Me", uid = "u1", role = "OWNER")
        val rafi = SharedGroupMemberEntity(id = "m2", groupId = "grp_1", memberKey = "rafi", displayName = "Rafi", uid = "u2", role = "MEMBER")
        val tina = SharedGroupMemberEntity(id = "m3", groupId = "grp_1", memberKey = "tina", displayName = "Tina", uid = "u3", role = "MEMBER")
        val members = listOf(me, rafi, tina)

        // Me pays 9,000 split equally (3,000 each) -> Rafi & Tina owe Me 3,000 each
        val exp = SharedGroupExpenseEntity(
            id = "e1",
            groupId = "grp_1",
            title = "Hotel",
            paidByMemberKey = "me",
            paidByName = "Me",
            amountMinor = 9_000L,
            splitMode = "EQUAL",
            sharesJson = SharedExpenseEngine.serializeShares(SharedExpenseEngine.splitEqually(9_000L, memberPairs)),
            timestampMillis = 1_700_000_000_000L,
        )
        // Rafi makes a partial settlement of 1,000 to Me
        val partialSettle = SharedGroupSettlementEntity(
            id = "s1",
            groupId = "grp_1",
            fromMemberKey = "rafi",
            fromName = "Rafi",
            toMemberKey = "me",
            toName = "Me",
            amountMinor = 1_000L,
            timestampMillis = 1_700_000_050_000L,
        )
        // Adjustment: +500 credit to Tina
        val adj = SharedGroupAdjustmentEntity(
            id = "a1",
            groupId = "grp_1",
            memberKey = "tina",
            memberName = "Tina",
            amountDeltaMinor = 500L,
            reason = "Cash discount share",
            actorUid = "u1",
            actorName = "Me",
        )

        val summary = SharedExpenseEngine.computeGroupSummary("grp_1", members, listOf(exp), listOf(partialSettle), listOf(adj))
        val meBal = summary.memberSummaries.first { it.member.memberKey == "me" }
        val rafiBal = summary.memberSummaries.first { it.member.memberKey == "rafi" }
        val tinaBal = summary.memberSummaries.first { it.member.memberKey == "tina" }
        assertEquals(5_000L, meBal.netMinor) // +6000 owed - 1000 received
        assertEquals(-2_000L, rafiBal.netMinor) // -3000 + 1000 settled
        assertEquals(-2_500L, tinaBal.netMinor) // -3000 + 500 adjustment

        // Role & balance guards on remove member
        assertEquals(MemberRemovalError.NOT_OWNER, SharedExpenseEngine.validateRemoveMember(SharedExpenseEngine.ROLE_MEMBER, rafi, rafiBal))
        assertEquals(MemberRemovalError.CANNOT_REMOVE_OWNER, SharedExpenseEngine.validateRemoveMember(SharedExpenseEngine.ROLE_OWNER, me, meBal))
        assertEquals(MemberRemovalError.UNSETTLED_BALANCE, SharedExpenseEngine.validateRemoveMember(SharedExpenseEngine.ROLE_OWNER, rafi, rafiBal))

        // Full settlement clears Rafi's balance so owner can remove Rafi
        val fullSettle = SharedGroupSettlementEntity(
            id = "s2",
            groupId = "grp_1",
            fromMemberKey = "rafi",
            fromName = "Rafi",
            toMemberKey = "me",
            toName = "Me",
            amountMinor = 2_000L,
            timestampMillis = 1_700_000_090_000L,
        )
        val settledSummary = SharedExpenseEngine.computeGroupSummary("grp_1", members, listOf(exp), listOf(partialSettle, fullSettle), listOf(adj))
        val rafiSettled = settledSummary.memberSummaries.first { it.member.memberKey == "rafi" }
        assertEquals(0L, rafiSettled.netMinor)
        assertEquals(MemberRemovalError.NONE, SharedExpenseEngine.validateRemoveMember(SharedExpenseEngine.ROLE_OWNER, rafi, rafiSettled))

        // Personal-share report calculation counts ONLY user's share
        val myShare = SharedExpenseEngine.computePersonalShareInRange(
            userMemberKeys = setOf("me"),
            expenses = listOf(exp),
            startMillis = 1_699_000_000_000L,
            endExclusiveMillis = 1_701_000_000_000L,
        )
        assertEquals(3_000L, myShare)
    }

    @Test
    fun migration3To4PreservesSnapshotsAndCreatesSharedGroupTables() {
        val context = ApplicationProvider.getApplicationContext<android.content.Context>()
        val dbName = "test_hisab_migration_3_4.db"
        context.deleteDatabase(dbName)

        val config = SupportSQLiteOpenHelper.Configuration.builder(context)
            .name(dbName)
            .callback(object : SupportSQLiteOpenHelper.Callback(3) {
                override fun onCreate(db: SupportSQLiteDatabase) {
                    db.execSQL(
                        """
                        CREATE TABLE IF NOT EXISTS `monthly_report_snapshots` (
                            `monthKey` TEXT NOT NULL,
                            `year` INTEGER NOT NULL,
                            `month1Based` INTEGER NOT NULL,
                            `startMillis` INTEGER NOT NULL,
                            `endMillis` INTEGER NOT NULL,
                            `currency` TEXT NOT NULL,
                            `incomeMinor` INTEGER NOT NULL,
                            `expenseMinor` INTEGER NOT NULL,
                            `netMinor` INTEGER NOT NULL,
                            `savingsRateBp` INTEGER NOT NULL,
                            `transactionCount` INTEGER NOT NULL,
                            `topCategoryId` TEXT NOT NULL,
                            `topCategoryNameEn` TEXT NOT NULL,
                            `topCategoryNameBn` TEXT NOT NULL,
                            `topCategorySpentMinor` INTEGER NOT NULL,
                            `budgetLimitMinor` INTEGER NOT NULL,
                            `budgetUsedMinor` INTEGER NOT NULL,
                            `budgetUsedPercent` INTEGER NOT NULL,
                            `categoriesJson` TEXT NOT NULL,
                            `dailyExpenseJson` TEXT NOT NULL,
                            `updatedAtMillis` INTEGER NOT NULL,
                            PRIMARY KEY(`monthKey`)
                        )
                        """.trimIndent()
                    )
                    db.execSQL(
                        """
                        INSERT INTO `monthly_report_snapshots` VALUES (
                            '2026-03', 2026, 3, 1772301600000, 1774979999999, 'BDT',
                            5000000, 2100000, 2900000, 5800, 12,
                            'cat_food', 'Food', 'খাবার', 900000, 3000000, 2100000, 70,
                            '[]', '[]', 1774979999999
                        )
                        """.trimIndent()
                    )
                }

                override fun onUpgrade(db: SupportSQLiteDatabase, oldVersion: Int, newVersion: Int) = Unit
            })
            .build()

        val helper = FrameworkSQLiteOpenHelperFactory().create(config)
        val sqlite = helper.writableDatabase
        HisabDatabase.MIGRATION_3_4.migrate(sqlite)

        sqlite.query("SELECT monthKey, expenseMinor FROM monthly_report_snapshots").use { cursor ->
            assertTrue(cursor.moveToFirst())
            assertEquals("2026-03", cursor.getString(0))
            assertEquals(2_100_000L, cursor.getLong(1))
        }

        val tables = mutableSetOf<String>()
        sqlite.query("SELECT name FROM sqlite_master WHERE type='table'").use { cursor ->
            while (cursor.moveToNext()) tables.add(cursor.getString(0))
        }
        assertTrue(tables.contains("shared_groups"))
        assertTrue(tables.contains("shared_group_members"))
        assertTrue(tables.contains("shared_group_expenses"))
        assertTrue(tables.contains("shared_group_settlements"))
        assertTrue(tables.contains("shared_group_adjustments"))

        sqlite.close()
        helper.close()
        context.deleteDatabase(dbName)
    }

    @Test
    fun sharedSplitterScreenSwitchesToGroupsTabAndShowsCreateGroupControls() {
        val state = HisabUiState(
            ready = true,
            strings = EnglishStrings,
            prefs = UserPreferences(language = AppLanguage.EN, themeMode = ThemeMode.DARK, reducedMotion = true),
        )
        composeRule.setContent {
            HisabTheme(themeMode = ThemeMode.DARK, userReducedMotion = true) {
                SharedSplitterScreen(state = state, onBack = {})
            }
        }
        composeRule.waitForIdle()
        // Default tab preserves Quick Split controls
        composeRule.onNodeWithTag("splitter_empty_hint").assertIsDisplayed()

        // Switch to Persistent Groups tab
        composeRule.onNodeWithText(EnglishStrings.splitterTabGroups).performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("shared_groups_workspace").assertIsDisplayed()
        composeRule.onNodeWithTag("splitter_create_group_button").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("create_group_name_input").assertIsDisplayed()
    }
}
