package com.devil.acnhandbook.feature.cooking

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
import com.devil.acnhandbook.model.CookingCatalog
import com.devil.acnhandbook.model.CookingGroups
import java.nio.file.Files
import java.nio.file.Path
import kotlin.test.assertEquals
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
class CookingViewModelTest {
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
    fun `loads all 141 recipes and 42 ingredients, filters and matches pantry ingredients`() = runTest {
        val catalog = loadCookingCatalog()
        val viewModel = CookingViewModel(
            contentRepository = FakeCookingContentSource(catalog),
            progressRepository = createProgressRepository(catalog),
            savedStateHandle = SavedStateHandle(),
        )
        val job = viewModel.uiState.launchIn(backgroundScope)
        advanceUntilIdle()

        val initial = assertIs<CookingUiState.Ready>(viewModel.uiState.value)
        assertEquals(141, initial.catalog.counts.recipes)
        assertEquals(42, initial.catalog.counts.ingredients)
        assertEquals(3, initial.atlasGroups.size)

        viewModel.setCategory(CookingCategoryFilter.Sweet)
        viewModel.setQuery("磅蛋糕")
        advanceUntilIdle()
        val filtered = assertIs<CookingUiState.Ready>(viewModel.uiState.value)
        assertEquals(
            listOf("南瓜磅蛋糕", "橘子磅蛋糕", "磅蛋糕", "黑糖磅蛋糕"),
            filtered.recipes.map { it.nameZh },
        )

        viewModel.resetRecipeFilters()
        viewModel.togglePantryIngredient("flour")
        viewModel.togglePantryIngredient("sugar")
        advanceUntilIdle()
        val matched = assertIs<CookingUiState.Ready>(viewModel.uiState.value)
        assertTrue(matched.ingredientMatches.any { it.recipe.nameZh == "磅蛋糕" })
        job.cancel()
    }

    @Test
    fun `tracks and batch toggles learned recipes with status filtering`() = runTest {
        val catalog = loadCookingCatalog()
        val viewModel = CookingViewModel(
            contentRepository = FakeCookingContentSource(catalog),
            progressRepository = createProgressRepository(catalog),
            savedStateHandle = SavedStateHandle(),
        )
        val job = viewModel.uiState.launchIn(backgroundScope)
        advanceUntilIdle()

        val initial = assertIs<CookingUiState.Ready>(viewModel.uiState.value)
        assertEquals(0, initial.learnedCount)
        val firstThree = initial.recipes.take(3).mapTo(LinkedHashSet()) { it.id }

        viewModel.batchSetLearned(firstThree, learned = true)
        advanceUntilIdle()
        val afterBatch = assertIs<CookingUiState.Ready>(viewModel.uiState.value)
        assertEquals(3, afterBatch.learnedCount)

        viewModel.setStatusFilter(CookingStatusFilter.Learned)
        advanceUntilIdle()
        val learnedOnly = assertIs<CookingUiState.Ready>(viewModel.uiState.value)
        assertEquals(3, learnedOnly.recipes.size)

        viewModel.toggleLearned(firstThree.first())
        advanceUntilIdle()
        val afterToggle = assertIs<CookingUiState.Ready>(viewModel.uiState.value)
        assertEquals(2, afterToggle.learnedCount)
        assertEquals(2, afterToggle.recipes.size)
        job.cancel()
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
                    songs = emptySet(),
                    recipes = catalog.recipeIds,
                )
            },
        )
    }

    private fun loadCookingCatalog(): ContentCatalog = ContentCatalog.EMPTY.copy(
        cooking = ContentCodec.decode<CookingCatalog>(readContentAsset("cooking.json")),
        cookingGroups = ContentCodec.decode<CookingGroups>(readContentAsset("cooking-groups.json")),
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

    private class FakeCookingContentSource(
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
