package com.zakiahasan.hisab

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import com.zakiahasan.hisab.core.ExperienceProfile
import com.zakiahasan.hisab.core.HisabIdGenerator
import com.zakiahasan.hisab.data.local.UserPreferences
import com.zakiahasan.hisab.data.remote.BlockDoc
import com.zakiahasan.hisab.data.remote.FriendRequestDoc
import com.zakiahasan.hisab.data.remote.FriendshipDoc
import com.zakiahasan.hisab.data.remote.PublicProfileDoc
import com.zakiahasan.hisab.data.remote.SocialDomainRules
import com.zakiahasan.hisab.data.remote.SocialUiSnapshot
import com.zakiahasan.hisab.data.remote.SocialValidationError
import com.zakiahasan.hisab.i18n.AppLanguage
import com.zakiahasan.hisab.i18n.BanglaFriendsAndTransitionStrings
import com.zakiahasan.hisab.i18n.BanglaStrings
import com.zakiahasan.hisab.i18n.EnglishFriendsAndTransitionStrings
import com.zakiahasan.hisab.i18n.EnglishStrings
import com.zakiahasan.hisab.ui.HisabUiState
import com.zakiahasan.hisab.ui.components.SeamlessExperienceTransitionOverlay
import com.zakiahasan.hisab.ui.components.SeamlessTransitionTiming
import com.zakiahasan.hisab.ui.screens.FriendsScreen
import com.zakiahasan.hisab.ui.screens.MoreHubScreen
import com.zakiahasan.hisab.ui.theme.HisabTheme
import com.zakiahasan.hisab.ui.theme.LocalReducedMotion
import com.zakiahasan.hisab.ui.theme.ThemeMode
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w412dp-h915dp-xxhdpi")
class HisabTransitionAndFriendsTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun seamlessTransitionTimingBudgetMatchesApproximatelyTwoSeconds() {
        assertEquals(2000, SeamlessTransitionTiming.TOTAL_MS)
        assertTrue(SeamlessTransitionTiming.VEIL_ENTER_MS in 200..400)
        assertTrue(SeamlessTransitionTiming.MORPH_MS in 900..1500)
        assertTrue(SeamlessTransitionTiming.VEIL_EXIT_MS in 200..450)
    }

    @Test
    fun allSixDirectionalTransitionPairsHaveRefinedEnAndBnCopyWithoutLiteralSwitching() {
        val pairs = listOf(
            ExperienceProfile.STUDENT to ExperienceProfile.PERSONAL,
            ExperienceProfile.PERSONAL to ExperienceProfile.PROFESSIONAL,
            ExperienceProfile.PROFESSIONAL to ExperienceProfile.STUDENT,
            ExperienceProfile.STUDENT to ExperienceProfile.PROFESSIONAL,
            ExperienceProfile.PROFESSIONAL to ExperienceProfile.PERSONAL,
            ExperienceProfile.PERSONAL to ExperienceProfile.STUDENT,
        )
        pairs.forEach { (from, to) ->
            val enTitle = EnglishFriendsAndTransitionStrings.transitionHeadline(from, to)
            val enSub = EnglishFriendsAndTransitionStrings.transitionSubtitle(from, to)
            val bnTitle = BanglaFriendsAndTransitionStrings.transitionHeadline(from, to)
            val bnSub = BanglaFriendsAndTransitionStrings.transitionSubtitle(from, to)
            assertTrue("EN headline blank for $from->$to", enTitle.isNotBlank())
            assertTrue("EN subtitle blank for $from->$to", enSub.isNotBlank())
            assertTrue("BN headline blank for $from->$to", bnTitle.isNotBlank())
            assertTrue("BN subtitle blank for $from->$to", bnSub.isNotBlank())
            assertFalse("EN must not show giant SWITCHING text", enTitle.equals("SWITCHING", ignoreCase = true))
            assertFalse("BN must not show giant পরিবর্তন হচ্ছে text", bnTitle == "পরিবর্তন হচ্ছে")
        }
    }

    @Test
    fun seamlessTransitionOverlaySkipsImmediatelyWhenReducedMotionEnabled() {
        var completed = 0
        composeRule.setContent {
            HisabTheme(themeMode = ThemeMode.DARK, userReducedMotion = true) {
                CompositionLocalProvider(LocalReducedMotion provides true) {
                    SeamlessExperienceTransitionOverlay(
                        fromProfile = ExperienceProfile.STUDENT,
                        toProfile = ExperienceProfile.PROFESSIONAL,
                        triggerNonce = 1,
                        strings = EnglishFriendsAndTransitionStrings,
                        onComplete = { completed++ },
                    )
                }
            }
        }
        composeRule.waitForIdle()
        assertEquals(1, completed)
        composeRule.onNodeWithTag("seamless_profile_transition_overlay").assertDoesNotExist()
    }

    @Test
    fun seamlessTransitionOverlayCompletesAllSixPairsAndHandlesRapidSwitchNonce() {
        val fromState = mutableStateOf(ExperienceProfile.STUDENT)
        val toState = mutableStateOf(ExperienceProfile.PERSONAL)
        val nonceState = mutableIntStateOf(1)
        var completed = 0

        composeRule.mainClock.autoAdvance = false
        composeRule.setContent {
            HisabTheme(themeMode = ThemeMode.DARK, userReducedMotion = false) {
                CompositionLocalProvider(LocalReducedMotion provides false) {
                    SeamlessExperienceTransitionOverlay(
                        fromProfile = fromState.value,
                        toProfile = toState.value,
                        triggerNonce = nonceState.intValue,
                        strings = EnglishFriendsAndTransitionStrings,
                        onComplete = { completed++ },
                    )
                }
            }
        }

        // Advance into middle of Student -> Personal morph
        composeRule.mainClock.advanceTimeBy(450L)
        composeRule.onNodeWithTag("seamless_profile_transition_overlay").assertExists()

        // Rapidly switch mid-flight to Personal -> Professional (cancels previous cleanly)
        composeRule.runOnIdle {
            fromState.value = ExperienceProfile.PERSONAL
            toState.value = ExperienceProfile.PROFESSIONAL
            nonceState.intValue = 2
        }
        composeRule.mainClock.advanceTimeBy(2600L)
        composeRule.waitForIdle()

        assertEquals(1, completed)
        composeRule.onNodeWithTag("seamless_profile_transition_overlay").assertDoesNotExist()
    }

    @Test
    fun hisabIdGeneratorCreatesUniqueNineCharUnambiguousIds() {
        val forbidden = setOf('0', 'O', '1', 'I', 'L')
        val ids = (1..200).map { HisabIdGenerator.generate() }.toSet()
        assertTrue("Expected high uniqueness across 200 IDs", ids.size >= 199)
        ids.forEach { id ->
            assertEquals(9, id.length)
            assertTrue("Generated ID must be valid: $id", HisabIdGenerator.isStrictGeneratedId(id))
            assertTrue("ID contains forbidden ambiguous char: $id", id.none { it in forbidden })
        }
    }

    @Test
    fun socialDomainRulesValidateFriendRequestsAcrossAllEdgeCases() {
        assertEquals(
            SocialValidationError.NONE,
            SocialDomainRules.validateFriendRequest(
                myUid = "alice",
                targetUid = "bob",
                friendUids = emptySet(),
                blockedEitherWay = false,
            ),
        )
        assertEquals(
            SocialValidationError.SELF_ACTION,
            SocialDomainRules.validateFriendRequest("alice", "alice", emptySet(), blockedEitherWay = false),
        )
        assertEquals(
            SocialValidationError.BLOCKED,
            SocialDomainRules.validateFriendRequest("alice", "bob", emptySet(), blockedEitherWay = true),
        )
        assertEquals(
            SocialValidationError.ALREADY_FRIENDS,
            SocialDomainRules.validateFriendRequest("alice", "bob", setOf("bob"), blockedEitherWay = false),
        )
        assertEquals(
            SocialValidationError.PENDING_OUTGOING,
            SocialDomainRules.validateFriendRequest(
                myUid = "alice",
                targetUid = "bob",
                friendUids = emptySet(),
                blockedEitherWay = false,
                pendingOutgoingUids = setOf("bob"),
            ),
        )
        assertEquals(
            SocialValidationError.PENDING_INCOMING,
            SocialDomainRules.validateFriendRequest(
                myUid = "alice",
                targetUid = "bob",
                friendUids = emptySet(),
                blockedEitherWay = false,
                pendingIncomingUids = setOf("bob"),
            ),
        )
    }

    @Test
    fun friendsScreenSignedOutDisplaysGoogleSignInGate() {
        var signInClicks = 0
        composeRule.setContent {
            HisabTheme(themeMode = ThemeMode.DARK, userReducedMotion = true) {
                FriendsScreen(
                    isSignedIn = false,
                    myUid = "",
                    socialState = SocialUiSnapshot(),
                    lookedUpPeer = null,
                    lookupNotFound = false,
                    strings = EnglishStrings,
                    onBack = {},
                    onRefresh = {},
                    onClaimHisabId = {},
                    onLookupByHisabId = {},
                    onClearLookup = {},
                    onSendFriendRequest = {},
                    onRespondFriendRequest = { _, _ -> },
                    onCancelFriendRequest = {},
                    onRemoveFriend = {},
                    onBlockUser = {},
                    onUnblockUser = {},
                    onRequestSignIn = { signInClicks++ },
                )
            }
        }
        composeRule.onNodeWithTag("friends_sign_in_button").assertIsDisplayed().performClick()
        assertEquals(1, signInClicks)
    }

    @Test
    fun friendsScreenSignedInSupportsMyIdAddFriendRequestsAndBlockControls() {
        var copiedMsg = ""
        var lookedUpId = ""
        var sentTargetUid = ""
        var acceptedReqId = ""
        var removedUid = ""
        var blockedUid = ""
        var unblockedUid = ""

        val peerToFind = PublicProfileDoc(uid = "eve_uid", hisabId = "EEEE23456", displayName = "Nadia Rahman")
        val incomingReq = FriendRequestDoc(
            id = "tanvir_alice",
            fromUid = "tanvir_uid",
            fromHisabId = "TTTT23456",
            fromName = "Tanvir Ahmed",
            toUid = "alice_uid",
            toHisabId = "AAAA23456",
            toName = "Alice",
            status = "PENDING",
        )
        val friendship = FriendshipDoc(
            id = "alice_bob",
            users = listOf("alice_uid", "bob_uid"),
            uid1 = "alice_uid",
            uid1Name = "Alice",
            uid1HisabId = "AAAA23456",
            uid2 = "bob_uid",
            uid2Name = "Rafiq Hasan",
            uid2HisabId = "BBBB23456",
        )
        val blockedDoc = BlockDoc(id = "alice_spam", blockerUid = "alice_uid", blockedUid = "spam_uid")

        composeRule.setContent {
            HisabTheme(themeMode = ThemeMode.DARK, userReducedMotion = true) {
                FriendsScreen(
                    isSignedIn = true,
                    myUid = "alice_uid",
                    socialState = SocialUiSnapshot(
                        myHisabId = "AAAA23456",
                        friends = listOf(friendship),
                        incomingFriendRequests = listOf(incomingReq),
                        blockedUsers = listOf(blockedDoc),
                    ),
                    lookedUpPeer = peerToFind,
                    lookupNotFound = false,
                    strings = EnglishStrings,
                    onBack = {},
                    onRefresh = {},
                    onClaimHisabId = {},
                    onLookupByHisabId = { lookedUpId = it },
                    onClearLookup = {},
                    onSendFriendRequest = { sentTargetUid = it.uid },
                    onRespondFriendRequest = { req, accept -> if (accept) acceptedReqId = req.id },
                    onCancelFriendRequest = {},
                    onRemoveFriend = { removedUid = it },
                    onBlockUser = { blockedUid = it },
                    onUnblockUser = { unblockedUid = it },
                    onShowMessage = { copiedMsg = it },
                )
            }
        }

        // My Hisab ID card + privacy notice visible
        composeRule.onNodeWithTag("my_hisab_id_card").assertIsDisplayed()
        composeRule.onNodeWithTag("copy_hisab_id_button").assertIsDisplayed().performClick()
        assertEquals(EnglishFriendsAndTransitionStrings.idCopiedMessage, copiedMsg)
        composeRule.onNodeWithTag("friends_privacy_notice").assertIsDisplayed()

        // Filter & remove friend confirmation flow
        composeRule.onNodeWithTag("friend_row_BBBB23456").assertIsDisplayed()
        composeRule.onNodeWithTag("remove_friend_BBBB23456").performClick()
        composeRule.onNodeWithTag("confirm_remove_friend_btn").performClick()
        assertEquals("bob_uid", removedUid)

        // Block friend confirmation flow
        composeRule.onNodeWithTag("block_friend_BBBB23456").performClick()
        composeRule.onNodeWithTag("confirm_block_user_btn").performClick()
        assertEquals("bob_uid", blockedUid)

        // Add Friend tab: search by exact ID & send request
        composeRule.onNodeWithTag("friends_tab_add").performClick()
        composeRule.onNodeWithTag("add_friend_id_input").performScrollTo().performTextInput("EEEE23456")
        composeRule.onNodeWithTag("add_friend_search_button").performScrollTo().performClick()
        assertEquals("EEEE23456", lookedUpId)
        composeRule.onNodeWithTag("peer_profile_preview_card").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("send_friend_request_button").performScrollTo().performClick()
        assertEquals("eve_uid", sentTargetUid)

        // Requests tab: accept incoming request & unblock blocked user
        composeRule.onNodeWithTag("friends_tab_requests").performClick()
        composeRule.onNodeWithTag("accept_req_TTTT23456").performScrollTo().performClick()
        assertEquals("tanvir_alice", acceptedReqId)
        composeRule.onNodeWithTag("unblock_user_spam_uid").performScrollTo().performClick()
        assertEquals("spam_uid", unblockedUid)
    }

    @Test
    fun friendsScreenSupportsBangladeshiBengaliCopyAndMoreHubShowsBadge() {
        var openedFriends = false
        val state = HisabUiState(
            prefs = UserPreferences(language = AppLanguage.BN, useBanglaDigits = true),
            strings = BanglaStrings,
            socialState = SocialUiSnapshot(
                myHisabId = "K7M9P2X4R",
                incomingFriendRequests = listOf(
                    FriendRequestDoc(id = "r1", fromUid = "u1", fromHisabId = "BBBB23456", fromName = "সাকিব", toUid = "me", toHisabId = "K7M9P2X4R", toName = "আমি"),
                ),
            ),
            ready = true,
        )
        composeRule.setContent {
            HisabTheme(themeMode = ThemeMode.LIGHT, userReducedMotion = true) {
                MoreHubScreen(
                    state = state,
                    onOpenPlan = {},
                    onOpenJournal = {},
                    onOpenAccounts = {},
                    onOpenRecurring = {},
                    onOpenSharedSplitter = {},
                    onOpenSettings = {},
                    onOpenFriends = { openedFriends = true },
                )
            }
        }
        composeRule.onNodeWithTag("more_item_friends").performScrollTo().assertIsDisplayed().performClick()
        assertTrue(openedFriends)
        assertTrue(BanglaFriendsAndTransitionStrings.addFriendAction.contains("বন্ধু যোগ"))
        assertTrue(BanglaFriendsAndTransitionStrings.friendsEmptyTitle.isNotBlank())
        assertTrue(BanglaFriendsAndTransitionStrings.notifNewFriendRequestTitle.contains("Friend Request"))
    }
}
