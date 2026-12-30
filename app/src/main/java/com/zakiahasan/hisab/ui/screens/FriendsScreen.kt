package com.zakiahasan.hisab.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Block
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.Clear
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.Group
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.PersonAdd
import androidx.compose.material.icons.outlined.PersonRemove
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.DialogProperties
import coil.compose.AsyncImage
import com.zakiahasan.hisab.core.HisabIdGenerator
import com.zakiahasan.hisab.data.remote.BlockDoc
import com.zakiahasan.hisab.data.remote.FriendRequestDoc
import com.zakiahasan.hisab.data.remote.FriendshipDoc
import com.zakiahasan.hisab.data.remote.PublicProfileDoc
import com.zakiahasan.hisab.data.remote.SocialUiSnapshot
import com.zakiahasan.hisab.i18n.FriendsAndTransitionStrings
import com.zakiahasan.hisab.i18n.HisabStrings
import com.zakiahasan.hisab.i18n.friendsAndTransitionStringsFor
import com.zakiahasan.hisab.ui.components.HisabCard
import com.zakiahasan.hisab.ui.components.HisabIconActionButton
import com.zakiahasan.hisab.ui.components.HisabPillGlideGroup
import com.zakiahasan.hisab.ui.components.HisabPrimaryButton
import com.zakiahasan.hisab.ui.components.HisabSecondaryButton
import com.zakiahasan.hisab.ui.components.HisabShimmerBar
import com.zakiahasan.hisab.ui.components.HisabText
import com.zakiahasan.hisab.ui.components.PremiumCard
import com.zakiahasan.hisab.ui.theme.HisabSpacing
import com.zakiahasan.hisab.ui.theme.LocalHisabExtraColors

/**
 * Dedicated, zero-trust Hisab Friend System screen.
 *
 * Features:
 * - Unique 9-character public Hisab ID card with Copy & native Android Share Sheet.
 * - Exact-ID user search (zero email/phone exposure) with status-aware preview card.
 * - Incoming requests (Accept/Decline), Sent requests (Cancel), Friends list with filter,
 *   Remove Friend, and Block / Unblock management.
 * - Prominent privacy notice: friendship NEVER grants financial-data access.
 */
