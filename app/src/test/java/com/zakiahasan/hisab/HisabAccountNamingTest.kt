package com.zakiahasan.hisab

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTextClearance
import androidx.compose.ui.test.performTextInput
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.google.firebase.FirebaseApp
import com.zakiahasan.hisab.core.AccountFormController
import com.zakiahasan.hisab.core.AccountNameValidationError
import com.zakiahasan.hisab.core.HisabAccountType
import com.zakiahasan.hisab.data.HisabRepository
import com.zakiahasan.hisab.data.local.AccountEntity
import com.zakiahasan.hisab.data.local.DefaultSeedData
import com.zakiahasan.hisab.data.local.HisabDatabase
import com.zakiahasan.hisab.data.local.TransactionEntity
import com.zakiahasan.hisab.data.local.UserPreferences
import com.zakiahasan.hisab.data.remote.FirestoreSyncRepository
import com.zakiahasan.hisab.i18n.AppLanguage
import com.zakiahasan.hisab.i18n.BanglaStrings
import com.zakiahasan.hisab.i18n.EnglishStrings
import com.zakiahasan.hisab.ui.HisabUiState
import com.zakiahasan.hisab.ui.onboarding.OnboardingScreen
import com.zakiahasan.hisab.ui.screens.AccountsScreen
import com.zakiahasan.hisab.ui.screens.SettingsScreen
import com.zakiahasan.hisab.ui.theme.HisabTheme
import com.zakiahasan.hisab.ui.theme.ThemeMode
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w360dp-h800dp-xxhdpi")
class HisabAccountNamingTest {

    @get:Rule
    val composeRule = createComposeRule()

    private fun existingBaseAccounts(bangla: Boolean = false): List<AccountEntity> = listOf(
        AccountEntity(
            id = "acc_cash",
            name = if (bangla) BanglaStrings.formatAccountType("CASH") else "Cash",
            accountType = "CASH",
            currency = "BDT",
            openingBalanceMinor = 50_000L,
        ),
        AccountEntity(
            id = "acc_bank",
            name = if (bangla) BanglaStrings.formatAccountType("BANK") else "Bank",
            accountType = "BANK",
            currency = "BDT",
            openingBalanceMinor = 200_000L,
        ),
    )

    @Test
    fun accountFormControllerAutoNamesAllPresetsInEnglishAndBanglaAndValidatesCleanly() {
        val expectedEn = mapOf(
            HisabAccountType.CASH to "Cash",
            HisabAccountType.BKASH to "bKash",
            HisabAccountType.NAGAD to "Nagad",
            HisabAccountType.ROCKET to "Rocket",
            HisabAccountType.BANK to "Bank",
            HisabAccountType.SAVINGS to "Savings",
            HisabAccountType.CREDIT_CARD to "Credit Card",
        )
        val expectedBn = mapOf(
            HisabAccountType.CASH to BanglaStrings.formatAccountType("CASH"),
            HisabAccountType.BKASH to BanglaStrings.formatAccountType("BKASH"),
            HisabAccountType.NAGAD to BanglaStrings.formatAccountType("NAGAD"),
            HisabAccountType.ROCKET to BanglaStrings.formatAccountType("ROCKET"),
            HisabAccountType.BANK to BanglaStrings.formatAccountType("BANK"),
            HisabAccountType.SAVINGS to BanglaStrings.formatAccountType("SAVINGS"),
            HisabAccountType.CREDIT_CARD to BanglaStrings.formatAccountType("CREDIT_CARD"),
        )

        var enForm = AccountFormController.initialState(
            initialType = HisabAccountType.CASH,
            existingAccounts = emptyList(),
            strings = EnglishStrings,
            useBanglaDigits = false,
        )
        expectedEn.forEach { (type, expectedLabel) ->
            enForm = AccountFormController.onSelectType(
                state = enForm,
                newType = type,
                existingAccounts = emptyList(),
                strings = EnglishStrings,
                useBanglaDigits = false,
            )
            assertEquals(expectedLabel, enForm.name)
            val (validated, built) = AccountFormController.validateAndBuildAccount(
                state = enForm,
                existingAccounts = emptyList(),
                defaultCurrency = "BDT",
            )
            assertNull(validated.nameError)
            assertNotNull(built)
            assertEquals(type.key, built?.accountType)
            assertEquals(expectedLabel, built?.name)
        }

        var bnForm = AccountFormController.initialState(
            initialType = HisabAccountType.CASH,
            existingAccounts = emptyList(),
            strings = BanglaStrings,
            useBanglaDigits = true,
        )
        expectedBn.forEach { (type, expectedLabel) ->
            bnForm = AccountFormController.onSelectType(
                state = bnForm,
                newType = type,
                existingAccounts = emptyList(),
                strings = BanglaStrings,
                useBanglaDigits = true,
            )
            assertEquals(expectedLabel, bnForm.name)
            val (validated, built) = AccountFormController.validateAndBuildAccount(
                state = bnForm,
                existingAccounts = emptyList(),
                defaultCurrency = "BDT",
            )
            assertNull(validated.nameError)
            assertNotNull(built)
            assertEquals(type.key, built?.accountType)
            assertEquals(expectedLabel, built?.name)
        }
    }

