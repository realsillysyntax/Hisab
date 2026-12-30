package com.zakiahasan.hisab.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Clear
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.window.DialogProperties
import com.zakiahasan.hisab.core.AccountFormController
import com.zakiahasan.hisab.core.CsvImportExport
import com.zakiahasan.hisab.core.CsvParsedRow
import com.zakiahasan.hisab.core.HisabAccountType
import com.zakiahasan.hisab.core.MoneyMath
import com.zakiahasan.hisab.data.local.AccountEntity
import com.zakiahasan.hisab.i18n.HisabStrings
import com.zakiahasan.hisab.ui.HisabUiState
import com.zakiahasan.hisab.ui.components.HisabAccountBadge
import com.zakiahasan.hisab.ui.components.HisabText
import com.zakiahasan.hisab.ui.components.HoldToConfirmButton
import com.zakiahasan.hisab.ui.theme.LocalHisabExtraColors

@Composable
internal fun SetPinDialog(
    strings: HisabStrings,
    hasExistingPin: Boolean,
    onDismiss: () -> Unit,
    onConfirmPin: (String) -> Unit,
) {
    val extra = LocalHisabExtraColors.current
    var pin by remember { mutableStateOf("") }
    var showValidationError by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
        modifier = Modifier.fillMaxWidth(0.92f).widthIn(max = 460.dp),
        containerColor = extra.elevated,
        title = {
            HisabText(
                text = if (hasExistingPin) strings.changePin else strings.setPin,
                style = MaterialTheme.typography.titleLarge,
            )
        },
        text = {
            OutlinedTextField(
                value = pin,
                onValueChange = { raw ->
                    pin = raw.filter { it.isDigit() }.take(4)
                    if (showValidationError && pin.length == 4) showValidationError = false
                },
                label = { HisabText(strings.appLockPin, style = MaterialTheme.typography.bodySmall) },
                singleLine = true,
                isError = showValidationError,
                supportingText = if (showValidationError) {
                    { HisabText(strings.pinFourDigitsError, style = MaterialTheme.typography.labelSmall, color = extra.expense) }
                } else null,
                visualTransformation = PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.NumberPassword,
                    imeAction = ImeAction.Done,
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("settings_pin_input"),
            )
        },
        confirmButton = {
            TextButton(
                modifier = Modifier.testTag("settings_pin_save_button"),
                onClick = {
                    if (pin.length == 4) {
                        onConfirmPin(pin)
                        onDismiss()
                    } else {
                        showValidationError = true
                    }
                },
            ) {
                HisabText(strings.save, style = MaterialTheme.typography.labelLarge, color = extra.primary)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                HisabText(strings.cancel, style = MaterialTheme.typography.labelLarge, color = extra.textSecondary)
            }
        },
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun AddAccountDialog(
    strings: HisabStrings,
    defaultCurrency: String,
    existingAccounts: List<AccountEntity> = emptyList(),
    useBanglaDigits: Boolean = false,
    initialType: HisabAccountType = HisabAccountType.BANK,
    onDismiss: () -> Unit,
    onSaveAccount: (AccountEntity) -> Unit,
) {
    val extra = LocalHisabExtraColors.current
    var form by remember {
        mutableStateOf(
            AccountFormController.initialState(
                initialType = initialType,
                existingAccounts = existingAccounts,
                strings = strings,
                useBanglaDigits = useBanglaDigits,
            ),
        )
    }

    LaunchedEffect(strings, useBanglaDigits, existingAccounts) {
        form = AccountFormController.syncLanguageIfAutoGenerated(
            state = form,
            existingAccounts = existingAccounts,
            strings = strings,
            useBanglaDigits = useBanglaDigits,
        )
    }

    val errorMessage = AccountFormController.errorMessage(form.nameError, strings)

    AlertDialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
        modifier = Modifier.fillMaxWidth(0.92f).widthIn(max = 460.dp),
        containerColor = extra.elevated,
        title = { HisabText(strings.addAccount, style = MaterialTheme.typography.titleLarge) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                HisabText(
                    text = strings.accountTypeLabel,
                    style = MaterialTheme.typography.labelLarge,
                    color = extra.textSecondary,
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    HisabAccountType.allSelectable.forEach { t ->
                        val isSelected = form.selectedType == t
                        val label = AccountFormController.displayNameFor(t, strings)
                        FilterChip(
                            selected = isSelected,
                            onClick = {
                                form = AccountFormController.onSelectType(
                                    state = form,
                                    newType = t,
                                    existingAccounts = existingAccounts,
                                    strings = strings,
                                    useBanglaDigits = useBanglaDigits,
                                )
                            },
                            leadingIcon = {
                                HisabAccountBadge(
                                    accountType = t.key,
                                    size = 20.dp,
                                    contentDescription = null,
                                )
                            },
                            label = {
                                HisabText(
                                    text = label,
                                    style = MaterialTheme.typography.labelMedium,
                                )
                            },
                            modifier = Modifier
                                .defaultMinSize(minHeight = 48.dp)
                                .testTag("account_type_chip_${t.key}"),
                        )
                    }
                }
                OutlinedTextField(
                    value = form.name,
                    onValueChange = { form = AccountFormController.onNameChanged(form, it) },
                    label = { HisabText(strings.accountName, style = MaterialTheme.typography.bodySmall) },
                    placeholder = if (!form.selectedType.isPreset) {
                        { HisabText(strings.customAccountPlaceholder, style = MaterialTheme.typography.bodySmall) }
                    } else null,
                    singleLine = true,
                    isError = errorMessage != null,
                    trailingIcon = if (form.name.isNotEmpty()) {
                        {
                            IconButton(
                                onClick = { form = AccountFormController.onNameChanged(form, "") },
                                modifier = Modifier.testTag("add_account_clear_name_button"),
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Clear,
                                    contentDescription = strings.clearField,
                                    tint = extra.textSecondary,
                                )
                            }
                        }
                    } else null,
                    supportingText = when {
                        errorMessage != null -> {
                            { HisabText(errorMessage, style = MaterialTheme.typography.labelSmall, color = extra.expense) }
                        }
                        !form.hasUserEditedName && form.selectedType.isPreset && form.name.isNotBlank() -> {
                            { HisabText(strings.autoNamedAccountHint, style = MaterialTheme.typography.labelSmall, color = extra.textSecondary) }
                        }
                        else -> null
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("add_account_name_input"),
                )
                OutlinedTextField(
                    value = form.openingBalanceText,
                    onValueChange = { form = AccountFormController.onOpeningBalanceChanged(form, it) },
                    label = { HisabText(strings.openingBalance, style = MaterialTheme.typography.bodySmall) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.fillMaxWidth(),
                )
                if (form.selectedType == HisabAccountType.CREDIT_CARD) {
                    OutlinedTextField(
                        value = form.creditLimitText,
                        onValueChange = { form = AccountFormController.onCreditLimitChanged(form, it) },
                        label = { HisabText(strings.creditLimit, style = MaterialTheme.typography.bodySmall) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("add_account_credit_limit_input"),
                    )
                }
            }
        },
        confirmButton = {
            TextButton(
                modifier = Modifier.testTag("save_account_button"),
                onClick = {
                    val (validatedState, entity) = AccountFormController.validateAndBuildAccount(
                        state = form,
                        existingAccounts = existingAccounts,
                        defaultCurrency = defaultCurrency,
                    )
                    if (entity == null) {
                        form = validatedState
                        return@TextButton
                    }
                    onSaveAccount(entity)
                    onDismiss()
                },
            ) {
                HisabText(strings.save, style = MaterialTheme.typography.labelLarge, color = extra.primary)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                HisabText(strings.cancel, style = MaterialTheme.typography.labelLarge, color = extra.textSecondary)
            }
        },
    )
}

@Composable
internal fun CsvImportDialog(
    state: HisabUiState,
    onDismiss: () -> Unit,
    onImportCsv: (List<CsvParsedRow>, String) -> Unit,
) {
    val s = state.strings
    val extra = LocalHisabExtraColors.current
    var csvText by remember { mutableStateOf("") }
    val existingSigs = remember(state.transactions) {
        state.transactions.map { "|${it.txType}|${it.amountMinor}|${it.description}" }.toSet()
    }
    val parsed = remember(csvText) {
        CsvImportExport.parseCsvRows(csvText, existingSigs, state.prefs.defaultCurrency)
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
        modifier = Modifier.fillMaxWidth(0.92f).widthIn(max = 460.dp),
        containerColor = extra.elevated,
        title = { HisabText(s.csvImportCenter, style = MaterialTheme.typography.titleLarge) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = csvText,
                    onValueChange = { csvText = it },
                    label = { HisabText(s.pasteCsvRows, style = MaterialTheme.typography.bodySmall) },
                    placeholder = { HisabText(s.csvFormatPlaceholder, style = MaterialTheme.typography.bodySmall) },
                    minLines = 4,
                    modifier = Modifier.fillMaxWidth(),
                )
                HisabText(
                    text = "${s.importPreview}: ${parsed.size} (${parsed.count { it.isDuplicate }} ${s.duplicatesSkipped})",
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
                    onDismiss()
                },
            ) {
                HisabText(s.importConfirm, style = MaterialTheme.typography.labelLarge, color = extra.primary)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                HisabText(s.cancel, style = MaterialTheme.typography.labelLarge, color = extra.textSecondary)
            }
        },
    )
}

