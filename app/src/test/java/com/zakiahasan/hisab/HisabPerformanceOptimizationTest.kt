package com.zakiahasan.hisab

import androidx.compose.material3.Text
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import com.zakiahasan.hisab.data.HisabRepository
import com.zakiahasan.hisab.data.local.TransactionEntity
import com.zakiahasan.hisab.data.local.UserPreferences
import com.zakiahasan.hisab.i18n.AppLanguage
import com.zakiahasan.hisab.ui.ProjectionPrefsKey
import com.zakiahasan.hisab.ui.components.HisabBudgetProgressBar
import com.zakiahasan.hisab.ui.components.HisabHeroGlassCard
import com.zakiahasan.hisab.ui.components.HisabShimmerBar
import com.zakiahasan.hisab.ui.theme.AccentPreset
import com.zakiahasan.hisab.ui.theme.HisabFontId
import com.zakiahasan.hisab.ui.theme.HisabTheme
import com.zakiahasan.hisab.ui.theme.HisabThemeId
import com.zakiahasan.hisab.ui.theme.PlaytimeFontFamily
import com.zakiahasan.hisab.ui.theme.PurnoPranFontFamily
import com.zakiahasan.hisab.ui.theme.ThemeMode
import com.zakiahasan.hisab.ui.theme.hisabMixedScriptString
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import java.util.concurrent.atomic.AtomicInteger

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w360dp-h800dp-xxhdpi")
class HisabPerformanceOptimizationTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun projectionPrefsKeyIgnoresVisualOnlyPreferenceChanges() {
        val base = UserPreferences()
        val baseKey = ProjectionPrefsKey.from(base)

        val visuallyChanged = base.copy(
            themeMode = ThemeMode.DARK,
            privacyMode = true,
            accentPreset = AccentPreset.EMERALD,
            reducedMotion = true,
            appliedThemeId = HisabThemeId.CARBON_LIME,
            selectedFontId = HisabFontId.INTER_CLEAN,
            proHiddenWidgets = setOf("SMART_INSIGHT"),
        )
        assertEquals(baseKey, ProjectionPrefsKey.from(visuallyChanged))