    @Test
    fun accountFormControllerPreservesManualEditsHandlesDuplicatesAndRequiresCustomName() {
        val existingEn = existingBaseAccounts(bangla = false)

        // 1. Unique default suffix when Cash / Bank already exist
        var form = AccountFormController.initialState(
            initialType = HisabAccountType.BANK,
            existingAccounts = existingEn,
            strings = EnglishStrings,
            useBanglaDigits = false,
        )
        assertEquals("Bank 2", form.name)

        form = AccountFormController.onSelectType(
            state = form,
            newType = HisabAccountType.CASH,
            existingAccounts = existingEn,
            strings = EnglishStrings,
            useBanglaDigits = false,
        )
        assertEquals("Cash 2", form.name)

        // Bangla duplicate uses Bangla digits
        val existingBn = existingBaseAccounts(bangla = true)
        val bnCashForm = AccountFormController.initialState(
            initialType = HisabAccountType.CASH,
            existingAccounts = existingBn,
            strings = BanglaStrings,
            useBanglaDigits = true,
        )
        assertEquals("${BanglaStrings.formatAccountType("CASH")} ২", bnCashForm.name)

        // 2. Switching to CUSTOM clears auto-generated text and requires custom name
        var customForm = AccountFormController.onSelectType(
            state = form,
            newType = HisabAccountType.CUSTOM,
            existingAccounts = existingEn,
            strings = EnglishStrings,
            useBanglaDigits = false,
        )
        assertEquals("", customForm.name)
        val (emptyCustomState, emptyCustomEntity) = AccountFormController.validateAndBuildAccount(
            state = customForm,
            existingAccounts = existingEn,
            defaultCurrency = "BDT",
        )
        assertNull(emptyCustomEntity)
        assertEquals(AccountNameValidationError.EMPTY_CUSTOM, emptyCustomState.nameError)

        // 3. Manual edit is preserved when switching between types
        var editedForm = AccountFormController.onNameChanged(form, "Salary Vault")
        assertTrue(editedForm.hasUserEditedName)
        editedForm = AccountFormController.onSelectType(
            state = editedForm,
            newType = HisabAccountType.SAVINGS,
            existingAccounts = existingEn,
            strings = EnglishStrings,
            useBanglaDigits = false,
        )
        assertEquals("Salary Vault", editedForm.name)
        assertEquals(HisabAccountType.SAVINGS, editedForm.selectedType)

        // 4. Case-insensitive duplicate check blocks duplicate active account names, ignores archived
        val duplicateForm = AccountFormController.onNameChanged(form, "cash")
        val (dupState, dupEntity) = AccountFormController.validateAndBuildAccount(
            state = duplicateForm,
            existingAccounts = existingEn,
            defaultCurrency = "BDT",
        )
        assertNull(dupEntity)
        assertEquals(AccountNameValidationError.DUPLICATE_NAME, dupState.nameError)

        val archivedCash = listOf(existingEn.first().copy(archived = true))
        val (_, allowedEntity) = AccountFormController.validateAndBuildAccount(
            state = duplicateForm,
            existingAccounts = archivedCash,
            defaultCurrency = "BDT",
        )
        assertNotNull(allowedEntity)

        // 5. Raw enum names are formatted cleanly
        assertEquals("Credit Card", EnglishStrings.formatAccountType("CREDIT_CARD"))
        assertEquals("Custom", EnglishStrings.formatAccountType("CUSTOM"))
        assertEquals("Mobile Wallet", EnglishStrings.formatAccountType("MOBILE_WALLET"))
    }