@Composable
internal fun DeleteDataConfirmDialog(
    strings: HisabStrings,
    onDismiss: () -> Unit,
    onConfirmDelete: () -> Unit,
) {
    val extra = LocalHisabExtraColors.current
    AlertDialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
        modifier = Modifier.fillMaxWidth(0.92f).widthIn(max = 460.dp),
        containerColor = extra.elevated,
        title = { HisabText(strings.deleteAccount, style = MaterialTheme.typography.titleLarge) },
        text = {
            Column {
                HisabText(strings.deleteAccountConfirm, style = MaterialTheme.typography.bodyMedium)
                Spacer(Modifier.height(10.dp))
                HisabText(
                    text = strings.holdToConfirmHint,
                    style = MaterialTheme.typography.labelSmall,
                    color = extra.textSecondary,
                )
                Spacer(Modifier.height(14.dp))
                HoldToConfirmButton(
                    text = strings.holdToDelete,
                    onConfirmed = onConfirmDelete,
                    testTag = "delete_all_hold_confirm_button",
                )
            }
        },
        confirmButton = {},
        dismissButton = {
            TextButton(onClick = onDismiss) {
                HisabText(strings.cancel, style = MaterialTheme.typography.labelLarge, color = extra.textSecondary)
            }
        },
    )
}
