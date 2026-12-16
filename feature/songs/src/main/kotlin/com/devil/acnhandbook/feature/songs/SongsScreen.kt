package com.devil.acnhandbook.feature.songs

import android.animation.ValueAnimator
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SliderState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.devil.acnhandbook.designsystem.AcnhAssetImage
import com.devil.acnhandbook.designsystem.AcnhBatchAction
import com.devil.acnhandbook.designsystem.AcnhBatchSelectionBar
import com.devil.acnhandbook.designsystem.AcnhButton
import com.devil.acnhandbook.designsystem.AcnhCheckbox
import com.devil.acnhandbook.designsystem.AcnhCollectionCountHeader
import com.devil.acnhandbook.designsystem.AcnhCompactSlider
import com.devil.acnhandbook.designsystem.AcnhDropdownFilterChip
import com.devil.acnhandbook.designsystem.AcnhEmptyState
import com.devil.acnhandbook.designsystem.AcnhFilterChip
import com.devil.acnhandbook.designsystem.AcnhHeroEyebrowPill
import com.devil.acnhandbook.designsystem.AcnhHeroSurface
import com.devil.acnhandbook.designsystem.AcnhIcons
import com.devil.acnhandbook.designsystem.AcnhModalBottomSheet
import com.devil.acnhandbook.designsystem.AcnhOutlinedButton
import com.devil.acnhandbook.designsystem.AcnhResetFiltersChip
import com.devil.acnhandbook.designsystem.AcnhSearchField
import com.devil.acnhandbook.designsystem.AcnhSegmentedTabs
import com.devil.acnhandbook.designsystem.AcnhSelectableCard
import com.devil.acnhandbook.designsystem.AcnhSelectableCardDefaults
import com.devil.acnhandbook.designsystem.AcnhStatusTag
import com.devil.acnhandbook.designsystem.AcnhStringSetSaver
import com.devil.acnhandbook.designsystem.AcnhTagTone
import com.devil.acnhandbook.designsystem.AcnhTestTags
import com.devil.acnhandbook.designsystem.acnhCardBorder
import com.devil.acnhandbook.designsystem.acnhVerticalScroll
import com.devil.acnhandbook.designsystem.rememberAcnhAdaptiveLayout
import com.devil.acnhandbook.designsystem.rememberBatchBarLayout
import com.devil.acnhandbook.model.Song
import com.devil.acnhandbook.model.SongMood
import com.devil.acnhandbook.model.SongSpectrum
import com.devil.acnhandbook.model.SongSpectrumCodec
import com.devil.acnhandbook.model.Villager
import java.util.Locale
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlinx.coroutines.flow.distinctUntilChanged

