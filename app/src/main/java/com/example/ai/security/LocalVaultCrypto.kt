package com.example.ai.security

import android.content.Context
import android.os.Build
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import java.net.URI
import java.nio.charset.StandardCharsets
import java.security.KeyStore
import java.security.SecureRandom
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec
import javax.crypto.spec.SecretKeySpec

/**
 * Abstraction over local at-rest encryption used before writing sensitive AI secrets,
 * conversation history, or tool audit payloads into Hisab's local SQLite (Room) database.
 */
interface SecretCipher {
    fun encrypt(plaintext: String): String
    fun decrypt(ciphertext: String): String
}

/**
 * AES-256-GCM cipher backed by the hardware/OS [AndroidKeyStore] on Android devices,
 * with a real AES-256-GCM software fallback key ONLY when AndroidKeyStore is unavailable
 * (such as headless JVM / Robolectric unit test environments).
 */
class AndroidKeystoreSecretCipher(
    private val keyAlias: String = DEFAULT_KEY_ALIAS,
    private val fallbackKeyProvider: (() -> SecretKey)? = null,
) : SecretCipher {

    companion object {
        const val DEFAULT_KEY_ALIAS = "hisab_ai_vault_aes256_v1"
        private const val ANDROID_KEYSTORE = "AndroidKeyStore"
        private const val TRANSFORMATION = "AES/GCM/NoPadding"
        private const val GCM_TAG_BITS = 128
        private const val IV_BYTES = 12
        private const val VERSION_PREFIX = "v1:"
        private const val FALLBACK_PREFS = "hisab_ai_vault_fallback_k"
        private const val FALLBACK_KEY_FIELD = "k_v1"

        fun create(context: Context): AndroidKeystoreSecretCipher {
            val appCtx = context.applicationContext
            return AndroidKeystoreSecretCipher(
                keyAlias = DEFAULT_KEY_ALIAS,
                fallbackKeyProvider = { loadOrCreateDeviceFallbackKey(appCtx) },
            )
        }

        private fun loadOrCreateDeviceFallbackKey(context: Context): SecretKey {
            val prefs = context.getSharedPreferences(FALLBACK_PREFS, Context.MODE_PRIVATE)
            val existing = prefs.getString(FALLBACK_KEY_FIELD, null)
            if (!existing.isNullOrBlank()) {
                val decoded = decodeB64(existing)
                if (decoded.size == 32) {
                    return SecretKeySpec(decoded, "AES")
                }
            }
            val raw = ByteArray(32).also { SecureRandom().nextBytes(it) }
            prefs.edit().putString(FALLBACK_KEY_FIELD, encodeB64(raw)).apply()
            return SecretKeySpec(raw, "AES")
        }

        private fun encodeB64(bytes: ByteArray): String =
            try {
                Base64.encodeToString(bytes, Base64.NO_WRAP)
            } catch (_: Throwable) {
                java.util.Base64.getEncoder().encodeToString(bytes)
            }

        private fun decodeB64(text: String): ByteArray =
            try {
                Base64.decode(text, Base64.NO_WRAP)
            } catch (_: Throwable) {
                java.util.Base64.getDecoder().decode(text)
            }
    }

    private fun resolveSecretKey(): SecretKey {
        val keystoreKey = runCatching {
            val ks = KeyStore.getInstance(ANDROID_KEYSTORE).apply { load(null) }
            val existing = ks.getKey(keyAlias, null) as? SecretKey
            if (existing != null) return@runCatching existing

            val keyGenerator = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, ANDROID_KEYSTORE)
            val spec = KeyGenParameterSpec.Builder(
                keyAlias,
                KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT,
            )
                .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                .setKeySize(256)
                .setRandomizedEncryptionRequired(true)
                .apply {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                        setUnlockedDeviceRequired(false)
                    }
                }
                .build()
            keyGenerator.init(spec)
            keyGenerator.generateKey()
        }.getOrNull()

        if (keystoreKey != null) return keystoreKey

        return fallbackKeyProvider?.invoke()
            ?: throw IllegalStateException("AndroidKeyStore unavailable and no fallback key configured.")
    }

    override fun encrypt(plaintext: String): String {
        if (plaintext.isEmpty()) return ""
        val key = resolveSecretKey()
        val cipher = Cipher.getInstance(TRANSFORMATION)
        // Let Keystore generate its own random IV when randomized encryption is enforced.
        cipher.init(Cipher.ENCRYPT_MODE, key)
        val iv = cipher.iv ?: ByteArray(IV_BYTES).also { SecureRandom().nextBytes(it) }
        val encrypted = cipher.doFinal(plaintext.toByteArray(StandardCharsets.UTF_8))
        return "$VERSION_PREFIX${encodeB64(iv)}:${encodeB64(encrypted)}"
    }

    override fun decrypt(ciphertext: String): String {
        if (ciphertext.isEmpty()) return ""
        if (!ciphertext.startsWith(VERSION_PREFIX)) {
            throw SecurityException("Unsupported or unencrypted vault payload format.")
        }
        val body = ciphertext.removePrefix(VERSION_PREFIX)
        val sep = body.indexOf(':')
        if (sep <= 0 || sep >= body.lastIndex) {
            throw SecurityException("Corrupted vault ciphertext structure.")
        }
        val iv = decodeB64(body.substring(0, sep))
        val payload = decodeB64(body.substring(sep + 1))
        val key = resolveSecretKey()
        val cipher = Cipher.getInstance(TRANSFORMATION)
        cipher.init(Cipher.DECRYPT_MODE, key, GCMParameterSpec(GCM_TAG_BITS, iv))
        val plain = cipher.doFinal(payload)
        return String(plain, StandardCharsets.UTF_8)
    }
}

