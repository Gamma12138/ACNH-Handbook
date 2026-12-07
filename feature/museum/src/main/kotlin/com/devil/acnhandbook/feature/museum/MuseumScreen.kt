package com.devil.acnhandbook.feature.museum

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
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.devil.acnhandbook.designsystem.AcnhAssetImage
import com.devil.acnhandbook.designsystem.AcnhBatchAction
import com.devil.acnhandbook.designsystem.AcnhBatchSelectionBar
import com.devil.acnhandbook.designsystem.AcnhCheckbox
import com.devil.acnhandbook.designsystem.AcnhCollectionCountHeader
import com.devil.acnhandbook.designsystem.AcnhDropdownFilterChip
import com.devil.acnhandbook.designsystem.AcnhEmptyState
import com.devil.acnhandbook.designsystem.AcnhFilterChip
import com.devil.acnhandbook.designsystem.AcnhSelectableCard
import com.devil.acnhandbook.designsystem.AcnhIcons
import com.devil.acnhandbook.designsystem.AcnhResetFiltersChip
import com.devil.acnhandbook.designsystem.AcnhSearchField
import com.devil.acnhandbook.designsystem.AcnhSecondaryTabs
import com.devil.acnhandbook.designsystem.AcnhSegmentedTabs
import com.devil.acnhandbook.designsystem.AcnhStatusTag
import com.devil.acnhandbook.designsystem.AcnhStringSetSaver
import com.devil.acnhandbook.designsystem.AcnhTagTone
import com.devil.acnhandbook.designsystem.AcnhTestTags
import com.devil.acnhandbook.designsystem.AcnhWidthClass
import com.devil.acnhandbook.designsystem.acnhVerticalScroll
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
    onSetCritterNowPreset: () -> Unit = onApplyCritterNowPreset,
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
    var lastSelectedTab by rememberSaveable { mutableStateOf(state.filters.selectedTab) }

    LaunchedEffect(state.filters.selectedTab) {
        if (lastSelectedTab != state.filters.selectedTab) {
            lastSelectedTab = state.filters.selectedTab
            batchMode = false
            selectedBatchIds = emptySet()
        }
    }

    val visibleBatchIds: List<String> = when (state.filters.selectedTab) {
        MuseumTab.Artworks -> state.artworks.map { it.id }
        MuseumTab.Critters -> state.critters.map { it.id }
        MuseumTab.Fossils -> state.fossils.map { it.id }
    }
    val visibleIdSet = visibleBatchIds.toHashSet()
    LaunchedEffect(visibleBatchIds, batchMode) {
        if (batchMode && selectedBatchIds.any { it !in visibleIdSet }) {
            selectedBatchIds = selectedBatchIds.filterTo(LinkedHashSet()) { it in visibleIdSet }
        }
    }
    val toggleBatchId: (String) -> Unit = { id ->
        selectedBatchIds = if (id in selectedBatchIds) selectedBatchIds - id else selectedBatchIds + id
    }
    val enterBatchWithItem: (String) -> Unit = { id ->
        batchMode = true
        selectedBatchIds = selectedBatchIds + id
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

    val tabFiltersContent: @Composable (Dp) -> Unit = { horizontalPadding ->
        when (state.filters.selectedTab) {
            MuseumTab.Artworks -> ArtworkFilterRow(
                kind = state.filters.artworkKind,
                forgery = state.filters.artworkForgery,
                status = state.filters.artworkStatus,
                hasActiveFilters = hasActiveArtworkFilters,
                horizontalPadding = horizontalPadding,
                onKindChange = onArtworkKindChange,
                onForgeryChange = onArtworkForgeryChange,
                onStatusChange = onArtworkStatusChange,
                onReset = onResetArtworkFilters,
            )
            MuseumTab.Critters -> CritterFilterRow(
                filters = state.filters,
                currentMonth = state.currentMonth,
                currentHour = state.currentHour,
                hasActiveFilters = hasActiveCritterFilters,
                horizontalPadding = horizontalPadding,
                onKindChange = onCritterKindChange,
                onApplyNowPreset = onApplyCritterNowPreset,
                onOpenScheduleSheet = { showCritterScheduleSheet = true },
                onLeavingSoonChange = onCritterLeavingSoonChange,
                onStatusChange = onCritterStatusChange,
                onReset = onResetCritterFilters,
            )
            MuseumTab.Fossils -> FossilFilterRow(
                status = state.filters.fossilStatus,
                sort = state.filters.fossilSort,
                hasActiveFilters = hasActiveFossilFilters,
                horizontalPadding = horizontalPadding,
                onStatusChange = onFossilStatusChange,
                onSortChange = onFossilSortChange,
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
                    compact = true,
                    modifier = Modifier.weight(0.45f),
                )
                AcnhSearchField(
                    query = searchQuery,
                    placeholder = searchPlaceholder,
                    onQueryChange = onSearchChange,
                    modifier = Modifier.weight(0.55f),
                )
            }
        } else {
            MuseumTabRow(
                selectedTab = state.filters.selectedTab,
                onSelectTab = onSelectTab,
                compact = false,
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
            tabFiltersContent(16.dp)
        }

        val isTabEmpty = when (state.filters.selectedTab) {
            MuseumTab.Artworks -> state.artworks.isEmpty()
            MuseumTab.Critters -> state.critters.isEmpty()
            MuseumTab.Fossils -> state.fossils.isEmpty()
        }
        val critterDisplayMonth = state.filters.critterMonth ?: state.currentMonth
        val critterDisplayHour = state.filters.critterHour ?: state.currentHour

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
        ) {
            LazyVerticalGrid(
                columns = columns,
                modifier = Modifier
                    .fillMaxSize()
                    .testTag(AcnhTestTags.MUSEUM_GRID)
                    .acnhVerticalScroll(),
                contentPadding = PaddingValues(
                    start = 16.dp,
                    end = 16.dp,
                    top = if (compactHeight) 8.dp else 12.dp,
                    bottom = if (batchMode) 112.dp else if (compactHeight) 8.dp else 12.dp,
                ),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                if (compactHeight) {
                    item(
                        key = "compact_filters_${state.filters.selectedTab.name}",
                        span = { GridItemSpan(maxLineSpan) },
                    ) {
                        tabFiltersContent(0.dp)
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
                item(
                    key = "count_${state.filters.selectedTab.name}",
                    span = { GridItemSpan(maxLineSpan) },
                ) {
                    val (countTitle, countSummary) = when (state.filters.selectedTab) {
                        MuseumTab.Artworks -> "艺术品" to "${state.artworks.size} / ${state.progress.artworksTotal} 件"
                        MuseumTab.Critters -> "生物图鉴" to "${state.critters.size} / ${state.progress.crittersTotal} 种"
                        MuseumTab.Fossils -> "化石收藏" to "${state.fossils.size} / ${state.progress.fossilsTotal} 个"
                    }
                    AcnhCollectionCountHeader(
                        title = countTitle,
                        countSummary = countSummary,
                        batchActive = batchMode,
                        onEnterBatchMode = if (visibleBatchIds.isNotEmpty()) {
                            { batchMode = true }
                        } else {
                            null
                        },
                    )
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
                            onLongClick = {
                                if (!batchMode) enterBatchWithItem(artwork.id)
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
                            onLongClick = {
                                if (!batchMode) enterBatchWithItem(critter.id)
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
                            onLongClick = {
                                if (!batchMode) enterBatchWithItem(fossil.id)
                            },
                            onToggleDonated = { onToggleFossilDonated(fossil.id) },
                        )
                    }
                }
            }
            }

            val allVisibleSelected = visibleBatchIds.isNotEmpty() && visibleBatchIds.all { it in selectedBatchIds }
            val applyBatchDonated: (Boolean) -> Unit = { donated ->
                val targets = selectedBatchIds.filterTo(LinkedHashSet()) { it in visibleIdSet }
                if (targets.isNotEmpty()) {
                    when (state.filters.selectedTab) {
                        MuseumTab.Artworks -> onBatchArtworkDonated(targets, donated)
                        MuseumTab.Critters -> onBatchCritterDonated(targets, donated)
                        MuseumTab.Fossils -> onBatchFossilDonated(targets, donated)
                    }
                    selectedBatchIds = emptySet()
                    batchMode = false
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
                modifier = Modifier.align(Alignment.BottomCenter),
            )
        }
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
            onSelectNow = onSetCritterNowPreset,
            onDismiss = { showCritterScheduleSheet = false },
        )
    }
}