@Composable
fun FriendsScreen(
    isSignedIn: Boolean,
    myUid: String,
    socialState: SocialUiSnapshot,
    lookedUpPeer: PublicProfileDoc?,
    lookupNotFound: Boolean,
    strings: HisabStrings,
    onBack: () -> Unit,
    onRefresh: () -> Unit,
    onClaimHisabId: () -> Unit,
    onLookupByHisabId: (String) -> Unit,
    onClearLookup: () -> Unit,
    onSendFriendRequest: (PublicProfileDoc) -> Unit,
    onRespondFriendRequest: (FriendRequestDoc, Boolean) -> Unit,
    onCancelFriendRequest: (String) -> Unit,
    onRemoveFriend: (String) -> Unit,
    onBlockUser: (String) -> Unit,
    onUnblockUser: (String) -> Unit,
    onShowMessage: (String) -> Unit = {},
    onRequestSignIn: () -> Unit = {},
    initialTab: Int = 0,
) {
    BackHandler(onBack = onBack)
    val context = LocalContext.current
    val extra = LocalHisabExtraColors.current
    val fs = remember(strings.language) { friendsAndTransitionStringsFor(strings.language) }

    var activeTab by remember { mutableIntStateOf(initialTab.coerceIn(0, 2)) }
    var searchIdInput by remember { mutableStateOf("") }
    var searchValidationError by remember { mutableStateOf<String?>(null) }
    var friendsFilter by remember { mutableStateOf("") }
    var pendingRemoveFriend by remember { mutableStateOf<FriendshipDoc?>(null) }
    var pendingBlockUid by remember { mutableStateOf<Pair<String, String>?>(null) } // uid to displayName

    val incomingCount = socialState.incomingFriendRequests.size
    val tabOptions = listOf(
        0 to "${fs.friendsTabList} (${socialState.friends.size})",
        1 to fs.friendsTabAdd,
        2 to if (incomingCount > 0) "${fs.friendsTabRequests} ($incomingCount)" else fs.friendsTabRequests,
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(extra.background),
    ) {
        // Header bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            HisabIconActionButton(
                icon = Icons.AutoMirrored.Outlined.ArrowBack,
                contentDescription = strings.back,
                onClick = onBack,
                tint = extra.textPrimary,
                modifier = Modifier.testTag("friends_back_button"),
            )
            Column(modifier = Modifier.weight(1f).padding(horizontal = 4.dp)) {
                HisabText(
                    text = fs.friendsScreenTitle,
                    style = MaterialTheme.typography.headlineSmall,
                    color = extra.textPrimary,
                    fontWeight = FontWeight.Bold,
                )
                HisabText(
                    text = fs.friendsScreenSubtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = extra.textSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            if (isSignedIn) {
                HisabIconActionButton(
                    icon = Icons.Outlined.Refresh,
                    contentDescription = fs.retryAction,
                    onClick = onRefresh,
                    tint = extra.primary,
                    modifier = Modifier.testTag("friends_refresh_button"),
                )
            }
        }

        if (!isSignedIn) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = HisabSpacing.screenHorizontal),
                contentAlignment = Alignment.Center,
            ) {
                PremiumCard(contentPadding = 24.dp, modifier = Modifier.widthIn(max = 460.dp)) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(64.dp)
                                .clip(CircleShape)
                                .background(extra.primarySoft),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Group,
                                contentDescription = fs.friendsScreenTitle,
                                tint = extra.primary,
                                modifier = Modifier.size(30.dp),
                            )
                        }
                        HisabText(
                            text = fs.signInForFriendsTitle,
                            style = MaterialTheme.typography.titleLarge,
                            color = extra.textPrimary,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center,
                        )
                        HisabText(
                            text = fs.signInForFriendsBody,
                            style = MaterialTheme.typography.bodyMedium,
                            color = extra.textSecondary,
                            textAlign = TextAlign.Center,
                        )
                        HisabPrimaryButton(
                            text = fs.signInWithGoogleCta,
                            onClick = onRequestSignIn,
                            modifier = Modifier.fillMaxWidth().testTag("friends_sign_in_button"),
                        )
                    }
                }
            }
            return@Column
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .testTag("friends_screen_list"),
            contentPadding = PaddingValues(
                start = HisabSpacing.screenHorizontal,
                end = HisabSpacing.screenHorizontal,
                top = 4.dp,
                bottom = 96.dp,
            ),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            // My Public Hisab ID Card
            item {
                MyHisabIdCard(
                    myHisabId = socialState.myHisabId,
                    fs = fs,
                    onGenerate = onClaimHisabId,
                    onCopy = { id ->
                        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                        clipboard?.setPrimaryClip(ClipData.newPlainText("Hisab ID", id))
                        onShowMessage(fs.idCopiedMessage)
                    },
                    onShare = { id ->
                        val sendIntent = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(Intent.EXTRA_TEXT, fs.shareIdMessageTemplate.replace("%s", id))
                        }
                        val chooser = Intent.createChooser(sendIntent, fs.shareIdChooserTitle).apply {
                            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                        }
                        runCatching { context.startActivity(chooser) }
                    },
                )
            }

            // Segmented Tabs
            item {
                HisabPillGlideGroup(
                    options = tabOptions,
                    selected = activeTab,
                    onSelect = {
                        activeTab = it
                        if (it != 1) {
                            searchValidationError = null
                        }
                    },
                    optionTestTags = mapOf(
                        0 to "friends_tab_list",
                        1 to "friends_tab_add",
                        2 to "friends_tab_requests",
                    ),
                    compact = true,
                )
            }

            // Privacy Shield Notice
            item {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = extra.incomeSoft.copy(alpha = 0.5f),
                    border = BorderStroke(1.dp, extra.income.copy(alpha = 0.25f)),
                    modifier = Modifier.fillMaxWidth().testTag("friends_privacy_notice"),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Lock,
                            contentDescription = fs.privacyNoticeTitle,
                            tint = extra.income,
                            modifier = Modifier.size(18.dp),
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            HisabText(
                                text = fs.privacyNoticeTitle,
                                style = MaterialTheme.typography.labelMedium,
                                color = extra.textPrimary,
                                fontWeight = FontWeight.Bold,
                            )
                            HisabText(
                                text = fs.privacyNoticeBody,
                                style = MaterialTheme.typography.labelSmall,
                                color = extra.textSecondary,
                            )
                        }
                    }
                }
            }

            // Active Tab Content
            when (activeTab) {
                0 -> {
                    if (socialState.isLoading && socialState.friends.isEmpty()) {
                        item {
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                repeat(3) { HisabShimmerBar(height = 68.dp, modifier = Modifier.fillMaxWidth()) }
                            }
                        }
                    } else if (socialState.friends.isEmpty()) {
                        item {
                            FriendsEmptyCard(
                                title = fs.friendsEmptyTitle,
                                body = fs.friendsEmptyBody,
                                ctaLabel = fs.addFriendAction,
                                onCtaClick = { activeTab = 1 },
                            )
                        }
                    } else {
                        item {
                            OutlinedTextField(
                                value = friendsFilter,
                                onValueChange = { friendsFilter = it },
                                placeholder = {
                                    HisabText(fs.searchFriendsHint, style = MaterialTheme.typography.bodySmall, color = extra.textSecondary)
                                },
                                leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null, tint = extra.textSecondary) },
                                trailingIcon = if (friendsFilter.isNotEmpty()) {
                                    {
                                        IconButton(onClick = { friendsFilter = "" }) {
                                            Icon(Icons.Outlined.Clear, contentDescription = strings.clearField, tint = extra.textSecondary)
                                        }
                                    }
                                } else null,
                                singleLine = true,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.fillMaxWidth().testTag("friends_filter_input"),
                            )
                        }
                        val filtered = socialState.friends.filter { f ->
                            val q = friendsFilter.trim().lowercase()
                            q.isEmpty() ||
                                f.peerName(myUid).lowercase().contains(q) ||
                                f.peerHisabId(myUid).lowercase().contains(q)
                        }
                        items(filtered, key = { it.id }) { friend ->
                            FriendRowCard(
                                myUid = myUid,
                                friendship = friend,
                                fs = fs,
                                onRemoveClick = { pendingRemoveFriend = friend },
                                onBlockClick = { pendingBlockUid = friend.peerUid(myUid) to friend.peerName(myUid) },
                            )
                        }
                    }
                }

                1 -> {
                    item {
                        AddFriendSearchCard(
                            searchInput = searchIdInput,
                            validationError = searchValidationError,
                            lookupNotFound = lookupNotFound,
                            lookedUpPeer = lookedUpPeer,
                            myUid = myUid,
                            socialState = socialState,
                            fs = fs,
                            clearContentDescription = strings.clearField,
                            onInputChange = {
                                searchIdInput = it.uppercase()
                                searchValidationError = null
                                if (lookedUpPeer != null || lookupNotFound) onClearLookup()
                            },
                            onSearchClick = {
                                val normalized = HisabIdGenerator.normalize(searchIdInput)
                                val myNorm = HisabIdGenerator.normalize(socialState.myHisabId)
                                when {
                                    !HisabIdGenerator.isStrictGeneratedId(normalized) && !HisabIdGenerator.isValidFormat(normalized) -> {
                                        searchValidationError = fs.invalidHisabIdHint
                                    }
                                    myNorm.isNotEmpty() && normalized == myNorm -> {
                                        searchValidationError = fs.selfLookupError
                                    }
                                    else -> {
                                        searchValidationError = null
                                        onLookupByHisabId(normalized)
                                    }
                                }
                            },
                            onSendFriendRequest = onSendFriendRequest,
                            onRespondIncoming = onRespondFriendRequest,
                            onBlockPeer = { uid, name -> pendingBlockUid = uid to name },
                        )
                    }
                }

                2 -> {
                    if (socialState.incomingFriendRequests.isEmpty() &&
                        socialState.outgoingFriendRequests.isEmpty() &&
                        socialState.blockedUsers.isEmpty()
                    ) {
                        item {
                            FriendsEmptyCard(
                                title = fs.requestsEmptyTitle,
                                body = fs.requestsEmptyBody,
                                ctaLabel = fs.addFriendAction,
                                onCtaClick = { activeTab = 1 },
                            )
                        }
                    } else {
                        if (socialState.incomingFriendRequests.isNotEmpty()) {
                            item {
                                SectionHeaderLabel(fs.incomingRequestsTitle, socialState.incomingFriendRequests.size)
                            }
                            items(socialState.incomingFriendRequests, key = { "in_${it.id}" }) { req ->
                                IncomingRequestCard(
                                    req = req,
                                    fs = fs,
                                    onAccept = { onRespondFriendRequest(req, true) },
                                    onDecline = { onRespondFriendRequest(req, false) },
                                    onBlock = { pendingBlockUid = req.fromUid to req.fromName },
                                )
                            }
                        }
                        if (socialState.outgoingFriendRequests.isNotEmpty()) {
                            item {
                                SectionHeaderLabel(fs.sentRequestsTitle, socialState.outgoingFriendRequests.size)
                            }
                            items(socialState.outgoingFriendRequests, key = { "out_${it.id}" }) { req ->
                                OutgoingRequestCard(
                                    req = req,
                                    fs = fs,
                                    onCancel = { onCancelFriendRequest(req.id) },
                                )
                            }
                        }
                        if (socialState.blockedUsers.isNotEmpty()) {
                            item {
                                SectionHeaderLabel(fs.blockedUsersTitle, socialState.blockedUsers.size)
                            }
                            items(socialState.blockedUsers, key = { "blk_${it.id}" }) { block ->
                                BlockedUserCard(
                                    block = block,
                                    fs = fs,
                                    onUnblock = { onUnblockUser(block.blockedUid) },
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    // Confirm Remove Friend dialog
    pendingRemoveFriend?.let { target ->
        AlertDialog(
            onDismissRequest = { pendingRemoveFriend = null },
            properties = DialogProperties(usePlatformDefaultWidth = false),
            modifier = Modifier.fillMaxWidth(0.9f).widthIn(max = 440.dp),
            containerColor = extra.elevated,
            title = { HisabText(fs.confirmRemoveFriendTitle, style = MaterialTheme.typography.titleLarge, color = extra.textPrimary) },
            text = { HisabText(fs.confirmRemoveFriendBody, style = MaterialTheme.typography.bodyMedium, color = extra.textSecondary) },
            confirmButton = {
                TextButton(
                    onClick = {
                        onRemoveFriend(target.peerUid(myUid))
                        pendingRemoveFriend = null
                    },
                    modifier = Modifier.defaultMinSize(minHeight = 48.dp).testTag("confirm_remove_friend_btn"),
                ) {
                    HisabText(fs.removeFriendAction, color = extra.expense, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { pendingRemoveFriend = null },
                    modifier = Modifier.defaultMinSize(minHeight = 48.dp),
                ) {
                    HisabText(fs.cancelLabel, color = extra.textSecondary)
                }
            },
        )
    }

    // Confirm Block User dialog
    pendingBlockUid?.let { (uid, _) ->
        AlertDialog(
            onDismissRequest = { pendingBlockUid = null },
            properties = DialogProperties(usePlatformDefaultWidth = false),
            modifier = Modifier.fillMaxWidth(0.9f).widthIn(max = 440.dp),
            containerColor = extra.elevated,
            title = { HisabText(fs.confirmBlockUserTitle, style = MaterialTheme.typography.titleLarge, color = extra.textPrimary) },
            text = { HisabText(fs.confirmBlockUserBody, style = MaterialTheme.typography.bodyMedium, color = extra.textSecondary) },
            confirmButton = {
                TextButton(
                    onClick = {
                        onBlockUser(uid)
                        pendingBlockUid = null
                    },
                    modifier = Modifier.defaultMinSize(minHeight = 48.dp).testTag("confirm_block_user_btn"),
                ) {
                    HisabText(fs.blockUserAction, color = extra.expense, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { pendingBlockUid = null },
                    modifier = Modifier.defaultMinSize(minHeight = 48.dp),
                ) {
                    HisabText(fs.cancelLabel, color = extra.textSecondary)
                }
            },
        )
    }
}

@Composable
private fun MyHisabIdCard(
    myHisabId: String,
    fs: FriendsAndTransitionStrings,
    onGenerate: () -> Unit,
    onCopy: (String) -> Unit,
    onShare: (String) -> Unit,
) {
    val extra = LocalHisabExtraColors.current
    val formattedId = remember(myHisabId) {
        if (myHisabId.length == 9) myHisabId.chunked(3).joinToString(" ") else myHisabId
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .background(
                Brush.linearGradient(
                    listOf(
                        if (extra.isDark) extra.elevated else extra.primary,
                        if (extra.isDark) extra.heroStart else Color(0xFF1E4332),
                    ),
                ),
            )
            .border(1.dp, if (extra.isDark) extra.border else extra.primary.copy(alpha = 0.35f), RoundedCornerShape(22.dp))
            .padding(16.dp)
            .testTag("my_hisab_id_card"),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    HisabText(
                        text = fs.myHisabIdTitle,
                        style = MaterialTheme.typography.labelLarge,
                        color = Color.White.copy(alpha = 0.84f),
                    )
                    HisabText(
                        text = fs.myHisabIdSubtitle,
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White.copy(alpha = 0.65f),
                    )
                }
            }

            if (myHisabId.isNotBlank()) {
                HisabText(
                    text = formattedId,
                    style = MaterialTheme.typography.headlineMedium.copy(
                        fontFamily = FontFamily.Monospace,
                        letterSpacing = 2.sp,
                    ),
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.testTag("my_hisab_id_value"),
                )
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedButton(
                        onClick = { onCopy(myHisabId) },
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.3f)),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f).defaultMinSize(minHeight = 48.dp).testTag("copy_hisab_id_button"),
                    ) {
                        Icon(Icons.Outlined.ContentCopy, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        HisabText(fs.copyIdAction, style = MaterialTheme.typography.labelMedium, color = Color.White)
                    }
                    OutlinedButton(
                        onClick = { onShare(myHisabId) },
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.3f)),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f).defaultMinSize(minHeight = 48.dp).testTag("share_hisab_id_button"),
                    ) {
                        Icon(Icons.Outlined.Share, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        HisabText(fs.shareIdAction, style = MaterialTheme.typography.labelMedium, color = Color.White)
                    }
                }
            } else {
                HisabPrimaryButton(
                    text = fs.generateIdAction,
                    onClick = onGenerate,
                    modifier = Modifier.fillMaxWidth().testTag("generate_hisab_id_button"),
                )
            }
        }
    }
}

