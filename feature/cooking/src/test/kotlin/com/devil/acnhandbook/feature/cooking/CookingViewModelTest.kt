package com.devil.acnhandbook.feature.cooking

import androidx.lifecycle.SavedStateHandle
import com.devil.acnhandbook.data.ContentDataSource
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
import kotlinx.coroutines.flow.launchIn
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
        assertTrue(matched.readyToCook.any { it.recipe.nameZh == "磅蛋糕" })
        job.cancel()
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
}
