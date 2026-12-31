package com.zakiahasan.hisab.ui.onboarding

import android.Manifest
import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.Clear
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import com.zakiahasan.hisab.core.AccountFormController
import com.zakiahasan.hisab.core.AccountNameValidationError
import com.zakiahasan.hisab.core.ExperienceProfile
import com.zakiahasan.hisab.core.ExperienceProfileCatalog
import com.zakiahasan.hisab.core.HisabAccountType
import com.zakiahasan.hisab.core.OnboardingAnswers
import com.zakiahasan.hisab.core.OnboardingPhase
import com.zakiahasan.hisab.core.ProfileRecommendationEngine
import com.zakiahasan.hisab.core.ReminderPreferenceOption
import com.zakiahasan.hisab.core.SupportedCurrency
import com.zakiahasan.hisab.data.local.UserPreferences
import com.zakiahasan.hisab.data.remote.HisabAuthManager
import com.zakiahasan.hisab.i18n.AppLanguage
import com.zakiahasan.hisab.i18n.HisabStrings
import com.zakiahasan.hisab.i18n.onboardingStringsFor
import com.zakiahasan.hisab.notifications.HisabNotificationChannels
import com.zakiahasan.hisab.ui.components.HisabAccountBadge
import com.zakiahasan.hisab.ui.components.HisabButtonState
import com.zakiahasan.hisab.ui.components.PremiumCard
import com.zakiahasan.hisab.ui.components.HisabIconActionButton
import com.zakiahasan.hisab.ui.components.HisabPillGlideGroup
import com.zakiahasan.hisab.ui.components.HisabProgressButton
import com.zakiahasan.hisab.ui.components.HisabSecondaryButton
import com.zakiahasan.hisab.ui.components.HisabText
import com.zakiahasan.hisab.ui.theme.HisabMotion
import com.zakiahasan.hisab.ui.theme.HisabSpacing
import com.zakiahasan.hisab.ui.theme.LocalHisabExtraColors
import com.zakiahasan.hisab.ui.theme.LocalReducedMotion
import com.zakiahasan.hisab.ui.theme.ThemeMode
import com.zakiahasan.hisab.ui.ProfileInitProgressState
import com.google.firebase.auth.FirebaseUser
import kotlinx.coroutines.CoroutineScope

enum class OnboardingStep(val order: Int) {
    WELCOME(0),
    SETUP_INTRO(1),
    LANGUAGE(2),
    CURRENCY(3),
    PHASE_1(4),
    PHASE_2(5),
    NOTIF_PRE_PERMISSION(6),
    PHASE_3(7),
    RECOMMENDATION(8),
    CINEMATIC_ENTRY(9),
    SIGN_IN_FINISH(10),
    ;

