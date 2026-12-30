package com.zakiahasan.hisab.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import com.zakiahasan.hisab.R

enum class HisabFontId(
    val key: String,
    val requiresRewardUnlock: Boolean,
) {
    DEFAULT_CLASSIC("default", false),
    INTER_CLEAN("inter_clean", true),
    MODERN_BENGALI("modern_bengali", true),
    FINTECH_GEOMETRIC("fintech_geometric", true),
    EDITORIAL_MINIMAL("editorial_minimal", true),
    TILLANA_JOURNAL("tillana_journal", true),
    ARCHITECTS_NOTE("architects_note", true),
    SHORT_STACK("short_stack", true),
    KAVIVANAR_SCRIPT("kavivanar_script", true),
    POMPIERE_DISPLAY("pompiere_display", true),
    HAND_BRUSH("hand_brush", true),
    REDRESSED_CLASSIC("redressed_classic", true);

    companion object {
        fun fromKey(key: String?): HisabFontId =
            entries.firstOrNull { it.key == key } ?: DEFAULT_CLASSIC
    }
}

@Immutable
data class HisabFontPair(
    val id: HisabFontId,
    val banglaFamily: FontFamily,
    val latinFamily: FontFamily,
    val fallbackFamily: FontFamily = SymbolFallbackFontFamily,
    val scaleBoostBn: Float = 1.04f,
)

@Immutable
data class HisabFontCollectionSpec(
    val id: HisabFontId,
    val nameEn: String,
    val nameBn: String,
    val taglineEn: String,
    val taglineBn: String,
    val banglaFamilyLabel: String,
    val latinFamilyLabel: String,
    val formatLabel: String,
    val weightsLabel: String,
    val isVariableFont: Boolean,
    val scriptsSupported: String,
    val licenseLabel: String,
    val licenseVerified: Boolean,
    val licenseNoteEn: String,
    val licenseNoteBn: String,
    val fallbackLabel: String,
    val requiresRewardUnlock: Boolean,
    val sourceLabel: String,
    val pair: HisabFontPair,
)

private fun staticFontFamily(resId: Int): FontFamily = FontFamily(
    Font(resId, FontWeight.Normal, FontStyle.Normal),
    Font(resId, FontWeight.Medium, FontStyle.Normal),
    Font(resId, FontWeight.SemiBold, FontStyle.Normal),
    Font(resId, FontWeight.Bold, FontStyle.Normal),
)

// Verified Google Fonts bundled locally
val HindSiliguriFontFamily: FontFamily = staticFontFamily(R.font.hind_siliguri)
val PlusJakartaSansFontFamily: FontFamily = staticFontFamily(R.font.plus_jakarta_sans)
val SpaceGroteskFontFamily: FontFamily = staticFontFamily(R.font.space_grotesk)
val DmSansFontFamily: FontFamily = staticFontFamily(R.font.dm_sans)

// Verified multi-weight fonts audited from github.com/realsillysyntax/Hisab
val NotoSansBengaliFontFamily: FontFamily = FontFamily(
    Font(R.font.noto_sans_bengali, FontWeight.Normal, FontStyle.Normal),
    Font(R.font.noto_sans_bengali_medium, FontWeight.Medium, FontStyle.Normal),
    Font(R.font.noto_sans_bengali_semibold, FontWeight.SemiBold, FontStyle.Normal),
    Font(R.font.noto_sans_bengali_bold, FontWeight.Bold, FontStyle.Normal),
)

val InterFontFamily: FontFamily = FontFamily(
    Font(R.font.inter_regular, FontWeight.Normal, FontStyle.Normal),
    Font(R.font.inter_medium, FontWeight.Medium, FontStyle.Normal),
    Font(R.font.inter_semibold, FontWeight.SemiBold, FontStyle.Normal),
    Font(R.font.inter_bold, FontWeight.Bold, FontStyle.Normal),
)

val TillanaFontFamily: FontFamily = FontFamily(
    Font(R.font.tillana_regular, FontWeight.Normal, FontStyle.Normal),
    Font(R.font.tillana_medium, FontWeight.Medium, FontStyle.Normal),
    Font(R.font.tillana_semibold, FontWeight.SemiBold, FontStyle.Normal),
    Font(R.font.tillana_bold, FontWeight.Bold, FontStyle.Normal),
)