    @Test
    fun repositoryAndSeedPreservesExistingAccountsTransactionsAndSupportsAllStartingTypes() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<android.content.Context>()
        if (FirebaseApp.getApps(context).isEmpty()) {
            FirebaseApp.initializeApp(context)
        }
        val db = Room.inMemoryDatabaseBuilder(context, HisabDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        try {
            val dao = db.hisabDao()
            val repo = HisabRepository(dao, FirestoreSyncRepository(context))

            // Pre-seed initial data + real user balance and transaction
            repo.ensureSeeded("BDT", "CASH", EnglishStrings)
            val seededCash = dao.getAllAccountsOnce().first { it.id == "acc_cash" }
                .copy(openingBalanceMinor = 123_400L)
            dao.upsertAccount(seededCash)
            val sampleTx = TransactionEntity(
                id = "tx_keep_1",
                txType = "EXPENSE",
                amountMinor = 25_000L,
                originalCurrency = "BDT",
                reportingAmountMinor = 25_000L,
                reportingCurrency = "BDT",
                exchangeRate = "1.00",
                accountId = "acc_cash",
                categoryId = "cat_food",
                description = "Lunch",
            )
            dao.upsertTransaction(sampleTx)

            // Completing onboarding with SAVINGS or CUSTOM adds the new account without touching existing records
            repo.ensureSeeded("BDT", "SAVINGS", EnglishStrings)
            repo.ensureSeeded("BDT", "CUSTOM:Family Petty Cash", EnglishStrings)

            val allAccounts = dao.getAllAccountsOnce()
            val allTxs = dao.getAllTransactionsOnce()
            assertEquals(123_400L, allAccounts.first { it.id == "acc_cash" }.openingBalanceMinor)
            assertEquals(1, allTxs.size)
            assertEquals("tx_keep_1", allTxs.first().id)

            val savings = allAccounts.firstOrNull { it.accountType == "SAVINGS" }
            assertNotNull(savings)
            assertEquals("Savings", savings?.name)

            val custom = allAccounts.firstOrNull { it.accountType == "CUSTOM" }
            assertNotNull(custom)
            assertEquals("Family Petty Cash", custom?.name)

            // Seed defaults in Bangla produce natural localized labels
            val bnDefaults = DefaultSeedData.defaultAccounts("BDT", "CREDIT_CARD", BanglaStrings)
            assertTrue(bnDefaults.any { it.accountType == "CREDIT_CARD" && it.name == BanglaStrings.formatAccountType("CREDIT_CARD") })
            assertTrue(bnDefaults.any { it.accountType == "BANK" && it.name == BanglaStrings.formatAccountType("BANK") })
        } finally {
            db.close()
        }
    }

    @Test
    fun accountsScreenPresetSelectionAutoPopulatesAndSavesWithoutTypingName() {
        val savedAccounts = mutableListOf<AccountEntity>()
        val existing = listOf(
            AccountEntity("acc_cash", "Cash", "CASH", "BDT", 50_000L),
        )
        val state = HisabUiState(
            prefs = UserPreferences(language = AppLanguage.EN, useBanglaDigits = false),
            strings = EnglishStrings,
            accounts = existing,
            ready = true,
        )

        composeRule.setContent {
            HisabTheme(themeMode = ThemeMode.DARK, userReducedMotion = true) {
                AccountsScreen(
                    state = state,
                    onBack = {},
                    onSaveAccount = { savedAccounts += it },
                )
            }
        }
        composeRule.waitForIdle()

        // Open dialog and verify every preset auto-populates cleanly
        composeRule.onNodeWithTag("add_account_button").performClick()
        composeRule.waitForIdle()

        val presetsToExpected = listOf(
            HisabAccountType.CASH to "Cash 2",
            HisabAccountType.BKASH to "bKash",
            HisabAccountType.NAGAD to "Nagad",
            HisabAccountType.ROCKET to "Rocket",
            HisabAccountType.BANK to "Bank",
            HisabAccountType.SAVINGS to "Savings",
            HisabAccountType.CREDIT_CARD to "Credit Card",
        )
        presetsToExpected.forEach { (type, expectedName) ->
            composeRule.onNodeWithTag("account_type_chip_${type.key}").performClick()
            composeRule.waitForIdle()
            composeRule.onNodeWithTag("add_account_name_input").assertTextContains(expectedName)
        }

        // Raw enum identifier CREDIT_CARD must never appear as UI text
        assertTrue(composeRule.onAllNodesWithText("CREDIT_CARD").fetchSemanticsNodes().isEmpty())

        // Save directly after selecting CREDIT_CARD without typing a single character
        composeRule.onNodeWithTag("save_account_button").performClick()
        composeRule.waitForIdle()

        assertEquals(1, savedAccounts.size)
        assertEquals("CREDIT_CARD", savedAccounts.first().accountType)
        assertEquals("Credit Card", savedAccounts.first().name)
        assertTrue(composeRule.onAllNodesWithText(EnglishStrings.accountNameRequired).fetchSemanticsNodes().isEmpty())

        // Re-open, verify manual edit preservation & Custom validation
        composeRule.onNodeWithTag("add_account_button").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("account_type_chip_CUSTOM").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("save_account_button").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText(EnglishStrings.customAccountNameRequired).assertIsDisplayed()

        // Enter custom name and verify switching preset preserves user's custom entry
        composeRule.onNodeWithTag("add_account_name_input").performTextInput("Emergency Stash")
        composeRule.onNodeWithTag("account_type_chip_SAVINGS").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("add_account_name_input").assertTextContains("Emergency Stash")

        // Duplicate name shows clear duplicate validation error
        composeRule.onNodeWithTag("add_account_name_input").performTextClearance()
        composeRule.onNodeWithTag("add_account_name_input").performTextInput("Cash")
        composeRule.onNodeWithTag("save_account_button").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText(EnglishStrings.accountNameDuplicateError).assertIsDisplayed()
    }

