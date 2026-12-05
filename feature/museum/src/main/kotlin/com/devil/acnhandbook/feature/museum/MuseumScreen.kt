package com.devil.acnhandbook.feature.museum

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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SecondaryTabRow
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import com.devil.acnhandbook.designsystem.AcnhEmptyState
import com.devil.acnhandbook.designsystem.AcnhIcons
import com.devil.acnhandbook.designsystem.AcnhStatusTag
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
    onSetHemisphere: (Hemisphere) -> Unit,
    onArtworkQueryChange: (String) -> Unit,
    onArtworkKindChange: (ArtworkKindFilter) -> Unit,
    onArtworkForgeryChange: (ArtworkForgeryFilter) -> Unit,
    onArtworkStatusChange: (DonationFilter) -> Unit,
    onResetArtworkFilters: () -> Unit,
    onToggleArtworkDonated: (String) -> Unit,
    onCritterQueryChange: (String) -> Unit,
    onCritterKindChange: (CritterKindFilter) -> Unit,
    onCritterMonthChange: (Int?) -> Unit,
    onCritterHourChange: (Int?) -> Unit,
    onApplyCritterNowPreset: () -> Unit,
    onCritterLeavingSoonChange: (Boolean) -> Unit,
    onCritterStatusChange: (DonationFilter) -> Unit,
    onResetCritterFilters: () -> Unit,
    onToggleCritterDonated: (String) -> Unit,
    onFossilQueryChange: (String) -> Unit,
    onFossilStatusChange: (DonationFilter) -> Unit,
    onFossilSortChange: (FossilSort) -> Unit,
    onResetFossilFilters: () -> Unit,
    onToggleFossilDonated: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    var selectedArtworkId by rememberSaveable { mutableStateOf<String?>(null) }
    var selectedCritterId by rememberSaveable { mutableStateOf<String?>(null) }
    var selectedFossilId by rememberSaveable { mutableStateOf<String?>(null) }
    var showCritterScheduleSheet by rememberSaveable { mutableStateOf(false) }

    val adaptive = rememberAcnhAdaptiveLayout()
    val columns = when (adaptive.widthClass) {
        AcnhWidthClass.Compact -> GridCells.Fixed(1)
        AcnhWidthClass.Medium -> GridCells.Fixed(2)
        AcnhWidthClass.Expanded -> GridCells.Fixed(3)
    }

    Column(modifier = modifier.fillMaxSize()) {
        SingleChoiceSegmentedButtonRow(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
        ) {
            MuseumTab.entries.forEachIndexed { index, tab ->
                SegmentedButton(
                    selected = state.filters.selectedTab == tab,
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

        when (state.filters.selectedTab) {
            MuseumTab.Artworks -> {
                MuseumSearchField(
                    value = state.filters.artworkQuery,
                    placeholder = "搜索名画、雕塑、原作或真伪线索",
                    onValueChange = onArtworkQueryChange,
                )
                ArtworkFilterRow(
                    kind = state.filters.artworkKind,
                    forgery = state.filters.artworkForgery,
                    status = state.filters.artworkStatus,
                    onKindChange = onArtworkKindChange,
                    onForgeryChange = onArtworkForgeryChange,
                    onStatusChange = onArtworkStatusChange,
                )
                if (state.artworks.isEmpty()) {
                    ArtHeroHeader(
                        progress = state.progress,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp),
                    )
                    AcnhEmptyState(
                        title = "没有匹配的艺术品",
                        subtitle = "调整搜索关键词或真伪/捐赠筛选条件试试看",
                        icon = AcnhIcons.Museum,
                        actionLabel = "清除筛选",
                        onAction = onResetArtworkFilters,
                    )
                } else {
                    LazyVerticalGrid(
                        columns = columns,
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(16.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        item(
                            key = "art_hero",
                            span = { GridItemSpan(maxLineSpan) },
                        ) {
                            ArtHeroHeader(progress = state.progress)
                        }
                        items(state.artworks, key = { it.id }) { artwork ->
                            ArtworkCard(
                                artwork = artwork,
                                isDonated = artwork.id in state.donatedArtworkIds,
                                onClick = { selectedArtworkId = artwork.id },
                                onToggleDonated = { onToggleArtworkDonated(artwork.id) },
                            )
                        }
                    }
                }
            }

            MuseumTab.Critters -> {
                MuseumSearchField(
                    value = state.filters.critterQuery,
                    placeholder = "搜索生物名称、地点、鱼影或拉丁学名",
                    onValueChange = onCritterQueryChange,
                )
                CritterFilterRow(
                    filters = state.filters,
                    currentMonth = state.currentMonth,
                    currentHour = state.currentHour,
                    onKindChange = onCritterKindChange,
                    onApplyNowPreset = onApplyCritterNowPreset,
                    onOpenScheduleSheet = { showCritterScheduleSheet = true },
                    onLeavingSoonChange = onCritterLeavingSoonChange,
                    onStatusChange = onCritterStatusChange,
                )
                if (state.critters.isEmpty()) {
                    CritterHeroHeader(
                        progress = state.progress,
                        onSetHemisphere = onSetHemisphere,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp),
                    )
                    AcnhEmptyState(
                        title = "没有匹配的生物",
                        subtitle = "当前半球、时段或筛选条件下暂无符合条件的鱼类、昆虫或海洋生物",
                        icon = AcnhIcons.Museum,
                        actionLabel = "清除筛选",
                        onAction = onResetCritterFilters,
                    )
                } else {
                    LazyVerticalGrid(
                        columns = columns,
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(16.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        item(
                            key = "critter_hero",
                            span = { GridItemSpan(maxLineSpan) },
                        ) {
                            CritterHeroHeader(
                                progress = state.progress,
                                onSetHemisphere = onSetHemisphere,
                            )
                        }
                        items(state.critters, key = { it.id }) { critter ->
                            CritterCard(
                                critter = critter,
                                scientificName = state.scientificNames.forCritter(critter.kind, critter.num),
                                hemisphere = state.progress.hemisphere,
                                currentMonth = state.currentMonth,
                                currentHour = state.currentHour,
                                isDonated = critter.id in state.donatedCritterIds,
                                onClick = { selectedCritterId = critter.id },
                                onToggleDonated = { onToggleCritterDonated(critter.id) },
                            )
                        }
                    }
                }
            }

            MuseumTab.Fossils -> {
                MuseumSearchField(
                    value = state.filters.fossilQuery,
                    placeholder = "搜索化石名称或所属恐龙骨架组",
                    onValueChange = onFossilQueryChange,
                )
                FossilFilterRow(
                    status = state.filters.fossilStatus,
                    sort = state.filters.fossilSort,
                    onStatusChange = onFossilStatusChange,
                    onSortChange = onFossilSortChange,
                )
                if (state.fossils.isEmpty()) {
                    FossilHeroHeader(
                        progress = state.progress,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp),
                    )
                    AcnhEmptyState(
                        title = "没有匹配的化石",
                        subtitle = "调整搜索关键词或捐赠状态筛选试试看",
                        icon = AcnhIcons.Museum,
                        actionLabel = "清除筛选",
                        onAction = onResetFossilFilters,
                    )
                } else {
                    LazyVerticalGrid(
                        columns = columns,
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(16.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        item(
                            key = "fossil_hero",
                            span = { GridItemSpan(maxLineSpan) },
                        ) {
                            FossilHeroHeader(progress = state.progress)
                        }
                        items(state.fossils, key = { it.id }) { fossil ->
                            FossilCard(
                                fossil = fossil,
                                isDonated = fossil.id in state.donatedFossilIds,
                                onClick = { selectedFossilId = fossil.id },
                                onToggleDonated = { onToggleFossilDonated(fossil.id) },
                            )
                        }
                    }
                }
            }
        }
    }

    selectedArtworkId?.let { id ->
        val artwork = state.artworks.firstOrNull { it.id == id }
        if (artwork != null) {
            ArtworkDetailSheet(
                artwork = artwork,
                isDonated = artwork.id in state.donatedArtworkIds,
                onToggleDonated = { onToggleArtworkDonated(artwork.id) },
                onDismiss = { selectedArtworkId = null },
            )
        } else {
            selectedArtworkId = null
        }
    }

    selectedCritterId?.let { id ->
        val critter = state.critters.firstOrNull { it.id == id }
        if (critter != null) {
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
        } else {
            selectedCritterId = null
        }
    }

    selectedFossilId?.let { id ->
        val fossil = state.fossils.firstOrNull { it.id == id }
        if (fossil != null) {
            val groupParts = fossil.group?.let { state.fossilGroups[it] }.orEmpty()
            FossilDetailSheet(
                fossil = fossil,
                groupParts = groupParts,
                donatedFossilIds = state.donatedFossilIds,
                onToggleFossilDonated = onToggleFossilDonated,
                onDismiss = { selectedFossilId = null },
            )
        } else {
            selectedFossilId = null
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
private fun MuseumSearchField(
    value: String,
    placeholder: String,
    onValueChange: (String) -> Unit,
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp),
        singleLine = true,
        shape = MaterialTheme.shapes.medium,
        leadingIcon = {
            Icon(
                imageVector = Icons.Filled.Search,
                contentDescription = null,
            )
        },
        trailingIcon = {
            if (value.isNotEmpty()) {
                IconButton(onClick = { onValueChange("") }) {
                    Icon(
                        imageVector = Icons.Filled.Close,
                        contentDescription = "清空搜索",
                    )
                }
            }
        },
        placeholder = {
            Text(
                text = placeholder,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        },
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ArtworkFilterRow(
    kind: ArtworkKindFilter,
    forgery: ArtworkForgeryFilter,
    status: DonationFilter,
    onKindChange: (ArtworkKindFilter) -> Unit,
    onForgeryChange: (ArtworkForgeryFilter) -> Unit,
    onStatusChange: (DonationFilter) -> Unit,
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
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            items(ArtworkForgeryFilter.entries.filter { it != ArtworkForgeryFilter.All }) { item ->
                val selected = forgery == item
                FilterChip(
                    selected = selected,
                    onClick = {
                        onForgeryChange(if (selected) ArtworkForgeryFilter.All else item)
                    },
                    label = { Text(item.label) },
                    modifier = Modifier.heightIn(min = 48.dp),
                )
            }
            item {
                DonationStatusMenuChip(
                    status = status,
                    onStatusChange = onStatusChange,
                )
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
    onKindChange: (CritterKindFilter) -> Unit,
    onApplyNowPreset: () -> Unit,
    onOpenScheduleSheet: () -> Unit,
    onLeavingSoonChange: (Boolean) -> Unit,
    onStatusChange: (DonationFilter) -> Unit,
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
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            item {
                FilterChip(
                    selected = isNowSelected,
                    onClick = onApplyNowPreset,
                    label = { Text("此刻可抓") },
                    modifier = Modifier.heightIn(min = 48.dp),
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
                    modifier = Modifier.heightIn(min = 48.dp),
                )
            }
            item {
                FilterChip(
                    selected = filters.critterLeavingSoonOnly,
                    onClick = { onLeavingSoonChange(!filters.critterLeavingSoonOnly) },
                    label = { Text("下月离开") },
                    modifier = Modifier.heightIn(min = 48.dp),
                )
            }
            item {
                DonationStatusMenuChip(
                    status = filters.critterStatus,
                    onStatusChange = onStatusChange,
                )
            }
        }
    }
}

@Composable
private fun FossilFilterRow(
    status: DonationFilter,
    sort: FossilSort,
    onStatusChange: (DonationFilter) -> Unit,
    onSortChange: (FossilSort) -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        DonationStatusMenuChip(
            status = status,
            onStatusChange = onStatusChange,
        )
        Spacer(Modifier.weight(1f))
        EnumMenuChip(
            label = sort.label,
            selected = sort != FossilSort.Number,
            options = FossilSort.entries,
            current = sort,
            optionLabel = { it.label },
            contentDescription = "选择排序方式",
            onSelect = onSortChange,
        )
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
    EnumMenuChip(
        label = chipLabel,
        selected = status != DonationFilter.All,
        options = DonationFilter.entries,
        current = status,
        optionLabel = { it.label },
        contentDescription = "选择捐赠状态",
        onSelect = onStatusChange,
    )
}

@Composable
private fun <T> EnumMenuChip(
    label: String,
    selected: Boolean,
    options: List<T>,
    current: T,
    optionLabel: (T) -> String,
    contentDescription: String,
    onSelect: (T) -> Unit,
) {
    var expanded by rememberSaveable { mutableStateOf(false) }
    Box {
        FilterChip(
            selected = selected,
            onClick = { expanded = true },
            label = {
                Text(
                    text = label,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            },
            trailingIcon = {
                Icon(
                    imageVector = AcnhIcons.ExpandMore,
                    contentDescription = contentDescription,
                    modifier = Modifier.size(18.dp),
                )
            },
            modifier = Modifier.heightIn(min = 48.dp),
        )
        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
        ) {
            options.forEach { item ->
                DropdownMenuItem(
                    text = { Text(optionLabel(item)) },
                    onClick = {
                        onSelect(item)
                        expanded = false
                    },
                    trailingIcon = if (current == item) {
                        {
                            Icon(
                                imageVector = AcnhIcons.Check,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp),
                            )
                        }
                    } else {
                        null
                    },
                )
            }
        }
    }
}

@Composable
private fun ArtworkCard(
    artwork: Artwork,
    isDonated: Boolean,
    onClick: () -> Unit,
    onToggleDonated: () -> Unit,
) {
    OutlinedCard(
        onClick = onClick,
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

            DonatedToggleChip(
                isDonated = isDonated,
                onToggle = onToggleDonated,
            )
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

            DonatedToggleChip(
                isDonated = isDonated,
                onToggle = onToggleDonated,
            )
        }
    }
}

@Composable
private fun FossilCard(
    fossil: Fossil,
    isDonated: Boolean,
    onClick: () -> Unit,
    onToggleDonated: () -> Unit,
) {
    OutlinedCard(
        onClick = onClick,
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

            DonatedToggleChip(
                isDonated = isDonated,
                onToggle = onToggleDonated,
            )
        }
    }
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
        label = { Text(if (isDonated) "已捐" else "捐赠") },
    )
}
