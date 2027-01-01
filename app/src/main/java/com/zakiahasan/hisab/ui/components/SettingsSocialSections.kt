package com.zakiahasan.hisab.ui.components

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Block
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.CloudSync
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.GroupAdd
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.NotificationsActive
import androidx.compose.material.icons.outlined.NotificationsOff
import androidx.compose.material.icons.outlined.PersonSearch
import androidx.compose.material.icons.outlined.PhotoCamera
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Security
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.foundation.layout.widthIn
import androidx.compose.ui.window.DialogProperties
import com.zakiahasan.hisab.notifications.HisabNotificationChannels
import com.zakiahasan.hisab.notifications.NotificationConstants
import java.util.Locale
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import coil.compose.AsyncImage
import com.zakiahasan.hisab.core.ExperienceProfile
import com.zakiahasan.hisab.core.ExperienceProfileCatalog
import com.zakiahasan.hisab.core.FinancialPeriodEngine
import com.zakiahasan.hisab.core.MoneyMath
import com.zakiahasan.hisab.data.local.AccountEntity
import com.zakiahasan.hisab.data.remote.FriendRequestDoc
import com.zakiahasan.hisab.data.remote.HisabAuthManager
import com.zakiahasan.hisab.data.remote.MonitoringGrantDoc
import com.zakiahasan.hisab.data.remote.MonitoringRequestDoc
import com.zakiahasan.hisab.data.remote.MonitoringScope
import com.zakiahasan.hisab.data.remote.PublicProfileDoc
import com.zakiahasan.hisab.data.remote.SharedScopeSnapshot
import com.zakiahasan.hisab.ui.HisabUiState
import com.zakiahasan.hisab.ui.theme.HisabMotion
import com.zakiahasan.hisab.ui.theme.LocalHisabExtraColors
import com.zakiahasan.hisab.ui.theme.LocalReducedMotion
import com.google.firebase.auth.FirebaseUser
import kotlinx.coroutines.launch

