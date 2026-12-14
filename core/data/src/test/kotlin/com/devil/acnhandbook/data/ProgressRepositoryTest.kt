package com.devil.acnhandbook.data

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.mutablePreferencesOf
import com.devil.acnhandbook.data.store.ProgressKeys
import com.devil.acnhandbook.data.store.ProgressRepository
import com.devil.acnhandbook.domain.islanders.IslandRatingCalculator
import com.devil.acnhandbook.domain.save.BirthdaySave
import com.devil.acnhandbook.domain.save.CookingSave
import com.devil.acnhandbook.domain.save.FlowerProgressSave
import com.devil.acnhandbook.domain.save.FullBackupBundle
import com.devil.acnhandbook.domain.save.FullBackupCodec
import com.devil.acnhandbook.domain.save.Hemisphere
import com.devil.acnhandbook.domain.save.KnownIds
import com.devil.acnhandbook.domain.save.MuseumSave
import com.devil.acnhandbook.domain.save.MusicSave
import com.devil.acnhandbook.domain.save.SaveFormatException
import com.devil.acnhandbook.domain.save.TurnipPattern
import com.devil.acnhandbook.domain.save.TurnipWeekSave
import com.devil.acnhandbook.model.AppDesignStyle
import com.devil.acnhandbook.model.IslandOrdinance
import com.devil.acnhandbook.model.ThemeColorMode
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNull
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.test.runTest
import org.junit.Test

class ProgressRepositoryTest {
    private val known = KnownIds(
        villagers = emptySet(),
        npcs = emptySet(),
        archiveNpcs = emptySet(),
        critters = setOf("fish-1"),
        artworks = setOf("art-1"),
        fossils = setOf("fossil-1"),
        songs = setOf("song-1"),
        recipes = setOf("recipe-1"),
    )

    @Test
    fun `persists and exports museum and birthday saves`() = runTest {
        val store = InMemoryPreferencesDataStore()
        val repository = ProgressRepository(dataStore = store, knownIds = { known })

        repository.saveMuseum(
            MuseumSave(
                hemisphere = Hemisphere.South,
                critters = listOf("fish-1"),
                artworks = listOf("art-1"),
                fossils = listOf("fossil-1"),
            ),
        )
        repository.saveBirthday(BirthdaySave(month = 12, day = 10))

        val museum = repository.museum.first()
        assertEquals(Hemisphere.South, museum.hemisphere)
        assertEquals(listOf("fish-1"), museum.critters)
        assertEquals(BirthdaySave(12, 10), repository.birthday.first())
        assertEquals(
            """{"version":3,"hemisphere":"south","donated":{"critters":["fish-1"],"artworks":["art-1"],"fossils":["fossil-1"]}}""",
            repository.exportMuseum(),
        )
    }

    @Test
    fun `rejects invalid backup without overwriting stored progress`() = runTest {
        val store = InMemoryPreferencesDataStore()
        val repository = ProgressRepository(dataStore = store, knownIds = { known })

        repository.importSongs("""{"version":1,"owned":["song-1"]}""")
        assertFailsWith<SaveFormatException> {
            repository.importSongs("""{"version":1,"owned":["unknown-song"]}""")
        }
        assertEquals(listOf("song-1"), repository.songs.first().owned)
    }

    @Test
    fun `falls back to empty save when stored json is corrupted and exports clean json`() = runTest {
        val store = InMemoryPreferencesDataStore(
            mutablePreferencesOf(
                ProgressKeys.museum to "{broken json",
                ProgressKeys.songs to "not-json",
                ProgressKeys.islanders to "[]",
                ProgressKeys.cooking to "{bad",
                ProgressKeys.flowers to "{bad",
                ProgressKeys.turnips to "{bad",
                ProgressKeys.birthday to "{bad",
            ),
        )
        val repository = ProgressRepository(dataStore = store, knownIds = { known })

        assertEquals(MuseumSave.empty(), repository.museum.first())
        assertEquals(MusicSave.empty(), repository.songs.first())
        assertEquals(CookingSave.empty(), repository.cooking.first())
        assertEquals(FlowerProgressSave.empty(), repository.flowerProgress.first())
        assertEquals(TurnipWeekSave.empty(), repository.turnipWeek.first())
        assertNull(repository.birthday.first())
        assertEquals(
            """{"version":3,"hemisphere":"north","donated":{"critters":[],"artworks":[],"fossils":[]}}""",
            repository.exportMuseum(),
        )
        assertEquals("""{"version":1,"owned":[]}""", repository.exportSongs())
        assertEquals("""{"version":1,"learned":[]}""", repository.exportCooking())
        assertNull(repository.exportBirthday())
    }

