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
import com.devil.acnhandbook.designsystem.AcnhHeroHeader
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
        if (!adaptive.isLandscape) {
            MuseumProgressHeader(
                selectedTab = state.filters.selectedTab,
                progress = state.progress,
                onSetHemisphere = onSetHemisphere,
            )
        }

        SingleChoiceSegmentedButtonRow(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 6.dp),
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
private fun MuseumProgressHeader(
    selectedTab: MuseumTab,
    progress: MuseumProgressSummary,
    onSetHemisphere: (Hemisphere) -> Unit,
) {
    val tabProgressRatio = when (selectedTab) {
        MuseumTab.Artworks -> if (progress.artworksTotal > 0) progress.artworksDonated.toFloat() / progress.artworksTotal else 0f
        MuseumTab.Critters -> if (progress.crittersTotal > 0) progress.crittersDonated.toFloat() / progress.crittersTotal else 0f
        MuseumTab.Fossils -> if (progress.fossilsTotal > 0) progress.fossilsDonated.toFloat() / progress.fossilsTotal else 0f
    }
    val (eyebrow, title, subtitle, specAsset) = when (selectedTab) {
        MuseumTab.Artworks -> listOf(
            "REDD'S ART CATALOGUE",
            "艺术品收集",
            "比对正品与赝品细节，完善美术馆馆藏",
            "artworks/art-2.webp",
        )
        MuseumTab.Critters -> listOf(
            "ISLAND MUSEUM FIELD GUIDE",
            "生物图鉴",
            "按半球、月份与时段筛选全岛鱼虫与海洋生物",
            "images/critters/fish-2215.webp",
        )
        MuseumTab.Fossils -> listOf(
            "MUSEUM PALEONTOLOGY WING",
            "化石收藏",
            "鉴定岛上的远古化石，补全博物馆恐龙骨架",
            "fossils/fossil-295.webp",
        )
    }
    val progressBadge = when (selectedTab) {
        MuseumTab.Artworks -> "艺术品 ${progress.artworksDonated}/${progress.artworksTotal} · 总馆藏 ${progress.totalDonated}/${progress.totalCount}"
        MuseumTab.Critters -> "生物 ${progress.crittersDonated}/${progress.crittersTotal} · 总馆藏 ${progress.totalDonated}/${progress.totalCount}"
        MuseumTab.Fossils -> "化石 ${progress.fossilsDonated}/${progress.fossilsTotal} · 总馆藏 ${progress.totalDonated}/${progress.totalCount}"
    }

    AcnhHeroHeader(
        eyebrow = eyebrow,
        title = title,
        subtitle = subtitle,
        modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp),
        progressText = progressBadge,
        progressFraction = tabProgressRatio,
        assetPath = specAsset,
        action = {
            Surface(
                onClick = {
                    val next = if (progress.hemisphere == Hemisphere.North) {
                        Hemisphere.South
                    } else {
                        Hemisphere.North
                    }
                    onSetHemisphere(next)
                },
                shape = MaterialTheme.shapes.small,
                color = MaterialTheme.colorScheme.secondaryContainer,
                contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                modifier = Modifier.heightIn(min = 48.dp),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = if (progress.hemisphere == Hemisphere.North) "北半球" else "南半球",
                        style = MaterialTheme.typography.labelLarge,
                    )
                }
            }
        },
    )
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
                        highlighted = !artwork.isAlwaysGenuine,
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
                        highlighted = availableNow,
                    )
                    if (leavingSoon) {
                        SmallTag(text = "下月离开", highlighted = true)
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
private fun SmallTag(
    text: String,
    highlighted: Boolean = false,
) {
    Surface(
        shape = MaterialTheme.shapes.extraSmall,
        color = if (highlighted) {
            MaterialTheme.colorScheme.primaryContainer
        } else {
            MaterialTheme.colorScheme.surfaceContainerHigh
        },
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            color = if (highlighted) {
                MaterialTheme.colorScheme.onPrimaryContainer
            } else {
                MaterialTheme.colorScheme.onSurfaceVariant
            },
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