/**
 * Pure JVM AES-256-GCM implementation of [SecretCipher] for deterministic unit tests and
 * environments without AndroidKeyStore hardware.
 */
class InMemoryAesGcmCipher(
    keyBytes: ByteArray = ByteArray(32).also { SecureRandom().nextBytes(it) },
) : SecretCipher {
    private val secretKey: SecretKey = SecretKeySpec(keyBytes.copyOf(32), "AES")
    private val random = SecureRandom()

    override fun encrypt(plaintext: String): String {
        if (plaintext.isEmpty()) return ""
        val iv = ByteArray(12).also { random.nextBytes(it) }
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.ENCRYPT_MODE, secretKey, GCMParameterSpec(128, iv))
        val encrypted = cipher.doFinal(plaintext.toByteArray(StandardCharsets.UTF_8))
        val enc = java.util.Base64.getEncoder()
        return "v1:${enc.encodeToString(iv)}:${enc.encodeToString(encrypted)}"
    }

    override fun decrypt(ciphertext: String): String {
        if (ciphertext.isEmpty()) return ""
        if (!ciphertext.startsWith("v1:")) {
            throw SecurityException("Unsupported vault ciphertext version.")
        }
        val parts = ciphertext.removePrefix("v1:").split(':')
        if (parts.size != 2) throw SecurityException("Malformed vault ciphertext.")
        val dec = java.util.Base64.getDecoder()
        val iv = dec.decode(parts[0])
        val encrypted = dec.decode(parts[1])
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.DECRYPT_MODE, secretKey, GCMParameterSpec(128, iv))
        return String(cipher.doFinal(encrypted), StandardCharsets.UTF_8)
    }
}

/**
 * Utilities to prevent API key leakage in UI logs, error messages, LLM prompts, and custom URLs.
 */
object ApiKeySecurity {
    private val SECRET_PATTERNS = listOf(
        Regex("""sk-or-v1-[A-Za-z0-9_-]{12,}"""),
        Regex("""sk-(?:proj-|live-|svcacct-)?[A-Za-z0-9_-]{16,}"""),
        Regex("""AIza[0-9A-Za-z_-]{20,}"""),
        Regex("""Bearer\s+[A-Za-z0-9._-]{16,}""", RegexOption.IGNORE_CASE),
    )

    fun maskKey(rawKey: String): String {
        val trimmed = rawKey.trim()
        if (trimmed.isEmpty()) return ""
        if (trimmed.length <= 8) return "••••${trimmed.takeLast(2)}"
        val prefix = when {
            trimmed.startsWith("sk-or-") -> "sk-or-"
            trimmed.startsWith("sk-proj-") -> "sk-proj-"
            trimmed.startsWith("sk-") -> "sk-"
            trimmed.startsWith("AIza") -> "AIza"
            else -> trimmed.take(4)
        }
        return "$prefix••••${trimmed.takeLast(4)}"
    }

    fun redactSecrets(input: String, knownSecrets: Collection<String> = emptyList()): String {
        var out = input
        for (secret in knownSecrets) {
            val trimmed = secret.trim()
            if (trimmed.length >= 6 && trimmed in out) {
                out = out.replace(trimmed, "[REDACTED_KEY]")
            }
        }
        for (pattern in SECRET_PATTERNS) {
            out = pattern.replace(out, "[REDACTED_KEY]")
        }
        return out
    }

    fun isSafeHttpsBaseUrl(rawUrl: String): Boolean {
        val trimmed = rawUrl.trim()
        if (trimmed.isEmpty()) return true // empty means use official provider default
        return runCatching {
            val uri = URI(trimmed)
            uri.scheme.equals("https", ignoreCase = true) && !uri.host.isNullOrBlank()
        }.getOrDefault(false)
    }
}
