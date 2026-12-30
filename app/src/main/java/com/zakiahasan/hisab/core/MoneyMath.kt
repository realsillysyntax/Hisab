package com.zakiahasan.hisab.core

import java.math.BigDecimal
import java.math.RoundingMode
import java.text.NumberFormat
import java.util.Locale
import kotlin.math.abs

enum class SupportedCurrency(
    val code: String,
    val symbol: String,
    val labelEn: String,
    val labelBn: String,
    val defaultRateToBdt: String,
) {
    BDT("BDT", "৳", "Bangladeshi Taka", "বাংলাদেশি টাকা", "1.00"),
    USD("USD", "$", "US Dollar", "মার্কিন ডলার", "121.00"),
    EUR("EUR", "€", "Euro", "ইউরো", "130.00"),
    GBP("GBP", "£", "British Pound", "ব্রিটিশ পাউন্ড", "152.00"),
    INR("INR", "₹", "Indian Rupee", "ভারতীয় রুপি", "1.43"),
    SAR("SAR", "﷼", "Saudi Riyal", "সৌদি রিয়াল", "32.25");

    companion object {
        fun fromCode(code: String): SupportedCurrency =
            entries.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: BDT
    }
}

object MoneyMath {
    private val banglaDigits = charArrayOf('০', '১', '২', '৩', '৪', '৫', '৬', '৭', '৮', '৯')

    fun toBanglaDigits(input: String): String = buildString(input.length) {
        for (ch in input) {
            if (ch in '0'..'9') append(banglaDigits[ch - '0']) else append(ch)
        }
    }

    fun normalizeDigits(input: String): String = buildString(input.length) {
        for (ch in input) {
            val idx = banglaDigits.indexOf(ch)
            if (idx >= 0) append(('0' + idx)) else append(ch)
        }
    }

    fun parseToMinorUnits(text: String): Long? {
        val cleaned = normalizeDigits(text).trim().replace(",", "")
        if (cleaned.isEmpty()) return null
        return try {
            val bd = BigDecimal(cleaned).multiply(BigDecimal(100)).setScale(0, RoundingMode.HALF_UP)
            bd.longValueExact()
        } catch (_: Exception) {
            null
        }
    }

    fun convertMinorUnits(amountMinor: Long, exchangeRateDecimal: String): Long {
        return try {
            val rate = BigDecimal(normalizeDigits(exchangeRateDecimal).trim())
            if (rate <= BigDecimal.ZERO) return amountMinor
            BigDecimal.valueOf(amountMinor).multiply(rate).setScale(0, RoundingMode.HALF_UP).longValueExact()
        } catch (_: Exception) {
            amountMinor
        }
    }

    fun minorToDecimalString(amountMinor: Long): String {
        val absMinor = abs(amountMinor)
        val major = absMinor / 100
        val minor = absMinor % 100
        val sign = if (amountMinor < 0) "-" else ""
        return if (minor == 0L) "$sign$major" else "$sign$major.${minor.toString().padStart(2, '0')}"
    }

    fun formatMoney(
        amountMinor: Long,
        currencyCode: String = "BDT",
        useBanglaDigits: Boolean = false,
        showPlus: Boolean = false,
        privacyMasked: Boolean = false,
        compactDecimals: Boolean = true,
    ): String {
        val currency = SupportedCurrency.fromCode(currencyCode)
        if (privacyMasked) return "${currency.symbol} ••••"

        val isNeg = amountMinor < 0
        val absMinor = abs(amountMinor)
        val major = absMinor / 100
        val minor = absMinor % 100

        val formattedMajor = if (currency == SupportedCurrency.BDT || currency == SupportedCurrency.INR) {
            formatSouthAsianGrouping(major)
        } else {
            NumberFormat.getIntegerInstance(Locale.US).format(major)
        }

        val decimals = when {
            compactDecimals && minor == 0L -> ""
            else -> ".${minor.toString().padStart(2, '0')}"
        }
        val sign = when {
            isNeg -> "-"
            showPlus && amountMinor > 0 -> "+"
            else -> ""
        }
        val raw = "$sign${currency.symbol}$formattedMajor$decimals"
        return if (useBanglaDigits) toBanglaDigits(raw) else raw
    }

    private fun formatSouthAsianGrouping(value: Long): String {
        val s = value.toString()
        if (s.length <= 3) return s
        val lastThree = s.takeLast(3)
        val rest = s.dropLast(3)
        val groups = mutableListOf<String>()
        var idx = rest.length
        while (idx > 0) {
            val start = (idx - 2).coerceAtLeast(0)
            groups.add(0, rest.substring(start, idx))
            idx = start
        }
        return "${groups.joinToString(",")},$lastThree"
    }
}

/**
 * Exact BigDecimal recursive-descent arithmetic evaluator for transaction amount entry.
 * Supports +, -, *, /, parentheses, and decimal numbers (including Bangla numerals).
 */
object ExpressionEvaluator {
    fun evaluateToMinor(expression: String): Long? {
        val normalized = MoneyMath.normalizeDigits(expression)
            .replace("×", "*")
            .replace("÷", "/")
            .replace("−", "-")
            .replace(",", "")
            .replace(" ", "")
        if (normalized.isEmpty()) return null
        return try {
            val result = Parser(normalized).parse()
            if (result < BigDecimal.ZERO) return null
            result.multiply(BigDecimal(100)).setScale(0, RoundingMode.HALF_UP).longValueExact()
        } catch (_: Exception) {
            null
        }
    }

    private class Parser(private val input: String) {
        private var pos = 0

        fun parse(): BigDecimal {
            val v = parseExpression()
            if (pos < input.length) throw IllegalArgumentException("Unexpected char")
            return v
        }

        private fun parseExpression(): BigDecimal {
            var x = parseTerm()
            while (pos < input.length) {
                when (input[pos]) {
                    '+' -> { pos++; x = x.add(parseTerm()) }
                    '-' -> { pos++; x = x.subtract(parseTerm()) }
                    else -> return x
                }
            }
            return x
        }

        private fun parseTerm(): BigDecimal {
            var x = parseFactor()
            while (pos < input.length) {
                when (input[pos]) {
                    '*' -> { pos++; x = x.multiply(parseFactor()) }
                    '/' -> {
                        pos++
                        val d = parseFactor()
                        if (d.compareTo(BigDecimal.ZERO) == 0) throw ArithmeticException("Div/0")
                        x = x.divide(d, 6, RoundingMode.HALF_UP)
                    }
                    else -> return x
                }
            }
            return x
        }

        private fun parseFactor(): BigDecimal {
            if (pos < input.length && input[pos] == '+') { pos++; return parseFactor() }
            if (pos < input.length && input[pos] == '-') { pos++; return parseFactor().negate() }
            if (pos < input.length && input[pos] == '(') {
                pos++
                val x = parseExpression()
                if (pos >= input.length || input[pos] != ')') throw IllegalArgumentException("Missing )")
                pos++
                return x
            }
            val start = pos
            while (pos < input.length && (input[pos] in '0'..'9' || input[pos] == '.')) pos++
            if (start == pos) throw IllegalArgumentException("Expected number")
            return BigDecimal(input.substring(start, pos))
        }
    }
}
