package com.devil.acnhandbook.feature.songs

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.emptyPreferences
import androidx.lifecycle.SavedStateHandle
import com.devil.acnhandbook.data.ContentDataSource
import com.devil.acnhandbook.data.store.ProgressRepository
import com.devil.acnhandbook.domain.save.KnownIds
import com.devil.acnhandbook.model.ContentCatalog
import com.devil.acnhandbook.model.ContentCodec
import com.devil.acnhandbook.model.ContentManifest
import com.devil.acnhandbook.model.Song
import com.devil.acnhandbook.model.Villager
import java.nio.file.Files
import java.nio.file.Path
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertTrue
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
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
class SongsViewModelTest {
    private val testDispatcher = StandardTestDispatcher()

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `loads all 107 songs, toggles ownership, filters and sorts accurately`() = runTest {
        val catalog = loadSongsCatalog()
        val repo = createProgressRepository(catalog)
        val viewModel = SongsViewModel(
            contentRepository = FakeSongsContentSource(catalog),
            progressRepository = repo,
            savedStateHandle = SavedStateHandle(),
        )
        val collector = backgroundScope.launch { viewModel.uiState.collect {} }
        advanceUntilIdle()

        val initial = assertIs<SongsUiState.Ready>(viewModel.uiState.value)
        assertEquals(107, initial.totalCount)
        assertEquals(0, initial.ownedCount)

        val firstSong = initial.allSongs.first()
        viewModel.toggleOwned(firstSong.id)
        advanceUntilIdle()

        val afterOwned = assertIs<SongsUiState.Ready>(viewModel.uiState.value)
        assertEquals(1, afterOwned.ownedCount)

        viewModel.setStatusFilter(SongStatusFilter.Owned)
        advanceUntilIdle()
        val onlyOwned = assertIs<SongsUiState.Ready>(viewModel.uiState.value)
        assertEquals(listOf(firstSong.id), onlyOwned.songs.map { it.id })

        viewModel.resetFilters()
        viewModel.setSortOrder(SongSortOrder.DurationDesc)
        advanceUntilIdle()
        val sorted = assertIs<SongsUiState.Ready>(viewModel.uiState.value)
        assertTrue((sorted.songs.first().durationSeconds ?: 0) >= (sorted.songs.last().durationSeconds ?: 0))
        collector.cancel()
    }

    private fun createProgressRepository(catalog: ContentCatalog): ProgressRepository {
        val store = InMemoryPreferencesDataStore()
        return ProgressRepository(
            dataStore = store,
            knownIds = {
                KnownIds(
                    villagers = emptySet(),
                    npcs = emptySet(),
                    archiveNpcs = emptySet(),
                    critters = emptySet(),
                    artworks = emptySet(),
                    fossils = emptySet(),
                    songs = catalog.songIds,
                )
            },
        )
    }

    private fun loadSongsCatalog(): ContentCatalog = ContentCatalog.EMPTY.copy(
        songs = ContentCodec.decode<List<Song>>(readContentAsset("songs.json")),
        villagers = ContentCodec.decode<List<Villager>>(readContentAsset("villagers.json")),
    )

    private fun readContentAsset(fileName: String): String {
        val candidates = listOf(
            Path.of("core/data/src/main/assets/content/$fileName"),
            Path.of("../../core/data/src/main/assets/content/$fileName"),
        )
        val found = candidates.firstOrNull { Files.exists(it) }
            ?: error("Could not find $fileName from ${Path.of("").toAbsolutePath()}")
        return Files.readString(found)
    }

    private class FakeSongsContentSource(
        private val catalog: ContentCatalog,
    ) : ContentDataSource {
        override suspend fun loadCatalog(): ContentCatalog = catalog
        override suspend fun loadManifest(): ContentManifest = ContentManifest(
            contentVersion = 1,
            sourceRepo = "Gamma12138/acnh-island-handbook",
            sourceCommit = "c003505",
        )
    }

    private class InMemoryPreferencesDataStore : DataStore<Preferences> {
        private val mutex = Mutex()
        private val state = MutableStateFlow(emptyPreferences())
        override val data: Flow<Preferences> = state

        override suspend fun updateData(transform: suspend (t: Preferences) -> Preferences): Preferences =
            mutex.withLock {
                val updated = transform(state.value)
                state.value = updated
                updated
            }
    }
}