@Composable
private fun AddFriendSearchCard(
    searchInput: String,
    validationError: String?,
    lookupNotFound: Boolean,
    lookedUpPeer: PublicProfileDoc?,
    myUid: String,
    socialState: SocialUiSnapshot,
    fs: FriendsAndTransitionStrings,
    clearContentDescription: String,
    onInputChange: (String) -> Unit,
    onSearchClick: () -> Unit,
    onSendFriendRequest: (PublicProfileDoc) -> Unit,
    onRespondIncoming: (FriendRequestDoc, Boolean) -> Unit,
    onBlockPeer: (String, String) -> Unit,
) {
    val extra = LocalHisabExtraColors.current
    PremiumCard(contentPadding = 16.dp) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            HisabText(
                text = fs.addFriendTitle,
                style = MaterialTheme.typography.titleMedium,
                color = extra.textPrimary,
                fontWeight = FontWeight.Bold,
            )
            OutlinedTextField(
                value = searchInput,
                onValueChange = onInputChange,
                placeholder = { HisabText(fs.searchByHisabIdHint, style = MaterialTheme.typography.bodyMedium, color = extra.textSecondary) },
                leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null, tint = extra.textSecondary) },
                trailingIcon = if (searchInput.isNotEmpty()) {
                    {
                        IconButton(onClick = { onInputChange("") }) {
                            Icon(Icons.Outlined.Clear, contentDescription = clearContentDescription, tint = extra.textSecondary)
                        }
                    }
                } else null,
                singleLine = true,
                isError = validationError != null,
                supportingText = validationError?.let { msg ->
                    { HisabText(msg, style = MaterialTheme.typography.labelSmall, color = extra.expense) }
                },
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth().testTag("add_friend_id_input"),
            )

            HisabPrimaryButton(
                text = fs.searchAction,
                onClick = onSearchClick,
                modifier = Modifier.fillMaxWidth().testTag("add_friend_search_button"),
            )

            AnimatedContent(
                targetState = lookedUpPeer to lookupNotFound,
                transitionSpec = { fadeIn() togetherWith fadeOut() },
                label = "peer_lookup_result",
            ) { (peer, notFound) ->
                when {
                    peer != null -> {
                        val isFriend = socialState.friends.any { it.peerUid(myUid) == peer.uid }
                        val outgoingPending = socialState.outgoingFriendRequests.any { it.toUid == peer.uid }
                        val incomingReq = socialState.incomingFriendRequests.firstOrNull { it.fromUid == peer.uid }

                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = extra.surface,
                            border = BorderStroke(1.dp, extra.border),
                            modifier = Modifier.fillMaxWidth().testTag("peer_profile_preview_card"),
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                ) {
                                    UserAvatarCircle(peer.displayName, peer.photoDataUri, sizeDp = 48)
                                    Column(modifier = Modifier.weight(1f)) {
                                        HisabText(
                                            text = peer.displayName,
                                            style = MaterialTheme.typography.titleMedium,
                                            color = extra.textPrimary,
                                            fontWeight = FontWeight.Bold,
                                        )
                                        HisabText(
                                            text = peer.hisabId,
                                            style = MaterialTheme.typography.labelMedium.copy(fontFamily = FontFamily.Monospace),
                                            color = extra.primary,
                                        )
                                    }
                                    HisabIconActionButton(
                                        icon = Icons.Outlined.Block,
                                        contentDescription = fs.blockUserAction,
                                        onClick = { onBlockPeer(peer.uid, peer.displayName) },
                                        tint = extra.textSecondary,
                                    )
                                }

                                when {
                                    isFriend -> {
                                        StatusBannerPill(fs.alreadyFriendsLabel, extra.income)
                                    }
                                    outgoingPending -> {
                                        StatusBannerPill(fs.pendingStatusLabel, extra.warning)
                                    }
                                    incomingReq != null -> {
                                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                            HisabText(fs.incomingRequestHint, style = MaterialTheme.typography.labelSmall, color = extra.primary)
                                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                                HisabPrimaryButton(
                                                    text = fs.acceptAction,
                                                    onClick = { onRespondIncoming(incomingReq, true) },
                                                    modifier = Modifier.weight(1f),
                                                )
                                                HisabSecondaryButton(
                                                    text = fs.rejectAction,
                                                    onClick = { onRespondIncoming(incomingReq, false) },
                                                    modifier = Modifier.weight(1f),
                                                )
                                            }
                                        }
                                    }
                                    else -> {
                                        HisabPrimaryButton(
                                            text = fs.addFriendAction,
                                            onClick = { onSendFriendRequest(peer) },
                                            modifier = Modifier.fillMaxWidth().testTag("send_friend_request_button"),
                                        )
                                    }
                                }
                            }
                        }
                    }

                    notFound -> {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = extra.expenseSoft.copy(alpha = 0.5f),
                            modifier = Modifier.fillMaxWidth().testTag("peer_lookup_not_found"),
                        ) {
                            HisabText(
                                text = fs.userNotFoundOrBlocked,
                                style = MaterialTheme.typography.bodySmall,
                                color = extra.expense,
                                modifier = Modifier.padding(12.dp),
                            )
                        }
                    }

                    else -> Spacer(Modifier.height(0.dp))
                }
            }
        }
    }
}

