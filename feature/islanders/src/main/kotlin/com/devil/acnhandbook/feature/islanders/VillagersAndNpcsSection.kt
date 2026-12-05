package com.devil.acnhandbook.feature.islanders

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.SecondaryTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.devil.acnhandbook.designsystem.AcnhAssetImage
import com.devil.acnhandbook.designsystem.AcnhEmptyState
import com.devil.acnhandbook.designsystem.AcnhHeroEyebrowPill
import com.devil.acnhandbook.designsystem.AcnhHeroPalette
import com.devil.acnhandbook.designsystem.AcnhHeroSurface
import com.devil.acnhandbook.designsystem.AcnhIcons
import com.devil.acnhandbook.designsystem.AcnhStatusTag
import com.devil.acnhandbook.designsystem.AcnhTagTone
import com.devil.acnhandbook.domain.islanders.ArchiveNpcScope
import com.devil.acnhandbook.domain.islanders.NpcFilterState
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
    onMetFilterChange: (ProgressFilter) -> Unit,
    onPhotoFilterChange: (ProgressFilter) -> Unit,
    onOpenFilterSheet: () -> Unit,
    onResetFilters: () -> Unit,
    onToggleMet: (String) -> Unit,
    onTogglePhoto: (String) -> Unit,
    onOpenVillagerDetail: (Villager) -> Unit,
) {
    val filters = state.options.villagerFilters
    val heroSpotlights = remember(state.allVillagers) {
        listOf("Stitches", "Sherb", "Raymond").mapNotNull { en ->
            state.allVillagers.firstOrNull { it.nameEn == en }
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        if (showPinnedControls) {
            VillagerFilterControls(
                filters = filters,
                onQueryChange = onQueryChange,
                onMetFilterChange = onMetFilterChange,
                onPhotoFilterChange = onPhotoFilterChange,
                onOpenFilterSheet = onOpenFilterSheet,
                onResetFilters = onResetFilters,
                showSearch = true,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp),
            )
        }

        LazyVerticalGrid(
            columns = GridCells.Adaptive(minSize = 300.dp),
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                start = 16.dp,
                end = 16.dp,
                top = if (compactHeight) 6.dp else 8.dp,
                bottom = 24.dp,
            ),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            if (!showPinnedControls) {
                item(span = { GridItemSpan(maxLineSpan) }, key = "villagers_inline_controls") {
                    VillagerFilterControls(
                        filters = filters,
                        onQueryChange = onQueryChange,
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
                    spotlights = heroSpotlights,
                    onSpotlightClick = onOpenVillagerDetail,
                )
            }

            item(span = { GridItemSpan(maxLineSpan) }, key = "villagers_count") {
                ResultCountHeader(
                    title = "岛民名单",
                    summary = "匹配 ${state.villagers.size} / ${state.progress.villagersTotal} 位",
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
                ) { villager ->
                    VillagerGridCard(
                        villager = villager,
                        met = villager.id in state.metVillagers,
                        hasPhoto = villager.id in state.photoVillagers,
                        onToggleMet = { onToggleMet(villager.id) },
                        onTogglePhoto = { onTogglePhoto(villager.id) },
                        onClick = { onOpenVillagerDetail(villager) },
                    )
                }
            }
        }
    }
}

