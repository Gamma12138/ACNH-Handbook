package com.devil.acnhandbook.feature.islanders

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.res.stringResource
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.devil.acnhandbook.designsystem.AcnhContentContainer
import com.devil.acnhandbook.designsystem.AcnhErrorState
import com.devil.acnhandbook.designsystem.AcnhLoadingState

@Composable
fun IslandersRoute(
    onOpenSettings: () -> Unit = {},
    pendingVillagerId: String? = null,
    onConsumePendingVillager: () -> Unit = {},
    onDismissLinkedVillager: () -> Unit = {},
    pendingOpenToday: Boolean = false,
    onConsumePendingOpenToday: () -> Unit = {},
    onOpenFavoriteSong: (String) -> Unit = {},
    onOpenMuseumCritters: (kindWire: String?, leavingSoonOnly: Boolean, missingOnly: Boolean) -> Unit = { _, _, _ -> },
    viewModel: IslandersViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    AcnhContentContainer {
        when (val current = state) {
            is IslandersUiState.Loading -> AcnhLoadingState(stringResource(R.string.islanders_loading))
            is IslandersUiState.Error -> AcnhErrorState(
                message = current.message ?: stringResource(R.string.islanders_load_error),
                onRetry = viewModel::retryLoad,
            )
            is IslandersUiState.Ready -> IslandersScreen(
                state = current,
                onSelectTab = viewModel::selectTab,
                onSelectTodayMode = viewModel::selectTodayMode,
                onSelectNpcMode = viewModel::selectNpcMode,
                onSelectFlowMode = viewModel::selectFlowMode,
                onSelectEventsMode = viewModel::selectEventsMode,
                onVillagerQueryChange = viewModel::setVillagerQuery,
                onVillagerSpeciesChange = viewModel::setVillagerSpecies,
                onVillagerPersonalityChange = viewModel::setVillagerPersonality,
                onVillagerGenderChange = viewModel::setVillagerGender,
                onVillagerHobbyChange = viewModel::setVillagerHobby,
                onVillagerBirthdayMonthChange = viewModel::setVillagerBirthdayMonth,
                onVillagerResidentFilterChange = viewModel::setVillagerResidentFilter,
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
                onToggleResident = viewModel::toggleResident,
                onToggleMet = viewModel::toggleMet,
                onTogglePhoto = viewModel::togglePhoto,
                onBatchSetMet = viewModel::batchSetMet,
                onBatchSetPhoto = viewModel::batchSetPhoto,
                onSetFestivalMonth = viewModel::setFestivalMonth,
                onSetShoppingMonth = viewModel::setShoppingMonth,
                onSetShoppingType = viewModel::setShoppingType,
                onSetBirthdayBrowseMonth = viewModel::setBirthdayBrowseMonth,
                onSetTurnipSundayPrice = viewModel::setTurnipSundayPrice,
                onSetTurnipHalfDayPrice = viewModel::setTurnipHalfDayPrice,
                onSetTurnipPreviousPattern = viewModel::setTurnipPreviousPattern,
                onClearTurnipWeek = viewModel::clearTurnipWeek,
                onOpenSettings = onOpenSettings,
                onSetFriendshipMeterScore = viewModel::setFriendshipMeterScore,
                onSaveIslandRating = viewModel::saveIslandRating,
                onToggleGuideTopic = viewModel::toggleGuideTopic,
                onExpandGuideTopic = viewModel::expandGuideTopic,
                onToggleCritterDonated = viewModel::toggleCritterDonated,
                onSetIslandOrdinance = viewModel::setIslandOrdinance,
                pendingVillagerId = pendingVillagerId,
                onConsumePendingVillager = onConsumePendingVillager,
                onDismissLinkedVillager = onDismissLinkedVillager,
                pendingOpenToday = pendingOpenToday,
                onConsumePendingOpenToday = onConsumePendingOpenToday,
                onOpenFavoriteSong = onOpenFavoriteSong,
                onOpenMuseumCritters = onOpenMuseumCritters,
            )
        }
    }
}
