package com.devil.acnhandbook.feature.museum

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.SecondaryTabRow
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.devil.acnhandbook.designsystem.AcnhAssetImage
import com.devil.acnhandbook.designsystem.AcnhBatchAction
import com.devil.acnhandbook.designsystem.AcnhBatchSelectionBar
import com.devil.acnhandbook.designsystem.AcnhBatchToggleChip
import com.devil.acnhandbook.designsystem.AcnhDropdownFilterChip
import com.devil.acnhandbook.designsystem.AcnhEmptyState
import com.devil.acnhandbook.designsystem.AcnhIcons
import com.devil.acnhandbook.designsystem.AcnhResetFiltersChip
import com.devil.acnhandbook.designsystem.AcnhSearchField
import com.devil.acnhandbook.designsystem.AcnhStatusTag
import com.devil.acnhandbook.designsystem.AcnhStringSetSaver
import com.devil.acnhandbook.designsystem.AcnhTagTone
import com.devil.acnhandbook.designsystem.AcnhWidthClass
import com.devil.acnhandbook.designsystem.rememberAcnhAdaptiveLayout
import com.devil.acnhandbook.domain.museum.ArtworkForgeryFilter
import com.devil.acnhandbook.domain.museum.ArtworkKindFilter
import com.devil.acnhandbook.domain.museum.CritterKindFilter
import com.devil.acnhandbook.domain.museum.CritterSchedule
import com.devil.acnhandbook.domain.museum.DonationFilter
import com.devil.acnhandbook.domain.museum.FossilSort
import com.devil.acnhandbook.domain.save.Hemisphere
import com.devil.acnhandbook.model.Artwork
import com.devil.acnhandbook.model.Critter
import com.devil.acnhandbook.model.Fossil

