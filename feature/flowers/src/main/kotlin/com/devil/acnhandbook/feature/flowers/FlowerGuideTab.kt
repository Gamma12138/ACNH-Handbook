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
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.devil.acnhandbook.designsystem.AcnhAssetImage
import com.devil.acnhandbook.designsystem.AcnhCard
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
                    text = "培育指南",
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    text = "动森花卉杂交、孟德尔基因记号与概率读法说明，点击条目可展开或收起",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        item(key = "topic_seed_bags") {
            GuideAccordionCard(
                title = "从种子袋开始",
                expanded = GuideTopicId.SeedBags.name in expandedTopics,
                onToggle = { toggleTopic(GuideTopicId.SeedBags) },
            ) {
                Text(
                    text = "商店种子有固定的基因型。两株颜色一样的花可能携带不同基因，按路线保留指定步骤的新花",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        item(key = "topic_alleles") {
            GuideAccordionCard(
                title = "怎样读 AA、Aa、aa？",
                expanded = GuideTopicId.Alleles.name in expandedTopics,
                onToggle = { toggleTopic(GuideTopicId.Alleles) },
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "每个位点有两个等位基因。杂交时，两株亲本各随机传下一个。以 Aa × Aa 为例，方格里四种配对机会相同：",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )

                    PunnettSquareTable()

                    Text(
                        text = "所以 AA、Aa、aa 的概率分别是 ¼、½、¼。若两株都是 Aa Bb，要得到 AA BB，两个位点必须同时命中，概率为 ¼ × ¼ = 1/16",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Text(
                        text = "本手册用 A、B、C 依次表示游戏的前三个位点，玫瑰另有第四个位点 D。数字 0、1、2 表示这一对里有几个大写字母，例如 1110 写成 Aa Bb Cc dd。花色要由该花种的整组基因查表确定",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }

        item(key = "topic_watering") {
            GuideAccordionCard(
                title = "成对种植，每天浇水",
                expanded = GuideTopicId.PairingAndWatering.name in expandedTopics,
                onToggle = { toggleTopic(GuideTopicId.PairingAndWatering) },
            ) {
                Text(
                    text = "将两株同种花相邻放置，与其他同种花隔开，周围至少留一个可生长的空格。进入花苞期后，浇水或下雨都能让花在次日有机会繁殖",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        item(key = "topic_cloning") {
            GuideAccordionCard(
                title = "区分杂交和克隆",
                expanded = GuideTopicId.CrossVsClone.name in expandedTopics,
                onToggle = { toggleTopic(GuideTopicId.CrossVsClone) },
            ) {
                Text(
                    text = "单株也可能繁殖出基因相同的克隆花。若两株亲本来自同一步骤，路线概率按分别培育的两株计算。只有在基因型已经确定时，用它的克隆株配对才一定得到同样的概率",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        item(key = "topic_probability") {
            GuideAccordionCard(
                title = "读懂概率",
                expanded = GuideTopicId.ProbabilityMeaning.name in expandedTopics,
                onToggle = { toggleTopic(GuideTopicId.ProbabilityMeaning) },
            ) {
                Text(
                    text = "路线给出一次成功杂交的结果分布。每天是否长出新花还受浇水等条件影响。计算器默认按普通杂交计算，金玫瑰的特殊条件请看金色路线",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        item(key = "topic_seed_lookup") {
            GuideAccordionCard(
                title = "全 ${state.catalog.species.size} 种花卉商店种子基因速查",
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
                                Text(
                                    text = "${species.name}${species.en?.let { " ($it)" }.orEmpty()}",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                            }
                            val seedLine = species.seeds.entries.joinToString("  ·  ") { (colorKey, gene) ->
                                val label = GeneticsEngine.displayColorLabel(speciesId, colorKey, state.catalog)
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
                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                        }
                    }
                }
            }
        }

        item(key = "guide_references") {
            Surface(
                shape = MaterialTheme.shapes.medium,
                color = MaterialTheme.colorScheme.surfaceContainerLow,
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        text = "参考资料",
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
                                text = "花卉繁殖研究 ↗",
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
                                text = "蓝玫瑰路线来源 ↗",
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
                    contentDescription = if (expanded) "收起" else "展开",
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
                    HorizontalDivider(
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
            text = "Aa × Aa 的遗传方格",
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Surface(
            shape = MaterialTheme.shapes.small,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            color = MaterialTheme.colorScheme.surfaceContainerLowest,
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                PunnettRow(cells = listOf("配子", "A", "a"), isHeaderRow = true)
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                PunnettRow(cells = listOf("A", "AA", "Aa"), isHeaderRow = false)
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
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
