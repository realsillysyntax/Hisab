package com.example.ui.security

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Backspace
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.i18n.HisabStrings
import com.example.ui.components.HisabText
import com.example.ui.theme.LocalHisabExtraColors

@Composable
fun PinLockScreen(
    strings: HisabStrings,
    onUnlockAttempt: (String) -> Boolean,
) {
    val extra = LocalHisabExtraColors.current
    var entered by remember { mutableStateOf("") }
    var showError by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(extra.background)
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Surface(
            modifier = Modifier.size(64.dp),
            shape = CircleShape,
            color = extra.primarySoft,
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(Icons.Outlined.Lock, contentDescription = null, tint = extra.primary, modifier = Modifier.size(28.dp))
            }
        }
        Spacer(Modifier.height(16.dp))
        HisabText(strings.appTitle, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold, color = extra.textPrimary)
        Spacer(Modifier.height(6.dp))
        HisabText(strings.enterPin, style = MaterialTheme.typography.bodyMedium, color = extra.textSecondary)
        Spacer(Modifier.height(22.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            repeat(4) { i ->
                val filled = i < entered.length
                Box(
                    modifier = Modifier
                        .size(14.dp)
                        .clip(CircleShape)
                        .background(if (filled) extra.primary else extra.border)
                )
            }
        }

        if (showError) {
            Spacer(Modifier.height(12.dp))
            HisabText(strings.wrongPin, color = extra.expense, style = MaterialTheme.typography.bodySmall)
        }

        Spacer(Modifier.height(28.dp))

        val rows = listOf(
            listOf("1", "2", "3"),
            listOf("4", "5", "6"),
            listOf("7", "8", "9"),
        )
        rows.forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(20.dp)) {
                row.forEach { digit ->
                    PinKey(label = digit) {
                        if (entered.length < 4) {
                            showError = false
                            entered += digit
                            if (entered.length == 4) {
                                if (!onUnlockAttempt(entered)) {
                                    showError = true
                                    entered = ""
                                }
                            }
                        }
                    }
                }
            }
            Spacer(Modifier.height(12.dp))
        }
        Row(horizontalArrangement = Arrangement.spacedBy(20.dp), verticalAlignment = Alignment.CenterVertically) {
            Spacer(Modifier.size(68.dp))
            PinKey(label = "0") {
                if (entered.length < 4) {
                    showError = false
                    entered += "0"
                    if (entered.length == 4) {
                        if (!onUnlockAttempt(entered)) {
                            showError = true
                            entered = ""
                        }
                    }
                }
            }
            IconButton(
                onClick = { if (entered.isNotEmpty()) entered = entered.dropLast(1) },
                modifier = Modifier.size(68.dp),
            ) {
                Icon(Icons.AutoMirrored.Outlined.Backspace, contentDescription = strings.delete, tint = extra.textSecondary)
            }
        }
    }
}

@Composable
private fun PinKey(label: String, onClick: () -> Unit) {
    val extra = LocalHisabExtraColors.current
    Surface(
        onClick = onClick,
        shape = CircleShape,
        color = extra.surface,
        border = BorderStroke(1.dp, extra.border),
        modifier = Modifier
            .size(68.dp)
            .testTag("pin_key_$label"),
    ) {
        Box(contentAlignment = Alignment.Center) {
            HisabText(
                text = label,
                style = MaterialTheme.typography.headlineSmall.copy(fontFeatureSettings = "tnum"),
                color = extra.textPrimary,
            )
        }
    }
}
