package com.devil.acnhandbook.feature.islanders

import com.devil.acnhandbook.designsystem.AcnhAlertDialog
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.devil.acnhandbook.designsystem.AcnhOrdinancePickerSheet
import com.devil.acnhandbook.designsystem.AcnhSearchField
import com.devil.acnhandbook.designsystem.AcnhSegmentedTabs
import com.devil.acnhandbook.designsystem.rememberAcnhAdaptiveLayout
import com.devil.acnhandbook.domain.islanders.ArchiveNpcScope
import com.devil.acnhandbook.domain.islanders.IslandRatingInput
import com.devil.acnhandbook.domain.islanders.ProgressFilter
import com.devil.acnhandbook.domain.save.IslandersGroup
import com.devil.acnhandbook.domain.save.TurnipPattern
import com.devil.acnhandbook.model.IslandOrdinance
import com.devil.acnhandbook.model.Npc
import com.devil.acnhandbook.model.Villager

@Composable
internal fun IslandersScreen(
    state: IslandersUiState.Ready,
    onSelectTab: (IslandersTab) -> Unit,
    onSelectTodayMode: (TodaySubMode) -> Unit,
    onSelectNpcMode: (NpcDirectoryMode) -> Unit,
    onSelectFlowMode: (FlowGuideMode) -> Unit,
    onSelectEventsMode: (EventsGuideMode) -> Unit,
    onVillagerQueryChange: (String) -> Unit,
    onVillagerSpeciesChange: (String?) -> Unit,
    onVillagerPersonalityChange: (String?) -> Unit,
    onVillagerGenderChange: (String?) -> Unit,
    onVillagerHobbyChange: (String?) -> Unit,
    onVillagerBirthdayMonthChange: (Int?) -> Unit,
    onVillagerResidentFilterChange: (ProgressFilter) -> Unit,
    onVillagerMetFilterChange: (ProgressFilter) -> Unit,
    onVillagerPhotoFilterChange: (ProgressFilter) -> Unit,
    onResetVillagerFilters: () -> Unit,
    onNpcQueryChange: (String) -> Unit,
    onNpcCategoryChange: (String?) -> Unit,
    onNpcArchiveScopeChange: (ArchiveNpcScope) -> Unit,
    onNpcPlatformChange: (String?) -> Unit,
    onNpcMetFilterChange: (ProgressFilter) -> Unit,
    onNpcPhotoFilterChange: (ProgressFilter) -> Unit,
    onResetNpcFilters: () -> Unit,
    onToggleResident: (String, String?) -> Unit,
    onToggleMet: (IslandersGroup, String) -> Unit,
    onTogglePhoto: (IslandersGroup, String) -> Unit,
    onBatchSetMet: (IslandersGroup, Set<String>, Boolean) -> Unit,
    onBatchSetPhoto: (IslandersGroup, Set<String>, Boolean) -> Unit,
    onSetFestivalMonth: (Int?) -> Unit,
    onSetShoppingMonth: (Int?) -> Unit,
    onSetShoppingType: (String?) -> Unit,
    onSetBirthdayBrowseMonth: (Int?) -> Unit,
    onSetTurnipSundayPrice: (Int?) -> Unit,
    onSetTurnipHalfDayPrice: (Int, Int?) -> Unit,
    onSetTurnipPreviousPattern: (TurnipPattern?) -> Unit,
    onClearTurnipWeek: () -> Unit,
    onOpenSettings: () -> Unit,
    onSetFriendshipMeterScore: (Int) -> Unit,
    onSaveIslandRating: (IslandRatingInput) -> Unit = {},
    onToggleGuideTopic: (String) -> Unit = {},
    onExpandGuideTopic: (String) -> Unit = {},
    onToggleCritterDonated: (String) -> Unit = {},
    onSetIslandOrdinance: (IslandOrdinance) -> Unit = {},
    pendingVillagerId: String? = null,
    onConsumePendingVillager: () -> Unit = {},
    onDismissLinkedVillager: () -> Unit = {},
    pendingOpenToday: Boolean = false,
    onConsumePendingOpenToday: () -> Unit = {},
    onOpenFavoriteSong: (String) -> Unit = {},
    onOpenMuseumCritters: (kindWire: String?, leavingSoonOnly: Boolean, missingOnly: Boolean) -> Unit = { _, _, _ -> },
) {
    val adaptive = rememberAcnhAdaptiveLayout()
    val compactHeight = adaptive.isCompactHeight

    var manageResidents by rememberSaveable { mutableStateOf(false) }
    var pendingUnmark by rememberSaveable { mutableStateOf(emptyList<String>()) }
    val toggleMet: (String) -> Unit = { id ->
        if (id in state.residentVillagers && id in state.metVillagers) {
            pendingUnmark = listOf(id)
        } else {
            onToggleMet(IslandersGroup.Villagers, id)
        }
    }
    var linkedVillager by rememberSaveable { mutableStateOf(false) }
    var selectedVillagerId by rememberSaveable { mutableStateOf<String?>(null) }
    var selectedNpcId by rememberSaveable { mutableStateOf<String?>(null) }
    var showVillagerFilterSheet by rememberSaveable { mutableStateOf(false) }
    var pendingFocusGuideTopic by rememberSaveable { mutableStateOf<String?>(null) }
    var showOrdinancePicker by rememberSaveable { mutableStateOf(false) }

    LaunchedEffect(pendingVillagerId, state.allVillagers) {
        val targetId = pendingVillagerId ?: return@LaunchedEffect
        if (state.allVillagers.any { it.id == targetId }) {
            selectedNpcId = null
            showVillagerFilterSheet = false
            linkedVillager = true
            selectedVillagerId = targetId
        }
        onConsumePendingVillager()
    }
    LaunchedEffect(pendingOpenToday) {
        if (pendingOpenToday) {
            onSelectTab(IslandersTab.Today)
            onSelectTodayMode(TodaySubMode.Dashboard)
            onConsumePendingOpenToday()
        }
    }

    val selectedVillager = remember(selectedVillagerId, state.allVillagers) {
        selectedVillagerId?.let { id -> state.allVillagers.firstOrNull { it.id == id } }
    }
    val selectedNpc = remember(selectedNpcId, state.allActiveNpcs, state.allArchiveNpcs) {
        selectedNpcId?.let { id ->
            state.allActiveNpcs.firstOrNull { it.id == id }
                ?: state.allArchiveNpcs.firstOrNull { it.id == id }
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        if (compactHeight) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IslandersPrimaryTabs(
                    selected = state.options.selectedTab,
                    onSelect = onSelectTab,
                    compact = true,
                    modifier = Modifier.weight(0.62f),
                )
                when (state.options.selectedTab) {
                    IslandersTab.Villagers -> AcnhSearchField(
                        query = state.options.villagerFilters.query,
                        placeholder = stringResource(R.string.islanders_search_villagers_compact),
                        onQueryChange = onVillagerQueryChange,
                        modifier = Modifier.weight(0.38f),
                    )
                    IslandersTab.Npcs -> {
                        val isArchive = state.options.npcMode == NpcDirectoryMode.Archive
                        val npcQuery = if (isArchive) {
                            state.options.archiveNpcFilters.query
                        } else {
                            state.options.activeNpcFilters.query
                        }
                        AcnhSearchField(
                            query = npcQuery,
                            placeholder = stringResource(R.string.islanders_search_npcs_compact),
                            onQueryChange = onNpcQueryChange,
                            modifier = Modifier.weight(0.38f),
                        )
                    }
                    IslandersTab.Today, IslandersTab.Flows, IslandersTab.Events -> Unit
                }
            }
        } else {
            IslandersPrimaryTabs(
                selected = state.options.selectedTab,
                onSelect = onSelectTab,
                compact = false,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
            )
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
        ) {
            when (state.options.selectedTab) {
                IslandersTab.Villagers -> VillagersTabContent(
                    state = state,
                    compactHeight = compactHeight,
                    showPinnedControls = !compactHeight,
                    onQueryChange = onVillagerQueryChange,
                    onResidentFilterChange = onVillagerResidentFilterChange,
                    onMetFilterChange = onVillagerMetFilterChange,
                    onPhotoFilterChange = onVillagerPhotoFilterChange,
                    onOpenFilterSheet = { showVillagerFilterSheet = true },
                    onResetFilters = onResetVillagerFilters,
                    onToggleMet = toggleMet,
                    onTogglePhoto = { id -> onTogglePhoto(IslandersGroup.Villagers, id) },
                    onBatchSetMet = { ids, met ->
                        if (!met && ids.any { it in state.residentVillagers && it in state.metVillagers }) {
                            pendingUnmark = ids.toList()
                        } else {
                            onBatchSetMet(IslandersGroup.Villagers, ids, met)
                        }
                    },
                    onBatchSetPhoto = { ids, hasPhoto -> onBatchSetPhoto(IslandersGroup.Villagers, ids, hasPhoto) },
                    onOpenVillagerDetail = { selectedVillagerId = it.id },
                    onOpenOrdinancePicker = { showOrdinancePicker = true },
                )

                IslandersTab.Today -> TodayTabContent(
                    state = state,
                    compactHeight = compactHeight,
                    onSelectTodayMode = onSelectTodayMode,
                    onOpenVillagersTabForResidents = { manageResidents = true },
                    onOpenIslandGuide = {
                        pendingFocusGuideTopic = IslandGuideTopic.Facilities.name
                        onSelectTab(IslandersTab.Flows)
                        onSelectFlowMode(FlowGuideMode.Guide)
                    },
                    onOpenEventsTab = {
                        onSelectTab(IslandersTab.Events)
                        onSelectEventsMode(EventsGuideMode.Festivals)
                    },
                    onOpenSettings = onOpenSettings,
                    onOpenMuseumCritters = onOpenMuseumCritters,
                    onToggleCritterDonated = onToggleCritterDonated,
                    onOpenOrdinancePicker = { showOrdinancePicker = true },
                    onOpenVillagerDetail = { selectedVillagerId = it.id },
                    onSetTurnipSundayPrice = onSetTurnipSundayPrice,
                    onSetTurnipHalfDayPrice = onSetTurnipHalfDayPrice,
                    onSetTurnipPreviousPattern = onSetTurnipPreviousPattern,
                    onClearTurnipWeek = onClearTurnipWeek,
                )

                IslandersTab.Npcs -> NpcsTabContent(
                    state = state,
                    compactHeight = compactHeight,
                    showPinnedControls = !compactHeight,
                    onSelectNpcMode = onSelectNpcMode,
                    onQueryChange = onNpcQueryChange,
                    onCategoryChange = onNpcCategoryChange,
                    onArchiveScopeChange = onNpcArchiveScopeChange,
                    onPlatformChange = onNpcPlatformChange,
                    onMetFilterChange = onNpcMetFilterChange,
                    onPhotoFilterChange = onNpcPhotoFilterChange,
                    onResetFilters = onResetNpcFilters,
                    onToggleMet = onToggleMet,
                    onTogglePhoto = onTogglePhoto,
                    onBatchSetMet = onBatchSetMet,
                    onBatchSetPhoto = onBatchSetPhoto,
                    onOpenNpcDetail = { selectedNpcId = it.id },
                )

                IslandersTab.Flows -> FlowsTabContent(
                    state = state,
                    compactHeight = compactHeight,
                    showPinnedControls = !compactHeight,
                    onSelectFlowMode = onSelectFlowMode,
                    onSetFriendshipMeterScore = onSetFriendshipMeterScore,
                    onSaveIslandRating = onSaveIslandRating,
                    onToggleGuideTopic = onToggleGuideTopic,
                    onExpandGuideTopic = onExpandGuideTopic,
                    onSetIslandOrdinance = onSetIslandOrdinance,
                    onOpenMuseumCritters = onOpenMuseumCritters,
                    pendingFocusGuideTopic = pendingFocusGuideTopic,
                    onConsumePendingFocusGuideTopic = { pendingFocusGuideTopic = null },
                    onOpenVillagerDetail = { selectedVillagerId = it.id },
                    onOpenNpcDetail = { selectedNpcId = it.id },
                )

                IslandersTab.Events -> EventsTabContent(
                    state = state,
                    compactHeight = compactHeight,
                    showPinnedControls = !compactHeight,
                    onSelectEventsMode = onSelectEventsMode,
                    onSetFestivalMonth = onSetFestivalMonth,
                    onSetShoppingMonth = onSetShoppingMonth,
                    onSetShoppingType = onSetShoppingType,
                    onSetBirthdayBrowseMonth = onSetBirthdayBrowseMonth,
                    onOpenSettings = onOpenSettings,
                    onOpenVillagerDetail = { selectedVillagerId = it.id },
                    onOpenNpcDetail = { selectedNpcId = it.id },
                )
            }
        }
    }

    if (showOrdinancePicker) {
        AcnhOrdinancePickerSheet(
            selectedOrdinance = state.islandOrdinance,
            onSelect = onSetIslandOrdinance,
            onDismiss = { showOrdinancePicker = false },
        )
    }

    if (manageResidents && selectedVillager == null) {
        ResidentManager(
            state = state,
            onAdd = { id -> onToggleResident(id, null) },
            onOpen = { selectedVillagerId = it },
            onDismiss = { manageResidents = false },
        )
    }

    selectedVillager?.let { villager ->
        VillagerDetailSheet(
            villager = villager,
            today = state.today,
            currentTime = state.currentTime,
            islandOrdinance = state.islandOrdinance,
            resident = villager.id in state.residentVillagers,
            residentCount = state.residentsOrdered.size,
            residentsOrdered = state.residentsOrdered,
            allVillagers = state.allVillagers,
            met = villager.id in state.metVillagers,
            hasPhoto = villager.id in state.photoVillagers,
            onToggleResident = { replaceId -> onToggleResident(villager.id, replaceId) },
            onToggleMet = { toggleMet(villager.id) },
            onTogglePhoto = { onTogglePhoto(IslandersGroup.Villagers, villager.id) },
            onOpenFavoriteSong = { query ->
                selectedVillagerId = null
                linkedVillager = false
                onOpenFavoriteSong(query)
            },
            onDismiss = {
                selectedVillagerId = null
                if (linkedVillager) {
                    linkedVillager = false
                    onDismissLinkedVillager()
                }
            },
        )
    }

    if (pendingUnmark.isNotEmpty()) {
        AcnhAlertDialog(
            title = stringResource(R.string.islanders_batch_unmark_met),
            summary = stringResource(R.string.islanders_unmark_keep_resident, pendingUnmark.size),
            confirmLabel = stringResource(R.string.islanders_batch_unmark_met),
            dismissLabel = stringResource(android.R.string.cancel),
            onDismissRequest = { pendingUnmark = emptyList() },
            onConfirm = {
                onBatchSetMet(IslandersGroup.Villagers, pendingUnmark.toSet(), false)
                pendingUnmark = emptyList()
            },
        )
    }

    selectedNpc?.let { npc ->
        val group = if (npc.isArchive) IslandersGroup.Archive else IslandersGroup.Npcs
        val metSet = if (npc.isArchive) state.metArchiveNpcs else state.metActiveNpcs
        val photoSet = if (npc.isArchive) state.photoArchiveNpcs else state.photoActiveNpcs
        NpcDetailSheet(
            npc = npc,
            accessEntry = state.npcAccess[npc.id],
            met = npc.id in metSet,
            hasPhoto = npc.id in photoSet,
            onToggleMet = { onToggleMet(group, npc.id) },
            onTogglePhoto = { onTogglePhoto(group, npc.id) },
            onDismiss = { selectedNpcId = null },
        )
    }

    if (showVillagerFilterSheet) {
        VillagerFilterSheet(
            filters = state.options.villagerFilters,
            resultCount = state.villagers.size,
            speciesOptions = state.speciesOptions,
            personalityOptions = state.personalityOptions,
            genderOptions = state.genderOptions,
            hobbyOptions = state.hobbyOptions,
            onPersonalityChange = onVillagerPersonalityChange,
            onGenderChange = onVillagerGenderChange,
            onHobbyChange = onVillagerHobbyChange,
            onBirthdayMonthChange = onVillagerBirthdayMonthChange,
            onSpeciesChange = onVillagerSpeciesChange,
            onReset = onResetVillagerFilters,
            onDismiss = { showVillagerFilterSheet = false },
        )
    }
}

@Composable
private fun IslandersPrimaryTabs(
    selected: IslandersTab,
    onSelect: (IslandersTab) -> Unit,
    compact: Boolean,
    modifier: Modifier = Modifier,
) {
    AcnhSegmentedTabs(
        options = IslandersTab.entries.map { stringResource(it.labelRes) },
        selectedIndex = IslandersTab.entries.indexOf(selected).coerceAtLeast(0),
        onSelect = { index ->
            IslandersTab.entries.getOrNull(index)?.let(onSelect)
        },
        compact = compact,
        modifier = modifier,
    )
}