@Composable
internal fun SongsScreen(
    state: SongsUiState.Ready,
    spectrumState: SongSpectrumUiState,
    onQueryChange: (String) -> Unit,
    onStatusFilterChange: (SongStatusFilter) -> Unit,
    onMoodFilterChange: (SongMood?) -> Unit,
    onSortOrderChange: (SongSortOrder) -> Unit,
    onInspectSong: (String?) -> Unit,
    onResetFilters: () -> Unit,
    onToggleOwned: (String) -> Unit,
    onBatchSetOwned: (Set<String>, Boolean) -> Unit,
    pendingSongQuery: String? = null,
    onConsumePendingSongQuery: () -> Unit = {},
    onNavigateToVillager: (String) -> Unit = {},
) {
    val adaptive = rememberAcnhAdaptiveLayout()
    val compactHeight = adaptive.isCompactHeight
    var selectedSongId by rememberSaveable { mutableStateOf<String?>(null) }
    val batchBar = rememberBatchBarLayout()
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

    val visibleSongIds = remember(state.songs) { state.songs.map { it.id } }
    LaunchedEffect(visibleSongIds, batchMode) {
        if (batchMode && selectedBatchIds.isNotEmpty()) {
            val visibleSet = visibleSongIds.toSet()
            val pruned = selectedBatchIds.filterTo(LinkedHashSet()) { it in visibleSet }
            if (pruned.size != selectedBatchIds.size) {
                selectedBatchIds = pruned
            }
        }
    }

    LaunchedEffect(selectedSongId) {
        onInspectSong(selectedSongId)
    }
    LaunchedEffect(pendingSongQuery, state.allSongs) {
        val targetQuery = pendingSongQuery?.trim()
        if (!targetQuery.isNullOrEmpty()) {
            batchMode = false
            selectedBatchIds = emptySet()
            val normalized = targetQuery.lowercase(Locale.ROOT)
            val matched = state.allSongs.firstOrNull { song ->
                song.name.equals(targetQuery, ignoreCase = true) ||
                    song.nameEn?.equals(targetQuery, ignoreCase = true) == true ||
                    song.id.equals(targetQuery, ignoreCase = true)
            } ?: state.allSongs.firstOrNull { song ->
                song.name.lowercase(Locale.ROOT).contains(normalized) ||
                    song.nameEn?.lowercase(Locale.ROOT)?.contains(normalized) == true
            }
            if (matched != null) {
                selectedSongId = matched.id
            } else {
                onQueryChange(targetQuery)
            }
            onConsumePendingSongQuery()
        }
    }

    val selectedSong = remember(selectedSongId, state.allSongs) {
        selectedSongId?.let { id -> state.allSongs.firstOrNull { it.id == id } }
    }

    val openRandomSong: () -> Unit = {
        val pool = state.songs.ifEmpty { state.allSongs }
        if (pool.isNotEmpty()) {
            batchMode = false
            selectedBatchIds = emptySet()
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
                    compact = true,
                    modifier = Modifier.weight(1f),
                )
                AcnhSearchField(
                    query = state.filters.query,
                    placeholder = stringResource(R.string.songs_search_placeholder),
                    onQueryChange = onQueryChange,
                    modifier = Modifier.weight(1f),
                )
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                AcnhSearchField(
                    query = state.filters.query,
                    placeholder = stringResource(R.string.songs_search_placeholder),
                    onQueryChange = onQueryChange,
                    modifier = Modifier.fillMaxWidth(),
                )
                AcnhSegmentedTabs(
                    options = SongStatusFilter.entries.map { stringResource(it.labelRes) },
                    selectedIndex = state.filters.status.ordinal,
                    onSelect = { index ->
                        SongStatusFilter.entries.getOrNull(index)?.let(onStatusFilterChange)
                    },
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
        ) {
            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 156.dp),
                modifier = Modifier
                    .fillMaxSize()
                    .testTag(AcnhTestTags.SONGS_GRID)
                    .acnhVerticalScroll(),
                contentPadding = PaddingValues(
                    start = 16.dp,
                    end = 16.dp,
                    top = if (compactHeight) 6.dp else 4.dp,
                    bottom = batchBar.bottomPadding(batchMode, 24.dp),
                ),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                item(span = { GridItemSpan(maxLineSpan) }, key = "songs_secondary_controls") {
                    SongsControlsRow(
                        filters = state.filters,
                        moodCounts = state.moodCounts,
                        onStatusFilterChange = onStatusFilterChange,
                        onMoodFilterChange = onMoodFilterChange,
                        onSortOrderChange = onSortOrderChange,
                        onOpenRandom = openRandomSong,
                        onReset = onResetFilters,
                        includeStatusBar = false,
                    )
                }

                if (!compactHeight) {
                    item(span = { GridItemSpan(maxLineSpan) }, key = "songs_hero") {
                        SongsHeroHeader(
                            ownedCount = state.ownedCount,
                            totalCount = state.totalCount,
                        )
                    }
                }

                item(span = { GridItemSpan(maxLineSpan) }, key = "songs_heading") {
                    val statusHeading = stringResource(
                        when (state.filters.status) {
                            SongStatusFilter.All -> R.string.songs_heading_all
                            SongStatusFilter.Owned -> R.string.songs_heading_owned
                            SongStatusFilter.Missing -> R.string.songs_heading_missing
                        },
                    )
                    val moodLabel = state.filters.mood?.let { stringResource(it.labelRes()) }
                    AcnhCollectionCountHeader(
                        title = if (moodLabel != null) "$statusHeading · $moodLabel" else statusHeading,
                        countSummary = stringResource(R.string.songs_count_summary, state.songs.size, state.totalCount),
                        batchActive = batchMode,
                        onEnterBatchMode = if (state.songs.isNotEmpty()) {
                            { batchMode = true }
                        } else {
                            null
                        },
                    )
                }

                if (state.songs.isEmpty()) {
                    item(span = { GridItemSpan(maxLineSpan) }, key = "songs_empty") {
                        AcnhEmptyState(
                            title = stringResource(R.string.songs_empty_title),
                            subtitle = stringResource(R.string.songs_empty_subtitle),
                            icon = AcnhIcons.Songs,
                            actionLabel = if (state.filters.hasAnyFilter) stringResource(R.string.songs_empty_action) else null,
                            onAction = if (state.filters.hasAnyFilter) onResetFilters else null,
                        )
                    }
                } else {
                    items(
                        items = state.songs,
                        key = { it.id },
                        contentType = { "song_card" },
                    ) { song ->
                        SongAlbumCard(
                            song = song,
                            owned = song.id in state.ownedIds,
                            fanCount = state.fansBySongId[song.id]?.size ?: 0,
                            batchMode = batchMode,
                            selected = song.id in selectedBatchIds,
                            onToggleOwned = {
                                if (batchMode) toggleBatchId(song.id) else onToggleOwned(song.id)
                            },
                            onClick = {
                                if (batchMode) toggleBatchId(song.id) else selectedSongId = song.id
                            },
                            onLongClick = {
                                if (!batchMode) enterBatchWithItem(song.id)
                            },
                        )
                    }
                }
            }

            val allVisibleSelected = visibleSongIds.isNotEmpty() && visibleSongIds.all { it in selectedBatchIds }
            AcnhBatchSelectionBar(
                visible = batchMode,
                selectedCount = selectedBatchIds.size,
                totalVisibleCount = visibleSongIds.size,
                allVisibleSelected = allVisibleSelected,
                onToggleSelectAllVisible = {
                    selectedBatchIds = if (allVisibleSelected) {
                        selectedBatchIds - visibleSongIds.toSet()
                    } else {
                        selectedBatchIds + visibleSongIds
                    }
                },
                onClearSelection = { selectedBatchIds = emptySet() },
                onExitBatchMode = {
                    batchMode = false
                    selectedBatchIds = emptySet()
                },
                actions = listOf(
                    AcnhBatchAction(
                        label = stringResource(R.string.songs_batch_mark_owned),
                        emphasized = true,
                        onClick = {
                            onBatchSetOwned(selectedBatchIds, true)
                            selectedBatchIds = emptySet()
                            batchMode = false
                        },
                    ),
                    AcnhBatchAction(
                        label = stringResource(R.string.songs_batch_unmark_owned),
                        onClick = {
                            onBatchSetOwned(selectedBatchIds, false)
                            selectedBatchIds = emptySet()
                            batchMode = false
                        },
                    ),
                ),
                modifier = Modifier.align(Alignment.BottomCenter).then(batchBar.modifier),
            )
        }
    }

    selectedSong?.let { song ->
        val scopedSpectrumState = when (spectrumState) {
            is SongSpectrumUiState.Ready -> if (spectrumState.spectrum.songId == song.id) spectrumState else SongSpectrumUiState.Loading
            SongSpectrumUiState.Idle -> SongSpectrumUiState.Loading
            SongSpectrumUiState.Loading, SongSpectrumUiState.Unavailable -> spectrumState
        }
        SongVinylDetailSheet(
            song = song,
            spectrumState = scopedSpectrumState,
            owned = song.id in state.ownedIds,
            fans = state.fansBySongId[song.id].orEmpty(),
            onToggleOwned = { onToggleOwned(song.id) },
            onOpenVillager = onNavigateToVillager,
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
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            AcnhHeroEyebrowPill(
                text = stringResource(R.string.songs_hero_eyebrow),
                palette = palette,
                showAccentDot = true,
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Text(
                        text = stringResource(R.string.songs_hero_title),
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = palette.content,
                    )
                    Text(
                        text = stringResource(R.string.songs_hero_subtitle),
                        style = MaterialTheme.typography.bodySmall,
                        color = palette.content.copy(alpha = 0.88f),
                    )
                    AcnhHeroEyebrowPill(
                        text = stringResource(R.string.songs_hero_owned, ownedCount, totalCount),
                        palette = palette,
                    )
                }

                AcnhAssetImage(
                    assetPath = "songs/kk.webp",
                    contentDescription = stringResource(R.string.songs_hero_kk_cd),
                    modifier = Modifier.size(96.dp),
                )
            }
        }
    }
}

