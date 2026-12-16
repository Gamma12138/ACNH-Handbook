package com.devil.acnhandbook.feature.islanders

import androidx.annotation.StringRes
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.devil.acnhandbook.designsystem.AcnhHorizontalDivider
import com.devil.acnhandbook.designsystem.AcnhStatusTag
import com.devil.acnhandbook.designsystem.AcnhTagTone
import com.devil.acnhandbook.designsystem.acnhRoundedShape

private data class GoldenToolPalette(
    val cardGradient: List<Color>,
    val borderGradient: List<Color>,
    val shimmerColor: Color,
    val innerSurface: Color,
    val dividerColor: Color,
    val emblemGradient: List<Color>,
    val emblemText: Color,
    val headingColor: Color,
    val subheadingColor: Color,
    val durabilityContainer: Color,
    val durabilityText: Color,
    val badgeGradient: List<Color>,
    val badgeBorder: Color,
    val badgeText: Color,
)

@Composable
private fun rememberGoldenToolPalette(): GoldenToolPalette {
    val isDark = MaterialTheme.colorScheme.surface.luminance() < 0.3f
    return if (isDark) {
        GoldenToolPalette(
            cardGradient = listOf(
                Color(0xFF2E230C),
                Color(0xFF423110),
                Color(0xFF2A1F0A),
            ),
            borderGradient = listOf(
                Color(0xFFF3C84B),
                Color(0xFFFFF0A8),
                Color(0xFFB58014),
                Color(0xFFE7B836),
            ),
            shimmerColor = Color(0xFFFFEA99).copy(alpha = 0.16f),
            innerSurface = Color(0xFF1F180A).copy(alpha = 0.80f),
            dividerColor = Color(0xFFE7B836).copy(alpha = 0.24f),
            emblemGradient = listOf(Color(0xFFFFE580), Color(0xFFD99A18)),
            emblemText = Color(0xFF3E2800),
            headingColor = Color(0xFFFFDF73),
            subheadingColor = Color(0xFFE6CF94),
            durabilityContainer = Color(0xFF4F3B0E),
            durabilityText = Color(0xFFFFDF73),
            badgeGradient = listOf(Color(0xFF4A370D), Color(0xFF664B10)),
            badgeBorder = Color(0xFFE5B83B).copy(alpha = 0.7f),
            badgeText = Color(0xFFFFE07D),
        )
    } else {
        GoldenToolPalette(
            cardGradient = listOf(
                Color(0xFFFFFDF0),
                Color(0xFFFFF1BA),
                Color(0xFFFDE084),
                Color(0xFFFFF6CE),
            ),
            borderGradient = listOf(
                Color(0xFFE0A81E),
                Color(0xFFFFF3B0),
                Color(0xFFC2870E),
                Color(0xFFEAB935),
            ),
            shimmerColor = Color.White.copy(alpha = 0.42f),
            innerSurface = Color(0xFFFFFDF7).copy(alpha = 0.82f),
            dividerColor = Color(0xFFD19A17).copy(alpha = 0.26f),
            emblemGradient = listOf(Color(0xFFFFE26A), Color(0xFFD89610)),
            emblemText = Color(0xFF4A3000),
            headingColor = Color(0xFF5C3B00),
            subheadingColor = Color(0xFF7A5610),
            durabilityContainer = Color(0xFFFFE899),
            durabilityText = Color(0xFF634000),
            badgeGradient = listOf(Color(0xFFFFF3BE), Color(0xFFFBD771)),
            badgeBorder = Color(0xFFD49B1A).copy(alpha = 0.7f),
            badgeText = Color(0xFF634000),
        )
    }
}

@Composable
internal fun GoldenSparkleBadge(
    text: String,
    modifier: Modifier = Modifier,
) {
    val gold = rememberGoldenToolPalette()
    val shape = acnhRoundedShape(8.dp)
    Box(
        modifier = modifier
            .clip(shape)
            .background(Brush.horizontalGradient(gold.badgeGradient))
            .border(width = 1.dp, color = gold.badgeBorder, shape = shape)
            .padding(horizontal = 8.dp, vertical = 3.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = "✦ $text",
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            color = gold.badgeText,
            maxLines = 1,
        )
    }
}

