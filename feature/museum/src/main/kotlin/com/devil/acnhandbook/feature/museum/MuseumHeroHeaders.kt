package com.devil.acnhandbook.feature.museum

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.devil.acnhandbook.designsystem.AcnhAssetImage
import com.devil.acnhandbook.designsystem.AcnhHeroEyebrowPill
import com.devil.acnhandbook.designsystem.AcnhHeroPalette
import com.devil.acnhandbook.designsystem.AcnhHeroSurface
import com.devil.acnhandbook.designsystem.AcnhOrdinanceBookmarkRibbon
import com.devil.acnhandbook.domain.save.Hemisphere
import com.devil.acnhandbook.model.IslandOrdinance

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

@Composable
internal fun CritterHeroHeader(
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
                AnimatedContent(
                    targetState = progress.hemisphere,
                    transitionSpec = { fadeIn() togetherWith fadeOut() },
                    label = "critter_hemisphere_subtitle",
                ) { hemisphere ->
                    val hemiText = stringResource(
                        if (hemisphere == Hemisphere.North) {
                            R.string.museum_hero_hemi_north
                        } else {
                            R.string.museum_hero_hemi_south
                        },
                    )
                    Text(
                        text = stringResource(R.string.museum_hero_critter_subtitle, hemiText),
                        style = MaterialTheme.typography.bodySmall,
                        color = palette.content.copy(alpha = 0.88f),
                    )
                }
            }

            AcnhHeroEyebrowPill(
                text = stringResource(
                    R.string.museum_hero_donated_progress,
                    progress.crittersDonated,
                    progress.crittersTotal,
                ),
                palette = palette,
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                CritterSpecimenBadge(
                    assetPath = "images/critters/fish-2257.webp",
                    label = stringResource(R.string.museum_hero_badge_fish, progress.fishTotal),
                    palette = palette,
                    modifier = Modifier.weight(1f),
                )
                CritterSpecimenBadge(
                    assetPath = "images/critters/bug-627.webp",
                    label = stringResource(R.string.museum_hero_badge_bug, progress.bugTotal),
                    palette = palette,
                    modifier = Modifier.weight(1f),
                )
                CritterSpecimenBadge(
                    assetPath = "images/critters/sea-2854.webp",
                    label = stringResource(R.string.museum_hero_badge_sea, progress.seaTotal),
                    palette = palette,
                    modifier = Modifier.weight(1f),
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
private fun CritterSpecimenBadge(
    assetPath: String,
    label: String,
    palette: AcnhHeroPalette,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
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
