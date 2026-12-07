package com.devil.acnhandbook.feature.flowers

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.devil.acnhandbook.designsystem.AcnhContentContainer
import com.devil.acnhandbook.designsystem.AcnhErrorState
import com.devil.acnhandbook.designsystem.AcnhLoadingState

@Composable
fun FlowersRoute(
    viewModel: FlowersViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    AcnhContentContainer {
        when (val current = state) {
            is FlowersUiState.Loading -> AcnhLoadingState("正在加载花卉基因与培育路线…")
            is FlowersUiState.Error -> AcnhErrorState(
                message = current.message,
                onRetry = viewModel::retryLoad,
            )
            is FlowersUiState.Ready -> FlowersScreen(
                state = current,
                onSelectTab = viewModel::selectTab,
                onSelectSpecies = viewModel::selectSpecies,
                onSelectTargetColor = viewModel::selectTargetColor,
                onSelectParent = viewModel::selectParent,
                onSwapParents = viewModel::swapParents,
                onTryStepInCalculator = viewModel::tryStepInCalculator,
                onOpenRouteForColor = viewModel::openRouteForColor,
                onToggleExpandedOutcome = viewModel::toggleExpandedOutcome,
                onToggleStepCompleted = viewModel::toggleRouteStepCompleted,
                onSaveRouteNote = viewModel::saveRouteNote,
            )
        }
    }
}
