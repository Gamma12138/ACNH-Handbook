package com.devil.acnhandbook.feature.museum

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.devil.acnhandbook.designsystem.AcnhAssetImage
import com.devil.acnhandbook.designsystem.AcnhHemisphereGlobeIcon
import com.devil.acnhandbook.designsystem.AcnhHeroEyebrowPill
import com.devil.acnhandbook.designsystem.AcnhHeroPalette
import com.devil.acnhandbook.designsystem.AcnhHeroSurface
import com.devil.acnhandbook.designsystem.AcnhOrdinanceBookmarkRibbon
import com.devil.acnhandbook.domain.museum.CritterKindFilter
import com.devil.acnhandbook.domain.save.Hemisphere
import com.devil.acnhandbook.model.Critter
import com.devil.acnhandbook.model.IslandOrdinance
import java.time.LocalDate
import kotlin.random.Random

@Composable
internal fun ArtHeroHeader(
    progress: MuseumProgressSummary,
    modifier: Modifier = Modifier,
) {
    AcnhHeroSurface(modifier = modifier) { palette ->
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            AcnhHeroEyebrowPill(
                text = stringResource(R.string.museum_hero_art_eyebrow),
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
                        text = stringResource(R.string.museum_hero_art_title),
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = palette.content,
                    )
                    Text(
                        text = stringResource(R.string.museum_hero_art_subtitle),
                        style = MaterialTheme.typography.bodySmall,
                        color = palette.content.copy(alpha = 0.88f),
                    )
                    AcnhHeroEyebrowPill(
                        text = stringResource(
                            R.string.museum_hero_donated_progress,
                            progress.artworksDonated,
                            progress.artworksTotal,
                        ),
                        palette = palette,
                    )
                }

                AcnhAssetImage(
                    assetPath = "artworks/redd.webp",
                    contentDescription = stringResource(R.string.museum_hero_redd_cd),
                    modifier = Modifier.size(96.dp),
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun CritterHeroHeader(
    progress: MuseumProgressSummary,
    selectedKind: CritterKindFilter = CritterKindFilter.All,
    allCritters: List<Critter> = emptyList(),
    onSelectKind: ((CritterKindFilter) -> Unit)? = null,
    onToggleHemisphere: (() -> Unit)? = null,
    bellBoomActive: Boolean = false,
    onOpenOrdinancePicker: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    var rerollTick by remember(selectedKind) { mutableIntStateOf(0) }
    val epochDay = remember { LocalDate.now().toEpochDay() }
    val dailyFish = remember(allCritters, epochDay, selectedKind, rerollTick) {
        val tick = if (selectedKind == CritterKindFilter.Fish) rerollTick else 0
        pickDailyCritter(allCritters, CritterKindFilter.Fish, epochDay, tick)
    }
    val dailyBug = remember(allCritters, epochDay, selectedKind, rerollTick) {
        val tick = if (selectedKind == CritterKindFilter.Bug) rerollTick else 0
        pickDailyCritter(allCritters, CritterKindFilter.Bug, epochDay, tick)
    }
    val dailySea = remember(allCritters, epochDay, selectedKind, rerollTick) {
        val tick = if (selectedKind == CritterKindFilter.Sea) rerollTick else 0
        pickDailyCritter(allCritters, CritterKindFilter.Sea, epochDay, tick)
    }

    AcnhHeroSurface(
        modifier = modifier,
        topEndBookmark = if (bellBoomActive) {
            {
                AcnhOrdinanceBookmarkRibbon(
                    ordinance = IslandOrdinance.BellBoom,
                    onClick = onOpenOrdinancePicker,
                )
            }
        } else {
            null
        },
    ) { palette ->
        AnimatedContent(
            targetState = selectedKind,
            transitionSpec = { fadeIn() togetherWith fadeOut() },
            label = "critter_hero_kind",
        ) { kind ->
            val hemiText = stringResource(
                if (progress.hemisphere == Hemisphere.North) {
                    R.string.museum_hero_hemi_north
                } else {
                    R.string.museum_hero_hemi_south
                },
            )
            when (kind) {
                CritterKindFilter.All -> {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        AcnhHeroEyebrowPill(
                            text = stringResource(R.string.museum_hero_critter_eyebrow),
                            palette = palette,
                            showAccentDot = true,
                        )

                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Text(
                                text = stringResource(R.string.museum_hero_critter_title),
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.Bold,
                                color = palette.content,
                            )
                            Text(
                                text = stringResource(R.string.museum_hero_critter_subtitle, hemiText),
                                style = MaterialTheme.typography.bodySmall,
                                color = palette.content.copy(alpha = 0.88f),
                            )
                        }

                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            AcnhHeroEyebrowPill(
                                text = stringResource(
                                    R.string.museum_hero_donated_progress,
                                    progress.crittersDonated,
                                    progress.crittersTotal,
                                ),
                                palette = palette,
                            )
                            if (onToggleHemisphere != null) {
                                HeroHemisphereTogglePill(
                                    hemisphere = progress.hemisphere,
                                    label = hemiText,
                                    palette = palette,
                                    onClick = onToggleHemisphere,
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            CritterSpecimenBadge(
                                assetPath = dailyFish?.let { MuseumViewModel.critterIconAsset(it.id) }
                                    ?: "images/critters/fish-2257.webp",
                                label = stringResource(R.string.museum_hero_badge_fish, progress.fishTotal),
                                palette = palette,
                                onClick = onSelectKind?.let { cb -> { cb(CritterKindFilter.Fish) } },
                                modifier = Modifier.weight(1f),
                            )
                            CritterSpecimenBadge(
                                assetPath = dailyBug?.let { MuseumViewModel.critterIconAsset(it.id) }
                                    ?: "images/critters/bug-627.webp",
                                label = stringResource(R.string.museum_hero_badge_bug, progress.bugTotal),
                                palette = palette,
                                onClick = onSelectKind?.let { cb -> { cb(CritterKindFilter.Bug) } },
                                modifier = Modifier.weight(1f),
                            )
                            CritterSpecimenBadge(
                                assetPath = dailySea?.let { MuseumViewModel.critterIconAsset(it.id) }
                                    ?: "images/critters/sea-2854.webp",
                                label = stringResource(R.string.museum_hero_badge_sea, progress.seaTotal),
                                palette = palette,
                                onClick = onSelectKind?.let { cb -> { cb(CritterKindFilter.Sea) } },
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }
                }
                CritterKindFilter.Fish -> CritterCategoryHeroBody(
                    eyebrow = stringResource(R.string.museum_hero_fish_eyebrow),
                    title = stringResource(R.string.museum_hero_fish_title),
                    subtitle = stringResource(R.string.museum_hero_fish_subtitle, hemiText),
                    donated = progress.fishDonated,
                    total = progress.fishTotal,
                    hemisphere = progress.hemisphere,
                    hemiLabel = hemiText,
                    onToggleHemisphere = onToggleHemisphere,
                    artworkPath = dailyFish?.let { MuseumViewModel.critterPortraitAsset(it.id) }
                        ?: "images/critters/portraits/fish-2257.webp",
                    artworkCd = dailyFish?.name ?: stringResource(R.string.museum_hero_fish_title),
                    onArtworkClick = { rerollTick++ },
                    palette = palette,
                )
                CritterKindFilter.Bug -> CritterCategoryHeroBody(
                    eyebrow = stringResource(R.string.museum_hero_bug_eyebrow),
                    title = stringResource(R.string.museum_hero_bug_title),
                    subtitle = stringResource(R.string.museum_hero_bug_subtitle, hemiText),
                    donated = progress.bugDonated,
                    total = progress.bugTotal,
                    hemisphere = progress.hemisphere,
                    hemiLabel = hemiText,
                    onToggleHemisphere = onToggleHemisphere,
                    artworkPath = dailyBug?.let { MuseumViewModel.critterPortraitAsset(it.id) }
                        ?: "images/critters/portraits/bug-627.webp",
                    artworkCd = dailyBug?.name ?: stringResource(R.string.museum_hero_bug_title),
                    onArtworkClick = { rerollTick++ },
                    palette = palette,
                )
                CritterKindFilter.Sea -> CritterCategoryHeroBody(
                    eyebrow = stringResource(R.string.museum_hero_sea_eyebrow),
                    title = stringResource(R.string.museum_hero_sea_title),
                    subtitle = stringResource(R.string.museum_hero_sea_subtitle, hemiText),
                    donated = progress.seaDonated,
                    total = progress.seaTotal,
                    hemisphere = progress.hemisphere,
                    hemiLabel = hemiText,
                    onToggleHemisphere = onToggleHemisphere,
                    artworkPath = dailySea?.let { MuseumViewModel.critterPortraitAsset(it.id) }
                        ?: "images/critters/portraits/sea-2854.webp",
                    artworkCd = dailySea?.name ?: stringResource(R.string.museum_hero_sea_title),
                    onArtworkClick = { rerollTick++ },
                    palette = palette,
                )
            }
        }
    }
}

private fun pickDailyCritter(
    allCritters: List<Critter>,
    kind: CritterKindFilter,
    epochDay: Long,
    rerollTick: Int,
): Critter? {
    val wire = kind.wire ?: return null
    val pool = allCritters.filter { it.kind == wire }
    if (pool.isEmpty()) return null
    val seed = epochDay * 31L + kind.ordinal * 997L + rerollTick * 7919L
    return pool[Random(seed).nextInt(pool.size)]
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CritterCategoryHeroBody(
    eyebrow: String,
    title: String,
    subtitle: String,
    donated: Int,
    total: Int,
    hemisphere: Hemisphere,
    hemiLabel: String,
    onToggleHemisphere: (() -> Unit)?,
    artworkPath: String,
    artworkCd: String,
    onArtworkClick: () -> Unit,
    palette: AcnhHeroPalette,
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        AcnhHeroEyebrowPill(
            text = eyebrow,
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
                    text = title,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = palette.content,
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.content.copy(alpha = 0.88f),
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    AcnhHeroEyebrowPill(
                        text = stringResource(
                            R.string.museum_hero_donated_progress,
                            donated,
                            total,
                        ),
                        palette = palette,
                    )
                    if (onToggleHemisphere != null) {
                        HeroHemisphereTogglePill(
                            hemisphere = hemisphere,
                            label = hemiLabel,
                            palette = palette,
                            onClick = onToggleHemisphere,
                        )
                    }
                }
            }

            AnimatedContent(
                targetState = artworkPath,
                transitionSpec = { fadeIn() togetherWith fadeOut() },
                label = "critter_hero_specimen",
            ) { path ->
                AcnhAssetImage(
                    assetPath = path,
                    contentDescription = artworkCd,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .size(96.dp)
                        .clip(MaterialTheme.shapes.medium)
                        .clickable(role = Role.Button, onClick = onArtworkClick),
                )
            }
        }
    }
}

@Composable
internal fun FossilHeroHeader(
    progress: MuseumProgressSummary,
    bellBoomActive: Boolean = false,
    onOpenOrdinancePicker: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    AcnhHeroSurface(
        modifier = modifier,
        topEndBookmark = if (bellBoomActive) {
            {
                AcnhOrdinanceBookmarkRibbon(
                    ordinance = IslandOrdinance.BellBoom,
                    onClick = onOpenOrdinancePicker,
                )
            }
        } else {
            null
        },
    ) { palette ->
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            AcnhHeroEyebrowPill(
                text = stringResource(R.string.museum_hero_fossil_eyebrow),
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
                        text = stringResource(R.string.museum_hero_fossil_title),
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = palette.content,
                    )
                    Text(
                        text = stringResource(R.string.museum_hero_fossil_subtitle),
                        style = MaterialTheme.typography.bodySmall,
                        color = palette.content.copy(alpha = 0.88f),
                    )
                    AcnhHeroEyebrowPill(
                        text = stringResource(
                            R.string.museum_hero_donated_progress,
                            progress.fossilsDonated,
                            progress.fossilsTotal,
                        ),
                        palette = palette,
                    )
                }

                AcnhAssetImage(
                    assetPath = "fossils/unassessed-fossil.webp",
                    contentDescription = stringResource(R.string.museum_hero_fossil_cd),
                    modifier = Modifier.size(92.dp),
                )
            }
        }
    }
}

