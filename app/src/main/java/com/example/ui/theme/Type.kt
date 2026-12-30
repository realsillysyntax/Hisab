package com.example.ui.theme
import com.zakiahasan.hisab.R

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

/**
 * Primary English typeface: Playtime Regular (`playtime_regular.ttf`) with Oblique for italics.
 */
val PlaytimeFontFamily = FontFamily(
    Font(R.font.playtime_regular, FontWeight.Normal, FontStyle.Normal),
    Font(R.font.playtime_regular, FontWeight.Medium, FontStyle.Normal),
    Font(R.font.playtime_regular, FontWeight.SemiBold, FontStyle.Normal),
    Font(R.font.playtime_regular, FontWeight.Bold, FontStyle.Normal),
    Font(R.font.playtime_oblique, FontWeight.Normal, FontStyle.Italic),
    Font(R.font.playtime_oblique, FontWeight.Bold, FontStyle.Italic),
)

/**
 * Primary Bengali Unicode typeface: Li Purno Pran Unicode (`li_purno_pran_unicode.ttf` + Italic).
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
 * Technical / mathematical symbol fallback for glyphs absent from Playtime or Li Purno Pran Unicode
 * (e.g. U+2212 minus 'âˆ’', U+2192 arrow 'â†’', U+2248 'â‰ˆ', U+2022 'â€¢', U+20AC 'â‚¬', U+00A3 'Â£',
 * U+25B2/25BC triangles, U+00D7 'Ã—', U+00F7 'Ã·').
 */
val SymbolFallbackFontFamily = FontFamily(
    Font(R.font.inter_regular, FontWeight.Normal, FontStyle.Normal),
    Font(R.font.inter_medium, FontWeight.Medium, FontStyle.Normal),
    Font(R.font.inter_semibold, FontWeight.SemiBold, FontStyle.Normal),
    Font(R.font.inter_bold, FontWeight.Bold, FontStyle.Normal),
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
        ch == '\u20AC' || ch == '\u2022' || ch == '\u00A3' ||
        ch == '\u00D7' || ch == '\u00F7' || ch == '\u25B2' || ch == '\u25BC' -> ScriptRunKind.SYMBOL_FALLBACK
    else -> ScriptRunKind.NEUTRAL
}

/**
 * Script-aware AnnotatedString builder:
 * - Bengali Unicode runs (U+0980..U+09FF, including à§³ U+09F3, digits à§¦-à§¯, and à¥¤/à¥¥) -> [PurnoPranFontFamily]
 * - English / Latin alphanumeric runs (A-Z, a-z, 0-9) -> [PlaytimeFontFamily]
 * - Special UI/math symbols missing from custom fonts -> [SymbolFallbackFontFamily]
 * - Punctuation/whitespace inherits the ambient Typography fontFamily cleanly.
 */
fun hisabMixedScriptString(
    text: String,
    banglaFamily: FontFamily = PurnoPranFontFamily,
    latinFamily: FontFamily = PlaytimeFontFamily,
    fallbackFamily: FontFamily = SymbolFallbackFontFamily,
): AnnotatedString {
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
                ScriptRunKind.BENGALI -> banglaFamily
                ScriptRunKind.LATIN -> latinFamily
                ScriptRunKind.SYMBOL_FALLBACK -> fallbackFamily
                ScriptRunKind.NEUTRAL -> null
            }
            if (family != null) {
                addStyle(SpanStyle(fontFamily = family), start, i)
            }
        }
    }
}

fun buildHisabTypography(
    isBangla: Boolean,
    fontPair: HisabFontPair = HisabFontLibrary.defaultPair,
): Typography {
    val bodyFamily = if (isBangla) fontPair.banglaFamily else fontPair.latinFamily
    val displayFamily = if (isBangla) fontPair.banglaFamily else fontPair.latinFamily
    val scaleBoost = if (isBangla) fontPair.scaleBoostBn else 1.0f

    return Typography(
        // Display / Hero balances: 32â€“36sp
        displayLarge = TextStyle(
            fontFamily = displayFamily,
            fontWeight = FontWeight.Bold,
            fontSize = (36 * scaleBoost).sp,
            lineHeight = (44 * scaleBoost).sp,
            letterSpacing = (-0.6).sp,
        ),
        displayMedium = TextStyle(
            fontFamily = displayFamily,
            fontWeight = FontWeight.Bold,
            fontSize = (30 * scaleBoost).sp,
            lineHeight = (38 * scaleBoost).sp,
            letterSpacing = (-0.4).sp,
        ),
        // Screen titles: 22â€“26sp
        headlineLarge = TextStyle(
            fontFamily = displayFamily,
            fontWeight = FontWeight.Bold,
            fontSize = (26 * scaleBoost).sp,
            lineHeight = (34 * scaleBoost).sp,
            letterSpacing = (-0.3).sp,
        ),
        headlineMedium = TextStyle(
            fontFamily = displayFamily,
            fontWeight = FontWeight.Bold,
            fontSize = (22 * scaleBoost).sp,
            lineHeight = (30 * scaleBoost).sp,
            letterSpacing = (-0.2).sp,
        ),
        // Section headings: 19â€“20sp
        headlineSmall = TextStyle(
            fontFamily = displayFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = (19 * scaleBoost).sp,
            lineHeight = (27 * scaleBoost).sp,
            letterSpacing = (-0.1).sp,
        ),
        titleLarge = TextStyle(
            fontFamily = bodyFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = (18 * scaleBoost).sp,
            lineHeight = (26 * scaleBoost).sp,
        ),
        // Card & item titles: 16sp
        titleMedium = TextStyle(
            fontFamily = bodyFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = (16 * scaleBoost).sp,
            lineHeight = (23 * scaleBoost).sp,
        ),
        bodyLarge = TextStyle(
            fontFamily = bodyFamily,
            fontWeight = FontWeight.Normal,
            fontSize = (16 * scaleBoost).sp,
            lineHeight = (24 * scaleBoost).sp,
        ),
        bodyMedium = TextStyle(
            fontFamily = bodyFamily,
            fontWeight = FontWeight.Normal,
            fontSize = (15 * scaleBoost).sp,
            lineHeight = (22 * scaleBoost).sp,
        ),
        // Secondary metadata: 13.5â€“14sp
        titleSmall = TextStyle(
            fontFamily = bodyFamily,
            fontWeight = FontWeight.Medium,
            fontSize = (14 * scaleBoost).sp,
            lineHeight = (20 * scaleBoost).sp,
        ),
        bodySmall = TextStyle(
            fontFamily = bodyFamily,
            fontWeight = FontWeight.Normal,
            fontSize = (13.5 * scaleBoost).sp,
            lineHeight = (19.5 * scaleBoost).sp,
        ),
        labelLarge = TextStyle(
            fontFamily = bodyFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = (14 * scaleBoost).sp,
            lineHeight = (20 * scaleBoost).sp,
        ),
        labelMedium = TextStyle(
            fontFamily = bodyFamily,
            fontWeight = FontWeight.Medium,
            fontSize = (13 * scaleBoost).sp,
            lineHeight = (18 * scaleBoost).sp,
        ),
        // Supporting labels: floor at 12sp
        labelSmall = TextStyle(
            fontFamily = bodyFamily,
            fontWeight = FontWeight.Medium,
            fontSize = 12.sp,
            lineHeight = 16.sp,
            letterSpacing = 0.15.sp,
        ),
    )
}
