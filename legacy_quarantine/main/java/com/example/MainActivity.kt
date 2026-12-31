package com.example
import com.zakiahasan.hisab.R

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.graphics.Color as AndroidColor
import android.os.Bundle
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.fragment.app.FragmentActivity
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.automirrored.outlined.ReceiptLong
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Insights
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Insights
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.local.TransactionEntity
import com.example.data.remote.HisabAuthManager
import com.example.i18n.AppLanguage
import com.example.ui.HisabViewModel
import com.example.ui.components.HisabSkeletonCard
import com.example.ui.components.HisabText
import com.example.ui.components.rememberPressScale
import com.example.ui.onboarding.OnboardingScreen
import com.example.ui.screens.AccountsScreen
import com.example.ui.screens.HomeDashboardScreen
import com.example.ui.screens.InsightsScreen
import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.TextButton
import androidx.compose.ui.window.DialogProperties
import com.example.notifications.HisabNotificationChannels
import com.example.notifications.NotificationConstants
import com.example.notifications.ReminderScheduler
import com.example.ui.screens.NotificationCenterScreen
import kotlinx.coroutines.flow.MutableStateFlow
import com.example.ui.screens.JournalScreen
import com.example.ui.screens.LedgerScreen
import com.example.ui.screens.MoreHubScreen
import com.example.ui.screens.PlanHubScreen
import com.example.ui.screens.RewardsCenterScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.SharedSplitterScreen
import com.example.ui.screens.ThemeStudioScreen
import com.example.ui.screens.TransactionEntrySheet
import com.example.ui.security.PinLockScreen
import com.example.ui.splash.BrandedSplashScreen
import com.example.ui.theme.HisabMotion
import com.example.ui.theme.HisabTheme
import androidx.compose.ui.res.painterResource
import com.example.ui.components.HisabIconPack
import com.example.ui.theme.LocalHisabExtraColors
import com.example.ui.theme.LocalReducedMotion
import com.example.ui.components.SeamlessExperienceTransitionOverlay
import com.example.ai.AgentNavDestination
import com.example.ai.AiAgentUiState
import com.example.i18n.aiAgentStringsFor
import com.example.ui.screens.AiAgentScreen
import com.example.ui.screens.FriendsScreen
import com.example.i18n.friendsAndTransitionStringsFor
import com.example.ui.theme.ThemeMode
import com.example.ui.theme.ThemeTransitionOverlay
import com.example.core.GreetingEngine
import com.example.core.configureAppCheck
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.util.TimeZone

internal enum class HisabTab(
    val route: String,
    val iconSelected: ImageVector,
    val iconUnselected: ImageVector,
) {
    HOME("home", Icons.Filled.Home, Icons.Outlined.Home),
    LEDGER("ledger", Icons.AutoMirrored.Filled.ReceiptLong, Icons.AutoMirrored.Outlined.ReceiptLong),
    INSIGHTS("insights", Icons.Filled.Insights, Icons.Outlined.Insights),
    MORE("more", Icons.Filled.GridView, Icons.Outlined.GridView),
}

private enum class MoreSubRoute {
    NONE,
    PLAN,
    JOURNAL,
    ACCOUNTS,
    SPLITTER,
    THEMES,
    REWARDS,
    SETTINGS,
    NOTIFICATIONS,
    FRIENDS,
    AI_AGENT,
}

private enum class RootStage {
    SPLASH,
    LOADING,
    ONBOARDING,
    LOCKED,
    MAIN,
}

class MainActivity : FragmentActivity() {
    private val pendingDeepLinkIntent = MutableStateFlow<Intent?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        configureAppCheck(this, intent)
        if (intent?.hasExtra(NotificationConstants.EXTRA_ROUTE) == true) {
            pendingDeepLinkIntent.value = intent
        }
        enableEdgeToEdge()
        setContent {
            val vm: HisabViewModel = viewModel(factory = HisabViewModel.provideFactory(this))
            HisabRoot(
                vm = vm,
                deepLinkIntentFlow = pendingDeepLinkIntent,
                onThemeEdgeToEdge = { useDark ->
                    enableEdgeToEdge(
                        statusBarStyle = if (useDark) {
                            SystemBarStyle.dark(AndroidColor.TRANSPARENT)
                        } else {
                            SystemBarStyle.light(AndroidColor.TRANSPARENT, AndroidColor.TRANSPARENT)
                        },
                        navigationBarStyle = if (useDark) {
                            SystemBarStyle.dark(AndroidColor.TRANSPARENT)
                        } else {
                            SystemBarStyle.light(AndroidColor.TRANSPARENT, AndroidColor.TRANSPARENT)
                        },
                    )
                },
            )
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        if (intent.hasExtra(NotificationConstants.EXTRA_ROUTE)) {
            pendingDeepLinkIntent.value = intent
        }
    }
}

