package com.zakiahasan.hisab

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.unit.dp
import com.zakiahasan.hisab.ui.components.HisabButtonState
import com.zakiahasan.hisab.ui.components.HisabHomeSkeleton
import com.zakiahasan.hisab.ui.components.HisabLiquidHeartButton
import com.zakiahasan.hisab.ui.components.HisabOriginMenu
import com.zakiahasan.hisab.ui.components.HisabOriginMenuItem
import com.zakiahasan.hisab.ui.components.HisabPillGlideGroup
import com.zakiahasan.hisab.ui.components.HisabProgressButton
import com.zakiahasan.hisab.ui.components.HisabScrollablePillStrip
import com.zakiahasan.hisab.ui.components.HisabSkeletonHandoff
import com.zakiahasan.hisab.ui.components.HisabSquashIconToggle
import com.zakiahasan.hisab.ui.components.HisabToggleSwitch
import com.zakiahasan.hisab.ui.components.HoldToConfirmButton
import com.zakiahasan.hisab.ui.components.velocityTilt
import com.zakiahasan.hisab.ui.theme.HisabMotion
import com.zakiahasan.hisab.ui.theme.HisabTheme
import com.zakiahasan.hisab.ui.theme.ThemeMode
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w412dp-h915dp-xxhdpi")
class HisabMotionComponentsRobolectricTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun motionTokens_newInteractiveConstantsAreWithinExpectedBounds() {
        assertTrue(HisabMotion.TOGGLE_SQUASH_MS in 100..220)
        assertTrue(HisabMotion.PILL_GLIDE_MS in 160..300)
        assertTrue(HisabMotion.MENU_MS in 140..280)
        assertTrue(HisabMotion.SKELETON_HANDOFF_MS in 160..340)
        assertTrue(HisabMotion.HEART_BURST_MS in 260..520)
        assertTrue(HisabMotion.HOLD_CONFIRM_MS in 800..1500)
        assertTrue(HisabMotion.TILT_MAX_DEGREES in 2f..6f)
        assertEquals(0, HisabMotion.duration(HisabMotion.PILL_GLIDE_MS, reduced = true))
        assertEquals(0, HisabMotion.duration(HisabMotion.MENU_MS, reduced = true))
        assertEquals(0, HisabMotion.duration(HisabMotion.SKELETON_HANDOFF_MS, reduced = true))
    }

    @Test
    fun toggleSquash_switchAndIconToggleFlipStateCleanly() {
        var switched = false
        var eyeMasked = false
        composeRule.setContent {
            HisabTheme(themeMode = ThemeMode.DARK, userReducedMotion = false) {
                var sw by remember { mutableStateOf(false) }
                var eye by remember { mutableStateOf(false) }
                Column {
                    HisabToggleSwitch(
                        checked = sw,
                        onCheckedChange = {
                            sw = it
                            switched = it
                        },
                        modifier = Modifier.testTag("test_squash_switch"),
                    )
                    HisabSquashIconToggle(
                        active = eye,
                        activeIcon = Icons.Outlined.VisibilityOff,
                        inactiveIcon = Icons.Outlined.Visibility,
                        contentDescription = "Privacy",
                        onToggle = {
                            eye = !eye
                            eyeMasked = eye
                        },
                        modifier = Modifier.testTag("test_squash_eye"),
                    )
                }
            }
        }
        composeRule.onNodeWithTag("test_squash_switch").performClick()
        composeRule.onNodeWithTag("test_squash_eye").performClick()
        composeRule.waitForIdle()
        assertTrue(switched)
        assertTrue(eyeMasked)
    }

    @Test
    fun holdToConfirm_cancelsOnEarlyReleaseAndConfirmsAfterFullHold() {
        composeRule.mainClock.autoAdvance = false
        var confirmedCount = 0
        composeRule.setContent {
            HisabTheme(themeMode = ThemeMode.DARK, userReducedMotion = false) {
                HoldToConfirmButton(
                    text = "Hold to delete",
                    holdDurationMs = 900,
                    onConfirmed = { confirmedCount++ },
                    testTag = "test_hold_btn",
                )
            }
        }

        // Early release at 300ms must cancel
        composeRule.onNodeWithTag("test_hold_btn").performTouchInput {
            down(center)
        }
        composeRule.mainClock.advanceTimeBy(300L)
        composeRule.onNodeWithTag("test_hold_btn").performTouchInput {
            up()
        }
        composeRule.mainClock.advanceTimeBy(300L)
        assertEquals(0, confirmedCount)

        // Full hold >= 900ms must confirm exactly once
        composeRule.onNodeWithTag("test_hold_btn").performTouchInput {
            down(center)
        }
        composeRule.mainClock.advanceTimeBy(1050L)
        composeRule.onNodeWithTag("test_hold_btn").performTouchInput {
            up()
        }
        composeRule.mainClock.advanceTimeBy(200L)
        assertEquals(1, confirmedCount)
    }

    @Test
    fun pillGlide_fixedAndScrollableGroupsUpdateSelection() {
        var fixedSelected = "7D"
        var scrollSelected = "ALL"
        composeRule.setContent {
            HisabTheme(themeMode = ThemeMode.LIGHT, userReducedMotion = false) {
                var fx by remember { mutableStateOf("7D") }
                var sc by remember { mutableStateOf("ALL") }
                Column(modifier = Modifier.padding(12.dp)) {
                    HisabPillGlideGroup(
                        options = listOf("7D" to "৭ দিন", "30D" to "৩০ দিন"),
                        selected = fx,
                        onSelect = {
                            fx = it
                            fixedSelected = it
                        },
                        optionTestTags = mapOf("7D" to "pill_7d", "30D" to "pill_30d"),
                    )
                    HisabScrollablePillStrip(
                        options = listOf("ALL" to "All", "EXP" to "Expense", "INC" to "Income"),
                        selected = sc,
                        onSelect = {
                            sc = it
                            scrollSelected = it
                        },
                        optionTestTags = mapOf("ALL" to "strip_all", "EXP" to "strip_exp", "INC" to "strip_inc"),
                    )
                }
            }
        }
        composeRule.onNodeWithTag("pill_30d").performClick()
        composeRule.onNodeWithTag("strip_inc").performClick()
        composeRule.waitForIdle()
        assertEquals("30D", fixedSelected)
        assertEquals("INC", scrollSelected)
    }

    @Test
    fun skeletonHandoff_transitionsFromSkeletonToRealContent() {
        var loadingState by mutableStateOf(true)
        composeRule.setContent {
            HisabTheme(themeMode = ThemeMode.DARK, userReducedMotion = true) {
                HisabSkeletonHandoff(
                    isLoading = loadingState,
                    skeleton = { HisabHomeSkeleton(modifier = Modifier.testTag("test_skeleton")) },
                ) {
                    Text("Ready Balance", modifier = Modifier.testTag("test_ready_content"))
                }
            }
        }
        composeRule.onNodeWithTag("test_skeleton").assertIsDisplayed()
        loadingState = false
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("test_ready_content").assertIsDisplayed()
    }

    @Test
    fun progressButton_blocksDuplicateClicksWhileLoadingAndShowsStates() {
        var clicks = 0
        var state by mutableStateOf(HisabButtonState.IDLE)
        composeRule.setContent {
            HisabTheme(themeMode = ThemeMode.DARK, userReducedMotion = false) {
                HisabProgressButton(
                    text = "Save",
                    state = state,
                    loadingText = "Saving...",
                    successText = "Saved",
                    errorText = "Retry",
                    onClick = { clicks++ },
                    testTag = "test_progress_btn",
                )
            }
        }

        composeRule.onNodeWithTag("test_progress_btn").performClick()
        composeRule.waitForIdle()
        assertEquals(1, clicks)

        state = HisabButtonState.LOADING
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Saving...").assertIsDisplayed()
        composeRule.onNodeWithTag("test_progress_btn").performClick()
        assertEquals(1, clicks)

        state = HisabButtonState.ERROR
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Retry").assertIsDisplayed()

        state = HisabButtonState.SUCCESS
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Saved").assertIsDisplayed()
    }

    @Test
    fun originMenu_opensInvokesActionAndDismisses() {
        var actionCount by mutableIntStateOf(0)
        composeRule.setContent {
            HisabTheme(themeMode = ThemeMode.DARK, userReducedMotion = false) {
                var open by remember { mutableStateOf(false) }
                Box {
                    Button(
                        onClick = { open = true },
                        modifier = Modifier.testTag("open_origin_menu"),
                    ) { Text("Menu") }
                    HisabOriginMenu(
                        expanded = open,
                        onDismissRequest = { open = false },
                        items = listOf(
                            HisabOriginMenuItem(
                                label = "Edit Item",
                                icon = Icons.Outlined.Edit,
                                testTag = "origin_item_edit",
                                onClick = { actionCount++ },
                            ),
                        ),
                    )
                }
            }
        }
        composeRule.onNodeWithTag("open_origin_menu").performClick()
        composeRule.onNodeWithTag("origin_item_edit").assertIsDisplayed().performClick()
        composeRule.waitForIdle()
        assertEquals(1, actionCount)
        composeRule.onNodeWithTag("origin_item_edit").assertDoesNotExist()
    }

    @Test
    fun velocityTilt_doesNotConsumeClicksOnCards() {
        var cardClicked = false
        composeRule.setContent {
            HisabTheme(themeMode = ThemeMode.DARK, userReducedMotion = false) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(120.dp)
                        .velocityTilt()
                        .clickable { cardClicked = true }
                        .testTag("tilt_card"),
                ) {
                    Text("Hero Card")
                }
            }
        }
        composeRule.onNodeWithTag("tilt_card").performTouchInput {
            down(center)
            moveBy(Offset(24f, -12f))
            up()
        }
        composeRule.waitForIdle()
        assertTrue(cardClicked)
    }

    @Test
    fun liquidHeart_togglesFavoriteStateCleanly() {
        var fav by mutableStateOf(false)
        composeRule.setContent {
            HisabTheme(themeMode = ThemeMode.DARK, userReducedMotion = false) {
                HisabLiquidHeartButton(
                    favorited = fav,
                    contentDescription = "Favorite goal",
                    onToggle = { fav = !fav },
                    modifier = Modifier.testTag("test_heart_btn"),
                )
            }
        }
        assertFalse(fav)
        composeRule.onNodeWithTag("test_heart_btn").performClick()
        composeRule.waitForIdle()
        assertTrue(fav)
        composeRule.onNodeWithTag("test_heart_btn").performClick()
        composeRule.waitForIdle()
        assertFalse(fav)
    }
}