        assertNotEquals(baseKey, ProjectionPrefsKey.from(base.copy(defaultCurrency = "USD")))
        assertNotEquals(baseKey, ProjectionPrefsKey.from(base.copy(budgetCycleStartDay = 15)))
        assertNotEquals(baseKey, ProjectionPrefsKey.from(base.copy(language = AppLanguage.BN)))
        assertNotEquals(baseKey, ProjectionPrefsKey.from(base.copy(useBanglaDigits = true)))
        assertNotEquals(baseKey, ProjectionPrefsKey.from(base.copy(displayName = "Zakia")))
        assertNotEquals(baseKey, ProjectionPrefsKey.from(base.copy(firstTrackingDateMillis = 123456L)))
    }

    @Test
    fun hisabMixedScriptStringSkipsSpanAllocationsForSingleScript() {
        val pureLatin = "Monthly groceries 1,250.00"
        val latinResult = hisabMixedScriptString(
            text = pureLatin,
            ambientFamily = PlaytimeFontFamily,
        )
        assertTrue(latinResult.spanStyles.isEmpty())
        assertEquals(pureLatin, latinResult.text)

        val pureBengali = "মাসিক বাজার খরচ ১২৫০"
        val bengaliResult = hisabMixedScriptString(
            text = pureBengali,
            ambientFamily = PurnoPranFontFamily,
        )
        assertTrue(bengaliResult.spanStyles.isEmpty())
        assertEquals(pureBengali, bengaliResult.text)

        val mixed = "খরচ 450 BDT"
        val mixedResult = hisabMixedScriptString(
            text = mixed,
            ambientFamily = PlaytimeFontFamily,
        )
        assertTrue(mixedResult.spanStyles.isNotEmpty())
        assertEquals(mixed, mixedResult.text)

        // Warm up JIT and measure real JVM timing of single-script fast path vs legacy span-building path.
        val iterations = 5_000
        repeat(500) {
            hisabMixedScriptString(pureLatin, ambientFamily = PlaytimeFontFamily)
            hisabMixedScriptString(pureLatin, ambientFamily = null)
        }
        val fastStart = System.nanoTime()
        var fastLen = 0
        repeat(iterations) {
            fastLen += hisabMixedScriptString(pureLatin, ambientFamily = PlaytimeFontFamily).length
        }
        val fastMs = (System.nanoTime() - fastStart) / 1_000_000.0

        val legacyStart = System.nanoTime()
        var legacyLen = 0
        repeat(iterations) {
            legacyLen += hisabMixedScriptString(pureLatin, ambientFamily = null).length
        }
        val legacyMs = (System.nanoTime() - legacyStart) / 1_000_000.0

        assertEquals(fastLen, legacyLen)
        println(
            "PERF_MEASURE mixed_script_${iterations}_latin: fastPath=${"%.3f".format(fastMs)}ms, " +
                "legacySpanPath=${"%.3f".format(legacyMs)}ms",
        )
    }

    @Test
    fun selectPendingTransactionsForSyncFiltersOnlyUnsynced() {
        val synced = tx("t1", syncState = "SYNCED")
        val pending = tx("t2", syncState = "PENDING")
        val blank = tx("t3", syncState = "")

        val filtered = HisabRepository.selectPendingTransactionsForSync(listOf(synced, pending, blank))
        assertEquals(listOf("t2", "t3"), filtered.map { it.id })

        val allSynced = HisabRepository.selectPendingTransactionsForSync(listOf(synced))
        assertTrue(allSynced.isEmpty())
    }

    @Test
    fun deferredInfiniteAnimationsComposeCleanlyAndDoNotRecomposeHeroContent() {
        val heroContentRecompositions = AtomicInteger(0)

        composeRule.mainClock.autoAdvance = false
        composeRule.setContent {
            HisabTheme(themeMode = ThemeMode.DARK, userReducedMotion = false) {
                androidx.compose.foundation.layout.Column {
                    HisabHeroGlassCard(
                        modifier = Modifier.testTag("perf_hero_card"),
                    ) {
                        SideEffect {
                            heroContentRecompositions.incrementAndGet()
                        }
                        Text("Balance", modifier = Modifier.testTag("perf_hero_label"))
                    }
                    HisabBudgetProgressBar(
                        spentMinor = 5000L,
                        limitMinor = 10000L,
                        healthyLabel = "Healthy",
                        approachingLabel = "Approaching",
                        exceededLabel = "Exceeded",
                        modifier = Modifier.testTag("perf_budget_bar"),
                    )
                    HisabShimmerBar(
                        modifier = Modifier.testTag("perf_shimmer_bar"),
                    )
                }
            }
        }

        composeRule.mainClock.advanceTimeByFrame()
        composeRule.waitForIdle()
        val initialCount = heroContentRecompositions.get()
        assertTrue("Expected hero content to compose at least once", initialCount >= 1)

        // Advance the infinite animation clock across many frames (60fps ~ 60 frames in 1000ms).
        repeat(10) {
            composeRule.mainClock.advanceTimeBy(100L)
        }
        composeRule.waitForIdle()

        val afterAdvanceCount = heroContentRecompositions.get()
        println(
            "PERF_MEASURE hero_content_recompositions: initial=$initialCount, after1000ms=$afterAdvanceCount",
        )
        assertEquals(
            "Hero card content must not recompose while infinite glow/sheen animates in drawBehind",
            initialCount,
            afterAdvanceCount,
        )

        composeRule.onNodeWithTag("perf_hero_card").assertIsDisplayed()
        composeRule.onNodeWithTag("perf_hero_label").assertIsDisplayed()
        composeRule.onNodeWithTag("perf_budget_bar").assertIsDisplayed()
        composeRule.onNodeWithTag("perf_shimmer_bar").assertIsDisplayed()
    }

    @Test
    fun hisabApplicationConfiguresCoilImageLoaderCaches() {
        val app = RuntimeEnvironment.getApplication() as? HisabApplication ?: HisabApplication().apply {
            onCreate()
        }
        val loader = app.newImageLoader()
        assertNotNull(loader.memoryCache)
        assertNotNull(loader.diskCache)
    }

    private fun tx(id: String, syncState: String) = TransactionEntity(
        id = id,
        txType = "EXPENSE",
        amountMinor = 1000L,
        reportingAmountMinor = 1000L,
        accountId = "acc_1",
        syncState = syncState,
    )
}