@Composable
private fun HeroHemisphereTogglePill(
    hemisphere: Hemisphere,
    label: String,
    palette: AcnhHeroPalette,
    onClick: () -> Unit,
) {
    val cd = stringResource(
        if (hemisphere == Hemisphere.North) {
            R.string.museum_hemi_toggle_to_south
        } else {
            R.string.museum_hemi_toggle_to_north
        },
    )
    Surface(
        shape = RoundedCornerShape(999.dp),
        color = palette.pill,
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(999.dp))
            .clickable(role = Role.Button, onClick = onClick)
            .semantics(mergeDescendants = true) { contentDescription = cd },
    ) {
        Row(
            modifier = Modifier
                .heightIn(min = 28.dp)
                .padding(horizontal = 10.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp),
        ) {
            AcnhHemisphereGlobeIcon(
                isNorth = hemisphere == Hemisphere.North,
                tint = palette.content,
                modifier = Modifier.size(14.dp),
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                color = palette.content,
            )
        }
    }
}

@Composable
private fun CritterSpecimenBadge(
    assetPath: String,
    label: String,
    palette: AcnhHeroPalette,
    onClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier.then(
            if (onClick != null) {
                Modifier
                    .minimumInteractiveComponentSize()
                    .clip(MaterialTheme.shapes.small)
                    .clickable(role = Role.Button, onClick = onClick)
            } else {
                Modifier
            },
        ),
        shape = MaterialTheme.shapes.small,
        color = palette.pill,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            AcnhAssetImage(
                assetPath = assetPath,
                contentDescription = null,
                modifier = Modifier.size(20.dp),
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = palette.content,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}
