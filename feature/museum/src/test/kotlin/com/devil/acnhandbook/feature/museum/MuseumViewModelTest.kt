package com.devil.acnhandbook.feature.museum

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.emptyPreferences
import androidx.lifecycle.SavedStateHandle
import com.devil.acnhandbook.data.ContentDataSource
import com.devil.acnhandbook.data.store.ProgressRepository
import com.devil.acnhandbook.domain.museum.ArtworkKindFilter
import com.devil.acnhandbook.domain.museum.CritterKindFilter
import com.devil.acnhandbook.domain.museum.DonationFilter
import com.devil.acnhandbook.domain.museum.FossilSort
import com.devil.acnhandbook.domain.save.Hemisphere
import com.devil.acnhandbook.domain.save.KnownIds
import com.devil.acnhandbook.model.Artwork
import com.devil.acnhandbook.model.ContentCatalog
import com.devil.acnhandbook.model.ContentCodec
import com.devil.acnhandbook.model.ContentManifest
import com.devil.acnhandbook.model.Critter
import com.devil.acnhandbook.model.Fossil
import com.devil.acnhandbook.model.ScientificNameTable
import java.nio.file.Files
import java.nio.file.Path
import kotlin.test.assertEquals
import kotlin.test.assertIs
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
class MuseumViewModelTest {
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
    fun `loads all 43 artworks, 200 critters, and 73 fossils and tracks shared progress`() = runTest {
        val catalog = loadMuseumCatalog()
        val progressRepo = createProgressRepository(catalog)
        val viewModel = MuseumViewModel(
            contentRepository = FakeMuseumContentSource(catalog),
            progressRepository = progressRepo,
            savedStateHandle = SavedStateHandle(),
        )
        val collector = backgroundScope.launch { viewModel.uiState.collect {} }
        advanceUntilIdle()

        val initial = assertIs<MuseumUiState.Ready>(viewModel.uiState.value)
        assertEquals(43, initial.artworks.size)
        assertEquals(200, initial.critters.size)
        assertEquals(73, initial.fossils.size)
        assertEquals(0, initial.progress.totalDonated)
        assertEquals(316, initial.progress.totalCount)

        viewModel.toggleArtworkDonated("art-2")
        viewModel.toggleCritterDonated("fish-2215")
        viewModel.toggleFossilDonated("fossil-4664")
        viewModel.setHemisphere(Hemisphere.South)
        advanceUntilIdle()

        val updated = assertIs<MuseumUiState.Ready>(viewModel.uiState.value)
        assertEquals(Hemisphere.South, updated.progress.hemisphere)
        assertEquals(3, updated.progress.totalDonated)
        assertEquals(1, updated.progress.artworksDonated)
        assertEquals(1, updated.progress.crittersDonated)
        assertEquals(1, updated.progress.fossilsDonated)

        val exported = progressRepo.exportMuseum()
        assertTrue(exported.contains("art-2"))
        assertTrue(exported.contains("fish-2215"))
        assertTrue(exported.contains("fossil-4664"))
        assertTrue(exported.contains("south"))
        collector.cancel()
    }

    @Test
    fun `applies artwork, critter, and fossil filters accurately`() = runTest {
        val catalog = loadMuseumCatalog()
        val progressRepo = createProgressRepository(catalog)
        val viewModel = MuseumViewModel(
            contentRepository = FakeMuseumContentSource(catalog),
            progressRepository = progressRepo,
            savedStateHandle = SavedStateHandle(),
        )
        val collector = backgroundScope.launch { viewModel.uiState.collect {} }
        advanceUntilIdle()

        viewModel.setArtworkKind(ArtworkKindFilter.Statue)
        viewModel.setArtworkQuery("美丽")
        advanceUntilIdle()
        val artFiltered = assertIs<MuseumUiState.Ready>(viewModel.uiState.value)
        assertTrue(artFiltered.artworks.all { it.kind == "statue" && it.name.contains("美丽") })

        viewModel.selectTab(MuseumTab.Critters)
        viewModel.setCritterKind(CritterKindFilter.Sea)
        viewModel.setCritterMonth(7)
        advanceUntilIdle()
        val critterFiltered = assertIs<MuseumUiState.Ready>(viewModel.uiState.value)
        assertTrue(critterFiltered.critters.isNotEmpty())
        assertTrue(critterFiltered.critters.all { it.kind == "sea" })

        viewModel.selectTab(MuseumTab.Fossils)
        viewModel.setFossilSort(FossilSort.SellDesc)
        viewModel.setFossilStatus(DonationFilter.Missing)
        advanceUntilIdle()
        val fossilFiltered = assertIs<MuseumUiState.Ready>(viewModel.uiState.value)
        assertEquals(73, fossilFiltered.fossils.size)
        assertEquals(6000, fossilFiltered.fossils.first().sell)
        assertEquals(1000, fossilFiltered.fossils.last().sell)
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
                    critters = catalog.critterIds,
                    artworks = catalog.artworkIds,
                    fossils = catalog.fossilIds,
                    songs = emptySet(),
                )
            },
        )
    }

    private fun loadMuseumCatalog(): ContentCatalog = ContentCatalog.EMPTY.copy(
        artworks = ContentCodec.decode<List<Artwork>>(readContentAsset("artworks.json")),
        critters = ContentCodec.decode<List<Critter>>(readContentAsset("critters.json")),
        fossils = ContentCodec.decode<List<Fossil>>(readContentAsset("fossils.json")),
        scientificNames = ContentCodec.decode<ScientificNameTable>(readContentAsset("scientific-names.json")),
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

    private class FakeMuseumContentSource(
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
