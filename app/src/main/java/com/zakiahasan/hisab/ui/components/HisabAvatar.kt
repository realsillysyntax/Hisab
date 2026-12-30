package com.zakiahasan.hisab.ui.components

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
import androidx.compose.runtime.getValue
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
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
    val decodedCustom by produceState<ImageBitmap?>(initialValue = null, key1 = customPhotoDataUri) {
        value = if (customPhotoDataUri.isNullOrBlank()) {
            null
        } else {
            withContext(Dispatchers.Default) {
                ProfilePictureHelper.decodeDataUriBitmap(customPhotoDataUri)?.asImageBitmap()
            }
        }
    }
    var googleLoadFailed by remember(googlePhotoUrl) { mutableStateOf(false) }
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
            when {
                decodedCustom != null -> {
                    Image(
                        bitmap = decodedCustom!!,
                        contentDescription = contentDescription,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize(),
                    )
                }
                !googlePhotoUrl.isNullOrBlank() && !googleLoadFailed -> {
                    AsyncImage(
                        model = googlePhotoUrl,
                        contentDescription = contentDescription,
                        contentScale = ContentScale.Crop,
                        onError = { googleLoadFailed = true },
                        modifier = Modifier.fillMaxSize(),
                    )
                }
                else -> {
                    HisabText(
                        text = initials,
                        style = if (size >= 56.dp) MaterialTheme.typography.titleLarge else MaterialTheme.typography.titleSmall,
                        color = extra.primary,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }
        }
    }
}
