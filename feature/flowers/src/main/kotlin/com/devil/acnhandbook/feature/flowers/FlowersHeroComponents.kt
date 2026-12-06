package com.devil.acnhandbook.feature.flowers

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.devil.acnhandbook.designsystem.AcnhAssetImage
import com.devil.acnhandbook.designsystem.AcnhHeroEyebrowPill
import com.devil.acnhandbook.designsystem.AcnhHeroPalette
import com.devil.acnhandbook.designsystem.AcnhHeroSurface
import com.devil.acnhandbook.designsystem.AcnhIcons

private data class HeroSeedPack(
    val label: String,
    val assetPath: String,
    val tiltDegrees: Float,
)

private val heroSeedPacks = listOf(
    HeroSeedPack(
        label = "玫瑰",
        assetPath = "images/flowers/rose-pink.webp",
        tiltDegrees = -4.0f,
    ),
    HeroSeedPack(
        label = "风信子",
        assetPath = "images/flowers/hyacinth-blue.webp",
        tiltDegrees = -1.2f,
    ),
    HeroSeedPack(
        label = "郁金香",
        assetPath = "images/flowers/tulip-yellow.webp",
        tiltDegrees = 1.6f,
    ),
    HeroSeedPack(
        label = "波斯菊",
        assetPath = "images/flowers/cosmos-orange.webp",
        tiltDegrees = 4.2f,
    ),
)

@Composable
internal fun FlowersHeroHeader(modifier: Modifier = Modifier) {
    AcnhHeroSurface(
        modifier = modifier,
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
    ) { palette ->
        BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
            val wideHero = maxWidth >= 560.dp
            if (wideHero) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    FlowersHeroCopy(
                        palette = palette,
                        modifier = Modifier.weight(1f),
                    )
                    HeroSeedPackRow(
                        palette = palette,
                        packWidth = 74.dp,
                    )
                }
            } else {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    FlowersHeroCopy(palette = palette)
                    HeroSeedPackRow(
                        palette = palette,
                        packWidth = 0.dp,
                    )
                }
            }
        }
    }
}

@Composable
private fun FlowersHeroCopy(
    palette: AcnhHeroPalette,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        AcnhHeroEyebrowPill(
            text = "ISLAND BOTANICAL NOTES",
            palette = palette,
            showAccentDot = true,
        )
        Text(
            text = "花卉培育手册",
            style = MaterialTheme.typography.headlineSmall,
            color = palette.content,
            fontWeight = FontWeight.Bold,
        )
        Text(
            text = "按路线逐代杂交，或试算配种概率",
            style = MaterialTheme.typography.bodyMedium,
            color = palette.content.copy(alpha = 0.86f),
        )
    }
}

@Composable
private fun HeroSeedPackRow(
    palette: AcnhHeroPalette,
    packWidth: Dp,
) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = (if (packWidth == 0.dp) Modifier.fillMaxWidth() else Modifier)
            .padding(vertical = 4.dp),
    ) {
        heroSeedPacks.forEach { pack ->
            val cardModifier = (if (packWidth == 0.dp) {
                Modifier.weight(1f)
            } else {
                Modifier.width(packWidth)
            }).graphicsLayer {
                rotationZ = pack.tiltDegrees
            }
            Surface(
                modifier = cardModifier,
                shape = MaterialTheme.shapes.medium,
                color = palette.pill,
                border = BorderStroke(1.dp, palette.content.copy(alpha = 0.22f)),
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 6.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(3.dp),
                ) {
                    AcnhAssetImage(
                        assetPath = pack.assetPath,
                        contentDescription = pack.label,
                        modifier = Modifier.size(38.dp),
                    )
                    Text(
                        text = pack.label,
                        style = MaterialTheme.typography.labelMedium,
                        color = palette.content,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                    )
                }
            }
        }
    }
}

@Composable
internal fun GardenNoteCard(
    speciesName: String,
    flowerAssetPath: String,
    onOpenGuide: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 4.dp, vertical = 6.dp),
    ) {
        ElevatedCard(
            modifier = Modifier
                .fillMaxWidth()
                .graphicsLayer {
                    rotationZ = -1.2f
                },
            shape = MaterialTheme.shapes.large,
            colors = CardDefaults.elevatedCardColors(
                containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
            ),
            elevation = CardDefaults.elevatedCardElevation(defaultElevation = 3.dp),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.Center,
                ) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = MaterialTheme.colorScheme.secondaryContainer,
                        modifier = Modifier
                            .width(52.dp)
                            .height(8.dp),
                    ) {}
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Icon(
                        imageVector = AcnhIcons.MenuBook,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp),
                        tint = MaterialTheme.colorScheme.primary,
                    )
                    Text(
                        text = "花圃笔记",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        fontWeight = FontWeight.SemiBold,
                    )
                }

                GardenPlotDiagram(
                    speciesName = speciesName,
                    flowerAssetPath = flowerAssetPath,
                    modifier = Modifier.fillMaxWidth(),
                )

                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "给新花留一格空地",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        fontWeight = FontWeight.SemiBold,
                    )
                    Text(
                        text = "让两株亲本相邻种植，周围留出空地。与其他同种花隔开，方便确认后代的来源",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }

                OutlinedButton(
                    onClick = onOpenGuide,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp),
                ) {
                    Icon(
                        imageVector = AcnhIcons.MenuBook,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(Modifier.width(8.dp))
                    Text("查看培育指南")
                }
            }
        }
    }
}

/**
 * 4×3 garden layout showing two adjacent parent flowers surrounded by empty breeding slots.
 */
@Composable
private fun GardenPlotDiagram(
    speciesName: String,
    flowerAssetPath: String,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 14.dp),
            contentAlignment = Alignment.Center,
        ) {
            Column(
                modifier = Modifier
                    .width(204.dp)
                    .graphicsLayer {
                        rotationZ = -2.2f
                    },
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                for (row in 0 until 3) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        for (col in 0 until 4) {
                            val hasParentFlower = row == 1 && (col == 1 || col == 2)
                            Surface(
                                modifier = Modifier
                                    .weight(1f)
                                    .aspectRatio(1.18f),
                                shape = RoundedCornerShape(8.dp),
                                color = if (hasParentFlower) {
                                    MaterialTheme.colorScheme.primaryContainer
                                } else {
                                    MaterialTheme.colorScheme.surfaceContainerHighest
                                },
                                border = BorderStroke(
                                    width = 1.dp,
                                    color = if (hasParentFlower) {
                                        MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)
                                    } else {
                                        MaterialTheme.colorScheme.outlineVariant
                                    },
                                ),
                            ) {
                                if (hasParentFlower) {
                                    Box(
                                        modifier = Modifier.fillMaxSize(),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        AcnhAssetImage(
                                            assetPath = flowerAssetPath,
                                            contentDescription = "相邻亲本${speciesName}",
                                            modifier = Modifier.size(28.dp),
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
