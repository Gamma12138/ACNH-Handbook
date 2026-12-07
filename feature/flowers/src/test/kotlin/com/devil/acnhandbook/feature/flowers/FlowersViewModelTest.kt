package com.devil.acnhandbook.feature.flowers

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.emptyPreferences
import androidx.lifecycle.SavedStateHandle
import com.devil.acnhandbook.data.ContentDataSource
import com.devil.acnhandbook.data.store.ProgressRepository
import com.devil.acnhandbook.domain.flowers.GeneticsEngine
import com.devil.acnhandbook.domain.save.KnownIds
import com.devil.acnhandbook.model.ContentCatalog
import com.devil.acnhandbook.model.ContentCodec
import com.devil.acnhandbook.model.ContentManifest
import com.devil.acnhandbook.model.FlowerCatalog
import com.devil.acnhandbook.model.PhenotypeTable
import java.nio.file.Files
import java.nio.file.Path
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertTrue
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.launchIn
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
class FlowersViewModelTest {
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
    fun `loads real flower catalog and computes blue rose route and calculator cross`() = runTest {
        val viewModel = FlowersViewModel(
            contentRepository = FakeFlowerContentSource(),
            progressRepository = createProgressRepository(),
            savedStateHandle = SavedStateHandle(),
        )
        val job = viewModel.uiState.launchIn(backgroundScope)
        advanceUntilIdle()

        val initial = assertIs<FlowersUiState.Ready>(viewModel.uiState.value)
        assertEquals(8, initial.speciesOptions.size)
        assertEquals("rose", initial.selectedSpeciesId)
        assertEquals("blue", initial.selectedTargetColor)
        assertEquals(4, initial.routeSteps.size)

        val finalStep = initial.routeSteps.last()
        viewModel.tryStepInCalculator(finalStep)
        advanceUntilIdle()
        val calcState = assertIs<FlowersUiState.Ready>(viewModel.uiState.value)
        assertEquals(FlowersTab.Calculator, calcState.selectedTab)
        assertFalse(calcState.calculationResult.isRangeResult)
        val blueOutcome = calcState.calculationResult.outcomes.first { it.color == "blue" }
        assertEquals("1.5625% (1/64)", GeneticsEngine.formatOutcomeProbability(blueOutcome))

        viewModel.toggleExpandedOutcome("blue")
        advanceUntilIdle()
        val expandedState = assertIs<FlowersUiState.Ready>(viewModel.uiState.value)
        assertTrue("blue" in expandedState.expandedOutcomeColors)

        viewModel.toggleRouteStepCompleted(1)
        viewModel.saveRouteNote("东侧高台")
        advanceUntilIdle()
        val trackedState = assertIs<FlowersUiState.Ready>(viewModel.uiState.value)
        assertEquals(setOf(1), trackedState.completedRouteSteps)
        assertEquals("东侧高台", trackedState.routeNote)
        job.cancel()
    }

    @Test
    fun `switches species and swaps parents cleanly`() = runTest {
        val viewModel = FlowersViewModel(
            contentRepository = FakeFlowerContentSource(),
            progressRepository = createProgressRepository(),
            savedStateHandle = SavedStateHandle(),
        )
        val job = viewModel.uiState.launchIn(backgroundScope)
        advanceUntilIdle()

        viewModel.selectSpecies("mum")
        advanceUntilIdle()
        val mumState = assertIs<FlowersUiState.Ready>(viewModel.uiState.value)
        assertEquals("mum", mumState.selectedSpeciesId)
        assertEquals("green", mumState.selectedTargetColor)
        assertEquals(2, mumState.routeSteps.size)

        val beforeA = mumState.parentA.source.key
        val beforeB = mumState.parentB.source.key
        viewModel.swapParents()
        advanceUntilIdle()
        val swapped = assertIs<FlowersUiState.Ready>(viewModel.uiState.value)
        assertEquals(beforeB, swapped.parentA.source.key)
        assertEquals(beforeA, swapped.parentB.source.key)
        job.cancel()
    }

    private fun createProgressRepository(): ProgressRepository = ProgressRepository(
        dataStore = InMemoryPreferencesDataStore(),
        knownIds = { KnownIds.EMPTY },
    )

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

    private class FakeFlowerContentSource : ContentDataSource {
        override suspend fun loadCatalog(): ContentCatalog = ContentCatalog.EMPTY.copy(
            flowers = ContentCodec.decode<FlowerCatalog>(readContentAsset("flowers.json")),
            phenotypes = ContentCodec.decode<PhenotypeTable>(readContentAsset("phenotypes.json")),
        )

        override suspend fun loadManifest(): ContentManifest = ContentManifest(
            contentVersion = 1,
            sourceRepo = "Gamma12138/acnh-island-handbook",
            sourceCommit = "c003505",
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
    }
}
