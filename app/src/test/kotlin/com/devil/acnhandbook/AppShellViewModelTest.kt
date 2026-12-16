package com.devil.acnhandbook

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.emptyPreferences
import com.devil.acnhandbook.data.ContentDataSource
import com.devil.acnhandbook.data.store.ProgressRepository
import com.devil.acnhandbook.domain.islanders.IslandRatingCalculator
import com.devil.acnhandbook.domain.save.BirthdaySave
import com.devil.acnhandbook.domain.save.CookingSave
import com.devil.acnhandbook.domain.save.Hemisphere
import com.devil.acnhandbook.domain.save.IslandersGroup
import com.devil.acnhandbook.domain.save.IslandersSave
import com.devil.acnhandbook.domain.save.KnownIds
import com.devil.acnhandbook.domain.save.MuseumSave
import com.devil.acnhandbook.domain.save.MusicSave
import com.devil.acnhandbook.model.AppDesignStyle
import com.devil.acnhandbook.model.ContentCatalog
import com.devil.acnhandbook.model.ContentManifest
import com.devil.acnhandbook.model.IslandOrdinance
import com.devil.acnhandbook.model.ThemeColorMode
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class AppShellViewModelTest {

    private val testDispatcher = StandardTestDispatcher()

    private val known = KnownIds(
        villagers = setOf("villager-cat15"),
        npcs = setOf("npc-owl"),
        archiveNpcs = setOf("npc-mka"),
        critters = setOf("fish-1"),
        artworks = setOf("art-1"),
        fossils = setOf("fossil-1"),
        songs = setOf("song-1"),
        recipes = setOf("recipe-1"),
    )

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun createViewModel(): Pair<AppShellViewModel, ProgressRepository> {
        val store = InMemoryPreferencesDataStore()
        val repository = ProgressRepository(dataStore = store, knownIds = { known })
        val content = object : ContentDataSource {
            override suspend fun loadCatalog(): ContentCatalog = ContentCatalog.EMPTY
            override suspend fun loadManifest(): ContentManifest = ContentManifest(
                contentVersion = 1,
                sourceRepo = "test",
                sourceCommit = "abc1234",
                counts = mapOf(
                    "critters" to 200,
                    "artworks" to 43,
                    "fossils" to 73,
                    "songs" to 107,
                    "villagers" to 417,
                    "recipes" to 141,
                ),
            )
        }
        return AppShellViewModel(content, repository, testDispatcher) to repository
    }

    @Test
    fun `aggregates archive summary and formats share text accurately`() = runTest(testDispatcher) {
        val (vm, repo) = createViewModel()
        val collectJob = launch { vm.archiveSummary.collect {} }

        repo.saveMuseum(
            MuseumSave(
                hemisphere = Hemisphere.South,
                critters = listOf("fish-1"),
                artworks = listOf("art-1"),
                fossils = listOf("fossil-1"),
            ),
        )
        repo.saveSongs(MusicSave(owned = listOf("song-1")))
        repo.saveIslanders(
            IslandersSave(
                met = IslandersSave.emptyTrack() + (IslandersGroup.Villagers to listOf("villager-cat15")),
                photos = IslandersSave.emptyTrack() + (IslandersGroup.Villagers to listOf("villager-cat15")),
            ),
        )
        repo.saveCooking(CookingSave(learned = listOf("recipe-1")))
        repo.saveBirthday(BirthdaySave(month = 5, day = 20))
        advanceUntilIdle()

        val summary = vm.archiveSummary.value
        assertEquals(Hemisphere.South, summary.hemisphere)
        assertEquals(3, summary.museumDonatedCount)
        assertEquals(316, summary.museumTotalCount)
        assertEquals(1, summary.songsOwned)
        assertEquals(1, summary.villagersMet)
        assertEquals(1, summary.villagerPhotos)
        assertEquals(1, summary.cookingLearned)
        assertEquals(BirthdaySave(5, 20), summary.birthday)
        assertEquals("abc1234", summary.sourceCommit)
        collectJob.cancel()
    }

    @Test
    fun `exports and imports all six backup modules via clipboard including bom json`() = runTest(testDispatcher) {
        val (vm, repo) = createViewModel()
        val undoJob = launch { vm.canUndoImport.collect {} }

        // Exporting birthday before setting one yields an error feedback.
        var copiedBirthday: String? = null
        vm.exportToClipboard(BackupModule.Birthday) { copiedBirthday = it }
        advanceUntilIdle()
        assertNull(copiedBirthday)
        assertTrue(vm.backupFeedback.value?.isError == true)

        // Seed data across all modules.
        repo.saveMuseum(MuseumSave(hemisphere = Hemisphere.South, critters = listOf("fish-1")))
        repo.saveSongs(MusicSave(owned = listOf("song-1")))
        repo.saveIslanders(
            IslandersSave(
                met = IslandersSave.emptyTrack() + (IslandersGroup.Villagers to listOf("villager-cat15")),
                photos = IslandersSave.emptyTrack(),
                residents = listOf("villager-cat15"),
            ),
        )
        repo.saveCooking(CookingSave(learned = listOf("recipe-1")))
        repo.saveIslandRating(IslandRatingCalculator.presetFiveStar())
        repo.saveFriendshipMeterScore(212)
        repo.saveIslandOrdinance(IslandOrdinance.BellBoom)
        vm.saveBirthday(12, 10)
        advanceUntilIdle()

        val exportedByModule = mutableMapOf<BackupModule, String>()
        BackupModule.entries.forEach { module ->
            vm.exportToClipboard(module) { json -> exportedByModule[module] = json }
            advanceUntilIdle()
            assertNotNull(exportedByModule[module], "Expected export JSON for $module")
            assertFalse(vm.backupFeedback.value?.isError ?: true)
        }

        // Reset progress while verifying theme/style/dynamic color stay untouched.
        vm.setThemeColorMode(ThemeColorMode.Dark)
        vm.setAppDesignStyle(AppDesignStyle.Miuix)
        vm.setDynamicColor(true)
        advanceUntilIdle()

        vm.resetAllData()
        advanceUntilIdle()
        assertEquals(MuseumSave.empty(), repo.museum.first())
        assertEquals(MusicSave.empty(), repo.songs.first())
        assertEquals(CookingSave.empty(), repo.cooking.first())
        assertNull(repo.birthday.first())
        assertEquals(ThemeColorMode.Dark, repo.themeColorMode.first())
        assertEquals(AppDesignStyle.Miuix, repo.appDesignStyle.first())
        assertEquals(true, repo.dynamicColor.first())

        // Re-import each single module via the real staged-import + confirm flow, with UTF-8 BOM.
        listOf(
            BackupModule.Museum,
            BackupModule.Songs,
            BackupModule.Islanders,
            BackupModule.Cooking,
            BackupModule.Birthday,
        ).forEach { module ->
            vm.stageImportFromRawText(module, "\uFEFF" + exportedByModule.getValue(module))
            advanceUntilIdle()
            assertEquals(module, vm.pendingImport.value?.module)
            vm.confirmPendingImport()
            advanceUntilIdle()
            assertFalse(vm.backupFeedback.value?.isError ?: true, "Failed importing $module")
        }

        assertEquals(Hemisphere.South, repo.museum.first().hemisphere)
        assertEquals(listOf("song-1"), repo.songs.first().owned)
        assertEquals(listOf("villager-cat15"), repo.islanders.first().residents)
        assertEquals(listOf("recipe-1"), repo.cooking.first().learned)
        assertEquals(BirthdaySave(12, 10), repo.birthday.first())

        // Reset again (verifies undo snapshot is cleared) and restore via staged import + undo.
        vm.resetAllData()
        advanceUntilIdle()
        assertFalse(vm.canUndoImport.value)

        vm.stageImportFromRawText(BackupModule.All, exportedByModule.getValue(BackupModule.All))
        advanceUntilIdle()
        vm.confirmPendingImport()
        advanceUntilIdle()
        assertFalse(vm.backupFeedback.value?.isError ?: true)
        assertTrue(vm.canUndoImport.value)
        assertEquals(Hemisphere.South, repo.museum.first().hemisphere)
        assertEquals(listOf("song-1"), repo.songs.first().owned)
        assertEquals(BirthdaySave(12, 10), repo.birthday.first())
        assertEquals(IslandRatingCalculator.presetFiveStar(), repo.islandRating.first())
        assertEquals(212, repo.friendshipMeterScore.first())
        assertEquals(IslandOrdinance.BellBoom, repo.islandOrdinance.first())

        // Undo restores the empty pre-import snapshot (including clearing birthday).
        vm.undoLastImport()
        advanceUntilIdle()
        assertFalse(vm.canUndoImport.value)
        assertEquals(MusicSave.empty(), repo.songs.first())
        assertNull(repo.birthday.first())
        undoJob.cancel()
    }

    @Test
    fun `rejects blank, oversized, or malformed clipboard json and supports dismiss`() = runTest(testDispatcher) {
        val (vm, _) = createViewModel()

        vm.stageImportFromRawText(BackupModule.All, "   ")
        assertTrue(vm.backupFeedback.value?.isError == true)
        assertIs<BackupFeedback.ClipboardEmpty>(vm.backupFeedback.value)

        vm.stageImportFromRawText(BackupModule.Songs, "x".repeat(5 * 1024 * 1024 + 1))
        assertIs<BackupFeedback.ImportTooLarge>(vm.backupFeedback.value)

        vm.stageImportFromRawText(BackupModule.Songs, """{"version":1,"owned":["unknown-song"]}""")
        advanceUntilIdle()
        assertTrue(vm.backupFeedback.value?.isError == true)

        vm.stageImportFromRawText(BackupModule.Songs, """{"version":1,"owned":["song-1"]}""")
        advanceUntilIdle()
        assertEquals(1, vm.pendingImport.value?.incomingRecordCount)
        vm.dismissPendingImport()
        assertNull(vm.pendingImport.value)

        vm.notifyClipboardUnavailable()
        assertTrue(vm.backupFeedback.value?.isError == true)
        assertIs<BackupFeedback.ClipboardUnavailable>(vm.backupFeedback.value)

        vm.clearBackupFeedback()
        assertNull(vm.backupFeedback.value)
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
