package com.devil.acnhandbook.designsystem

/**
 * Minimal, stable semantics test tags shared across `:core:designsystem`, `:app`, `:feature:*`,
 * and instrumented E2E suites so tests do not collide on localized display copy or style-specific
 * widget structures (Material Design 3 vs Miuix).
 */
object AcnhTestTags {
    fun navTab(route: String): String = "nav_tab_$route"

    const val TOP_BAR_HELP = "top_bar_help"
    const val TOP_BAR_SETTINGS = "top_bar_settings"
    const val SETTINGS_BACK = "settings_back"
    const val SETTINGS_LIST = "settings_list"
    const val SETTINGS_SNACKBAR = "settings_snackbar"
    const val SETTINGS_BIRTHDAY_ACTION = "settings_birthday_action"
    const val SETTINGS_ORDINANCE_ACTION = "settings_ordinance_action"
    const val SETTINGS_LANGUAGE_ACTION = "settings_language_action"
    const val SETTINGS_DYNAMIC_COLOR = "settings_dynamic_color"
    const val SETTINGS_RESET_BUTTON = "settings_reset_button"

    fun settingsStyleOption(wire: String): String = "settings_style_$wire"
    fun settingsLanguageOption(wire: String): String = "settings_language_$wire"
    fun settingsOrdinanceOption(wire: String): String = "settings_ordinance_$wire"

    const val SEARCH_FIELD = "search_field"
    const val SEARCH_CLEAR = "search_clear"
    const val BATCH_BAR = "batch_bar"
    const val BATCH_SELECT_ALL = "batch_select_all"
    const val BATCH_EXIT = "batch_exit"

    const val FLOWERS_ROUTES_LIST = "flowers_routes_list"
    const val FLOWERS_CALC_LIST = "flowers_calc_list"
    const val MUSEUM_GRID = "museum_grid"
    const val ISLANDERS_LIST = "islanders_list"
    const val SONGS_GRID = "songs_grid"
    const val COOKING_GRID = "cooking_grid"

    const val SONG_VINYL_TOGGLE = "song_vinyl_toggle"
    const val VILLAGER_FAVORITE_SONG_BUTTON = "villager_favorite_song_button"
    const val RECIPE_PORTION_INC = "recipe_portion_inc"
    const val RECIPE_PORTION_DEC = "recipe_portion_dec"
    const val TURNIP_SUNDAY_INPUT = "turnip_sunday_input"

    fun turnipSlotInput(index: Int): String = "turnip_slot_$index"
}
