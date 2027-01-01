package com.zakiahasan.hisab

import android.graphics.Bitmap
import android.graphics.Color
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.GetCredentialProviderConfigurationException
import androidx.credentials.exceptions.GetCredentialUnknownException
import androidx.credentials.exceptions.NoCredentialException
import com.google.android.libraries.identity.googleid.GoogleIdTokenParsingException
import com.google.firebase.FirebaseNetworkException
import com.zakiahasan.hisab.core.ProfilePictureHelper
import com.zakiahasan.hisab.data.local.UserPreferences
import com.zakiahasan.hisab.data.remote.AuthSyncTracker
import com.zakiahasan.hisab.data.remote.HisabAuthManager
import com.zakiahasan.hisab.ui.HisabUiState
import com.zakiahasan.hisab.ui.components.HisabAvatar
import com.zakiahasan.hisab.ui.theme.HisabTheme
import com.zakiahasan.hisab.ui.theme.ThemeMode
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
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
class HisabGoogleAuthAndAvatarTest {

    @get:Rule
    val composeRule = createComposeRule()

    // --- Google Sign-In session deduplication & lifecycle ---

    @Test
    fun authSyncTrackerRunsOncePerUidAndResetsOnSignOut() {
        val tracker = AuthSyncTracker()
        assertFalse(tracker.isSameUser("uid_1"))

        // First sign-in triggers sync
        assertTrue(tracker.markSyncedIfNew("uid_1"))
        assertTrue(tracker.isSameUser("uid_1"))

        // Duplicate AuthStateListener + UI callback for same UID is suppressed
        assertFalse(tracker.markSyncedIfNew("uid_1"))

        // Blank UID never triggers sync
        assertFalse(tracker.markSyncedIfNew(""))

        // Switching to a second account triggers sync once for new UID
        assertFalse(tracker.isSameUser("uid_2"))
        assertTrue(tracker.markSyncedIfNew("uid_2"))
        assertFalse(tracker.markSyncedIfNew("uid_2"))

        // Sign-out clears tracking so next sign-in of same user syncs fresh
        tracker.clear()
        assertNull(tracker.lastSyncedUid)
        assertTrue(tracker.markSyncedIfNew("uid_2"))
    }

    // --- Google Sign-In error & cancellation classification ---

    @Test
    fun classifySignInErrorHandlesCancellationAndOAuthConfigCodes() {
        val msg = HisabAuthManager.classifySignInError(
            GetCredentialCancellationException("User dismissed"),
        )
        assertTrue(msg.contains("cancelled", ignoreCase = true))
        assertFalse(msg.contains("SHA-1", ignoreCase = true))

        val canceled16 = HisabAuthManager.classifySignInError(
            GetCredentialCancellationException("16: Caller canceled"),
        )
        assertTrue(canceled16.contains("cancelled", ignoreCase = true))
        assertFalse(canceled16.contains("SHA-1", ignoreCase = true))

        listOf(
            "[28444] Developer console is not set up correctly",
            "12500: A non-recoverable sign in failure occurred",
            "10: DEVELOPER_ERROR",
            "Caller not whitelisted to call this API",
            "Signature mismatch for calling package",
            "App is misconfigured in developer console",
        ).forEach { errText ->
            val classifiedCancel = HisabAuthManager.classifySignInError(
                GetCredentialCancellationException(errText),
            )
            assertTrue("Expected SHA-1 guidance for '$errText', got: $classifiedCancel", classifiedCancel.contains("SHA-1", ignoreCase = true))
        }
    }

    @Test
    fun classifySignInErrorHandlesNoCredentialAndProviderConfigErrors() {
        val noCredMsg = HisabAuthManager.classifySignInError(NoCredentialException("None"))
        assertTrue(noCredMsg.contains("No Google account", ignoreCase = true))

        val configMsg = HisabAuthManager.classifySignInError(
            GetCredentialProviderConfigurationException("Provider missing"),
        )
        assertTrue(configMsg.contains("SHA-1", ignoreCase = true))
    }

