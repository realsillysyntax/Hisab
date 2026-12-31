package com.zakiahasan.hisab.core

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.media.ExifInterface
import android.net.Uri
import android.util.Base64
import android.util.LruCache
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.GoogleAuthProvider
import java.io.ByteArrayOutputStream
import java.net.URI

object ProfilePictureHelper {
    const val MAX_AVATAR_BYTES = 60 * 1024 // 60 KB strict Firestore cap
    const val MAX_DIMENSION_PX = 256
    private const val DATA_URI_PREFIX = "data:image/jpeg;base64,"
    private val bitmapCache = LruCache<Int, Bitmap>(12)

    /**
     * Reads an image selected via the zero-permission Android Photo Picker [uri],
     * center-crops to a square, scales down safely, and compresses JPEG below [MAX_AVATAR_BYTES].
     */
    fun compressUriToDataUri(context: Context, uri: Uri): Result<String> = runCatching {
        val cr = context.contentResolver
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        cr.openInputStream(uri)?.use { stream ->
            BitmapFactory.decodeStream(stream, null, bounds)
        } ?: error("Unable to open selected image")

        val rawW = bounds.outWidth
        val rawH = bounds.outHeight
        if (rawW <= 0 || rawH <= 0) error("Selected file is not a valid image")

        var inSample = 1
        while (rawW / (inSample * 2) >= MAX_DIMENSION_PX && rawH / (inSample * 2) >= MAX_DIMENSION_PX) {
            inSample *= 2
        }

        val decodeOpts = BitmapFactory.Options().apply { inSampleSize = inSample }
        val rawDecoded = cr.openInputStream(uri)?.use { stream ->
            BitmapFactory.decodeStream(stream, null, decodeOpts)
        } ?: error("Failed to decode selected image")

        val oriented = applyExifOrientation(cr, uri, rawDecoded)
        val dataUri = compressBitmapToDataUri(oriented)
        if (oriented !== rawDecoded && !rawDecoded.isRecycled) rawDecoded.recycle()
        if (!oriented.isRecycled) oriented.recycle()
        dataUri
    }

    private fun applyExifOrientation(
        cr: android.content.ContentResolver,
        uri: Uri,
        bitmap: Bitmap,
    ): Bitmap {
        val orientation = runCatching {
            cr.openInputStream(uri)?.use { stream ->
                ExifInterface(stream).getAttributeInt(
                    ExifInterface.TAG_ORIENTATION,
                    ExifInterface.ORIENTATION_NORMAL,
                )
            }
        }.getOrNull() ?: ExifInterface.ORIENTATION_NORMAL

        val matrix = Matrix()
        when (orientation) {
            ExifInterface.ORIENTATION_ROTATE_90 -> matrix.postRotate(90f)
            ExifInterface.ORIENTATION_ROTATE_180 -> matrix.postRotate(180f)
            ExifInterface.ORIENTATION_ROTATE_270 -> matrix.postRotate(270f)
            ExifInterface.ORIENTATION_FLIP_HORIZONTAL -> matrix.postScale(-1f, 1f)
            ExifInterface.ORIENTATION_FLIP_VERTICAL -> matrix.postScale(1f, -1f)
            else -> return bitmap
        }
        return runCatching {
            Bitmap.createBitmap(bitmap, 0, 0, bitmap.width, bitmap.height, matrix, true)
        }.getOrDefault(bitmap)
    }

    fun compressBitmapToDataUri(source: Bitmap): String {
        val size = minOf(source.width, source.height).coerceAtLeast(1)
        val x = ((source.width - size) / 2).coerceAtLeast(0)
        val y = ((source.height - size) / 2).coerceAtLeast(0)
        val squared = Bitmap.createBitmap(source, x, y, size, size)

        var targetDim = minOf(size, MAX_DIMENSION_PX).coerceAtLeast(96)
        var encodedBytes = ByteArray(0)

        for (pass in 0 until 4) {
            val scaled = if (squared.width != targetDim || squared.height != targetDim) {
                Bitmap.createScaledBitmap(squared, targetDim, targetDim, true)
            } else {
                squared
            }
            var quality = 82
            while (quality >= 34) {
                val out = ByteArrayOutputStream()
                scaled.compress(Bitmap.CompressFormat.JPEG, quality, out)
                encodedBytes = out.toByteArray()
                if (encodedBytes.size <= MAX_AVATAR_BYTES) break
                quality -= 10
            }
            if (scaled !== squared && !scaled.isRecycled) {
                scaled.recycle()
            }
            if (encodedBytes.size <= MAX_AVATAR_BYTES) break
            targetDim = (targetDim * 3) / 4
        }

        if (squared !== source && !squared.isRecycled) {
            squared.recycle()
        }

        require(encodedBytes.isNotEmpty() && encodedBytes.size <= MAX_AVATAR_BYTES) {
            "Compressed avatar exceeds 60 KB limit (${encodedBytes.size} bytes)"
        }
        return DATA_URI_PREFIX + Base64.encodeToString(encodedBytes, Base64.NO_WRAP)
    }

