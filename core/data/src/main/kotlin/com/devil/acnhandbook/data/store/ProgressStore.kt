package com.devil.acnhandbook.data.store

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.core.handlers.ReplaceFileCorruptionHandler
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore

const val PROGRESS_STORE_NAME = "acnh_progress"

val Context.progressDataStore: DataStore<Preferences> by preferencesDataStore(
    name = PROGRESS_STORE_NAME,
    corruptionHandler = ReplaceFileCorruptionHandler { emptyPreferences() },
)

/**
 * The four synced progress keys plus UI helper preferences. Progress values are JSON strings in
 * the format the web handbook writes to localStorage, keeping backups interchangeable.
 */
object ProgressKeys {
    val museum = stringPreferencesKey("museum")
    val songs = stringPreferencesKey("songs")
    val islanders = stringPreferencesKey("islanders")
    val cooking = stringPreferencesKey("cooking")
    val flowers = stringPreferencesKey("flowers")
    val turnips = stringPreferencesKey("turnips")
    val birthday = stringPreferencesKey("birthday")
    val friendshipMeter = intPreferencesKey("friendship_meter")
    val themeColorMode = stringPreferencesKey("theme_color_mode")
    val appDesignStyle = stringPreferencesKey("app_design_style")
    val dynamicColor = booleanPreferencesKey("dynamic_color")
    val appLanguage = stringPreferencesKey("app_language")
    val islandOrdinance = stringPreferencesKey("island_ordinance")
    val islandRating = stringPreferencesKey("island_rating")
}