    @Test
    fun classifySignInErrorHandlesTokenNetworkDeveloperAndGenericErrors() {
        val tokenMsg = HisabAuthManager.classifySignInError(
            GoogleIdTokenParsingException(RuntimeException("bad token")),
        )
        assertTrue(tokenMsg.contains("token", ignoreCase = true))

        val netMsg = HisabAuthManager.classifySignInError(
            FirebaseNetworkException("No internet"),
        )
        assertTrue(netMsg.contains("Network", ignoreCase = true))

        val devErrMsg = HisabAuthManager.classifySignInError(
            GetCredentialUnknownException("[28444] Developer console is not set up correctly"),
        )
        assertTrue(devErrMsg.contains("SHA-1", ignoreCase = true))

        val err12500 = HisabAuthManager.classifySignInError(
            GetCredentialUnknownException("12500: Sign-in failed"),
        )
        assertTrue(err12500.contains("SHA-1", ignoreCase = true))

        val fallbackMsg = HisabAuthManager.classifySignInError(
            IllegalStateException("Unexpected boom"),
        )
        assertEquals("Unexpected boom", fallbackMsg)
    }

    @Test
    fun launchGoogleSignInDoesNotWedgeSingleFlightWhenScopeIsCancelled() {
        val activity = org.robolectric.Robolectric.buildActivity(androidx.activity.ComponentActivity::class.java).setup().get()
        val credentialManager = androidx.credentials.CredentialManager.create(activity)
        val cancelledJob = kotlinx.coroutines.Job().apply { cancel() }
        val cancelledScope = kotlinx.coroutines.CoroutineScope(kotlinx.coroutines.Dispatchers.Main + cancelledJob)

        var errorCount = 0
        repeat(2) {
            HisabAuthManager.launchGoogleSignIn(
                context = activity,
                credentialManager = credentialManager,
                scope = cancelledScope,
                onAuthSuccess = {},
                onAuthError = { errorCount++ },
            )
        }
        assertEquals(2, errorCount)
    }

    @Test
    fun defaultWebClientIdResourceMatchesGoogleServicesOAuthWebClient() {
        val ctx = androidx.test.core.app.ApplicationProvider.getApplicationContext<android.content.Context>()
        val webClientId = ctx.getString(R.string.default_web_client_id)
        assertEquals(
            "125287866364-dela2h0r515m60huc4s7jbf10lctf486.apps.googleusercontent.com",
            webClientId,
        )
        assertEquals(
            "1:125287866364:android:30b6dc351b099fb6831c79",
            ctx.getString(R.string.google_app_id),
        )
        assertEquals(
            "gen-lang-client-0028753681",
            ctx.getString(R.string.project_id),
        )
        assertEquals(
            "ai-studio-android-hisab-2abd49d3-6c2f-4ee8-9743-7fd84e8bdb29",
            ctx.getString(R.string.firestore_database_id),
        )
    }

    // --- Session persistence safety for Google photo URL ---

    @Test
    fun signedOutStateNeverExposesCachedGooglePhotoUrl() {
        val state = HisabUiState(
            currentUser = null,
            prefs = UserPreferences(
                googlePhotoUrl = "https://lh3.googleusercontent.com/a/cached=s96-c",
            ),
        )
        assertNull(state.effectiveGooglePhotoUrl)
    }

    // --- Google Profile Picture URL normalization & priority ---

