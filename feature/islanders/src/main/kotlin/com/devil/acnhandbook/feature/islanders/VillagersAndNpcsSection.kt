package com.devil.acnhandbook.feature.islanders

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.devil.acnhandbook.designsystem.AcnhAssetImage
import com.devil.acnhandbook.designsystem.AcnhBatchAction
import com.devil.acnhandbook.designsystem.AcnhBatchSelectionBar
import com.devil.acnhandbook.designsystem.AcnhCheckbox
import com.devil.acnhandbook.designsystem.AcnhCollectionCountHeader
import com.devil.acnhandbook.designsystem.AcnhDropdownFilterChip
import com.devil.acnhandbook.designsystem.AcnhEmptyState
import com.devil.acnhandbook.designsystem.AcnhFilterChip
import com.devil.acnhandbook.designsystem.AcnhHeroEyebrowPill
import com.devil.acnhandbook.designsystem.AcnhHeroSurface
import com.devil.acnhandbook.designsystem.AcnhIcons
import com.devil.acnhandbook.designsystem.AcnhResetFiltersChip
import com.devil.acnhandbook.designsystem.AcnhSelectableCard
import com.devil.acnhandbook.designsystem.AcnhSelectableCardDefaults
import com.devil.acnhandbook.designsystem.AcnhSearchField
import com.devil.acnhandbook.designsystem.AcnhSecondaryTabs
import com.devil.acnhandbook.designsystem.AcnhStatusTag
import com.devil.acnhandbook.designsystem.AcnhTestTags
import com.devil.acnhandbook.designsystem.AcnhStringSetSaver
import com.devil.acnhandbook.designsystem.AcnhTagTone
import com.devil.acnhandbook.designsystem.acnhVerticalScroll
import com.devil.acnhandbook.domain.islanders.ArchiveNpcScope
import com.devil.acnhandbook.domain.islanders.NpcFilterState
import com.devil.acnhandbook.domain.islanders.NpcPhotoSources
import com.devil.acnhandbook.domain.islanders.ProgressFilter
import com.devil.acnhandbook.domain.islanders.VillagerFilterState
import com.devil.acnhandbook.domain.save.IslandersGroup
import com.devil.acnhandbook.model.Npc
import com.devil.acnhandbook.model.NpcAccessEntry
import com.devil.acnhandbook.model.Villager