val ArchitectsDaughterFontFamily: FontFamily = staticFontFamily(R.font.architects_daughter)
val ShortStackFontFamily: FontFamily = staticFontFamily(R.font.short_stack)
val KavivanarFontFamily: FontFamily = staticFontFamily(R.font.kavivanar)
val PompiereFontFamily: FontFamily = staticFontFamily(R.font.pompiere)
val JustAnotherHandFontFamily: FontFamily = staticFontFamily(R.font.just_another_hand)
val RedressedFontFamily: FontFamily = staticFontFamily(R.font.redressed)

/**
 * Curated Font Library preserving PurnoPran (BN) + Playtime (EN) as default.
 * Includes verified SIL OFL 1.1 & Apache 2.0 fonts audited from github.com/realsillysyntax/Hisab
 * plus bundled Google Fonts. Unverified/legacy-ANSI files (Eraser, Lilly, Note_this, Scratch,
 * Caroni, Blokletters, ANSI V1/V2, PlaytimeWithHotToddies3D) are intentionally excluded.
 */
object HisabFontLibrary {
    val defaultPair = HisabFontPair(
        id = HisabFontId.DEFAULT_CLASSIC,
        banglaFamily = PurnoPranFontFamily,
        latinFamily = PlaytimeFontFamily,
        fallbackFamily = SymbolFallbackFontFamily,
        scaleBoostBn = 1.04f,
    )

