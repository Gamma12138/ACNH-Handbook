package com.devil.acnhandbook.data.store

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import com.devil.acnhandbook.domain.islanders.IslandRatingCalculator
import com.devil.acnhandbook.domain.islanders.IslandRatingInput
import com.devil.acnhandbook.domain.islanders.IslandRatingInputCodec
import com.devil.acnhandbook.domain.save.BirthdaySave
import com.devil.acnhandbook.domain.save.BirthdaySaveCodec
import com.devil.acnhandbook.domain.save.CookingSave
import com.devil.acnhandbook.domain.save.CookingSaveCodec
import com.devil.acnhandbook.domain.save.FlowerProgressSave
import com.devil.acnhandbook.domain.save.FlowerProgressSaveCodec
import com.devil.acnhandbook.domain.save.FullBackupBundle
import com.devil.acnhandbook.domain.save.FullBackupCodec
import com.devil.acnhandbook.domain.save.IslandersSave
import com.devil.acnhandbook.domain.save.IslandersSaveCodec
import com.devil.acnhandbook.domain.save.KnownIds
import com.devil.acnhandbook.domain.save.MuseumSave
import com.devil.acnhandbook.domain.save.MuseumSaveCodec
import com.devil.acnhandbook.domain.save.MusicSave
import com.devil.acnhandbook.domain.save.MusicSaveCodec
import com.devil.acnhandbook.domain.save.TurnipWeekSave
import com.devil.acnhandbook.domain.save.TurnipWeekSaveCodec
import com.devil.acnhandbook.model.AppDesignStyle
import com.devil.acnhandbook.model.AppLanguage
import com.devil.acnhandbook.model.IslandOrdinance
import com.devil.acnhandbook.model.ThemeColorMode
import java.io.IOException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

/**
 * Progress storage on top of DataStore. Every write is atomic and every read falls back to an empty
 * save when the stored JSON is unreadable, so a corrupt entry never prevents the app from opening.
 */
