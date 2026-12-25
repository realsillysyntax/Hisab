package com.example

import android.graphics.Color as AndroidColor
import android.os.Bundle
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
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
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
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
import com.example.ui.screens.JournalScreen
import com.example.ui.screens.LedgerScreen
import com.example.ui.screens.MoreHubScreen
import com.example.ui.screens.PlanHubScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.SharedSplitterScreen
import com.example.ui.screens.TransactionEntrySheet
import com.example.ui.security.PinLockScreen
import com.example.ui.splash.BrandedSplashScreen
import com.example.ui.theme.HisabMotion
import com.example.ui.theme.HisabTheme
import com.example.ui.theme.LocalHisabExtraColors
import com.example.ui.theme.LocalReducedMotion
import com.example.ui.theme.ThemeMode
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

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
    SETTINGS,
}

private enum class RootStage {
    SPLASH,
    LOADING,
    ONBOARDING,
    LOCKED,
    MAIN,
}

class MainActivity : FragmentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val vm: HisabViewModel = viewModel(factory = HisabViewModel.provideFactory(this))
            HisabRoot(
                vm = vm,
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
}

@Composable
private fun HisabRoot(
    vm: HisabViewModel,
    onThemeEdgeToEdge: (Boolean) -> Unit = {},
) {
    val state by vm.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember { CredentialManager.create(context) }

    var showSplash by remember { mutableStateOf(true) }
    var currentTab by remember { mutableStateOf(HisabTab.HOME) }
    var moreSubRoute by remember { mutableStateOf(MoreSubRoute.NONE) }
    var planInitialTab by remember { mutableIntStateOf(0) }

    var showTxSheet by remember { mutableStateOf(false) }
    var editingTx by remember { mutableStateOf<TransactionEntity?>(null) }
    var quickTxType by remember { mutableStateOf("EXPENSE") }
    var quickVoice by remember { mutableStateOf(false) }
    var quickReceipt by remember { mutableStateOf(false) }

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

    DisposableEffect(Unit) {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            vm.onAuthStateChanged(auth.currentUser)
        }
        Firebase.auth.addAuthStateListener(listener)
        onDispose { Firebase.auth.removeAuthStateListener(listener) }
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
        isBangla = state.prefs.language == AppLanguage.BN,
        userReducedMotion = state.prefs.reducedMotion,
    ) {
        val reduced = LocalReducedMotion.current
        val rootStage = when {
            showSplash -> RootStage.SPLASH
            !state.ready -> RootStage.LOADING
            !state.prefs.onboardingCompleted && state.currentUser == null -> RootStage.ONBOARDING
            !state.isPinUnlocked -> RootStage.LOCKED
            else -> RootStage.MAIN
        }

        AnimatedContent(
            targetState = rootStage,
            transitionSpec = { HisabMotion.tabCrossfade(reduced) },
            label = "root_stage_transition",
        ) { stage ->
            when (stage) {
                RootStage.SPLASH -> {
                    BrandedSplashScreen(
                        appReady = state.ready,
                        onFinished = { showSplash = false },
                    )
                }
                RootStage.LOADING -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(MaterialTheme.colorScheme.background)
                            .statusBarsPadding()
                            .padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                    ) {
                        HisabSkeletonCard()
                        HisabSkeletonCard()
                        HisabSkeletonCard()
                    }
                }
                RootStage.ONBOARDING -> {
                    OnboardingScreen(
                        prefs = state.prefs,
                        strings = state.strings,
                        onLanguageChange = vm::setLanguage,
                        onCurrencyChange = vm::setCurrency,
                        onThemeChange = vm::setThemeMode,
                        onGoogleSignedIn = vm::onAuthStateChanged,
                        onFinish = { guest, startAcc -> vm.completeOnboarding(guest, startAcc) },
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
                                    Icon(Icons.Outlined.Add, contentDescription = s.newTransaction)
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
                                NavigationRail(
                                    containerColor = MaterialTheme.colorScheme.surface,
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
                                                    if (selected) tab.iconSelected else tab.iconUnselected,
                                                    contentDescription = tabLabels[tab],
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
                                        )
                                        MoreSubRoute.SPLITTER -> SharedSplitterScreen(
                                            state = state,
                                            onBack = { moreSubRoute = MoreSubRoute.NONE },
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
                                            onSaveBill = vm::saveBill,
                                            onMarkBillPaid = vm::markBillPaid,
                                            onDeleteBill = vm::deleteBill,
                                            onSaveDebt = vm::saveDebt,
                                            onRepayDebt = vm::recordDebtRepayment,
                                            onDeleteDebt = vm::deleteDebt,
                                            onSaveGoal = vm::saveGoal,
                                            onAdjustGoal = vm::adjustGoal,
                                            onDeleteGoal = vm::deleteGoal,
                                        )
                                        MoreSubRoute.JOURNAL -> JournalScreen(
                                            state = state,
                                            onBack = { moreSubRoute = MoreSubRoute.NONE },
                                            onSaveEntry = vm::saveJournal,
                                            onDeleteEntry = vm::deleteJournal,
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
                                            onOpenAccounts = {
                                                currentTab = HisabTab.MORE
                                                moreSubRoute = MoreSubRoute.ACCOUNTS
                                            },
                                            onEditTransaction = { tx ->
                                                editingTx = tx
                                                quickVoice = false
                                                quickReceipt = false
                                                showTxSheet = true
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
                }
            }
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
    onSelectTab: (HisabTab) -> Unit,
    onAddClick: () -> Unit,
) {
    val extra = LocalHisabExtraColors.current

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding(),
        color = extra.surface,
        tonalElevation = 0.dp,
    ) {
        Column {
            HorizontalDivider(color = extra.border.copy(alpha = 0.8f), thickness = 1.dp)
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
                    Surface(
                        onClick = onAddClick,
                        interactionSource = fabInteraction,
                        shape = CircleShape,
                        color = extra.primary,
                        shadowElevation = 4.dp,
                        border = BorderStroke(2.dp, extra.surface),
                        modifier = Modifier
                            .size(50.dp)
                            .scale(fabScale)
                            .testTag("fab_quick_add"),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Outlined.Add,
                                contentDescription = addContentDescription,
                                tint = MaterialTheme.colorScheme.onPrimary,
                                modifier = Modifier.size(26.dp),
                            )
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
        targetValue = if (selected && !reduced) 1.05f else 1f,
        animationSpec = HisabMotion.fastTween(reduced),
        label = "nav_scale",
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
        Box(
            modifier = Modifier
                .width(46.dp)
                .height(28.dp)
                .scale(selectScale)
                .clip(RoundedCornerShape(14.dp))
                .background(pillBg),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = if (selected) tab.iconSelected else tab.iconUnselected,
                contentDescription = label,
                tint = tint,
                modifier = Modifier.size(21.dp),
            )
        }
        Spacer(Modifier.height(3.dp))
        HisabText(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = tint,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}