@Composable
internal fun VillagersTabContent(
    state: IslandersUiState.Ready,
    compactHeight: Boolean,
    showPinnedControls: Boolean,
    onQueryChange: (String) -> Unit,
    onResidentFilterChange: (ProgressFilter) -> Unit,
    onMetFilterChange: (ProgressFilter) -> Unit,
    onPhotoFilterChange: (ProgressFilter) -> Unit,
    onOpenFilterSheet: () -> Unit,
    onResetFilters: () -> Unit,
    onToggleMet: (String) -> Unit,
    onTogglePhoto: (String) -> Unit,
    onBatchSetMet: (Set<String>, Boolean) -> Unit,
    onBatchSetPhoto: (Set<String>, Boolean) -> Unit,
    onOpenVillagerDetail: (Villager) -> Unit,
) {
    val filters = state.options.villagerFilters
    val heroVillager = remember(state.allVillagers) {
        state.allVillagers.firstOrNull { it.nameEn == "Sherb" }
            ?: state.allVillagers.firstOrNull()
    }
    var batchMode by rememberSaveable { mutableStateOf(false) }
    var selectedBatchIds by rememberSaveable(stateSaver = AcnhStringSetSaver) {
        mutableStateOf(emptySet())
    }
    val toggleBatchId: (String) -> Unit = { id ->
        selectedBatchIds = if (id in selectedBatchIds) selectedBatchIds - id else selectedBatchIds + id
    }
    val enterBatchWithItem: (String) -> Unit = { id ->
        batchMode = true
        selectedBatchIds = selectedBatchIds + id
    }

    val visibleIds = remember(state.villagers) { state.villagers.map { it.id } }
    val visibleIdSet = remember(visibleIds) { visibleIds.toHashSet() }
    LaunchedEffect(visibleIds, batchMode) {
        if (batchMode && selectedBatchIds.any { it !in visibleIdSet }) {
            selectedBatchIds = selectedBatchIds.filterTo(LinkedHashSet()) { it in visibleIdSet }
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        if (showPinnedControls) {
            VillagerFilterControls(
                filters = filters,
                onQueryChange = onQueryChange,
                onResidentFilterChange = onResidentFilterChange,
                onMetFilterChange = onMetFilterChange,
                onPhotoFilterChange = onPhotoFilterChange,
                onOpenFilterSheet = onOpenFilterSheet,
                onResetFilters = onResetFilters,
                showSearch = true,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp),
            )
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
        ) {
            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 300.dp),
                modifier = Modifier
                    .fillMaxSize()
                    .testTag(AcnhTestTags.ISLANDERS_LIST)
                    .acnhVerticalScroll(),
                contentPadding = PaddingValues(
                    start = 16.dp,
                    end = 16.dp,
                    top = if (compactHeight) 6.dp else 8.dp,
                    bottom = if (batchMode) 112.dp else 24.dp,
                ),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                if (!showPinnedControls) {
                    item(span = { GridItemSpan(maxLineSpan) }, key = "villagers_inline_controls") {
                        VillagerFilterControls(
                            filters = filters,
                            onQueryChange = onQueryChange,
                            onResidentFilterChange = onResidentFilterChange,
                            onMetFilterChange = onMetFilterChange,
                            onPhotoFilterChange = onPhotoFilterChange,
                            onOpenFilterSheet = onOpenFilterSheet,
                            onResetFilters = onResetFilters,
                            showSearch = false,
                        )
                    }
                }

                item(span = { GridItemSpan(maxLineSpan) }, key = "villagers_hero") {
                    VillagersHeroHeader(
                        progress = state.progress,
                        spotlight = heroVillager,
                        onSpotlightClick = onOpenVillagerDetail,
                    )
                }

                item(span = { GridItemSpan(maxLineSpan) }, key = "villagers_count") {
                    AcnhCollectionCountHeader(
                        title = "岛民名单",
                        countSummary = "匹配 ${state.villagers.size} / ${state.progress.villagersTotal} 位",
                        batchActive = batchMode,
                        onEnterBatchMode = if (state.villagers.isNotEmpty()) {
                            { batchMode = true }
                        } else {
                            null
                        },
                    )
                }

                if (state.villagers.isEmpty()) {
                    item(span = { GridItemSpan(maxLineSpan) }, key = "villagers_empty") {
                        AcnhEmptyState(
                            title = "没有符合条件的岛民",
                            subtitle = "调整种族、性格、兴趣或清除关键词后即可恢复浏览",
                            icon = AcnhIcons.Islanders,
                            actionLabel = if (filters.hasAnyFilter) "重置筛选条件" else null,
                            onAction = if (filters.hasAnyFilter) onResetFilters else null,
                        )
                    }
                } else {
                    items(
                        items = state.villagers,
                        key = { it.id },
                        contentType = { "villager_card" },
                    ) { villager ->
                        VillagerGridCard(
                            villager = villager,
                            resident = villager.id in state.residentVillagers,
                            met = villager.id in state.metVillagers,
                            hasPhoto = villager.id in state.photoVillagers,
                            batchMode = batchMode,
                            selected = villager.id in selectedBatchIds,
                            onToggleMet = {
                                if (batchMode) toggleBatchId(villager.id) else onToggleMet(villager.id)
                            },
                            onTogglePhoto = {
                                if (batchMode) toggleBatchId(villager.id) else onTogglePhoto(villager.id)
                            },
                            onClick = {
                                if (batchMode) toggleBatchId(villager.id) else onOpenVillagerDetail(villager)
                            },
                            onLongClick = {
                                if (!batchMode) enterBatchWithItem(villager.id)
                            },
                        )
                    }
                }
            }

            val allVisibleSelected = visibleIds.isNotEmpty() && visibleIds.all { it in selectedBatchIds }
            val visibleSelectedIds = selectedBatchIds.filterTo(LinkedHashSet()) { it in visibleIdSet }
            AcnhBatchSelectionBar(
                visible = batchMode,
                selectedCount = visibleSelectedIds.size,
                totalVisibleCount = visibleIds.size,
                allVisibleSelected = allVisibleSelected,
                onToggleSelectAllVisible = {
                    selectedBatchIds = if (allVisibleSelected) {
                        selectedBatchIds - visibleIdSet
                    } else {
                        selectedBatchIds + visibleIds
                    }
                },
                onClearSelection = { selectedBatchIds = emptySet() },
                onExitBatchMode = {
                    batchMode = false
                    selectedBatchIds = emptySet()
                },
                actions = listOf(
                    AcnhBatchAction(
                        label = "标为已相遇",
                        emphasized = true,
                        onClick = {
                            onBatchSetMet(visibleSelectedIds, true)
                            selectedBatchIds = emptySet()
                            batchMode = false
                        },
                    ),
                    AcnhBatchAction(
                        label = "已有照片",
                        emphasized = true,
                        onClick = {
                            onBatchSetPhoto(visibleSelectedIds, true)
                            selectedBatchIds = emptySet()
                            batchMode = false
                        },
                    ),
                    AcnhBatchAction(
                        label = "取消相遇",
                        onClick = {
                            onBatchSetMet(visibleSelectedIds, false)
                            selectedBatchIds = emptySet()
                            batchMode = false
                        },
                    ),
                    AcnhBatchAction(
                        label = "取消照片",
                        onClick = {
                            onBatchSetPhoto(visibleSelectedIds, false)
                            selectedBatchIds = emptySet()
                            batchMode = false
                        },
                    ),
                ),
                modifier = Modifier.align(Alignment.BottomCenter),
            )
        }
    }
}