    @Test
    fun settingsScreenBanglaAddAccountAutoNamesAndSavesPresetWithoutTyping() {
        val savedAccounts = mutableListOf<AccountEntity>()
        val existingBn = listOf(
            AccountEntity("acc_cash", BanglaStrings.formatAccountType("CASH"), "CASH", "BDT", 10_000L),
        )
        val state = HisabUiState(
            prefs = UserPreferences(language = AppLanguage.BN, useBanglaDigits = true),
            strings = BanglaStrings,
            accounts = existingBn,
            ready = true,
        )

        composeRule.setContent {
            HisabTheme(themeMode = ThemeMode.DARK, isBangla = true, userReducedMotion = true) {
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
                    onSaveAccount = { savedAccounts += it },
                    onGoogleSignedIn = {},
                    onSignOutComplete = {},
                    onSyncNow = {},
                    onDeleteAllData = {},
                    onImportCsv = { _, _ -> },
                    onExportJsonBackup = { "{}" },
                )
            }
        }
        composeRule.waitForIdle()

        // Accounts section starts expanded by default -> scroll to + Add and open Add Account dialog
        composeRule.onNodeWithTag("settings_screen")
            .performScrollToNode(hasTestTag("settings_add_account_button"))
        composeRule.onNodeWithTag("settings_add_account_button").performClick()
        composeRule.waitForIdle()

        // Select CASH preset -> should auto-populate Bangla duplicate "ক্যাশ ২" and save immediately
        composeRule.onNodeWithTag("account_type_chip_CASH").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("add_account_name_input")
            .assertTextContains("${BanglaStrings.formatAccountType("CASH")} ২")
        composeRule.onNodeWithTag("save_account_button").performClick()
        composeRule.waitForIdle()

        assertEquals(1, savedAccounts.size)
        assertEquals("CASH", savedAccounts.first().accountType)
        assertEquals("${BanglaStrings.formatAccountType("CASH")} ২", savedAccounts.first().name)
    }

    @Test
    fun onboardingScreenSupportsAllPresetsAndCustomWalletWithValidation() {
        val finishedArgs = mutableListOf<String>()
        composeRule.setContent {
            HisabTheme(themeMode = ThemeMode.DARK, userReducedMotion = true) {
                OnboardingScreen(
                    prefs = UserPreferences(themeMode = ThemeMode.DARK, reducedMotion = true),
                    strings = EnglishStrings,
                    onLanguageChange = {},
                    onCurrencyChange = {},
                    onThemeChange = {},
                    onGoogleSignedIn = {},
                    onFinish = { _, startArg -> finishedArgs += startArg },
                    initialStep = 2,
                )
            }
        }
        composeRule.waitForIdle()

        // 1. Selecting CUSTOM without typing a name shows validation error instead of finishing
        composeRule.onNodeWithTag("onboarding_wallet_CUSTOM").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("continue_guest_button").performScrollTo().performClick()
        composeRule.waitForIdle()
        assertTrue(finishedArgs.isEmpty())
        composeRule.onNodeWithText(EnglishStrings.customAccountNameRequired).assertIsDisplayed()

        // 2. Typing a custom wallet name finishes with CUSTOM:<name>
        composeRule.onNodeWithTag("onboarding_custom_wallet_input").performScrollTo().performTextInput("Freelance Fund")
        composeRule.onNodeWithTag("continue_guest_button").performScrollTo().performClick()
        composeRule.waitForIdle()
        assertEquals(listOf("CUSTOM:Freelance Fund"), finishedArgs)

        // 3. Selecting a preset like CREDIT_CARD finishes without requiring manual naming
        composeRule.onNodeWithTag("onboarding_wallet_CREDIT_CARD").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("continue_guest_button").performScrollTo().performClick()
        composeRule.waitForIdle()
        assertEquals("CREDIT_CARD", finishedArgs.last())
    }
}