@Composable
private fun SongsStatusSegmentedRow(
    selected: SongStatusFilter,
    onSelect: (SongStatusFilter) -> Unit,
    modifier: Modifier = Modifier,
    compact: Boolean = false,
) {
    AcnhSegmentedTabs(
        options = SongStatusFilter.entries.map { stringResource(it.labelRes) },
        selectedIndex = SongStatusFilter.entries.indexOf(selected).coerceAtLeast(0),
        onSelect = { index ->
            SongStatusFilter.entries.getOrNull(index)?.let(onSelect)
        },
        compact = compact,
        modifier = modifier,
    )
}

@Composable
private fun SongsControlsRow(
    filters: SongsFilterState,
    moodCounts: Map<SongMood, Int>,
    onStatusFilterChange: (SongStatusFilter) -> Unit,
    onMoodFilterChange: (SongMood?) -> Unit,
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
            AcnhFilterChip(
                selected = false,
                onClick = onOpenRandom,
                leadingIcon = {
                    Icon(AcnhIcons.Shuffle, contentDescription = null, modifier = Modifier.size(16.dp))
                },
                label = { Text(stringResource(R.string.songs_random_pick)) },
                role = Role.Button,
            )

            MoodFilterDropdownChip(
                selectedMood = filters.mood,
                moodCounts = moodCounts,
                onSelectMood = onMoodFilterChange,
            )

            AcnhDropdownFilterChip(
                label = stringResource(filters.sort.labelRes),
                selected = filters.sort != SongSortOrder.Default,
                options = SongSortOrder.entries.map { it to stringResource(it.labelRes) },
                current = filters.sort,
                onSelect = onSortOrderChange,
            )

            AnimatedVisibility(visible = filters.hasAnyFilter) {
                AcnhResetFiltersChip(onClick = onReset)
            }
        }
    }
}

@Composable
private fun MoodFilterDropdownChip(
    selectedMood: SongMood?,
    moodCounts: Map<SongMood, Int>,
    onSelectMood: (SongMood?) -> Unit,
) {
    val allMoodCountLabel = stringResource(R.string.songs_mood_all_count, moodCounts.values.sum())
    val moodLabels = SongMood.entries.associateWith { stringResource(it.labelRes()) }
    val options = remember(moodCounts, allMoodCountLabel, moodLabels) {
        buildList<Pair<SongMood?, String>> {
            add(null to allMoodCountLabel)
            SongMood.entries.filter { it.isSaturdayMood }.forEach { mood ->
                add(mood to "${moodLabels[mood]} (${moodCounts[mood] ?: 0})")
            }
            SongMood.entries.filterNot { it.isSaturdayMood }.forEach { mood ->
                add(mood to "${moodLabels[mood]} (${moodCounts[mood] ?: 0})")
            }
        }
    }

    AcnhDropdownFilterChip(
        label = selectedMood?.let { moodLabels[it] } ?: stringResource(R.string.songs_mood_all),
        selected = selectedMood != null,
        options = options,
        current = selectedMood,
        onSelect = onSelectMood,
    )
}

