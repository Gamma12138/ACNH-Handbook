package com.devil.acnhandbook

import android.app.LocaleManager
import android.content.Context
import android.content.res.Configuration
import android.content.res.Resources
import android.os.Build
import android.os.LocaleList
import androidx.core.content.edit
import com.devil.acnhandbook.domain.save.IslandersSave
import com.devil.acnhandbook.domain.save.SaveErrorCode
import com.devil.acnhandbook.domain.save.SaveField
import com.devil.acnhandbook.domain.save.SaveFormatException
import com.devil.acnhandbook.model.AppLanguage
import java.util.Locale

/**
 * Coordinates Android 13+ platform [LocaleManager] Per-App Language with a synchronous pre-API-33
 * fallback so both Compose resources, home-screen Glance widgets, and official JSON catalog
 * overlays stay in lockstep across all four supported locales.
 */
object AppLocaleManager {
    private const val PREF_NAME = "acnh_locale_pref"
    private const val KEY_LANGUAGE_WIRE = "language_wire"

    fun readStoredLanguage(context: Context): AppLanguage {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val localeManager = context.getSystemService(LocaleManager::class.java)
            val appLocales = localeManager?.applicationLocales
            if (appLocales != null) {
                if (appLocales.isEmpty) return AppLanguage.System
                return AppLanguage.fromLanguageTag(appLocales[0].toLanguageTag())
            }
        }
        val wire = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
            .getString(KEY_LANGUAGE_WIRE, null)
        return AppLanguage.fromWire(wire)
    }

    fun applyLanguage(context: Context, language: AppLanguage): Boolean {
        context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE).edit {
            putString(KEY_LANGUAGE_WIRE, language.wire)
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val localeManager = context.getSystemService(LocaleManager::class.java)
            if (localeManager != null) {
                val target = language.languageTag?.let { LocaleList.forLanguageTags(it) }
                    ?: LocaleList.getEmptyLocaleList()
                if (localeManager.applicationLocales != target) {
                    localeManager.applicationLocales = target
                }
                return false
            }
        }
        return true
    }

    fun systemLocale(): Locale {
        val locales = Resources.getSystem().configuration.locales
        return if (!locales.isEmpty) locales[0] else Locale.getDefault()
    }

    fun wrapBaseContext(base: Context): Context {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) return base
        val wire = base.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
            .getString(KEY_LANGUAGE_WIRE, null)
        val language = AppLanguage.fromWire(wire)
        val tag = language.languageTag
        if (tag == null) {
            Locale.setDefault(systemLocale())
            return base
        }
        val locale = Locale.forLanguageTag(tag)
        Locale.setDefault(locale)
        val config = Configuration(base.resources.configuration)
        config.setLocale(locale)
        config.setLocales(LocaleList(locale))
        return base.createConfigurationContext(config)
    }

    fun currentLocale(context: Context): Locale {
        val locales = context.resources.configuration.locales
        return if (!locales.isEmpty) locales[0] else systemLocale()
    }

    fun resolveOverlayKey(context: Context, language: AppLanguage? = null): String {
        val explicit = language?.overlayKey
        if (explicit != null) return explicit
        return AppLanguage.resolveOverlayKey(currentLocale(context))
    }

    fun localizedWidgetContext(context: Context): Context {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val localeManager = context.getSystemService(LocaleManager::class.java)
            val appLocales = localeManager?.applicationLocales
            if (appLocales != null && !appLocales.isEmpty) {
                val locale = appLocales[0]
                val config = Configuration(context.resources.configuration)
                config.setLocale(locale)
                config.setLocales(LocaleList(locale))
                return context.createConfigurationContext(config)
            }
            return context
        }
        val wire = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
            .getString(KEY_LANGUAGE_WIRE, null)
        val tag = AppLanguage.fromWire(wire).languageTag ?: return context
        val locale = Locale.forLanguageTag(tag)
        val config = Configuration(context.resources.configuration)
        config.setLocale(locale)
        config.setLocales(LocaleList(locale))
        return context.createConfigurationContext(config)
    }

    fun formatSaveFormatError(context: Context, error: SaveFormatException): String {
        return when (error.code) {
            SaveErrorCode.InvalidMuseum -> context.getString(R.string.err_save_invalid_museum)
            SaveErrorCode.UnsupportedMuseumVersion ->
                context.getString(R.string.err_save_unsupported_museum_version, error.version ?: -1)
            SaveErrorCode.InvalidMusic -> context.getString(R.string.err_save_invalid_music)
            SaveErrorCode.UnsupportedMusicVersion ->
                context.getString(R.string.err_save_unsupported_music_version, error.version ?: -1)
            SaveErrorCode.InvalidIslanders -> context.getString(R.string.err_save_invalid_islanders)
            SaveErrorCode.UnsupportedIslandersVersion ->
                context.getString(R.string.err_save_unsupported_islanders_version, error.version ?: -1)
            SaveErrorCode.TooManyResidents ->
                context.getString(R.string.err_save_too_many_residents, IslandersSave.MAX_RESIDENTS)
            SaveErrorCode.MissingTrack -> {
                val track = fieldLabel(context, error.field)
                context.getString(R.string.err_save_missing_track, track)
            }
            SaveErrorCode.InvalidCooking -> context.getString(R.string.err_save_invalid_cooking)
            SaveErrorCode.UnsupportedCookingVersion ->
                context.getString(R.string.err_save_unsupported_cooking_version, error.version ?: -1)
            SaveErrorCode.InvalidFlowers -> context.getString(R.string.err_save_invalid_flowers)
            SaveErrorCode.UnsupportedFlowersVersion ->
                context.getString(R.string.err_save_unsupported_flowers_version, error.version ?: -1)
            SaveErrorCode.InvalidTurnips -> context.getString(R.string.err_save_invalid_turnips)
            SaveErrorCode.UnsupportedTurnipsVersion ->
                context.getString(R.string.err_save_unsupported_turnips_version, error.version ?: -1)
            SaveErrorCode.InvalidBirthday -> context.getString(R.string.err_save_invalid_birthday)
            SaveErrorCode.UnsupportedBirthdayVersion ->
                context.getString(R.string.err_save_unsupported_birthday_version, error.version ?: -1)
            SaveErrorCode.InvalidFullBackup -> context.getString(R.string.err_save_invalid_full)
            SaveErrorCode.UnsupportedFullBackupVersion ->
                context.getString(R.string.err_save_unsupported_full_version, error.version ?: -1)
            SaveErrorCode.InvalidRecordList -> context.getString(R.string.err_save_invalid_record_list)
            SaveErrorCode.InvalidIds -> {
                val field = fieldLabel(context, error.field)
                context.getString(R.string.err_save_invalid_ids, field)
            }
        }
    }

    private fun fieldLabel(context: Context, field: SaveField?): String = when (field) {
        SaveField.Critters -> context.getString(R.string.save_field_critters)
        SaveField.Artworks -> context.getString(R.string.save_field_artworks)
        SaveField.Fossils -> context.getString(R.string.save_field_fossils)
        SaveField.Songs -> context.getString(R.string.save_field_songs)
        SaveField.Residents -> context.getString(R.string.save_field_residents)
        SaveField.VillagersMet -> context.getString(R.string.save_field_villagers_met)
        SaveField.VillagersPhotos -> context.getString(R.string.save_field_villagers_photos)
        SaveField.NpcsMet -> context.getString(R.string.save_field_npcs_met)
        SaveField.NpcsPhotos -> context.getString(R.string.save_field_npcs_photos)
        SaveField.ArchiveMet -> context.getString(R.string.save_field_archive_met)
        SaveField.ArchivePhotos -> context.getString(R.string.save_field_archive_photos)
        SaveField.Recipes -> context.getString(R.string.save_field_recipes)
        SaveField.MetTrack -> context.getString(R.string.save_field_met_track)
        SaveField.PhotosTrack -> context.getString(R.string.save_field_photos_track)
        null -> ""
    }
}
