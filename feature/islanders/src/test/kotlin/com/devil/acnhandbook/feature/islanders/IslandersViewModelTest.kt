package com.devil.acnhandbook.feature.islanders

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.emptyPreferences
import androidx.lifecycle.SavedStateHandle
import com.devil.acnhandbook.data.AcnhTimeSource
import com.devil.acnhandbook.data.ContentDataSource
import com.devil.acnhandbook.data.store.ProgressRepository
import com.devil.acnhandbook.domain.islanders.ProgressFilter
import com.devil.acnhandbook.domain.save.IslandersGroup
import com.devil.acnhandbook.domain.save.KnownIds
import com.devil.acnhandbook.domain.save.TurnipPattern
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
import java.time.LocalDate
import java.time.LocalDateTime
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
            timeSource = FakeAcnhTimeSource(),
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
            timeSource = FakeAcnhTimeSource(),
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

    @Test
    fun `updates today when time source crosses midnight`() = runTest {
        val catalog = loadIslandersCatalog()
        val progressRepo = createProgressRepository(catalog)
        val timeSource = FakeAcnhTimeSource(LocalDateTime.of(2026, 7, 15, 23, 55))
        val viewModel = IslandersViewModel(
            contentRepository = FakeContentSource(catalog),
            progressRepository = progressRepo,
            timeSource = timeSource,
            savedStateHandle = SavedStateHandle(),
        )
        val collector = backgroundScope.launch { viewModel.uiState.collect {} }
        advanceUntilIdle()

        val initial = assertIs<IslandersUiState.Ready>(viewModel.uiState.value)
        assertEquals(LocalDate.of(2026, 7, 15), initial.today)

        timeSource.emit(LocalDateTime.of(2026, 7, 16, 0, 1))
        advanceUntilIdle()

        val nextDay = assertIs<IslandersUiState.Ready>(viewModel.uiState.value)
        assertEquals(LocalDate.of(2026, 7, 16), nextDay.today)
        collector.cancel()
    }

    @Test
    fun `batch sets met and photo states while respecting npc photo eligibility`() = runTest {
        val catalog = loadIslandersCatalog()
        val progressRepo = createProgressRepository(catalog)
        val viewModel = IslandersViewModel(
            contentRepository = FakeContentSource(catalog),
            progressRepository = progressRepo,
            timeSource = FakeAcnhTimeSource(),
            savedStateHandle = SavedStateHandle(),
        )
        val collector = backgroundScope.launch { viewModel.uiState.collect {} }
        advanceUntilIdle()

        val villagerIds = catalog.villagers.take(3).mapTo(LinkedHashSet()) { it.id }
        viewModel.batchSetPhoto(IslandersGroup.Villagers, villagerIds, hasPhoto = true)
        advanceUntilIdle()

        val afterVillagers = assertIs<IslandersUiState.Ready>(viewModel.uiState.value)
        assertEquals(3, afterVillagers.progress.villagersPhotos)
        assertEquals(3, afterVillagers.progress.villagersMet)

        viewModel.batchSetMet(IslandersGroup.Villagers, villagerIds.take(1).toSet(), met = false)
        viewModel.batchSetPhoto(IslandersGroup.Villagers, villagerIds.take(2).toSet(), hasPhoto = false)
        advanceUntilIdle()

        val afterPartialClear = assertIs<IslandersUiState.Ready>(viewModel.uiState.value)
        assertEquals(2, afterPartialClear.progress.villagersMet)
        assertEquals(1, afterPartialClear.progress.villagersPhotos)

        val npcBatchIds = setOf("npc-owl", "npc-dnk", "npc-pge")
        viewModel.batchSetPhoto(IslandersGroup.Npcs, npcBatchIds, hasPhoto = true)
        advanceUntilIdle()
        val afterNpcPhotos = assertIs<IslandersUiState.Ready>(viewModel.uiState.value)
        assertTrue("npc-pge" in afterNpcPhotos.photoActiveNpcs)
        assertTrue("npc-dnk" !in afterNpcPhotos.photoActiveNpcs)
        collector.cancel()
    }

    @Test
    fun `manages 10-resident cap with replacement, today gifts, and turnip forecasts`() = runTest {
        val catalog = loadIslandersCatalog()
        val progressRepo = createProgressRepository(catalog)
        val viewModel = IslandersViewModel(
            contentRepository = FakeContentSource(catalog),
            progressRepository = progressRepo,
            timeSource = FakeAcnhTimeSource(),
            savedStateHandle = SavedStateHandle(),
        )
        val collector = backgroundScope.launch { viewModel.uiState.collect {} }
        advanceUntilIdle()

        val firstTen = catalog.villagers.take(10).map { it.id }
        val eleventhId = catalog.villagers[10].id
        firstTen.forEach { viewModel.toggleResident(it) }
        advanceUntilIdle()

        val fullState = assertIs<IslandersUiState.Ready>(viewModel.uiState.value)
        assertEquals(10, fullState.residentsOrdered.size)
        assertEquals(10, fullState.progress.villagersResidents)
        assertEquals(10, fullState.todayDashboard.residentGiftGuides.size)

        // Adding an 11th without replacement target is ignored; replacing resident[0] swaps it cleanly.
        viewModel.toggleResident(eleventhId)
        advanceUntilIdle()
        val stillFull = assertIs<IslandersUiState.Ready>(viewModel.uiState.value)
        assertTrue(eleventhId !in stillFull.residentVillagers)

        viewModel.toggleResident(eleventhId, replaceVillagerId = firstTen.first())
        advanceUntilIdle()
        val replaced = assertIs<IslandersUiState.Ready>(viewModel.uiState.value)
        assertEquals(10, replaced.residentsOrdered.size)
        assertTrue(eleventhId in replaced.residentVillagers)
        assertTrue(firstTen.first() !in replaced.residentVillagers)

        viewModel.setVillagerResidentFilter(ProgressFilter.Collected)
        advanceUntilIdle()
        val filteredResidents = assertIs<IslandersUiState.Ready>(viewModel.uiState.value)
        assertEquals(10, filteredResidents.villagers.size)

        viewModel.setTurnipSundayPrice(100)
        viewModel.setTurnipPreviousPattern(TurnipPattern.Decreasing)
        viewModel.setTurnipHalfDayPrice(0, 88)
        viewModel.setTurnipHalfDayPrice(1, 84)
        viewModel.setTurnipHalfDayPrice(2, 130)
        advanceUntilIdle()

        val withTurnips = assertIs<IslandersUiState.Ready>(viewModel.uiState.value)
        assertEquals(100, withTurnips.turnipWeek.sundayBuyPrice)
        assertEquals(130, withTurnips.turnipWeek.prices[2])
        assertTrue(withTurnips.turnipForecast.isConsistent)
        assertTrue(withTurnips.turnipForecast.potentialMaxPrice >= 140)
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
                    recipes = emptySet(),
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

    private class FakeAcnhTimeSource(
        initial: LocalDateTime = LocalDateTime.of(2026, 7, 15, 12, 0),
    ) : AcnhTimeSource {
        override val hourTick = MutableStateFlow(initial)
        override fun now(): LocalDateTime = hourTick.value
        override fun refresh() = Unit
        fun emit(next: LocalDateTime) {
            hourTick.value = next
        }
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