    @Test
    fun `clears birthday independently without affecting other saves`() = runTest {
        val store = InMemoryPreferencesDataStore()
        val repository = ProgressRepository(dataStore = store, knownIds = { known })

        repository.saveSongs(MusicSave(owned = listOf("song-1")))
        repository.saveBirthday(BirthdaySave(month = 3, day = 20))
        assertEquals(BirthdaySave(3, 20), repository.birthday.first())

        repository.clearBirthday()
        assertNull(repository.birthday.first())
        assertEquals(listOf("song-1"), repository.songs.first().owned)
    }

    @Test
    fun `persists and clamps friendship meter score`() = runTest {
        val store = InMemoryPreferencesDataStore()
        val repository = ProgressRepository(dataStore = store, knownIds = { known })

        assertEquals(ProgressRepository.DEFAULT_FRIENDSHIP_METER_SCORE, repository.friendshipMeterScore.first())
        repository.saveFriendshipMeterScore(212)
        assertEquals(212, repository.friendshipMeterScore.first())
        repository.saveFriendshipMeterScore(999)
        assertEquals(255, repository.friendshipMeterScore.first())
        repository.saveFriendshipMeterScore(-5)
        assertEquals(0, repository.friendshipMeterScore.first())
    }

    @Test
    fun `persists theme mode, ui style, full bundle backup, and clears progress`() = runTest {
        val store = InMemoryPreferencesDataStore()
        val repository = ProgressRepository(dataStore = store, knownIds = { known })

        repository.saveThemeColorMode(ThemeColorMode.Dark)
        repository.saveAppDesignStyle(AppDesignStyle.Miuix)
        repository.saveDynamicColor(true)
        repository.saveMuseum(MuseumSave(hemisphere = Hemisphere.South, critters = listOf("fish-1")))
        repository.saveSongs(MusicSave(owned = listOf("song-1")))
        repository.saveCooking(CookingSave(learned = listOf("recipe-1")))
        repository.updateFlowerProgress {
            FlowerProgressSave(
                completedRouteSteps = mapOf("rose:blue" to listOf(1)),
                routeNotes = mapOf("rose:blue" to "门口花坛"),
            )
        }
        repository.updateTurnipWeek {
            TurnipWeekSave(
                sundayBuyPrice = 100,
                prices = List(12) { if (it == 0) 90 else null },
                previousPattern = TurnipPattern.Fluctuating,
            )
        }
        repository.saveBirthday(BirthdaySave(month = 8, day = 15))
        repository.saveFriendshipMeterScore(200)
        repository.saveIslandRating(IslandRatingCalculator.presetFiveStar())
        repository.saveIslandOrdinance(IslandOrdinance.BellBoom)

        val bundleJson = repository.exportFullBundle()
        repository.clearAllProgress()

        assertEquals(MuseumSave.empty(), repository.museum.first())
        assertEquals(MusicSave.empty(), repository.songs.first())
        assertEquals(CookingSave.empty(), repository.cooking.first())
        assertEquals(FlowerProgressSave.empty(), repository.flowerProgress.first())
        assertEquals(TurnipWeekSave.empty(), repository.turnipWeek.first())
        assertNull(repository.birthday.first())
        assertEquals(ProgressRepository.DEFAULT_FRIENDSHIP_METER_SCORE, repository.friendshipMeterScore.first())
        assertEquals(ThemeColorMode.Dark, repository.themeColorMode.first())
        assertEquals(AppDesignStyle.Miuix, repository.appDesignStyle.first())
        assertEquals(true, repository.dynamicColor.first())

        repository.importFullBundle(bundleJson)
        assertEquals(Hemisphere.South, repository.museum.first().hemisphere)
        assertEquals(listOf("fish-1"), repository.museum.first().critters)
        assertEquals(listOf("song-1"), repository.songs.first().owned)
        assertEquals(listOf("recipe-1"), repository.cooking.first().learned)
        assertEquals(listOf(1), repository.flowerProgress.first().completedRouteSteps["rose:blue"])
        assertEquals(100, repository.turnipWeek.first().sundayBuyPrice)
        assertEquals(BirthdaySave(month = 8, day = 15), repository.birthday.first())
        assertEquals(200, repository.friendshipMeterScore.first())
        assertEquals(IslandRatingCalculator.presetFiveStar(), repository.islandRating.first())
        assertEquals(IslandOrdinance.BellBoom, repository.islandOrdinance.first())

        repository.importFullBundle(FullBackupCodec.encode(FullBackupBundle()))
        assertEquals(200, repository.friendshipMeterScore.first())
        assertEquals(IslandRatingCalculator.presetFiveStar(), repository.islandRating.first())
        assertEquals(IslandOrdinance.BellBoom, repository.islandOrdinance.first())
    }

    private class InMemoryPreferencesDataStore(
        initial: Preferences = emptyPreferences(),
    ) : DataStore<Preferences> {
        private val mutex = Mutex()
        private val state = MutableStateFlow(initial)
        override val data: Flow<Preferences> = state

        override suspend fun updateData(transform: suspend (t: Preferences) -> Preferences): Preferences =
            mutex.withLock {
                val updated = transform(state.value)
                state.value = updated
                updated
            }
    }
}
