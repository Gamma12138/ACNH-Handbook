package com.devil.acnhandbook.feature.islanders

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.devil.acnhandbook.designsystem.AcnhContentContainer
import com.devil.acnhandbook.designsystem.AcnhErrorState
import com.devil.acnhandbook.designsystem.AcnhLoadingState

@Composable
fun IslandersRoute(
    onOpenSettings: () -> Unit = {},
    viewModel: IslandersViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    AcnhContentContainer {
        when (val current = state) {
            is IslandersUiState.Loading -> AcnhLoadingState("正在加载岛民与活动数据…")
            is IslandersUiState.Error -> AcnhErrorState(
                message = current.message,
                onRetry = viewModel::retryLoad,
            )
            is IslandersUiState.Ready -> IslandersScreen(
                state = current,
                onSelectTab = viewModel::selectTab,
                onSelectNpcMode = viewModel::selectNpcMode,
                onSelectFlowMode = viewModel::selectFlowMode,
                onSelectEventsMode = viewModel::selectEventsMode,
                onVillagerQueryChange = viewModel::setVillagerQuery,
                onVillagerSpeciesChange = viewModel::setVillagerSpecies,
                onVillagerPersonalityChange = viewModel::setVillagerPersonality,
                onVillagerGenderChange = viewModel::setVillagerGender,
                onVillagerHobbyChange = viewModel::setVillagerHobby,
                onVillagerBirthdayMonthChange = viewModel::setVillagerBirthdayMonth,
                onVillagerMetFilterChange = viewModel::setVillagerMetFilter,
                onVillagerPhotoFilterChange = viewModel::setVillagerPhotoFilter,
                onResetVillagerFilters = viewModel::resetVillagerFilters,
                onNpcQueryChange = viewModel::setNpcQuery,
                onNpcCategoryChange = viewModel::setNpcCategory,
                onNpcArchiveScopeChange = viewModel::setNpcArchiveScope,
                onNpcPlatformChange = viewModel::setNpcPlatform,
                onNpcMetFilterChange = viewModel::setNpcMetFilter,
                onNpcPhotoFilterChange = viewModel::setNpcPhotoFilter,
                onResetNpcFilters = viewModel::resetNpcFilters,
                onToggleMet = viewModel::toggleMet,
                onTogglePhoto = viewModel::togglePhoto,
                onBatchSetMet = viewModel::batchSetMet,
                onBatchSetPhoto = viewModel::batchSetPhoto,
                onSetFestivalMonth = viewModel::setFestivalMonth,
                onSetShoppingMonth = viewModel::setShoppingMonth,
                onSetShoppingType = viewModel::setShoppingType,
                onSetBirthdayBrowseMonth = viewModel::setBirthdayBrowseMonth,
                onOpenSettings = onOpenSettings,
                onSetFriendshipMeterScore = viewModel::setFriendshipMeterScore,
            )
        }
    }
}