    fun decodeDataUriBitmap(dataUri: String?): Bitmap? {
        if (dataUri.isNullOrBlank() || !dataUri.startsWith("data:image/")) return null
        val key = dataUri.hashCode()
        bitmapCache.get(key)?.takeIf { !it.isRecycled }?.let { return it }
        val commaIdx = dataUri.indexOf(',')
        if (commaIdx <= 0 || commaIdx >= dataUri.lastIndex) return null
        return runCatching {
            val b64 = dataUri.substring(commaIdx + 1)
            val bytes = Base64.decode(b64, Base64.DEFAULT)
            BitmapFactory.decodeByteArray(bytes, 0, bytes.size)?.also { bmp ->
                bitmapCache.put(key, bmp)
            }
        }.getOrNull()
    }

    fun estimatedByteSize(dataUri: String?): Int {
        if (dataUri.isNullOrBlank()) return 0
        val idx = dataUri.indexOf(',')
        if (idx < 0) return 0
        val payloadLen = dataUri.length - idx - 1
        return (payloadLen * 3) / 4
    }

    fun initialsFor(name: String?): String {
        val parts = name?.trim()?.split(Regex("\\s+"))?.filter { it.isNotBlank() }.orEmpty()
        return when {
            parts.isEmpty() -> "H"
            parts.size == 1 -> parts.first().take(2).uppercase()
            else -> "${parts.first().first()}${parts.last().first()}".uppercase()
        }
    }

    private val GOOGLE_SIZE_SUFFIX_REGEX = Regex("=s(\\d+)(?:-[a-zA-Z0-9]+)*$")

    /**
     * Validates a remote profile photo URL (HTTPS with a valid host) and upgrades
     * undersized Google avatar thumbnails (e.g. `=s96-c` or `=s96-c-mo`) to crisp `=s256-c`.
     * Upgrades `http://<host>.googleusercontent.com` to `https://` when returned by legacy providers.
     */
    fun normalizeGooglePhotoUrl(raw: String?): String? {
        val trimmed = raw?.trim().orEmpty()
        if (trimmed.isEmpty()) return null
        val uri = runCatching { URI(trimmed) }.getOrNull() ?: return null
        val scheme = uri.scheme ?: return null
        val host = uri.host ?: return null
        if (host.isBlank()) return null

        val isGoogleHost = host.endsWith("googleusercontent.com", ignoreCase = true)
        val safeUrl = when {
            scheme.equals("https", ignoreCase = true) -> trimmed
            scheme.equals("http", ignoreCase = true) && isGoogleHost ->
                "https://" + trimmed.substringAfter("://")
            else -> return null
        }

        if (!isGoogleHost) return safeUrl

        val match = GOOGLE_SIZE_SUFFIX_REGEX.find(safeUrl) ?: return safeUrl
        val px = match.groupValues[1].toIntOrNull() ?: return safeUrl
        return if (px in 1 until MAX_DIMENSION_PX) {
            safeUrl.replaceRange(match.range, "=s${MAX_DIMENSION_PX}-c")
        } else {
            safeUrl
        }
    }

    /**
     * Returns true when a DataStore-persisted Google photo URL belongs to [currentUid]
     * (or has a blank UID from older app versions prior to UID-scoped caching).
     */
    fun shouldRetainCachedPhoto(
        cachedUid: String?,
        cachedPhotoUrl: String?,
        currentUid: String?,
    ): Boolean {
        if (cachedPhotoUrl.isNullOrBlank() || currentUid.isNullOrBlank()) return false
        return cachedUid.isNullOrBlank() || cachedUid == currentUid
    }

    /**
     * Resolves the best available Google profile photo URL in priority order:
     * fresh Credential Manager photo -> FirebaseUser.photoUrl -> Google providerData -> cached DataStore URL.
     */
    fun resolveGooglePhotoUrl(
        credentialPhotoUrl: String? = null,
        firebasePhotoUrl: String? = null,
        providerPhotoUrl: String? = null,
        cachedPhotoUrl: String? = null,
    ): String? {
        return sequenceOf(
            credentialPhotoUrl,
            firebasePhotoUrl,
            providerPhotoUrl,
            cachedPhotoUrl,
        )
            .mapNotNull(::normalizeGooglePhotoUrl)
            .firstOrNull()
    }

    fun extractGooglePhotoUrl(
        user: FirebaseUser?,
        credentialPhotoUrl: String? = null,
        cachedPhotoUrl: String? = null,
    ): String? {
        val providerPhoto = user?.providerData
            ?.firstOrNull { it.providerId == GoogleAuthProvider.PROVIDER_ID }
            ?.photoUrl
            ?.toString()
        return resolveGooglePhotoUrl(
            credentialPhotoUrl = credentialPhotoUrl,
            firebasePhotoUrl = user?.photoUrl?.toString(),
            providerPhotoUrl = providerPhoto,
            cachedPhotoUrl = cachedPhotoUrl,
        )
    }
}