private data class GoldenToolSpec(
    @param:StringRes val nameRes: Int,
    @param:StringRes val durabilityRes: Int,
    @param:StringRes val unlockRes: Int,
    val progress: Pair<Int, Int>? = null,
    val museumKindWire: String? = null,
)

@Composable
internal fun ToolDurabilityAndGoldenToolsContent(
    fishDonated: Int,
    fishTotal: Int,
    bugDonated: Int,
    bugTotal: Int,
    onOpenMuseumCritters: (kindWire: String?, leavingSoonOnly: Boolean, missingOnly: Boolean) -> Unit = { _, _, _ -> },
) {
    val gold = rememberGoldenToolPalette()
    val tiers = listOf(
        Triple(R.string.islanders_guide_tools_flimsy_title, R.string.islanders_guide_tools_flimsy_body, false),
        Triple(R.string.islanders_guide_tools_regular_title, R.string.islanders_guide_tools_regular_body, false),
        Triple(R.string.islanders_guide_tools_golden_title, R.string.islanders_guide_tools_golden_body, true),
    )

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            tiers.forEach { (titleRes, bodyRes, isGoldenTier) ->
                Surface(
                    shape = MaterialTheme.shapes.small,
                    color = if (isGoldenTier) {
                        gold.durabilityContainer.copy(alpha = 0.5f)
                    } else {
                        MaterialTheme.colorScheme.surfaceContainerHigh
                    },
                    border = if (isGoldenTier) {
                        BorderStroke(1.dp, gold.badgeBorder)
                    } else {
                        null
                    },
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Text(
                            text = if (isGoldenTier) {
                                "✦ ${stringResource(titleRes)}"
                            } else {
                                stringResource(titleRes)
                            },
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = if (isGoldenTier) gold.headingColor else MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            text = stringResource(bodyRes),
                            style = MaterialTheme.typography.bodySmall,
                            color = if (isGoldenTier) gold.subheadingColor else MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
            Surface(
                shape = MaterialTheme.shapes.small,
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(
                    text = stringResource(R.string.islanders_guide_tools_tip),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.padding(10.dp),
                )
            }
        }

        GoldenToolsUnlockShowcaseCard(
            fishDonated = fishDonated,
            fishTotal = fishTotal,
            bugDonated = bugDonated,
            bugTotal = bugTotal,
            gold = gold,
            onOpenMuseumCritters = onOpenMuseumCritters,
        )
    }
}

@Composable
private fun GoldenToolsUnlockShowcaseCard(
    fishDonated: Int,
    fishTotal: Int,
    bugDonated: Int,
    bugTotal: Int,
    gold: GoldenToolPalette,
    onOpenMuseumCritters: (kindWire: String?, leavingSoonOnly: Boolean, missingOnly: Boolean) -> Unit,
) {
    val shimmerTransition = rememberInfiniteTransition(label = "golden_tools_shimmer")
    val shimmerProgress by shimmerTransition.animateFloat(
        initialValue = -0.6f,
        targetValue = 1.6f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3400, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "golden_tools_shimmer_sweep",
    )

    val specs = listOf(
        GoldenToolSpec(
            nameRes = R.string.islanders_guide_golden_rod_name,
            durabilityRes = R.string.islanders_guide_golden_uses_90,
            unlockRes = R.string.islanders_guide_golden_rod_unlock,
            progress = fishDonated to fishTotal,
            museumKindWire = "fish",
        ),
        GoldenToolSpec(
            nameRes = R.string.islanders_guide_golden_net_name,
            durabilityRes = R.string.islanders_guide_golden_uses_90,
            unlockRes = R.string.islanders_guide_golden_net_unlock,
            progress = bugDonated to bugTotal,
            museumKindWire = "bug",
        ),
        GoldenToolSpec(
            nameRes = R.string.islanders_guide_golden_axe_name,
            durabilityRes = R.string.islanders_guide_golden_uses_200,
            unlockRes = R.string.islanders_guide_golden_axe_unlock,
        ),
        GoldenToolSpec(
            nameRes = R.string.islanders_guide_golden_slingshot_name,
            durabilityRes = R.string.islanders_guide_golden_uses_60,
            unlockRes = R.string.islanders_guide_golden_slingshot_unlock,
        ),
        GoldenToolSpec(
            nameRes = R.string.islanders_guide_golden_watering_can_name,
            durabilityRes = R.string.islanders_guide_golden_uses_200,
            unlockRes = R.string.islanders_guide_golden_watering_can_unlock,
        ),
        GoldenToolSpec(
            nameRes = R.string.islanders_guide_golden_shovel_name,
            durabilityRes = R.string.islanders_guide_golden_uses_200,
            unlockRes = R.string.islanders_guide_golden_shovel_unlock,
        ),
    )

    val cardShape = acnhRoundedShape(16.dp)
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(cardShape)
            .background(Brush.linearGradient(gold.cardGradient))
            .drawWithContent {
                drawContent()
                val bandWidth = size.width * 0.42f
                val startX = shimmerProgress * (size.width + bandWidth) - bandWidth
                drawRect(
                    brush = Brush.linearGradient(
                        colors = listOf(
                            Color.Transparent,
                            gold.shimmerColor,
                            Color.Transparent,
                        ),
                        start = Offset(startX, 0f),
                        end = Offset(startX + bandWidth, size.height * 0.45f),
                    ),
                )
            }
            .border(
                width = 1.5.dp,
                brush = Brush.linearGradient(gold.borderGradient),
                shape = cardShape,
            )
            .padding(12.dp),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(Brush.linearGradient(gold.emblemGradient))
                        .border(1.dp, gold.badgeBorder, CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = "✦",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = gold.emblemText,
                    )
                }
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    Text(
                        text = stringResource(R.string.islanders_guide_golden_section_title),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = gold.headingColor,
                    )
                    Text(
                        text = stringResource(R.string.islanders_guide_golden_section_subtitle),
                        style = MaterialTheme.typography.bodySmall,
                        color = gold.subheadingColor,
                    )
                }
            }

            Surface(
                shape = acnhRoundedShape(12.dp),
                color = gold.innerSurface,
                border = BorderStroke(1.dp, gold.dividerColor),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)) {
                    specs.forEachIndexed { idx, spec ->
                        if (idx > 0) {
                            AcnhHorizontalDivider(color = gold.dividerColor)
                        }
                        GoldenToolUnlockRow(
                            spec = spec,
                            gold = gold,
                            onProgressClick = spec.museumKindWire?.let { kind ->
                                { onOpenMuseumCritters(kind, false, true) }
                            },
                        )
                    }
                }
            }

            Text(
                text = stringResource(R.string.islanders_guide_golden_footnote),
                style = MaterialTheme.typography.bodySmall,
                color = gold.subheadingColor,
            )
        }
    }
}