class ProgressRepository(
    private val dataStore: DataStore<Preferences>,
    private val knownIds: suspend () -> KnownIds,
    private val decodeDispatcher: CoroutineDispatcher? = null,
) {
    private val preferences = dataStore.data
        .catch { cause ->
            if (cause is IOException) emit(emptyPreferences()) else throw cause
        }

    val museum: Flow<MuseumSave> = decoded(ProgressKeys.museum, MuseumSave.empty()) { text ->
        MuseumSaveCodec.parse(text, knownIds(), lenientIds = true)
    }

    val songs: Flow<MusicSave> = decoded(ProgressKeys.songs, MusicSave.empty()) { text ->
        MusicSaveCodec.parse(text, knownIds(), lenientIds = true)
    }

    val islanders: Flow<IslandersSave> = decoded(ProgressKeys.islanders, IslandersSave.empty()) { text ->
        IslandersSaveCodec.parse(text, knownIds(), lenientIds = true)
    }

    val cooking: Flow<CookingSave> = decoded(ProgressKeys.cooking, CookingSave.empty()) { text ->
        CookingSaveCodec.parse(text, knownIds(), lenientIds = true)
    }

    val flowerProgress: Flow<FlowerProgressSave> = decoded(ProgressKeys.flowers, FlowerProgressSave.empty()) { text ->
        FlowerProgressSaveCodec.parse(text)
    }

    val turnipWeek: Flow<TurnipWeekSave> = decoded(ProgressKeys.turnips, TurnipWeekSave.empty()) { text ->
        TurnipWeekSaveCodec.parse(text)
    }

    /** Null when the player never set a birthday. */
    val birthday: Flow<BirthdaySave?> = preferences
        .map { it[ProgressKeys.birthday] }
        .distinctUntilChanged()
        .map { raw ->
            if (raw == null) return@map null
            try {
                BirthdaySaveCodec.parse(raw)
            } catch (e: CancellationException) {
                throw e
            } catch (_: Throwable) {
                null
            }
        }

    /** Last simulated villager friendship score (0..255), defaulting to the photo threshold 150. */
    val friendshipMeterScore: Flow<Int> = preferences
        .map { (it[ProgressKeys.friendshipMeter] ?: DEFAULT_FRIENDSHIP_METER_SCORE).coerceIn(0, 255) }
        .distinctUntilChanged()

    val themeColorMode: Flow<ThemeColorMode> = preferences
        .map { ThemeColorMode.fromWire(it[ProgressKeys.themeColorMode]) }
        .distinctUntilChanged()

    val appDesignStyle: Flow<AppDesignStyle> = preferences
        .map { AppDesignStyle.fromWire(it[ProgressKeys.appDesignStyle]) }
        .distinctUntilChanged()

    val dynamicColor: Flow<Boolean> = preferences
        .map { it[ProgressKeys.dynamicColor] ?: false }
        .distinctUntilChanged()

    val appLanguage: Flow<AppLanguage> = preferences
        .map { AppLanguage.fromWire(it[ProgressKeys.appLanguage]) }
        .distinctUntilChanged()

    val islandOrdinance: Flow<IslandOrdinance> = preferences
        .map { IslandOrdinance.fromWire(it[ProgressKeys.islandOrdinance]) }
        .distinctUntilChanged()

    val islandRating: Flow<IslandRatingInput> = preferences
        .map { it[ProgressKeys.islandRating] }
        .distinctUntilChanged()
        .map { raw ->
            raw?.let { IslandRatingInputCodec.parseOrNull(it) } ?: IslandRatingCalculator.presetThreeStar()
        }

    suspend fun updateMuseum(transform: (MuseumSave) -> MuseumSave) {
        val known = knownIds()
        dataStore.edit { prefs ->
            val raw = prefs[ProgressKeys.museum]
            val current = raw?.let {
                try {
                    MuseumSaveCodec.parse(it, known, lenientIds = true)
                } catch (_: Throwable) {
                    MuseumSave.empty()
                }
            } ?: MuseumSave.empty()
            val updated = transform(current)
            val encoded = MuseumSaveCodec.encode(updated)
            MuseumSaveCodec.parse(encoded, known)
            prefs[ProgressKeys.museum] = encoded
        }
    }

    suspend fun saveMuseum(save: MuseumSave) {
        val encoded = MuseumSaveCodec.encode(save)
        MuseumSaveCodec.parse(encoded, knownIds())
        dataStore.edit { it[ProgressKeys.museum] = encoded }
    }

    suspend fun updateSongs(transform: (MusicSave) -> MusicSave) {
        val known = knownIds()
        dataStore.edit { prefs ->
            val raw = prefs[ProgressKeys.songs]
            val current = raw?.let {
                try {
                    MusicSaveCodec.parse(it, known, lenientIds = true)
                } catch (_: Throwable) {
                    MusicSave.empty()
                }
            } ?: MusicSave.empty()
            val encoded = MusicSaveCodec.encode(transform(current))
            MusicSaveCodec.parse(encoded, known)
            prefs[ProgressKeys.songs] = encoded
        }
    }

    suspend fun saveSongs(save: MusicSave) {
        val encoded = MusicSaveCodec.encode(save)
        MusicSaveCodec.parse(encoded, knownIds())
        dataStore.edit { it[ProgressKeys.songs] = encoded }
    }

    suspend fun updateIslanders(transform: (IslandersSave) -> IslandersSave) {
        val known = knownIds()
        dataStore.edit { prefs ->
            val raw = prefs[ProgressKeys.islanders]
            val current = raw?.let {
                try {
                    IslandersSaveCodec.parse(it, known, lenientIds = true)
                } catch (_: Throwable) {
                    IslandersSave.empty()
                }
            } ?: IslandersSave.empty()
            val encoded = IslandersSaveCodec.encode(transform(current))
            IslandersSaveCodec.parse(encoded, known)
            prefs[ProgressKeys.islanders] = encoded
        }
    }

    suspend fun saveIslanders(save: IslandersSave) {
        val encoded = IslandersSaveCodec.encode(save)
        IslandersSaveCodec.parse(encoded, knownIds())
        dataStore.edit { it[ProgressKeys.islanders] = encoded }
    }

    suspend fun updateCooking(transform: (CookingSave) -> CookingSave) {
        val known = knownIds()
        dataStore.edit { prefs ->
            val raw = prefs[ProgressKeys.cooking]
            val current = raw?.let {
                try {
                    CookingSaveCodec.parse(it, known, lenientIds = true)
                } catch (_: Throwable) {
                    CookingSave.empty()
                }
            } ?: CookingSave.empty()
            val encoded = CookingSaveCodec.encode(transform(current))
            CookingSaveCodec.parse(encoded, known)
            prefs[ProgressKeys.cooking] = encoded
        }
    }

    suspend fun saveCooking(save: CookingSave) {
        val encoded = CookingSaveCodec.encode(save)
        CookingSaveCodec.parse(encoded, knownIds())
        dataStore.edit { it[ProgressKeys.cooking] = encoded }
    }

    suspend fun updateFlowerProgress(transform: (FlowerProgressSave) -> FlowerProgressSave) {
        dataStore.edit { prefs ->
            val raw = prefs[ProgressKeys.flowers]
            val current = raw?.let {
                try {
                    FlowerProgressSaveCodec.parse(it)
                } catch (_: Throwable) {
                    FlowerProgressSave.empty()
                }
            } ?: FlowerProgressSave.empty()
            prefs[ProgressKeys.flowers] = FlowerProgressSaveCodec.encode(transform(current))
        }
    }

    suspend fun updateTurnipWeek(transform: (TurnipWeekSave) -> TurnipWeekSave) {
        dataStore.edit { prefs ->
            val raw = prefs[ProgressKeys.turnips]
            val current = raw?.let {
                try {
                    TurnipWeekSaveCodec.parse(it)
                } catch (_: Throwable) {
                    TurnipWeekSave.empty()
                }
            } ?: TurnipWeekSave.empty()
            prefs[ProgressKeys.turnips] = TurnipWeekSaveCodec.encode(transform(current))
        }
    }

    suspend fun saveBirthday(save: BirthdaySave) {
        require(BirthdaySaveCodec.isValidBirthday(save.month, save.day)) {
            "Invalid birthday: ${save.month}/${save.day}"
        }
        dataStore.edit { it[ProgressKeys.birthday] = BirthdaySaveCodec.encode(save) }
    }

    suspend fun clearBirthday() {
        dataStore.edit { it.remove(ProgressKeys.birthday) }
    }

    suspend fun saveFriendshipMeterScore(score: Int) {
        val clamped = score.coerceIn(0, 255)
        dataStore.edit { it[ProgressKeys.friendshipMeter] = clamped }
    }

    suspend fun saveThemeColorMode(mode: ThemeColorMode) {
        dataStore.edit { it[ProgressKeys.themeColorMode] = mode.wire }
    }

    suspend fun saveAppDesignStyle(style: AppDesignStyle) {
        dataStore.edit { it[ProgressKeys.appDesignStyle] = style.wire }
    }

    suspend fun saveDynamicColor(enabled: Boolean) {
        dataStore.edit { it[ProgressKeys.dynamicColor] = enabled }
    }

    suspend fun saveAppLanguage(language: AppLanguage) {
        dataStore.edit { it[ProgressKeys.appLanguage] = language.wire }
    }

    suspend fun saveIslandOrdinance(ordinance: IslandOrdinance) {
        dataStore.edit { it[ProgressKeys.islandOrdinance] = ordinance.wire }
    }

    suspend fun saveIslandRating(input: IslandRatingInput) {
        dataStore.edit { it[ProgressKeys.islandRating] = IslandRatingInputCodec.encode(input) }
    }

    /** Clears all island & collection progress ("Start Over") while keeping theme preferences. */
    suspend fun clearAllProgress() {
        dataStore.edit { prefs ->
            prefs.remove(ProgressKeys.museum)
            prefs.remove(ProgressKeys.songs)
            prefs.remove(ProgressKeys.islanders)
            prefs.remove(ProgressKeys.cooking)
            prefs.remove(ProgressKeys.flowers)
            prefs.remove(ProgressKeys.turnips)
            prefs.remove(ProgressKeys.birthday)
            prefs.remove(ProgressKeys.friendshipMeter)
            prefs.remove(ProgressKeys.islandOrdinance)
            prefs.remove(ProgressKeys.islandRating)
        }
    }

    suspend fun parseMuseumImport(text: String): MuseumSave = MuseumSaveCodec.parse(text, knownIds())
    suspend fun parseSongsImport(text: String): MusicSave = MusicSaveCodec.parse(text, knownIds())
    suspend fun parseIslandersImport(text: String): IslandersSave = IslandersSaveCodec.parse(text, knownIds())
    suspend fun parseCookingImport(text: String): CookingSave = CookingSaveCodec.parse(text, knownIds())
    fun parseBirthdayImport(text: String): BirthdaySave = BirthdaySaveCodec.parse(text)
    suspend fun parseFullBundleImport(text: String): FullBackupBundle = FullBackupCodec.parse(text, knownIds())

    /** Import path: validates the raw backup text, then replaces the whole module atomically. */
    suspend fun importMuseum(text: String) {
        val parsed = MuseumSaveCodec.parse(text, knownIds())
        dataStore.edit { it[ProgressKeys.museum] = MuseumSaveCodec.encode(parsed) }
    }

    suspend fun importSongs(text: String) {
        val parsed = MusicSaveCodec.parse(text, knownIds())
        dataStore.edit { it[ProgressKeys.songs] = MusicSaveCodec.encode(parsed) }
    }

    suspend fun importIslanders(text: String) {
        val parsed = IslandersSaveCodec.parse(text, knownIds())
        dataStore.edit { it[ProgressKeys.islanders] = IslandersSaveCodec.encode(parsed) }
    }

    suspend fun importCooking(text: String) {
        val parsed = CookingSaveCodec.parse(text, knownIds())
        dataStore.edit { it[ProgressKeys.cooking] = CookingSaveCodec.encode(parsed) }
    }

    suspend fun importBirthday(text: String) {
        val parsed = BirthdaySaveCodec.parse(text)
        dataStore.edit { it[ProgressKeys.birthday] = BirthdaySaveCodec.encode(parsed) }
    }

    suspend fun exportFullBundle(): String = runOnDecode {
        val snapshot = preferences.first()
        val known = knownIds()
        val bundle = FullBackupBundle(
            islandRating = snapshot[ProgressKeys.islandRating]?.let(IslandRatingInputCodec::parseOrNull)
                ?: IslandRatingCalculator.presetThreeStar(),
            friendshipMeter = (snapshot[ProgressKeys.friendshipMeter] ?: DEFAULT_FRIENDSHIP_METER_SCORE).coerceIn(0, 255),
            islandOrdinance = IslandOrdinance.fromWire(snapshot[ProgressKeys.islandOrdinance]),
            museum = decodeOrDefault(snapshot[ProgressKeys.museum], MuseumSave.empty()) {
                MuseumSaveCodec.parse(it, known, lenientIds = true)
            },
            songs = decodeOrDefault(snapshot[ProgressKeys.songs], MusicSave.empty()) {
                MusicSaveCodec.parse(it, known, lenientIds = true)
            },
            islanders = decodeOrDefault(snapshot[ProgressKeys.islanders], IslandersSave.empty()) {
                IslandersSaveCodec.parse(it, known, lenientIds = true)
            },
            cooking = decodeOrDefault(snapshot[ProgressKeys.cooking], CookingSave.empty()) {
                CookingSaveCodec.parse(it, known, lenientIds = true)
            },
            flowers = decodeOrDefault(snapshot[ProgressKeys.flowers], FlowerProgressSave.empty()) {
                FlowerProgressSaveCodec.parse(it)
            },
            turnips = decodeOrDefault(snapshot[ProgressKeys.turnips], TurnipWeekSave.empty()) {
                TurnipWeekSaveCodec.parse(it)
            },
            birthday = decodeOrDefault(snapshot[ProgressKeys.birthday], null) {
                BirthdaySaveCodec.parse(it)
            },
        )
        FullBackupCodec.encode(bundle)
    }

    suspend fun importFullBundle(text: String) {
        val (bundle, encoded) = runOnDecode {
            val parsed = FullBackupCodec.parse(text, knownIds())
            parsed to EncodedFullBundle(
                museum = MuseumSaveCodec.encode(parsed.museum),
                songs = MusicSaveCodec.encode(parsed.songs),
                islanders = IslandersSaveCodec.encode(parsed.islanders),
                cooking = CookingSaveCodec.encode(parsed.cooking),
                flowers = parsed.flowers?.let { FlowerProgressSaveCodec.encode(it) },
                turnips = parsed.turnips?.let { TurnipWeekSaveCodec.encode(it) },
                birthday = parsed.birthday?.let { BirthdaySaveCodec.encode(it) },
            )
        }
        dataStore.edit { prefs ->
            bundle.islandRating?.let { prefs[ProgressKeys.islandRating] = IslandRatingInputCodec.encode(it) }
            bundle.friendshipMeter?.let { prefs[ProgressKeys.friendshipMeter] = it }
            bundle.islandOrdinance?.let { prefs[ProgressKeys.islandOrdinance] = it.wire }
            prefs[ProgressKeys.museum] = encoded.museum
            prefs[ProgressKeys.songs] = encoded.songs
            prefs[ProgressKeys.islanders] = encoded.islanders
            prefs[ProgressKeys.cooking] = encoded.cooking
            if (encoded.flowers != null) {
                prefs[ProgressKeys.flowers] = encoded.flowers
            } else {
                prefs.remove(ProgressKeys.flowers)
            }
            if (encoded.turnips != null) {
                prefs[ProgressKeys.turnips] = encoded.turnips
            } else {
                prefs.remove(ProgressKeys.turnips)
            }
            if (encoded.birthday != null) {
                prefs[ProgressKeys.birthday] = encoded.birthday
            } else {
                prefs.remove(ProgressKeys.birthday)
            }
        }
    }

    /** Exports validated module JSON, falling back to an empty save when stored data is absent or corrupt. */
    suspend fun exportMuseum(): String = MuseumSaveCodec.encode(museum.first())
    suspend fun exportSongs(): String = MusicSaveCodec.encode(songs.first())
    suspend fun exportIslanders(): String = IslandersSaveCodec.encode(islanders.first())
    suspend fun exportCooking(): String = CookingSaveCodec.encode(cooking.first())
    suspend fun exportBirthday(): String? = birthday.first()?.let { BirthdaySaveCodec.encode(it) }

    private fun <T> decoded(
        key: Preferences.Key<String>,
        empty: T,
        transform: suspend (String) -> T,
    ): Flow<T> = preferences
        .map { it[key] }
        .distinctUntilChanged()
        .map { raw -> decodeOrDefault(raw, empty, transform) }

    private suspend fun <T> decodeOrDefault(
        raw: String?,
        fallback: T,
        transform: suspend (String) -> T,
    ): T {
        if (raw == null) return fallback
        return runOnDecode {
            try {
                transform(raw)
            } catch (e: CancellationException) {
                throw e
            } catch (_: Throwable) {
                fallback
            }
        }
    }

    private suspend inline fun <T> runOnDecode(crossinline block: suspend () -> T): T {
        val dispatcher = decodeDispatcher
        return if (dispatcher != null) withContext(dispatcher) { block() } else block()
    }

    private data class EncodedFullBundle(
        val museum: String,
        val songs: String,
        val islanders: String,
        val cooking: String,
        val flowers: String?,
        val turnips: String?,
        val birthday: String?,
    )

    companion object {
        const val DEFAULT_FRIENDSHIP_METER_SCORE = 150
    }
}
