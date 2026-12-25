package com.example.ui.screens

import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.CloudSync
import androidx.compose.material.icons.outlined.DeleteForever
import androidx.compose.material.icons.outlined.Fingerprint
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.UploadFile
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import com.example.core.CsvImportExport
import com.example.core.CsvParsedRow
import com.example.core.MoneyMath
import com.example.core.SupportedCurrency
import com.example.data.local.AccountEntity
import com.example.data.remote.HisabAuthManager
import com.example.i18n.AppLanguage
import com.example.ui.HisabUiState
import com.example.ui.components.BrandedEmptyState
import com.example.ui.components.EmptyStateKind
import com.example.ui.components.HisabCard
import com.example.ui.components.HisabDestructiveButton
import com.example.ui.components.HisabIconActionButton
import com.example.ui.components.HisabPrimaryButton
import com.example.ui.components.HisabSecondaryButton
import com.example.ui.components.HisabTertiaryButton
import com.example.ui.components.HisabText
import com.example.ui.components.MoneyText
import com.example.ui.components.accountIconFor
import com.example.ui.security.BiometricAvailability
import com.example.ui.security.BiometricLockHelper
import com.example.ui.theme.AccentPreset
import com.example.ui.theme.HisabSpacing
import com.example.ui.theme.LocalHisabExtraColors
import com.example.ui.theme.ThemeMode
import com.google.firebase.auth.FirebaseUser
import kotlinx.coroutines.launch
import java.util.UUID

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SettingsScreen(
    state: HisabUiState,
    onBack: () -> Unit,
    onLanguageChange: (AppLanguage) -> Unit,
    onCurrencyChange: (String) -> Unit,
    onThemeModeChange: (ThemeMode) -> Unit,
    onAccentChange: (AccentPreset) -> Unit,
    onBanglaDigitsChange: (Boolean) -> Unit,
    onPrivacyModeChange: (Boolean) -> Unit,
    onBiometricLockChange: (Boolean) -> Unit = {},
    onSetPin: (String) -> Unit,
    onRemovePin: () -> Unit,
    onSaveAccount: (AccountEntity) -> Unit,
    onGoogleSignedIn: (FirebaseUser) -> Unit,
    onSignOutComplete: () -> Unit,
    onSyncNow: () -> Unit,
    onDeleteAllData: () -> Unit,
    onImportCsv: (List<CsvParsedRow>, String) -> Unit,
    onExportJsonBackup: suspend () -> String,
) {
    BackHandler(onBack = onBack)

    val s = state.strings
    val extra = LocalHisabExtraColors.current
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember { CredentialManager.create(context) }

    var isSigningIn by remember { mutableStateOf(false) }
    var authError by remember { mutableStateOf<String?>(null) }
    var biometricNote by remember { mutableStateOf<String?>(null) }
    var showPinDialog by remember { mutableStateOf(false) }
    var showAccountDialog by remember { mutableStateOf(false) }
    var showCsvDialog by remember { mutableStateOf(false) }
    var showDeleteConfirm by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(extra.background)
            .testTag("settings_screen"),
        contentPadding = PaddingValues(
            start = HisabSpacing.screenHorizontal,
            end = HisabSpacing.screenHorizontal,
            top = 12.dp,
            bottom = 48.dp,
        ),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                HisabIconActionButton(
                    icon = Icons.AutoMirrored.Outlined.ArrowBack,
                    contentDescription = s.back,
                    onClick = onBack,
                    tint = extra.textPrimary,
                    modifier = Modifier.testTag("settings_back_button"),
                )
                Spacer(Modifier.width(4.dp))
                HisabText(
                    text = s.settings,
                    style = MaterialTheme.typography.headlineMedium,
                    color = extra.textPrimary,
                )
            }
        }

        // Account & Cloud Sync Card
        item {
            HisabCard {
                val user = state.currentUser
                if (user != null) {
                    HisabText(s.signedInAs, style = MaterialTheme.typography.labelSmall, color = extra.textSecondary)
                    Spacer(Modifier.height(2.dp))
                    HisabText(
                        text = user.displayName ?: user.email ?: "Google User",
                        style = MaterialTheme.typography.titleMedium,
                        color = extra.textPrimary,
                    )
                    user.email?.let { HisabText(it, style = MaterialTheme.typography.bodySmall, color = extra.textSecondary) }
                    Spacer(Modifier.height(14.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        HisabPrimaryButton(
                            text = s.syncNow,
                            icon = Icons.Outlined.CloudSync,
                            loading = state.isSyncing,
                            onClick = onSyncNow,
                            modifier = Modifier.weight(1f),
                        )
                        HisabSecondaryButton(
                            text = s.signOut,
                            onClick = {
                                scope.launch {
                                    HisabAuthManager.signOut(credentialManager)
                                    onSignOutComplete()
                                }
                            },
                            modifier = Modifier.weight(1f),
                        )
                    }
                } else {
                    HisabText(s.guestModeActive, style = MaterialTheme.typography.titleMedium, color = extra.textPrimary)
                    Spacer(Modifier.height(4.dp))
                    HisabText(s.guestModeNote, style = MaterialTheme.typography.bodySmall, color = extra.textSecondary)
                    authError?.let {
                        Spacer(Modifier.height(6.dp))
                        HisabText(it, color = extra.expense, style = MaterialTheme.typography.bodySmall)
                    }
                    Spacer(Modifier.height(14.dp))
                    HisabPrimaryButton(
                        text = s.continueWithGoogle,
                        loading = isSigningIn,
                        onClick = {
                            isSigningIn = true
                            authError = null
                            HisabAuthManager.launchGoogleSignIn(
                                context = context,
                                credentialManager = credentialManager,
                                scope = scope,
                                onAuthSuccess = { u -> isSigningIn = false; onGoogleSignedIn(u) },
                                onAuthError = { err -> isSigningIn = false; authError = err },
                                onAuthCancelled = { isSigningIn = false },
                            )
                        },
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }
        }

        // Language, Currency & Appearance
        item {
            HisabCard {
                HisabText(s.chooseLanguage, style = MaterialTheme.typography.titleSmall, color = extra.textPrimary)
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    AppLanguage.entries.forEach { lang ->
                        FilterChip(
                            selected = state.prefs.language == lang,
                            onClick = { onLanguageChange(lang) },
                            label = { HisabText(lang.label, style = MaterialTheme.typography.labelLarge) },
                            modifier = Modifier.defaultMinSize(minHeight = 48.dp),
                        )
                    }
                }
                Spacer(Modifier.height(14.dp))
                HisabText(s.chooseCurrency, style = MaterialTheme.typography.titleSmall, color = extra.textPrimary)
                Spacer(Modifier.height(8.dp))
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    SupportedCurrency.entries.forEach { cur ->
                        FilterChip(
                            selected = state.prefs.defaultCurrency == cur.code,
                            onClick = { onCurrencyChange(cur.code) },
                            label = { HisabText("${cur.symbol} ${cur.code}", style = MaterialTheme.typography.labelMedium) },
                            modifier = Modifier.defaultMinSize(minHeight = 48.dp),
                        )
                    }
                }
                Spacer(Modifier.height(14.dp))
                HisabText(s.appearance, style = MaterialTheme.typography.titleSmall, color = extra.textPrimary)
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(ThemeMode.DARK to s.themeDark, ThemeMode.LIGHT to s.themeLight, ThemeMode.SYSTEM to s.themeSystem).forEach { (m, l) ->
                        FilterChip(
                            selected = state.prefs.themeMode == m,
                            onClick = { onThemeModeChange(m) },
                            label = { HisabText(l, style = MaterialTheme.typography.labelMedium) },
                            modifier = Modifier.defaultMinSize(minHeight = 48.dp),
                        )
                    }
                }
                Spacer(Modifier.height(14.dp))
                HisabText(s.accentColor, style = MaterialTheme.typography.titleSmall, color = extra.textPrimary)
                Spacer(Modifier.height(8.dp))
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    AccentPreset.entries.forEach { preset ->
                        FilterChip(
                            selected = state.prefs.accentPreset == preset,
                            onClick = { onAccentChange(preset) },
                            label = { Text(preset.name.lowercase().replace("_", " ").replaceFirstChar { it.uppercase() }) },
                            modifier = Modifier.defaultMinSize(minHeight = 48.dp),
                        )
                    }
                }
                Spacer(Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    HisabText(s.banglaDigits, style = MaterialTheme.typography.bodyMedium, color = extra.textPrimary)
                    Switch(state.prefs.useBanglaDigits, onBanglaDigitsChange)
                }
            }
        }

        // Privacy & PIN Lock
        item {
            HisabCard {
                HisabText(s.privacySecurity, style = MaterialTheme.typography.titleMedium, color = extra.textPrimary)
                Spacer(Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(Modifier.weight(1f)) {
                        HisabText(s.privacyMode, style = MaterialTheme.typography.bodyMedium, color = extra.textPrimary)
                        HisabText(s.privacyModeDesc, style = MaterialTheme.typography.bodySmall, color = extra.textSecondary)
                    }
                    Switch(state.prefs.privacyMode, onPrivacyModeChange)
                }
                Spacer(Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    HisabSecondaryButton(
                        text = if (state.prefs.hasPinLock) "Change PIN" else s.setPin,
                        icon = Icons.Outlined.Lock,
                        onClick = { showPinDialog = true },
                        modifier = Modifier.weight(1f),
                    )
                    if (state.prefs.hasPinLock) {
                        HisabTertiaryButton(
                            text = s.removePin,
                            onClick = onRemovePin,
                            color = extra.expense,
                        )
                    }
                }
                Spacer(Modifier.height(14.dp))
                HorizontalDivider(color = extra.border.copy(alpha = 0.55f))
                Spacer(Modifier.height(12.dp))
                val bioAvailability = remember(context) { BiometricLockHelper.checkAvailability(context) }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f).padding(end = 10.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Fingerprint,
                            contentDescription = s.biometricLock,
                            tint = extra.primary,
                            modifier = Modifier.size(20.dp),
                        )
                        Spacer(Modifier.width(10.dp))
                        Column {
                            HisabText(s.biometricLock, style = MaterialTheme.typography.bodyMedium, color = extra.textPrimary)
                            HisabText(
                                text = when (bioAvailability) {
                                    BiometricAvailability.AVAILABLE -> s.biometricLockDesc
                                    BiometricAvailability.NONE_ENROLLED -> s.biometricNotEnrolled
                                    BiometricAvailability.UNAVAILABLE -> s.biometricUnavailable
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = extra.textSecondary,
                            )
                        }
                    }
                    Switch(
                        checked = state.prefs.biometricLockEnabled,
                        onCheckedChange = { wantEnabled ->
                            biometricNote = null
                            if (!wantEnabled) {
                                onBiometricLockChange(false)
                            } else {
                                when (BiometricLockHelper.checkAvailability(context)) {
                                    BiometricAvailability.AVAILABLE -> {
                                        BiometricLockHelper.authenticate(
                                            context = context,
                                            title = s.biometricLock,
                                            subtitle = s.biometricPromptSubtitle,
                                            negativeButtonText = s.cancel,
                                            allowDeviceCredentialFallback = false,
                                            onSuccess = { onBiometricLockChange(true) },
                                            onError = { err -> biometricNote = err },
                                            onCancelled = {},
                                        )
                                    }
                                    BiometricAvailability.NONE_ENROLLED -> {
                                        biometricNote = s.biometricNotEnrolled
                                        BiometricLockHelper.launchEnrollmentSettings(context)
                                    }
                                    BiometricAvailability.UNAVAILABLE -> {
                                        biometricNote = s.biometricUnavailable
                                    }
                                }
                            }
                        },
                        modifier = Modifier.testTag("biometric_lock_switch"),
                    )
                }
                biometricNote?.let { note ->
                    Spacer(Modifier.height(6.dp))
                    HisabText(note, style = MaterialTheme.typography.bodySmall, color = extra.expense)
                }
            }
        }

        // Accounts Manager
        item {
            HisabCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        Icon(Icons.Outlined.AccountBalanceWallet, null, tint = extra.primary, modifier = Modifier.size(20.dp))
                        Spacer(Modifier.width(8.dp))
                        HisabText(s.manageAccounts, style = MaterialTheme.typography.titleMedium, color = extra.textPrimary)
                    }
                    HisabTertiaryButton(
                        text = s.add,
                        icon = Icons.Outlined.Add,
                        onClick = { showAccountDialog = true },
                    )
                }
                HisabText(s.manualTrackingNote, style = MaterialTheme.typography.labelSmall, color = extra.textSecondary)
                Spacer(Modifier.height(10.dp))
                if (state.accounts.isEmpty()) {
                    BrandedEmptyState(
                        title = s.noAccountsTitle,
                        body = s.noAccountsBody,
                        kind = EmptyStateKind.NO_ACCOUNTS,
                        showIllustration = false,
                    )
                } else {
                    state.accounts.forEachIndexed { idx, acc ->
                        if (idx > 0) HorizontalDivider(color = extra.border.copy(alpha = 0.5f))
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                Icon(accountIconFor(acc.accountType), null, tint = extra.textSecondary, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(10.dp))
                                Column {
                                    HisabText(acc.name, style = MaterialTheme.typography.bodyMedium, color = extra.textPrimary)
                                    HisabText(acc.accountType.replace("_", " "), style = MaterialTheme.typography.labelSmall, color = extra.textSecondary)
                                }
                            }
                            MoneyText(
                                text = MoneyMath.formatMoney(
                                    state.accountBalances[acc.id] ?: 0L,
                                    acc.currency,
                                    state.prefs.useBanglaDigits,
                                    privacyMasked = state.prefs.privacyMode,
                                ),
                                style = MaterialTheme.typography.bodyMedium,
                                color = extra.textPrimary,
                            )
                        }
                    }
                }
            }
        }

        // Backup & Import Center
        item {
            HisabCard {
                HisabText(s.backupRestore, style = MaterialTheme.typography.titleMedium, color = extra.textPrimary)
                Spacer(Modifier.height(12.dp))
                HisabSecondaryButton(
                    text = s.csvImportCenter,
                    icon = Icons.Outlined.UploadFile,
                    onClick = { showCsvDialog = true },
                    modifier = Modifier.fillMaxWidth(),
                )
                Spacer(Modifier.height(8.dp))
                HisabSecondaryButton(
                    text = s.exportJsonBackup,
                    icon = Icons.Outlined.Share,
                    onClick = {
                        scope.launch {
                            val json = onExportJsonBackup()
                            val intent = Intent(Intent.ACTION_SEND).apply {
                                type = "application/json"
                                putExtra(Intent.EXTRA_SUBJECT, "Hisab-হিসাব Backup")
                                putExtra(Intent.EXTRA_TEXT, json)
                            }
                            context.startActivity(Intent.createChooser(intent, s.exportJsonBackup))
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }

        // About EdgarWorks
        item {
            HisabCard {
                HisabText(s.aboutTitle, style = MaterialTheme.typography.titleMedium, color = extra.textPrimary)
                Spacer(Modifier.height(6.dp))
                HisabText(s.aboutDescription, style = MaterialTheme.typography.bodySmall, color = extra.textSecondary)
                Spacer(Modifier.height(10.dp))
                HisabText(
                    text = "${s.creatorBy} · ${s.studioName}",
                    style = MaterialTheme.typography.labelLarge,
                    color = extra.primary,
                )
                Spacer(Modifier.height(6.dp))
                HisabText(s.rewardsNote, style = MaterialTheme.typography.labelSmall, color = extra.textSecondary)
                Spacer(Modifier.height(4.dp))
                HisabText(s.localOnlyNotice, style = MaterialTheme.typography.labelSmall, color = extra.textSecondary)
            }
        }

        // Danger Zone — Delete Data
        item {
            HisabDestructiveButton(
                text = s.deleteAccount,
                icon = Icons.Outlined.DeleteForever,
                onClick = { showDeleteConfirm = true },
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }

    if (showPinDialog) {
        var pin by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showPinDialog = false },
            containerColor = extra.surface,
            title = { HisabText(s.setPin, style = MaterialTheme.typography.titleLarge) },
            text = {
                OutlinedTextField(
                    value = pin,
                    onValueChange = { if (it.length <= 4) pin = it.filter { ch -> ch.isDigit() } },
                    label = { Text(s.appLockPin) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    if (pin.length == 4) {
                        onSetPin(pin)
                        showPinDialog = false
                    }
                }) { Text(s.save) }
            },
            dismissButton = { TextButton({ showPinDialog = false }) { Text(s.cancel) } },
        )
    }

    if (showAccountDialog) {
        var name by remember { mutableStateOf("") }
        var type by remember { mutableStateOf("BANK") }
        var openBal by remember { mutableStateOf("0") }
        var limitText by remember { mutableStateOf("0") }
        AlertDialog(
            onDismissRequest = { showAccountDialog = false },
            containerColor = extra.surface,
            title = { HisabText(s.addAccount, style = MaterialTheme.typography.titleLarge) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(name, { name = it }, label = { Text(s.accountName) }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("CASH", "BKASH", "NAGAD", "ROCKET", "BANK", "SAVINGS", "CREDIT_CARD").forEach { t ->
                            FilterChip(
                                selected = type == t,
                                onClick = { type = t },
                                label = { Text(t) },
                                modifier = Modifier.defaultMinSize(minHeight = 48.dp),
                            )
                        }
                    }
                    OutlinedTextField(openBal, { openBal = it }, label = { Text(s.openingBalance) }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    if (type == "CREDIT_CARD") {
                        OutlinedTextField(limitText, { limitText = it }, label = { Text(s.creditLimit) }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    if (name.isBlank()) return@TextButton
                    onSaveAccount(
                        AccountEntity(
                            id = "acc_${UUID.randomUUID().toString().take(8)}",
                            name = name.trim(),
                            accountType = type,
                            currency = state.prefs.defaultCurrency,
                            openingBalanceMinor = MoneyMath.parseToMinorUnits(openBal) ?: 0L,
                            creditLimitMinor = MoneyMath.parseToMinorUnits(limitText) ?: 0L,
                        )
                    )
                    showAccountDialog = false
                }) { Text(s.save) }
            },
            dismissButton = { TextButton({ showAccountDialog = false }) { Text(s.cancel) } },
        )
    }

    if (showCsvDialog) {
        var csvText by remember { mutableStateOf("") }
        val existingSigs = remember(state.transactions) {
            state.transactions.map { "|${it.txType}|${it.amountMinor}|${it.description}" }.toSet()
        }
        val parsed = remember(csvText) { CsvImportExport.parseCsvRows(csvText, existingSigs, state.prefs.defaultCurrency) }
        AlertDialog(
            onDismissRequest = { showCsvDialog = false },
            containerColor = extra.surface,
            title = { HisabText(s.csvImportCenter, style = MaterialTheme.typography.titleLarge) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = csvText,
                        onValueChange = { csvText = it },
                        label = { Text("Paste CSV rows") },
                        placeholder = { Text("Date,Type,Amount,Currency,Category,Description,Merchant") },
                        minLines = 4,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    HisabText(
                        text = "${s.importPreview}: ${parsed.size} rows (${parsed.count { it.isDuplicate }} ${s.duplicatesSkipped})",
                        style = MaterialTheme.typography.labelMedium,
                        color = extra.textSecondary,
                    )
                }
            },
            confirmButton = {
                TextButton(
                    enabled = parsed.isNotEmpty(),
                    onClick = {
                        val accId = state.accounts.firstOrNull()?.id ?: return@TextButton
                        onImportCsv(parsed, accId)
                        showCsvDialog = false
                    },
                ) { Text(s.importConfirm) }
            },
            dismissButton = { TextButton({ showCsvDialog = false }) { Text(s.cancel) } },
        )
    }

    if (showDeleteConfirm) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            containerColor = extra.surface,
            title = { HisabText(s.deleteAccount, style = MaterialTheme.typography.titleLarge) },
            text = { HisabText(s.deleteAccountConfirm, style = MaterialTheme.typography.bodyMedium) },
            confirmButton = {
                TextButton(onClick = {
                    showDeleteConfirm = false
                    scope.launch {
                        onDeleteAllData()
                        HisabAuthManager.signOut(credentialManager)
                        onSignOutComplete()
                    }
                }) { Text(s.confirm, color = extra.expense) }
            },
            dismissButton = { TextButton({ showDeleteConfirm = false }) { Text(s.cancel) } },
        )
    }
}
