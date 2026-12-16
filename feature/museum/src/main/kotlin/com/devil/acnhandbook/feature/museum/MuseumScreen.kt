package com.devil.acnhandbook.feature.museum

import androidx.annotation.StringRes
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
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
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import com.devil.acnhandbook.designsystem.acnhImeVisible
import com.devil.acnhandbook.designsystem.AcnhAlertDialog
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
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
import com.devil.acnhandbook.designsystem.AcnhOrdinancePickerSheet
import com.devil.acnhandbook.designsystem.AcnhResetFiltersChip
import com.devil.acnhandbook.designsystem.AcnhSearchField
import com.devil.acnhandbook.designsystem.AcnhSecondaryTabs
import com.devil.acnhandbook.designsystem.AcnhSegmentedTabs
import com.devil.acnhandbook.designsystem.AcnhStatusTag
import com.devil.acnhandbook.designsystem.AcnhStringSetSaver
import com.devil.acnhandbook.designsystem.AcnhTagTone
import com.devil.acnhandbook.designsystem.AcnhTestTags
import com.devil.acnhandbook.designsystem.acnhVerticalScroll
import com.devil.acnhandbook.designsystem.rememberAcnhAdaptiveLayout
import com.devil.acnhandbook.designsystem.rememberBatchBarLayout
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
import com.devil.acnhandbook.model.IslandOrdinance
import kotlinx.coroutines.launch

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
    onApplyCritterWindow: (CritterKindFilter, Int, Int?) -> Unit = { _, _, _ -> },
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
    onSetHemisphere: (Hemisphere) -> Unit = {},
    onSetIslandOrdinance: (IslandOrdinance) -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val scope = rememberCoroutineScope()
    val artworksGridState = rememberLazyGridState()
    val crittersGridState = rememberLazyGridState()
    val fossilsGridState = rememberLazyGridState()
    val toggleHemisphere = {
        val next = if (state.progress.hemisphere == Hemisphere.North) {
            Hemisphere.South
        } else {
            Hemisphere.North
        }
        onSetHemisphere(next)
    }
    var selectedArtworkId by rememberSaveable { mutableStateOf<String?>(null) }
    var selectedCritterId by rememberSaveable { mutableStateOf<String?>(null) }
    var selectedFossilId by rememberSaveable { mutableStateOf<String?>(null) }
    var showCritterScheduleSheet by rememberSaveable { mutableStateOf(false) }
    var showCritterWindowSheet by rememberSaveable { mutableStateOf(false) }
    var showOrdinancePicker by rememberSaveable { mutableStateOf(false) }
    val batchBar = rememberBatchBarLayout()
    val tab = state.filters.selectedTab
    val searching = acnhImeVisible()
    var batchMode by rememberSaveable(tab) { mutableStateOf(false) }
    var selectedBatchIds by rememberSaveable(tab, stateSaver = AcnhStringSetSaver) {
        mutableStateOf(emptySet())
    }
    var pendingDonation by rememberSaveable(tab) { mutableStateOf<Boolean?>(null) }

    val visibleBatchIds: List<String> = when (state.filters.selectedTab) {
        MuseumTab.Artworks -> state.artworks.map { it.id }
        MuseumTab.Critters -> state.critters.map { it.id }
        MuseumTab.Fossils -> state.fossils.map { it.id }
    }
    val visibleSelectedCount = visibleBatchIds.count { it in selectedBatchIds }
    val toggleBatchId: (String) -> Unit = { id ->
        selectedBatchIds = if (id in selectedBatchIds) selectedBatchIds - id else selectedBatchIds + id
    }
    val enterBatchWithItem: (String) -> Unit = { id ->
        batchMode = true
        selectedBatchIds = selectedBatchIds + id
    }

    val compactHeight = rememberAcnhAdaptiveLayout().isCompactHeight

    val searchQuery = when (state.filters.selectedTab) {
        MuseumTab.Artworks -> state.filters.artworkQuery
        MuseumTab.Critters -> state.filters.critterQuery
        MuseumTab.Fossils -> state.filters.fossilQuery
    }
    val searchPlaceholder = when (state.filters.selectedTab) {
        MuseumTab.Artworks -> stringResource(R.string.museum_search_artworks)
        MuseumTab.Critters -> stringResource(R.string.museum_search_critters)
        MuseumTab.Fossils -> stringResource(R.string.museum_search_fossils)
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
            if (!searching) tabFiltersContent(16.dp)
        }

        val isTabEmpty = when (state.filters.selectedTab) {
            MuseumTab.Artworks -> state.artworks.isEmpty()
            MuseumTab.Critters -> state.critters.isEmpty()
            MuseumTab.Fossils -> state.fossils.isEmpty()
        }
        val critterDisplayMonth = state.filters.critterMonth ?: state.currentMonth
        val critterDisplayHour: Int? = when {
            state.filters.critterHour != null -> state.filters.critterHour
            state.filters.critterMonth != null -> null
            else -> state.currentHour
        }
        val activeGridState = when (state.filters.selectedTab) {
            MuseumTab.Artworks -> artworksGridState
            MuseumTab.Critters -> crittersGridState
            MuseumTab.Fossils -> fossilsGridState
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
        ) {
            key(state.filters.selectedTab) {
            LazyVerticalGrid(
                state = activeGridState,
                columns = GridCells.Adaptive(minSize = 320.dp),
                modifier = Modifier
                    .fillMaxSize()
                    .testTag(AcnhTestTags.MUSEUM_GRID)
                    .acnhVerticalScroll(),
                contentPadding = PaddingValues(
                    start = 16.dp,
                    end = 16.dp,
                    top = if (compactHeight) 8.dp else 12.dp,
                    bottom = batchBar.bottomPadding(batchMode, if (compactHeight) 8.dp else 12.dp),
                ),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                if (compactHeight && !searching) {
                    item(
                        key = "compact_filters_${state.filters.selectedTab.name}",
                        span = { GridItemSpan(maxLineSpan) },
                    ) {
                        tabFiltersContent(0.dp)
                    }
                }
                if (!searching) {
                    item(
                        key = "hero_${state.filters.selectedTab.name}",
                        span = { GridItemSpan(maxLineSpan) },
                    ) {
                        val bellBoomActive = state.islandOrdinance == IslandOrdinance.BellBoom
                        when (state.filters.selectedTab) {
                            MuseumTab.Artworks -> ArtHeroHeader(progress = state.progress)
                            MuseumTab.Critters -> CritterHeroHeader(
                                progress = state.progress,
                                selectedKind = state.filters.critterKind,
                                allCritters = state.allCritters,
                                onSelectKind = onCritterKindChange,
                                onToggleHemisphere = toggleHemisphere,
                                bellBoomActive = bellBoomActive,
                                onOpenOrdinancePicker = { showOrdinancePicker = true },
                            )
                            MuseumTab.Fossils -> FossilHeroHeader(
                                progress = state.progress,
                                bellBoomActive = bellBoomActive,
                                onOpenOrdinancePicker = { showOrdinancePicker = true },
                            )
                        }
                    }
                    if (state.filters.selectedTab == MuseumTab.Critters && state.critterWindowPlans != null) {
                        item(
                            key = "critter_window_planner_entry",
                            span = { GridItemSpan(maxLineSpan) },
                        ) {
                            CritterWindowPlannerEntryBar(
                                plans = state.critterWindowPlans,
                                selectedKind = state.filters.critterKind,
                                onClick = { showCritterWindowSheet = true },
                            )
                        }
                    }
                }
                item(
                    key = "count_${state.filters.selectedTab.name}",
                    span = { GridItemSpan(maxLineSpan) },
                ) {
                    val (countTitle, countSummary) = when (state.filters.selectedTab) {
                        MuseumTab.Artworks -> stringResource(R.string.museum_count_title_artworks) to
                            stringResource(R.string.museum_count_artworks, state.artworks.size, state.progress.artworksTotal)
                        MuseumTab.Critters -> stringResource(R.string.museum_count_title_critters) to
                            stringResource(R.string.museum_count_critters, state.critters.size, state.progress.crittersTotal)
                        MuseumTab.Fossils -> stringResource(R.string.museum_count_title_fossils) to
                            stringResource(R.string.museum_count_fossils, state.fossils.size, state.progress.fossilsTotal)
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
                            title = stringResource(R.string.museum_empty_artworks_title),
                            subtitle = stringResource(R.string.museum_empty_artworks_subtitle),
                            icon = AcnhIcons.Museum,
                            actionLabel = stringResource(R.string.museum_clear_filters),
                            onAction = onResetArtworkFilters,
                        )
                        MuseumTab.Critters -> AcnhEmptyState(
                            title = stringResource(R.string.museum_empty_critters_title),
                            subtitle = stringResource(R.string.museum_empty_critters_subtitle),
                            icon = AcnhIcons.Museum,
                            actionLabel = stringResource(R.string.museum_clear_filters),
                            onAction = onResetCritterFilters,
                        )
                        MuseumTab.Fossils -> AcnhEmptyState(
                            title = stringResource(R.string.museum_empty_fossils_title),
                            subtitle = stringResource(R.string.museum_empty_fossils_subtitle),
                            icon = AcnhIcons.Museum,
                            actionLabel = stringResource(R.string.museum_clear_filters),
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
                            hemisphere = state.progress.hemisphere,
                            currentMonth = critterDisplayMonth,
                            currentHour = critterDisplayHour,
                            islandOrdinance = state.islandOrdinance,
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
                            islandOrdinance = state.islandOrdinance,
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
                    batchMode = false
                }
            }
            val requestDonation: (Boolean) -> Unit = { donated ->
                if (visibleSelectedCount < selectedBatchIds.size) pendingDonation = donated
                else applyBatchDonated(donated)
            }
            pendingDonation?.let { donated ->
                val label = stringResource(
                    if (donated) R.string.museum_batch_mark_donated else R.string.museum_batch_mark_undonated,
                )
                AcnhAlertDialog(
                    onDismissRequest = { pendingDonation = null },
                    title = label,
                    summary = stringResource(
                        R.string.museum_batch_hidden,
                        selectedBatchIds.size,
                        selectedBatchIds.size - visibleSelectedCount,
                    ),
                    confirmLabel = label,
                    dismissLabel = stringResource(android.R.string.cancel),
                    onConfirm = {
                        pendingDonation = null
                        applyBatchDonated(donated)
                    },
                )
            }
            AcnhBatchSelectionBar(
                visible = batchMode,
                visibleSelectedCount = visibleSelectedCount,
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
                        label = stringResource(R.string.museum_batch_mark_donated),
                        emphasized = true,
                        onClick = { requestDonation(true) },
                    ),
                    AcnhBatchAction(
                        label = stringResource(R.string.museum_batch_mark_undonated),
                        onClick = { requestDonation(false) },
                    ),
                ),
                modifier = Modifier.align(Alignment.BottomCenter).then(batchBar.modifier),
            )
        }
    }

    if (showOrdinancePicker) {
        AcnhOrdinancePickerSheet(
            selectedOrdinance = state.islandOrdinance,
            onSelect = onSetIslandOrdinance,
            onDismiss = { showOrdinancePicker = false },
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
                islandOrdinance = state.islandOrdinance,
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
                islandOrdinance = state.islandOrdinance,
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

    if (showCritterWindowSheet && state.critterWindowPlans != null) {
        CritterWindowPlannerSheet(
            plans = state.critterWindowPlans,
            allCritters = state.allCritters,
            initialKind = state.filters.critterKind,
            hemisphere = state.progress.hemisphere,
            onToggleHemisphere = toggleHemisphere,
            onOpenCritter = { critterId ->
                showCritterWindowSheet = false
                selectedCritterId = critterId
            },
            onApplyWindow = { kind, month, hour ->
                onApplyCritterWindow(kind, month, hour)
                scope.launch { crittersGridState.scrollToItem(0) }
            },
            onDismiss = { showCritterWindowSheet = false },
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
        options = MuseumTab.entries.map { stringResource(it.labelRes) },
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
            options = ArtworkKindFilter.entries.map { stringResource(it.labelRes()) },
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
                    label = { Text(stringResource(item.labelRes())) },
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
        filters.critterMonth != null && filters.critterHour != null -> stringResource(
            R.string.museum_schedule_month_hour,
            formatShortMonth(filters.critterMonth),
            formatHour(filters.critterHour),
        )
        filters.critterMonth != null -> formatShortMonth(filters.critterMonth)
        filters.critterHour != null -> formatHour(filters.critterHour)
        else -> stringResource(R.string.museum_critter_schedule_default)
    }

    Column(modifier = Modifier.fillMaxWidth()) {
        AcnhSecondaryTabs(
            options = CritterKindFilter.entries.map { stringResource(it.labelRes()) },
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
                    label = { Text(stringResource(R.string.museum_critter_now)) },
                )
            }
            item {
                AcnhFilterChip(
                    selected = filters.critterMonth != null || filters.critterHour != null,
                    onClick = onOpenScheduleSheet,
                    role = androidx.compose.ui.semantics.Role.Button,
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
                    label = { Text(stringResource(R.string.museum_critter_leaving_soon)) },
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
            label = stringResource(sort.labelRes()),
            selected = sort != FossilSort.Number,
            options = FossilSort.entries.map { it to stringResource(it.labelRes()) },
            current = sort,
            trailingContentDescription = stringResource(R.string.museum_fossil_sort_menu_cd),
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
        DonationFilter.All -> stringResource(R.string.museum_donation_chip_default)
        DonationFilter.Missing -> stringResource(R.string.museum_donation_missing)
        DonationFilter.Donated -> stringResource(R.string.museum_donation_donated)
    }
    AcnhDropdownFilterChip(
        label = chipLabel,
        selected = status != DonationFilter.All,
        options = DonationFilter.entries.map { it to stringResource(it.labelRes()) },
        current = status,
        trailingContentDescription = stringResource(R.string.museum_donation_menu_cd),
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
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = artwork.originalTitleZh ?: artwork.originalTitle ?: artwork.nameEn.orEmpty(),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    AcnhStatusTag(
                        text = stringResource(
                            if (artwork.kind == "painting") {
                                R.string.museum_art_kind_painting
                            } else {
                                R.string.museum_art_kind_sculpture
                            },
                        ),
                    )
                    AcnhStatusTag(
                        text = stringResource(
                            if (artwork.isAlwaysGenuine) {
                                R.string.museum_art_forgery_genuine_only
                            } else {
                                R.string.museum_art_forgery_has_fake
                            },
                        ),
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

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CritterCard(
    critter: Critter,
    hemisphere: Hemisphere,
    currentMonth: Int,
    currentHour: Int?,
    islandOrdinance: IslandOrdinance = IslandOrdinance.None,
    isDonated: Boolean,
    batchMode: Boolean,
    selected: Boolean,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    onToggleDonated: () -> Unit,
) {
    val schedule = CritterSchedule.scheduleFor(critter, hemisphere)
    val monthSpec = schedule.getOrNull(currentMonth - 1).orEmpty()
    val availableNow = if (currentHour == null) {
        monthSpec.isNotBlank()
    } else {
        CritterSchedule.isActive(critter, hemisphere, currentMonth, currentHour)
    }
    val leavingSoon = CritterSchedule.isLeavingNextMonth(critter, hemisphere, currentMonth)
    val kindLabel = when (critter.kind) {
        "fish" -> stringResource(R.string.museum_critter_kind_fish)
        "bug" -> stringResource(R.string.museum_critter_kind_bug)
        "sea" -> stringResource(R.string.museum_critter_kind_sea)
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
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Text(
                    text = critter.name,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                val shadowLabel = critter.shadow?.takeIf { it.isNotBlank() }?.let {
                    val prefixRes = if (critter.kind == "sea") {
                        R.string.museum_critter_sea_shadow_prefix
                    } else {
                        R.string.museum_critter_shadow_prefix
                    }
                    stringResource(prefixRes, it)
                }
                val priceLabel = critter.sell.takeIf { it > 0 }?.let { raw ->
                    val adjusted = islandOrdinance.applyBellPrice(raw)
                    stringResource(R.string.museum_bells_format, formatBells(adjusted))
                }
                val infoLine = listOfNotNull(
                    kindLabel,
                    critter.place,
                    shadowLabel,
                    critter.speed?.takeIf { it.isNotBlank() },
                    critter.weather?.takeIf { it.isNotBlank() },
                    priceLabel,
                ).joinToString(" · ")
                Text(
                    text = infoLine,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    val monthLabel = formatShortMonth(currentMonth)
                    AcnhStatusTag(
                        text = if (monthSpec.isNotBlank()) {
                            stringResource(R.string.museum_critter_month_active, monthLabel, formatScheduleSpec(monthSpec))
                        } else {
                            stringResource(R.string.museum_critter_month_inactive, monthLabel)
                        },
                        tone = if (availableNow) AcnhTagTone.Positive else AcnhTagTone.Neutral,
                    )
                    if (leavingSoon) {
                        AcnhStatusTag(
                            text = stringResource(R.string.museum_critter_leaving_soon),
                            tone = AcnhTagTone.Caution,
                        )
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
    islandOrdinance: IslandOrdinance = IslandOrdinance.None,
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
                val sellBells = islandOrdinance.applyBellPrice(fossil.sell)
                val meta = listOfNotNull(
                    fossil.group?.takeIf { it.isNotBlank() && !it.equals(fossil.name, ignoreCase = true) },
                    stringResource(R.string.museum_bells_format, formatBells(sellBells)),
                    if (islandOrdinance == IslandOrdinance.BellBoom) {
                        stringResource(R.string.museum_bell_boom_tag)
                    } else {
                        null
                    },
                ).joinToString(" · ")
                Text(
                    text = meta,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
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
        label = {
            Text(
                stringResource(if (isDonated) R.string.museum_chip_donated else R.string.museum_chip_donate),
                maxLines = 1,
                softWrap = false,
            )
        },
    )
}

@StringRes
private fun DonationFilter.labelRes(): Int = when (this) {
    DonationFilter.All -> R.string.museum_donation_all
    DonationFilter.Missing -> R.string.museum_donation_missing
    DonationFilter.Donated -> R.string.museum_donation_donated
}

@StringRes
private fun ArtworkKindFilter.labelRes(): Int = when (this) {
    ArtworkKindFilter.All -> R.string.museum_art_kind_all
    ArtworkKindFilter.Painting -> R.string.museum_art_kind_painting
    ArtworkKindFilter.Statue -> R.string.museum_art_kind_sculpture
}

@StringRes
private fun ArtworkForgeryFilter.labelRes(): Int = when (this) {
    ArtworkForgeryFilter.All -> R.string.museum_art_forgery_all
    ArtworkForgeryFilter.HasFake -> R.string.museum_art_forgery_has_fake
    ArtworkForgeryFilter.AlwaysGenuine -> R.string.museum_art_forgery_genuine_only
}

@StringRes
private fun CritterKindFilter.labelRes(): Int = when (this) {
    CritterKindFilter.All -> R.string.museum_critter_kind_all
    CritterKindFilter.Fish -> R.string.museum_critter_kind_fish
    CritterKindFilter.Bug -> R.string.museum_critter_kind_bug
    CritterKindFilter.Sea -> R.string.museum_critter_kind_sea
}

@StringRes
private fun FossilSort.labelRes(): Int = when (this) {
    FossilSort.Number -> R.string.museum_fossil_sort_number
    FossilSort.SellDesc -> R.string.museum_fossil_sort_price_desc
    FossilSort.SellAsc -> R.string.museum_fossil_sort_price_asc
}