@Composable
fun MuseumScreen(
    state: MuseumUiState.Ready,
    onSelectTab: (MuseumTab) -> Unit,
    onArtworkQueryChange: (String) -> Unit,
    onArtworkKindChange: (ArtworkKindFilter) -> Unit,
    onArtworkForgeryChange: (ArtworkForgeryFilter) -> Unit,
    onArtworkStatusChange: (DonationFilter) -> Unit,
    onResetArtworkFilters: () -> Unit,
    onToggleArtworkDonated: (String) -> Unit,
    onBatchArtworkDonated: (Set<String>, Boolean) -> Unit,
    onCritterQueryChange: (String) -> Unit,
    onCritterKindChange: (CritterKindFilter) -> Unit,
    onCritterMonthChange: (Int?) -> Unit,
    onCritterHourChange: (Int?) -> Unit,
    onApplyCritterNowPreset: () -> Unit,
    onCritterLeavingSoonChange: (Boolean) -> Unit,
    onCritterStatusChange: (DonationFilter) -> Unit,
    onResetCritterFilters: () -> Unit,
    onToggleCritterDonated: (String) -> Unit,
    onBatchCritterDonated: (Set<String>, Boolean) -> Unit,
    onFossilQueryChange: (String) -> Unit,
    onFossilStatusChange: (DonationFilter) -> Unit,
    onFossilSortChange: (FossilSort) -> Unit,
    onResetFossilFilters: () -> Unit,
    onToggleFossilDonated: (String) -> Unit,
    onBatchFossilDonated: (Set<String>, Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    var selectedArtworkId by rememberSaveable { mutableStateOf<String?>(null) }
    var selectedCritterId by rememberSaveable { mutableStateOf<String?>(null) }
    var selectedFossilId by rememberSaveable { mutableStateOf<String?>(null) }
    var showCritterScheduleSheet by rememberSaveable { mutableStateOf(false) }
    var batchMode by rememberSaveable { mutableStateOf(false) }
    var selectedBatchIds by rememberSaveable(stateSaver = AcnhStringSetSaver) {
        mutableStateOf(emptySet())
    }

    LaunchedEffect(state.filters.selectedTab) {
        selectedBatchIds = emptySet()
    }

    val visibleBatchIds: List<String> = when (state.filters.selectedTab) {
        MuseumTab.Artworks -> state.artworks.map { it.id }
        MuseumTab.Critters -> state.critters.map { it.id }
        MuseumTab.Fossils -> state.fossils.map { it.id }
    }
    val toggleBatchId: (String) -> Unit = { id ->
        selectedBatchIds = if (id in selectedBatchIds) selectedBatchIds - id else selectedBatchIds + id
    }

    val adaptive = rememberAcnhAdaptiveLayout()
    val compactHeight = adaptive.isCompactHeight
    val columns = when (adaptive.widthClass) {
        AcnhWidthClass.Compact -> GridCells.Fixed(1)
        AcnhWidthClass.Medium -> GridCells.Fixed(2)
        AcnhWidthClass.Expanded -> GridCells.Fixed(3)
    }

    val searchQuery = when (state.filters.selectedTab) {
        MuseumTab.Artworks -> state.filters.artworkQuery
        MuseumTab.Critters -> state.filters.critterQuery
        MuseumTab.Fossils -> state.filters.fossilQuery
    }
    val searchPlaceholder = when (state.filters.selectedTab) {
        MuseumTab.Artworks -> "搜索名画、雕塑、原作或真伪线索"
        MuseumTab.Critters -> "搜索生物名称、地点或学名"
        MuseumTab.Fossils -> "搜索化石名称或所属恐龙骨架组"
    }
    val onSearchChange: (String) -> Unit = when (state.filters.selectedTab) {
        MuseumTab.Artworks -> onArtworkQueryChange
        MuseumTab.Critters -> onCritterQueryChange
        MuseumTab.Fossils -> onFossilQueryChange
    }

    val hasActiveArtworkFilters = state.filters.artworkQuery.isNotBlank() ||
        state.filters.artworkKind != ArtworkKindFilter.All ||
        state.filters.artworkForgery != ArtworkForgeryFilter.All ||
        state.filters.artworkStatus != DonationFilter.All
    val hasActiveCritterFilters = state.filters.critterQuery.isNotBlank() ||
        state.filters.critterKind != CritterKindFilter.All ||
        state.filters.critterMonth != null ||
        state.filters.critterHour != null ||
        state.filters.critterLeavingSoonOnly ||
        state.filters.critterStatus != DonationFilter.All
    val hasActiveFossilFilters = state.filters.fossilQuery.isNotBlank() ||
        state.filters.fossilStatus != DonationFilter.All ||
        state.filters.fossilSort != FossilSort.Number

    val onToggleBatchMode: () -> Unit = {
        batchMode = !batchMode
        if (!batchMode) selectedBatchIds = emptySet()
    }

    val tabFiltersContent: @Composable () -> Unit = {
        when (state.filters.selectedTab) {
            MuseumTab.Artworks -> ArtworkFilterRow(
                kind = state.filters.artworkKind,
                forgery = state.filters.artworkForgery,
                status = state.filters.artworkStatus,
                hasActiveFilters = hasActiveArtworkFilters,
                batchMode = batchMode,
                onKindChange = onArtworkKindChange,
                onForgeryChange = onArtworkForgeryChange,
                onStatusChange = onArtworkStatusChange,
                onToggleBatchMode = onToggleBatchMode,
                onReset = onResetArtworkFilters,
            )
            MuseumTab.Critters -> CritterFilterRow(
                filters = state.filters,
                currentMonth = state.currentMonth,
                currentHour = state.currentHour,
                hasActiveFilters = hasActiveCritterFilters,
                batchMode = batchMode,
                onKindChange = onCritterKindChange,
                onApplyNowPreset = onApplyCritterNowPreset,
                onOpenScheduleSheet = { showCritterScheduleSheet = true },
                onLeavingSoonChange = onCritterLeavingSoonChange,
                onStatusChange = onCritterStatusChange,
                onToggleBatchMode = onToggleBatchMode,
                onReset = onResetCritterFilters,
            )
            MuseumTab.Fossils -> FossilFilterRow(
                status = state.filters.fossilStatus,
                sort = state.filters.fossilSort,
                hasActiveFilters = hasActiveFossilFilters,
                batchMode = batchMode,
                onStatusChange = onFossilStatusChange,
                onSortChange = onFossilSortChange,
                onToggleBatchMode = onToggleBatchMode,
                onReset = onResetFossilFilters,
            )
        }
    }

    Column(modifier = modifier.fillMaxSize()) {
        if (compactHeight) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                MuseumTabRow(
                    selectedTab = state.filters.selectedTab,
                    onSelectTab = onSelectTab,
                    modifier = Modifier.weight(0.42f),
                )
                AcnhSearchField(
                    query = searchQuery,
                    placeholder = searchPlaceholder,
                    onQueryChange = onSearchChange,
                    modifier = Modifier.weight(0.58f),
                )
            }
        } else {
            MuseumTabRow(
                selectedTab = state.filters.selectedTab,
                onSelectTab = onSelectTab,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp),
            )
            AcnhSearchField(
                query = searchQuery,
                placeholder = searchPlaceholder,
                onQueryChange = onSearchChange,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 2.dp),
            )
            tabFiltersContent()
        }

        val isTabEmpty = when (state.filters.selectedTab) {
            MuseumTab.Artworks -> state.artworks.isEmpty()
            MuseumTab.Critters -> state.critters.isEmpty()
            MuseumTab.Fossils -> state.fossils.isEmpty()
        }
        val critterDisplayMonth = state.filters.critterMonth ?: state.currentMonth
        val critterDisplayHour = state.filters.critterHour ?: state.currentHour

        LazyVerticalGrid(
            columns = columns,
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            contentPadding = PaddingValues(
                horizontal = 16.dp,
                vertical = if (compactHeight) 8.dp else 12.dp,
            ),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            if (compactHeight) {
                item(
                    key = "compact_filters_${state.filters.selectedTab.name}",
                    span = { GridItemSpan(maxLineSpan) },
                ) {
                    tabFiltersContent()
                }
            }
            item(
                key = "hero_${state.filters.selectedTab.name}",
                span = { GridItemSpan(maxLineSpan) },
            ) {
                when (state.filters.selectedTab) {
                    MuseumTab.Artworks -> ArtHeroHeader(progress = state.progress)
                    MuseumTab.Critters -> CritterHeroHeader(progress = state.progress)
                    MuseumTab.Fossils -> FossilHeroHeader(progress = state.progress)
                }
            }
            if (isTabEmpty) {
                item(
                    key = "empty_${state.filters.selectedTab.name}",
                    span = { GridItemSpan(maxLineSpan) },
                ) {
                    when (state.filters.selectedTab) {
                        MuseumTab.Artworks -> AcnhEmptyState(
                            title = "没有匹配的艺术品",
                            subtitle = "调整搜索关键词或真伪/捐赠筛选条件试试看",
                            icon = AcnhIcons.Museum,
                            actionLabel = "清除筛选",
                            onAction = onResetArtworkFilters,
                        )
                        MuseumTab.Critters -> AcnhEmptyState(
                            title = "没有匹配的生物",
                            subtitle = "当前半球、时段或筛选条件下暂无符合条件的鱼类、昆虫或海洋生物",
                            icon = AcnhIcons.Museum,
                            actionLabel = "清除筛选",
                            onAction = onResetCritterFilters,
                        )
                        MuseumTab.Fossils -> AcnhEmptyState(
                            title = "没有匹配的化石",
                            subtitle = "调整搜索关键词或捐赠状态筛选试试看",
                            icon = AcnhIcons.Museum,
                            actionLabel = "清除筛选",
                            onAction = onResetFossilFilters,
                        )
                    }
                }
            } else {
                when (state.filters.selectedTab) {
                    MuseumTab.Artworks -> items(
                        items = state.artworks,
                        key = { it.id },
                        contentType = { "artwork_card" },
                    ) { artwork ->
                        ArtworkCard(
                            artwork = artwork,
                            isDonated = artwork.id in state.donatedArtworkIds,
                            batchMode = batchMode,
                            selected = artwork.id in selectedBatchIds,
                            onClick = {
                                if (batchMode) toggleBatchId(artwork.id) else selectedArtworkId = artwork.id
                            },
                            onToggleDonated = { onToggleArtworkDonated(artwork.id) },
                        )
                    }
                    MuseumTab.Critters -> items(
                        items = state.critters,
                        key = { it.id },
                        contentType = { "critter_card" },
                    ) { critter ->
                        CritterCard(
                            critter = critter,
                            scientificName = state.scientificNames.forCritter(critter.kind, critter.num),
                            hemisphere = state.progress.hemisphere,
                            currentMonth = critterDisplayMonth,
                            currentHour = critterDisplayHour,
                            isDonated = critter.id in state.donatedCritterIds,
                            batchMode = batchMode,
                            selected = critter.id in selectedBatchIds,
                            onClick = {
                                if (batchMode) toggleBatchId(critter.id) else selectedCritterId = critter.id
                            },
                            onToggleDonated = { onToggleCritterDonated(critter.id) },
                        )
                    }
                    MuseumTab.Fossils -> items(
                        items = state.fossils,
                        key = { it.id },
                        contentType = { "fossil_card" },
                    ) { fossil ->
                        FossilCard(
                            fossil = fossil,
                            isDonated = fossil.id in state.donatedFossilIds,
                            batchMode = batchMode,
                            selected = fossil.id in selectedBatchIds,
                            onClick = {
                                if (batchMode) toggleBatchId(fossil.id) else selectedFossilId = fossil.id
                            },
                            onToggleDonated = { onToggleFossilDonated(fossil.id) },
                        )
                    }
                }
            }
        }

        val allVisibleSelected = visibleBatchIds.isNotEmpty() && visibleBatchIds.all { it in selectedBatchIds }
        val applyBatchDonated: (Boolean) -> Unit = { donated ->
            val targets = selectedBatchIds
            if (targets.isNotEmpty()) {
                when (state.filters.selectedTab) {
                    MuseumTab.Artworks -> onBatchArtworkDonated(targets, donated)
                    MuseumTab.Critters -> onBatchCritterDonated(targets, donated)
                    MuseumTab.Fossils -> onBatchFossilDonated(targets, donated)
                }
                selectedBatchIds = emptySet()
            }
        }
        AcnhBatchSelectionBar(
            visible = batchMode,
            selectedCount = selectedBatchIds.size,
            totalVisibleCount = visibleBatchIds.size,
            allVisibleSelected = allVisibleSelected,
            onToggleSelectAllVisible = {
                selectedBatchIds = if (allVisibleSelected) {
                    selectedBatchIds - visibleBatchIds.toSet()
                } else {
                    selectedBatchIds + visibleBatchIds
                }
            },
            onClearSelection = { selectedBatchIds = emptySet() },
            onExitBatchMode = {
                batchMode = false
                selectedBatchIds = emptySet()
            },
            actions = listOf(
                AcnhBatchAction(
                    label = "标为已捐赠",
                    emphasized = true,
                    onClick = { applyBatchDonated(true) },
                ),
                AcnhBatchAction(
                    label = "取消捐赠",
                    onClick = { applyBatchDonated(false) },
                ),
            ),
        )
    }

    selectedArtworkId?.let { id ->
        state.allArtworks.firstOrNull { it.id == id }?.let { artwork ->
            ArtworkDetailSheet(
                artwork = artwork,
                isDonated = artwork.id in state.donatedArtworkIds,
                onToggleDonated = { onToggleArtworkDonated(artwork.id) },
                onDismiss = { selectedArtworkId = null },
            )
        }
    }

    selectedCritterId?.let { id ->
        state.allCritters.firstOrNull { it.id == id }?.let { critter ->
            CritterDetailSheet(
                critter = critter,
                scientificName = state.scientificNames.forCritter(critter.kind, critter.num),
                hemisphere = state.progress.hemisphere,
                currentMonth = state.currentMonth,
                currentHour = state.currentHour,
                isDonated = critter.id in state.donatedCritterIds,
                onToggleDonated = { onToggleCritterDonated(critter.id) },
                onDismiss = { selectedCritterId = null },
            )
        }
    }

    selectedFossilId?.let { id ->
        state.allFossils.firstOrNull { it.id == id }?.let { fossil ->
            val groupParts = fossil.group?.let { state.fossilGroups[it] }.orEmpty()
            FossilDetailSheet(
                fossil = fossil,
                groupParts = groupParts,
                donatedFossilIds = state.donatedFossilIds,
                onToggleFossilDonated = onToggleFossilDonated,
                onDismiss = { selectedFossilId = null },
            )
        }
    }

    if (showCritterScheduleSheet) {
        CritterScheduleSheet(
            selectedMonth = state.filters.critterMonth,
            selectedHour = state.filters.critterHour,
            currentMonth = state.currentMonth,
            currentHour = state.currentHour,
            onSelectMonth = onCritterMonthChange,
            onSelectHour = onCritterHourChange,
            onSelectNow = onApplyCritterNowPreset,
            onDismiss = { showCritterScheduleSheet = false },
        )
    }
}