    val all: List<HisabFontCollectionSpec> = listOf(
        HisabFontCollectionSpec(
            id = HisabFontId.DEFAULT_CLASSIC,
            nameEn = "Hisab Classic",
            nameBn = "হিসাব ক্লাসিক",
            taglineEn = "Original brand pairing · PurnoPran & Playtime",
            taglineBn = "মূল ব্র্যান্ড ফন্ট · পূর্ণপ্রাণ ও প্লেটাইম",
            banglaFamilyLabel = "Li Purno Pran Unicode",
            latinFamilyLabel = "Playtime Regular / Oblique",
            formatLabel = "Static TTF (400 + Italic)",
            weightsLabel = "Regular · Italic · Synthetic Bold",
            isVariableFont = false,
            scriptsSupported = "EN · BN · ০–৯ · ৳",
            licenseLabel = "Lipighor EULA / Unverified EN",
            licenseVerified = false,
            licenseNoteEn = "Default brand pair preserved. Lipighor permits design use (no raw TTF redistribution); Playtime carries a FontSquirrel disclaimer without an explicit commercial license—review before public store release.",
            licenseNoteBn = "মূল ব্র্যান্ড ফন্ট। লিপিঘর ডিজাইন ব্যবহারের অনুমতি দেয় (কাঁচা TTF পুনর্বিতরণ নিষেধ); Playtime-এর স্পষ্ট লাইসেন্স নেই—রিলিজের আগে যাচাই করুন।",
            fallbackLabel = "Inter 4-weight symbol fallback",
            requiresRewardUnlock = false,
            sourceLabel = "App Default",
            pair = defaultPair,
        ),
        HisabFontCollectionSpec(
            id = HisabFontId.INTER_CLEAN,
            nameEn = "Inter Fintech Pro",
            nameBn = "ইন্টার ফিনটেক প্রো",
            taglineEn = "Full 4-weight Inter paired with 4-weight Noto Sans Bengali",
            taglineBn = "আসল ৪-ওয়েট ইন্টার ও নোটো স্যান্স বাংলা",
            banglaFamilyLabel = "Noto Sans Bengali (4w)",
            latinFamilyLabel = "Inter (4w)",
            formatLabel = "Static TTF (400–700)",
            weightsLabel = "Regular · Medium · SemiBold · Bold",
            isVariableFont = false,
            scriptsSupported = "EN · BN · ০–৯ · ৳ · −",
            licenseLabel = "SIL OFL 1.1",
            licenseVerified = true,
            licenseNoteEn = "Audited from github.com/realsillysyntax/Hisab. Real 4-weight Inter + 4-weight Noto Sans Bengali with native ৳ and − glyph coverage.",
            licenseNoteBn = "github.com/realsillysyntax/Hisab থেকে যাচাইকৃত। আসল ৪টি ওয়েটসহ ৳ এবং − চিহ্নের সম্পূর্ণ সমর্থন রয়েছে।",
            fallbackLabel = "Native Inter + Noto Sans Bengali",
            requiresRewardUnlock = true,
            sourceLabel = "GitHub Repo",
            pair = HisabFontPair(
                id = HisabFontId.INTER_CLEAN,
                banglaFamily = NotoSansBengaliFontFamily,
                latinFamily = InterFontFamily,
                fallbackFamily = SymbolFallbackFontFamily,
                scaleBoostBn = 1.00f,
            ),
        ),
        HisabFontCollectionSpec(
            id = HisabFontId.MODERN_BENGALI,
            nameEn = "Modern Fintech",
            nameBn = "আধুনিক ফিনটেক",
            taglineEn = "Crisp geometric legibility for balances & dense ledgers",
            taglineBn = "ব্যালেন্স ও লেনদেন তালিকার জন্য পরিষ্কার জ্যামিতিক ফন্ট",
            banglaFamilyLabel = "Hind Siliguri",
            latinFamilyLabel = "Plus Jakarta Sans",
            formatLabel = "Static TTF (bundled locally)",
            weightsLabel = "Regular · Synthetic Medium/Bold",
            isVariableFont = false,
            scriptsSupported = "EN · BN · ০–৯ · ৳",
            licenseLabel = "SIL OFL 1.1",
            licenseVerified = true,
            licenseNoteEn = "Bundled locally via Google Fonts under SIL Open Font License 1.1. Safe for commercial distribution.",
            licenseNoteBn = "SIL Open Font License 1.1-এর অধীনে Google Fonts থেকে লোকালভাবে যুক্ত।",
            fallbackLabel = "Inter 4-weight symbol fallback",
            requiresRewardUnlock = true,
            sourceLabel = "Google Fonts",
            pair = HisabFontPair(
                id = HisabFontId.MODERN_BENGALI,
                banglaFamily = HindSiliguriFontFamily,
                latinFamily = PlusJakartaSansFontFamily,
                fallbackFamily = SymbolFallbackFontFamily,
                scaleBoostBn = 1.02f,
            ),
        ),
        HisabFontCollectionSpec(
            id = HisabFontId.FINTECH_GEOMETRIC,
            nameEn = "Tabular Grotesk",
            nameBn = "গ্রোটেস্ক নিউমেরিক",
            taglineEn = "Bold neo-grotesk numerals built for analytics & KPI cards",
            taglineBn = "বিশ্লেষণ ও চার্টের সংখ্যার জন্য আধুনিক গ্রোটেস্ক স্টাইল",
            banglaFamilyLabel = "Hind Siliguri",
            latinFamilyLabel = "Space Grotesk",
            formatLabel = "Static TTF (bundled locally)",
            weightsLabel = "Regular · Synthetic Medium/Bold",
            isVariableFont = false,
            scriptsSupported = "EN · BN · ০–৯ · ৳",
            licenseLabel = "SIL OFL 1.1",
            licenseVerified = true,
            licenseNoteEn = "Bundled locally via Google Fonts under SIL Open Font License 1.1.",
            licenseNoteBn = "SIL OFL 1.1 লাইসেন্সপ্রাপ্ত Google Fonts।",
            fallbackLabel = "Inter 4-weight symbol fallback",
            requiresRewardUnlock = true,
            sourceLabel = "Google Fonts",
            pair = HisabFontPair(
                id = HisabFontId.FINTECH_GEOMETRIC,
                banglaFamily = HindSiliguriFontFamily,
                latinFamily = SpaceGroteskFontFamily,
                fallbackFamily = SymbolFallbackFontFamily,
                scaleBoostBn = 1.02f,
            ),
        ),
        HisabFontCollectionSpec(
            id = HisabFontId.EDITORIAL_MINIMAL,
            nameEn = "Editorial Calm",
            nameBn = "এডিটোরিয়াল শান্ত",
            taglineEn = "Balanced neutral pairing ideal for journaling & long reads",
            taglineBn = "ডায়েরি ও দীর্ঘ লেখার জন্য আরামদায়ক ও মার্জিত ফন্ট",
            banglaFamilyLabel = "Noto Sans Bengali (4w)",
            latinFamilyLabel = "DM Sans",
            formatLabel = "Static TTF (4w BN / 1w EN)",
            weightsLabel = "BN: 400–700 · EN: Regular",
            isVariableFont = false,
            scriptsSupported = "EN · BN · ০–৯ · ৳",
            licenseLabel = "SIL OFL 1.1",
            licenseVerified = true,
            licenseNoteEn = "Bundled under SIL Open Font License 1.1 with real 4-weight Noto Sans Bengali from the Hisab repo.",
            licenseNoteBn = "SIL OFL 1.1 লাইসেন্সপ্রাপ্ত ও ৪-ওয়েট নোটো স্যান্স বাংলাযুক্ত।",
            fallbackLabel = "Inter 4-weight symbol fallback",
            requiresRewardUnlock = true,
            sourceLabel = "GitHub + Google Fonts",
            pair = HisabFontPair(
                id = HisabFontId.EDITORIAL_MINIMAL,
                banglaFamily = NotoSansBengaliFontFamily,
                latinFamily = DmSansFontFamily,
                fallbackFamily = SymbolFallbackFontFamily,
                scaleBoostBn = 1.00f,
            ),
        ),
        HisabFontCollectionSpec(
            id = HisabFontId.TILLANA_JOURNAL,
            nameEn = "Tillana Journal",
            nameBn = "টিলানা জার্নাল",
            taglineEn = "Expressive hand-lettered 4-weight Latin paired with Noto Bengali",
            taglineBn = "হাতে-লেখা ৪-ওয়েট টিলানা ফন্ট ও নোটো বাংলা",
            banglaFamilyLabel = "Noto Sans Bengali (4w)",
            latinFamilyLabel = "Tillana (4w)",
            formatLabel = "Static TTF (400–700)",
            weightsLabel = "Regular · Medium · SemiBold · Bold",
            isVariableFont = false,
            scriptsSupported = "EN · BN · ০–৯ · ৳ · −",
            licenseLabel = "SIL OFL 1.1",
            licenseVerified = true,
            licenseNoteEn = "Verified from github.com/realsillysyntax/Hisab under SIL OFL 1.1. Bengali falls back cleanly to Noto Sans Bengali.",
            licenseNoteBn = "github.com/realsillysyntax/Hisab থেকে SIL OFL 1.1 যাচাইকৃত।",
            fallbackLabel = "Noto Sans Bengali + Inter",
            requiresRewardUnlock = true,
            sourceLabel = "GitHub Repo",
            pair = HisabFontPair(
                id = HisabFontId.TILLANA_JOURNAL,
                banglaFamily = NotoSansBengaliFontFamily,
                latinFamily = TillanaFontFamily,
                fallbackFamily = SymbolFallbackFontFamily,
                scaleBoostBn = 1.02f,
            ),
        ),
        HisabFontCollectionSpec(
            id = HisabFontId.ARCHITECTS_NOTE,
            nameEn = "Architects Note",
            nameBn = "আর্কিটেক্টস নোট",
            taglineEn = "Clean drafting notebook style with crisp Bengali companion",
            taglineBn = "নোটবুকের মতো পরিচ্ছন্ন ইংরেজি ও নোটো বাংলা",
            banglaFamilyLabel = "Noto Sans Bengali (4w)",
            latinFamilyLabel = "Architects Daughter",
            formatLabel = "Static TTF (400)",
            weightsLabel = "Regular · Synthetic Bold",
            isVariableFont = false,
            scriptsSupported = "EN · BN · ০–৯ · ৳ · −",
            licenseLabel = "SIL OFL 1.1",
            licenseVerified = true,
            licenseNoteEn = "Verified from github.com/realsillysyntax/Hisab (Kimberly Geswein · SIL OFL 1.1).",
            licenseNoteBn = "github.com/realsillysyntax/Hisab থেকে SIL OFL 1.1 যাচাইকৃত।",
            fallbackLabel = "Noto Sans Bengali + Inter",
            requiresRewardUnlock = true,
            sourceLabel = "GitHub Repo",
            pair = HisabFontPair(
                id = HisabFontId.ARCHITECTS_NOTE,
                banglaFamily = NotoSansBengaliFontFamily,
                latinFamily = ArchitectsDaughterFontFamily,
                fallbackFamily = SymbolFallbackFontFamily,
                scaleBoostBn = 1.02f,
            ),
        ),
        HisabFontCollectionSpec(
            id = HisabFontId.SHORT_STACK,
            nameEn = "Short Stack",
            nameBn = "শর্ট স্ট্যাক",
            taglineEn = "Friendly rounded hand-print ideal for casual tracking",
            taglineBn = "গোলাকার ও প্রাণবন্ত হ্যান্ড-প্রিন্ট স্টাইল",
            banglaFamilyLabel = "Hind Siliguri",
            latinFamilyLabel = "Short Stack",
            formatLabel = "Static OTF (400)",
            weightsLabel = "Regular · Synthetic Bold",
            isVariableFont = false,
            scriptsSupported = "EN · BN · ০–৯ · ৳ · −",
            licenseLabel = "SIL OFL 1.1",
            licenseVerified = true,
            licenseNoteEn = "Verified from github.com/realsillysyntax/Hisab under SIL OFL 1.1.",
            licenseNoteBn = "github.com/realsillysyntax/Hisab থেকে SIL OFL 1.1 যাচাইকৃত।",
            fallbackLabel = "Hind Siliguri + Inter",
            requiresRewardUnlock = true,
            sourceLabel = "GitHub Repo",
            pair = HisabFontPair(
                id = HisabFontId.SHORT_STACK,
                banglaFamily = HindSiliguriFontFamily,
                latinFamily = ShortStackFontFamily,
                fallbackFamily = SymbolFallbackFontFamily,
                scaleBoostBn = 1.02f,
            ),
        ),
        HisabFontCollectionSpec(
            id = HisabFontId.KAVIVANAR_SCRIPT,
            nameEn = "Kavivanar Flow",
            nameBn = "কবিভানার ফ্লো",
            taglineEn = "Warm humanist script for reflective financial notes",
            taglineBn = "ডায়েরি ও ব্যক্তিগত নোটের জন্য কোমল হিউম্যানিস্ট ফন্ট",
            banglaFamilyLabel = "Noto Sans Bengali (4w)",
            latinFamilyLabel = "Kavivanar",
            formatLabel = "Static TTF (400)",
            weightsLabel = "Regular · Synthetic Bold",
            isVariableFont = false,
            scriptsSupported = "EN · BN · ০–৯ · ৳ · −",
            licenseLabel = "SIL OFL 1.1",
            licenseVerified = true,
            licenseNoteEn = "Verified from github.com/realsillysyntax/Hisab under SIL OFL 1.1.",
            licenseNoteBn = "github.com/realsillysyntax/Hisab থেকে SIL OFL 1.1 যাচাইকৃত।",
            fallbackLabel = "Noto Sans Bengali + Inter",
            requiresRewardUnlock = true,
            sourceLabel = "GitHub Repo",
            pair = HisabFontPair(
                id = HisabFontId.KAVIVANAR_SCRIPT,
                banglaFamily = NotoSansBengaliFontFamily,
                latinFamily = KavivanarFontFamily,
                fallbackFamily = SymbolFallbackFontFamily,
                scaleBoostBn = 1.02f,
            ),
        ),
        HisabFontCollectionSpec(
            id = HisabFontId.POMPIERE_DISPLAY,
            nameEn = "Pompiere Taller",
            nameBn = "পম্পিয়ের ডিসপ্লে",
            taglineEn = "Tall airy vintage display numerals for clean dashboards",
            taglineBn = "লম্বা ও পরিচ্ছন্ন ভিনটেজ ডিসপ্লে স্টাইল",
            banglaFamilyLabel = "Hind Siliguri",
            latinFamilyLabel = "Pompiere",
            formatLabel = "Static OTF (400)",
            weightsLabel = "Regular · Synthetic Bold",
            isVariableFont = false,
            scriptsSupported = "EN · BN · ০–৯ · ৳",
            licenseLabel = "SIL OFL 1.1",
            licenseVerified = true,
            licenseNoteEn = "Verified from github.com/realsillysyntax/Hisab (Sorkin Type · SIL OFL 1.1).",
            licenseNoteBn = "github.com/realsillysyntax/Hisab থেকে SIL OFL 1.1 যাচাইকৃত।",
            fallbackLabel = "Hind Siliguri + Inter",
            requiresRewardUnlock = true,
            sourceLabel = "GitHub Repo",
            pair = HisabFontPair(
                id = HisabFontId.POMPIERE_DISPLAY,
                banglaFamily = HindSiliguriFontFamily,
                latinFamily = PompiereFontFamily,
                fallbackFamily = SymbolFallbackFontFamily,
                scaleBoostBn = 1.00f,
            ),
        ),
        HisabFontCollectionSpec(
            id = HisabFontId.HAND_BRUSH,
            nameEn = "Just Another Hand",
            nameBn = "হ্যান্ড ব্রাশ",
            taglineEn = "Compact energetic brush-pen style for quick memos",
            taglineBn = "প্রাণবন্ত ব্রাশ-পেন স্টাইল",
            banglaFamilyLabel = "Noto Sans Bengali (4w)",
            latinFamilyLabel = "Just Another Hand",
            formatLabel = "Static TTF (400)",
            weightsLabel = "Regular · Synthetic Bold",
            isVariableFont = false,
            scriptsSupported = "EN · BN · ০–৯ · ৳ · −",
            licenseLabel = "Apache 2.0",
            licenseVerified = true,
            licenseNoteEn = "Verified from github.com/realsillysyntax/Hisab under Apache License 2.0.",
            licenseNoteBn = "github.com/realsillysyntax/Hisab থেকে Apache License 2.0 যাচাইকৃত।",
            fallbackLabel = "Noto Sans Bengali + Inter",
            requiresRewardUnlock = true,
            sourceLabel = "GitHub Repo",
            pair = HisabFontPair(
                id = HisabFontId.HAND_BRUSH,
                banglaFamily = NotoSansBengaliFontFamily,
                latinFamily = JustAnotherHandFontFamily,
                fallbackFamily = SymbolFallbackFontFamily,
                scaleBoostBn = 1.02f,
            ),
        ),
        HisabFontCollectionSpec(
            id = HisabFontId.REDRESSED_CLASSIC,
            nameEn = "Redressed Serif",
            nameBn = "রিড্রেসড স্ক্রিপ্ট",
            taglineEn = "Refined medium-weight script balancing editorial warmth",
            taglineBn = "মার্জিত ও উষ্ণ এডিটোরিয়াল স্ক্রিপ্ট",
            banglaFamilyLabel = "Noto Sans Bengali (4w)",
            latinFamilyLabel = "Redressed",
            formatLabel = "Static TTF (400)",
            weightsLabel = "Regular · Synthetic Bold",
            isVariableFont = false,
            scriptsSupported = "EN · BN · ০–৯ · ৳ · −",
            licenseLabel = "Apache 2.0",
            licenseVerified = true,
            licenseNoteEn = "Verified from github.com/realsillysyntax/Hisab under Apache License 2.0.",
            licenseNoteBn = "github.com/realsillysyntax/Hisab থেকে Apache License 2.0 যাচাইকৃত।",
            fallbackLabel = "Noto Sans Bengali + Inter",
            requiresRewardUnlock = true,
            sourceLabel = "GitHub Repo",
            pair = HisabFontPair(
                id = HisabFontId.REDRESSED_CLASSIC,
                banglaFamily = NotoSansBengaliFontFamily,
                latinFamily = RedressedFontFamily,
                fallbackFamily = SymbolFallbackFontFamily,
                scaleBoostBn = 1.02f,
            ),
        ),
    )

    fun specFor(id: HisabFontId): HisabFontCollectionSpec =
        all.firstOrNull { it.id == id } ?: all.first()

    fun pairFor(id: HisabFontId): HisabFontPair = specFor(id).pair
}