@Composable
private fun SongAlbumCard(
    song: Song,
    owned: Boolean,
    fanCount: Int,
    batchMode: Boolean,
    selected: Boolean,
    onToggleOwned: () -> Unit,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
) {
    val haptic = LocalHapticFeedback.current
    val isBatchSelected = batchMode && selected
    val toggleBg = when {
        batchMode && selected -> MaterialTheme.colorScheme.primaryContainer
        batchMode -> MaterialTheme.colorScheme.surfaceContainerHigh
        owned -> MaterialTheme.colorScheme.primaryContainer
        else -> MaterialTheme.colorScheme.surfaceContainerHigh
    }
    val toggleFg = when {
        batchMode && selected -> MaterialTheme.colorScheme.onPrimaryContainer
        batchMode -> MaterialTheme.colorScheme.onSurfaceVariant
        owned -> MaterialTheme.colorScheme.onPrimaryContainer
        else -> MaterialTheme.colorScheme.onSurfaceVariant
    }

    AcnhSelectableCard(
        selected = isBatchSelected,
        onClick = onClick,
        onLongClick = onLongClick,
        shape = MaterialTheme.shapes.medium,
        border = AcnhSelectableCardDefaults.border(isBatchSelected),
        containerColor = if (isBatchSelected) {
            AcnhSelectableCardDefaults.containerColor(true)
        } else {
            MaterialTheme.colorScheme.surfaceContainerLow
        },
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
                    contentDescription = stringResource(R.string.songs_cover_cd, song.name),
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

                if (owned) {
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(6.dp)
                            .size(24.dp),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = AcnhIcons.Check,
                                contentDescription = stringResource(R.string.songs_card_owned),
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
                val showEn = song.nameEn?.takeIf { !it.equals(song.name, ignoreCase = true) }
                Text(
                    text = listOfNotNull(
                        showEn,
                        if (fanCount > 0) stringResource(R.string.songs_fan_count, fanCount) else null,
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
                    .heightIn(min = 40.dp),
                shape = MaterialTheme.shapes.small,
                color = toggleBg,
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    if (batchMode) {
                        if (selected) {
                            Icon(
                                imageVector = AcnhIcons.Check,
                                contentDescription = null,
                                tint = toggleFg,
                                modifier = Modifier.size(16.dp),
                            )
                            Spacer(Modifier.width(5.dp))
                        }
                    } else {
                        Icon(
                            imageVector = if (owned) AcnhIcons.Check else AcnhIcons.Songs,
                            contentDescription = null,
                            tint = toggleFg,
                            modifier = Modifier.size(15.dp),
                        )
                        Spacer(Modifier.width(5.dp))
                    }
                    Text(
                        text = stringResource(
                            when {
                                batchMode && selected -> R.string.songs_card_selected
                                batchMode -> R.string.songs_card_tap_select
                                owned -> R.string.songs_card_owned
                                else -> R.string.songs_card_missing
                            },
                        ),
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = if (owned || selected) FontWeight.SemiBold else FontWeight.Medium,
                        color = toggleFg,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SongVinylDetailSheet(
    song: Song,
    spectrumState: SongSpectrumUiState,
    owned: Boolean,
    fans: List<Villager>,
    onToggleOwned: () -> Unit,
    onOpenVillager: (String) -> Unit = {},
    onDismiss: () -> Unit,
) {
    val haptic = LocalHapticFeedback.current
    val animatorsEnabled = remember { ValueAnimator.areAnimatorsEnabled() }
    val spectrum = (spectrumState as? SongSpectrumUiState.Ready)?.spectrum
    var spinning by rememberSaveable(song.id) { mutableStateOf(animatorsEnabled) }
    var turntableAngle by rememberSaveable(song.id) { mutableFloatStateOf(0f) }
    var playbackMs by rememberSaveable(song.id) { mutableFloatStateOf(0f) }
    var isScrubbing by remember(song.id) { mutableStateOf(false) }
    var spectrumTick by remember(song.id) { mutableLongStateOf(0L) }

    val rawBands = remember(song.id) { FloatArray(SongSpectrumCodec.DEFAULT_BANDS) }
    val renderedBands = remember(song.id) { FloatArray(SongSpectrumCodec.DEFAULT_BANDS) }
    val miniBars = remember(song.id) { FloatArray(MINI_SPECTRUM_BAR_COUNT) }

    val angularVelocityState = animateFloatAsState(
        targetValue = if (spinning && animatorsEnabled) 45f else 0f,
        animationSpec = tween(durationMillis = 480),
        label = "turntable_velocity",
    )

    val latestSpectrum by rememberUpdatedState(spectrum)
    val latestSpinning by rememberUpdatedState(spinning)
    val latestScrubbing by rememberUpdatedState(isScrubbing)

    LaunchedEffect(song.id, spectrum, spinning, isScrubbing, animatorsEnabled) {
        if (!animatorsEnabled) {
            val spec = latestSpectrum
            val active = latestSpinning || latestScrubbing
            if (spec != null && active) {
                spec.sampleInterpolated(playbackMs, rawBands)
                rawBands.copyInto(renderedBands)
            } else {
                renderedBands.fill(IDLE_BAR_ENERGY)
            }
            SongSpectrum.aggregateBands(renderedBands, MINI_SPECTRUM_BAR_COUNT, miniBars)
            spectrumTick += 1L
            return@LaunchedEffect
        }

        var lastNanos = 0L
        while (true) {
            var keepRunning = true
            withFrameNanos { frameNanos ->
                val rawDelta = if (lastNanos == 0L) 0f else (frameNanos - lastNanos) / 1_000_000_000f
                val deltaSec = rawDelta.coerceIn(0f, 0.05f)
                lastNanos = frameNanos

                val angVel = angularVelocityState.value
                if (angVel > 0.05f) {
                    turntableAngle = (turntableAngle + deltaSec * angVel) % 360f
                }

                val spec = latestSpectrum
                if (spec != null) {
                    val totalDurationMs = spec.durationMs.coerceAtLeast(1).toFloat()
                    if (latestSpinning && !latestScrubbing) {
                        playbackMs = (playbackMs + deltaSec * 1000f) % totalDurationMs
                    }
                    spec.sampleInterpolated(playbackMs, rawBands)
                } else {
                    rawBands.fill(IDLE_BAR_ENERGY)
                }

                val active = latestSpinning || latestScrubbing
                val attack = 1f - exp(-deltaSec * 28f)
                val decay = 1f - exp(-deltaSec * 12f)
                var allSettled = true
                for (i in renderedBands.indices) {
                    val target = if (spec != null && active) rawBands[i] else IDLE_BAR_ENERGY
                    val coeff = if (target >= renderedBands[i]) attack else decay
                    val nextValue = renderedBands[i] + (target - renderedBands[i]) * coeff
                    renderedBands[i] = nextValue
                    if (kotlin.math.abs(nextValue - IDLE_BAR_ENERGY) > 0.002f) {
                        allSettled = false
                    }
                }
                SongSpectrum.aggregateBands(renderedBands, MINI_SPECTRUM_BAR_COUNT, miniBars)
                spectrumTick += 1L

                // Stop ticking at VSYNC once paused and both turntable velocity and bands settle.
                if (!active && angVel <= 0.05f && allSettled) {
                    renderedBands.fill(IDLE_BAR_ENERGY)
                    SongSpectrum.aggregateBands(renderedBands, MINI_SPECTRUM_BAR_COUNT, miniBars)
                    spectrumTick += 1L
                    keepRunning = false
                }
            }
            if (!keepRunning) break
        }
    }

    val tonearmAngleState = animateFloatAsState(
        targetValue = if (spinning) 0f else -22f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMediumLow,
        ),
        label = "tonearm_angle",
    )

    val songMood = remember(song.mood) { song.resolvedMood() }
    val elapsedSeconds by remember(song.id) {
        derivedStateOf { (playbackMs / 1000f).toInt() }
    }

    AcnhModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            VinylTurntableStage(
                song = song,
                spinning = spinning,
                angleProvider = { turntableAngle },
                tonearmAngleProvider = { tonearmAngleState.value },
                onToggleSpin = {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    spinning = !spinning
                },
            )

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                RealMiniSpectrumBars(
                    bars = miniBars,
                    tickProvider = { spectrumTick },
                    active = spinning || isScrubbing,
                    color = MaterialTheme.colorScheme.primary,
                )
                Text(
                    text = song.name,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                )
            }

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                song.nameEn?.takeIf { !it.equals(song.name, ignoreCase = true) }?.let {
                    AcnhStatusTag(text = it, tone = AcnhTagTone.Neutral, large = true)
                }
                song.duration?.let {
                    AcnhStatusTag(text = stringResource(R.string.songs_detail_duration, it), tone = AcnhTagTone.Neutral, large = true)
                }
                songMood?.let { mood ->
                    val tone = when {
                        mood.isSaturdayMood -> AcnhTagTone.Accent
                        mood == SongMood.HiddenRequest -> AcnhTagTone.Caution
                        else -> AcnhTagTone.Positive
                    }
                    AcnhStatusTag(text = stringResource(mood.detailTagRes()), tone = tone, large = true)
                }
                AcnhStatusTag(
                    text = stringResource(if (owned) R.string.songs_detail_shelved else R.string.songs_detail_not_owned),
                    tone = if (owned) AcnhTagTone.Positive else AcnhTagTone.Neutral,
                    large = true,
                )
            }

            SongSpectrumVisualizerCard(
                spectrumState = spectrumState,
                renderedBands = renderedBands,
                tickProvider = { spectrumTick },
                elapsedSecondsProvider = { elapsedSeconds },
                playbackMsProvider = { playbackMs },
                isScrubbing = isScrubbing,
                spinning = spinning,
                waveActive = spinning && animatorsEnabled && !isScrubbing,
                onScrub = { newMs ->
                    isScrubbing = true
                    playbackMs = newMs
                },
                onScrubFinished = { isScrubbing = false },
            )

            songMood?.let { mood ->
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.medium,
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Text(
                            text = stringResource(
                                if (mood.isSaturdayMood) R.string.songs_detail_mood_title else R.string.songs_detail_obtain_title,
                            ),
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.SemiBold,
                        )
                        Text(
                            text = stringResource(mood.promptHintRes()),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }

            if (fans.isNotEmpty()) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.medium,
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Text(
                            text = stringResource(R.string.songs_detail_fans_title, fans.size),
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.SemiBold,
                        )
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            fans.forEach { villager ->
                                Surface(
                                    onClick = { onOpenVillager(villager.id) },
                                    shape = MaterialTheme.shapes.small,
                                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                                    border = acnhCardBorder(MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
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
                AcnhOutlinedButton(
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        spinning = !spinning
                    },
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag(AcnhTestTags.SONG_VINYL_TOGGLE),
                ) {
                    Icon(
                        imageVector = if (spinning) AcnhIcons.Pause else AcnhIcons.PlayArrow,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(stringResource(if (spinning) R.string.songs_vinyl_pause else R.string.songs_vinyl_spin))
                }

                if (owned) {
                    AcnhOutlinedButton(
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            onToggleOwned()
                        },
                        modifier = Modifier.weight(1f).heightIn(min = 48.dp),
                    ) {
                        Icon(
                            imageVector = AcnhIcons.Check,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(stringResource(R.string.songs_card_owned))
                    }
                } else {
                    AcnhButton(
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            onToggleOwned()
                        },
                        modifier = Modifier.weight(1f).heightIn(min = 48.dp),
                    ) {
                        Icon(
                            imageVector = AcnhIcons.Songs,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(stringResource(R.string.songs_detail_mark_owned))
                    }
                }
            }
        }
    }
}

@Composable
private fun VinylTurntableStage(
    song: Song,
    spinning: Boolean,
    angleProvider: () -> Float,
    tonearmAngleProvider: () -> Float,
    onToggleSpin: () -> Unit,
) {
    val surfaceColor = MaterialTheme.colorScheme.surface
    val platterRimColor = MaterialTheme.colorScheme.outlineVariant
    val tonearmColor = MaterialTheme.colorScheme.outline
    val primaryColor = MaterialTheme.colorScheme.primary
    val interactionSource = remember { MutableInteractionSource() }

    val vinylDiscBrush = remember {
        Brush.radialGradient(
            colorStops = arrayOf(
                0.0f to Color(0xFF1D221E),
                0.52f to Color(0xFF141815),
                0.78f to Color(0xFF1A1F1B),
                0.96f to Color(0xFF111512),
                1.0f to Color(0xFF2B312C),
            ),
        )
    }

    val specularBowtieBrush = remember {
        Brush.sweepGradient(
            colorStops = arrayOf(
                0.000f to Color.Transparent,
                0.045f to Color(0xFFA7DCC7).copy(alpha = 0.06f),
                0.125f to Color.White.copy(alpha = 0.22f),
                0.200f to Color(0xFFFFE6B8).copy(alpha = 0.06f),
                0.270f to Color.Transparent,
                0.500f to Color.Transparent,
                0.545f to Color(0xFFA7DCC7).copy(alpha = 0.08f),
                0.625f to Color.White.copy(alpha = 0.30f),
                0.705f to Color(0xFFFFE6B8).copy(alpha = 0.07f),
                0.780f to Color.Transparent,
                1.000f to Color.Transparent,
            ),
        )
    }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(
                    interactionSource = interactionSource,
                    indication = null,
                    onClickLabel = stringResource(if (spinning) R.string.songs_vinyl_pause else R.string.songs_vinyl_spin),
                    onClick = onToggleSpin,
                )
                .padding(vertical = 14.dp),
            contentAlignment = Alignment.Center,
        ) {
            Box(
                modifier = Modifier.size(192.dp),
                contentAlignment = Alignment.Center,
            ) {
                // Stationary platter shadow + metallic turntable rim
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val discRadius = 88.dp.toPx()
                    val centerOffset = Offset(center.x + 2.dp.toPx(), center.y + 5.dp.toPx())
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                Color.Black.copy(alpha = 0.32f),
                                Color.Black.copy(alpha = 0.14f),
                                Color.Transparent,
                            ),
                            center = centerOffset,
                            radius = discRadius + 10.dp.toPx(),
                        ),
                        radius = discRadius + 10.dp.toPx(),
                        center = centerOffset,
                    )
                    drawCircle(
                        color = platterRimColor.copy(alpha = 0.45f),
                        radius = discRadius + 3.dp.toPx(),
                        style = Stroke(width = 2.dp.toPx()),
                    )
                }

                // Rotating vinyl record + cover label + micro-grooves
                Box(
                    modifier = Modifier
                        .size(176.dp)
                        .graphicsLayer { rotationZ = angleProvider() },
                    contentAlignment = Alignment.Center,
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        drawVinylDiscAndGrooves(vinylDiscBrush)
                    }
                    Surface(
                        shape = CircleShape,
                        color = Color(0xFFF3EFE2),
                        border = BorderStroke(1.5.dp, Color(0xFFD8D0BA)),
                        modifier = Modifier.size(86.dp),
                    ) {
                        AcnhAssetImage(
                            assetPath = song.icon,
                            contentDescription = song.name,
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(2.dp)
                                .clip(CircleShape),
                            contentScale = ContentScale.Crop,
                        )
                    }
                    // Center spindle hole + metallic collar
                    Canvas(modifier = Modifier.size(16.dp)) {
                        drawCircle(
                            color = Color(0xFF2B2F2B),
                            radius = size.minDimension / 2f,
                        )
                        drawCircle(
                            color = surfaceColor,
                            radius = size.minDimension / 2f - 2.dp.toPx(),
                        )
                        drawCircle(
                            color = Color(0xFFC5C9C2),
                            radius = 2.5.dp.toPx(),
                        )
                    }
                }

                // Stationary world-space specular bowtie + real-time groove shimmer overlay
                Canvas(modifier = Modifier.size(176.dp)) {
                    drawRealtimeVinylLighting(
                        angleDegrees = angleProvider(),
                        spinning = spinning,
                        specularBowtieBrush = specularBowtieBrush,
                    )
                }

                // Pivoting metallic tonearm with realistic pivot origin and cast shadow
                Canvas(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .size(70.dp)
                        .graphicsLayer {
                            transformOrigin = TransformOrigin(0.76f, 0.22f)
                            rotationZ = tonearmAngleProvider()
                        },
                ) {
                    drawTonearmAssembly(
                        tonearmColor = tonearmColor,
                        stylusAccent = primaryColor,
                    )
                }
            }
        }
    }
}

