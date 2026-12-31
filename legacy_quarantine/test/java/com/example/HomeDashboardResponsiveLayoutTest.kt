package com.example

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.unit.dp
import com.example.core.ExperienceProfile
import com.example.core.FinancialPeriodEngine
import com.example.core.SafeToSpendBreakdown
import com.example.data.local.AccountEntity
import com.example.data.local.UserPreferences
import com.example.i18n.AppLanguage
import com.example.i18n.stringsFor
import com.example.ui.HisabUiState
import com.example.ui.screens.HomeDashboardScreen
import com.example.ui.theme.HisabTheme
import com.example.ui.theme.ThemeMode
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.util.Calendar
import java.util.TimeZone

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class HomeDashboardResponsiveLayoutTest {

    @get:Rule
    val composeRule = createComposeRule()

    private fun partialMonthState(
        profile: ExperienceProfile,
        language: AppLanguage,
    ): HisabUiState {
        val tz = TimeZone.getTimeZone("Asia/Dhaka")
        val now = Calendar.getInstance(tz).apply {
            set(2026, Calendar.DECEMBER, 29, 10, 0, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
        val firstDay = Calendar.getInstance(tz).apply {
            set(2026, Calendar.DECEMBER, 28, 9, 0, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
        val period = FinancialPeriodEngine.currentCalendarMonthWindow(
            nowMillis = now,
            firstTrackingDateMillis = firstDay,
            timeZone = tz,
        )
        return HisabUiState(
            prefs = UserPreferences(
                language = language,
                themeMode = ThemeMode.DARK,
                useBanglaDigits = language == AppLanguage.BN,
                experienceProfile = profile,
                reducedMotion = true,
            ),
            strings = stringsFor(language),
            accounts = listOf(
                AccountEntity("acc_cash", "Cash Wallet", "CASH", "BDT", 5_000_000L),
                AccountEntity("acc_bkash", "bKash Personal", "BKASH", "BDT", 1_200_000L),
                AccountEntity("acc_bank", "City Bank Checking", "BANK", "BDT", 12_000_000L),
            ),
            accountBalances = mapOf(
                "acc_cash" to 5_000_000L,
                "acc_bkash" to 1_200_000L,
                "acc_bank" to 12_000_000L,
            ),
            liquidBalanceMinor = 18_200_000L,
            monthIncomeMinor = 8_500_000L,
            monthExpenseMinor = 3_250_000L,
            activePeriodWindow = period,
            clockNowMillis = now,
            timeZoneId = tz.id,
            safeToSpend = SafeToSpendBreakdown(
                liquidBalanceMinor = 18_200_000L,
                upcomingBillsMinor = 500_000L,
                savingsReserveMinor = 1_000_000L,
                remainingBudgetMinor = null,
                daysRemaining = 3,
                safePerDayMinor = 5_566_666L,
            ),
            ready = true,
        )
    }

    private fun assertHeroFitsWithoutVerticalWrap(
        state: HisabUiState,
        expectProStrip: Boolean,
    ) {
        composeRule.setContent {
            HisabTheme(
                themeMode = ThemeMode.DARK,
                experienceProfile = state.prefs.experienceProfile,
                isBangla = state.prefs.language == AppLanguage.BN,
                userReducedMotion = true,
            ) {
                HomeDashboardScreen(
                    state = state,
                    onTogglePrivacy = {},
                    onOpenSettings = {},
                    onQuickAdd = { _, _, _ -> },
                    onOpenLedger = {},
                    onOpenBudgets = {},
                    onOpenAccounts = {},
                    onEditTransaction = {},
                )
            }
        }
        composeRule.waitForIdle()

        val heroBounds = composeRule.onNodeWithTag("home_hero_card")
            .assertIsDisplayed()
            .fetchSemanticsNode()
            .boundsInRoot
        val profileBadgeBounds = composeRule.onNodeWithTag("home_hero_profile_badge")
            .assertIsDisplayed()
            .fetchSemanticsNode()
            .boundsInRoot
        val partialBadgeBounds = composeRule.onNodeWithTag("home_partial_month_badge")
            .assertIsDisplayed()
            .fetchSemanticsNode()
            .boundsInRoot
        val safePillBounds = composeRule.onNodeWithTag("safe_to_spend_pill")
            .assertIsDisplayed()
            .fetchSemanticsNode()
            .boundsInRoot
        val menuBounds = composeRule.onNodeWithTag("home_hero_menu_button")
            .assertIsDisplayed()
            .fetchSemanticsNode()
            .boundsInRoot

        val maxBadgeHeightPx = with(composeRule.density) { 32.dp.toPx() }
        val minTouchPx = with(composeRule.density) { 48.dp.toPx() }

        assertTrue("Profile badge wrapped vertically: ${profileBadgeBounds.height}px", profileBadgeBounds.height <= maxBadgeHeightPx)
        assertTrue("Partial month badge wrapped vertically: ${partialBadgeBounds.height}px", partialBadgeBounds.height <= maxBadgeHeightPx)
        assertTrue("Profile badge overflows hero right edge", profileBadgeBounds.right <= heroBounds.right + 1f)
        assertTrue("Partial month badge overflows hero right edge", partialBadgeBounds.right <= heroBounds.right + 1f)
        assertTrue("Safe-to-Spend pill overflows hero right edge", safePillBounds.right <= heroBounds.right + 1f)
        assertTrue("Hero menu button overflows hero right edge", menuBounds.right <= heroBounds.right + 1f)
        assertTrue("Safe-to-Spend touch height < 48dp", safePillBounds.height >= minTouchPx - 0.5f)
        assertTrue("Safe-to-Spend touch width < 48dp", safePillBounds.width >= minTouchPx - 0.5f)

        val s = state.strings
        if (expectProStrip) {
            val stripBounds = composeRule.onNodeWithTag("pro_hero_kpi_strip")
                .assertIsDisplayed()
                .fetchSemanticsNode()
                .boundsInRoot
            assertTrue("Pro KPI strip overflows hero", stripBounds.right <= heroBounds.right + 1f)
            listOf(
                "↑ ${s.income}",
                "↓ ${s.expense}",
                s.netFlow,
                s.proSavingsRateLabel,
                s.proDailyRunRateLabel,
                s.proAccountsActiveLabel,
            ).forEach { label ->
                val nodeBounds = composeRule
                    .onNode(hasText(label) and hasAnyAncestor(hasTestTag("pro_hero_kpi_strip")))
                    .assertIsDisplayed()
                    .fetchSemanticsNode()
                    .boundsInRoot
                assertTrue("KPI label '$label' overflows strip right edge", nodeBounds.right <= stripBounds.right + 1f)
            }
        } else {
            listOf("↑ ${s.income}", "↓ ${s.expense}", s.netFlow).forEach { label ->
                val nodeBounds = composeRule
                    .onNode(hasText(label) and hasAnyAncestor(hasTestTag("home_hero_card")))
                    .assertIsDisplayed()
                    .fetchSemanticsNode()
                    .boundsInRoot
                assertTrue("Hero label '$label' overflows hero right edge", nodeBounds.right <= heroBounds.right + 1f)
            }
        }
    }

    @Test
    @Config(qualifiers = "w320dp-h640dp-mdpi")
    fun professionalHeroFitsCleanlyAt320dpEnglishWithPartialMonth() {
        assertHeroFitsWithoutVerticalWrap(
            state = partialMonthState(ExperienceProfile.PROFESSIONAL, AppLanguage.EN),
            expectProStrip = true,
        )
    }

    @Test
    @Config(qualifiers = "w320dp-h640dp-mdpi")
    fun professionalHeroFitsCleanlyAt320dpBanglaWithPartialMonth() {
        assertHeroFitsWithoutVerticalWrap(
            state = partialMonthState(ExperienceProfile.PROFESSIONAL, AppLanguage.BN),
            expectProStrip = true,
        )
    }

    @Test
    @Config(qualifiers = "w360dp-h800dp-xhdpi")
    fun professionalHeroFitsCleanlyAt360dpEnglishWithPartialMonth() {
        assertHeroFitsWithoutVerticalWrap(
            state = partialMonthState(ExperienceProfile.PROFESSIONAL, AppLanguage.EN),
            expectProStrip = true,
        )
    }

    @Test
    @Config(qualifiers = "w412dp-h915dp-xxhdpi")
    fun personalHeroFitsCleanlyAt412dpBanglaWithPartialMonth() {
        assertHeroFitsWithoutVerticalWrap(
            state = partialMonthState(ExperienceProfile.PERSONAL, AppLanguage.BN),
            expectProStrip = false,
        )
    }
}
