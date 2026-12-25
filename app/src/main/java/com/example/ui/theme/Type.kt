package com.example.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.example.R

/**
 * Primary English typeface: PlaytimeOblique.ttf from project repository.
 */
val PlaytimeFontFamily = FontFamily(
    Font(R.font.playtime_oblique, FontWeight.Normal, FontStyle.Normal),
    Font(R.font.playtime_oblique, FontWeight.Medium, FontStyle.Normal),
    Font(R.font.playtime_oblique, FontWeight.SemiBold, FontStyle.Normal),
    Font(R.font.playtime_oblique, FontWeight.Bold, FontStyle.Normal),
    Font(R.font.playtime_oblique, FontWeight.Normal, FontStyle.Italic),
)

/**
 * Primary Bengali Unicode typeface: Li Purno Pran Unicode.ttf (+ Italic) from project repository.
 */
val PurnoPranFontFamily = FontFamily(
    Font(R.font.li_purno_pran_unicode, FontWeight.Normal, FontStyle.Normal),
    Font(R.font.li_purno_pran_unicode, FontWeight.Medium, FontStyle.Normal),
    Font(R.font.li_purno_pran_unicode, FontWeight.SemiBold, FontStyle.Normal),
    Font(R.font.li_purno_pran_unicode, FontWeight.Bold, FontStyle.Normal),
    Font(R.font.li_purno_pran_unicode_italic, FontWeight.Normal, FontStyle.Italic),
    Font(R.font.li_purno_pran_unicode_italic, FontWeight.Bold, FontStyle.Italic),
)

/**
 * Symbol fallback for technical glyphs absent from PlaytimeOblique / Li Purno Pran Unicode
 * (e.g. U+2212 minus '−', U+2192 arrow '→', U+2248 '≈', U+2022 '•', U+20AC '€', U+00A3 '£').
 */
val SymbolFallbackFontFamily = FontFamily(
    Font(R.font.inter_regular, FontWeight.Normal, FontStyle.Normal),
    Font(R.font.inter_regular, FontWeight.Medium, FontStyle.Normal),
    Font(R.font.inter_regular, FontWeight.SemiBold, FontStyle.Normal),
    Font(R.font.inter_regular, FontWeight.Bold, FontStyle.Normal),
)

private enum class ScriptRunKind {
    NEUTRAL,
    BENGALI,
    LATIN,
    SYMBOL_FALLBACK,
}

private fun classifyChar(ch: Char): ScriptRunKind = when {
    ch in '\u0980'..'\u09FF' || ch == '\u0964' || ch == '\u0965' -> ScriptRunKind.BENGALI
    ch in 'A'..'Z' || ch in 'a'..'z' || ch in '0'..'9' -> ScriptRunKind.LATIN
    ch == '\u2212' || ch == '\u2192' || ch == '\u2248' ||
        ch == '\u20AC' || ch == '\u2022' || ch == '\u00A3' -> ScriptRunKind.SYMBOL_FALLBACK
    else -> ScriptRunKind.NEUTRAL
}

/**
 * Script-aware AnnotatedString builder:
 * - Bengali Unicode runs (U+0980..U+09FF, including ৳ U+09F3, digits ০-৯, and ।/॥) -> [PurnoPranFontFamily]
 * - English / Latin alphanumeric runs (A-Z, a-z, 0-9) -> [PlaytimeFontFamily]
 * - Special UI/math symbols missing from custom fonts (−, →, ≈, €, •, £) -> [SymbolFallbackFontFamily]
 * - Punctuation/whitespace inherits the ambient Typography fontFamily cleanly.
 */
fun hisabMixedScriptString(text: String): AnnotatedString {
    if (text.isEmpty()) return AnnotatedString(text)

    var needsSpanning = false
    for (ch in text) {
        if (classifyChar(ch) != ScriptRunKind.NEUTRAL) {
            needsSpanning = true
            break
        }
    }
    if (!needsSpanning) return AnnotatedString(text)

    return buildAnnotatedString {
        append(text)
        var i = 0
        while (i < text.length) {
            val kind = classifyChar(text[i])
            val start = i
            i++
            while (i < text.length && classifyChar(text[i]) == kind) {
                i++
            }
            val family = when (kind) {
                ScriptRunKind.BENGALI -> PurnoPranFontFamily
                ScriptRunKind.LATIN -> PlaytimeFontFamily
                ScriptRunKind.SYMBOL_FALLBACK -> SymbolFallbackFontFamily
                ScriptRunKind.NEUTRAL -> null
            }
            if (family != null) {
                addStyle(SpanStyle(fontFamily = family), start, i)
            }
        }
    }
}

fun buildHisabTypography(isBangla: Boolean): Typography {
    val bodyFamily = if (isBangla) PurnoPranFontFamily else PlaytimeFontFamily
    val displayFamily = if (isBangla) PurnoPranFontFamily else PlaytimeFontFamily

    return Typography(
        // Display / Hero balances: 32–36sp
        displayLarge = TextStyle(
            fontFamily = displayFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 36.sp,
            lineHeight = 44.sp,
            letterSpacing = (-0.5).sp,
        ),
        displayMedium = TextStyle(
            fontFamily = displayFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 32.sp,
            lineHeight = 40.sp,
            letterSpacing = (-0.4).sp,
        ),
        // Screen titles: 24–28sp
        headlineLarge = TextStyle(
            fontFamily = displayFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 28.sp,
            lineHeight = 36.sp,
            letterSpacing = (-0.3).sp,
        ),
        headlineMedium = TextStyle(
            fontFamily = displayFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 24.sp,
            lineHeight = 32.sp,
            letterSpacing = (-0.2).sp,
        ),
        // Section headings: 18–20sp
        headlineSmall = TextStyle(
            fontFamily = displayFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = 20.sp,
            lineHeight = 28.sp,
            letterSpacing = (-0.1).sp,
        ),
        titleLarge = TextStyle(
            fontFamily = bodyFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = 18.sp,
            lineHeight = 26.sp,
        ),
        // Body & card primary text: 15–16sp
        titleMedium = TextStyle(
            fontFamily = bodyFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = 16.sp,
            lineHeight = 23.sp,
        ),
        bodyLarge = TextStyle(
            fontFamily = bodyFamily,
            fontWeight = FontWeight.Normal,
            fontSize = 16.sp,
            lineHeight = 24.sp,
        ),
        bodyMedium = TextStyle(
            fontFamily = bodyFamily,
            fontWeight = FontWeight.Normal,
            fontSize = 15.sp,
            lineHeight = 22.sp,
        ),
        // Secondary metadata: 13.5–14sp
        titleSmall = TextStyle(
            fontFamily = bodyFamily,
            fontWeight = FontWeight.Medium,
            fontSize = 14.sp,
            lineHeight = 20.sp,
        ),
        bodySmall = TextStyle(
            fontFamily = bodyFamily,
            fontWeight = FontWeight.Normal,
            fontSize = 13.5.sp,
            lineHeight = 19.sp,
        ),
        labelLarge = TextStyle(
            fontFamily = bodyFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = 14.sp,
            lineHeight = 20.sp,
        ),
        labelMedium = TextStyle(
            fontFamily = bodyFamily,
            fontWeight = FontWeight.Medium,
            fontSize = 13.sp,
            lineHeight = 18.sp,
        ),
        // Supporting labels: never below 12sp
        labelSmall = TextStyle(
            fontFamily = bodyFamily,
            fontWeight = FontWeight.Medium,
            fontSize = 12.sp,
            lineHeight = 16.sp,
            letterSpacing = 0.1.sp,
        ),
    )
}