@Composable
private fun MuseumTabRow(
    selectedTab: MuseumTab,
    onSelectTab: (MuseumTab) -> Unit,
    modifier: Modifier = Modifier,
) {
    SingleChoiceSegmentedButtonRow(modifier = modifier) {
        MuseumTab.entries.forEachIndexed { index, tab ->
            SegmentedButton(
                selected = selectedTab == tab,
                onClick = { onSelectTab(tab) },
                shape = SegmentedButtonDefaults.itemShape(
                    index = index,
                    count = MuseumTab.entries.size,
                ),
                label = {
                    Text(
                        text = tab.label,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                },
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ArtworkFilterRow(
    kind: ArtworkKindFilter,
    forgery: ArtworkForgeryFilter,
    status: DonationFilter,
    hasActiveFilters: Boolean,
    batchMode: Boolean,
    onKindChange: (ArtworkKindFilter) -> Unit,
    onForgeryChange: (ArtworkForgeryFilter) -> Unit,
    onStatusChange: (DonationFilter) -> Unit,
    onToggleBatchMode: () -> Unit,
    onReset: () -> Unit,
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        SecondaryTabRow(
            selectedTabIndex = ArtworkKindFilter.entries.indexOf(kind).coerceAtLeast(0),
            containerColor = Color.Transparent,
        ) {
            ArtworkKindFilter.entries.forEach { item ->
                Tab(
                    selected = kind == item,
                    onClick = { onKindChange(item) },
                    text = {
                        Text(
                            text = item.label,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    },
                )
            }
        }

        LazyRow(
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            items(
                items = ArtworkForgeryFilter.entries.filter { it != ArtworkForgeryFilter.All },
                key = { it.name },
                contentType = { "artwork_forgery_chip" },
            ) { item ->
                val selected = forgery == item
                FilterChip(
                    selected = selected,
                    onClick = {
                        onForgeryChange(if (selected) ArtworkForgeryFilter.All else item)
                    },
                    label = { Text(item.label) },
                )
            }
            item {
                DonationStatusMenuChip(
                    status = status,
                    onStatusChange = onStatusChange,
                )
            }
            item {
                AcnhBatchToggleChip(
                    active = batchMode,
                    onToggle = onToggleBatchMode,
                )
            }
            if (hasActiveFilters) {
                item {
                    AcnhResetFiltersChip(onClick = onReset)
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CritterFilterRow(
    filters: MuseumFilterState,
    currentMonth: Int,
    currentHour: Int,
    hasActiveFilters: Boolean,
    batchMode: Boolean,
    onKindChange: (CritterKindFilter) -> Unit,
    onApplyNowPreset: () -> Unit,
    onOpenScheduleSheet: () -> Unit,
    onLeavingSoonChange: (Boolean) -> Unit,
    onStatusChange: (DonationFilter) -> Unit,
    onToggleBatchMode: () -> Unit,
    onReset: () -> Unit,
) {
    val isNowSelected = filters.critterMonth == currentMonth && filters.critterHour == currentHour
    val scheduleLabel = when {
        filters.critterMonth != null && filters.critterHour != null ->
            "${filters.critterMonth}月 ${filters.critterHour}时"
        filters.critterMonth != null -> "${filters.critterMonth}月"
        filters.critterHour != null -> "${filters.critterHour}时"
        else -> "时段"
    }

    Column(modifier = Modifier.fillMaxWidth()) {
        SecondaryTabRow(
            selectedTabIndex = CritterKindFilter.entries.indexOf(filters.critterKind).coerceAtLeast(0),
            containerColor = Color.Transparent,
        ) {
            CritterKindFilter.entries.forEach { item ->
                val tabLabel = when (item) {
                    CritterKindFilter.All -> "全部"
                    CritterKindFilter.Fish -> "鱼类"
                    CritterKindFilter.Bug -> "昆虫"
                    CritterKindFilter.Sea -> "海洋"
                }
                Tab(
                    selected = filters.critterKind == item,
                    onClick = { onKindChange(item) },
                    text = {
                        Text(
                            text = tabLabel,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    },
                )
            }
        }

        LazyRow(
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            item {
                FilterChip(
                    selected = isNowSelected,
                    onClick = onApplyNowPreset,
                    label = { Text("此刻可抓") },
                )
            }
            item {
                FilterChip(
                    selected = filters.critterMonth != null || filters.critterHour != null,
                    onClick = onOpenScheduleSheet,
                    label = { Text(scheduleLabel) },
                    trailingIcon = {
                        Icon(
                            imageVector = AcnhIcons.ExpandMore,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                        )
                    },
                )
            }
            item {
                FilterChip(
                    selected = filters.critterLeavingSoonOnly,
                    onClick = { onLeavingSoonChange(!filters.critterLeavingSoonOnly) },
                    label = { Text("下月离开") },
                )
            }
            item {
                DonationStatusMenuChip(
                    status = filters.critterStatus,
                    onStatusChange = onStatusChange,
                )
            }
            item {
                AcnhBatchToggleChip(
                    active = batchMode,
                    onToggle = onToggleBatchMode,
                )
            }
            if (hasActiveFilters) {
                item {
                    AcnhResetFiltersChip(onClick = onReset)
                }
            }
        }
    }
}

@Composable
private fun FossilFilterRow(
    status: DonationFilter,
    sort: FossilSort,
    hasActiveFilters: Boolean,
    batchMode: Boolean,
    onStatusChange: (DonationFilter) -> Unit,
    onSortChange: (FossilSort) -> Unit,
    onToggleBatchMode: () -> Unit,
    onReset: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState())
            .padding(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        DonationStatusMenuChip(
            status = status,
            onStatusChange = onStatusChange,
        )
        AcnhDropdownFilterChip(
            label = sort.label,
            selected = sort != FossilSort.Number,
            options = FossilSort.entries.map { it to it.label },
            current = sort,
            trailingContentDescription = "选择排序方式",
            onSelect = onSortChange,
        )
        AcnhBatchToggleChip(
            active = batchMode,
            onToggle = onToggleBatchMode,
        )
        if (hasActiveFilters) {
            AcnhResetFiltersChip(onClick = onReset)
        }
    }
}

@Composable
private fun DonationStatusMenuChip(
    status: DonationFilter,
    onStatusChange: (DonationFilter) -> Unit,
) {
    val chipLabel = when (status) {
        DonationFilter.All -> "捐赠状态"
        DonationFilter.Missing -> "未捐赠"
        DonationFilter.Donated -> "已捐赠"
    }
    AcnhDropdownFilterChip(
        label = chipLabel,
        selected = status != DonationFilter.All,
        options = DonationFilter.entries.map { it to it.label },
        current = status,
        trailingContentDescription = "选择捐赠状态",
        onSelect = onStatusChange,
    )
}

@Composable
private fun ArtworkCard(
    artwork: Artwork,
    isDonated: Boolean,
    batchMode: Boolean,
    selected: Boolean,
    onClick: () -> Unit,
    onToggleDonated: () -> Unit,
) {
    OutlinedCard(
        onClick = onClick,
        shape = MaterialTheme.shapes.medium,
        border = batchCardBorder(batchMode && selected),
        colors = batchCardColors(batchMode && selected),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Surface(
                shape = MaterialTheme.shapes.small,
                color = MaterialTheme.colorScheme.surfaceContainer,
                modifier = Modifier.size(64.dp),
            ) {
                AcnhAssetImage(
                    assetPath = artwork.icon,
                    contentDescription = artwork.name,
                    modifier = Modifier.padding(6.dp),
                )
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Text(
                    text = artwork.name,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = artwork.originalTitleZh ?: artwork.originalTitle ?: artwork.nameEn.orEmpty(),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    AcnhStatusTag(text = if (artwork.kind == "painting") "名画" else "雕塑")
                    AcnhStatusTag(
                        text = if (artwork.isAlwaysGenuine) "绝无赝品" else "有赝品",
                        tone = if (artwork.isAlwaysGenuine) AcnhTagTone.Positive else AcnhTagTone.Caution,
                    )
                }
            }

            if (batchMode) {
                Checkbox(
                    checked = selected,
                    onCheckedChange = { onClick() },
                )
            } else {
                DonatedToggleChip(
                    isDonated = isDonated,
                    onToggle = onToggleDonated,
                )
            }
        }
    }
}

@Composable
private fun CritterCard(
    critter: Critter,
    scientificName: String?,
    hemisphere: Hemisphere,
    currentMonth: Int,
    currentHour: Int,
    isDonated: Boolean,
    batchMode: Boolean,
    selected: Boolean,
    onClick: () -> Unit,
    onToggleDonated: () -> Unit,
) {
    val schedule = CritterSchedule.scheduleFor(critter, hemisphere)
    val monthSpec = schedule.getOrNull(currentMonth - 1).orEmpty()
    val availableNow = CritterSchedule.isActive(critter, hemisphere, currentMonth, currentHour)
    val leavingSoon = CritterSchedule.isLeavingNextMonth(critter, hemisphere, currentMonth)
    val kindLabel = when (critter.kind) {
        "fish" -> "鱼类"
        "bug" -> "昆虫"
        "sea" -> "海洋"
        else -> critter.kind
    }

    OutlinedCard(
        onClick = onClick,
        shape = MaterialTheme.shapes.medium,
        border = batchCardBorder(batchMode && selected),
        colors = batchCardColors(batchMode && selected),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Surface(
                shape = MaterialTheme.shapes.small,
                color = MaterialTheme.colorScheme.surfaceContainer,
                modifier = Modifier.size(56.dp),
            ) {
                AcnhAssetImage(
                    assetPath = MuseumViewModel.critterIconAsset(critter.id),
                    contentDescription = critter.name,
                    modifier = Modifier.padding(6.dp),
                )
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(3.dp),
            ) {
                Text(
                    text = critter.name,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                val infoLine = listOfNotNull(
                    kindLabel,
                    critter.place,
                    critter.weather?.takeIf { it.isNotBlank() },
                    critter.shadow?.takeIf { it.isNotBlank() }?.let { "鱼影$it" },
                    critter.speed?.takeIf { it.isNotBlank() },
                ).joinToString(" · ")
                Text(
                    text = infoLine,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                if (!scientificName.isNullOrBlank()) {
                    Text(
                        text = scientificName,
                        style = MaterialTheme.typography.labelSmall,
                        fontStyle = FontStyle.Italic,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    AcnhStatusTag(
                        text = if (monthSpec.isNotBlank()) "${currentMonth}月 $monthSpec" else "${currentMonth}月休眠",
                        tone = if (availableNow) AcnhTagTone.Positive else AcnhTagTone.Neutral,
                    )
                    if (leavingSoon) {
                        AcnhStatusTag(text = "下月离开", tone = AcnhTagTone.Caution)
                    }
                }
            }

            if (batchMode) {
                Checkbox(
                    checked = selected,
                    onCheckedChange = { onClick() },
                )
            } else {
                DonatedToggleChip(
                    isDonated = isDonated,
                    onToggle = onToggleDonated,
                )
            }
        }
    }
}

@Composable
private fun FossilCard(
    fossil: Fossil,
    isDonated: Boolean,
    batchMode: Boolean,
    selected: Boolean,
    onClick: () -> Unit,
    onToggleDonated: () -> Unit,
) {
    OutlinedCard(
        onClick = onClick,
        shape = MaterialTheme.shapes.medium,
        border = batchCardBorder(batchMode && selected),
        colors = batchCardColors(batchMode && selected),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Surface(
                shape = MaterialTheme.shapes.small,
                color = MaterialTheme.colorScheme.surfaceContainer,
                modifier = Modifier.size(56.dp),
            ) {
                AcnhAssetImage(
                    assetPath = fossil.icon,
                    contentDescription = fossil.name,
                    modifier = Modifier.padding(6.dp),
                )
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Text(
                    text = fossil.name,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                val meta = listOfNotNull(
                    fossil.group?.takeIf { it.isNotBlank() },
                    "${formatBells(fossil.sell)} 铃钱",
                ).joinToString(" · ")
                Text(
                    text = meta,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            if (batchMode) {
                Checkbox(
                    checked = selected,
                    onCheckedChange = { onClick() },
                )
            } else {
                DonatedToggleChip(
                    isDonated = isDonated,
                    onToggle = onToggleDonated,
                )
            }
        }
    }
}

@Composable
private fun batchCardBorder(selected: Boolean): BorderStroke = BorderStroke(
    width = if (selected) 2.dp else 1.dp,
    color = if (selected) {
        MaterialTheme.colorScheme.primary
    } else {
        MaterialTheme.colorScheme.outlineVariant
    },
)

@Composable
private fun batchCardColors(selected: Boolean) = if (selected) {
    CardDefaults.outlinedCardColors(
        containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.28f),
    )
} else {
    CardDefaults.outlinedCardColors()
}

@Composable
private fun DonatedToggleChip(
    isDonated: Boolean,
    onToggle: () -> Unit,
) {
    FilterChip(
        selected = isDonated,
        onClick = onToggle,
        modifier = Modifier.heightIn(min = 48.dp),
        leadingIcon = if (isDonated) {
            {
                Icon(
                    imageVector = AcnhIcons.Check,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                )
            }
        } else {
            null
        },
        label = { Text(if (isDonated) "已捐" else "捐赠", maxLines = 1, softWrap = false) },
    )
}
