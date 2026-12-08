package com.devil.acnhandbook.model

import java.util.Locale

/**
 * User-selected appearance polarity stored in local preferences.
 */
enum class ThemeColorMode(val wire: String) {
    System("system"),
    Light("light"),
    Dark("dark"),
    ;

    companion object {
        fun fromWire(value: String?): ThemeColorMode =
            entries.firstOrNull { it.wire == value } ?: System
    }
}

/**
 * Selectable UI design language identifier. [Material3] is built-in by default; [Miuix] reserves a
 * formal extension hook for mounting an external Miuix theme/component adapter.
 */
enum class AppDesignStyle(val wire: String) {
    Material3("md3"),
    Miuix("miuix"),
    ;

    companion object {
        fun fromWire(value: String?): AppDesignStyle =
            entries.firstOrNull { it.wire == value } ?: Material3
    }
}

/**
 * Selectable app display language synchronized with Android Per-App Language (`localeConfig`) and
 * bundled official Nintendo content overlays (`assets/content/i18n/<overlayKey>.json`).
 */
enum class AppLanguage(
    val wire: String,
    val languageTag: String?,
    val overlayKey: String?,
) {
    System("system", null, null),
    ZhHans("zh-Hans", "zh-CN", "zh-Hans"),
    ZhHant("zh-Hant", "zh-TW", "zh-Hant"),
    Japanese("ja", "ja", "ja"),
    English("en", "en", "en"),
    ;

    companion object {
        fun fromWire(value: String?): AppLanguage =
            entries.firstOrNull { it.wire == value } ?: System

        fun fromLanguageTag(tag: String?): AppLanguage {
            if (tag.isNullOrBlank()) return System
            val locale = Locale.forLanguageTag(tag)
            return when (resolveOverlayKey(locale)) {
                "zh-Hans" -> ZhHans
                "zh-Hant" -> ZhHant
                "ja" -> Japanese
                else -> English
            }
        }

        fun resolveOverlayKey(locale: Locale = Locale.getDefault()): String {
            val lang = locale.language.lowercase(Locale.ROOT)
            if (lang == "ja") return "ja"
            if (lang == "zh") {
                val script = locale.script
                val country = locale.country.uppercase(Locale.ROOT)
                val isTraditional = script.equals("Hant", ignoreCase = true) ||
                    country == "TW" || country == "HK" || country == "MO"
                return if (isTraditional) "zh-Hant" else "zh-Hans"
            }
            return "en"
        }
    }
}

/**
 * Active Animal Crossing: New Horizons 2.0 island ordinance chosen via Resident Services.
 * [scheduleOffsetHours] shifts villager wake/sleep schedules (-1 for Early Bird, +1 for Night Owl).
 */
enum class IslandOrdinance(
    val wire: String,
    val scheduleOffsetHours: Int,
) {
    None("none", 0),
    EarlyBird("early_bird", -1),
    NightOwl("night_owl", 1),
    BeautifulIsland("beautiful", 0),
    BellBoom("bell_boom", 0),
    ;

    /** Applies the +20% Bell Boom sell/buy multiplier when active; otherwise returns [baseBells]. */
    fun applyBellPrice(baseBells: Int): Int =
        if (this == BellBoom) kotlin.math.round(baseBells * 1.2).toInt() else baseBells

    companion object {
        fun fromWire(value: String?): IslandOrdinance =
            entries.firstOrNull { it.wire == value } ?: None
    }
}