@Composable
private fun FriendRowCard(
    myUid: String,
    friendship: FriendshipDoc,
    fs: FriendsAndTransitionStrings,
    onRemoveClick: () -> Unit,
    onBlockClick: () -> Unit,
) {
    val extra = LocalHisabExtraColors.current
    val peerName = friendship.peerName(myUid)
    val peerId = friendship.peerHisabId(myUid)
    val peerPhoto = friendship.peerPhotoDataUri(myUid)

    HisabCard(glass = false, contentPadding = 14.dp, modifier = Modifier.testTag("friend_row_${peerId}")) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            UserAvatarCircle(peerName, peerPhoto, sizeDp = 44)
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                HisabText(
                    text = peerName,
                    style = MaterialTheme.typography.titleSmall,
                    color = extra.textPrimary,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    HisabText(
                        text = peerId,
                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = FontFamily.Monospace),
                        color = extra.textSecondary,
                    )
                    Icon(
                        imageVector = Icons.Outlined.Shield,
                        contentDescription = fs.privateFinancesBadge,
                        tint = extra.income,
                        modifier = Modifier.size(13.dp),
                    )
                }
            }
            HisabIconActionButton(
                icon = Icons.Outlined.PersonRemove,
                contentDescription = fs.removeFriendAction,
                onClick = onRemoveClick,
                tint = extra.textSecondary,
                modifier = Modifier.testTag("remove_friend_${peerId}"),
            )
            HisabIconActionButton(
                icon = Icons.Outlined.Block,
                contentDescription = fs.blockUserAction,
                onClick = onBlockClick,
                tint = extra.expense,
                modifier = Modifier.testTag("block_friend_${peerId}"),
            )
        }
    }
}