@Composable
private fun VillagersHeroHeader(
    progress: IslandersProgressSummary,
    spotlight: Villager?,
    onSpotlightClick: (Villager) -> Unit,
) {
    AcnhHeroSurface { palette ->
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                AcnhHeroEyebrowPill(
                    text = "ISLANDER FIELD NOTES",
                    palette = palette,
                    showAccentDot = true,
                )
                Text(
                    text = "岛民图鉴",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = palette.content,
                )
                Text(
                    text = "从初次打招呼到珍藏照片，记录曾停留小岛的每一位邻居",
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.content.copy(alpha = 0.88f),
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    AcnhHeroEyebrowPill(
                        text = "现居 ${progress.villagersResidents} / 10",
                        palette = palette,
                    )
                    AcnhHeroEyebrowPill(
                        text = "相遇 ${progress.villagersMet} / ${progress.villagersTotal}",
                        palette = palette,
                    )
                    AcnhHeroEyebrowPill(
                        text = "照片 ${progress.villagersPhotos} / ${progress.villagersTotal}",
                        palette = palette,
                    )
                }
            }

            if (spotlight != null) {
                AcnhAssetImage(
                    assetPath = spotlight.icon,
                    contentDescription = spotlight.name,
                    modifier = Modifier
                        .size(84.dp)
                        .clip(MaterialTheme.shapes.medium)
                        .clickable { onSpotlightClick(spotlight) },
                )
            }
        }
    }
}

@Composable
private fun VillagerFilterControls(
    filters: VillagerFilterState,
    onQueryChange: (String) -> Unit,
    onResidentFilterChange: (ProgressFilter) -> Unit,
    onMetFilterChange: (ProgressFilter) -> Unit,
    onPhotoFilterChange: (ProgressFilter) -> Unit,
    onOpenFilterSheet: () -> Unit,
    onResetFilters: () -> Unit,
    showSearch: Boolean,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        if (showSearch) {
            AcnhSearchField(
                query = filters.query,
                placeholder = "搜索岛民名称、口头禅、种族或性格",
                onQueryChange = onQueryChange,
                modifier = Modifier.fillMaxWidth(),
            )
        }

        val activeExtraCount = listOfNotNull(
            filters.speciesEn,
            filters.personalityEn,
            filters.genderEn,
            filters.hobbyEn,
            filters.birthdayMonth,
        ).size

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            AcnhFilterChip(
                selected = activeExtraCount > 0,
                onClick = onOpenFilterSheet,
                leadingIcon = {
                    if (activeExtraCount > 0) {
                        BadgedBox(
                            badge = { Badge { Text("$activeExtraCount") } },
                        ) {
                            Icon(AcnhIcons.Tune, contentDescription = null, modifier = Modifier.size(16.dp))
                        }
                    } else {
                        Icon(AcnhIcons.Tune, contentDescription = null, modifier = Modifier.size(16.dp))
                    }
                },
                label = { Text("属性筛选") },
            )

            ProgressFilterMenuChip(
                prefix = "现居",
                selected = filters.residentFilter,
                collectedLabel = "现居岛上",
                missingLabel = "非现居",
                onSelect = onResidentFilterChange,
            )

            ProgressFilterMenuChip(
                prefix = "相遇",
                selected = filters.metFilter,
                collectedLabel = "已相遇",
                missingLabel = "未相遇",
                onSelect = onMetFilterChange,
            )

            ProgressFilterMenuChip(
                prefix = "照片",
                selected = filters.photoFilter,
                collectedLabel = "有照片",
                missingLabel = "无照片",
                onSelect = onPhotoFilterChange,
            )

            AnimatedVisibility(visible = filters.hasAnyFilter) {
                AcnhResetFiltersChip(onClick = onResetFilters)
            }
        }
    }
}

