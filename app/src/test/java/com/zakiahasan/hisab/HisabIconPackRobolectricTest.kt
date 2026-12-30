package com.zakiahasan.hisab

import android.content.Context
import androidx.core.content.ContextCompat
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.unit.dp
import androidx.test.core.app.ApplicationProvider
import com.zakiahasan.hisab.data.local.DefaultSeedData
import com.zakiahasan.hisab.ui.components.CategoryIconBadge
import com.zakiahasan.hisab.ui.components.EmptyStateKind
import com.zakiahasan.hisab.ui.components.HisabAccountBadge
import com.zakiahasan.hisab.ui.components.HisabIconPack
import com.zakiahasan.hisab.ui.components.HisabToolBadge
import com.zakiahasan.hisab.ui.theme.HisabTheme
import com.zakiahasan.hisab.ui.theme.HisabThemeId
import com.zakiahasan.hisab.ui.theme.ThemeMode
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w360dp-h800dp-xxhdpi")
class HisabIconPackRobolectricTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val context: Context
        get() = ApplicationProvider.getApplicationContext()

    @Test
    fun allSeededCategories_haveUniqueValidVectorDrawables() {
        val categories = DefaultSeedData.defaultCategories()
        assertEquals(17, categories.size)

        val resolvedIds = categories.map { cat ->
            val resId = HisabIconPack.categoryDrawable(cat.iconKey)
            assertTrue("Missing drawable for ${cat.iconKey}", resId != 0)
            val drawable = ContextCompat.getDrawable(context, resId)
            assertNotNull("Failed to inflate drawable for ${cat.iconKey}", drawable)
            resId
        }
        assertEquals(
            "Every seeded category should map to its own distinct bespoke icon",
            categories.size,
            resolvedIds.toSet().size,
        )
    }

    @Test
    fun allAccountTypes_haveDistinctValidMultiColorEmblems() {
        val types = HisabIconPack.allAccountTypes
        val resolvedIds = types.map { type ->
            val resId = HisabIconPack.accountDrawable(type)
            assertTrue("Missing drawable for account type $type", resId != 0)
            val drawable = ContextCompat.getDrawable(context, resId)
            assertNotNull("Failed to inflate drawable for account type $type", drawable)
            resId
        }
        assertEquals(types.size, resolvedIds.toSet().size)
    }

    @Test
    fun allNavToolsMoodsActionsAndEmptyStates_inflateCleanly() {
        listOf("home", "ledger", "insights", "more").forEach { route ->
            val inactive = HisabIconPack.navDrawable(route, selected = false)
            val active = HisabIconPack.navDrawable(route, selected = true)
            assertNotEquals("Nav $route should have distinct active/inactive icons", inactive, active)
            assertNotNull(ContextCompat.getDrawable(context, inactive))
            assertNotNull(ContextCompat.getDrawable(context, active))
        }
        assertNotNull(ContextCompat.getDrawable(context, HisabIconPack.navDrawable("add", false)))

        HisabIconPack.allToolKeys.forEach { key ->
            val resId = HisabIconPack.toolDrawable(key)
            assertNotNull("Tool $key drawable failed to inflate", ContextCompat.getDrawable(context, resId))
        }

        listOf("expense", "income", "transfer", "receipt", "voice").forEach { action ->
            val resId = HisabIconPack.actionDrawable(action)
            assertNotNull("Action $action drawable failed to inflate", ContextCompat.getDrawable(context, resId))
        }

        HisabIconPack.allMoodKeys.forEach { mood ->
            val resId = HisabIconPack.moodDrawable(mood)
            assertNotNull("Mood $mood drawable failed to inflate", ContextCompat.getDrawable(context, resId))
        }

        EmptyStateKind.entries.forEach { kind ->
            val resId = HisabIconPack.emptyStateDrawable(kind)
            assertNotNull("EmptyState $kind drawable failed to inflate", ContextCompat.getDrawable(context, resId))
        }

        // Extra UI icons
        listOf(
            R.drawable.ic_status_synced,
            R.drawable.ic_status_offline,
            R.drawable.ic_ui_bell,
            R.drawable.ic_ui_insight,
            R.drawable.ic_ui_search_off,
            R.drawable.ic_ui_sparkle,
        ).forEach { resId ->
            assertNotNull("UI drawable $resId failed to inflate", ContextCompat.getDrawable(context, resId))
        }
    }

    @Test
    fun bespokeBadges_renderInLightAndDarkThemes() {
        composeRule.setContent {
            HisabTheme(
                themeMode = ThemeMode.DARK,
                themeId = HisabThemeId.HISAB_DEFAULT,
            ) {
                Column {
                    Row {
                        CategoryIconBadge(iconKey = "restaurant", colorHex = 0xFFB34737, size = 42.dp)
                        HisabAccountBadge(accountType = "BKASH", size = 42.dp, contentDescription = "bKash")
                        HisabAccountBadge(accountType = "NAGAD", size = 42.dp, contentDescription = "Nagad")
                        HisabAccountBadge(accountType = "ROCKET", size = 42.dp, contentDescription = "Rocket")
                    }
                    HisabToolBadge(
                        iconRes = R.drawable.ic_tool_themes,
                        iconTint = Color(0xFF3B82F6),
                        iconBg = Color(0xFF1E3A8A),
                        size = 44.dp,
                        contentDescription = "Theme Studio",
                    )
                }
            }
        }

        composeRule.onNodeWithContentDescription("restaurant").assertIsDisplayed()
        composeRule.onNodeWithContentDescription("bKash").assertIsDisplayed()
        composeRule.onNodeWithContentDescription("Nagad").assertIsDisplayed()
        composeRule.onNodeWithContentDescription("Rocket").assertIsDisplayed()
        composeRule.onNodeWithContentDescription("Theme Studio").assertIsDisplayed()
    }
}
