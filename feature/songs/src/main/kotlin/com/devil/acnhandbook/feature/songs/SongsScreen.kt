package com.devil.acnhandbook.feature.songs

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.devil.acnhandbook.designsystem.AcnhAssetImage
import com.devil.acnhandbook.designsystem.AcnhEmptyState
import com.devil.acnhandbook.designsystem.AcnhHeroEyebrowPill
import com.devil.acnhandbook.designsystem.AcnhHeroSurface
import com.devil.acnhandbook.designsystem.AcnhIcons
import com.devil.acnhandbook.designsystem.AcnhStatusTag
import com.devil.acnhandbook.designsystem.AcnhTagTone
import com.devil.acnhandbook.designsystem.rememberAcnhAdaptiveLayout
import com.devil.acnhandbook.designsystem.rememberAcnhModalSheetState
import com.devil.acnhandbook.model.Song
import com.devil.acnhandbook.model.Villager

@Composable
internal fun SongsScreen(
    state: SongsUiState.Ready,
    onQueryChange: (String) -> Unit,
    onStatusFilterChange: (SongStatusFilter) -> Unit,
    onSortOrderChange: (SongSortOrder) -> Unit,
    onResetFilters: () -> Unit,
    onToggleOwned: (String) -> Unit,
) {
    val adaptive = rememberAcnhAdaptiveLayout()
    val compactHeight = adaptive.isCompactHeight
    var selectedSongId by remember { mutableStateOf<String?>(null) }

    val selectedSong = remember(selectedSongId, state.allSongs) {
        selectedSongId?.let { id -> state.allSongs.firstOrNull { it.id == id } }
    }

    val openRandomSong: () -> Unit = {
        val pool = state.songs.ifEmpty { state.allSongs }
        if (pool.isNotEmpty()) {
            val missing = pool.filter { it.id !in state.ownedIds }
            val pickFrom = missing.ifEmpty { pool }
            selectedSongId = pickFrom.random().id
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
                SongsStatusSegmentedRow(
                    selected = state.filters.status,
                    onSelect = onStatusFilterChange,
                    modifier = Modifier.weight(1f),
                )
                SongsSearchField(
                    query = state.filters.query,
                    onQueryChange = onQueryChange,
                    modifier = Modifier.weight(1f),
                )
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                SongsSearchField(
                    query = state.filters.query,
                    onQueryChange = onQueryChange,
                    modifier = Modifier.fillMaxWidth(),
                )
                SongsControlsRow(
                    filters = state.filters,
                    onStatusFilterChange = onStatusFilterChange,
                    onSortOrderChange = onSortOrderChange,
                    onOpenRandom = openRandomSong,
                    onReset = onResetFilters,
                )
            }
        }

        LazyVerticalGrid(
            columns = GridCells.Adaptive(minSize = 156.dp),
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                start = 16.dp,
                end = 16.dp,
                top = if (compactHeight) 6.dp else 4.dp,
                bottom = 24.dp,
            ),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            if (compactHeight) {
                item(span = { GridItemSpan(maxLineSpan) }, key = "songs_compact_controls") {
                    SongsControlsRow(
                        filters = state.filters,
                        onStatusFilterChange = onStatusFilterChange,
                        onSortOrderChange = onSortOrderChange,
                        onOpenRandom = openRandomSong,
                        onReset = onResetFilters,
                        includeStatusBar = false,
                    )
                }
            }

            item(span = { GridItemSpan(maxLineSpan) }, key = "songs_hero") {
                SongsHeroHeader(
                    ownedCount = state.ownedCount,
                    totalCount = state.totalCount,
                )
            }

            item(span = { GridItemSpan(maxLineSpan) }, key = "songs_heading") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = when (state.filters.status) {
                            SongStatusFilter.All -> "全部唱片"
                            SongStatusFilter.Owned -> "已拥有唱片"
                            SongStatusFilter.Missing -> "待收集唱片"
                        },
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = "匹配 ${state.songs.size} / ${state.totalCount} 张",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            if (state.songs.isEmpty()) {
                item(span = { GridItemSpan(maxLineSpan) }, key = "songs_empty") {
                    AcnhEmptyState(
                        title = "没有符合条件的唱片",
                        subtitle = "试试清除搜索词或切换全部唱片浏览",
                        icon = AcnhIcons.Songs,
                        actionLabel = if (state.filters.hasAnyFilter) "查看全部唱片" else null,
                        onAction = if (state.filters.hasAnyFilter) onResetFilters else null,
                    )
                }
            } else {
                items(
                    items = state.songs,
                    key = { it.id },
                ) { song ->
                    SongAlbumCard(
                        song = song,
                        owned = song.id in state.ownedIds,
                        fanCount = state.fansBySongId[song.id]?.size ?: 0,
                        onToggleOwned = { onToggleOwned(song.id) },
                        onClick = { selectedSongId = song.id },
                    )
                }
            }
        }
    }

    selectedSong?.let { song ->
        SongVinylDetailSheet(
            song = song,
            owned = song.id in state.ownedIds,
            fans = state.fansBySongId[song.id].orEmpty(),
            onToggleOwned = { onToggleOwned(song.id) },
            onDismiss = { selectedSongId = null },
        )
    }
}