@Composable
private fun VillagerGridCard(
    villager: Villager,
    resident: Boolean,
    met: Boolean,
    hasPhoto: Boolean,
    batchMode: Boolean,
    selected: Boolean,
    onToggleMet: () -> Unit,
    onTogglePhoto: () -> Unit,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
) {
    val isBatchSelected = batchMode && selected
    AcnhSelectableCard(
        selected = isBatchSelected,
        onClick = onClick,
        onLongClick = onLongClick,
        shape = MaterialTheme.shapes.medium,
        border = AcnhSelectableCardDefaults.border(isBatchSelected),
        containerColor = when {
            isBatchSelected -> AcnhSelectableCardDefaults.containerColor(true)
            met || resident -> MaterialTheme.colorScheme.surfaceContainerLow
            else -> MaterialTheme.colorScheme.surfaceContainerLowest
        },
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(modifier = Modifier.size(64.dp)) {
                    Surface(
                        shape = MaterialTheme.shapes.medium,
                        color = MaterialTheme.colorScheme.surfaceContainerHigh,
                        modifier = Modifier.fillMaxSize(),
                    ) {
                        AcnhAssetImage(
                            assetPath = villager.icon,
                            contentDescription = villager.name,
                            modifier = Modifier.padding(6.dp),
                        )
                    }
                    if (met) {
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .size(22.dp),
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = AcnhIcons.Check,
                                    contentDescription = "已相遇",
                                    tint = MaterialTheme.colorScheme.onPrimary,
                                    modifier = Modifier.size(14.dp),
                                )
                            }
                        }
                    }
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        if (resident) {
                            AcnhStatusTag(
                                text = "现居",
                                tone = AcnhTagTone.Positive,
                            )
                        }
                        AcnhStatusTag(
                            text = listOfNotNull(villager.species, villager.personality).joinToString(" · "),
                            tone = AcnhTagTone.Accent,
                        )
                        villager.birthday?.let { bday ->
                            AcnhStatusTag(text = bday, tone = AcnhTagTone.Neutral)
                        }
                    }
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.Bottom,
                    ) {
                        Text(
                            text = villager.name,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        villager.nameEn?.let { nameEn ->
                            Text(
                                text = nameEn,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                    val subtitle = buildString {
                        villager.hobby?.let { append("爱好 $it") }
                        val phrase = villager.catchphraseZh ?: villager.catchphrase
                        if (!phrase.isNullOrBlank()) {
                            if (isNotEmpty()) append(" · ")
                            append("“$phrase”")
                        }
                    }
                    if (subtitle.isNotEmpty()) {
                        Text(
                            text = subtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
                if (batchMode) {
                    AcnhCheckbox(
                        checked = selected,
                        onCheckedChange = { onClick() },
                    )
                }
            }

            if (!batchMode) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    ProgressTogglePill(
                        checked = met,
                        label = if (met) "已相遇" else "相遇",
                        icon = if (met) AcnhIcons.Check else AcnhIcons.Islanders,
                        onClick = onToggleMet,
                        modifier = Modifier.weight(1f),
                    )
                    ProgressTogglePill(
                        checked = hasPhoto,
                        label = if (hasPhoto) "已有照片" else "照片",
                        icon = if (hasPhoto) AcnhIcons.Check else AcnhIcons.PhotoCamera,
                        onClick = onTogglePhoto,
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }
    }
}

@Composable
internal fun NpcsTabContent(
    state: IslandersUiState.Ready,
    compactHeight: Boolean,
    showPinnedControls: Boolean,
    onSelectNpcMode: (NpcDirectoryMode) -> Unit,
    onQueryChange: (String) -> Unit,
    onCategoryChange: (String?) -> Unit,
    onArchiveScopeChange: (ArchiveNpcScope) -> Unit,
    onPlatformChange: (String?) -> Unit,
    onMetFilterChange: (ProgressFilter) -> Unit,
    onPhotoFilterChange: (ProgressFilter) -> Unit,
    onResetFilters: () -> Unit,
    onToggleMet: (IslandersGroup, String) -> Unit,
    onTogglePhoto: (IslandersGroup, String) -> Unit,
    onBatchSetMet: (IslandersGroup, Set<String>, Boolean) -> Unit,
    onBatchSetPhoto: (IslandersGroup, Set<String>, Boolean) -> Unit,
    onOpenNpcDetail: (Npc) -> Unit,
) {
    val isArchive = state.options.npcMode == NpcDirectoryMode.Archive
    val filters = if (isArchive) state.options.archiveNpcFilters else state.options.activeNpcFilters
    val currentGroup = if (isArchive) IslandersGroup.Archive else IslandersGroup.Npcs
    var batchMode by rememberSaveable { mutableStateOf(false) }
    var selectedBatchIds by rememberSaveable(stateSaver = AcnhStringSetSaver) {
        mutableStateOf(emptySet())
    }
    var lastNpcMode by rememberSaveable { mutableStateOf(state.options.npcMode) }
    LaunchedEffect(state.options.npcMode) {
        if (lastNpcMode != state.options.npcMode) {
            lastNpcMode = state.options.npcMode
            batchMode = false
            selectedBatchIds = emptySet()
        }
    }
    val toggleBatchId: (String) -> Unit = { id ->
        selectedBatchIds = if (id in selectedBatchIds) selectedBatchIds - id else selectedBatchIds + id
    }
    val enterBatchWithItem: (String) -> Unit = { id ->
        batchMode = true
        selectedBatchIds = selectedBatchIds + id
    }
    val selectableIds = remember(isArchive, state.activeNpcs, state.archiveNpcs) {
        if (isArchive) {
            state.archiveNpcs.filter { it.archiveStatus == Npc.ARCHIVE_CAMEO }.map { it.id }
        } else {
            state.activeNpcs.map { it.id }
        }
    }
    val selectableIdSet = remember(selectableIds) { selectableIds.toHashSet() }
    LaunchedEffect(selectableIds, batchMode) {
        if (batchMode && selectedBatchIds.any { it !in selectableIdSet }) {
            selectedBatchIds = selectedBatchIds.filterTo(LinkedHashSet()) { it in selectableIdSet }
        }
    }

    val visibleIds = remember(state.villagers) { state.villagers.map { it.id } }
    val visibleIdSet = remember(visibleIds) { visibleIds.toHashSet() }
    LaunchedEffect(visibleIds, batchMode) {
        if (batchMode && selectedBatchIds.any { it !in visibleIdSet }) {
            selectedBatchIds = selectedBatchIds.filterTo(LinkedHashSet()) { it in visibleIdSet }
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        if (showPinnedControls) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                NpcDirectorySwitch(
                    selected = state.options.npcMode,
                    activeCount = state.progress.activeNpcsTotal,
                    archiveCount = state.progress.archiveCameoTotal + state.progress.archiveAbsentTotal,
                    onSelect = onSelectNpcMode,
                )
                NpcFilterControls(
                    isArchive = isArchive,
                    filters = filters,
                    categories = state.activeNpcCategories,
                    platforms = state.archivePlatforms,
                    onQueryChange = onQueryChange,
                    onCategoryChange = onCategoryChange,
                    onArchiveScopeChange = onArchiveScopeChange,
                    onPlatformChange = onPlatformChange,
                    onMetFilterChange = onMetFilterChange,
                    onPhotoFilterChange = onPhotoFilterChange,
                    onResetFilters = onResetFilters,
                    showSearch = true,
                )
            }
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
        ) {
            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 300.dp),
                modifier = Modifier
                    .fillMaxSize()
                    .testTag(AcnhTestTags.ISLANDERS_LIST)
                    .acnhVerticalScroll(),
                contentPadding = PaddingValues(
                    start = 16.dp,
                    end = 16.dp,
                    top = if (compactHeight) 6.dp else 8.dp,
                    bottom = if (batchMode) 112.dp else 24.dp,
                ),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                if (!showPinnedControls) {
                    item(span = { GridItemSpan(maxLineSpan) }, key = "npc_inline_controls") {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            NpcDirectorySwitch(
                                selected = state.options.npcMode,
                                activeCount = state.progress.activeNpcsTotal,
                                archiveCount = state.progress.archiveCameoTotal + state.progress.archiveAbsentTotal,
                                onSelect = onSelectNpcMode,
                            )
                            NpcFilterControls(
                                isArchive = isArchive,
                                filters = filters,
                                categories = state.activeNpcCategories,
                                platforms = state.archivePlatforms,
                                onQueryChange = onQueryChange,
                                onCategoryChange = onCategoryChange,
                                onArchiveScopeChange = onArchiveScopeChange,
                                onPlatformChange = onPlatformChange,
                                onMetFilterChange = onMetFilterChange,
                                onPhotoFilterChange = onPhotoFilterChange,
                                onResetFilters = onResetFilters,
                                showSearch = false,
                            )
                        }
                    }
                }

                item(span = { GridItemSpan(maxLineSpan) }, key = "npc_hero_${isArchive}") {
                    val heroNpc = remember(isArchive, state.allActiveNpcs, state.allArchiveNpcs) {
                        if (isArchive) {
                            state.allArchiveNpcs.firstOrNull { it.nameEn == "Blanca" }
                                ?: state.allArchiveNpcs.firstOrNull()
                        } else {
                            state.allActiveNpcs.firstOrNull { it.nameEn == "Tom Nook" }
                                ?: state.allActiveNpcs.firstOrNull()
                        }
                    }
                    NpcHeroHeader(
                        isArchive = isArchive,
                        progress = state.progress,
                        spotlight = heroNpc,
                        onSpotlightClick = onOpenNpcDetail,
                    )
                }

                if (!isArchive) {
                    item(span = { GridItemSpan(maxLineSpan) }, key = "npc_active_count") {
                        AcnhCollectionCountHeader(
                            title = "岛上熟悉的面孔",
                            countSummary = "匹配 ${state.activeNpcs.size} / ${state.progress.activeNpcsTotal} 位",
                            batchActive = batchMode,
                            onEnterBatchMode = if (selectableIds.isNotEmpty()) {
                                { batchMode = true }
                            } else {
                                null
                            },
                        )
                    }
                    if (state.activeNpcs.isEmpty()) {
                        item(span = { GridItemSpan(maxLineSpan) }, key = "npc_active_empty") {
                            AcnhEmptyState(
                                title = "没有符合条件的 NPC",
                                subtitle = "清除职责分类或关键词后再试",
                                icon = AcnhIcons.Islanders,
                                actionLabel = if (filters.hasAnyFilter) "重置筛选" else null,
                                onAction = if (filters.hasAnyFilter) onResetFilters else null,
                            )
                        }
                    } else {
                        items(items = state.activeNpcs, key = { it.id }, contentType = { "npc_card" }) { npc ->
                            NpcGridCard(
                                npc = npc,
                                access = state.npcAccess[npc.id],
                                met = npc.id in state.metActiveNpcs,
                                hasPhoto = npc.id in state.photoActiveNpcs,
                                batchMode = batchMode,
                                selected = npc.id in selectedBatchIds,
                                onToggleMet = {
                                    if (batchMode) toggleBatchId(npc.id) else onToggleMet(IslandersGroup.Npcs, npc.id)
                                },
                                onTogglePhoto = {
                                    if (batchMode) toggleBatchId(npc.id) else onTogglePhoto(IslandersGroup.Npcs, npc.id)
                                },
                                onClick = {
                                    if (batchMode) toggleBatchId(npc.id) else onOpenNpcDetail(npc)
                                },
                                onLongClick = {
                                    if (!batchMode) enterBatchWithItem(npc.id)
                                },
                            )
                        }
                    }
                } else {
                    val cameo = state.archiveNpcs.filter { it.archiveStatus == Npc.ARCHIVE_CAMEO }
                    val absent = state.archiveNpcs.filter { it.archiveStatus != Npc.ARCHIVE_CAMEO }
                    if (cameo.isEmpty() && absent.isEmpty()) {
                        item(span = { GridItemSpan(maxLineSpan) }, key = "npc_archive_empty") {
                            AcnhEmptyState(
                                title = "没有符合条件的历代角色",
                                subtitle = "调整平台、状态或关键词后重试",
                                icon = AcnhIcons.Islanders,
                                actionLabel = if (filters.hasAnyFilter) "重置筛选" else null,
                                onAction = if (filters.hasAnyFilter) onResetFilters else null,
                            )
                        }
                    } else {
                        if (cameo.isNotEmpty()) {
                            item(span = { GridItemSpan(maxLineSpan) }, key = "archive_cameo_head") {
                                AcnhCollectionCountHeader(
                                    title = "可通过 amiibo 邀请",
                                    countSummary = "${cameo.size} 位 · 快乐家乐园可获照片",
                                    subtitle = "可邀请到鸽巢咖啡、巴猎岛摄影棚或快乐家乐园",
                                    batchActive = batchMode,
                                    onEnterBatchMode = { batchMode = true },
                                )
                            }
                            items(items = cameo, key = { it.id }, contentType = { "npc_card" }) { npc ->
                                NpcGridCard(
                                    npc = npc,
                                    access = null,
                                    met = npc.id in state.metArchiveNpcs,
                                    hasPhoto = npc.id in state.photoArchiveNpcs,
                                    batchMode = batchMode,
                                    selected = npc.id in selectedBatchIds,
                                    onToggleMet = {
                                        if (batchMode) toggleBatchId(npc.id) else onToggleMet(IslandersGroup.Archive, npc.id)
                                    },
                                    onTogglePhoto = {
                                        if (batchMode) toggleBatchId(npc.id) else onTogglePhoto(IslandersGroup.Archive, npc.id)
                                    },
                                    onClick = {
                                        if (batchMode) toggleBatchId(npc.id) else onOpenNpcDetail(npc)
                                    },
                                    onLongClick = {
                                        if (!batchMode) enterBatchWithItem(npc.id)
                                    },
                                )
                            }
                        }
                        if (absent.isNotEmpty()) {
                            item(span = { GridItemSpan(maxLineSpan) }, key = "archive_absent_head") {
                                AcnhCollectionCountHeader(
                                    title = "只留在旧时光",
                                    countSummary = "未在《集合啦！动物森友会》登场 (${absent.size} 位)",
                                    batchActive = batchMode,
                                    onEnterBatchMode = null,
                                )
                            }
                            items(items = absent, key = { it.id }, contentType = { "npc_card" }) { npc ->
                                NpcGridCard(
                                    npc = npc,
                                    access = null,
                                    met = false,
                                    hasPhoto = false,
                                    batchMode = batchMode,
                                    selected = false,
                                    onToggleMet = {},
                                    onTogglePhoto = {},
                                    onClick = { onOpenNpcDetail(npc) },
                                    onLongClick = null,
                                )
                            }
                        }
                    }
                }
            }

            val allVisibleSelected = selectableIds.isNotEmpty() && selectableIds.all { it in selectedBatchIds }
            val visibleSelectedIds = selectedBatchIds.filterTo(LinkedHashSet()) { it in selectableIdSet }
            val anySelectedSupportsPhoto = visibleSelectedIds.any { NpcPhotoSources.hasPhoto(it) }
            AcnhBatchSelectionBar(
                visible = batchMode,
                selectedCount = visibleSelectedIds.size,
                totalVisibleCount = selectableIds.size,
                allVisibleSelected = allVisibleSelected,
                onToggleSelectAllVisible = {
                    selectedBatchIds = if (allVisibleSelected) {
                        selectedBatchIds - selectableIdSet
                    } else {
                        selectedBatchIds + selectableIds
                    }
                },
                onClearSelection = { selectedBatchIds = emptySet() },
                onExitBatchMode = {
                    batchMode = false
                    selectedBatchIds = emptySet()
                },
                actions = buildList {
                    add(
                        AcnhBatchAction(
                            label = "标为已相遇",
                            emphasized = true,
                            onClick = {
                                onBatchSetMet(currentGroup, visibleSelectedIds, true)
                                selectedBatchIds = emptySet()
                                batchMode = false
                            },
                        ),
                    )
                    add(
                        AcnhBatchAction(
                            label = "已有照片",
                            emphasized = true,
                            enabled = anySelectedSupportsPhoto,
                            onClick = {
                                onBatchSetPhoto(currentGroup, visibleSelectedIds, true)
                                selectedBatchIds = emptySet()
                                batchMode = false
                            },
                        ),
                    )
                    add(
                        AcnhBatchAction(
                            label = "取消相遇",
                            onClick = {
                                onBatchSetMet(currentGroup, visibleSelectedIds, false)
                                selectedBatchIds = emptySet()
                                batchMode = false
                            },
                        ),
                    )
                    add(
                        AcnhBatchAction(
                            label = "取消照片",
                            enabled = anySelectedSupportsPhoto,
                            onClick = {
                                onBatchSetPhoto(currentGroup, visibleSelectedIds, false)
                                selectedBatchIds = emptySet()
                                batchMode = false
                            },
                        ),
                    )
                },
                modifier = Modifier.align(Alignment.BottomCenter),
            )
        }
    }
}