@Composable
private fun GoldenToolUnlockRow(
    spec: GoldenToolSpec,
    gold: GoldenToolPalette,
    onProgressClick: (() -> Unit)? = null,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 9.dp),
        verticalArrangement = Arrangement.spacedBy(5.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.weight(1f),
            ) {
                Text(
                    text = "✦",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = gold.headingColor,
                )
                Text(
                    text = stringResource(spec.nameRes),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f, fill = false),
                )
                Surface(
                    shape = acnhRoundedShape(6.dp),
                    color = gold.durabilityContainer,
                ) {
                    Text(
                        text = stringResource(spec.durabilityRes),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = gold.durabilityText,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                    )
                }
            }

            spec.progress?.let { (donated, total) ->
                Spacer(Modifier.width(6.dp))
                val completed = total > 0 && donated >= total
                Box(
                    modifier = Modifier
                        .clip(acnhRoundedShape(8.dp))
                        .then(
                            if (onProgressClick != null) {
                                Modifier.clickable(role = Role.Button, onClick = onProgressClick)
                            } else {
                                Modifier
                            },
                        ),
                ) {
                    AcnhStatusTag(
                        text = stringResource(
                            R.string.islanders_guide_golden_museum_progress,
                            donated,
                            total,
                        ),
                        tone = if (completed) AcnhTagTone.Positive else AcnhTagTone.Accent,
                    )
                }
            }
        }

        Text(
            text = stringResource(spec.unlockRes),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}