@Composable
private fun IncomingRequestCard(
    req: FriendRequestDoc,
    fs: FriendsAndTransitionStrings,
    onAccept: () -> Unit,
    onDecline: () -> Unit,
    onBlock: () -> Unit,
) {
    val extra = LocalHisabExtraColors.current
    PremiumCard(contentPadding = 14.dp, modifier = Modifier.testTag("incoming_req_${req.fromHisabId}")) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                UserAvatarCircle(req.fromName, "", sizeDp = 42)
                Column(modifier = Modifier.weight(1f)) {
                    HisabText(req.fromName, style = MaterialTheme.typography.titleSmall, color = extra.textPrimary, fontWeight = FontWeight.Bold)
                    HisabText(req.fromHisabId, style = MaterialTheme.typography.labelSmall.copy(fontFamily = FontFamily.Monospace), color = extra.primary)
                }
                HisabIconActionButton(
                    icon = Icons.Outlined.Block,
                    contentDescription = fs.blockUserAction,
                    onClick = onBlock,
                    tint = extra.textSecondary,
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                HisabPrimaryButton(
                    text = fs.acceptAction,
                    onClick = onAccept,
                    modifier = Modifier.weight(1f).testTag("accept_req_${req.fromHisabId}"),
                )
                HisabSecondaryButton(
                    text = fs.rejectAction,
                    onClick = onDecline,
                    modifier = Modifier.weight(1f).testTag("decline_req_${req.fromHisabId}"),
                )
            }
        }
    }
}

