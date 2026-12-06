package com.devil.acnhandbook.model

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
