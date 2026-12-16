package com.devil.acnhandbook.feature.flowers

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.devil.acnhandbook.designsystem.AcnhAssetImage
import com.devil.acnhandbook.designsystem.AcnhCard
import com.devil.acnhandbook.designsystem.AcnhHorizontalDivider
import com.devil.acnhandbook.designsystem.AcnhIcons
import com.devil.acnhandbook.designsystem.AcnhOutlinedButton
import com.devil.acnhandbook.designsystem.LocalAppDesignStyle
import com.devil.acnhandbook.designsystem.acnhVerticalScroll
import com.devil.acnhandbook.model.AppDesignStyle
import com.devil.acnhandbook.domain.flowers.GeneticsEngine

private enum class GuideTopicId {
    SeedBags,
    Alleles,
    PairingAndWatering,
    CrossVsClone,
    ProbabilityMeaning,
    SeedLookup,
}

@Composable
internal fun GuideTabContent(state: FlowersUiState.Ready) {
    val uriHandler = LocalUriHandler.current
    var expandedTopics by rememberSaveable {
        mutableStateOf(
            setOf(
                GuideTopicId.SeedBags.name,
                GuideTopicId.Alleles.name,
            ),
        )
    }

    fun toggleTopic(id: GuideTopicId) {
        val key = id.name
        expandedTopics = if (key in expandedTopics) {
            expandedTopics - key
        } else {
            expandedTopics + key
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .acnhVerticalScroll(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        item(key = "guide_header") {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 2.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Text(
                    text = stringResource(R.string.flowers_guide_title),
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    text = stringResource(R.string.flowers_guide_subtitle),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        item(key = "topic_seed_bags") {
            GuideAccordionCard(
                title = stringResource(R.string.flowers_guide_seed_title),
                expanded = GuideTopicId.SeedBags.name in expandedTopics,
                onToggle = { toggleTopic(GuideTopicId.SeedBags) },
            ) {
                Text(
                    text = stringResource(R.string.flowers_guide_seed_body),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        item(key = "topic_alleles") {
            GuideAccordionCard(
                title = stringResource(R.string.flowers_guide_alleles_title),
                expanded = GuideTopicId.Alleles.name in expandedTopics,
                onToggle = { toggleTopic(GuideTopicId.Alleles) },
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = stringResource(R.string.flowers_guide_alleles_intro),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )

                    PunnettSquareTable()

                    Text(
                        text = stringResource(R.string.flowers_guide_alleles_prob),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Text(
                        text = stringResource(R.string.flowers_guide_alleles_notation),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }

        item(key = "topic_watering") {
            GuideAccordionCard(
                title = stringResource(R.string.flowers_guide_watering_title),
                expanded = GuideTopicId.PairingAndWatering.name in expandedTopics,
                onToggle = { toggleTopic(GuideTopicId.PairingAndWatering) },
            ) {
                Text(
                    text = stringResource(R.string.flowers_guide_watering_body),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        item(key = "topic_cloning") {
            GuideAccordionCard(
                title = stringResource(R.string.flowers_guide_clone_title),
                expanded = GuideTopicId.CrossVsClone.name in expandedTopics,
                onToggle = { toggleTopic(GuideTopicId.CrossVsClone) },
            ) {
                Text(
                    text = stringResource(R.string.flowers_guide_clone_body),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        item(key = "topic_probability") {
            GuideAccordionCard(
                title = stringResource(R.string.flowers_guide_prob_title),
                expanded = GuideTopicId.ProbabilityMeaning.name in expandedTopics,
                onToggle = { toggleTopic(GuideTopicId.ProbabilityMeaning) },
            ) {
                Text(
                    text = stringResource(R.string.flowers_guide_prob_body),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        item(key = "topic_seed_lookup") {
            GuideAccordionCard(
                title = stringResource(R.string.flowers_guide_seed_lookup_title, state.catalog.species.size),
                expanded = GuideTopicId.SeedLookup.name in expandedTopics,
                onToggle = { toggleTopic(GuideTopicId.SeedLookup) },
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    state.catalog.species.entries.forEachIndexed { index, (speciesId, species) ->
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                AcnhAssetImage(
                                    assetPath = FlowersViewModel.flowerImageAsset(
                                        speciesId,
                                        species.icon ?: species.seeds.keys.firstOrNull() ?: "red",
                                    ),
                                    contentDescription = null,
                                    modifier = Modifier.size(24.dp),
                                )
                                val enSuffix = species.en
                                    ?.takeIf { !it.equals(species.name, ignoreCase = true) }
                                    ?.let { " ($it)" }
                                    .orEmpty()
                                Text(
                                    text = "${species.name}$enSuffix",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                            }
                            val seedLine = species.seeds.entries.joinToString("  ·  ") { (colorKey, gene) ->
                                val label = GeneticsEngine.displayColorLabel(
                                    speciesId,
                                    colorKey,
                                    state.catalog,
                                    state.labelFormatter,
                                )
                                "$label $gene (${GeneticsEngine.alleleFormula(gene)})"
                            }
                            Text(
                                text = seedLine,
                                style = MaterialTheme.typography.bodySmall,
                                fontFamily = FontFamily.Monospace,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        if (index < state.catalog.species.size - 1) {
                            AcnhHorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                        }
                    }
                }
            }
        }

        item(key = "guide_references") {
            AcnhCard(
                cornerRadius = 16.dp,
                shape = MaterialTheme.shapes.medium,
                containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                contentPadding = PaddingValues(16.dp),
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        text = stringResource(R.string.flowers_guide_references),
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        fontWeight = FontWeight.SemiBold,
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        AcnhOutlinedButton(
                            onClick = {
                                runCatching {
                                    uriHandler.openUri("https://aiterusawato.github.io/satogu/acnh/flowers/advanced.html")
                                }
                            },
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp),
                        ) {
                            Text(
                                text = stringResource(R.string.flowers_guide_ref_research),
                                textAlign = TextAlign.Center,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        AcnhOutlinedButton(
                            onClick = {
                                runCatching {
                                    uriHandler.openUri("https://yuexr.github.io/acnh/bluerose.html")
                                }
                            },
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp),
                        ) {
                            Text(
                                text = stringResource(R.string.flowers_guide_ref_bluerose),
                                textAlign = TextAlign.Center,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }
            }
        }

        item(key = "guide_bottom_spacer") {
            Spacer(Modifier.height(12.dp))
        }
    }
}

@Composable
private fun GuideAccordionCard(
    title: String,
    expanded: Boolean,
    onToggle: () -> Unit,
    content: @Composable () -> Unit,
) {
    val isMiuix = LocalAppDesignStyle.current == AppDesignStyle.Miuix
    AcnhCard(
        cornerRadius = 16.dp,
        shape = MaterialTheme.shapes.medium,
        containerColor = if (isMiuix) null else MaterialTheme.colorScheme.surface,
        border = if (isMiuix) null else BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        tonalElevation = 0.dp,
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onToggle)
                    .heightIn(min = 52.dp)
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.weight(1f),
                )
                Icon(
                    imageVector = if (expanded) AcnhIcons.ExpandLess else AcnhIcons.ExpandMore,
                    contentDescription = stringResource(
                        if (expanded) R.string.flowers_guide_collapse else R.string.flowers_guide_expand,
                    ),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            AnimatedVisibility(visible = expanded) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .padding(bottom = 14.dp),
                ) {
                    AcnhHorizontalDivider(
                        modifier = Modifier.padding(bottom = 10.dp),
                        color = MaterialTheme.colorScheme.outlineVariant,
                    )
                    content()
                }
            }
        }
    }
}

@Composable
private fun PunnettSquareTable() {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(
            text = stringResource(R.string.flowers_punnett_caption),
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Surface(
            shape = MaterialTheme.shapes.small,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            color = MaterialTheme.colorScheme.surfaceContainerLowest,
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                PunnettRow(
                    cells = listOf(stringResource(R.string.flowers_punnett_gamete), "A", "a"),
                    isHeaderRow = true,
                )
                AcnhHorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                PunnettRow(cells = listOf("A", "AA", "Aa"), isHeaderRow = false)
                AcnhHorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                PunnettRow(cells = listOf("a", "Aa", "aa"), isHeaderRow = false)
            }
        }
    }
}

@Composable
private fun PunnettRow(
    cells: List<String>,
    isHeaderRow: Boolean,
) {
    Row(modifier = Modifier.fillMaxWidth()) {
        cells.forEachIndexed { index, value ->
            val isHeaderCell = isHeaderRow || index == 0
            Box(
                modifier = Modifier
                    .weight(1f)
                    .background(
                        if (isHeaderCell) {
                            MaterialTheme.colorScheme.surfaceContainerHigh
                        } else {
                            Color.Transparent
                        },
                    )
                    .padding(vertical = 8.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = value,
                    style = MaterialTheme.typography.bodyMedium,
                    fontFamily = if (isHeaderCell) FontFamily.Default else FontFamily.Monospace,
                    fontWeight = if (isHeaderCell) FontWeight.SemiBold else FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.Center,
                )
            }
        }
    }
}