@Composable
private fun OutgoingRequestCard(
    req: FriendRequestDoc,
    fs: FriendsAndTransitionStrings,
    onCancel: () -> Unit,
) {
    val extra = LocalHisabExtraColors.current
    HisabCard(glass = false, contentPadding = 14.dp, modifier = Modifier.testTag("outgoing_req_${req.toHisabId}")) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            UserAvatarCircle(req.toName, "", sizeDp = 40)
            Column(modifier = Modifier.weight(1f)) {
                HisabText(req.toName, style = MaterialTheme.typography.titleSmall, color = extra.textPrimary, fontWeight = FontWeight.SemiBold)
                HisabText("${req.toHisabId} · ${fs.pendingStatusLabel}", style = MaterialTheme.typography.labelSmall, color = extra.warning)
            }
            TextButton(
                onClick = onCancel,
                modifier = Modifier.defaultMinSize(minHeight = 48.dp).testTag("cancel_req_${req.toHisabId}"),
            ) {
                Icon(Icons.Outlined.Close, contentDescription = null, tint = extra.expense, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                HisabText(fs.cancelRequestAction, color = extra.expense, style = MaterialTheme.typography.labelMedium)
            }
        }
    }
}

@Composable
private fun BlockedUserCard(
    block: BlockDoc,
    fs: FriendsAndTransitionStrings,
    onUnblock: () -> Unit,
) {
    val extra = LocalHisabExtraColors.current
    HisabCard(glass = false, contentPadding = 14.dp, modifier = Modifier.testTag("blocked_user_${block.blockedUid}")) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Box(
                modifier = Modifier.size(40.dp).clip(CircleShape).background(extra.expenseSoft),
                contentAlignment = Alignment.Center,
            ) {
                Icon(Icons.Outlined.Block, contentDescription = null, tint = extra.expense, modifier = Modifier.size(20.dp))
            }
            Column(modifier = Modifier.weight(1f)) {
                HisabText(fs.blockedUserLabel, style = MaterialTheme.typography.titleSmall, color = extra.textPrimary, fontWeight = FontWeight.SemiBold)
                HisabText(block.blockedUid.take(8).uppercase(), style = MaterialTheme.typography.labelSmall.copy(fontFamily = FontFamily.Monospace), color = extra.textSecondary)
            }
            TextButton(
                onClick = onUnblock,
                modifier = Modifier.defaultMinSize(minHeight = 48.dp).testTag("unblock_user_${block.blockedUid}"),
            ) {
                HisabText(fs.unblockUserAction, color = extra.primary, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun SectionHeaderLabel(title: String, count: Int) {
    val extra = LocalHisabExtraColors.current
    Row(
        modifier = Modifier.fillMaxWidth().padding(top = 6.dp, start = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        HisabText(title, style = MaterialTheme.typography.titleSmall, color = extra.textPrimary, fontWeight = FontWeight.Bold)
        Surface(shape = CircleShape, color = extra.primarySoft) {
            HisabText(
                text = count.toString(),
                style = MaterialTheme.typography.labelSmall,
                color = extra.primary,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
            )
        }
    }
}

@Composable
private fun StatusBannerPill(label: String, tint: Color) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = tint.copy(alpha = 0.14f),
        border = BorderStroke(1.dp, tint.copy(alpha = 0.35f)),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
        ) {
            Icon(Icons.Outlined.Check, contentDescription = null, tint = tint, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(6.dp))
            HisabText(label, style = MaterialTheme.typography.labelMedium, color = tint, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun FriendsEmptyCard(
    title: String,
    body: String,
    ctaLabel: String,
    onCtaClick: () -> Unit,
) {
    val extra = LocalHisabExtraColors.current
    PremiumCard(contentPadding = 22.dp) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Box(
                modifier = Modifier.size(52.dp).clip(CircleShape).background(extra.primarySoft),
                contentAlignment = Alignment.Center,
            ) {
                Icon(Icons.Outlined.PersonAdd, contentDescription = null, tint = extra.primary, modifier = Modifier.size(26.dp))
            }
            HisabText(title, style = MaterialTheme.typography.titleMedium, color = extra.textPrimary, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
            HisabText(body, style = MaterialTheme.typography.bodySmall, color = extra.textSecondary, textAlign = TextAlign.Center)
            HisabPrimaryButton(text = ctaLabel, onClick = onCtaClick, modifier = Modifier.fillMaxWidth())
        }
    }
}

@Composable
private fun UserAvatarCircle(name: String, photoDataUri: String, sizeDp: Int) {
    val extra = LocalHisabExtraColors.current
    val initial = name.trim().firstOrNull()?.uppercase() ?: "H"
    Box(
        modifier = Modifier
            .size(sizeDp.dp)
            .clip(CircleShape)
            .background(extra.primarySoft)
            .border(1.dp, extra.primary.copy(alpha = 0.25f), CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        if (photoDataUri.isNotBlank()) {
            AsyncImage(
                model = photoDataUri,
                contentDescription = name,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
        } else {
            HisabText(
                text = initial,
                style = MaterialTheme.typography.titleMedium,
                color = extra.primary,
                fontWeight = FontWeight.Bold,
            )
        }
    }
}