@Composable
private fun MuseumTabRow(
    selectedTab: MuseumTab,
    onSelectTab: (MuseumTab) -> Unit,
    compact: Boolean,
    modifier: Modifier = Modifier,
) {
    AcnhSegmentedTabs(
        options = MuseumTab.entries.map { it.label },
        selectedIndex = MuseumTab.entries.indexOf(selectedTab).coerceAtLeast(0),
        onSelect = { index ->
            MuseumTab.entries.getOrNull(index)?.let(onSelectTab)
        },
        compact = compact,
        modifier = modifier,
    )
}

@Composable
private fun ArtworkFilterRow(
    kind: ArtworkKindFilter,
    forgery: ArtworkForgeryFilter,
    status: DonationFilter,
    hasActiveFilters: Boolean,
    horizontalPadding: Dp,
    onKindChange: (ArtworkKindFilter) -> Unit,
    onForgeryChange: (ArtworkForgeryFilter) -> Unit,
    onStatusChange: (DonationFilter) -> Unit,
    onReset: () -> Unit,
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        AcnhSecondaryTabs(
            options = ArtworkKindFilter.entries.map { it.label },
            selectedIndex = ArtworkKindFilter.entries.indexOf(kind).coerceAtLeast(0),
            onSelect = { index ->
                ArtworkKindFilter.entries.getOrNull(index)?.let(onKindChange)
            },
            horizontalPadding = horizontalPadding,
        )

        LazyRow(
            contentPadding = PaddingValues(start = horizontalPadding, end = horizontalPadding, top = 8.dp, bottom = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            items(
                items = ArtworkForgeryFilter.entries.filter { it != ArtworkForgeryFilter.All },
                key = { it.name },
                contentType = { "artwork_forgery_chip" },
            ) { item ->
                val selected = forgery == item
                AcnhFilterChip(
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
            if (hasActiveFilters) {
                item {
                    AcnhResetFiltersChip(onClick = onReset)
                }
            }
        }
    }
}

@Composable
private fun CritterFilterRow(
    filters: MuseumFilterState,
    currentMonth: Int,
    currentHour: Int,
    hasActiveFilters: Boolean,
    horizontalPadding: Dp,
    onKindChange: (CritterKindFilter) -> Unit,
    onApplyNowPreset: () -> Unit,
    onOpenScheduleSheet: () -> Unit,
    onLeavingSoonChange: (Boolean) -> Unit,
    onStatusChange: (DonationFilter) -> Unit,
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
        AcnhSecondaryTabs(
            options = CritterKindFilter.entries.map { item ->
                when (item) {
                    CritterKindFilter.All -> "全部"
                    CritterKindFilter.Fish -> "鱼类"
                    CritterKindFilter.Bug -> "昆虫"
                    CritterKindFilter.Sea -> "海洋"
                }
            },
            selectedIndex = CritterKindFilter.entries.indexOf(filters.critterKind).coerceAtLeast(0),
            onSelect = { index ->
                CritterKindFilter.entries.getOrNull(index)?.let(onKindChange)
            },
            horizontalPadding = horizontalPadding,
        )

        LazyRow(
            contentPadding = PaddingValues(start = horizontalPadding, end = horizontalPadding, top = 8.dp, bottom = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            item {
                AcnhFilterChip(
                    selected = isNowSelected,
                    onClick = onApplyNowPreset,
                    label = { Text("此刻可抓") },
                )
            }
            item {
                AcnhFilterChip(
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
                AcnhFilterChip(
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
    horizontalPadding: Dp,
    onStatusChange: (DonationFilter) -> Unit,
    onSortChange: (FossilSort) -> Unit,
    onReset: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState())
            .padding(start = horizontalPadding, end = horizontalPadding, top = 8.dp, bottom = 4.dp),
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
    onLongClick: () -> Unit,
    onToggleDonated: () -> Unit,
) {
    AcnhSelectableCard(
        selected = batchMode && selected,
        onClick = onClick,
        onLongClick = onLongClick,
        shape = MaterialTheme.shapes.medium,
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
                color = MaterialTheme.colorScheme.surfaceContainerHigh,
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
                AcnhCheckbox(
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
    onLongClick: () -> Unit,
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

    AcnhSelectableCard(
        selected = batchMode && selected,
        onClick = onClick,
        onLongClick = onLongClick,
        shape = MaterialTheme.shapes.medium,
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
                color = MaterialTheme.colorScheme.surfaceContainerHigh,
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
                AcnhCheckbox(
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
    onLongClick: () -> Unit,
    onToggleDonated: () -> Unit,
) {
    AcnhSelectableCard(
        selected = batchMode && selected,
        onClick = onClick,
        onLongClick = onLongClick,
        shape = MaterialTheme.shapes.medium,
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
                color = MaterialTheme.colorScheme.surfaceContainerHigh,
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
                AcnhCheckbox(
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
private fun DonatedToggleChip(
    isDonated: Boolean,
    onToggle: () -> Unit,
) {
    AcnhFilterChip(
        selected = isDonated,
        onClick = onToggle,
        unselectedContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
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