@Composable
fun ProfileAndHisabIdCard(
    state: HisabUiState,
    onUpdateDisplayName: (String) -> Unit,
    onPickProfilePhotoUri: (Uri) -> Unit,
    onRemoveProfilePhoto: () -> Unit,
    onClaimHisabId: () -> Unit,
    onGoogleSignedIn: (FirebaseUser) -> Unit,
    onSignOutComplete: () -> Unit,
    onSyncNow: () -> Unit,
    onSelectPreviewProfile: (ExperienceProfile) -> Unit,
) {
    val s = state.strings
    val extra = LocalHisabExtraColors.current
    val reduced = LocalReducedMotion.current
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember { CredentialManager.create(context) }
    @Suppress("DEPRECATION")
    val clipboard = LocalClipboardManager.current

    var isSigningIn by remember { mutableStateOf(false) }
    var authError by rememberSaveable { mutableStateOf<String?>(null) }
    var copiedBanner by remember { mutableStateOf(false) }
    var editingName by remember { mutableStateOf(false) }
    var nameDraft by remember(state.effectiveDisplayName) { mutableStateOf(state.effectiveDisplayName) }

    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
    ) { uri ->
        if (uri != null) {
            onPickProfilePhotoUri(uri)
        }
    }

    PremiumCard(
        modifier = Modifier.testTag("settings_section_profile"),
    ) {
        HisabText(
            text = s.settingsProfileSection,
            style = MaterialTheme.typography.titleMedium,
            color = extra.textPrimary,
            fontWeight = FontWeight.SemiBold,
        )
        Spacer(Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            HisabAvatar(
                displayName = state.effectiveDisplayName,
                customPhotoDataUri = state.prefs.customAvatarDataUri.takeIf { it.isNotBlank() },
                googlePhotoUrl = state.effectiveGooglePhotoUrl,
                size = 64.dp,
            )
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                HisabText(
                    text = state.effectiveDisplayName,
                    style = MaterialTheme.typography.titleMedium,
                    color = extra.textPrimary,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                val hisabIdText = state.socialState.myHisabId.ifBlank { state.prefs.hisabId }
                if (hisabIdText.isNotBlank()) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = extra.primarySoft,
                            modifier = Modifier.testTag("profile_hisab_id_badge"),
                        ) {
                            HisabText(
                                text = "${s.hisabIdLabel}: $hisabIdText",
                                style = MaterialTheme.typography.labelMedium,
                                color = extra.primary,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            )
                        }
                        Surface(
                            onClick = {
                                clipboard.setText(AnnotatedString(hisabIdText))
                                copiedBanner = true
                            },
                            shape = RoundedCornerShape(8.dp),
                            color = extra.subtleSurface,
                            modifier = Modifier
                                .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                                .testTag("copy_hisab_id_button"),
                        ) {
                            Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 8.dp)) {
                                Icon(Icons.Outlined.ContentCopy, contentDescription = s.copyHisabIdLabel, tint = extra.primary, modifier = Modifier.size(16.dp))
                            }
                        }
                    }
                    if (copiedBanner) {
                        HisabText(s.hisabIdCopiedMsg, style = MaterialTheme.typography.labelSmall, color = extra.income)
                    }
                } else if (state.currentUser != null) {
                    HisabText(
                        text = s.loading,
                        style = MaterialTheme.typography.labelSmall,
                        color = extra.textSecondary,
                    )
                }
            }
        }

        Spacer(Modifier.height(10.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            HisabSecondaryButton(
                text = s.changePhotoLabel,
                icon = Icons.Outlined.PhotoCamera,
                onClick = {
                    runCatching {
                        photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                    }.onFailure { err ->
                        android.util.Log.w("SettingsSocial", "Photo picker unavailable", err)
                    }
                },
                modifier = Modifier
                    .weight(1f)
                    .testTag("settings_change_photo_button"),
            )
            if (state.prefs.customAvatarDataUri.isNotBlank()) {
                HisabTertiaryButton(
                    text = s.removePhotoLabel,
                    icon = Icons.Outlined.DeleteOutline,
                    onClick = onRemoveProfilePhoto,
                    color = extra.expense,
                    modifier = Modifier.testTag("settings_remove_photo_button"),
                )
            }
            HisabTertiaryButton(
                text = s.edit,
                onClick = { editingName = !editingName },
                modifier = Modifier.testTag("settings_edit_name_toggle"),
            )
        }

        AnimatedVisibility(visible = editingName) {
            Column(modifier = Modifier.padding(top = 8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = nameDraft,
                    onValueChange = { nameDraft = it },
                    label = { HisabText(s.displayNameLabel) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    HisabSecondaryButton(
                        text = s.cancel,
                        onClick = { editingName = false },
                        modifier = Modifier.weight(1f),
                    )
                    HisabPrimaryButton(
                        text = s.save,
                        onClick = {
                            if (nameDraft.isNotBlank()) {
                                onUpdateDisplayName(nameDraft)
                            }
                            editingName = false
                        },
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }

        if (state.currentUser != null && state.socialState.myHisabId.isBlank() && state.prefs.hisabId.isBlank()) {
            Spacer(Modifier.height(8.dp))
            HisabSecondaryButton(
                text = s.claimHisabIdAction,
                onClick = onClaimHisabId,
                modifier = Modifier.fillMaxWidth(),
            )
        }

        Spacer(Modifier.height(12.dp))
        HorizontalDivider(color = extra.border.copy(alpha = 0.55f))
        Spacer(Modifier.height(12.dp))

        // Account & Cloud Sync status
        val user = state.currentUser
        if (user != null) {
            HisabText(s.signedInAs, style = MaterialTheme.typography.labelSmall, color = extra.textSecondary)
            user.email?.let { HisabText(it, style = MaterialTheme.typography.bodySmall, color = extra.textSecondary) }
            AnimatedVisibility(
                visible = state.syncError != null,
                enter = HisabMotion.expandableEnter(reduced),
                exit = HisabMotion.expandableExit(reduced),
            ) {
                HisabText(
                    text = "${s.syncErrorTitle}: ${state.syncError ?: s.syncErrorBody}",
                    style = MaterialTheme.typography.bodySmall,
                    color = extra.expense,
                    modifier = Modifier.padding(top = 6.dp),
                )
            }
            Spacer(Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                HisabProgressButton(
                    text = if (state.syncError != null) s.retry else s.syncNow,
                    state = when {
                        state.isSyncing -> HisabButtonState.LOADING
                        state.syncError != null -> HisabButtonState.ERROR
                        else -> HisabButtonState.IDLE
                    },
                    icon = Icons.Outlined.CloudSync,
                    loadingText = s.loading,
                    errorText = s.retry,
                    onClick = onSyncNow,
                    modifier = Modifier.weight(1f),
                    testTag = "settings_sync_button",
                )
                HisabSecondaryButton(
                    text = s.signOut,
                    onClick = {
                        isSigningIn = false
                        authError = null
                        scope.launch {
                            HisabAuthManager.signOut(credentialManager)
                            onSignOutComplete()
                        }
                    },
                    modifier = Modifier.weight(1f),
                )
            }
        } else {
            if (authError != null) {
                HisabText(authError.orEmpty(), color = extra.expense, style = MaterialTheme.typography.bodySmall)
                Spacer(Modifier.height(8.dp))
            }
            HisabPrimaryButton(
                text = s.continueWithGoogle,
                loading = isSigningIn,
                onClick = {
                    if (isSigningIn) return@HisabPrimaryButton
                    isSigningIn = true
                    authError = null
                    HisabAuthManager.launchGoogleSignIn(
                        context = context,
                        credentialManager = credentialManager,
                        scope = scope,
                        onAuthSuccess = { u -> isSigningIn = false; onGoogleSignedIn(u) },
                        onAuthError = { err -> isSigningIn = false; authError = err },
                        onAuthCancelled = { msg ->
                            isSigningIn = false
                            authError = msg
                        },
                    )
                },
                modifier = Modifier.fillMaxWidth(),
            )
        }

        // Experience Profile Switcher right inside Profile section
        Spacer(Modifier.height(14.dp))
        HorizontalDivider(color = extra.border.copy(alpha = 0.55f))
        Spacer(Modifier.height(12.dp))
        val activeCfg = state.profileConfig
        val activeAccent = Color(activeCfg.accentHex)
        val previewPainter = if (LocalInspectionMode.current) painterResource(activeCfg.illustrationRes) else null
        Column(modifier = Modifier.testTag("settings_experience_profile_card")) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    HisabText(
                        text = s.profileSettingsSectionTitle,
                        style = MaterialTheme.typography.titleSmall,
                        color = extra.textPrimary,
                        fontWeight = FontWeight.SemiBold,
                    )
                    HisabText(
                        text = "${s.profileCurrentLabel}: ${activeCfg.title(s)}",
                        style = MaterialTheme.typography.labelSmall,
                        color = activeAccent,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
                Surface(shape = RoundedCornerShape(10.dp), color = activeAccent.copy(alpha = 0.14f)) {
                    HisabText(
                        text = activeCfg.badgeLabel(s),
                        style = MaterialTheme.typography.labelSmall,
                        color = activeAccent,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                    )
                }
            }
            Spacer(Modifier.height(10.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(extra.subtleSurface)
                    .border(1.dp, activeAccent.copy(alpha = 0.4f), RoundedCornerShape(12.dp))
                    .padding(8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Box(
                    modifier = Modifier
                        .width(68.dp)
                        .aspectRatio(4f / 3f)
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color(0xFF0B1526)),
                ) {
                    AsyncImage(
                        model = activeCfg.illustrationRes,
                        contentDescription = activeCfg.title(s),
                        placeholder = previewPainter,
                        error = previewPainter,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize(),
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    HisabText(activeCfg.title(s), style = MaterialTheme.typography.titleSmall, color = extra.textPrimary, fontWeight = FontWeight.Bold)
                    HisabText(activeCfg.shortDescription(s), style = MaterialTheme.typography.bodySmall, color = extra.textSecondary, maxLines = 2, overflow = TextOverflow.Ellipsis)
                }
            }
            Spacer(Modifier.height(10.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ExperienceProfileCatalog.all.forEach { cfg ->
                    ProfileThumbnailCard(
                        config = cfg,
                        strings = s,
                        active = cfg.profile == state.prefs.experienceProfile,
                        onClick = { onSelectPreviewProfile(cfg.profile) },
                        modifier = Modifier.weight(1f),
                    )
                }
            }
            Spacer(Modifier.height(10.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                HisabSecondaryButton(
                    text = s.profilePreviewAction,
                    icon = Icons.Outlined.Visibility,
                    onClick = { onSelectPreviewProfile(state.prefs.experienceProfile) },
                    modifier = Modifier.weight(1f).testTag("settings_preview_experience_button"),
                )
                HisabPrimaryButton(
                    text = s.profileChangeAction,
                    onClick = {
                        val next = when (state.prefs.experienceProfile) {
                            ExperienceProfile.STUDENT -> ExperienceProfile.PERSONAL
                            ExperienceProfile.PERSONAL -> ExperienceProfile.PROFESSIONAL
                            ExperienceProfile.PROFESSIONAL -> ExperienceProfile.STUDENT
                        }
                        onSelectPreviewProfile(next)
                    },
                    modifier = Modifier.weight(1.3f).testTag("settings_change_experience_button"),
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun FriendsAndPermissionsCard(
    state: HisabUiState,
    expanded: Boolean,
    onToggleExpanded: () -> Unit,
    onRefreshSocial: () -> Unit,
    onLookupByHisabId: (String) -> Unit,
    onSendFriendRequest: (PublicProfileDoc) -> Unit,
    onRespondFriendRequest: (FriendRequestDoc, Boolean) -> Unit,
    onCancelFriendRequest: (String) -> Unit,
    onUnfriend: (String) -> Unit,
    onBlockUser: (String) -> Unit,
    onUnblockUser: (String) -> Unit,
    onToggleMonitoringEnabled: (Boolean) -> Unit,
    onSendMonitoringRequest: (PublicProfileDoc, List<String>) -> Unit,
    onApproveMonitoringRequest: (MonitoringRequestDoc, List<String>) -> Unit,
    onRejectMonitoringRequest: (MonitoringRequestDoc) -> Unit,
    onRevokeGrant: (MonitoringGrantDoc) -> Unit,
    onOpenSharedView: (MonitoringGrantDoc) -> Unit,
    onCloseSharedView: () -> Unit,
) {
    val s = state.strings
    val extra = LocalHisabExtraColors.current
    val social = state.socialState
    val myUid = state.currentUser?.uid ?: ""

    var searchQuery by remember { mutableStateOf("") }
    var monitorTargetPeer by remember { mutableStateOf<PublicProfileDoc?>(null) }
    var selectedScopes by remember { mutableStateOf(setOf(MonitoringScope.SHARED_GROUPS.key)) }

    fun scopeLabel(key: String): String = when (key) {
        MonitoringScope.SHARED_GROUPS.key -> s.scopeSharedGroups
        MonitoringScope.SHARED_BUDGETS.key -> s.scopeSharedBudgets
        else -> s.scopeSharedSummaries
    }

    PremiumCard(modifier = Modifier.testTag("settings_section_friends")) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .defaultMinSize(minHeight = 48.dp)
                .testTag("settings_friends_header"),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f),
            ) {
                Icon(Icons.Outlined.GroupAdd, contentDescription = null, tint = extra.primary, modifier = Modifier.size(20.dp))
                Spacer(Modifier.width(8.dp))
                HisabText(s.settingsFriendsSection, style = MaterialTheme.typography.titleMedium, color = extra.textPrimary)
            }
            if (state.currentUser != null) {
                HisabIconActionButton(
                    icon = Icons.Outlined.Refresh,
                    contentDescription = s.refreshSocialAction,
                    onClick = onRefreshSocial,
                )
            }
            TextButton(
                onClick = onToggleExpanded,
                modifier = Modifier
                    .defaultMinSize(minHeight = 48.dp)
                    .testTag("friends_expand_toggle"),
            ) {
                HisabText(if (expanded) s.close else s.moreOptions, style = MaterialTheme.typography.labelMedium, color = extra.primary)
            }
        }

        AnimatedVisibility(visible = expanded) {
            Column(modifier = Modifier.padding(top = 8.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                // Monitoring Master Toggle (Strictly OFF by default)
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = extra.subtleSurface,
                    border = BorderStroke(1.dp, extra.border.copy(alpha = 0.7f)),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth().defaultMinSize(minHeight = 48.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                                Icon(Icons.Outlined.Shield, contentDescription = null, tint = extra.primary, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(8.dp))
                                Column {
                                    HisabText(s.monitoringToggleLabel, style = MaterialTheme.typography.bodyMedium, color = extra.textPrimary, fontWeight = FontWeight.SemiBold)
                                    HisabText(s.monitoringToggleDesc, style = MaterialTheme.typography.bodySmall, color = extra.textSecondary)
                                }
                            }
                            HisabToggleSwitch(
                                checked = state.prefs.monitoringEnabled,
                                onCheckedChange = onToggleMonitoringEnabled,
                                modifier = Modifier.testTag("monitoring_master_switch"),
                            )
                        }
                        HisabText(s.monitoringNeverPrivateNote, style = MaterialTheme.typography.labelSmall, color = extra.income)
                    }
                }

                if (state.currentUser == null) {
                    HisabText(s.hisabIdSignInNote, style = MaterialTheme.typography.bodySmall, color = extra.textSecondary)
                } else {
                    // Exact Hisab ID Lookup
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        OutlinedTextField(
                            value = searchQuery,
                            onValueChange = { searchQuery = it.uppercase() },
                            placeholder = { HisabText(s.searchHisabIdHint, style = MaterialTheme.typography.bodySmall) },
                            singleLine = true,
                            leadingIcon = { Icon(Icons.Outlined.PersonSearch, contentDescription = null) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("friends_search_input"),
                        )
                        HisabPrimaryButton(
                            text = s.findUserAction,
                            onClick = { onLookupByHisabId(searchQuery) },
                            modifier = Modifier.testTag("friends_search_button"),
                        )
                    }

                    state.lookedUpPeer?.let { peer ->
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = extra.primarySoft,
                            border = BorderStroke(1.dp, extra.primary.copy(alpha = 0.4f)),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Row(
                                modifier = Modifier.padding(10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                    HisabAvatar(displayName = peer.displayName, customPhotoDataUri = peer.photoDataUri, size = 40.dp)
                                    Spacer(Modifier.width(10.dp))
                                    Column {
                                        HisabText(peer.displayName, style = MaterialTheme.typography.titleSmall, color = extra.textPrimary)
                                        HisabText(peer.hisabId, style = MaterialTheme.typography.labelSmall, color = extra.primary)
                                    }
                                }
                                HisabPrimaryButton(
                                    text = s.sendFriendRequestLabel,
                                    onClick = { onSendFriendRequest(peer) },
                                    modifier = Modifier.testTag("send_friend_request_button"),
                                )
                            }
                        }
                    }
                    if (state.lookupNotFound) {
                        HisabText(s.noUserFoundById, style = MaterialTheme.typography.bodySmall, color = extra.expense)
                    }

                    // Incoming friend requests
                    if (social.incomingFriendRequests.isNotEmpty()) {
                        HisabText(s.incomingRequestsTitle, style = MaterialTheme.typography.titleSmall, color = extra.textPrimary)
                        social.incomingFriendRequests.forEach { req ->
                            Surface(shape = RoundedCornerShape(10.dp), color = extra.subtleSurface, modifier = Modifier.fillMaxWidth()) {
                                Row(
                                    modifier = Modifier.padding(10.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        HisabText(req.fromName, style = MaterialTheme.typography.bodyMedium, color = extra.textPrimary)
                                        HisabText(req.fromHisabId, style = MaterialTheme.typography.labelSmall, color = extra.textSecondary)
                                    }
                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        HisabPrimaryButton(text = s.acceptLabel, onClick = { onRespondFriendRequest(req, true) })
                                        HisabSecondaryButton(text = s.rejectLabel, onClick = { onRespondFriendRequest(req, false) })
                                    }
                                }
                            }
                        }
                    }

                    if (social.outgoingFriendRequests.isNotEmpty()) {
                        HisabText(s.outgoingRequestsTitle, style = MaterialTheme.typography.titleSmall, color = extra.textPrimary)
                        social.outgoingFriendRequests.forEach { req ->
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                HisabText("${req.toName} (${req.toHisabId})", style = MaterialTheme.typography.bodySmall, color = extra.textSecondary, modifier = Modifier.weight(1f))
                                TextButton(onClick = { onCancelFriendRequest(req.id) }, modifier = Modifier.defaultMinSize(minHeight = 48.dp)) {
                                    HisabText(s.cancel, color = extra.expense)
                                }
                            }
                        }
                    }

                    // Friends list
                    HisabText(s.friendsListTitle, style = MaterialTheme.typography.titleSmall, color = extra.textPrimary)
                    if (social.friends.isEmpty()) {
                        HisabText(s.noFriendsYet, style = MaterialTheme.typography.bodySmall, color = extra.textSecondary)
                    } else {
                        social.friends.forEach { edge ->
                            val peerUid = edge.peerUid(myUid)
                            val peerName = edge.peerName(myUid)
                            val peerId = edge.peerHisabId(myUid)
                            val peerPhoto = edge.peerPhotoDataUri(myUid)
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = extra.subtleSurface,
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        HisabAvatar(displayName = peerName, customPhotoDataUri = peerPhoto.takeIf { it.isNotBlank() }, size = 38.dp)
                                        Spacer(Modifier.width(10.dp))
                                        Column(modifier = Modifier.weight(1f)) {
                                            HisabText(peerName, style = MaterialTheme.typography.bodyMedium, color = extra.textPrimary, fontWeight = FontWeight.SemiBold)
                                            HisabText(peerId, style = MaterialTheme.typography.labelSmall, color = extra.textSecondary)
                                        }
                                    }
                                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                        HisabSecondaryButton(
                                            text = s.requestMonitoringLabel,
                                            onClick = {
                                                monitorTargetPeer = PublicProfileDoc(uid = peerUid, hisabId = peerId, displayName = peerName, monitoringEnabled = true)
                                            },
                                        )
                                        HisabTertiaryButton(text = s.unfriendLabel, onClick = { onUnfriend(peerUid) })
                                        HisabTertiaryButton(text = s.blockUserLabel, icon = Icons.Outlined.Block, color = extra.expense, onClick = { onBlockUser(peerUid) })
                                    }
                                }
                            }
                        }
                    }

                    // Pending monitoring requests (owner to approve)
                    if (social.incomingMonitoringRequests.isNotEmpty()) {
                        HisabText(s.pendingMonitorRequestsTitle, style = MaterialTheme.typography.titleSmall, color = extra.textPrimary)
                        social.incomingMonitoringRequests.forEach { req ->
                            Surface(shape = RoundedCornerShape(12.dp), color = extra.primarySoft, modifier = Modifier.fillMaxWidth()) {
                                Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    HisabText("${req.viewerName} (${req.viewerHisabId})", style = MaterialTheme.typography.titleSmall, color = extra.textPrimary)
                                    HisabText(
                                        req.requestedScopes.joinToString(" · ") { scopeLabel(it) },
                                        style = MaterialTheme.typography.labelSmall,
                                        color = extra.primary,
                                    )
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        HisabPrimaryButton(
                                            text = s.acceptLabel,
                                            icon = Icons.Outlined.Check,
                                            onClick = { onApproveMonitoringRequest(req, req.requestedScopes) },
                                        )
                                        HisabSecondaryButton(
                                            text = s.rejectLabel,
                                            icon = Icons.Outlined.Close,
                                            onClick = { onRejectMonitoringRequest(req) },
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Active Viewers (Instant Revoke)
                    if (social.myGrantsToViewers.isNotEmpty()) {
                        HisabText(s.activeViewersTitle, style = MaterialTheme.typography.titleSmall, color = extra.textPrimary)
                        social.myGrantsToViewers.forEach { grant ->
                            Surface(shape = RoundedCornerShape(10.dp), color = extra.subtleSurface, modifier = Modifier.fillMaxWidth()) {
                                Row(
                                    modifier = Modifier.padding(10.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        HisabText("${grant.viewerName} (${grant.viewerHisabId})", style = MaterialTheme.typography.bodySmall, color = extra.textPrimary, fontWeight = FontWeight.SemiBold)
                                        HisabText(grant.scopes.joinToString(" · ") { scopeLabel(it) }, style = MaterialTheme.typography.labelSmall, color = extra.textSecondary)
                                    }
                                    HisabTertiaryButton(
                                        text = s.revokeAccessLabel,
                                        color = extra.expense,
                                        onClick = { onRevokeGrant(grant) },
                                        modifier = Modifier.testTag("revoke_grant_${grant.viewerUid}"),
                                    )
                                }
                            }
                        }
                    }

                    // Shared With Me
                    if (social.grantsICanView.isNotEmpty()) {
                        HisabText(s.sharedWithMeTitle, style = MaterialTheme.typography.titleSmall, color = extra.textPrimary)
                        social.grantsICanView.forEach { grant ->
                            Surface(shape = RoundedCornerShape(10.dp), color = extra.subtleSurface, modifier = Modifier.fillMaxWidth()) {
                                Row(
                                    modifier = Modifier.padding(10.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        HisabText(grant.ownerName, style = MaterialTheme.typography.bodySmall, color = extra.textPrimary, fontWeight = FontWeight.SemiBold)
                                        HisabText(grant.scopes.joinToString(" · ") { scopeLabel(it) }, style = MaterialTheme.typography.labelSmall, color = extra.textSecondary)
                                    }
                                    HisabSecondaryButton(
                                        text = s.viewSharedSummaryLabel,
                                        icon = Icons.Outlined.Visibility,
                                        onClick = { onOpenSharedView(grant) },
                                    )
                                }
                            }
                        }
                    }

                    // Blocked users
                    if (social.blockedUsers.isNotEmpty()) {
                        HisabText(s.blockedUsersTitle, style = MaterialTheme.typography.titleSmall, color = extra.textPrimary)
                        social.blockedUsers.forEach { blk ->
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                HisabText(blk.blockedUid.take(14), style = MaterialTheme.typography.bodySmall, color = extra.textSecondary)
                                HisabTertiaryButton(text = s.unblockUserLabel, onClick = { onUnblockUser(blk.blockedUid) })
                            }
                        }
                    }

                    // Permission Audit Logs
                    HisabText(s.monitoringAuditLogsTitle, style = MaterialTheme.typography.titleSmall, color = extra.textPrimary)
                    if (social.auditLogs.isEmpty()) {
                        HisabText(s.noAuditLogsYet, style = MaterialTheme.typography.bodySmall, color = extra.textSecondary)
                    } else {
                        social.auditLogs.take(5).forEach { log ->
                            HisabText(
                                text = "${log.action} · ${log.viewerName}: ${log.note}",
                                style = MaterialTheme.typography.labelSmall,
                                color = extra.textSecondary,
                            )
                        }
                    }
                }
            }
        }
    }

    // Monitoring scope selection dialog
    val peerForMonitor = monitorTargetPeer
    if (peerForMonitor != null) {
        AlertDialog(
            onDismissRequest = { monitorTargetPeer = null },
            title = { HisabText(s.monitoringScopesTitle, style = MaterialTheme.typography.titleMedium) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    HisabText(peerForMonitor.displayName, style = MaterialTheme.typography.titleSmall, color = extra.primary)
                    MonitoringScope.entries.forEach { scopeEnum ->
                        val checked = scopeEnum.key in selectedScopes
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Checkbox(
                                checked = checked,
                                onCheckedChange = { isChecked ->
                                    selectedScopes = if (isChecked) selectedScopes + scopeEnum.key else selectedScopes - scopeEnum.key
                                },
                            )
                            HisabText(scopeLabel(scopeEnum.key), style = MaterialTheme.typography.bodySmall)
                        }
                    }
                    HisabText(s.monitoringNeverPrivateNote, style = MaterialTheme.typography.labelSmall, color = extra.income)
                }
            },
            confirmButton = {
                TextButton(
                    enabled = selectedScopes.isNotEmpty(),
                    onClick = {
                        onSendMonitoringRequest(peerForMonitor, selectedScopes.toList())
                        monitorTargetPeer = null
                    },
                ) { HisabText(s.confirm) }
            },
            dismissButton = {
                TextButton(onClick = { monitorTargetPeer = null }) { HisabText(s.cancel) }
            },
        )
    }

    // Read-only Permitted Shared View Dialog
    val sharedSnap = state.activeSharedView
    if (sharedSnap != null) {
        AlertDialog(
            onDismissRequest = onCloseSharedView,
            title = { HisabText("${sharedSnap.ownerName} · ${s.sharedWithMeTitle}", style = MaterialTheme.typography.titleMedium) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    sharedSnap.groupsSummary?.let {
                        HisabText("${s.scopeSharedGroups}: $it", style = MaterialTheme.typography.bodySmall, color = extra.textPrimary)
                    }
                    sharedSnap.budgetsSummary?.let {
                        HisabText("${s.scopeSharedBudgets}: $it", style = MaterialTheme.typography.bodySmall, color = extra.textPrimary)
                    }
                    sharedSnap.periodSummary?.let {
                        HisabText("${s.scopeSharedSummaries}: $it", style = MaterialTheme.typography.bodySmall, color = extra.textPrimary)
                    }
                    HisabText(s.monitoringNeverPrivateNote, style = MaterialTheme.typography.labelSmall, color = extra.income)
                }
            },
            confirmButton = {
                TextButton(onClick = onCloseSharedView) { HisabText(s.close) }
            },
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun BudgetPreferencesAndAccountsCard(
    state: HisabUiState,
    expanded: Boolean,
    onToggleExpanded: () -> Unit,
    onBudgetCycleStartDayChange: (Int) -> Unit,
    onZeroBasedChange: (Boolean) -> Unit,
    onAddAccountClick: () -> Unit,
) {
    val s = state.strings
    val extra = LocalHisabExtraColors.current
    val bnDigits = state.prefs.useBanglaDigits

    PremiumCard(modifier = Modifier.testTag("settings_section_budget_prefs")) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .defaultMinSize(minHeight = 48.dp)
                .testTag("settings_section_accounts"),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                Icon(Icons.Outlined.AccountBalanceWallet, contentDescription = null, tint = extra.primary, modifier = Modifier.size(20.dp))
                Spacer(Modifier.width(8.dp))
                HisabText(s.budgetPreferencesTitle, style = MaterialTheme.typography.titleMedium, color = extra.textPrimary)
            }
            TextButton(onClick = onToggleExpanded, modifier = Modifier.defaultMinSize(minHeight = 48.dp)) {
                HisabText(if (expanded) s.close else s.moreOptions, style = MaterialTheme.typography.labelMedium, color = extra.primary)
            }
        }

        AnimatedVisibility(visible = expanded) {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.padding(top = 8.dp)) {
                // Payday Cycle Start Day (1-28)
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    HisabText(s.budgetCycleStartDayLabel, style = MaterialTheme.typography.titleSmall, color = extra.textPrimary)
                    HisabText(s.budgetCycleStartDayDesc, style = MaterialTheme.typography.bodySmall, color = extra.textSecondary)
                    HisabText(
                        s.formatBudgetCycleDay(state.prefs.budgetCycleStartDay, bnDigits),
                        style = MaterialTheme.typography.labelLarge,
                        color = extra.primary,
                        fontWeight = FontWeight.SemiBold,
                    )
                    val presetDays = listOf(1, 5, 10, 15, 20, 25, 28)
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        presetDays.forEach { d ->
                            val label = if (bnDigits) MoneyMath.toBanglaDigits("$d") else "$d"
                            FilterChip(
                                selected = state.prefs.budgetCycleStartDay == d,
                                onClick = { onBudgetCycleStartDayChange(d) },
                                label = { HisabText(label, style = MaterialTheme.typography.labelMedium) },
                                modifier = Modifier
                                    .defaultMinSize(minHeight = 48.dp)
                                    .testTag("payday_chip_$d"),
                            )
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth().defaultMinSize(minHeight = 48.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    HisabText(s.zeroBasedMode, style = MaterialTheme.typography.bodyMedium, color = extra.textPrimary)
                    HisabToggleSwitch(state.prefs.zeroBasedBudgeting, onZeroBasedChange)
                }

                HorizontalDivider(color = extra.border.copy(alpha = 0.55f))

                // Managed Accounts & Wallets inside Budget Preferences
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        HisabText(s.manageAccounts, style = MaterialTheme.typography.titleSmall, color = extra.textPrimary)
                    }
                    HisabTertiaryButton(
                        text = s.add,
                        icon = Icons.Outlined.Add,
                        onClick = onAddAccountClick,
                        modifier = Modifier.testTag("settings_add_account_button"),
                    )
                }
                if (state.accounts.isEmpty()) {
                    BrandedEmptyState(
                        title = s.noAccountsTitle,
                        body = s.noAccountsBody,
                        kind = EmptyStateKind.NO_ACCOUNTS,
                        showIllustration = false,
                    )
                } else {
                    state.accounts.forEachIndexed { idx, acc ->
                        if (idx > 0) HorizontalDivider(color = extra.border.copy(alpha = 0.4f))
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                HisabAccountBadge(accountType = acc.accountType, size = 34.dp, contentDescription = acc.name)
                                Spacer(Modifier.width(10.dp))
                                Column {
                                    HisabText(acc.name, style = MaterialTheme.typography.bodyMedium, color = extra.textPrimary)
                                    HisabText(s.formatAccountType(acc.accountType), style = MaterialTheme.typography.labelSmall, color = extra.textSecondary)
                                }
                            }
                            MoneyText(
                                text = MoneyMath.formatMoney(
                                    state.accountBalances[acc.id] ?: 0L,
                                    acc.currency,
                                    bnDigits,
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
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun NotificationsPreferencesCard(
    state: HisabUiState,
    expanded: Boolean,
    onToggleExpanded: () -> Unit,
    onSaveNotifications: (bills: Boolean, budgets: Boolean, social: Boolean) -> Unit = { _, _, _ -> },
    onSaveFullNotifications: (
        dailyEnabled: Boolean,
        dailyHour: Int,
        dailyMinute: Int,
        dailyFrequency: String,
        bills: Boolean,
        debts: Boolean,
        goals: Boolean,
        budgets: Boolean,
        monthlySummary: Boolean,
        friendReminders: Boolean,
        social: Boolean,
        quietEnabled: Boolean,
        quietStartHour: Int,
        quietEndHour: Int,
    ) -> Unit = { _, _, _, _, bills, _, _, budgets, _, _, social, _, _, _ ->
        onSaveNotifications(bills, budgets, social)
    },
    hasOsPermission: Boolean? = null,
    onRequestEnablePermission: () -> Unit = {},
    onSendTestNotification: () -> Unit = {},
    onOpenNotificationCenter: () -> Unit = {},
) {
    val s = state.strings
    val extra = LocalHisabExtraColors.current
    val context = LocalContext.current
    val prefs = state.prefs
    val osGranted = hasOsPermission ?: remember(context, state.clockNowMillis) {
        HisabNotificationChannels.hasNotificationPermission(context)
    }

    var showTimeDialog by remember { mutableStateOf(false) }

    fun pushUpdate(
        dailyEnabled: Boolean = prefs.notifyDailyEntryEnabled,
        dailyHour: Int = prefs.notifyDailyEntryHour,
        dailyMinute: Int = prefs.notifyDailyEntryMinute,
        dailyFrequency: String = prefs.notifyDailyEntryFrequency,
        bills: Boolean = prefs.notifyBillsEnabled,
        debts: Boolean = prefs.notifyDebtsEnabled,
        goals: Boolean = prefs.notifyGoalsEnabled,
        budgets: Boolean = prefs.notifyBudgetAlertsEnabled,
        monthlySummary: Boolean = prefs.notifyMonthlySummaryEnabled,
        friendReminders: Boolean = prefs.notifyFriendRemindersEnabled,
        social: Boolean = prefs.notifySocialMonitoringEnabled,
        quietEnabled: Boolean = prefs.quietHoursEnabled,
        quietStartHour: Int = prefs.quietHoursStartHour,
        quietEndHour: Int = prefs.quietHoursEndHour,
    ) {
        onSaveFullNotifications(
            dailyEnabled,
            dailyHour,
            dailyMinute,
            dailyFrequency,
            bills,
            debts,
            goals,
            budgets,
            monthlySummary,
            friendReminders,
            social,
            quietEnabled,
            quietStartHour,
            quietEndHour,
        )
    }

    PremiumCard(modifier = Modifier.testTag("settings_section_notifications")) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .defaultMinSize(minHeight = 48.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                Icon(Icons.Outlined.Notifications, contentDescription = null, tint = extra.primary, modifier = Modifier.size(20.dp))
                Spacer(Modifier.width(8.dp))
                HisabText(s.settingsNotificationsSection, style = MaterialTheme.typography.titleMedium, color = extra.textPrimary)
            }
            TextButton(onClick = onToggleExpanded, modifier = Modifier.defaultMinSize(minHeight = 48.dp)) {
                HisabText(if (expanded) s.close else s.moreOptions, style = MaterialTheme.typography.labelMedium, color = extra.primary)
            }
        }
        AnimatedVisibility(visible = expanded) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(top = 8.dp)) {
                // Permission status note & shortcut
                if (!osGranted) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = extra.warning.copy(alpha = 0.12f),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Outlined.NotificationsOff, contentDescription = null, tint = extra.warning, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(8.dp))
                                HisabText(s.notifPermissionDeniedNote, style = MaterialTheme.typography.bodySmall, color = extra.textPrimary)
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                HisabSecondaryButton(
                                    text = s.enableNotificationsAction,
                                    onClick = onRequestEnablePermission,
                                    modifier = Modifier.weight(1f).testTag("settings_enable_notif_btn"),
                                )
                                HisabSecondaryButton(
                                    text = s.openSystemSettingsAction,
                                    icon = Icons.Outlined.Settings,
                                    onClick = { HisabNotificationChannels.openAppNotificationSettings(context) },
                                    modifier = Modifier.weight(1f).testTag("settings_open_os_notif_btn"),
                                )
                            }
                        }
                    }
                }

                // Daily Expense-Entry Reminder
                NotificationSwitchRow(
                    label = s.notifyDailyEntryLabel,
                    checked = prefs.notifyDailyEntryEnabled,
                    onCheckedChange = { pushUpdate(dailyEnabled = it) },
                    testTag = "toggle_notify_daily",
                )
                if (prefs.notifyDailyEntryEnabled) {
                    val formattedTime = formatHourMinute(prefs.notifyDailyEntryHour, prefs.notifyDailyEntryMinute)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        HisabText(s.notifyDailyTimeLabel, style = MaterialTheme.typography.bodySmall, color = extra.textSecondary)
                        TextButton(
                            onClick = { showTimeDialog = true },
                            modifier = Modifier.defaultMinSize(minHeight = 48.dp).testTag("settings_daily_time_btn"),
                        ) {
                            Icon(Icons.Outlined.Schedule, contentDescription = null, tint = extra.primary, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            HisabText(formattedTime, style = MaterialTheme.typography.labelLarge, color = extra.primary)
                        }
                    }
                    HisabText(s.notifyDailyFrequencyLabel, style = MaterialTheme.typography.bodySmall, color = extra.textSecondary)
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        listOf(
                            NotificationConstants.FREQ_DAILY to s.freqDaily,
                            NotificationConstants.FREQ_WEEKDAYS to s.freqWeekdays,
                            NotificationConstants.FREQ_WEEKLY to s.freqWeekly,
                        ).forEach { (freqKey, label) ->
                            FilterChip(
                                selected = prefs.notifyDailyEntryFrequency == freqKey,
                                onClick = { pushUpdate(dailyFrequency = freqKey) },
                                label = { HisabText(label, style = MaterialTheme.typography.labelMedium) },
                                modifier = Modifier.defaultMinSize(minHeight = 48.dp),
                            )
                        }
                    }
                }

                HorizontalDivider(color = extra.border.copy(alpha = 0.45f))

                NotificationSwitchRow(s.notificationsBillsLabel, prefs.notifyBillsEnabled, { pushUpdate(bills = it) }, "toggle_notify_bills")
                NotificationSwitchRow(s.notifyDebtsLabel, prefs.notifyDebtsEnabled, { pushUpdate(debts = it) }, "toggle_notify_debts")
                NotificationSwitchRow(s.notifyGoalsLabel, prefs.notifyGoalsEnabled, { pushUpdate(goals = it) }, "toggle_notify_goals")
                NotificationSwitchRow(s.notificationsBudgetsLabel, prefs.notifyBudgetAlertsEnabled, { pushUpdate(budgets = it) }, "toggle_notify_budgets")
                NotificationSwitchRow(s.notifyMonthlySummaryLabel, prefs.notifyMonthlySummaryEnabled, { pushUpdate(monthlySummary = it) }, "toggle_notify_monthly")
                NotificationSwitchRow(s.notifyFriendRemindersLabel, prefs.notifyFriendRemindersEnabled, { pushUpdate(friendReminders = it) }, "toggle_notify_friends")
                NotificationSwitchRow(s.notificationsSocialLabel, prefs.notifySocialMonitoringEnabled, { pushUpdate(social = it) }, "toggle_notify_social")

                HorizontalDivider(color = extra.border.copy(alpha = 0.45f))

                // Quiet Hours (Do Not Disturb)
                Row(
                    modifier = Modifier.fillMaxWidth().defaultMinSize(minHeight = 48.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f).padding(end = 10.dp)) {
                        HisabText(s.quietHoursTitle, style = MaterialTheme.typography.bodyMedium, color = extra.textPrimary)
                        HisabText(s.quietHoursSubtitle, style = MaterialTheme.typography.bodySmall, color = extra.textSecondary)
                    }
                    HisabToggleSwitch(
                        checked = prefs.quietHoursEnabled,
                        onCheckedChange = { pushUpdate(quietEnabled = it) },
                        modifier = Modifier.testTag("toggle_quiet_hours"),
                    )
                }
                if (prefs.quietHoursEnabled) {
                    HisabText(s.quietHoursStartLabel, style = MaterialTheme.typography.bodySmall, color = extra.textSecondary)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf(21, 22, 23, 0).forEach { h ->
                            FilterChip(
                                selected = prefs.quietHoursStartHour == h,
                                onClick = { pushUpdate(quietStartHour = h) },
                                label = { HisabText(formatHourMinute(h, 0), style = MaterialTheme.typography.labelMedium) },
                                modifier = Modifier.defaultMinSize(minHeight = 48.dp),
                            )
                        }
                    }
                    HisabText(s.quietHoursEndLabel, style = MaterialTheme.typography.bodySmall, color = extra.textSecondary)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf(6, 7, 8, 9).forEach { h ->
                            FilterChip(
                                selected = prefs.quietHoursEndHour == h,
                                onClick = { pushUpdate(quietEndHour = h) },
                                label = { HisabText(formatHourMinute(h, 0), style = MaterialTheme.typography.labelMedium) },
                                modifier = Modifier.defaultMinSize(minHeight = 48.dp),
                            )
                        }
                    }
                }

                Spacer(Modifier.height(4.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    HisabSecondaryButton(
                        text = s.sendTestNotificationAction,
                        icon = Icons.Outlined.NotificationsActive,
                        onClick = onSendTestNotification,
                        modifier = Modifier.weight(1f).testTag("settings_send_test_notif_btn"),
                    )
                    HisabSecondaryButton(
                        text = s.notificationCenterTitle,
                        onClick = onOpenNotificationCenter,
                        modifier = Modifier.weight(1f).testTag("settings_open_notif_center_btn"),
                    )
                }
                HisabText(
                    text = s.notifBestEffortNote,
                    style = MaterialTheme.typography.labelSmall,
                    color = extra.textSecondary,
                )
            }
        }
    }

    if (showTimeDialog) {
        val presetTimes = listOf(8 to 0, 12 to 30, 18 to 0, 20 to 0, 20 to 30, 21 to 0, 21 to 30, 22 to 0)
        AlertDialog(
            onDismissRequest = { showTimeDialog = false },
            properties = DialogProperties(usePlatformDefaultWidth = false),
            modifier = Modifier
                .fillMaxWidth(0.92f)
                .widthIn(max = 480.dp),
            containerColor = extra.elevated,
            title = { HisabText(s.notifTimePickerTitle, style = MaterialTheme.typography.titleLarge, color = extra.textPrimary) },
            text = {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    presetTimes.forEach { (h, m) ->
                        FilterChip(
                            selected = prefs.notifyDailyEntryHour == h && prefs.notifyDailyEntryMinute == m,
                            onClick = {
                                pushUpdate(dailyHour = h, dailyMinute = m)
                                showTimeDialog = false
                            },
                            label = { HisabText(formatHourMinute(h, m), style = MaterialTheme.typography.labelMedium) },
                            modifier = Modifier.defaultMinSize(minHeight = 48.dp),
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showTimeDialog = false }, modifier = Modifier.defaultMinSize(minHeight = 48.dp)) {
                    HisabText(s.close, color = extra.primary)
                }
            },
        )
    }
}

@Composable
private fun NotificationSwitchRow(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    testTag: String,
) {
    val extra = LocalHisabExtraColors.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 48.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        HisabText(label, style = MaterialTheme.typography.bodyMedium, color = extra.textPrimary, modifier = Modifier.weight(1f).padding(end = 8.dp))
        HisabToggleSwitch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            modifier = Modifier.testTag(testTag),
        )
    }
}

private fun formatHourMinute(hour: Int, minute: Int): String {
    val amPm = if (hour >= 12) "PM" else "AM"
    val h12 = when {
        hour == 0 -> 12
        hour > 12 -> hour - 12
        else -> hour
    }
    return String.format(Locale.US, "%d:%02d %s", h12, minute, amPm)
}
