package com.devil.acnhandbook.feature.cooking

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.devil.acnhandbook.designsystem.AcnhContentContainer
import com.devil.acnhandbook.designsystem.AcnhErrorState
import com.devil.acnhandbook.designsystem.AcnhLoadingState

@Composable
fun CookingRoute(
    viewModel: CookingViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    AcnhContentContainer {
        when (val current = state) {
            is CookingUiState.Loading -> AcnhLoadingState("正在准备小岛厨房食谱…")
            is CookingUiState.Error -> AcnhErrorState(
                message = current.message,
                onRetry = viewModel::retryLoad,
            )
            is CookingUiState.Ready -> CookingScreen(
                state = current,
                onSelectTab = viewModel::selectTab,
                onQueryChange = viewModel::setQuery,
                onCategoryChange = viewModel::setCategory,
                onStatusFilterChange = viewModel::setStatusFilter,
                onSelectedIngredientChange = viewModel::setSelectedIngredient,
                onSortOrderChange = viewModel::setSortOrder,
                onResetFilters = viewModel::resetRecipeFilters,
                onToggleLearned = viewModel::toggleLearned,
                onBatchSetLearned = viewModel::batchSetLearned,
                onTogglePantryIngredient = viewModel::togglePantryIngredient,
                onClearPantryIngredients = viewModel::clearPantryIngredients,
                onInspectRecipesUsingIngredient = viewModel::inspectRecipesUsingIngredient,
            )
        }
    }
}
