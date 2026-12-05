package com.devil.acnhandbook.feature.museum

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.devil.acnhandbook.designsystem.AcnhAssetImage
import com.devil.acnhandbook.designsystem.AcnhHeroPalette
import com.devil.acnhandbook.designsystem.AcnhHeroSurface
import com.devil.acnhandbook.domain.save.Hemisphere

@Composable
internal fun ArtHeroHeader(
    progress: MuseumProgressSummary,
    modifier: Modifier = Modifier,
) {
    val fraction = if (progress.artworksTotal > 0) {
        progress.artworksDonated.toFloat() / progress.artworksTotal
    } else {
        0f
    }
    AcnhHeroSurface(modifier = modifier) { palette ->
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                HeroPill("REDD'S ART CATALOGUE", palette)
                HeroPill("JOLLY REDD", palette)
            }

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
                        text = "在狐利的船上认准真品，把散落的世界名作带回博物馆",
                        style = MaterialTheme.typography.bodySmall,
                        color = palette.content.copy(alpha = 0.88f),
                    )
                    HeroPill(
                        text = "艺术品馆藏 · 已捐赠 ${progress.artworksDonated} / ${progress.artworksTotal}",
                        palette = palette,
                    )
                }

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(72.dp)
                            .clip(CircleShape)
                            .background(palette.pill),
                        contentAlignment = Alignment.Center,
                    ) {
                        AcnhAssetImage(
                            assetPath = "artworks/redd.webp",
                            contentDescription = "狐利",
                            modifier = Modifier.size(62.dp),
                        )
                    }
                    Surface(
                        shape = MaterialTheme.shapes.small,
                        color = palette.pill,
                    ) {
                        Text(
                            text = "“赝品可不会卖这价”",
                            style = MaterialTheme.typography.labelSmall,
                            fontStyle = FontStyle.Italic,
                            color = palette.content,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                        )
                    }
                }
            }

            LinearProgressIndicator(
                progress = { fraction.coerceIn(0f, 1f) },
                modifier = Modifier.fillMaxWidth(),
                color = palette.content,
                trackColor = palette.content.copy(alpha = 0.24f),
            )
        }
    }
}

@Composable
internal fun CritterHeroHeader(
    progress: MuseumProgressSummary,
    onSetHemisphere: (Hemisphere) -> Unit,
    modifier: Modifier = Modifier,
) {
    val fraction = if (progress.crittersTotal > 0) {
        progress.crittersDonated.toFloat() / progress.crittersTotal
    } else {
        0f
    }
    AcnhHeroSurface(modifier = modifier) { palette ->
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                HeroPill("ISLAND MUSEUM FIELD GUIDE", palette)
                HeroPill("${progress.crittersTotal} SPECIMENS", palette)
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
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
                        text = "按小岛的季节寻找生物，记下博物馆还缺的展品",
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
                        Text(
                            text = if (progress.hemisphere == Hemisphere.North) "北半球" else "南半球",
                            style = MaterialTheme.typography.labelLarge,
                        )
                    }
                }
            }

            HeroPill(
                text = "生物馆藏 · 已捐赠 ${progress.crittersDonated} / ${progress.crittersTotal}",
                palette = palette,
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                CritterSpecimenBadge(
                    assetPath = "images/critters/fish-2257.webp",
                    label = "鱼类 · 80",
                    palette = palette,
                    modifier = Modifier.weight(1f),
                )
                CritterSpecimenBadge(
                    assetPath = "images/critters/bug-627.webp",
                    label = "昆虫 · 80",
                    palette = palette,
                    modifier = Modifier.weight(1f),
                )
                CritterSpecimenBadge(
                    assetPath = "images/critters/sea-2854.webp",
                    label = "海洋 · 40",
                    palette = palette,
                    modifier = Modifier.weight(1f),
                )
            }

            LinearProgressIndicator(
                progress = { fraction.coerceIn(0f, 1f) },
                modifier = Modifier.fillMaxWidth(),
                color = palette.content,
                trackColor = palette.content.copy(alpha = 0.24f),
            )
        }
    }
}

@Composable
internal fun FossilHeroHeader(
    progress: MuseumProgressSummary,
    modifier: Modifier = Modifier,
) {
    val fraction = if (progress.fossilsTotal > 0) {
        progress.fossilsDonated.toFloat() / progress.fossilsTotal
    } else {
        0f
    }
    AcnhHeroSurface(modifier = modifier) { palette ->
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                HeroPill("MUSEUM PALEONTOLOGY WING", palette)
                HeroPill("${progress.fossilsTotal} SPECIMENS", palette)
            }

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
                        text = "鉴定岛上的化石，把远古生命的线索补进博物馆",
                        style = MaterialTheme.typography.bodySmall,
                        color = palette.content.copy(alpha = 0.88f),
                    )
                    HeroPill(
                        text = "化石馆藏 · 已捐赠 ${progress.fossilsDonated} / ${progress.fossilsTotal}",
                        palette = palette,
                    )
                }

                Box(
                    modifier = Modifier
                        .size(72.dp)
                        .clip(CircleShape)
                        .background(palette.pill),
                    contentAlignment = Alignment.Center,
                ) {
                    AcnhAssetImage(
                        assetPath = "fossils/unassessed-fossil.webp",
                        contentDescription = "未鉴定化石",
                        modifier = Modifier.size(56.dp),
                    )
                }
            }

            LinearProgressIndicator(
                progress = { fraction.coerceIn(0f, 1f) },
                modifier = Modifier.fillMaxWidth(),
                color = palette.content,
                trackColor = palette.content.copy(alpha = 0.24f),
            )
        }
    }
}

@Composable
private fun HeroPill(
    text: String,
    palette: AcnhHeroPalette,
) {
    Surface(
        shape = MaterialTheme.shapes.extraSmall,
        color = palette.pill,
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            color = palette.content,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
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
                modifier = Modifier.size(22.dp),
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
