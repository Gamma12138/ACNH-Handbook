package com.devil.acnhandbook.feature.islanders

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.emptyPreferences
import androidx.lifecycle.SavedStateHandle
import com.devil.acnhandbook.data.ContentDataSource
import com.devil.acnhandbook.data.store.ProgressRepository
import com.devil.acnhandbook.domain.islanders.ProgressFilter
import com.devil.acnhandbook.domain.save.IslandersGroup
import com.devil.acnhandbook.domain.save.KnownIds
import com.devil.acnhandbook.model.ContentCatalog
import com.devil.acnhandbook.model.ContentCodec
import com.devil.acnhandbook.model.ContentManifest
import com.devil.acnhandbook.model.EventGuide
import com.devil.acnhandbook.model.Npc
import com.devil.acnhandbook.model.NpcAccessEntry
import com.devil.acnhandbook.model.NpcFlow
import com.devil.acnhandbook.model.Villager
import com.devil.acnhandbook.model.VillagerFlow
import com.devil.acnhandbook.model.VillagerMeta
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
class IslandersViewModelTest {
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
    fun `loads all 417 villagers, 52 active npcs, 19 archive npcs, and saves progress and birthday`() = runTest {
        val catalog = loadIslandersCatalog()
        val progressRepo = createProgressRepository(catalog)
        val viewModel = IslandersViewModel(
            contentRepository = FakeContentSource(catalog),
            progressRepository = progressRepo,
            savedStateHandle = SavedStateHandle(),
        )
        val collector = backgroundScope.launch { viewModel.uiState.collect {} }
        advanceUntilIdle()

        val initial = assertIs<IslandersUiState.Ready>(viewModel.uiState.value)
        assertEquals(417, initial.progress.villagersTotal)
        assertEquals(52, initial.progress.activeNpcsTotal)
        assertEquals(46, initial.progress.activeNpcsPhotosTotal)
        assertEquals(15, initial.progress.archiveCameoTotal)
        assertEquals(15, initial.progress.archiveCameoPhotosTotal)
        assertEquals(4, initial.progress.archiveAbsentTotal)
        assertEquals(12, initial.eventGuide.festivals.size)
        assertEquals(4, initial.eventGuide.requestGroups.size)

        viewModel.togglePhoto(IslandersGroup.Villagers, "villager-cat15")
        viewModel.toggleMet(IslandersGroup.Npcs, "npc-owl")
        viewModel.togglePhoto(IslandersGroup.Npcs, "npc-dnk")
        viewModel.togglePhoto(IslandersGroup.Npcs, "npc-pge")
        viewModel.saveBirthday(7, 20)
        advanceUntilIdle()

        val updated = assertIs<IslandersUiState.Ready>(viewModel.uiState.value)
        assertEquals(1, updated.progress.villagersMet)
        assertEquals(1, updated.progress.villagersPhotos)
        assertEquals(2, updated.progress.activeNpcsMet)
        assertEquals(1, updated.progress.activeNpcsPhotos)
        assertTrue("npc-pge" in updated.photoActiveNpcs)
        assertTrue("npc-dnk" !in updated.photoActiveNpcs)
        assertEquals(7, updated.playerBirthday?.month)
        assertEquals(20, updated.playerBirthday?.day)
        collector.cancel()
    }

    @Test
    fun `filters villagers by personality and search query accurately`() = runTest {
        val catalog = loadIslandersCatalog()
        val progressRepo = createProgressRepository(catalog)
        val viewModel = IslandersViewModel(
            contentRepository = FakeContentSource(catalog),
            progressRepository = progressRepo,
            savedStateHandle = SavedStateHandle(),
        )
        val collector = backgroundScope.launch { viewModel.uiState.collect {} }
        advanceUntilIdle()

        viewModel.setVillagerPersonality("Smug")
        viewModel.setVillagerQuery("杰克")
        advanceUntilIdle()

        val filtered = assertIs<IslandersUiState.Ready>(viewModel.uiState.value)
        assertEquals(listOf("杰克"), filtered.villagers.map { it.name })

        viewModel.setVillagerMetFilter(ProgressFilter.Collected)
        advanceUntilIdle()
        val emptyMet = assertIs<IslandersUiState.Ready>(viewModel.uiState.value)
        assertTrue(emptyMet.villagers.isEmpty())

        viewModel.resetVillagerFilters()
        advanceUntilIdle()
        val reset = assertIs<IslandersUiState.Ready>(viewModel.uiState.value)
        assertEquals(417, reset.villagers.size)
        collector.cancel()
    }

    private fun createProgressRepository(catalog: ContentCatalog): ProgressRepository {
        val store = InMemoryPreferencesDataStore()
        return ProgressRepository(
            dataStore = store,
            knownIds = {
                KnownIds(
                    villagers = catalog.villagerIds,
                    npcs = catalog.npcIds,
                    archiveNpcs = catalog.archiveIds,
                    critters = emptySet(),
                    artworks = emptySet(),
                    fossils = emptySet(),
                    songs = emptySet(),
                )
            },
        )
    }

    private fun loadIslandersCatalog(): ContentCatalog = ContentCatalog.EMPTY.copy(
        villagers = ContentCodec.decode<List<Villager>>(readContentAsset("villagers.json")),
        npcs = ContentCodec.decode<List<Npc>>(readContentAsset("npcs.json")),
        npcFlow = ContentCodec.decode<NpcFlow>(readContentAsset("npc-flow.json")),
        villagerFlow = ContentCodec.decode<VillagerFlow>(readContentAsset("villager-flow.json")),
        npcAccess = ContentCodec.decode<Map<String, NpcAccessEntry>>(readContentAsset("npc-access.json")),
        eventGuide = ContentCodec.decode<EventGuide>(readContentAsset("event-guide.json")),
        villagerMeta = ContentCodec.decode<VillagerMeta>(readContentAsset("villager-meta.json")),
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

    private class FakeContentSource(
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