@Composable
private fun VillagersHeroHeader(
    progress: IslandersProgressSummary,
    spotlights: List<Villager>,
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
                        text = "相遇 ${progress.villagersMet} / ${progress.villagersTotal}",
                        palette = palette,
                    )
                    AcnhHeroEyebrowPill(
                        text = "照片 ${progress.villagersPhotos} / ${progress.villagersTotal}",
                        palette = palette,
                    )
                }
            }

            if (spotlights.isNotEmpty()) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    val tilts = listOf(-5f, 1.5f, 5f)
                    spotlights.forEachIndexed { index, villager ->
                        HeroPolaroidBadge(
                            assetPath = villager.icon,
                            label = villager.name,
                            tiltDegrees = tilts.getOrElse(index) { 0f },
                            palette = palette,
                            onClick = { onSpotlightClick(villager) },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun HeroPolaroidBadge(
    assetPath: String,
    label: String,
    tiltDegrees: Float,
    palette: AcnhHeroPalette,
    onClick: () -> Unit,
) {
    Surface(
        modifier = Modifier
            .graphicsLayer { rotationZ = tiltDegrees }
            .clip(MaterialTheme.shapes.small)
            .clickable(onClick = onClick),
        shape = MaterialTheme.shapes.small,
        color = palette.container.copy(alpha = 0.85f),
        border = BorderStroke(1.dp, palette.content.copy(alpha = 0.35f)),
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 4.dp, vertical = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            AcnhAssetImage(
                assetPath = assetPath,
                contentDescription = label,
                modifier = Modifier.size(32.dp),
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = palette.content,
                maxLines = 1,
            )
        }
    }
}

@Composable
private fun VillagerFilterControls(
    filters: VillagerFilterState,
    onQueryChange: (String) -> Unit,
    onMetFilterChange: (ProgressFilter) -> Unit,
    onPhotoFilterChange: (ProgressFilter) -> Unit,
    onOpenFilterSheet: () -> Unit,
    onResetFilters: () -> Unit,
    showSearch: Boolean,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        if (showSearch) {
            IslandersSearchField(
                query = filters.query,
                placeholder = "搜索岛民名称、口头禅、种族或性格",
                onQueryChange = onQueryChange,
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
            FilterChip(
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
                FilterChip(
                    selected = false,
                    onClick = onResetFilters,
                    leadingIcon = {
                        Icon(Icons.Filled.Close, contentDescription = null, modifier = Modifier.size(16.dp))
                    },
                    label = { Text("重置") },
                )
            }
        }
    }
}

@Composable
private fun VillagerGridCard(
    villager: Villager,
    met: Boolean,
    hasPhoto: Boolean,
    onToggleMet: () -> Unit,
    onTogglePhoto: () -> Unit,
    onClick: () -> Unit,
) {
    val badgeScale by animateFloatAsState(
        targetValue = if (met) 1f else 0f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium,
        ),
        label = "villager_met_badge",
    )

    ElevatedCard(
        onClick = onClick,
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.elevatedCardColors(
            containerColor = if (met) {
                MaterialTheme.colorScheme.surfaceContainerLow
            } else {
                MaterialTheme.colorScheme.surfaceContainerLowest
            },
        ),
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
                    if (badgeScale > 0.05f) {
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .size(22.dp)
                                .graphicsLayer {
                                    scaleX = badgeScale
                                    scaleY = badgeScale
                                },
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
            }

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
    onOpenNpcDetail: (Npc) -> Unit,
) {
    val isArchive = state.options.npcMode == NpcDirectoryMode.Archive
    val filters = if (isArchive) state.options.archiveNpcFilters else state.options.activeNpcFilters

    Column(modifier = Modifier.fillMaxSize()) {
        if (showPinnedControls) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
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

        LazyVerticalGrid(
            columns = GridCells.Adaptive(minSize = 300.dp),
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                start = 16.dp,
                end = 16.dp,
                top = if (compactHeight) 6.dp else 8.dp,
                bottom = 24.dp,
            ),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            if (!showPinnedControls) {
                item(span = { GridItemSpan(maxLineSpan) }, key = "npc_inline_controls") {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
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
                NpcHeroHeader(isArchive = isArchive, progress = state.progress)
            }

            if (!isArchive) {
                item(span = { GridItemSpan(maxLineSpan) }, key = "npc_active_count") {
                    ResultCountHeader(
                        title = "岛上熟悉的面孔",
                        summary = "匹配 ${state.activeNpcs.size} / ${state.progress.activeNpcsTotal} 位",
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
                    items(items = state.activeNpcs, key = { it.id }) { npc ->
                        NpcGridCard(
                            npc = npc,
                            access = state.npcAccess[npc.id],
                            met = npc.id in state.metActiveNpcs,
                            hasPhoto = npc.id in state.photoActiveNpcs,
                            onToggleMet = { onToggleMet(IslandersGroup.Npcs, npc.id) },
                            onTogglePhoto = { onTogglePhoto(IslandersGroup.Npcs, npc.id) },
                            onClick = { onOpenNpcDetail(npc) },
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
                            ResultCountHeader(
                                title = "仍能短暂重逢",
                                summary = "通过 amiibo 可在本作打卡 (${cameo.size} 位)",
                            )
                        }
                        items(items = cameo, key = { it.id }) { npc ->
                            NpcGridCard(
                                npc = npc,
                                access = null,
                                met = npc.id in state.metArchiveNpcs,
                                hasPhoto = npc.id in state.photoArchiveNpcs,
                                onToggleMet = { onToggleMet(IslandersGroup.Archive, npc.id) },
                                onTogglePhoto = { onTogglePhoto(IslandersGroup.Archive, npc.id) },
                                onClick = { onOpenNpcDetail(npc) },
                            )
                        }
                    }
                    if (absent.isNotEmpty()) {
                        item(span = { GridItemSpan(maxLineSpan) }, key = "archive_absent_head") {
                            ResultCountHeader(
                                title = "只留在旧时光",
                                summary = "未在《集合啦！动物森友会》登场 (${absent.size} 位)",
                            )
                        }
                        items(items = absent, key = { it.id }) { npc ->
                            NpcGridCard(
                                npc = npc,
                                access = null,
                                met = false,
                                hasPhoto = false,
                                onToggleMet = {},
                                onTogglePhoto = {},
                                onClick = { onOpenNpcDetail(npc) },
                            )
                        }
                    }
                }
            }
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
    SecondaryTabRow(
        selectedTabIndex = selected.ordinal,
        containerColor = MaterialTheme.colorScheme.surface,
    ) {
        Tab(
            selected = selected == NpcDirectoryMode.Active,
            onClick = { onSelect(NpcDirectoryMode.Active) },
            text = { Text("固定 NPC ($activeCount)", maxLines = 1) },
        )
        Tab(
            selected = selected == NpcDirectoryMode.Archive,
            onClick = { onSelect(NpcDirectoryMode.Archive) },
            text = { Text("历代档案 ($archiveCount)", maxLines = 1) },
        )
    }
}

@Composable
private fun NpcHeroHeader(
    isArchive: Boolean,
    progress: IslandersProgressSummary,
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
                    text = if (isArchive) "LEGACY ARCHIVE" else "ISLAND SERVICE DIRECTORY",
                    palette = palette,
                    showAccentDot = true,
                )
                Text(
                    text = if (isArchive) "历代缺席 NPC 档案" else "固定 NPC 图鉴",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = palette.content,
                )
                Text(
                    text = if (isArchive) {
                        "回望 N64 到 3DS 时期的店铺主人与活动主持"
                    } else {
                        "整理服务处、商店、活动与度假区里的熟悉面孔"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.content.copy(alpha = 0.88f),
                )
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    if (isArchive) {
                        AcnhHeroEyebrowPill(
                            text = "重逢 ${progress.archiveCameoMet} / ${progress.archiveCameoTotal}",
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
                            text = "照片 ${progress.activeNpcsPhotos} / ${progress.activeNpcsTotal}",
                            palette = palette,
                        )
                    }
                }
            }

            AcnhAssetImage(
                assetPath = if (isArchive) "npcs/blk-icon.webp" else "npcs/sza-icon.webp",
                contentDescription = null,
                modifier = Modifier.size(76.dp),
            )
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
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        if (showSearch) {
            IslandersSearchField(
                query = filters.query,
                placeholder = if (isArchive) "搜索角色名、主机、作品或职责" else "搜索 NPC 名称、职责或地点",
                onQueryChange = onQueryChange,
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
                DropdownFilterChip(
                    label = filters.category ?: "全部职责",
                    selected = filters.category != null,
                    options = listOf<Pair<String?, String>>(null to "全部职责") + categories.map { it to it },
                    onSelect = onCategoryChange,
                )
            }

            if (isArchive) {
                DropdownFilterChip(
                    label = filters.archiveScope.label,
                    selected = filters.archiveScope != ArchiveNpcScope.All,
                    options = ArchiveNpcScope.entries.map { it to it.label },
                    onSelect = onArchiveScopeChange,
                )
                if (platforms.isNotEmpty()) {
                    DropdownFilterChip(
                        label = filters.platform ?: "全部主机",
                        selected = filters.platform != null,
                        options = listOf<Pair<String?, String>>(null to "全部主机") + platforms.map { it to it },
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
                FilterChip(
                    selected = false,
                    onClick = onResetFilters,
                    leadingIcon = {
                        Icon(Icons.Filled.Close, contentDescription = null, modifier = Modifier.size(16.dp))
                    },
                    label = { Text("重置") },
                )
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
    onToggleMet: () -> Unit,
    onTogglePhoto: () -> Unit,
    onClick: () -> Unit,
) {
    val canTrack = npc.isActive || npc.archiveStatus == Npc.ARCHIVE_CAMEO
    val badgeScale by animateFloatAsState(
        targetValue = if (met) 1f else 0f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium,
        ),
        label = "npc_met_badge",
    )

    ElevatedCard(
        onClick = onClick,
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.elevatedCardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        ),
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
                    if (badgeScale > 0.05f) {
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .size(22.dp)
                                .graphicsLayer {
                                    scaleX = badgeScale
                                    scaleY = badgeScale
                                },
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
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.Bottom,
                    ) {
                        Text(
                            text = npc.name,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        npc.nameEn?.takeIf { it != npc.name }?.let { en ->
                            Text(
                                text = en,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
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
            }

            if (npc.isArchive && npc.functionalHistory.isNotEmpty()) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    npc.functionalHistory.take(3).forEach { entry ->
                        AcnhStatusTag(text = "${entry.platform} · ${entry.game}")
                    }
                }
            }

            if (canTrack) {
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
                    ProgressTogglePill(
                        checked = hasPhoto,
                        label = if (hasPhoto) "已有照片" else "照片",
                        icon = if (hasPhoto) AcnhIcons.Check else AcnhIcons.PhotoCamera,
                        onClick = onTogglePhoto,
                        modifier = Modifier.weight(1f),
                    )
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
internal fun IslandersSearchField(
    query: String,
    placeholder: String,
    onQueryChange: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    OutlinedTextField(
        value = query,
        onValueChange = onQueryChange,
        modifier = modifier.fillMaxWidth(),
        singleLine = true,
        shape = MaterialTheme.shapes.large,
        leadingIcon = {
            Icon(Icons.Filled.Search, contentDescription = null)
        },
        trailingIcon = {
            if (query.isNotEmpty()) {
                IconButton(onClick = { onQueryChange("") }) {
                    Icon(Icons.Filled.Close, contentDescription = "清除搜索")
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
        colors = OutlinedTextFieldDefaults.colors(
            focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
            unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
        ),
    )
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
    DropdownFilterChip(
        label = label,
        selected = selected != ProgressFilter.All,
        options = listOf(
            ProgressFilter.All to "全部${prefix}",
            ProgressFilter.Collected to collectedLabel,
            ProgressFilter.Missing to missingLabel,
        ),
        onSelect = onSelect,
    )
}

@Composable
private fun <T> DropdownFilterChip(
    label: String,
    selected: Boolean,
    options: List<Pair<T, String>>,
    onSelect: (T) -> Unit,
) {
    var expanded by remember { mutableStateOf(false) }
    Box {
        FilterChip(
            selected = selected,
            onClick = { expanded = true },
            label = { Text(label, maxLines = 1) },
            trailingIcon = {
                Icon(AcnhIcons.ExpandMore, contentDescription = null, modifier = Modifier.size(16.dp))
            },
        )
        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
        ) {
            options.forEach { (value, text) ->
                DropdownMenuItem(
                    text = { Text(text) },
                    onClick = {
                        expanded = false
                        onSelect(value)
                    },
                )
            }
        }
    }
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
    val scale by animateFloatAsState(
        targetValue = if (checked) 1f else 0.98f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium,
        ),
        label = "pill_scale",
    )
    val bgColor by animateColorAsState(
        targetValue = if (checked) {
            MaterialTheme.colorScheme.primaryContainer
        } else {
            MaterialTheme.colorScheme.surfaceContainerHigh
        },
        label = "pill_bg",
    )
    val contentColor by animateColorAsState(
        targetValue = if (checked) {
            MaterialTheme.colorScheme.onPrimaryContainer
        } else {
            MaterialTheme.colorScheme.onSurfaceVariant
        },
        label = "pill_fg",
    )

    Surface(
        onClick = {
            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            onClick()
        },
        modifier = modifier
            .height(38.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            },
        shape = MaterialTheme.shapes.small,
        color = bgColor,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp),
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
}

@Composable
private fun ResultCountHeader(title: String, summary: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
        )
        Text(
            text = summary,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}
