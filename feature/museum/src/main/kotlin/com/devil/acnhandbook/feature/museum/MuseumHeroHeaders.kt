package com.devil.acnhandbook.feature.museum

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.devil.acnhandbook.designsystem.AcnhAssetImage
import com.devil.acnhandbook.designsystem.AcnhHeroEyebrowPill
import com.devil.acnhandbook.designsystem.AcnhHeroPalette
import com.devil.acnhandbook.designsystem.AcnhHeroSurface
import com.devil.acnhandbook.designsystem.AcnhIcons
import com.devil.acnhandbook.domain.save.Hemisphere

@Composable
internal fun ArtHeroHeader(
    progress: MuseumProgressSummary,
    modifier: Modifier = Modifier,
) {
    val fraction = progressFraction(progress.artworksDonated, progress.artworksTotal)
    AcnhHeroSurface(modifier = modifier) { palette ->
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            AcnhHeroEyebrowPill(
                text = "REDD'S ART CATALOGUE",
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
                        text = "艺术品收集",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = palette.content,
                    )
                    Text(
                        text = "认准狐利真品，完善美术馆馆藏",
                        style = MaterialTheme.typography.bodySmall,
                        color = palette.content.copy(alpha = 0.88f),
                    )
                    AcnhHeroEyebrowPill(
                        text = "已捐赠 ${progress.artworksDonated} / ${progress.artworksTotal}",
                        palette = palette,
                    )
                }

                AcnhAssetImage(
                    assetPath = "artworks/redd.webp",
                    contentDescription = "狐利",
                    modifier = Modifier.size(96.dp),
                )
            }

            HeroProgressBar(fraction = fraction, palette = palette)
        }
    }
}

@Composable
internal fun CritterHeroHeader(
    progress: MuseumProgressSummary,
    onSetHemisphere: (Hemisphere) -> Unit,
    modifier: Modifier = Modifier,
) {
    val fraction = progressFraction(progress.crittersDonated, progress.crittersTotal)
    AcnhHeroSurface(modifier = modifier) { palette ->
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            AcnhHeroEyebrowPill(
                text = "ISLAND FIELD GUIDE",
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
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Text(
                        text = "生物图鉴",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = palette.content,
                    )
                    Text(
                        text = "按半球与季节寻找全岛生物",
                        style = MaterialTheme.typography.bodySmall,
                        color = palette.content.copy(alpha = 0.88f),
                    )
                }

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
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            imageVector = AcnhIcons.SwapHoriz,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = if (progress.hemisphere == Hemisphere.North) "北半球" else "南半球",
                            style = MaterialTheme.typography.labelLarge,
                        )
                    }
                }
            }

            AcnhHeroEyebrowPill(
                text = "已捐赠 ${progress.crittersDonated} / ${progress.crittersTotal}",
                palette = palette,
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                CritterSpecimenBadge(
                    assetPath = "images/critters/fish-2257.webp",
                    label = "鱼类 80",
                    palette = palette,
                    modifier = Modifier.weight(1f),
                )
                CritterSpecimenBadge(
                    assetPath = "images/critters/bug-627.webp",
                    label = "昆虫 80",
                    palette = palette,
                    modifier = Modifier.weight(1f),
                )
                CritterSpecimenBadge(
                    assetPath = "images/critters/sea-2854.webp",
                    label = "海洋 40",
                    palette = palette,
                    modifier = Modifier.weight(1f),
                )
            }

            HeroProgressBar(fraction = fraction, palette = palette)
        }
    }
}

@Composable
internal fun FossilHeroHeader(
    progress: MuseumProgressSummary,
    modifier: Modifier = Modifier,
) {
    val fraction = progressFraction(progress.fossilsDonated, progress.fossilsTotal)
    AcnhHeroSurface(modifier = modifier) { palette ->
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            AcnhHeroEyebrowPill(
                text = "PALEONTOLOGY WING",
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
                        text = "化石收藏",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = palette.content,
                    )
                    Text(
                        text = "鉴定远古化石，补全恐龙骨架",
                        style = MaterialTheme.typography.bodySmall,
                        color = palette.content.copy(alpha = 0.88f),
                    )
                    AcnhHeroEyebrowPill(
                        text = "已捐赠 ${progress.fossilsDonated} / ${progress.fossilsTotal}",
                        palette = palette,
                    )
                }

                AcnhAssetImage(
                    assetPath = "fossils/unassessed-fossil.webp",
                    contentDescription = "未鉴定化石",
                    modifier = Modifier.size(92.dp),
                )
            }

            HeroProgressBar(fraction = fraction, palette = palette)
        }
    }
}

@Composable
private fun HeroProgressBar(
    fraction: Float,
    palette: AcnhHeroPalette,
) {
    LinearProgressIndicator(
        progress = { fraction.coerceIn(0f, 1f) },
        modifier = Modifier.fillMaxWidth(),
        color = palette.content,
        trackColor = palette.content.copy(alpha = 0.24f),
    )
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

private fun progressFraction(donated: Int, total: Int): Float =
    if (total > 0) donated.toFloat() / total.toFloat() else 0f
