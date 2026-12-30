package com.zakiahasan.hisab.core

import java.security.SecureRandom

object HisabIdGenerator {
    // Unambiguous 31-character uppercase alphabet (strictly excludes 0, O, 1, I, L)
    const val ALPHABET = "ABCDEFGHJKMNPQRSTUVWXYZ23456789"
    const val ID_LENGTH = 9

    private val random = SecureRandom()

    fun generate(): String = buildString(ID_LENGTH) {
        repeat(ID_LENGTH) {
            append(ALPHABET[random.nextInt(ALPHABET.length)])
        }
    }

    fun normalize(raw: String): String =
        raw.trim().uppercase().filter { it.isLetterOrDigit() }

    fun isValidFormat(raw: String): Boolean {
        val clean = normalize(raw)
        return clean.length in 6..12 && clean.all { it in ALPHABET || it.isLetterOrDigit() }
    }

    fun isStrictGeneratedId(raw: String): Boolean =
        raw.length == ID_LENGTH && raw.all { it in ALPHABET }
}
