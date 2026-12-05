package com.devil.acnhandbook.feature.islanders

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.devil.acnhandbook.designsystem.rememberAcnhAdaptiveLayout
import com.devil.acnhandbook.domain.islanders.ArchiveNpcScope
import com.devil.acnhandbook.domain.islanders.ProgressFilter
import com.devil.acnhandbook.domain.save.IslandersGroup
import com.devil.acnhandbook.model.Npc
import com.devil.acnhandbook.model.Villager

@Composable
internal fun IslandersScreen(
    state: IslandersUiState.Ready,
    onSelectTab: (IslandersTab) -> Unit,
    onSelectNpcMode: (NpcDirectoryMode) -> Unit,
    onSelectFlowMode: (FlowGuideMode) -> Unit,
    onSelectEventsMode: (EventsGuideMode) -> Unit,
    onVillagerQueryChange: (String) -> Unit,
    onVillagerSpeciesChange: (String?) -> Unit,
    onVillagerPersonalityChange: (String?) -> Unit,
    onVillagerGenderChange: (String?) -> Unit,
    onVillagerHobbyChange: (String?) -> Unit,
    onVillagerBirthdayMonthChange: (Int?) -> Unit,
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
    onToggleMet: (IslandersGroup, String) -> Unit,
    onTogglePhoto: (IslandersGroup, String) -> Unit,
    onSetFestivalMonth: (Int?) -> Unit,
    onSetShoppingMonth: (Int?) -> Unit,
    onSetShoppingType: (String?) -> Unit,
    onSetBirthdayBrowseMonth: (Int) -> Unit,
    onSaveBirthday: (Int, Int) -> Unit,
    onClearBirthday: () -> Unit,
) {
    val adaptive = rememberAcnhAdaptiveLayout()
    val compactHeight = adaptive.isCompactHeight

    var selectedVillagerId by remember { mutableStateOf<String?>(null) }
    var selectedNpcId by remember { mutableStateOf<String?>(null) }
    var showVillagerFilterSheet by remember { mutableStateOf(false) }
    var showBirthdayPicker by remember { mutableStateOf(false) }

    val selectedVillager = remember(selectedVillagerId, state.allVillagers) {
        selectedVillagerId?.let { id -> state.allVillagers.firstOrNull { it.id == id } }
    }
    val selectedNpc = remember(selectedNpcId, state.allActiveNpcs, state.archiveNpcs) {
        selectedNpcId?.let { id ->
            state.allActiveNpcs.firstOrNull { it.id == id }
                ?: state.archiveNpcs.firstOrNull { it.id == id }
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
                    modifier = Modifier.weight(1f),
                )
                when (state.options.selectedTab) {
                    IslandersTab.Villagers -> IslandersSearchField(
                        query = state.options.villagerFilters.query,
                        placeholder = "搜索岛民…",
                        onQueryChange = onVillagerQueryChange,
                        modifier = Modifier.weight(1f),
                    )
                    IslandersTab.Npcs -> {
                        val isArchive = state.options.npcMode == NpcDirectoryMode.Archive
                        val npcQuery = if (isArchive) {
                            state.options.archiveNpcFilters.query
                        } else {
                            state.options.activeNpcFilters.query
                        }
                        IslandersSearchField(
                            query = npcQuery,
                            placeholder = "搜索 NPC…",
                            onQueryChange = onNpcQueryChange,
                            modifier = Modifier.weight(1f),
                        )
                    }
                    IslandersTab.Flows, IslandersTab.Events -> Unit
                }
            }
        } else {
            IslandersPrimaryTabs(
                selected = state.options.selectedTab,
                onSelect = onSelectTab,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
            )
        }

        AnimatedContent(
            targetState = state.options.selectedTab,
            transitionSpec = { fadeIn() togetherWith fadeOut() },
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            label = "islanders_tab_content",
        ) { tab ->
            when (tab) {
                IslandersTab.Villagers -> VillagersTabContent(
                    state = state,
                    compactHeight = compactHeight,
                    showPinnedControls = !compactHeight,
                    onQueryChange = onVillagerQueryChange,
                    onMetFilterChange = onVillagerMetFilterChange,
                    onPhotoFilterChange = onVillagerPhotoFilterChange,
                    onOpenFilterSheet = { showVillagerFilterSheet = true },
                    onResetFilters = onResetVillagerFilters,
                    onToggleMet = { id -> onToggleMet(IslandersGroup.Villagers, id) },
                    onTogglePhoto = { id -> onTogglePhoto(IslandersGroup.Villagers, id) },
                    onOpenVillagerDetail = { selectedVillagerId = it.id },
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
                    onOpenNpcDetail = { selectedNpcId = it.id },
                )

                IslandersTab.Flows -> FlowsTabContent(
                    state = state,
                    compactHeight = compactHeight,
                    showPinnedControls = !compactHeight,
                    onSelectFlowMode = onSelectFlowMode,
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
                    onOpenBirthdayPicker = { showBirthdayPicker = true },
                    onOpenVillagerDetail = { selectedVillagerId = it.id },
                    onOpenNpcDetail = { selectedNpcId = it.id },
                )
            }
        }
    }

    selectedVillager?.let { villager ->
        VillagerDetailSheet(
            villager = villager,
            today = state.today,
            met = villager.id in state.metVillagers,
            hasPhoto = villager.id in state.photoVillagers,
            onToggleMet = { onToggleMet(IslandersGroup.Villagers, villager.id) },
            onTogglePhoto = { onTogglePhoto(IslandersGroup.Villagers, villager.id) },
            onDismiss = { selectedVillagerId = null },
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

    if (showBirthdayPicker) {
        BirthdayPickerSheet(
            initialMonth = state.playerBirthday?.month ?: state.today.monthValue,
            initialDay = state.playerBirthday?.day,
            onSave = onSaveBirthday,
            onClear = onClearBirthday,
            onDismiss = { showBirthdayPicker = false },
        )
    }
}

@Composable
private fun IslandersPrimaryTabs(
    selected: IslandersTab,
    onSelect: (IslandersTab) -> Unit,
    modifier: Modifier = Modifier,
) {
    SingleChoiceSegmentedButtonRow(modifier = modifier) {
        IslandersTab.entries.forEachIndexed { index, tab ->
            SegmentedButton(
                selected = selected == tab,
                onClick = { onSelect(tab) },
                shape = SegmentedButtonDefaults.itemShape(
                    index = index,
                    count = IslandersTab.entries.size,
                ),
            ) {
                Text(
                    text = tab.label,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}
