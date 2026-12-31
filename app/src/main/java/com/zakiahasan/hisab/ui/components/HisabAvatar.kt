package com.zakiahasan.hisab.ui.components

import android.util.Log
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import coil.compose.AsyncImage
import coil.request.CachePolicy
import coil.request.ImageRequest
import com.zakiahasan.hisab.core.ProfilePictureHelper
import com.zakiahasan.hisab.ui.theme.LocalHisabExtraColors
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@Composable
fun HisabAvatar(
    displayName: String?,
    customPhotoDataUri: String? = null,
    googlePhotoUrl: String? = null,
    size: Dp = 44.dp,
    contentDescription: String? = displayName,
    modifier: Modifier = Modifier,
) {
    val extra = LocalHisabExtraColors.current
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val decodedCustom by produceState<ImageBitmap?>(initialValue = null, key1 = customPhotoDataUri) {
        value = if (customPhotoDataUri.isNullOrBlank()) {
            null
        } else {
            withContext(Dispatchers.Default) {
                ProfilePictureHelper.decodeDataUriBitmap(customPhotoDataUri)?.asImageBitmap()
            }
        }
    }
    val normalizedGoogleUrl = remember(googlePhotoUrl) {
        ProfilePictureHelper.normalizeGooglePhotoUrl(googlePhotoUrl)
    }
    var googleLoadFailed by remember(normalizedGoogleUrl) { mutableStateOf(false) }
    var retryNonce by remember(normalizedGoogleUrl) { mutableIntStateOf(0) }

    // Retry loading a previously failed avatar when returning to the foreground.
    DisposableEffect(lifecycleOwner, normalizedGoogleUrl) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME && googleLoadFailed && normalizedGoogleUrl != null) {
                googleLoadFailed = false
                retryNonce++
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val imageRequest = remember(normalizedGoogleUrl, context, retryNonce) {
        normalizedGoogleUrl?.let { url ->
            ImageRequest.Builder(context)
                .data(url)
                .crossfade(true)
                .memoryCachePolicy(CachePolicy.ENABLED)
                .diskCachePolicy(CachePolicy.ENABLED)
                .memoryCacheKey(url)
                .diskCacheKey(url)
                .build()
        }
    }
    val initials = remember(displayName) { ProfilePictureHelper.initialsFor(displayName) }

    Surface(
        shape = CircleShape,
        color = extra.primarySoft,
        border = BorderStroke(1.5.dp, extra.primary.copy(alpha = 0.4f)),
        modifier = modifier.size(size),
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clip(CircleShape)
                .background(extra.primarySoft),
            contentAlignment = Alignment.Center,
        ) {
            if (decodedCustom != null) {
                Image(
                    bitmap = decodedCustom!!,
                    contentDescription = contentDescription,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxSize()
                        .testTag("avatar_custom_image"),
                )
            } else {
                // Keep initials visible immediately while remote image loads or if it fails.
                HisabText(
                    text = initials,
                    style = if (size >= 56.dp) MaterialTheme.typography.titleLarge else MaterialTheme.typography.titleSmall,
                    color = extra.primary,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.testTag("avatar_initials"),
                )
                if (imageRequest != null && !googleLoadFailed) {
                    AsyncImage(
                        model = imageRequest,
                        contentDescription = contentDescription,
                        contentScale = ContentScale.Crop,
                        onError = { errState ->
                            Log.w(
                                "HisabAvatar",
                                "Failed to load Google profile photo (${errState.result.throwable.javaClass.simpleName}): ${errState.result.throwable.message}",
                            )
                            googleLoadFailed = true
                        },
                        modifier = Modifier
                            .fillMaxSize()
                            .testTag("avatar_google_image"),
                    )
                }
            }
        }
    }
}

