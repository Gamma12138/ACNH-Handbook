package com.devil.acnhandbook.feature.museum

import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.devil.acnhandbook.designsystem.AcnhAssetImage
import com.devil.acnhandbook.designsystem.AcnhEmptyState
import com.devil.acnhandbook.designsystem.AcnhIcons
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
                val badgeCount = when (tab) {
                    MuseumTab.Artworks -> "${state.progress.artworksDonated}/${state.progress.artworksTotal}"
                    MuseumTab.Critters -> "${state.progress.crittersDonated}/${state.progress.crittersTotal}"
                    MuseumTab.Fossils -> "${state.progress.fossilsDonated}/${state.progress.fossilsTotal}"
                }
                SegmentedButton(
                    selected = state.filters.selectedTab == tab,
                    onClick = { onSelectTab(tab) },
                    shape = SegmentedButtonDefaults.itemShape(
                        index = index,
                        count = MuseumTab.entries.size,
                    ),
                    label = {
                        Text(
                            text = "${tab.label} $badgeCount",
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
                        subtitle = "调整搜索关键词或真伪/捐赠筛选条件试试看。",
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
                        subtitle = "当前半球、时段或筛选条件下暂无符合条件的鱼类、昆虫或海洋生物。",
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
                        subtitle = "调整搜索关键词或捐赠状态筛选试试看。",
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

@Composable
private fun ArtworkFilterRow(
    kind: ArtworkKindFilter,
    forgery: ArtworkForgeryFilter,
    status: DonationFilter,
    onKindChange: (ArtworkKindFilter) -> Unit,
    onForgeryChange: (ArtworkForgeryFilter) -> Unit,
    onStatusChange: (DonationFilter) -> Unit,
) {
    LazyRow(
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        items(ArtworkKindFilter.entries) { item ->
            FilterChip(
                selected = kind == item,
                onClick = { onKindChange(item) },
                label = { Text(item.label) },
                modifier = Modifier.heightIn(min = 48.dp),
            )
        }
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
        items(DonationFilter.entries.filter { it != DonationFilter.All }) { item ->
            val selected = status == item
            FilterChip(
                selected = selected,
                onClick = {
                    onStatusChange(if (selected) DonationFilter.All else item)
                },
                label = { Text(item.label) },
                modifier = Modifier.heightIn(min = 48.dp),
            )
        }
    }
}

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
        else -> "时段筛选"
    }

    LazyRow(
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        items(CritterKindFilter.entries) { item ->
            FilterChip(
                selected = filters.critterKind == item,
                onClick = { onKindChange(item) },
                label = { Text(item.label) },
                modifier = Modifier.heightIn(min = 48.dp),
            )
        }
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
        items(DonationFilter.entries.filter { it != DonationFilter.All }) { item ->
            val selected = filters.critterStatus == item
            FilterChip(
                selected = selected,
                onClick = {
                    onStatusChange(if (selected) DonationFilter.All else item)
                },
                label = { Text(item.label) },
                modifier = Modifier.heightIn(min = 48.dp),
            )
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
    LazyRow(
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        items(DonationFilter.entries) { item ->
            FilterChip(
                selected = status == item,
                onClick = { onStatusChange(item) },
                label = { Text(item.label) },
                modifier = Modifier.heightIn(min = 48.dp),
            )
        }
        items(FossilSort.entries) { item ->
            FilterChip(
                selected = sort == item,
                onClick = { onSortChange(item) },
                label = { Text(item.label) },
                modifier = Modifier.heightIn(min = 48.dp),
            )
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
                    SmallTag(text = if (artwork.kind == "painting") "名画" else "雕塑")
                    SmallTag(
                        text = if (artwork.isAlwaysGenuine) "绝无赝品" else "有赝品",
                        tone = if (artwork.isAlwaysGenuine) TagTone.Positive else TagTone.Caution,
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
                    SmallTag(
                        text = if (monthSpec.isNotBlank()) "${currentMonth}月 $monthSpec" else "${currentMonth}月休眠",
                        tone = if (availableNow) TagTone.Positive else TagTone.Neutral,
                    )
                    if (leavingSoon) {
                        SmallTag(text = "下月离开", tone = TagTone.Caution)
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

private enum class TagTone {
    Neutral,
    Positive,
    Caution,
}

@Composable
private fun SmallTag(
    text: String,
    tone: TagTone = TagTone.Neutral,
) {
    val containerColor = when (tone) {
        TagTone.Neutral -> MaterialTheme.colorScheme.surfaceContainerHigh
        TagTone.Positive -> MaterialTheme.colorScheme.primaryContainer
        TagTone.Caution -> MaterialTheme.colorScheme.errorContainer
    }
    val contentColor = when (tone) {
        TagTone.Neutral -> MaterialTheme.colorScheme.onSurfaceVariant
        TagTone.Positive -> MaterialTheme.colorScheme.onPrimaryContainer
        TagTone.Caution -> MaterialTheme.colorScheme.onErrorContainer
    }
    Surface(
        shape = MaterialTheme.shapes.extraSmall,
        color = containerColor,
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            color = contentColor,
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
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