    @Test
    fun normalizeGooglePhotoUrlUpgradesSmallThumbnailsAndValidatesHttps() {
        assertEquals(
            "https://lh3.googleusercontent.com/a/ACg8ocIxyz=s256-c",
            ProfilePictureHelper.normalizeGooglePhotoUrl("https://lh3.googleusercontent.com/a/ACg8ocIxyz=s96-c"),
        )
        assertEquals(
            "https://lh3.googleusercontent.com/a/ACg8ocIxyz=s256-c",
            ProfilePictureHelper.normalizeGooglePhotoUrl("https://lh3.googleusercontent.com/a/ACg8ocIxyz=s128"),
        )
        assertEquals(
            "https://lh3.googleusercontent.com/a/ACg8ocIxyz=s400-c",
            ProfilePictureHelper.normalizeGooglePhotoUrl("https://lh3.googleusercontent.com/a/ACg8ocIxyz=s400-c"),
        )
        assertEquals(
            "https://example.com/avatar.png",
            ProfilePictureHelper.normalizeGooglePhotoUrl("  https://example.com/avatar.png  "),
        )

        // Google-hosted HTTP URLs upgrade safely to HTTPS
        assertEquals(
            "https://lh3.googleusercontent.com/a/insecure=s256-c",
            ProfilePictureHelper.normalizeGooglePhotoUrl("http://lh3.googleusercontent.com/a/insecure=s96-c"),
        )
        // Extended Google crop suffixes normalize properly
        assertEquals(
            "https://lh3.googleusercontent.com/a/ACg8ocIxyz=s256-c",
            ProfilePictureHelper.normalizeGooglePhotoUrl("https://lh3.googleusercontent.com/a/ACg8ocIxyz=s96-c-mo"),
        )
        // Invalid / non-Google insecure / blank URLs rejected cleanly
        assertNull(ProfilePictureHelper.normalizeGooglePhotoUrl(null))
        assertNull(ProfilePictureHelper.normalizeGooglePhotoUrl(""))
        assertNull(ProfilePictureHelper.normalizeGooglePhotoUrl("   "))
        assertNull(ProfilePictureHelper.normalizeGooglePhotoUrl("http://example.com/a/insecure.png"))
        assertNull(ProfilePictureHelper.normalizeGooglePhotoUrl("not a url"))
        assertNull(ProfilePictureHelper.normalizeGooglePhotoUrl("content://media/external/images/1"))
    }

    @Test
    fun resolveGooglePhotoUrlAppliesStrictPriorityOrder() {
        val cred = "https://lh3.googleusercontent.com/a/cred=s96-c"
        val fb = "https://lh3.googleusercontent.com/a/fb=s96-c"
        val provider = "https://lh3.googleusercontent.com/a/prov=s96-c"
        val cached = "https://lh3.googleusercontent.com/a/cache=s96-c"

        // 1. Fresh Credential Manager photo wins
        assertEquals(
            "https://lh3.googleusercontent.com/a/cred=s256-c",
            ProfilePictureHelper.resolveGooglePhotoUrl(cred, fb, provider, cached),
        )
        // 2. Falls back to FirebaseUser.photoUrl when credential photo missing/invalid
        assertEquals(
            "https://lh3.googleusercontent.com/a/fb=s256-c",
            ProfilePictureHelper.resolveGooglePhotoUrl("http://bad", fb, provider, cached),
        )
        // 3. Falls back to Google providerData photo
        assertEquals(
            "https://lh3.googleusercontent.com/a/prov=s256-c",
            ProfilePictureHelper.resolveGooglePhotoUrl(null, "", provider, cached),
        )
        // 4. Falls back to persisted DataStore URL after restart
        assertEquals(
            "https://lh3.googleusercontent.com/a/cache=s256-c",
            ProfilePictureHelper.resolveGooglePhotoUrl(null, null, null, cached),
        )
        // 5. Returns null when no valid URL exists
        assertNull(ProfilePictureHelper.resolveGooglePhotoUrl(null, "", "bad", "http://insecure"))
    }

    // --- HisabAvatar Compose rendering & fallback ---

    @Test
    fun avatarRendersInitialsWhenGooglePhotoMissingOrInvalid() {
        composeRule.setContent {
            HisabTheme(themeMode = ThemeMode.LIGHT) {
                HisabAvatar(
                    displayName = "Zakia Hasan",
                    customPhotoDataUri = null,
                    googlePhotoUrl = "http://invalid-insecure-url.example/pic.jpg",
                )
            }
        }

        composeRule.onNodeWithTag("avatar_initials", useUnmergedTree = true).assertIsDisplayed()
        composeRule.onNodeWithText("ZH", useUnmergedTree = true).assertIsDisplayed()
        composeRule.onNodeWithTag("avatar_google_image", useUnmergedTree = true).assertDoesNotExist()
        composeRule.onNodeWithTag("avatar_custom_image", useUnmergedTree = true).assertDoesNotExist()
    }