@Composable
private fun HisabRoot(
    vm: HisabViewModel,
    deepLinkIntentFlow: MutableStateFlow<Intent?>? = null,
    onThemeEdgeToEdge: (Boolean) -> Unit = {},
) {
    val state by vm.uiState.collectAsStateWithLifecycle()
    val fallbackAiFlow = remember { MutableStateFlow(AiAgentUiState()) }
    val aiAgentState by (vm.aiAgent?.uiState ?: fallbackAiFlow).collectAsStateWithLifecycle()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember { CredentialManager.create(context) }

    var showSplash by remember { mutableStateOf(true) }
    var currentTab by remember { mutableStateOf(HisabTab.HOME) }
    var moreSubRoute by remember { mutableStateOf(MoreSubRoute.NONE) }
    var planInitialTab by remember { mutableIntStateOf(0) }
    var pendingOnboardingProfile by remember { mutableStateOf(state.prefs.experienceProfile) }

    var showTxSheet by remember { mutableStateOf(false) }
    var editingTx by remember { mutableStateOf<TransactionEntity?>(null) }
    var quickTxType by remember { mutableStateOf("EXPENSE") }
    var quickVoice by remember { mutableStateOf(false) }
    var quickReceipt by remember { mutableStateOf(false) }

    var hasOsNotifPermission by remember { mutableStateOf(HisabNotificationChannels.hasNotificationPermission(context)) }
    var showNotifRationale by remember { mutableStateOf(false) }
    val notifPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) { granted ->
        hasOsNotifPermission = granted || HisabNotificationChannels.hasNotificationPermission(context)
        if (granted) {
            vm.rescheduleReminders(enqueueImmediate = true)
        }
    }
    val requestNotificationPermissionWithRationale: () -> Unit = {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            !HisabNotificationChannels.hasNotificationPermission(context)
        ) {
            showNotifRationale = true
        } else if (!HisabNotificationChannels.hasNotificationPermission(context)) {
            HisabNotificationChannels.openAppNotificationSettings(context)
        } else {
            hasOsNotifPermission = true
        }
    }

    LaunchedEffect(state.ready, state.prefs.language, state.prefs.notifyDailyEntryEnabled, state.prefs.notifyDailyEntryHour, state.prefs.notifyDailyEntryMinute, state.prefs.notifyDailyEntryFrequency) {
        if (state.ready) {
            HisabNotificationChannels.ensureCreated(context, state.prefs.language == AppLanguage.BN)
            ReminderScheduler.scheduleAll(context, state.prefs)
            hasOsNotifPermission = HisabNotificationChannels.hasNotificationPermission(context)
        }
    }

    val pendingIntent by (deepLinkIntentFlow ?: remember { MutableStateFlow<Intent?>(null) }).collectAsStateWithLifecycle()
    LaunchedEffect(pendingIntent, state.ready) {
        val intent = pendingIntent ?: return@LaunchedEffect
        if (!state.ready) return@LaunchedEffect
        val route = intent.getStringExtra(NotificationConstants.EXTRA_ROUTE)
        val notifId = intent.getStringExtra(NotificationConstants.EXTRA_NOTIF_ID)
        if (!notifId.isNullOrBlank()) {
            vm.markNotificationRead(notifId)
        }
        when (route) {
            NotificationConstants.ROUTE_PLAN_BUDGETS -> {
                planInitialTab = 0; currentTab = HisabTab.MORE; moreSubRoute = MoreSubRoute.PLAN
            }
            NotificationConstants.ROUTE_PLAN_BILLS -> {
                planInitialTab = 1; currentTab = HisabTab.MORE; moreSubRoute = MoreSubRoute.PLAN
            }
            NotificationConstants.ROUTE_PLAN_DEBTS -> {
                planInitialTab = 2; currentTab = HisabTab.MORE; moreSubRoute = MoreSubRoute.PLAN
            }
            NotificationConstants.ROUTE_PLAN_GOALS -> {
                planInitialTab = 3; currentTab = HisabTab.MORE; moreSubRoute = MoreSubRoute.PLAN
            }
            NotificationConstants.ROUTE_SPLITTER_GROUPS -> {
                currentTab = HisabTab.MORE; moreSubRoute = MoreSubRoute.SPLITTER
            }
            NotificationConstants.ROUTE_INSIGHTS_REPORTS -> {
                currentTab = HisabTab.INSIGHTS; moreSubRoute = MoreSubRoute.NONE
            }
            NotificationConstants.ROUTE_SETTINGS_NOTIFICATIONS -> {
                currentTab = HisabTab.MORE; moreSubRoute = MoreSubRoute.NOTIFICATIONS
            }
            NotificationConstants.ROUTE_FRIENDS -> {
                currentTab = HisabTab.MORE; moreSubRoute = MoreSubRoute.FRIENDS
                vm.refreshSocialState()
            }
            NotificationConstants.ROUTE_HOME -> {
                currentTab = HisabTab.HOME; moreSubRoute = MoreSubRoute.NONE
            }
        }
        deepLinkIntentFlow?.value = null
    }

    LaunchedEffect(aiAgentState.pendingNavigation) {
        val dest = aiAgentState.pendingNavigation ?: return@LaunchedEffect
        when (dest) {
            AgentNavDestination.HOME -> { currentTab = HisabTab.HOME; moreSubRoute = MoreSubRoute.NONE }
            AgentNavDestination.LEDGER -> { currentTab = HisabTab.LEDGER; moreSubRoute = MoreSubRoute.NONE }
            AgentNavDestination.INSIGHTS -> { currentTab = HisabTab.INSIGHTS; moreSubRoute = MoreSubRoute.NONE }
            AgentNavDestination.MORE -> { currentTab = HisabTab.MORE; moreSubRoute = MoreSubRoute.NONE }
            AgentNavDestination.PLAN_BUDGETS -> { planInitialTab = 0; currentTab = HisabTab.MORE; moreSubRoute = MoreSubRoute.PLAN }
            AgentNavDestination.PLAN_BILLS -> { planInitialTab = 1; currentTab = HisabTab.MORE; moreSubRoute = MoreSubRoute.PLAN }
            AgentNavDestination.PLAN_DEBTS -> { planInitialTab = 2; currentTab = HisabTab.MORE; moreSubRoute = MoreSubRoute.PLAN }
            AgentNavDestination.PLAN_GOALS -> { planInitialTab = 3; currentTab = HisabTab.MORE; moreSubRoute = MoreSubRoute.PLAN }
            AgentNavDestination.ACCOUNTS -> { currentTab = HisabTab.MORE; moreSubRoute = MoreSubRoute.ACCOUNTS }
            AgentNavDestination.JOURNAL -> { currentTab = HisabTab.MORE; moreSubRoute = MoreSubRoute.JOURNAL }
            AgentNavDestination.SPLITTER -> { currentTab = HisabTab.MORE; moreSubRoute = MoreSubRoute.SPLITTER }
            AgentNavDestination.FRIENDS -> { currentTab = HisabTab.MORE; moreSubRoute = MoreSubRoute.FRIENDS; vm.refreshSocialState() }
            AgentNavDestination.THEMES -> { currentTab = HisabTab.MORE; moreSubRoute = MoreSubRoute.THEMES }
            AgentNavDestination.REWARDS -> { currentTab = HisabTab.MORE; moreSubRoute = MoreSubRoute.REWARDS }
            AgentNavDestination.SETTINGS -> { currentTab = HisabTab.MORE; moreSubRoute = MoreSubRoute.SETTINGS }
            AgentNavDestination.NOTIFICATIONS -> { currentTab = HisabTab.MORE; moreSubRoute = MoreSubRoute.NOTIFICATIONS }
        }
        vm.aiAgent?.consumePendingNavigation()
    }

    val snackbarHostState = remember { SnackbarHostState() }

    val sysDark = isSystemInDarkTheme()
    val effectiveDark = when (state.prefs.themeMode) {
        ThemeMode.DARK -> true
        ThemeMode.LIGHT -> false
        ThemeMode.SYSTEM -> sysDark
    }
    SideEffect {
        onThemeEdgeToEdge(effectiveDark)
    }

    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner, context) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                vm.refreshClock()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)

        val receiver = object : BroadcastReceiver() {
            override fun onReceive(ctx: Context?, intent: Intent?) {
                vm.refreshClock()
            }
        }
        val filter = IntentFilter().apply {
            addAction(Intent.ACTION_TIME_CHANGED)
            addAction(Intent.ACTION_TIMEZONE_CHANGED)
            addAction(Intent.ACTION_DATE_CHANGED)
        }
        ContextCompat.registerReceiver(context, receiver, filter, ContextCompat.RECEIVER_NOT_EXPORTED)

        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            runCatching { context.unregisterReceiver(receiver) }
        }
    }

    LaunchedEffect(state.timeZoneId, state.clockNowMillis) {
        val tz = TimeZone.getTimeZone(state.timeZoneId)
        val waitMs = GreetingEngine.millisUntilNextBoundary(state.clockNowMillis, tz)
        delay(waitMs)
        vm.refreshClock()
    }

    DisposableEffect(Unit) {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            vm.onAuthStateChanged(auth.currentUser)
        }
        val authInstance = runCatching { Firebase.auth }.getOrNull()
        runCatching { authInstance?.addAuthStateListener(listener) }
        onDispose { runCatching { authInstance?.removeAuthStateListener(listener) } }
    }

    LaunchedEffect(Unit) {
        if (HisabAuthManager.currentUser == null) {
            HisabAuthManager.attemptAutoSignIn(
                context = context,
                credentialManager = credentialManager,
                onAuthSuccess = { user -> vm.onAuthStateChanged(user) },
                onUnauthenticated = {},
                scope = scope,
            )
        }
    }

    LaunchedEffect(state.statusBanner, state.lastDeletedTx) {
        val msg = state.statusBanner ?: return@LaunchedEffect
        val actionLabel = if (state.lastDeletedTx != null && msg == state.strings.transactionDeleted) {
            state.strings.undo
        } else null
        val res = snackbarHostState.showSnackbar(
            message = msg,
            actionLabel = actionLabel,
            duration = SnackbarDuration.Short,
        )
        if (res == SnackbarResult.ActionPerformed && state.lastDeletedTx != null) {
            vm.undoLastDelete()
        }
        vm.clearStatusBanner()
    }

    HisabTheme(
        themeMode = state.prefs.themeMode,
        accentPreset = state.prefs.accentPreset,
        themeId = state.prefs.appliedThemeId,
        fontId = state.prefs.selectedFontId,
        isBangla = state.prefs.language == AppLanguage.BN,
        userReducedMotion = state.prefs.reducedMotion,
        experienceProfile = state.prefs.experienceProfile,
    ) {
        val reduced = LocalReducedMotion.current
        val rootStage = when {
            showSplash -> RootStage.SPLASH
            !state.ready -> RootStage.LOADING
            !state.prefs.onboardingCompleted && state.currentUser == null -> RootStage.ONBOARDING
            !state.isPinUnlocked -> RootStage.LOCKED
            else -> RootStage.MAIN
        }

        Box(modifier = Modifier.fillMaxSize()) {
        AnimatedContent(
            targetState = rootStage,
            transitionSpec = { HisabMotion.rootStageTransition(reduced) },
            label = "root_stage_transition",
        ) { stage ->
            when (stage) {
                RootStage.SPLASH -> {
                    BrandedSplashScreen(
                        appReady = state.ready,
                        appTitle = state.strings.appTitle,
                        tagline = state.strings.tagline,
                        onFinished = { showSplash = false },
                    )
                }
                RootStage.LOADING -> {
                    com.example.ui.components.HisabHomeSkeleton(
                        modifier = Modifier.statusBarsPadding(),
                    )
                }
                RootStage.ONBOARDING -> {
                    OnboardingScreen(
                        prefs = state.prefs,
                        strings = state.strings,
                        onLanguageChange = vm::setLanguage,
                        onCurrencyChange = vm::setCurrency,
                        onThemeChange = vm::setThemeMode,
                        onGoogleSignedIn = vm::onAuthStateChanged,
                        onProfileSelected = { pendingOnboardingProfile = it },
                        onSaveAnswers = vm::saveOnboardingAnswers,
                        onSaveNotificationPref = vm::saveOnboardingNotificationPref,
                        onOsNotificationPermissionChanged = { granted ->
                            hasOsNotifPermission = granted
                            vm.recordOsNotificationPermission(granted)
                            if (granted) {
                                vm.rescheduleReminders(enqueueImmediate = true)
                            }
                        },
                        profileInitState = state.profileInitState,
                        onPrepareExperience = vm::prepareOnboardingExperience,
                        onFinish = { guest, startAcc ->
                            vm.completeOnboarding(guest, startAcc, pendingOnboardingProfile)
                        },
                    )
                }
                RootStage.LOCKED -> {
                    PinLockScreen(
                        strings = state.strings,
                        hasPinLock = state.prefs.hasPinLock,
                        biometricEnabled = state.prefs.biometricLockEnabled,
                        onUnlockAttempt = vm::attemptUnlockPin,
                        onBiometricSuccess = vm::unlockWithBiometric,
                    )
                }
                RootStage.MAIN -> {
                    val s = state.strings
                val tabLabels = mapOf(
                    HisabTab.HOME to s.navHome,
                    HisabTab.LEDGER to s.navLedger,
                    HisabTab.INSIGHTS to s.navInsights,
                    HisabTab.MORE to s.navMore,
                )

                val isSubRoute = moreSubRoute != MoreSubRoute.NONE
                if (isSubRoute) {
                    BackHandler { moreSubRoute = MoreSubRoute.NONE }
                } else if (currentTab != HisabTab.HOME) {
                    BackHandler { currentTab = HisabTab.HOME }
                }

                BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                    val useRail = maxWidth >= 600.dp

                    Scaffold(
                        modifier = Modifier.fillMaxSize(),
                        containerColor = MaterialTheme.colorScheme.background,
                        contentWindowInsets = WindowInsets.safeDrawing,
                        snackbarHost = { SnackbarHost(snackbarHostState) },
                        bottomBar = {
                            if (!useRail && !isSubRoute) {
                                HisabBottomBar(
                                    currentTab = currentTab,
                                    tabLabels = tabLabels,
                                    addContentDescription = s.newTransaction,
                                    sheetOpen = showTxSheet,
                                    onSelectTab = {
                                        currentTab = it
                                        moreSubRoute = MoreSubRoute.NONE
                                    },
                                    onAddClick = {
                                        editingTx = null
                                        quickTxType = "EXPENSE"
                                        quickVoice = false
                                        quickReceipt = false
                                        showTxSheet = true
                                    },
                                )
                            }
                        },
                        floatingActionButton = {
                            if (useRail && !isSubRoute) {
                                val (railFabInteraction, railFabScale) = rememberPressScale(
                                    targetScale = HisabMotion.PRESS_SCALE_FAB,
                                )
                                val railFabRot by animateFloatAsState(
                                    targetValue = if (showTxSheet && !reduced) 45f else 0f,
                                    animationSpec = HisabMotion.bouncySpringOrSnap(reduced),
                                    label = "rail_fab_rot",
                                )
                                FloatingActionButton(
                                    onClick = {
                                        editingTx = null
                                        quickTxType = "EXPENSE"
                                        quickVoice = false
                                        quickReceipt = false
                                        showTxSheet = true
                                    },
                                    interactionSource = railFabInteraction,
                                    shape = CircleShape,
                                    containerColor = MaterialTheme.colorScheme.primary,
                                    contentColor = MaterialTheme.colorScheme.onPrimary,
                                    modifier = Modifier
                                        .scale(railFabScale)
                                        .testTag("fab_quick_add"),
                                ) {
                                    Icon(
                                        painter = painterResource(R.drawable.ic_nav_add),
                                        contentDescription = s.newTransaction,
                                        modifier = Modifier.size(24.dp).rotate(railFabRot),
                                    )
                                }
                            }
                        },
                    ) { innerPadding ->
                        Row(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(innerPadding),
                        ) {
                            if (useRail && !isSubRoute) {
                                val extra = LocalHisabExtraColors.current
                                NavigationRail(
                                    containerColor = extra.glassSurface,
                                    modifier = Modifier.statusBarsPadding(),
                                ) {
                                    Spacer(Modifier.height(12.dp))
                                    HisabTab.entries.forEach { tab ->
                                        val selected = currentTab == tab
                                        NavigationRailItem(
                                            selected = selected,
                                            onClick = {
                                                currentTab = tab
                                                moreSubRoute = MoreSubRoute.NONE
                                            },
                                            icon = {
                                                Icon(
                                                    painter = painterResource(HisabIconPack.navDrawable(tab.route, selected)),
                                                    contentDescription = tabLabels[tab],
                                                    modifier = Modifier.size(22.dp),
                                                )
                                            },
                                            label = { HisabText(tabLabels[tab].orEmpty(), style = MaterialTheme.typography.labelSmall) },
                                            modifier = Modifier.testTag("nav_${tab.route}"),
                                        )
                                    }
                                }
                            }

                            Box(modifier = Modifier.weight(1f).fillMaxSize()) {
                                AnimatedContent(
                                    targetState = if (isSubRoute) moreSubRoute else currentTab,
                                    transitionSpec = {
                                        if (reduced) {
                                            fadeIn(tween(0)) togetherWith fadeOut(tween(0))
                                        } else {
                                            val enteringSub = targetState is MoreSubRoute && initialState !is MoreSubRoute
                                            val leavingSub = targetState !is MoreSubRoute && initialState is MoreSubRoute
                                            when {
                                                enteringSub -> {
                                                    (slideInHorizontally(HisabMotion.enterTween(HisabMotion.NAV_MS, reduced = false)) { it / 8 } +
                                                        fadeIn(HisabMotion.enterTween(HisabMotion.NAV_MS, reduced = false))) togetherWith
                                                        fadeOut(HisabMotion.exitTween(HisabMotion.FAST_MS, reduced = false))
                                                }
                                                leavingSub -> {
                                                    fadeIn(HisabMotion.enterTween(HisabMotion.NAV_MS, reduced = false)) togetherWith
                                                        (slideOutHorizontally(HisabMotion.exitTween(HisabMotion.FAST_MS, reduced = false)) { it / 8 } +
                                                            fadeOut(HisabMotion.exitTween(HisabMotion.FAST_MS, reduced = false)))
                                                }
                                                targetState is HisabTab && initialState is HisabTab -> {
                                                    HisabMotion.tabDirectionalTransition(
                                                        forward = (targetState as HisabTab).ordinal >= (initialState as HisabTab).ordinal,
                                                        reduced = false,
                                                    )
                                                }
                                                else -> HisabMotion.tabCrossfade(reduced = false)
                                            }
                                        }
                                    },
                                    label = "main_nav_content",
                                ) { target ->
                                    when (target) {
                                        MoreSubRoute.SETTINGS -> SettingsScreen(
                                            state = state,
                                            onBack = { moreSubRoute = MoreSubRoute.NONE },
                                            onLanguageChange = vm::setLanguage,
                                            onCurrencyChange = vm::setCurrency,
                                            onThemeModeChange = vm::setThemeMode,
                                            onAccentChange = vm::setAccentPreset,
                                            onBanglaDigitsChange = vm::setBanglaDigits,
                                            onPrivacyModeChange = vm::setPrivacyMode,
                                            onReducedMotionChange = vm::setReducedMotion,
                                            onBiometricLockChange = vm::setBiometricLock,
                                            onSetPin = vm::setPinLock,
                                            onRemovePin = vm::removePinLock,
                                            onSaveAccount = vm::saveAccount,
                                            onGoogleSignedIn = { u -> vm.onAuthStateChanged(u); vm.triggerCloudSync() },
                                            onSignOutComplete = { vm.onAuthStateChanged(null) },
                                            onSyncNow = vm::triggerCloudSync,
                                            onDeleteAllData = vm::deleteAccountDataAndReset,
                                            onImportCsv = vm::importCsv,
                                            onExportJsonBackup = vm::exportJsonBackup,
                                            onOpenThemes = { moreSubRoute = MoreSubRoute.THEMES },
                                            onOpenRewards = { moreSubRoute = MoreSubRoute.REWARDS },
                                            onChangeExperienceProfile = vm::setExperienceProfile,
                                            onUpdateDisplayName = vm::updateDisplayName,
                                            onPickProfilePhotoUri = { uri -> vm.updateProfilePhoto(context, uri) },
                                            onRemoveProfilePhoto = vm::removeProfilePhoto,
                                            onClaimHisabId = vm::ensureHisabIdClaimed,
                                            onRefreshSocial = vm::refreshSocialState,
                                            onLookupByHisabId = vm::lookupFriendByHisabId,
                                            onSendFriendRequest = vm::sendFriendRequest,
                                            onRespondFriendRequest = vm::respondFriendRequest,
                                            onCancelFriendRequest = vm::cancelFriendRequest,
                                            onUnfriend = vm::unfriend,
                                            onBlockUser = vm::blockUser,
                                            onUnblockUser = vm::unblockUser,
                                            onToggleMonitoringEnabled = vm::setMonitoringEnabled,
                                            onSendMonitoringRequest = vm::sendMonitoringRequest,
                                            onApproveMonitoringRequest = vm::approveMonitoringRequest,
                                            onRejectMonitoringRequest = vm::rejectMonitoringRequest,
                                            onRevokeGrant = vm::revokeGrant,
                                            onOpenSharedView = vm::openPermittedSharedView,
                                            onCloseSharedView = vm::closePermittedSharedView,
                                            onBudgetCycleStartDayChange = vm::setBudgetCycleStartDay,
                                            onZeroBasedChange = vm::setZeroBased,
                                            onNotificationsConfigChange = vm::setNotificationsConfig,
                                            onFullNotificationsConfigChange = vm::saveFullNotificationPreferences,
                                            onRequestNotificationPermission = requestNotificationPermissionWithRationale,
                                            onSendTestNotification = vm::sendTestNotification,
                                            onOpenNotificationCenter = { moreSubRoute = MoreSubRoute.NOTIFICATIONS },
                                            onOpenAiAgent = { moreSubRoute = MoreSubRoute.AI_AGENT },
                                        )
                                        MoreSubRoute.AI_AGENT -> {
                                            val aiStrings = aiAgentStringsFor(state.prefs.language)
                                            AiAgentScreen(
                                                language = state.prefs.language,
                                                aiState = aiAgentState,
                                                onBack = { moreSubRoute = MoreSubRoute.NONE },
                                                onSetMode = { vm.aiAgent?.setMode(it) },
                                                onSendMessage = { vm.aiAgent?.sendTextMessage(it) },
                                                onStopGeneration = { vm.aiAgent?.stopGeneration() },
                                                onToggleVoiceChat = { vm.aiAgent?.toggleVoiceChatListening() },
                                                onStopSpeaking = { vm.aiAgent?.stopSpeaking() },
                                                onSetAutoSpeak = { vm.aiAgent?.setVoiceAutoSpeak(it) },
                                                onStartRealtimeCall = { vm.aiAgent?.startRealtimeCall() },
                                                onStopRealtimeCall = { vm.aiAgent?.stopRealtimeCall() },
                                                onToggleRealtimeMute = { vm.aiAgent?.toggleRealtimeMute() },
                                                onSendRealtimeText = { vm.aiAgent?.sendRealtimeText(it) },
                                                onResolveApproval = { approvalId, approved -> vm.aiAgent?.resolveToolApproval(approvalId, approved) },
                                                onUndoTool = { vm.aiAgent?.undoToolAction(it) },
                                                onNewThread = { vm.aiAgent?.startNewThread() },
                                                onSelectThread = { vm.aiAgent?.selectThread(it) },
                                                onDeleteThread = { vm.aiAgent?.deleteThread(it) },
                                                onSaveProvider = { prov, key, chatM, rtM, voice, url, active ->
                                                    vm.aiAgent?.saveProviderConfig(
                                                        provider = prov,
                                                        rawApiKey = key,
                                                        chatModel = chatM,
                                                        realtimeModel = rtM,
                                                        voiceName = voice,
                                                        baseUrlOverride = url,
                                                        makeActive = active,
                                                        successMessage = aiStrings.keySavedBanner,
                                                    )
                                                },
                                                onSetActiveProvider = { vm.aiAgent?.setActiveProvider(it) },
                                                onRemoveKey = { vm.aiAgent?.removeProviderKey(it, aiStrings.keyRemovedBanner) },
                                                onSafetyPolicyChange = { vm.aiAgent?.setSafetyPolicy(it) },
                                                onClearChatsAndLogs = { vm.aiAgent?.clearChatsAndAuditLogs(aiStrings.aiDataClearedBanner) },
                                                onClearError = { vm.aiAgent?.clearError() },
                                            )
                                        }
                                        MoreSubRoute.NOTIFICATIONS -> NotificationCenterScreen(
                                            state = state,
                                            hasOsPermission = hasOsNotifPermission,
                                            onBack = { moreSubRoute = MoreSubRoute.NONE },
                                            onOpenNotification = { item ->
                                                vm.markNotificationRead(item.id)
                                                when (item.deepLinkRoute) {
                                                    NotificationConstants.ROUTE_PLAN_BUDGETS -> {
                                                        planInitialTab = 0; moreSubRoute = MoreSubRoute.PLAN
                                                    }
                                                    NotificationConstants.ROUTE_PLAN_BILLS -> {
                                                        planInitialTab = 1; moreSubRoute = MoreSubRoute.PLAN
                                                    }
                                                    NotificationConstants.ROUTE_PLAN_DEBTS -> {
                                                        planInitialTab = 2; moreSubRoute = MoreSubRoute.PLAN
                                                    }
                                                    NotificationConstants.ROUTE_PLAN_GOALS -> {
                                                        planInitialTab = 3; moreSubRoute = MoreSubRoute.PLAN
                                                    }
                                                    NotificationConstants.ROUTE_SPLITTER_GROUPS -> {
                                                        moreSubRoute = MoreSubRoute.SPLITTER
                                                    }
                                                    NotificationConstants.ROUTE_INSIGHTS_REPORTS -> {
                                                        currentTab = HisabTab.INSIGHTS; moreSubRoute = MoreSubRoute.NONE
                                                    }
                                                    NotificationConstants.ROUTE_FRIENDS -> {
                                                        moreSubRoute = MoreSubRoute.FRIENDS
                                                        vm.refreshSocialState()
                                                    }
                                                    else -> {
                                                        currentTab = HisabTab.HOME; moreSubRoute = MoreSubRoute.NONE
                                                    }
                                                }
                                            },
                                            onMarkRead = vm::markNotificationRead,
                                            onMarkAllRead = vm::markAllNotificationsRead,
                                            onDeleteNotification = vm::deleteNotification,
                                            onClearAll = vm::clearAllNotifications,
                                            onMuteSender = vm::muteSender,
                                            onUnmuteSender = vm::unmuteSender,
                                            onBlockSender = vm::blockUser,
                                            onRequestEnablePermission = requestNotificationPermissionWithRationale,
                                            onOpenOsSettings = { HisabNotificationChannels.openAppNotificationSettings(context) },
                                        )
                                        MoreSubRoute.FRIENDS -> FriendsScreen(
                                            isSignedIn = state.currentUser != null,
                                            myUid = state.currentUser?.uid.orEmpty(),
                                            socialState = state.socialState,
                                            lookedUpPeer = state.lookedUpPeer,
                                            lookupNotFound = state.lookupNotFound,
                                            strings = state.strings,
                                            onBack = { moreSubRoute = MoreSubRoute.NONE },
                                            onRefresh = vm::refreshSocialState,
                                            onClaimHisabId = vm::ensureHisabIdClaimed,
                                            onLookupByHisabId = vm::lookupFriendByHisabId,
                                            onClearLookup = vm::clearPeerLookup,
                                            onSendFriendRequest = vm::sendFriendRequest,
                                            onRespondFriendRequest = vm::respondFriendRequest,
                                            onCancelFriendRequest = vm::cancelFriendRequest,
                                            onRemoveFriend = vm::unfriend,
                                            onBlockUser = vm::blockUser,
                                            onUnblockUser = vm::unblockUser,
                                            onShowMessage = vm::showStatusBanner,
                                            onRequestSignIn = { moreSubRoute = MoreSubRoute.SETTINGS },
                                        )
                                        MoreSubRoute.THEMES -> ThemeStudioScreen(
                                            state = state,
                                            onBack = { moreSubRoute = MoreSubRoute.NONE },
                                            onThemeModeChange = vm::setThemeMode,
                                            onApplyTheme = vm::applyTheme,
                                            onApplyFont = vm::applyFont,
                                            onResetAppearance = vm::resetAppearance,
                                            onRefreshAd = vm::refreshRewardedAd,
                                            onRequestRewardUnlock = { act, type, itemId, label ->
                                                vm.requestRewardUnlock(act, type, itemId, label)
                                            },
                                        )
                                        MoreSubRoute.REWARDS -> RewardsCenterScreen(
                                            state = state,
                                            onBack = { moreSubRoute = MoreSubRoute.NONE },
                                            onRefreshAd = vm::refreshRewardedAd,
                                            onUnlockTheme = { id, label ->
                                                vm.requestRewardUnlock(context as? android.app.Activity, com.example.monetization.RewardItemType.THEME, id.key, label)
                                            },
                                            onApplyTheme = vm::applyTheme,
                                            onUnlockFont = { id, label ->
                                                vm.requestRewardUnlock(context as? android.app.Activity, com.example.monetization.RewardItemType.FONT, id.key, label)
                                            },
                                            onApplyFont = vm::applyFont,
                                        )
                                        MoreSubRoute.SPLITTER -> SharedSplitterScreen(
                                            state = state,
                                            onBack = { moreSubRoute = MoreSubRoute.NONE },
                                            onCreateGroup = vm::createSharedGroup,
                                            onAddGroupMember = vm::addSharedGroupMember,
                                            onRemoveGroupMember = vm::removeSharedGroupMember,
                                            onAddGroupExpense = vm::addSharedGroupExpense,
                                            onDeleteGroupExpense = vm::deleteSharedGroupExpense,
                                            onRecordSettlement = vm::recordSharedSettlement,
                                            onAddBalanceAdjustment = vm::addSharedBalanceAdjustment,
                                            onSendFriendReminder = { targetUid, targetName, ctxType, refId, presetId, body, route ->
                                                vm.sendFriendReminder(targetUid, targetName, ctxType, refId, presetId, body, route)
                                            },
                                        )
                                        MoreSubRoute.ACCOUNTS -> AccountsScreen(
                                            state = state,
                                            onBack = { moreSubRoute = MoreSubRoute.NONE },
                                            onSaveAccount = vm::saveAccount,
                                        )
                                        MoreSubRoute.PLAN -> PlanHubScreen(
                                            state = state,
                                            initialTab = planInitialTab,
                                            onBack = { moreSubRoute = MoreSubRoute.NONE },
                                            onToggleZeroBased = vm::setZeroBased,
                                            onSaveBudget = vm::saveBudget,
                                            onDeleteBudget = vm::deleteBudget,
                                            onAnalyzeBudgets = vm::analyzeBudgetsWithAi,
                                            onSaveBill = vm::saveBill,
                                            onMarkBillPaid = vm::markBillPaid,
                                            onDeleteBill = vm::deleteBill,
                                            onSaveDebt = vm::saveDebt,
                                            onRepayDebt = vm::recordDebtRepayment,
                                            onDeleteDebt = vm::deleteDebt,
                                            onSaveGoal = vm::saveGoal,
                                            onAdjustGoal = vm::adjustGoal,
                                            onDeleteGoal = vm::deleteGoal,
                                            onToggleFavorite = vm::toggleFavoriteId,
                                            onCompanionDisplayed = vm::recordCompanionShown,
                                            onSendFriendReminder = { targetUid, targetName, ctxType, refId, presetId, body, route ->
                                                vm.sendFriendReminder(targetUid, targetName, ctxType, refId, presetId, body, route)
                                            },
                                        )
                                        MoreSubRoute.JOURNAL -> JournalScreen(
                                            state = state,
                                            onBack = { moreSubRoute = MoreSubRoute.NONE },
                                            onSaveEntry = vm::saveJournal,
                                            onDeleteEntry = vm::deleteJournal,
                                            onToggleFavorite = vm::toggleFavoriteId,
                                        )
                                        HisabTab.HOME -> HomeDashboardScreen(
                                            state = state,
                                            onTogglePrivacy = { vm.setPrivacyMode(!state.prefs.privacyMode) },
                                            onOpenSettings = {
                                                currentTab = HisabTab.MORE
                                                moreSubRoute = MoreSubRoute.SETTINGS
                                            },
                                            onQuickAdd = { type, voice, receipt ->
                                                editingTx = null
                                                quickTxType = type
                                                quickVoice = voice
                                                quickReceipt = receipt
                                                showTxSheet = true
                                            },
                                            onOpenLedger = { currentTab = HisabTab.LEDGER },
                                            onOpenBudgets = {
                                                planInitialTab = 0
                                                currentTab = HisabTab.MORE
                                                moreSubRoute = MoreSubRoute.PLAN
                                            },
                                            onOpenDues = {
                                                planInitialTab = 2
                                                currentTab = HisabTab.MORE
                                                moreSubRoute = MoreSubRoute.PLAN
                                            },
                                            onOpenBills = {
                                                planInitialTab = 1
                                                currentTab = HisabTab.MORE
                                                moreSubRoute = MoreSubRoute.PLAN
                                            },
                                            onMarkBillPaid = vm::markBillPaid,
                                            onOpenAccounts = {
                                                currentTab = HisabTab.MORE
                                                moreSubRoute = MoreSubRoute.ACCOUNTS
                                            },
                                            onRetrySync = vm::triggerCloudSync,
                                            onToggleProWidget = vm::toggleProWidgetVisibility,
                                            onResetProWidgets = vm::resetProWidgetVisibility,
                                            onEditTransaction = { tx ->
                                                editingTx = tx
                                                quickVoice = false
                                                quickReceipt = false
                                                showTxSheet = true
                                            },
                                            onOpenGoals = {
                                                planInitialTab = 3
                                                currentTab = HisabTab.MORE
                                                moreSubRoute = MoreSubRoute.PLAN
                                            },
                                            onOpenMore = {
                                                currentTab = HisabTab.MORE
                                                moreSubRoute = MoreSubRoute.NONE
                                            },
                                            onOpenNotificationCenter = {
                                                currentTab = HisabTab.MORE
                                                moreSubRoute = MoreSubRoute.NOTIFICATIONS
                                            },
                                            onOpenAiAgent = {
                                                currentTab = HisabTab.MORE
                                                moreSubRoute = MoreSubRoute.AI_AGENT
                                            },
                                        )
                                        HisabTab.LEDGER -> LedgerScreen(
                                            state = state,
                                            onEditTransaction = { tx ->
                                                editingTx = tx
                                                quickVoice = false
                                                quickReceipt = false
                                                showTxSheet = true
                                            },
                                            onDeleteTransaction = vm::deleteTransaction,
                                            onDuplicateTransaction = vm::duplicateTransaction,
                                            onAddTransaction = {
                                                editingTx = null
                                                quickTxType = "EXPENSE"
                                                quickVoice = false
                                                quickReceipt = false
                                                showTxSheet = true
                                            },
                                        )
                                        HisabTab.INSIGHTS -> InsightsScreen(
                                            state = state,
                                            onExportCsv = vm::exportCsvString,
                                            onOpenSplitter = {
                                                currentTab = HisabTab.MORE
                                                moreSubRoute = MoreSubRoute.SPLITTER
                                            },
                                            onAddTransaction = {
                                                editingTx = null
                                                quickTxType = "EXPENSE"
                                                quickVoice = false
                                                quickReceipt = false
                                                showTxSheet = true
                                            },
                                        )
                                        HisabTab.MORE -> MoreHubScreen(
                                            state = state,
                                            onOpenPlan = { tab ->
                                                planInitialTab = tab
                                                moreSubRoute = MoreSubRoute.PLAN
                                            },
                                            onOpenJournal = { moreSubRoute = MoreSubRoute.JOURNAL },
                                            onOpenAccounts = { moreSubRoute = MoreSubRoute.ACCOUNTS },
                                            onOpenRecurring = {
                                                planInitialTab = 1
                                                moreSubRoute = MoreSubRoute.PLAN
                                            },
                                            onOpenSharedSplitter = { moreSubRoute = MoreSubRoute.SPLITTER },
                                            onOpenSettings = { moreSubRoute = MoreSubRoute.SETTINGS },
                                            onOpenThemes = { moreSubRoute = MoreSubRoute.THEMES },
                                            onOpenRewards = { moreSubRoute = MoreSubRoute.REWARDS },
                                            onOpenFriends = {
                                                moreSubRoute = MoreSubRoute.FRIENDS
                                                vm.refreshSocialState()
                                            },
                                            onOpenAiAgent = { moreSubRoute = MoreSubRoute.AI_AGENT },
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                if (showTxSheet) {
                    TransactionEntrySheet(
                        state = state,
                        initialTx = editingTx,
                        initialType = quickTxType,
                        startVoiceExpanded = quickVoice,
                        startReceiptPicker = quickReceipt,
                        onDismiss = { showTxSheet = false },
                        onSave = { tx ->
                            vm.saveTransaction(tx)
                            if (reduced) {
                                showTxSheet = false
                            } else {
                                scope.launch {
                                    delay(240L)
                                    showTxSheet = false
                                }
                            }
                        },
                    )
                }
                if (showNotifRationale) {
                    val s = state.strings
                    val extra = LocalHisabExtraColors.current
                    AlertDialog(
                        onDismissRequest = { showNotifRationale = false },
                        properties = DialogProperties(usePlatformDefaultWidth = false),
                        modifier = Modifier
                            .fillMaxWidth(0.92f)
                            .widthIn(max = 480.dp),
                        containerColor = extra.elevated,
                        title = {
                            HisabText(s.notifPermissionTitle, style = MaterialTheme.typography.titleLarge, color = extra.textPrimary)
                        },
                        text = {
                            HisabText(s.notifPermissionBenefitBody, style = MaterialTheme.typography.bodyMedium, color = extra.textSecondary)
                        },
                        confirmButton = {
                            TextButton(
                                onClick = {
                                    showNotifRationale = false
                                    vm.markNotifPermissionRationaleShown()
                                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                        notifPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                    } else {
                                        HisabNotificationChannels.openAppNotificationSettings(context)
                                    }
                                },
                                modifier = Modifier.defaultMinSize(minHeight = 48.dp).testTag("notif_rationale_allow_btn"),
                            ) {
                                HisabText(s.enableNotificationsAction, color = extra.primary)
                            }
                        },
                        dismissButton = {
                            TextButton(
                                onClick = {
                                    showNotifRationale = false
                                    vm.markNotifPermissionRationaleShown()
                                },
                                modifier = Modifier.defaultMinSize(minHeight = 48.dp),
                            ) {
                                HisabText(s.notifPermissionLater, color = extra.textSecondary)
                            }
                        },
                    )
                }
                }
            }
        }
        ThemeTransitionOverlay(
            themeId = state.prefs.appliedThemeId,
            triggerNonce = state.themeSwitchNonce,
        )
        SeamlessExperienceTransitionOverlay(
            fromProfile = state.previousExperienceProfile,
            toProfile = state.prefs.experienceProfile,
            triggerNonce = state.profileSwitchNonce,
            strings = friendsAndTransitionStringsFor(state.prefs.language),
        )
        }
    }
}

/**
 * Symmetric 5-slot bottom bar:
 * [ Home ] [ Ledger ] [ + Add ] [ Insights ] [ More ]
 * Every slot occupies its own weight(1f) column so the centered Add button
 * NEVER overlaps adjacent icons, labels, or touch targets at 360dp or wider.
 */
@Composable
internal fun HisabBottomBar(
    currentTab: HisabTab,
    tabLabels: Map<HisabTab, String>,
    addContentDescription: String,
    sheetOpen: Boolean = false,
    onSelectTab: (HisabTab) -> Unit,
    onAddClick: () -> Unit,
) {
    val extra = LocalHisabExtraColors.current
    val reduced = LocalReducedMotion.current

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding(),
        color = extra.glassSurface,
        tonalElevation = 0.dp,
    ) {
        Column {
            HorizontalDivider(color = extra.glassBorder, thickness = 1.dp)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(70.dp)
                    .padding(horizontal = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                BottomBarItem(
                    tab = HisabTab.HOME,
                    label = tabLabels[HisabTab.HOME].orEmpty(),
                    selected = currentTab == HisabTab.HOME,
                    onClick = { onSelectTab(HisabTab.HOME) },
                    modifier = Modifier.weight(1f),
                )
                BottomBarItem(
                    tab = HisabTab.LEDGER,
                    label = tabLabels[HisabTab.LEDGER].orEmpty(),
                    selected = currentTab == HisabTab.LEDGER,
                    onClick = { onSelectTab(HisabTab.LEDGER) },
                    modifier = Modifier.weight(1f),
                )

                // Dedicated physical center column for Add Transaction button (zero overlap)
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(64.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    val (fabInteraction, fabScale) = rememberPressScale(targetScale = HisabMotion.PRESS_SCALE_FAB)
                    val fabIconRot by animateFloatAsState(
                        targetValue = if (sheetOpen && !reduced) 45f else 0f,
                        animationSpec = HisabMotion.bouncySpringOrSnap(reduced),
                        label = "bottom_fab_rot",
                    )
                    val fabHaloPulse = if (reduced || sheetOpen) {
                        0f
                    } else {
                        val inf = rememberInfiniteTransition(label = "fab_halo_inf")
                        val p by inf.animateFloat(
                            initialValue = 0f,
                            targetValue = 1f,
                            animationSpec = infiniteRepeatable(
                                animation = tween(durationMillis = 2200, easing = FastOutSlowInEasing),
                                repeatMode = RepeatMode.Reverse,
                            ),
                            label = "fab_halo_pulse",
                        )
                        p
                    }
                    Box(
                        modifier = Modifier
                            .size(62.dp)
                            .drawBehind {
                                if (!reduced && !sheetOpen) {
                                    drawCircle(
                                        brush = Brush.radialGradient(
                                            colors = listOf(
                                                extra.brandPrimary.copy(alpha = 0.22f + 0.14f * fabHaloPulse),
                                                Color.Transparent,
                                            ),
                                        ),
                                        radius = size.minDimension * (0.44f + 0.08f * fabHaloPulse),
                                        center = Offset(size.width / 2f, size.height / 2f),
                                    )
                                }
                            },
                        contentAlignment = Alignment.Center,
                    ) {
                        Surface(
                            onClick = onAddClick,
                            interactionSource = fabInteraction,
                            shape = CircleShape,
                            color = extra.brandPrimary,
                            shadowElevation = 6.dp,
                            border = BorderStroke(1.5.dp, extra.glassBorder),
                            modifier = Modifier
                                .size(50.dp)
                                .scale(fabScale)
                                .testTag("fab_quick_add"),
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    painter = painterResource(R.drawable.ic_nav_add),
                                    contentDescription = addContentDescription,
                                    tint = MaterialTheme.colorScheme.onPrimary,
                                    modifier = Modifier
                                        .size(26.dp)
                                        .rotate(fabIconRot),
                                )
                            }
                        }
                    }
                }

                BottomBarItem(
                    tab = HisabTab.INSIGHTS,
                    label = tabLabels[HisabTab.INSIGHTS].orEmpty(),
                    selected = currentTab == HisabTab.INSIGHTS,
                    onClick = { onSelectTab(HisabTab.INSIGHTS) },
                    modifier = Modifier.weight(1f),
                )
                BottomBarItem(
                    tab = HisabTab.MORE,
                    label = tabLabels[HisabTab.MORE].orEmpty(),
                    selected = currentTab == HisabTab.MORE,
                    onClick = { onSelectTab(HisabTab.MORE) },
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

@Composable
private fun BottomBarItem(
    tab: HisabTab,
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val extra = LocalHisabExtraColors.current
    val reduced = LocalReducedMotion.current
    val (interaction, pressScale) = rememberPressScale(targetScale = HisabMotion.PRESS_SCALE_CARD)
    val selectScale by animateFloatAsState(
        targetValue = if (selected && !reduced) 1.08f else 1f,
        animationSpec = HisabMotion.bouncySpringOrSnap(reduced),
        label = "nav_scale",
    )
    val pillWidth by animateDpAsState(
        targetValue = if (selected) 48.dp else 28.dp,
        animationSpec = HisabMotion.stateSpringOrSnap(reduced),
        label = "nav_pill_w",
    )
    val pillBg by animateColorAsState(
        targetValue = if (selected) extra.primarySoft else Color.Transparent,
        animationSpec = HisabMotion.smallStateTween(reduced),
        label = "nav_pill_bg",
    )
    val tint by animateColorAsState(
        targetValue = if (selected) extra.primary else extra.textSecondary,
        animationSpec = HisabMotion.smallStateTween(reduced),
        label = "nav_tint",
    )

    val pillBorder by animateColorAsState(
        targetValue = if (selected) extra.secondary.copy(alpha = 0.35f) else Color.Transparent,
        animationSpec = HisabMotion.smallStateTween(reduced),
        label = "nav_pill_border",
    )

    Column(
        modifier = modifier
            .defaultMinSize(minHeight = 56.dp)
            .scale(pressScale)
            .clip(RoundedCornerShape(12.dp))
            .clickable(interactionSource = interaction, indication = null, onClick = onClick)
            .padding(vertical = 4.dp, horizontal = 2.dp)
            .testTag("nav_${tab.route}"),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Surface(
            modifier = Modifier
                .width(pillWidth)
                .height(28.dp)
                .scale(selectScale),
            shape = RoundedCornerShape(14.dp),
            color = pillBg,
            border = if (selected) BorderStroke(1.dp, pillBorder) else null,
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    painter = painterResource(HisabIconPack.navDrawable(tab.route, selected)),
                    contentDescription = label,
                    tint = tint,
                    modifier = Modifier.size(22.dp),
                )
            }
        }
        Spacer(Modifier.height(3.dp))
        val dotProgress by animateFloatAsState(
            targetValue = if (selected) 1f else 0f,
            animationSpec = HisabMotion.bouncySpringOrSnap(reduced),
            label = "nav_active_dot",
        )
        HisabText(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = tint,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Spacer(Modifier.height(2.dp))
        Box(
            modifier = Modifier
                .size(4.dp)
                .graphicsLayer {
                    scaleX = dotProgress
                    scaleY = dotProgress
                    alpha = dotProgress
                }
                .clip(CircleShape)
                .background(extra.primary),
        )
    }
}