@Composable
private fun NpcDirectorySwitch(
    selected: NpcDirectoryMode,
    activeCount: Int,
    archiveCount: Int,
    onSelect: (NpcDirectoryMode) -> Unit,
) {
    AcnhSecondaryTabs(
        options = listOf(
            "${NpcDirectoryMode.Active.label} ($activeCount)",
            "${NpcDirectoryMode.Archive.label} ($archiveCount)",
        ),
        selectedIndex = selected.ordinal,
        onSelect = { index ->
            NpcDirectoryMode.entries.getOrNull(index)?.let(onSelect)
        },
        horizontalPadding = 0.dp,
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun NpcHeroHeader(
    isArchive: Boolean,
    progress: IslandersProgressSummary,
    spotlight: Npc?,
    onSpotlightClick: (Npc) -> Unit,
) {
    AcnhHeroSurface { palette ->
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                AcnhHeroEyebrowPill(
                    text = if (isArchive) "LEGACY FRIENDS • SERIES ARCHIVE" else "ISLAND SERVICE DIRECTORY",
                    palette = palette,
                    showAccentDot = true,
                )
                Text(
                    text = if (isArchive) "非常驻 NPC 档案" else "NPC 图鉴",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = palette.content,
                )
                Text(
                    text = if (isArchive) {
                        "N64 至 3DS 时期的旧友；${progress.archiveCameoTotal} 位可通过 amiibo 邀请并在快乐家乐园取得照片"
                    } else {
                        "整理服务处、商店、活动与度假区里的熟悉面孔，记录你遇见过谁"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.content.copy(alpha = 0.88f),
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    if (isArchive) {
                        AcnhHeroEyebrowPill(
                            text = "相遇 ${progress.archiveCameoMet} / ${progress.archiveCameoTotal}",
                            palette = palette,
                        )
                        AcnhHeroEyebrowPill(
                            text = "照片 ${progress.archiveCameoPhotos} / ${progress.archiveCameoPhotosTotal}",
                            palette = palette,
                        )
                        AcnhHeroEyebrowPill(
                            text = "旧档 ${progress.archiveAbsentTotal} 位",
                            palette = palette,
                        )
                    } else {
                        AcnhHeroEyebrowPill(
                            text = "相遇 ${progress.activeNpcsMet} / ${progress.activeNpcsTotal}",
                            palette = palette,
                        )
                        AcnhHeroEyebrowPill(
                            text = "照片 ${progress.activeNpcsPhotos} / ${progress.activeNpcsPhotosTotal}",
                            palette = palette,
                        )
                    }
                }
            }

            if (spotlight != null) {
                AcnhAssetImage(
                    assetPath = spotlight.icon,
                    contentDescription = spotlight.name,
                    modifier = Modifier
                        .size(84.dp)
                        .clip(MaterialTheme.shapes.medium)
                        .clickable { onSpotlightClick(spotlight) },
                )
            }
        }
    }
}

@Composable
private fun NpcFilterControls(
    isArchive: Boolean,
    filters: NpcFilterState,
    categories: List<String>,
    platforms: List<String>,
    onQueryChange: (String) -> Unit,
    onCategoryChange: (String?) -> Unit,
    onArchiveScopeChange: (ArchiveNpcScope) -> Unit,
    onPlatformChange: (String?) -> Unit,
    onMetFilterChange: (ProgressFilter) -> Unit,
    onPhotoFilterChange: (ProgressFilter) -> Unit,
    onResetFilters: () -> Unit,
    showSearch: Boolean,
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        if (showSearch) {
            AcnhSearchField(
                query = filters.query,
                placeholder = if (isArchive) "搜索角色名、主机、作品或职责" else "搜索 NPC 名称、职责或地点",
                onQueryChange = onQueryChange,
                modifier = Modifier.fillMaxWidth(),
            )
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (!isArchive && categories.isNotEmpty()) {
                AcnhDropdownFilterChip(
                    label = filters.category ?: "全部职责",
                    selected = filters.category != null,
                    options = listOf<Pair<String?, String>>(null to "全部职责") + categories.map { it to it },
                    current = filters.category,
                    onSelect = onCategoryChange,
                )
            }

            if (isArchive) {
                AcnhDropdownFilterChip(
                    label = filters.archiveScope.label,
                    selected = filters.archiveScope != ArchiveNpcScope.All,
                    options = ArchiveNpcScope.entries.map { it to it.label },
                    current = filters.archiveScope,
                    onSelect = onArchiveScopeChange,
                )
                if (platforms.isNotEmpty()) {
                    AcnhDropdownFilterChip(
                        label = filters.platform ?: "全部主机",
                        selected = filters.platform != null,
                        options = listOf<Pair<String?, String>>(null to "全部主机") + platforms.map { it to it },
                        current = filters.platform,
                        onSelect = onPlatformChange,
                    )
                }
            }

            ProgressFilterMenuChip(
                prefix = "相遇",
                selected = filters.metFilter,
                collectedLabel = "已相遇",
                missingLabel = "未相遇",
                onSelect = onMetFilterChange,
            )
            ProgressFilterMenuChip(
                prefix = "照片",
                selected = filters.photoFilter,
                collectedLabel = "有照片",
                missingLabel = "无照片",
                onSelect = onPhotoFilterChange,
            )

            AnimatedVisibility(visible = filters.hasAnyFilter) {
                AcnhResetFiltersChip(onClick = onResetFilters)
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun NpcGridCard(
    npc: Npc,
    access: NpcAccessEntry?,
    met: Boolean,
    hasPhoto: Boolean,
    batchMode: Boolean,
    selected: Boolean,
    onToggleMet: () -> Unit,
    onTogglePhoto: () -> Unit,
    onClick: () -> Unit,
    onLongClick: (() -> Unit)?,
) {
    val canTrack = npc.isActive || npc.archiveStatus == Npc.ARCHIVE_CAMEO
    val isBatchSelected = batchMode && canTrack && selected

    AcnhSelectableCard(
        selected = isBatchSelected,
        onClick = onClick,
        onLongClick = if (canTrack) onLongClick else null,
        shape = MaterialTheme.shapes.medium,
        border = AcnhSelectableCardDefaults.border(isBatchSelected),
        containerColor = if (isBatchSelected) {
            AcnhSelectableCardDefaults.containerColor(true)
        } else {
            MaterialTheme.colorScheme.surfaceContainerLow
        },
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(modifier = Modifier.size(64.dp)) {
                    Surface(
                        shape = MaterialTheme.shapes.medium,
                        color = MaterialTheme.colorScheme.surfaceContainerHigh,
                        modifier = Modifier.fillMaxSize(),
                    ) {
                        AcnhAssetImage(
                            assetPath = npc.icon,
                            contentDescription = npc.name,
                            modifier = Modifier.padding(6.dp),
                        )
                    }
                    if (met) {
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .size(22.dp),
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = AcnhIcons.Check,
                                    contentDescription = "已相遇",
                                    tint = MaterialTheme.colorScheme.onPrimary,
                                    modifier = Modifier.size(14.dp),
                                )
                            }
                        }
                    }
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        if (npc.isArchive) {
                            AcnhStatusTag(
                                text = if (npc.archiveStatus == Npc.ARCHIVE_CAMEO) "amiibo 客串" else "本作完全缺席",
                                tone = if (npc.archiveStatus == Npc.ARCHIVE_CAMEO) AcnhTagTone.Positive else AcnhTagTone.Caution,
                            )
                        } else {
                            npc.category?.let { cat ->
                                AcnhStatusTag(text = cat, tone = AcnhTagTone.Accent)
                            }
                        }
                        access?.version?.let { ver ->
                            AcnhStatusTag(text = "Ver. $ver")
                        }
                    }
                    Text(
                        text = npc.name,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    val detailSummary = listOfNotNull(
                        npc.role,
                        npc.location ?: npc.currentStatus,
                    ).joinToString(" · ")
                    if (detailSummary.isNotEmpty()) {
                        Text(
                            text = detailSummary,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
                if (batchMode && canTrack) {
                    AcnhCheckbox(
                        checked = selected,
                        onCheckedChange = { onClick() },
                    )
                }
            }

            if (npc.isArchive && npc.functionalHistory.isNotEmpty()) {
                Text(
                    text = npc.functionalHistory.take(2).joinToString(" · ") { "${it.platform}·${it.game}" },
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            val canTrackPhoto = NpcPhotoSources.hasPhoto(npc.id)
            if (canTrack && !batchMode) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    ProgressTogglePill(
                        checked = met,
                        label = if (met) "已相遇" else "相遇",
                        icon = if (met) AcnhIcons.Check else AcnhIcons.Islanders,
                        onClick = onToggleMet,
                        modifier = Modifier.weight(1f),
                    )
                    if (canTrackPhoto) {
                        ProgressTogglePill(
                            checked = hasPhoto,
                            label = if (hasPhoto) "已有照片" else "照片",
                            icon = if (hasPhoto) AcnhIcons.Check else AcnhIcons.PhotoCamera,
                            onClick = onTogglePhoto,
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            } else {
                AcnhStatusTag(
                    text = "早期主机作品登场 · 查看旧档详情",
                    tone = AcnhTagTone.Neutral,
                )
            }
        }
    }
}

@Composable
private fun ProgressFilterMenuChip(
    prefix: String,
    selected: ProgressFilter,
    collectedLabel: String,
    missingLabel: String,
    onSelect: (ProgressFilter) -> Unit,
) {
    val label = when (selected) {
        ProgressFilter.All -> prefix
        ProgressFilter.Collected -> collectedLabel
        ProgressFilter.Missing -> missingLabel
    }
    AcnhDropdownFilterChip(
        label = label,
        selected = selected != ProgressFilter.All,
        options = listOf(
            ProgressFilter.All to "全部${prefix}",
            ProgressFilter.Collected to collectedLabel,
            ProgressFilter.Missing to missingLabel,
        ),
        current = selected,
        onSelect = onSelect,
    )
}

@Composable
private fun ProgressTogglePill(
    checked: Boolean,
    label: String,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val haptic = LocalHapticFeedback.current
    val bgColor = if (checked) {
        MaterialTheme.colorScheme.primaryContainer
    } else {
        MaterialTheme.colorScheme.surfaceContainerHigh
    }
    val contentColor = if (checked) {
        MaterialTheme.colorScheme.onPrimaryContainer
    } else {
        MaterialTheme.colorScheme.onSurfaceVariant
    }

    Row(
        modifier = modifier
            .height(38.dp)
            .clip(MaterialTheme.shapes.small)
            .background(bgColor)
            .clickable {
                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onClick()
            }
            .padding(horizontal = 10.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = contentColor,
            modifier = Modifier.size(15.dp),
        )
        Spacer(Modifier.width(5.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = if (checked) FontWeight.SemiBold else FontWeight.Medium,
            color = contentColor,
            maxLines = 1,
        )
    }
}