    @Test
    fun avatarRequestsGoogleImageWhenValidHttpsUrlAvailable() {
        composeRule.setContent {
            HisabTheme(themeMode = ThemeMode.LIGHT) {
                HisabAvatar(
                    displayName = "Zakia Hasan",
                    customPhotoDataUri = null,
                    googlePhotoUrl = "https://lh3.googleusercontent.com/a/valid_user=s96-c",
                )
            }
        }

        // Initials remain underneath while remote image loads; AsyncImage node is mounted
        composeRule.onNodeWithTag("avatar_initials", useUnmergedTree = true).assertExists()
        composeRule.onNodeWithTag("avatar_google_image", useUnmergedTree = true).assertExists()
        composeRule.onNodeWithTag("avatar_custom_image", useUnmergedTree = true).assertDoesNotExist()
    }

    @Test
    fun avatarPrioritizesCustomLocalPhotoOverGooglePhoto() {
        val bmp = Bitmap.createBitmap(32, 32, Bitmap.Config.ARGB_8888).apply {
            eraseColor(Color.parseColor("#10B981"))
        }
        val dataUri = ProfilePictureHelper.compressBitmapToDataUri(bmp)
        bmp.recycle()
        assertNotNull(dataUri)

        composeRule.setContent {
            HisabTheme(themeMode = ThemeMode.LIGHT) {
                HisabAvatar(
                    displayName = "Zakia Hasan",
                    customPhotoDataUri = dataUri,
                    googlePhotoUrl = "https://lh3.googleusercontent.com/a/valid_user=s96-c",
                )
            }
        }

        composeRule.waitUntil(timeoutMillis = 3_000L) {
            composeRule.onAllNodes(
                androidx.compose.ui.test.hasTestTag("avatar_custom_image"),
                useUnmergedTree = true,
            ).fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("avatar_custom_image", useUnmergedTree = true).assertIsDisplayed()
        composeRule.onNodeWithTag("avatar_google_image", useUnmergedTree = true).assertDoesNotExist()
    }

    @Test
    fun compressUriToDataUriDecodesRealFileAndContentUriWithinSizeLimit() {
        val ctx = androidx.test.core.app.ApplicationProvider.getApplicationContext<android.content.Context>()
        val sourceBmp = Bitmap.createBitmap(640, 400, Bitmap.Config.ARGB_8888).apply {
            eraseColor(Color.parseColor("#0F766E"))
        }
        val tempFile = java.io.File(ctx.cacheDir, "picker_sample.jpg")
        java.io.FileOutputStream(tempFile).use { out ->
            assertTrue(sourceBmp.compress(Bitmap.CompressFormat.JPEG, 92, out))
        }
        sourceBmp.recycle()

        try {
            val fileRes = ProfilePictureHelper.compressUriToDataUri(ctx, android.net.Uri.fromFile(tempFile))
            assertTrue("Expected file URI compression to succeed, got: ${fileRes.exceptionOrNull()}", fileRes.isSuccess)
            val fileDataUri = fileRes.getOrThrow()
            assertTrue(fileDataUri.startsWith("data:image/jpeg;base64,"))
            val fileBytes = ProfilePictureHelper.estimatedByteSize(fileDataUri)
            assertTrue("Expected $fileBytes within 1..${ProfilePictureHelper.MAX_AVATAR_BYTES}", fileBytes in 1..ProfilePictureHelper.MAX_AVATAR_BYTES)
            val decoded = ProfilePictureHelper.decodeDataUriBitmap(fileDataUri)
            assertNotNull(decoded)
            assertEquals(decoded!!.width, decoded.height)

            // Also verify content:// URI served through ContentResolver ParcelFileDescriptor
            val authority = "com.zakiahasan.hisab.testpicker"
            val testProvider = object : android.content.ContentProvider() {
                override fun onCreate() = true
                override fun query(
                    uri: android.net.Uri,
                    projection: Array<out String>?,
                    selection: String?,
                    selectionArgs: Array<out String>?,
                    sortOrder: String?,
                ): android.database.Cursor? = null
                override fun getType(uri: android.net.Uri) = "image/jpeg"
                override fun insert(uri: android.net.Uri, values: android.content.ContentValues?) = null
                override fun delete(uri: android.net.Uri, selection: String?, selectionArgs: Array<out String>?) = 0
                override fun update(uri: android.net.Uri, values: android.content.ContentValues?, selection: String?, selectionArgs: Array<out String>?) = 0
                override fun openFile(uri: android.net.Uri, mode: String): android.os.ParcelFileDescriptor =
                    android.os.ParcelFileDescriptor.open(tempFile, android.os.ParcelFileDescriptor.MODE_READ_ONLY)
            }
            val providerInfo = android.content.pm.ProviderInfo().apply { this.authority = authority }
            testProvider.attachInfo(ctx, providerInfo)
            org.robolectric.shadows.ShadowContentResolver.registerProviderInternal(authority, testProvider)
            val contentUri = android.net.Uri.parse("content://$authority/media/42")
            val contentRes = ProfilePictureHelper.compressUriToDataUri(ctx, contentUri)
            assertTrue("Expected content:// URI compression to succeed, got: ${contentRes.exceptionOrNull()}", contentRes.isSuccess)
            val contentBytes = ProfilePictureHelper.estimatedByteSize(contentRes.getOrThrow())
            assertTrue(contentBytes in 1..ProfilePictureHelper.MAX_AVATAR_BYTES)
        } finally {
            tempFile.delete()
        }
    }

    @Test
    fun compressUriToDataUriFailsCleanlyForMissingUri() {
        val ctx = androidx.test.core.app.ApplicationProvider.getApplicationContext<android.content.Context>()
        val missingUri = android.net.Uri.fromFile(java.io.File(ctx.cacheDir, "does_not_exist_12345.jpg"))
        val res = ProfilePictureHelper.compressUriToDataUri(ctx, missingUri)
        assertTrue(res.isFailure)
    }

    @Test
    fun persistReceiptImageCopiesFileIntoAppPrivateStorage() {
        val ctx = androidx.test.core.app.ApplicationProvider.getApplicationContext<android.content.Context>()
        val tempFile = java.io.File(ctx.cacheDir, "receipt_sample.jpg")
        tempFile.writeBytes(byteArrayOf(0xFF.toByte(), 0xD8.toByte(), 0xFF.toByte(), 0xE0.toByte(), 1, 2, 3, 4))
        var copiedFile: java.io.File? = null
        try {
            val res = ProfilePictureHelper.persistReceiptImage(ctx, android.net.Uri.fromFile(tempFile))
            assertTrue("Expected receipt copy to succeed, got: ${res.exceptionOrNull()}", res.isSuccess)
            val persistedUri = android.net.Uri.parse(res.getOrThrow())
            assertEquals("file", persistedUri.scheme)
            copiedFile = java.io.File(persistedUri.path!!)
            assertTrue(copiedFile.exists())
            assertTrue(copiedFile.parentFile?.name == "receipts")
            assertEquals(8L, copiedFile.length())
        } finally {
            tempFile.delete()
            copiedFile?.delete()
        }
    }

    @Test
    fun budgetAiParseAdviceJsonStripsCodeFencesAndRejectsCorruptPayload() {
        val fenced = """
            ```json
            {"headline":"On track","patternSummary":"Steady","exceedRiskSummary":"Low","dailyAllowanceNote":"Ok","categoryRecommendations":["Cut tea"],"highSpendAlerts":[],"confidenceExplanation":"Good"}
            ```
        """.trimIndent()
        val parsed = com.zakiahasan.hisab.data.remote.BudgetAiAssistant.parseAdviceJson(
            jsonString = fenced,
            fallbackRisk = com.zakiahasan.hisab.core.ExceedRiskLevel.LOW,
            modelUsed = "gemini-4-hydrogen",
        )
        assertEquals("On track", parsed.headline)
        assertEquals(listOf("Cut tea"), parsed.categoryRecommendations)

        val bad = runCatching {
            com.zakiahasan.hisab.data.remote.BudgetAiAssistant.parseAdviceJson(
                jsonString = "not json at all",
                fallbackRisk = com.zakiahasan.hisab.core.ExceedRiskLevel.LOW,
                modelUsed = "gemini-4-hydrogen",
            )
        }
        assertTrue(bad.isFailure)
        assertTrue(bad.exceptionOrNull() is IllegalStateException)
    }
}