private fun DrawScope.drawVinylDiscAndGrooves(vinylDiscBrush: Brush) {
    val radius = size.minDimension / 2f
    drawCircle(
        brush = vinylDiscBrush,
        radius = radius,
    )
    // Outer beaded lip & inner run-out groove border
    drawCircle(
        color = Color.White.copy(alpha = 0.14f),
        radius = radius - 1.dp.toPx(),
        style = Stroke(width = 1.dp.toPx()),
    )
    drawCircle(
        color = Color.Black.copy(alpha = 0.5f),
        radius = radius * 0.535f,
        style = Stroke(width = 2.dp.toPx()),
    )
    // Multi-band concentric vinyl micro-grooves
    val grooveRadii = listOf(
        0.95f, 0.92f, 0.89f, 0.86f,
        0.82f, 0.79f, 0.76f, 0.73f,
        0.69f, 0.66f, 0.63f, 0.59f,
    )
    grooveRadii.forEachIndexed { index, factor ->
        val alpha = if (index % 3 == 0) 0.11f else 0.055f
        drawCircle(
            color = Color.White.copy(alpha = alpha),
            radius = radius * factor,
            style = Stroke(width = 0.9.dp.toPx()),
        )
    }
    // Subtle asymmetric radial groove catch-mark so spin stays tangible under lighting
    drawArc(
        color = Color.White.copy(alpha = 0.07f),
        startAngle = 15f,
        sweepAngle = 24f,
        useCenter = false,
        topLeft = Offset(radius * 0.16f, radius * 0.16f),
        size = Size(radius * 1.68f, radius * 1.68f),
        style = Stroke(width = 2.5.dp.toPx(), cap = StrokeCap.Round),
    )
}

