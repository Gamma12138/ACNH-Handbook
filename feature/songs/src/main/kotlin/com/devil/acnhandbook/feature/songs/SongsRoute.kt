package com.devil.acnhandbook.feature.songs

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.res.stringResource
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.devil.acnhandbook.designsystem.AcnhContentContainer
import com.devil.acnhandbook.designsystem.AcnhErrorState
import com.devil.acnhandbook.designsystem.AcnhLoadingState

@Composable
fun SongsRoute(
    pendingSongQuery: String? = null,
    onConsumePendingSongQuery: () -> Unit = {},
    onNavigateToVillager: (String) -> Unit = {},
    viewModel: SongsViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val selectedSpectrum by viewModel.selectedSpectrum.collectAsStateWithLifecycle()

    AcnhContentContainer {
        when (val current = state) {
            is SongsUiState.Loading -> AcnhLoadingState(stringResource(R.string.songs_loading))
            is SongsUiState.Error -> AcnhErrorState(
                message = current.message ?: stringResource(R.string.songs_load_error),
                onRetry = viewModel::retryLoad,
            )
            is SongsUiState.Ready -> SongsScreen(
                state = current,
                spectrumState = selectedSpectrum,
                onQueryChange = viewModel::setQuery,
                onStatusFilterChange = viewModel::setStatusFilter,
                onMoodFilterChange = viewModel::setMoodFilter,
                onSortOrderChange = viewModel::setSortOrder,
                onInspectSong = viewModel::selectSongSpectrum,
                onResetFilters = viewModel::resetFilters,
                onToggleOwned = viewModel::toggleOwned,
                onBatchSetOwned = viewModel::batchSetOwned,
                pendingSongQuery = pendingSongQuery,
                onConsumePendingSongQuery = onConsumePendingSongQuery,
                onNavigateToVillager = onNavigateToVillager,
            )
        }
    }
}