    companion object {
        fun fromLegacyIndex(index: Int): OnboardingStep = when (index) {
            1 -> RECOMMENDATION
            2 -> SIGN_IN_FINISH
            else -> WELCOME
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun OnboardingScreen(
    prefs: UserPreferences,
    strings: HisabStrings,
    onLanguageChange: (AppLanguage) -> Unit,
    onCurrencyChange: (String) -> Unit,
    onThemeChange: (ThemeMode) -> Unit,
    onGoogleSignedIn: (FirebaseUser) -> Unit,
    onFinish: (guestMode: Boolean, startingAccountType: String) -> Unit,
    onProfileSelected: (ExperienceProfile) -> Unit = {},
    initialStep: Int = 0,
    initialOnboardingStep: OnboardingStep? = null,
    onSaveAnswers: (OnboardingAnswers, ExperienceProfile) -> Unit = { _, _ -> },
    onSaveNotificationPref: (ReminderPreferenceOption) -> Unit = {},
    onOsNotificationPermissionChanged: (Boolean) -> Unit = {},
    profileInitState: ProfileInitProgressState? = null,
    onPrepareExperience: (ExperienceProfile, OnboardingAnswers) -> Unit = { _, _ -> },
    authScope: CoroutineScope? = null,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val effectiveAuthScope = authScope ?: scope
    val credentialManager = remember { CredentialManager.create(context) }
    val extra = LocalHisabExtraColors.current
    val reduced = LocalReducedMotion.current
    val onboardingStrings = remember(strings.language) { onboardingStringsFor(strings.language) }

    var currentStep by rememberSaveable(initialOnboardingStep, initialStep) {
        mutableStateOf(initialOnboardingStep ?: OnboardingStep.fromLegacyIndex(initialStep))
    }
    var answers by remember {
        mutableStateOf(
            OnboardingAnswers.fromJson(prefs.onboardingAnswersJson) ?: OnboardingAnswers(),
        )
    }
    val recommendation = remember(answers) {
        ProfileRecommendationEngine.recommend(
            if (answers.answeredCount() > 0) answers else OnboardingAnswers.establishedOwnerDefaults,
        )
    }
    var selectedProfile by rememberSaveable(initialStep) {
        mutableStateOf(
            if (initialStep == 1) prefs.experienceProfile else recommendation.profile,
        )
    }
    var profileManuallyTouched by rememberSaveable { mutableStateOf(initialStep == 1) }

    LaunchedEffect(recommendation.profile, profileManuallyTouched) {
        if (!profileManuallyTouched && answers.isComplete) {
            selectedProfile = recommendation.profile
        }
    }
    LaunchedEffect(selectedProfile) {
        onProfileSelected(selectedProfile)
    }

    var osNotifGranted by remember {
        mutableStateOf(HisabNotificationChannels.hasNotificationPermission(context))
    }
    var notifPermissionDenied by remember { mutableStateOf(false) }
    val notifLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) { granted ->
        val actual = granted || HisabNotificationChannels.hasNotificationPermission(context)
        osNotifGranted = actual
        notifPermissionDenied = !actual
        onOsNotificationPermissionChanged(actual)
    }

    var startingAccountForm by remember {
        mutableStateOf(
            AccountFormController.initialState(
                initialType = HisabAccountType.CASH,
                existingAccounts = emptyList(),
                strings = strings,
                useBanglaDigits = prefs.useBanglaDigits,
            ),
        )
    }
    LaunchedEffect(strings, prefs.useBanglaDigits) {
        startingAccountForm = AccountFormController.syncLanguageIfAutoGenerated(
            state = startingAccountForm,
            existingAccounts = emptyList(),
            strings = strings,
            useBanglaDigits = prefs.useBanglaDigits,
        )
    }

    var isSigningIn by remember { mutableStateOf(false) }
    var authError by rememberSaveable { mutableStateOf<String?>(null) }
    var googleFinishTriggered by rememberSaveable { mutableStateOf(false) }

    val navigateBack: () -> Unit = {
        currentStep = when (currentStep) {
            OnboardingStep.WELCOME -> OnboardingStep.WELCOME
            OnboardingStep.SETUP_INTRO -> OnboardingStep.WELCOME
            OnboardingStep.LANGUAGE -> OnboardingStep.SETUP_INTRO
            OnboardingStep.CURRENCY -> OnboardingStep.LANGUAGE
            OnboardingStep.PHASE_1 -> OnboardingStep.CURRENCY
            OnboardingStep.PHASE_2 -> OnboardingStep.PHASE_1
            OnboardingStep.NOTIF_PRE_PERMISSION -> OnboardingStep.PHASE_2
            OnboardingStep.PHASE_3 -> if (answers.wantsNotifications) OnboardingStep.NOTIF_PRE_PERMISSION else OnboardingStep.PHASE_2
            OnboardingStep.RECOMMENDATION -> OnboardingStep.PHASE_3
            OnboardingStep.CINEMATIC_ENTRY -> OnboardingStep.RECOMMENDATION
            OnboardingStep.SIGN_IN_FINISH -> OnboardingStep.RECOMMENDATION
        }
    }

    BackHandler(enabled = currentStep != OnboardingStep.WELCOME && currentStep != OnboardingStep.CINEMATIC_ENTRY) {
        navigateBack()
    }

    // Full-screen cinematic letter-fill entry screen after Recommendation
    if (currentStep == OnboardingStep.CINEMATIC_ENTRY) {
        LetterFillCinematicScreen(
            profile = selectedProfile,
            strings = onboardingStrings,
            onComplete = { currentStep = OnboardingStep.SIGN_IN_FINISH },
            autoAdvance = true,
            initState = profileInitState,
        )
        return
    }

    val progressFraction = when (currentStep) {
        OnboardingStep.WELCOME -> 0.08f
        OnboardingStep.SETUP_INTRO -> 0.16f
        OnboardingStep.LANGUAGE -> 0.24f
        OnboardingStep.CURRENCY -> 0.34f
        OnboardingStep.PHASE_1 -> 0.48f
        OnboardingStep.PHASE_2 -> 0.62f
        OnboardingStep.NOTIF_PRE_PERMISSION -> 0.70f
        OnboardingStep.PHASE_3 -> 0.80f
        OnboardingStep.RECOMMENDATION -> 0.90f
        OnboardingStep.CINEMATIC_ENTRY -> 0.95f
        OnboardingStep.SIGN_IN_FINISH -> 1.0f
    }

    val scrollState = rememberScrollState()
    LaunchedEffect(currentStep) {
        scrollState.scrollTo(0)
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(extra.background)
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        extra.background,
                        extra.subtleSurface,
                        extra.background,
                    ),
                ),
            ),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = HisabSpacing.screenHorizontal),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            // Top bar with Back button and smooth global progress bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 600.dp)
                    .padding(top = 8.dp, bottom = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                if (currentStep != OnboardingStep.WELCOME) {
                    HisabIconActionButton(
                        icon = Icons.AutoMirrored.Outlined.ArrowBack,
                        contentDescription = strings.back,
                        onClick = navigateBack,
                        tint = extra.textPrimary,
                        modifier = Modifier.testTag("onboarding_back_button"),
                    )
                } else {
                    Spacer(Modifier.size(48.dp))
                }
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(5.dp)
                        .clip(RoundedCornerShape(999.dp))
                        .background(extra.border),
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(progressFraction)
                            .height(5.dp)
                            .clip(RoundedCornerShape(999.dp))
                            .background(extra.primary),
                    )
                }
                Spacer(Modifier.size(20.dp))
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 560.dp)
                    .weight(1f)
                    .verticalScroll(scrollState)
                    .padding(vertical = 12.dp),
                verticalArrangement = Arrangement.Top,
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                AnimatedContent(
                    targetState = currentStep,
                    transitionSpec = {
                        if (reduced) {
                            fadeIn(tween(0)) togetherWith fadeOut(tween(0))
                        } else {
                            val forward = targetState.order >= initialState.order
                            val enter = fadeIn(tween(HisabMotion.STANDARD_MS)) +
                                slideInHorizontally(tween(HisabMotion.STANDARD_MS)) { w -> if (forward) w / 6 else -w / 6 }
                            val exit = fadeOut(tween(HisabMotion.FAST_MS)) +
                                slideOutHorizontally(tween(HisabMotion.FAST_MS)) { w -> if (forward) -w / 8 else w / 8 }
                            enter togetherWith exit
                        }
                    },
                    label = "onboarding_step_content",
                ) { step ->
                    when (step) {
                        OnboardingStep.WELCOME -> {
                            WelcomeIntroStep(
                                onboardingStrings = onboardingStrings,
                                strings = strings,
                                onStart = { currentStep = OnboardingStep.SETUP_INTRO },
                            )
                        }

                        OnboardingStep.SETUP_INTRO -> {
                            SetupIntroStep(
                                onboardingStrings = onboardingStrings,
                                onLetsStart = { currentStep = OnboardingStep.LANGUAGE },
                            )
                        }

                        OnboardingStep.LANGUAGE -> {
                            LanguageSelectionStep(
                                selectedLanguage = prefs.language,
                                onboardingStrings = onboardingStrings,
                                strings = strings,
                                onSelectLanguage = onLanguageChange,
                                onContinue = { currentStep = OnboardingStep.CURRENCY },
                            )
                        }

                        OnboardingStep.CURRENCY -> {
                            CurrencySelectionStep(
                                selectedCurrencyCode = prefs.defaultCurrency,
                                language = prefs.language,
                                onboardingStrings = onboardingStrings,
                                strings = strings,
                                onSelectCurrency = onCurrencyChange,
                                onContinue = { currentStep = OnboardingStep.PHASE_1 },
                            )
                        }

                        OnboardingStep.PHASE_1 -> {
                            QuestionnairePhaseStep(
                                phase = OnboardingPhase.PHASE_1,
                                answers = answers,
                                onboardingStrings = onboardingStrings,
                                strings = strings,
                                onUpdateAnswers = { updated -> answers = updated },
                                onContinue = {
                                    onSaveAnswers(answers, recommendation.profile)
                                    currentStep = OnboardingStep.PHASE_2
                                },
                            )
                        }

                        OnboardingStep.PHASE_2 -> {
                            QuestionnairePhaseStep(
                                phase = OnboardingPhase.PHASE_2,
                                answers = answers,
                                onboardingStrings = onboardingStrings,
                                strings = strings,
                                onUpdateAnswers = { updated -> answers = updated },
                                onContinue = {
                                    answers.reminderPreference?.let { onSaveNotificationPref(it) }
                                    onSaveAnswers(answers, recommendation.profile)
                                    currentStep = if (answers.wantsNotifications && !osNotifGranted) {
                                        OnboardingStep.NOTIF_PRE_PERMISSION
                                    } else {
                                        OnboardingStep.PHASE_3
                                    }
                                },
                            )
                        }

                        OnboardingStep.NOTIF_PRE_PERMISSION -> {
                            NotificationPrePermissionStep(
                                onboardingStrings = onboardingStrings,
                                osPermissionGranted = osNotifGranted,
                                permissionAttemptedAndDenied = notifPermissionDenied,
                                onRequestOsPermission = {
                                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                        notifLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                    } else {
                                        osNotifGranted = true
                                        onOsNotificationPermissionChanged(true)
                                        currentStep = OnboardingStep.PHASE_3
                                    }
                                },
                                onContinue = { currentStep = OnboardingStep.PHASE_3 },
                            )
                        }

                        OnboardingStep.PHASE_3 -> {
                            QuestionnairePhaseStep(
                                phase = OnboardingPhase.PHASE_3,
                                answers = answers,
                                onboardingStrings = onboardingStrings,
                                strings = strings,
                                onUpdateAnswers = { updated -> answers = updated },
                                onContinue = {
                                    val rec = ProfileRecommendationEngine.recommend(answers)
                                    if (!profileManuallyTouched) {
                                        selectedProfile = rec.profile
                                    }
                                    onSaveAnswers(answers, rec.profile)
                                    currentStep = OnboardingStep.RECOMMENDATION
                                },
                            )
                        }

                        OnboardingStep.RECOMMENDATION -> {
                            ProfileRecommendationStep(
                                recommendation = recommendation,
                                selectedProfile = selectedProfile,
                                onboardingStrings = onboardingStrings,
                                strings = strings,
                                onSelectProfile = { profile ->
                                    profileManuallyTouched = true
                                    selectedProfile = profile
                                    onProfileSelected(profile)
                                },
                                onContinue = {
                                    onProfileSelected(selectedProfile)
                                    onSaveAnswers(answers, recommendation.profile)
                                    onPrepareExperience(selectedProfile, answers)
                                    currentStep = OnboardingStep.CINEMATIC_ENTRY
                                },
                            )
                        }

                        OnboardingStep.CINEMATIC_ENTRY -> Unit

                        OnboardingStep.SIGN_IN_FINISH -> {
                            SignInFinishStep(
                                prefs = prefs,
                                strings = strings,
                                onboardingTitle = onboardingStrings.finishStepTitle,
                                onboardingSubtitle = onboardingStrings.finishStepSubtitle,
                                selectedProfile = selectedProfile,
                                startingAccountForm = startingAccountForm,
                                isSigningIn = isSigningIn,
                                authError = authError,
                                onThemeChange = onThemeChange,
                                onAccountFormChange = { startingAccountForm = it },
                                onGoogleSignInClick = { startArg ->
                                    if (isSigningIn || googleFinishTriggered) return@SignInFinishStep
                                    isSigningIn = true
                                    authError = null
                                    HisabAuthManager.launchGoogleSignIn(
                                        context = context,
                                        credentialManager = credentialManager,
                                        scope = effectiveAuthScope,
                                        onAuthSuccess = { user ->
                                            isSigningIn = false
                                            if (googleFinishTriggered) return@launchGoogleSignIn
                                            googleFinishTriggered = true
                                            onProfileSelected(selectedProfile)
                                            onGoogleSignedIn(user)
                                            onFinish(false, startArg)
                                        },
                                        onAuthError = { err ->
                                            isSigningIn = false
                                            authError = err
                                        },
                                        onAuthCancelled = { msg ->
                                            isSigningIn = false
                                            authError = msg
                                        },
                                    )
                                },
                                onGuestClick = { startArg ->
                                    if (isSigningIn || googleFinishTriggered) return@SignInFinishStep
                                    onProfileSelected(selectedProfile)
                                    onFinish(true, startArg)
                                },
                            )
                        }
                    }
                }
            }
            Spacer(Modifier.height(10.dp))
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SignInFinishStep(
    prefs: UserPreferences,
    strings: HisabStrings,
    onboardingTitle: String,
    onboardingSubtitle: String,
    selectedProfile: ExperienceProfile,
    startingAccountForm: com.zakiahasan.hisab.core.AccountFormState,
    isSigningIn: Boolean,
    authError: String?,
    onThemeChange: (ThemeMode) -> Unit,
    onAccountFormChange: (com.zakiahasan.hisab.core.AccountFormState) -> Unit,
    onGoogleSignInClick: (String) -> Unit,
    onGuestClick: (String) -> Unit,
) {
    val extra = LocalHisabExtraColors.current
    val pCfg = ExperienceProfileCatalog.configFor(selectedProfile)

    fun resolveStartingAccountArgument(): String? {
        if (startingAccountForm.selectedType.isPreset) {
            return startingAccountForm.selectedType.key
        }
        val customName = startingAccountForm.name.trim()
        if (customName.isEmpty()) {
            onAccountFormChange(
                startingAccountForm.copy(nameError = AccountNameValidationError.EMPTY_CUSTOM),
            )
            return null
        }
        return "CUSTOM:$customName"
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Surface(
                shape = RoundedCornerShape(999.dp),
                color = Color(pCfg.accentHex).copy(alpha = 0.16f),
            ) {
                HisabText(
                    text = pCfg.title(strings),
                    style = MaterialTheme.typography.labelMedium,
                    color = Color(pCfg.accentHex),
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                )
            }
            HisabText(
                text = onboardingTitle,
                style = MaterialTheme.typography.headlineSmall,
                color = extra.textPrimary,
                fontWeight = FontWeight.Bold,
            )
            HisabText(
                text = onboardingSubtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = extra.textSecondary,
            )
        }

        // Theme selector
        PremiumCard(contentPadding = 14.dp) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                HisabText(
                    text = strings.chooseTheme,
                    style = MaterialTheme.typography.labelLarge,
                    color = extra.textPrimary,
                    fontWeight = FontWeight.SemiBold,
                )
                HisabPillGlideGroup(
                    options = listOf(
                        ThemeMode.DARK to strings.themeDark,
                        ThemeMode.LIGHT to strings.themeLight,
                        ThemeMode.SYSTEM to strings.themeSystem,
                    ),
                    selected = prefs.themeMode,
                    onSelect = onThemeChange,
                    compact = true,
                )
            }
        }

        // Starting wallet selector (preserving preset auto-naming & custom validation)
        PremiumCard(contentPadding = 14.dp) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                HisabText(
                    text = strings.chooseStartingAccount,
                    style = MaterialTheme.typography.labelLarge,
                    color = extra.textPrimary,
                    fontWeight = FontWeight.SemiBold,
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    HisabAccountType.entries.forEach { accType ->
                        val isSelected = startingAccountForm.selectedType == accType
                        val chipBorder by animateColorAsState(
                            targetValue = if (isSelected) extra.primary else extra.border,
                            label = "wallet_chip_border_${accType.key}",
                        )
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = if (isSelected) extra.primarySoft.copy(alpha = 0.72f) else extra.surface,
                            border = BorderStroke(if (isSelected) 1.6.dp else 1.dp, chipBorder),
                            modifier = Modifier
                                .defaultMinSize(minHeight = 48.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .clickable {
                                    onAccountFormChange(
                                        AccountFormController.onSelectType(
                                            state = startingAccountForm,
                                            newType = accType,
                                            existingAccounts = emptyList(),
                                            strings = strings,
                                            useBanglaDigits = prefs.useBanglaDigits,
                                        ),
                                    )
                                }
                                .testTag("onboarding_wallet_${accType.key}"),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                HisabAccountBadge(
                                    accountType = accType.key,
                                    size = 20.dp,
                                    contentDescription = AccountFormController.displayNameFor(accType, strings),
                                )
                                HisabText(
                                    text = AccountFormController.displayNameFor(accType, strings),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (isSelected) extra.primary else extra.textPrimary,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                if (isSelected) {
                                    Icon(
                                        imageVector = Icons.Outlined.Check,
                                        contentDescription = null,
                                        tint = extra.primary,
                                        modifier = Modifier.size(15.dp),
                                    )
                                }
                            }
                        }
                    }
                }

                if (startingAccountForm.selectedType == HisabAccountType.CUSTOM) {
                    val customError = AccountFormController.errorMessage(startingAccountForm.nameError, strings)
                    OutlinedTextField(
                        value = startingAccountForm.name,
                        onValueChange = {
                            onAccountFormChange(AccountFormController.onNameChanged(startingAccountForm, it))
                        },
                        label = { HisabText(strings.accountName, style = MaterialTheme.typography.bodySmall) },
                        placeholder = {
                            HisabText(strings.customAccountPlaceholder, style = MaterialTheme.typography.bodySmall)
                        },
                        singleLine = true,
                        isError = customError != null,
                        trailingIcon = if (startingAccountForm.name.isNotEmpty()) {
                            {
                                IconButton(
                                    onClick = {
                                        onAccountFormChange(AccountFormController.onNameChanged(startingAccountForm, ""))
                                    },
                                    modifier = Modifier.testTag("onboarding_clear_custom_wallet_button"),
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.Clear,
                                        contentDescription = strings.clearField,
                                        tint = extra.textSecondary,
                                    )
                                }
                            }
                        } else null,
                        supportingText = customError?.let { msg ->
                            { HisabText(msg, style = MaterialTheme.typography.labelSmall, color = extra.expense) }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("onboarding_custom_wallet_input"),
                    )
                }

                // Live summary strip
                val cur = remember(prefs.defaultCurrency) { SupportedCurrency.fromCode(prefs.defaultCurrency) }
                val label = if (startingAccountForm.name.isNotBlank()) {
                    startingAccountForm.name.trim()
                } else {
                    AccountFormController.displayNameFor(startingAccountForm.selectedType, strings)
                }
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = extra.subtleSurface,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        HisabText(
                            text = "$label · ${cur.symbol} ${cur.code}",
                            style = MaterialTheme.typography.labelMedium,
                            color = extra.textPrimary,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f),
                        )
                        HisabText(
                            text = pCfg.title(strings),
                            style = MaterialTheme.typography.labelSmall,
                            color = Color(pCfg.accentHex),
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            softWrap = false,
                        )
                    }
                }
            }
        }

        authError?.let { msg ->
            HisabText(
                text = msg,
                color = extra.expense,
                style = MaterialTheme.typography.bodySmall,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth(),
            )
        }

        val btnState = when {
            isSigningIn -> HisabButtonState.LOADING
            authError != null -> HisabButtonState.ERROR
            else -> HisabButtonState.IDLE
        }

        HisabProgressButton(
            text = strings.continueWithGoogle,
            state = btnState,
            errorText = strings.failedRetryLabel,
            onClick = {
                val startArg = resolveStartingAccountArgument() ?: return@HisabProgressButton
                onGoogleSignInClick(startArg)
            },
            testTag = "google_sign_in_button",
            modifier = Modifier.fillMaxWidth(),
        )

        HisabSecondaryButton(
            text = strings.continueAsGuest,
            onClick = {
                val startArg = resolveStartingAccountArgument() ?: return@HisabSecondaryButton
                onGuestClick(startArg)
            },
            modifier = Modifier
                .fillMaxWidth()
                .testTag("continue_guest_button"),
        )
    }
}