private fun DrawScope.drawRealtimeVinylLighting(
    angleDegrees: Float,
    spinning: Boolean,
    specularBowtieBrush: Brush,
) {
    val radius = size.minDimension / 2f
    val rad = Math.toRadians(angleDegrees.toDouble())
    val lightWobble = (sin(rad * 2.0) * 5.5 + sin(rad) * 2.5).toFloat()
    val shimmerFactor = if (spinning) 0.86f + 0.14f * cos(rad * 3.0).toFloat() else 0.72f

    // Primary anisotropic studio-light bowtie across the vinyl annulus
    val trackMidRadius = radius * 0.745f
    val trackStrokeWidth = radius * 0.48f
    rotate(degrees = lightWobble, pivot = center) {
        drawCircle(
            brush = specularBowtieBrush,
            radius = trackMidRadius,
            style = Stroke(width = trackStrokeWidth),
        )
    }

    // Glistening groove highlight arcs shimmering within the fixed light cones
    val shimmerRadii = listOf(0.89f, 0.79f, 0.67f)
    shimmerRadii.forEachIndexed { index, factor ->
        val arcRadius = radius * factor
        val phaseShift = if (index % 2 == 0) lightWobble * 1.4f else -lightWobble * 1.1f
        val topLeft = Offset(center.x - arcRadius, center.y - arcRadius)
        val arcSize = Size(arcRadius * 2f, arcRadius * 2f)
        val alpha = (0.14f - index * 0.025f) * shimmerFactor
        drawArc(
            color = Color.White.copy(alpha = alpha),
            startAngle = -148f + phaseShift,
            sweepAngle = 32f,
            useCenter = false,
            topLeft = topLeft,
            size = arcSize,
            style = Stroke(width = 1.25.dp.toPx(), cap = StrokeCap.Round),
        )
        drawArc(
            color = Color.White.copy(alpha = alpha * 0.72f),
            startAngle = 32f + phaseShift,
            sweepAngle = 28f,
            useCenter = false,
            topLeft = topLeft,
            size = arcSize,
            style = Stroke(width = 1.1.dp.toPx(), cap = StrokeCap.Round),
        )
    }

    // Soft glass-like diagonal gloss sheen passing over the rotating cover label
    val labelRadius = radius * 0.485f
    drawCircle(
        brush = Brush.linearGradient(
            colors = listOf(
                Color.White.copy(alpha = 0.16f),
                Color.White.copy(alpha = 0.03f),
                Color.Transparent,
                Color.White.copy(alpha = 0.05f),
            ),
            start = Offset(center.x - labelRadius, center.y - labelRadius),
            end = Offset(center.x + labelRadius, center.y + labelRadius),
        ),
        radius = labelRadius,
    )

    // Fixed upper-left bevel edge catchlight on the outer vinyl lip
    val lipRadius = radius - 1.5.dp.toPx()
    drawArc(
        color = Color.White.copy(alpha = 0.28f),
        startAngle = -155f,
        sweepAngle = 52f,
        useCenter = false,
        topLeft = Offset(center.x - lipRadius, center.y - lipRadius),
        size = Size(lipRadius * 2f, lipRadius * 2f),
        style = Stroke(width = 1.5.dp.toPx(), cap = StrokeCap.Round),
    )
}

