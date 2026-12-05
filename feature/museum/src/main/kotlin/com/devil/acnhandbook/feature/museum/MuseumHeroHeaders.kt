package com.devil.acnhandbook.feature.museum

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.devil.acnhandbook.designsystem.AcnhAssetImage
import com.devil.acnhandbook.designsystem.AcnhHeroEyebrowPill
import com.devil.acnhandbook.designsystem.AcnhHeroPalette
import com.devil.acnhandbook.designsystem.AcnhHeroSurface
import com.devil.acnhandbook.designsystem.AcnhProgressBar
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
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                AcnhHeroEyebrowPill(
                    text = "ISLAND FIELD GUIDE",
                    palette = palette,
                    showAccentDot = true,
                )
                HemisphereToggleIconButton(
                    hemisphere = progress.hemisphere,
                    tint = palette.content,
                    onToggle = {
                        val next = if (progress.hemisphere == Hemisphere.North) {
                            Hemisphere.South
                        } else {
                            Hemisphere.North
                        }
                        onSetHemisphere(next)
                    },
                )
            }

            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Text(
                    text = "生物图鉴",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = palette.content,
                )
                AnimatedContent(
                    targetState = progress.hemisphere,
                    transitionSpec = { fadeIn() togetherWith fadeOut() },
                    label = "critter_hemisphere_subtitle",
                ) { hemisphere ->
                    val hemiText = if (hemisphere == Hemisphere.North) "北半球" else "南半球"
                    Text(
                        text = "$hemiText · 按季节寻找全岛生物",
                        style = MaterialTheme.typography.bodySmall,
                        color = palette.content.copy(alpha = 0.88f),
                    )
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
    AcnhProgressBar(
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

@Composable
private fun HemisphereToggleIconButton(
    hemisphere: Hemisphere,
    tint: Color,
    onToggle: () -> Unit,
) {
    val isNorth = hemisphere == Hemisphere.North
    IconButton(
        onClick = onToggle,
        modifier = Modifier
            .size(48.dp)
            .semantics {
                contentDescription = "切换南北半球，当前${if (isNorth) "北半球" else "南半球"}"
            },
    ) {
        HemisphereGlobeIcon(
            isNorth = isNorth,
            tint = tint,
            modifier = Modifier.size(24.dp),
        )
    }
}

/**
 * Animated hemisphere globe whose lit half rotates smoothly 180 degrees between North and South.
 */
@Composable
private fun HemisphereGlobeIcon(
    isNorth: Boolean,
    tint: Color,
    modifier: Modifier = Modifier,
) {
    val rotation by animateFloatAsState(
        targetValue = if (isNorth) 0f else 180f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMediumLow,
        ),
        label = "hemisphere_rotation",
    )

    Canvas(
        modifier = modifier.graphicsLayer {
            rotationZ = rotation
        },
    ) {
        val strokeWidth = 1.75.dp.toPx()
        val inset = strokeWidth / 2f
        val diameter = size.minDimension - strokeWidth
        val topLeft = Offset(
            x = (size.width - diameter) / 2f,
            y = (size.height - diameter) / 2f,
        )
        val arcSize = Size(diameter, diameter)
        val center = Offset(size.width / 2f, size.height / 2f)
        val radius = diameter / 2f

        // Dimmed opposite half so the lit hemisphere always reads as part of a full globe.
        drawArc(
            color = tint.copy(alpha = 0.16f),
            startAngle = 0f,
            sweepAngle = 180f,
            useCenter = true,
            topLeft = topLeft,
            size = arcSize,
        )

        // Lit hemisphere cap (top half at 0 deg = North, rotates to bottom at 180 deg = South).
        drawArc(
            color = tint.copy(alpha = 0.90f),
            startAngle = 180f,
            sweepAngle = 180f,
            useCenter = true,
            topLeft = topLeft,
            size = arcSize,
        )

        // Meridian ellipse and equator divider.
        drawOval(
            color = tint.copy(alpha = 0.55f),
            topLeft = Offset(center.x - radius * 0.42f, inset),
            size = Size(radius * 0.84f, diameter),
            style = Stroke(width = strokeWidth * 0.7f),
        )
        drawCircle(
            color = tint,
            radius = radius,
            center = center,
            style = Stroke(width = strokeWidth),
        )
        drawLine(
            color = tint,
            start = Offset(center.x - radius, center.y),
            end = Offset(center.x + radius, center.y),
            strokeWidth = strokeWidth * 0.85f,
            cap = StrokeCap.Round,
        )
    }
}
