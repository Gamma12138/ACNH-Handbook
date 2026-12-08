package com.devil.acnhandbook.feature.museum

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.res.stringResource
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.devil.acnhandbook.designsystem.AcnhContentContainer
import com.devil.acnhandbook.designsystem.AcnhErrorState
import com.devil.acnhandbook.designsystem.AcnhLoadingState

@Composable
fun MuseumRoute(
    viewModel: MuseumViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    AcnhContentContainer {
        when (val current = state) {
            is MuseumUiState.Loading -> AcnhLoadingState(stringResource(R.string.museum_loading))
            is MuseumUiState.Error -> AcnhErrorState(
                message = current.message ?: stringResource(R.string.museum_load_error),
                onRetry = viewModel::retryLoad,
            )
            is MuseumUiState.Ready -> MuseumScreen(
                state = current,
                onSelectTab = viewModel::selectTab,
                onArtworkQueryChange = viewModel::setArtworkQuery,
                onArtworkKindChange = viewModel::setArtworkKind,
                onArtworkForgeryChange = viewModel::setArtworkForgery,
                onArtworkStatusChange = viewModel::setArtworkStatus,
                onResetArtworkFilters = viewModel::resetArtworkFilters,
                onToggleArtworkDonated = viewModel::toggleArtworkDonated,
                onBatchArtworkDonated = viewModel::batchSetArtworkDonated,
                onCritterQueryChange = viewModel::setCritterQuery,
                onCritterKindChange = viewModel::setCritterKind,
                onCritterMonthChange = viewModel::setCritterMonth,
                onCritterHourChange = viewModel::setCritterHour,
                onApplyCritterNowPreset = viewModel::applyCritterNowPreset,
                onSetCritterNowPreset = viewModel::setCritterNowPreset,
                onApplyCritterWindow = viewModel::applyCritterWindow,
                onCritterLeavingSoonChange = viewModel::setCritterLeavingSoonOnly,
                onCritterStatusChange = viewModel::setCritterStatus,
                onResetCritterFilters = viewModel::resetCritterFilters,
                onToggleCritterDonated = viewModel::toggleCritterDonated,
                onBatchCritterDonated = viewModel::batchSetCritterDonated,
                onFossilQueryChange = viewModel::setFossilQuery,
                onFossilStatusChange = viewModel::setFossilStatus,
                onFossilSortChange = viewModel::setFossilSort,
                onResetFossilFilters = viewModel::resetFossilFilters,
                onToggleFossilDonated = viewModel::toggleFossilDonated,
                onBatchFossilDonated = viewModel::batchSetFossilDonated,
                onSetIslandOrdinance = viewModel::setIslandOrdinance,
            )
        }
    }
}