@Composable
private fun SongsHeroHeader(
    ownedCount: Int,
    totalCount: Int,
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
                    text = "K.K. SLIDER AIRCHECKS",
                    palette = palette,
                    showAccentDot = true,
                )
                Text(
                    text = "K.K. 唱片收藏",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = palette.content,
                )
                Text(
                    text = "把广场现场旋律收进黑胶唱片架，点击封面可打开旋转唱盘详情",
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.content.copy(alpha = 0.88f),
                )
                AcnhHeroEyebrowPill(
                    text = "已拥有 $ownedCount / $totalCount",
                    palette = palette,
                )
            }

            AcnhAssetImage(
                assetPath = "songs/kk.webp",
                contentDescription = "K.K.",
                modifier = Modifier.size(92.dp),
            )
        }
    }
}

@Composable
private fun SongsSearchField(
    query: String,
    onQueryChange: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    OutlinedTextField(
        value = query,
        onValueChange = onQueryChange,
        modifier = modifier,
        singleLine = true,
        shape = MaterialTheme.shapes.large,
        leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
        trailingIcon = {
            if (query.isNotEmpty()) {
                IconButton(onClick = { onQueryChange("") }) {
                    Icon(Icons.Filled.Close, contentDescription = "清除搜索")
                }
            }
        },
        placeholder = {
            Text(
                text = "搜索唱片中文名或英文名",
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
private fun SongsStatusSegmentedRow(
    selected: SongStatusFilter,
    onSelect: (SongStatusFilter) -> Unit,
    modifier: Modifier = Modifier,
) {
    SingleChoiceSegmentedButtonRow(modifier = modifier) {
        SongStatusFilter.entries.forEachIndexed { index, status ->
            SegmentedButton(
                selected = selected == status,
                onClick = { onSelect(status) },
                shape = SegmentedButtonDefaults.itemShape(index = index, count = SongStatusFilter.entries.size),
            ) {
                Text(status.label, maxLines = 1)
            }
        }
    }
}

@Composable
private fun SongsControlsRow(
    filters: SongsFilterState,
    onStatusFilterChange: (SongStatusFilter) -> Unit,
    onSortOrderChange: (SongSortOrder) -> Unit,
    onOpenRandom: () -> Unit,
    onReset: () -> Unit,
    includeStatusBar: Boolean = true,
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        if (includeStatusBar) {
            SongsStatusSegmentedRow(
                selected = filters.status,
                onSelect = onStatusFilterChange,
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
            FilterChip(
                selected = false,
                onClick = onOpenRandom,
                leadingIcon = {
                    Icon(AcnhIcons.Shuffle, contentDescription = null, modifier = Modifier.size(16.dp))
                },
                label = { Text("随机金曲") },
            )

            var sortExpanded by remember { mutableStateOf(false) }
            Box {
                FilterChip(
                    selected = filters.sort != SongSortOrder.Default,
                    onClick = { sortExpanded = true },
                    label = { Text(filters.sort.label) },
                    trailingIcon = {
                        Icon(AcnhIcons.ExpandMore, contentDescription = null, modifier = Modifier.size(16.dp))
                    },
                )
                DropdownMenu(
                    expanded = sortExpanded,
                    onDismissRequest = { sortExpanded = false },
                ) {
                    SongSortOrder.entries.forEach { order ->
                        DropdownMenuItem(
                            text = { Text(order.label) },
                            onClick = {
                                sortExpanded = false
                                onSortOrderChange(order)
                            },
                        )
                    }
                }
            }

            AnimatedVisibility(visible = filters.hasAnyFilter) {
                FilterChip(
                    selected = false,
                    onClick = onReset,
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
private fun SongAlbumCard(
    song: Song,
    owned: Boolean,
    fanCount: Int,
    onToggleOwned: () -> Unit,
    onClick: () -> Unit,
) {
    val haptic = LocalHapticFeedback.current
    val checkScale by animateFloatAsState(
        targetValue = if (owned) 1f else 0f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium,
        ),
        label = "song_owned_badge",
    )
    val toggleBg by animateColorAsState(
        targetValue = if (owned) {
            MaterialTheme.colorScheme.primaryContainer
        } else {
            MaterialTheme.colorScheme.surfaceContainerHigh
        },
        label = "song_toggle_bg",
    )
    val toggleFg by animateColorAsState(
        targetValue = if (owned) {
            MaterialTheme.colorScheme.onPrimaryContainer
        } else {
            MaterialTheme.colorScheme.onSurfaceVariant
        },
        label = "song_toggle_fg",
    )

    ElevatedCard(
        onClick = onClick,
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.elevatedCardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        ),
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1f)
                    .clip(MaterialTheme.shapes.small),
            ) {
                AcnhAssetImage(
                    assetPath = song.icon,
                    contentDescription = "${song.name}专辑封面",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop,
                )

                song.duration?.let { dur ->
                    Surface(
                        shape = MaterialTheme.shapes.extraSmall,
                        color = Color.Black.copy(alpha = 0.65f),
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(6.dp),
                    ) {
                        Text(
                            text = dur,
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                        )
                    }
                }

                if (checkScale > 0.05f) {
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(6.dp)
                            .size(24.dp)
                            .graphicsLayer {
                                scaleX = checkScale
                                scaleY = checkScale
                            },
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = AcnhIcons.Check,
                                contentDescription = "已拥有",
                                tint = MaterialTheme.colorScheme.onPrimary,
                                modifier = Modifier.size(15.dp),
                            )
                        }
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = song.name,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = listOfNotNull(
                        song.nameEn,
                        if (fanCount > 0) "${fanCount}位岛民喜欢" else null,
                    ).joinToString(" · "),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            Surface(
                onClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onToggleOwned()
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(36.dp),
                shape = MaterialTheme.shapes.small,
                color = toggleBg,
            ) {
                Row(
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        imageVector = if (owned) AcnhIcons.Check else AcnhIcons.Songs,
                        contentDescription = null,
                        tint = toggleFg,
                        modifier = Modifier.size(15.dp),
                    )
                    Spacer(Modifier.width(5.dp))
                    Text(
                        text = if (owned) "已拥有" else "未拥有",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = if (owned) FontWeight.SemiBold else FontWeight.Medium,
                        color = toggleFg,
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
private fun SongVinylDetailSheet(
    song: Song,
    owned: Boolean,
    fans: List<Villager>,
    onToggleOwned: () -> Unit,
    onDismiss: () -> Unit,
) {
    val sheetState = rememberAcnhModalSheetState()
    val haptic = LocalHapticFeedback.current
    var spinning by remember(song.id) { mutableStateOf(true) }
    var turntableAngle by remember(song.id) { mutableFloatStateOf(0f) }

    LaunchedEffect(spinning, song.id) {
        if (!spinning) return@LaunchedEffect
        var lastNanos = 0L
        while (true) {
            withFrameNanos { frameNanos ->
                if (lastNanos != 0L) {
                    val deltaSec = (frameNanos - lastNanos) / 1_000_000_000f
                    turntableAngle = (turntableAngle + deltaSec * 45f) % 360f
                }
                lastNanos = frameNanos
            }
        }
    }

    val tonearmAngle by animateFloatAsState(
        targetValue = if (spinning) 0f else -22f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMediumLow,
        ),
        label = "tonearm_angle",
    )

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            // Turntable showcase box with spinning vinyl record + animated tonearm
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.large,
                color = MaterialTheme.colorScheme.surfaceContainerLow,
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 20.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    val tonearmColor = MaterialTheme.colorScheme.outline
                    val primaryColor = MaterialTheme.colorScheme.primary

                    Box(
                        modifier = Modifier.size(196.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        // Spinning vinyl disc
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .graphicsLayer { rotationZ = turntableAngle },
                            contentAlignment = Alignment.Center,
                        ) {
                            Canvas(modifier = Modifier.fillMaxSize()) {
                                val radius = size.minDimension / 2f
                                drawCircle(
                                    color = Color(0xFF1A1E1B),
                                    radius = radius,
                                )
                                drawArc(
                                    color = Color.White.copy(alpha = 0.08f),
                                    startAngle = -55f,
                                    sweepAngle = 42f,
                                    useCenter = true,
                                )
                                drawArc(
                                    color = Color.White.copy(alpha = 0.08f),
                                    startAngle = 125f,
                                    sweepAngle = 42f,
                                    useCenter = true,
                                )
                                listOf(0.91f, 0.82f, 0.73f, 0.64f).forEach { factor ->
                                    drawCircle(
                                        color = Color.White.copy(alpha = 0.14f),
                                        radius = radius * factor,
                                        style = Stroke(width = 1.25.dp.toPx()),
                                    )
                                }
                            }
                            AcnhAssetImage(
                                assetPath = song.icon,
                                contentDescription = song.name,
                                modifier = Modifier
                                    .size(96.dp)
                                    .clip(CircleShape),
                                contentScale = ContentScale.Crop,
                            )
                            Box(
                                modifier = Modifier
                                    .size(14.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.surface),
                            )
                        }

                        // Pivoting tonearm overlay on top-right
                        Canvas(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .size(68.dp)
                                .graphicsLayer {
                                    rotationZ = tonearmAngle
                                },
                        ) {
                            val pivot = Offset(size.width * 0.78f, size.height * 0.2f)
                            drawCircle(
                                color = tonearmColor,
                                radius = 7.dp.toPx(),
                                center = pivot,
                            )
                            val tip = Offset(size.width * 0.16f, size.height * 0.86f)
                            drawLine(
                                color = tonearmColor,
                                start = pivot,
                                end = tip,
                                strokeWidth = 3.5.dp.toPx(),
                                cap = StrokeCap.Round,
                            )
                            drawCircle(
                                color = primaryColor,
                                radius = 4.dp.toPx(),
                                center = tip,
                            )
                        }
                    }
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                if (spinning) {
                    EqualizerPulseBars(color = MaterialTheme.colorScheme.primary)
                }
                Text(
                    text = song.name,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                )
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                song.nameEn?.let { AcnhStatusTag(text = it, tone = AcnhTagTone.Accent, large = true) }
                song.duration?.let { AcnhStatusTag(text = "时长 $it", large = true) }
                AcnhStatusTag(
                    text = if (owned) "已收录唱片架" else "尚未拥有",
                    tone = if (owned) AcnhTagTone.Positive else AcnhTagTone.Neutral,
                    large = true,
                )
            }

            if (fans.isNotEmpty()) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.medium,
                    color = MaterialTheme.colorScheme.surfaceContainer,
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Text(
                            text = "最喜欢这首歌的岛民 (${fans.size} 位)",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.SemiBold,
                        )
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            fans.forEach { villager ->
                                Surface(
                                    shape = MaterialTheme.shapes.small,
                                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        AcnhAssetImage(
                                            assetPath = villager.icon,
                                            contentDescription = villager.name,
                                            modifier = Modifier.size(22.dp),
                                        )
                                        Text(villager.name, style = MaterialTheme.typography.labelMedium)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                OutlinedButton(
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        spinning = !spinning
                    },
                    modifier = Modifier.weight(1f).heightIn(min = 48.dp),
                ) {
                    Icon(
                        imageVector = if (spinning) AcnhIcons.Pause else AcnhIcons.PlayArrow,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(if (spinning) "暂停唱盘" else "旋转唱盘")
                }

                Button(
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        onToggleOwned()
                    },
                    modifier = Modifier.weight(1f).heightIn(min = 48.dp),
                ) {
                    Icon(
                        imageVector = if (owned) AcnhIcons.Check else AcnhIcons.Songs,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(if (owned) "已拥有" else "标为已拥有")
                }
            }
        }
    }
}

@Composable
private fun EqualizerPulseBars(color: Color) {
    val transition = rememberInfiniteTransition(label = "eq_pulse")
    val bar1 by transition.animateFloat(
        initialValue = 0.35f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(420, easing = LinearEasing), RepeatMode.Reverse),
        label = "bar1",
    )
    val bar2 by transition.animateFloat(
        initialValue = 0.9f,
        targetValue = 0.3f,
        animationSpec = infiniteRepeatable(tween(340, easing = LinearEasing), RepeatMode.Reverse),
        label = "bar2",
    )
    val bar3 by transition.animateFloat(
        initialValue = 0.45f,
        targetValue = 0.95f,
        animationSpec = infiniteRepeatable(tween(500, easing = LinearEasing), RepeatMode.Reverse),
        label = "bar3",
    )

    Row(
        modifier = Modifier.height(16.dp),
        horizontalArrangement = Arrangement.spacedBy(2.dp),
        verticalAlignment = Alignment.Bottom,
    ) {
        listOf(bar1, bar2, bar3).forEach { fraction ->
            Box(
                modifier = Modifier
                    .width(3.dp)
                    .height(16.dp * fraction)
                    .background(color, CircleShape),
            )
        }
    }
}