private fun DrawScope.drawTonearmAssembly(
    tonearmColor: Color,
    stylusAccent: Color,
) {
    val pivot = Offset(size.width * 0.76f, size.height * 0.22f)
    val counterweight = Offset(size.width * 0.90f, size.height * 0.10f)
    val tip = Offset(size.width * 0.16f, size.height * 0.85f)
    val shadowOffset = Offset(3.dp.toPx(), 4.dp.toPx())

    // Soft cast shadow on vinyl surface
    drawLine(
        color = Color.Black.copy(alpha = 0.28f),
        start = pivot + shadowOffset,
        end = tip + shadowOffset,
        strokeWidth = 4.5.dp.toPx(),
        cap = StrokeCap.Round,
    )
    // Rear counterweight + gimbal housing
    drawLine(
        color = tonearmColor,
        start = pivot,
        end = counterweight,
        strokeWidth = 6.dp.toPx(),
        cap = StrokeCap.Round,
    )
    drawCircle(
        color = tonearmColor,
        radius = 8.dp.toPx(),
        center = pivot,
    )
    drawCircle(
        color = Color.White.copy(alpha = 0.35f),
        radius = 3.dp.toPx(),
        center = Offset(pivot.x - 1.5.dp.toPx(), pivot.y - 1.5.dp.toPx()),
    )
    // Tonearm wand
    drawLine(
        color = tonearmColor,
        start = pivot,
        end = tip,
        strokeWidth = 3.5.dp.toPx(),
        cap = StrokeCap.Round,
    )
    // Metallic highlight along arm edge
    drawLine(
        color = Color.White.copy(alpha = 0.38f),
        start = Offset(pivot.x - 0.8.dp.toPx(), pivot.y - 0.8.dp.toPx()),
        end = Offset(tip.x - 0.8.dp.toPx(), tip.y - 0.8.dp.toPx()),
        strokeWidth = 1.dp.toPx(),
        cap = StrokeCap.Round,
    )
    // Headshell cartridge + stylus point
    drawCircle(
        color = Color(0xFF232824),
        radius = 5.dp.toPx(),
        center = tip,
    )
    drawCircle(
        color = stylusAccent,
        radius = 3.dp.toPx(),
        center = tip,
    )
}

private const val MINI_SPECTRUM_BAR_COUNT = 5
private const val IDLE_BAR_ENERGY = 0.05f

@Composable
private fun RealMiniSpectrumBars(
    bars: FloatArray,
    tickProvider: () -> Long,
    active: Boolean,
    color: Color,
) {
    Canvas(
        modifier = Modifier
            .width(22.dp)
            .height(16.dp),
    ) {
        tickProvider()
        val count = bars.size.coerceAtLeast(1)
        val gapPx = 2.dp.toPx()
        val barWidth = (size.width - gapPx * (count - 1)) / count
        val corner = CornerRadius(barWidth / 2f, barWidth / 2f)
        val tint = if (active) color else color.copy(alpha = 0.45f)

        for (index in 0 until count) {
            val energy = bars[index].coerceIn(IDLE_BAR_ENERGY, 1f)
            val barHeight = (size.height * (0.16f + energy * 0.84f)).coerceIn(3.dp.toPx(), size.height)
            drawRoundRect(
                color = tint,
                topLeft = Offset(index * (barWidth + gapPx), size.height - barHeight),
                size = Size(barWidth, barHeight),
                cornerRadius = corner,
            )
        }
    }
}

