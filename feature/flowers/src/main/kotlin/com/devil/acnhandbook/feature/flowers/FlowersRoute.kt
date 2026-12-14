package com.devil.acnhandbook.feature.flowers

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.res.stringResource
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
            is FlowersUiState.Loading -> AcnhLoadingState(stringResource(R.string.flowers_loading))
            is FlowersUiState.Error -> AcnhErrorState(
                message = current.message ?: stringResource(R.string.flowers_load_error),
                onRetry = viewModel::retryLoad,
            )
            is FlowersUiState.Ready -> FlowersScreen(
                state = current,
                onSelectTab = viewModel::selectTab,
                onSelectSpecies = viewModel::selectSpecies,
                onSelectTargetColor = viewModel::selectTargetColor,
                onSelectParent = viewModel::selectParent,
                onMirrorParentAToB = viewModel::mirrorParentAToB,
                onTryStepInCalculator = viewModel::tryStepInCalculator,
                onOpenRouteForColor = viewModel::openRouteForColor,
                onToggleExpandedOutcome = viewModel::toggleExpandedOutcome,
                onToggleStepCompleted = viewModel::toggleRouteStepCompleted,
                onSaveRouteNote = viewModel::saveRouteNote,
                onSetIslandOrdinance = viewModel::setIslandOrdinance,
            )
        }
    }
}
