package com.devil.acnhandbook.data.store

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore

const val PROGRESS_STORE_NAME = "acnh_progress"

val Context.progressDataStore: DataStore<Preferences> by preferencesDataStore(name = PROGRESS_STORE_NAME)

/**
 * The four progress keys. Values are JSON strings in exactly the format the web handbook writes to
 * localStorage, so backups stay interchangeable in both directions.
 */
object ProgressKeys {
    val museum = stringPreferencesKey("museum")
    val songs = stringPreferencesKey("songs")
    val islanders = stringPreferencesKey("islanders")
    val birthday = stringPreferencesKey("birthday")
}