@Composable
private fun SongSpectrumVisualizerCard(
    spectrumState: SongSpectrumUiState,
    renderedBands: FloatArray,
    tickProvider: () -> Long,
    elapsedSecondsProvider: () -> Int,
    playbackMsProvider: () -> Float,
    isScrubbing: Boolean,
    spinning: Boolean,
    waveActive: Boolean,
    onScrub: (Float) -> Unit,
    onScrubFinished: () -> Unit,
) {
    val spectrum = (spectrumState as? SongSpectrumUiState.Ready)?.spectrum
    val barPrimary = MaterialTheme.colorScheme.primary
    val barSecondary = MaterialTheme.colorScheme.secondary
    val trackGuideColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.28f)
    val idleBarColor = MaterialTheme.colorScheme.surfaceContainerHighest
    val totalMs = spectrum?.durationMs?.coerceAtLeast(1) ?: 1
    val totalSeconds = (totalMs / 1000f).roundToInt()

    val isVisualActive = spinning || isScrubbing

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(
                        R.string.songs_spectrum_title,
                        spectrum?.bands ?: SongSpectrumCodec.DEFAULT_BANDS,
                    ),
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold,
                )
                Text(
                    text = stringResource(
                        when (spectrumState) {
                            SongSpectrumUiState.Idle, SongSpectrumUiState.Loading -> R.string.songs_spectrum_loading
                            SongSpectrumUiState.Unavailable -> R.string.songs_spectrum_unavailable
                            is SongSpectrumUiState.Ready -> when {
                                isScrubbing -> R.string.songs_spectrum_scrubbing
                                spinning -> R.string.songs_spectrum_simulating
                                else -> R.string.songs_spectrum_paused
                            }
                        },
                    ),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(64.dp),
            ) {
                tickProvider()
                val bandCount = renderedBands.size
                val guideYs = listOf(0.25f, 0.5f, 0.75f)
                guideYs.forEach { factor ->
                    val y = size.height * factor
                    drawLine(
                        color = trackGuideColor,
                        start = Offset(0f, y),
                        end = Offset(size.width, y),
                        strokeWidth = 0.75.dp.toPx(),
                    )
                }

                val slotWidth = size.width / bandCount
                val barWidth = (slotWidth * 0.68f).coerceAtLeast(2.dp.toPx())
                val sideInset = (slotWidth - barWidth) / 2f
                val radius = CornerRadius(barWidth / 2f, barWidth / 2f)

                for (i in 0 until bandCount) {
                    val x = i * slotWidth + sideInset
                    val energy = renderedBands[i].coerceIn(0f, 1f)
                    val barHeight = (size.height * energy).coerceAtLeast(3.dp.toPx())
                    val topY = size.height - barHeight

                    drawRoundRect(
                        color = idleBarColor,
                        topLeft = Offset(x, size.height - 3.dp.toPx()),
                        size = Size(barWidth, 3.dp.toPx()),
                        cornerRadius = radius,
                    )

                    val fraction = i / (bandCount - 1).coerceAtLeast(1).toFloat()
                    val columnColor = Color(
                        red = barPrimary.red + (barSecondary.red - barPrimary.red) * fraction * 0.45f,
                        green = barPrimary.green + (barSecondary.green - barPrimary.green) * fraction * 0.45f,
                        blue = barPrimary.blue + (barSecondary.blue - barPrimary.blue) * fraction * 0.45f,
                        alpha = if (isVisualActive) 0.38f + 0.62f * energy else 0.35f,
                    )

                    drawRoundRect(
                        color = columnColor,
                        topLeft = Offset(x, topY),
                        size = Size(barWidth, barHeight),
                        cornerRadius = radius,
                    )

                    if (energy > 0.25f) {
                        val capHeight = 2.dp.toPx().coerceAtMost(barHeight)
                        drawRoundRect(
                            color = barPrimary.copy(alpha = if (isVisualActive) 0.95f else 0.45f),
                            topLeft = Offset(x, topY),
                            size = Size(barWidth, capHeight),
                            cornerRadius = radius,
                        )
                    }
                }
            }

            if (spectrum != null) {
                SpectrumTimelineRow(
                    elapsedSecondsProvider = elapsedSecondsProvider,
                    totalSeconds = totalSeconds,
                    totalMs = totalMs,
                    playbackMsProvider = playbackMsProvider,
                    isScrubbing = isScrubbing,
                    waveActive = waveActive,
                    onScrub = onScrub,
                    onScrubFinished = onScrubFinished,
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SpectrumTimelineRow(
    elapsedSecondsProvider: () -> Int,
    totalSeconds: Int,
    totalMs: Int,
    playbackMsProvider: () -> Float,
    isScrubbing: Boolean,
    waveActive: Boolean,
    onScrub: (Float) -> Unit,
    onScrubFinished: () -> Unit,
) {
    val sliderState = remember(totalMs) {
        SliderState(
            value = playbackMsProvider().coerceIn(0f, totalMs.toFloat()),
            trackRange = 0f..totalMs.toFloat(),
        )
    }
    LaunchedEffect(sliderState, isScrubbing, totalMs) {
        snapshotFlow {
            val clamped = playbackMsProvider().coerceIn(0f, totalMs.toFloat())
            // Quantize to 100ms steps so slider recomposition stays <= 10 Hz during playback.
            ((clamped / 100f).toInt() * 100f).coerceIn(0f, totalMs.toFloat())
        }
            .distinctUntilChanged()
            .collect { currentMs ->
                if (!isScrubbing) {
                    sliderState.value = currentMs
                }
            }
    }

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = formatSpectrumTime(elapsedSecondsProvider()),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        AcnhCompactSlider(
            state = sliderState,
            onValueChange = { newValue ->
                sliderState.value = newValue
                onScrub(newValue)
            },
            onValueChangeFinished = onScrubFinished,
            modifier = Modifier.weight(1f),
            trackHeight = 4.dp,
            thumbSize = 12.dp,
            wavy = true,
            waveActive = waveActive,
        )
        Text(
            text = formatSpectrumTime(totalSeconds),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

private fun formatSpectrumTime(seconds: Int): String {
    val safe = seconds.coerceAtLeast(0)
    val mins = safe / 60
    val secs = safe % 60
    return String.format(java.util.Locale.US, "%02d:%02d", mins, secs)
}

private fun SongMood.labelRes(): Int = when (this) {
    SongMood.Good -> R.string.song_mood_good
    SongMood.Grumpy -> R.string.song_mood_grumpy
    SongMood.Lazy -> R.string.song_mood_lazy
    SongMood.Blue -> R.string.song_mood_blue
    SongMood.Unsure -> R.string.song_mood_unsure
    SongMood.HiddenRequest -> R.string.song_mood_hidden
    SongMood.FirstLive -> R.string.song_mood_first_live
    SongMood.Birthday -> R.string.song_mood_birthday
}

private fun SongMood.detailTagRes(): Int = when (this) {
    SongMood.Good -> R.string.song_mood_good_tag
    SongMood.Grumpy -> R.string.song_mood_grumpy_tag
    SongMood.Lazy -> R.string.song_mood_lazy_tag
    SongMood.Blue -> R.string.song_mood_blue_tag
    SongMood.Unsure -> R.string.song_mood_unsure_tag
    SongMood.HiddenRequest -> R.string.song_mood_hidden_tag
    SongMood.FirstLive -> R.string.song_mood_first_live_tag
    SongMood.Birthday -> R.string.song_mood_birthday_tag
}

private fun SongMood.promptHintRes(): Int = when (this) {
    SongMood.Good -> R.string.song_mood_good_hint
    SongMood.Grumpy -> R.string.song_mood_grumpy_hint
    SongMood.Lazy -> R.string.song_mood_lazy_hint
    SongMood.Blue -> R.string.song_mood_blue_hint
    SongMood.Unsure -> R.string.song_mood_unsure_hint
    SongMood.HiddenRequest -> R.string.song_mood_hidden_hint
    SongMood.FirstLive -> R.string.song_mood_first_live_hint
    SongMood.Birthday -> R.string.song_mood_birthday_hint
}
