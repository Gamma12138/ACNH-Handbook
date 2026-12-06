package com.devil.acnhandbook.feature.museum

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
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
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.devil.acnhandbook.designsystem.AcnhAssetImage
import com.devil.acnhandbook.designsystem.AcnhIcons
import com.devil.acnhandbook.designsystem.AcnhStatusTag
import com.devil.acnhandbook.designsystem.AcnhTagTone
import com.devil.acnhandbook.designsystem.rememberAcnhModalSheetState
import com.devil.acnhandbook.domain.museum.CritterSchedule
import com.devil.acnhandbook.domain.save.Hemisphere
import com.devil.acnhandbook.model.Artwork
import com.devil.acnhandbook.model.Critter
import com.devil.acnhandbook.model.Fossil
import java.text.NumberFormat
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun ArtworkDetailSheet(
    artwork: Artwork,
    isDonated: Boolean,
    onToggleDonated: () -> Unit,
    onDismiss: () -> Unit,
) {
    val sheetState = rememberAcnhModalSheetState()
    var showFake by rememberSaveable(artwork.id) { mutableStateOf(false) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = MaterialTheme.shapes.extraLarge,
        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    Text(
                        text = artwork.name,
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    val subtitle = listOfNotNull(
                        if (artwork.kind == "painting") "名画" else "雕塑",
                        artwork.nameEn,
                    ).joinToString(" · ")
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }

                AcnhStatusTag(
                    text = if (artwork.isAlwaysGenuine) "绝无赝品" else "存在赝品",
                    tone = if (artwork.isAlwaysGenuine) AcnhTagTone.Positive else AcnhTagTone.Caution,
                    large = true,
                )
            }

            if (!artwork.isAlwaysGenuine && artwork.fakeIcon != null) {
                SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                    SegmentedButton(
                        selected = !showFake,
                        onClick = { showFake = false },
                        shape = SegmentedButtonDefaults.itemShape(0, 2),
                        label = { Text("正品外观") },
                    )
                    SegmentedButton(
                        selected = showFake,
                        onClick = { showFake = true },
                        shape = SegmentedButtonDefaults.itemShape(1, 2),
                        label = { Text("赝品对比") },
                    )
                }
            }

            val mainImage = if (showFake) artwork.fakeIcon ?: artwork.icon else artwork.icon
            val detailImage = if (showFake) artwork.fakeDetailIcon else artwork.detailIcon

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .height(172.dp),
                    shape = MaterialTheme.shapes.large,
                    color = MaterialTheme.colorScheme.surfaceContainer,
                ) {
                    AcnhAssetImage(
                        assetPath = mainImage,
                        contentDescription = artwork.name,
                        modifier = Modifier.padding(12.dp),
                    )
                }

                if (detailImage != null) {
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .height(172.dp),
                        shape = MaterialTheme.shapes.large,
                        color = MaterialTheme.colorScheme.surfaceContainer,
                    ) {
                        Column(
                            modifier = Modifier.padding(10.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            AcnhAssetImage(
                                assetPath = detailImage,
                                contentDescription = "${artwork.name} 细节",
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxWidth(),
                            )
                            Text(
                                text = "细节局部",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            }

            Surface(
                shape = MaterialTheme.shapes.medium,
                color = if (artwork.isAlwaysGenuine) {
                    MaterialTheme.colorScheme.primaryContainer
                } else {
                    MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.55f)
                },
                border = if (artwork.isAlwaysGenuine) {
                    null
                } else {
                    BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.28f))
                },
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    val clueTextColor = if (artwork.isAlwaysGenuine) {
                        MaterialTheme.colorScheme.onPrimaryContainer
                    } else {
                        MaterialTheme.colorScheme.onSurface
                    }
                    Text(
                        text = "真伪鉴别要点",
                        style = MaterialTheme.typography.titleSmall,
                        color = clueTextColor,
                    )
                    Text(
                        text = artwork.forgeryClue ?: "该作品在游戏内不存在赝品，遇到即可放心购买并捐赠",
                        style = MaterialTheme.typography.bodyMedium,
                        color = clueTextColor,
                    )
                    if ((artwork.forgeryVariants ?: 0) > 1) {
                        Text(
                            text = "注：该作品存在 ${artwork.forgeryVariants} 种赝品表现变化",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }

            OutlinedCard(shape = MaterialTheme.shapes.medium) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Text(
                        text = "原作档案",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = listOfNotNull(artwork.originalTitleZh, artwork.originalTitle)
                            .joinToString(" · ")
                            .ifEmpty { "未知" },
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = artwork.artist ?: "作者信息未知",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            DonationActionButton(
                isDonated = isDonated,
                onClick = onToggleDonated,
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun CritterDetailSheet(
    critter: Critter,
    scientificName: String?,
    hemisphere: Hemisphere,
    currentMonth: Int,
    currentHour: Int,
    isDonated: Boolean,
    onToggleDonated: () -> Unit,
    onDismiss: () -> Unit,
) {
    val sheetState = rememberAcnhModalSheetState()
    val schedule = CritterSchedule.scheduleFor(critter, hemisphere)
    val availableNow = CritterSchedule.isActive(critter, hemisphere, currentMonth, currentHour)
    val kindLabel = when (critter.kind) {
        "fish" -> "鱼类"
        "bug" -> "昆虫"
        "sea" -> "海洋生物"
        else -> critter.kind
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = MaterialTheme.shapes.extraLarge,
        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Surface(
                    shape = MaterialTheme.shapes.large,
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    modifier = Modifier.size(84.dp),
                ) {
                    AcnhAssetImage(
                        assetPath = MuseumViewModel.critterPortraitAsset(critter.id),
                        contentDescription = critter.name,
                        modifier = Modifier.padding(8.dp),
                    )
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Text(
                            text = critter.name,
                            style = MaterialTheme.typography.headlineSmall,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        if (availableNow) {
                            AcnhStatusTag(
                                text = "此刻可抓",
                                tone = AcnhTagTone.Positive,
                                large = true,
                            )
                        }
                    }
                    Text(
                        text = "$kindLabel · 编号 #${critter.num}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    if (!scientificName.isNullOrBlank()) {
                        Text(
                            text = scientificName,
                            style = MaterialTheme.typography.bodySmall,
                            fontStyle = FontStyle.Italic,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }

            OutlinedCard(shape = MaterialTheme.shapes.medium) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    MetadataLine("出现地点", critter.place ?: "未知")
                    if (critter.sell > 0) {
                        MetadataLine("商店售价", "${formatBells(critter.sell)} 铃钱")
                        when (critter.kind) {
                            "fish" -> MetadataLine("俞司廷收购", "${formatBells((critter.sell * 1.5).toInt())} 铃钱")
                            "bug" -> MetadataLine("龙克斯收购", "${formatBells((critter.sell * 1.5).toInt())} 铃钱")
                        }
                    }
                    if (!critter.weather.isNullOrBlank()) {
                        MetadataLine("天气要求", critter.weather.orEmpty())
                    }
                    if (!critter.shadow.isNullOrBlank()) {
                        MetadataLine("鱼影/体型", critter.shadow.orEmpty())
                    }
                    if (!critter.speed.isNullOrBlank()) {
                        MetadataLine("移动速度", critter.speed.orEmpty())
                    }
                    if (critter.unlock > 0) {
                        MetadataLine("解锁条件", "累计捕获任意同类生物 ${critter.unlock} 只后出现")
                    }
                    MetadataLine(
                        "当前月份时段",
                        schedule.getOrNull(currentMonth - 1)?.takeIf { it.isNotBlank() } ?: "本月不出没",
                    )
                }
            }

            Text(
                text = "出没月份日历 (${if (hemisphere == Hemisphere.North) "北半球" else "南半球"})",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                for (row in 0 until 3) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        for (col in 0 until 4) {
                            val month = row * 4 + col + 1
                            val spec = schedule.getOrNull(month - 1).orEmpty()
                            val active = spec.isNotBlank()
                            val isCurrent = month == currentMonth
                            Surface(
                                modifier = Modifier.weight(1f),
                                shape = MaterialTheme.shapes.small,
                                color = if (active) {
                                    MaterialTheme.colorScheme.primaryContainer
                                } else {
                                    MaterialTheme.colorScheme.surfaceContainer
                                },
                                border = if (isCurrent) {
                                    BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary)
                                } else {
                                    null
                                },
                            ) {
                                Column(
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 8.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(2.dp),
                                ) {
                                    Text(
                                        text = "${month}月",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = if (active) {
                                            MaterialTheme.colorScheme.onPrimaryContainer
                                        } else {
                                            MaterialTheme.colorScheme.onSurfaceVariant
                                        },
                                    )
                                    Text(
                                        text = if (active) spec else "—",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (active) {
                                            MaterialTheme.colorScheme.onPrimaryContainer
                                        } else {
                                            MaterialTheme.colorScheme.onSurfaceVariant
                                        },
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                            }
                        }
                    }
                }
            }

            DonationActionButton(
                isDonated = isDonated,
                onClick = onToggleDonated,
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun FossilDetailSheet(
    fossil: Fossil,
    groupParts: List<Fossil>,
    donatedFossilIds: Set<String>,
    onToggleFossilDonated: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    val sheetState = rememberAcnhModalSheetState()
    val isDonated = fossil.id in donatedFossilIds

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = MaterialTheme.shapes.extraLarge,
        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Surface(
                    shape = MaterialTheme.shapes.large,
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    modifier = Modifier.size(80.dp),
                ) {
                    AcnhAssetImage(
                        assetPath = fossil.icon,
                        contentDescription = fossil.name,
                        modifier = Modifier.padding(10.dp),
                    )
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Text(
                        text = fossil.name,
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    if (!fossil.nameEn.isNullOrBlank()) {
                        Text(
                            text = fossil.nameEn.orEmpty(),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Text(
                        text = "商店售价：${formatBells(fossil.sell)} 铃钱",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
            }

            if (groupParts.size > 1) {
                val donatedInGroup = groupParts.count { it.id in donatedFossilIds }
                Text(
                    text = "所属骨架组 · ${fossil.group} ($donatedInGroup/${groupParts.size})",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                )

                Surface(
                    shape = MaterialTheme.shapes.medium,
                    color = MaterialTheme.colorScheme.surfaceContainer,
                ) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        groupParts.forEachIndexed { index, part ->
                            val partDonated = part.id in donatedFossilIds
                            ListItem(
                                modifier = Modifier.heightIn(min = 56.dp),
                                supportingContent = {
                                    Text(
                                        text = "${formatBells(part.sell)} 铃钱",
                                        style = MaterialTheme.typography.bodySmall,
                                    )
                                },
                                trailingContent = {
                                    FilterChip(
                                        selected = partDonated,
                                        onClick = { onToggleFossilDonated(part.id) },
                                        label = { Text(if (partDonated) "已捐" else "未捐") },
                                        modifier = Modifier.heightIn(min = 48.dp),
                                    )
                                },
                                colors = ListItemDefaults.colors(containerColor = Color.Transparent),
                            ) {
                                Text(
                                    text = part.name,
                                    style = MaterialTheme.typography.titleSmall,
                                )
                            }
                            if (index < groupParts.lastIndex) {
                                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                            }
                        }
                    }
                }
            }

            DonationActionButton(
                isDonated = isDonated,
                onClick = { onToggleFossilDonated(fossil.id) },
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
internal fun CritterScheduleSheet(
    selectedMonth: Int?,
    selectedHour: Int?,
    currentMonth: Int,
    currentHour: Int,
    onSelectMonth: (Int?) -> Unit,
    onSelectHour: (Int?) -> Unit,
    onSelectNow: () -> Unit,
    onDismiss: () -> Unit,
) {
    val sheetState = rememberAcnhModalSheetState()

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = MaterialTheme.shapes.extraLarge,
        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "按出没时段筛选",
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                OutlinedButton(
                    onClick = {
                        onSelectNow()
                        onDismiss()
                    },
                    modifier = Modifier.heightIn(min = 48.dp),
                ) {
                    Text("此刻 (${currentMonth}月 ${currentHour}时)")
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "月份",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                FilterChip(
                    selected = selectedMonth == null,
                    onClick = { onSelectMonth(null) },
                    label = { Text("全年") },
                    modifier = Modifier.heightIn(min = 48.dp),
                )
            }
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                for (row in 0 until 3) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        for (col in 0 until 4) {
                            val month = row * 4 + col + 1
                            ScheduleGridCell(
                                label = "${month}月",
                                selected = selectedMonth == month,
                                onClick = {
                                    onSelectMonth(if (selectedMonth == month) null else month)
                                },
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "小时",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                FilterChip(
                    selected = selectedHour == null,
                    onClick = { onSelectHour(null) },
                    label = { Text("全天") },
                    modifier = Modifier.heightIn(min = 48.dp),
                )
            }
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                for (row in 0 until 4) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        for (col in 0 until 6) {
                            val hour = row * 6 + col
                            ScheduleGridCell(
                                label = hour.toString().padStart(2, '0'),
                                selected = selectedHour == hour,
                                monospace = true,
                                onClick = {
                                    onSelectHour(if (selectedHour == hour) null else hour)
                                },
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }
                }
            }

            Button(
                onClick = onDismiss,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp),
            ) {
                Text("完成")
            }
        }
    }
}

@Composable
private fun ScheduleGridCell(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    monospace: Boolean = false,
) {
    Surface(
        onClick = onClick,
        modifier = modifier.heightIn(min = 48.dp),
        shape = MaterialTheme.shapes.small,
        color = if (selected) {
            MaterialTheme.colorScheme.primaryContainer
        } else {
            MaterialTheme.colorScheme.surfaceContainerHigh
        },
        border = if (selected) {
            BorderStroke(1.dp, MaterialTheme.colorScheme.primary)
        } else {
            null
        },
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                fontFamily = if (monospace) FontFamily.Monospace else FontFamily.Default,
                color = if (selected) {
                    MaterialTheme.colorScheme.onPrimaryContainer
                } else {
                    MaterialTheme.colorScheme.onSurface
                },
                textAlign = TextAlign.Center,
                maxLines = 1,
            )
        }
    }
}

@Composable
private fun MetadataLine(
    label: String,
    value: String,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Top,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.width(12.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface,
            fontWeight = FontWeight.Medium,
        )
    }
}

@Composable
private fun DonationActionButton(
    isDonated: Boolean,
    onClick: () -> Unit,
) {
    if (isDonated) {
        FilledTonalButton(
            onClick = onClick,
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp),
        ) {
            Icon(
                imageVector = AcnhIcons.Check,
                contentDescription = null,
                modifier = Modifier.size(18.dp),
            )
            Spacer(Modifier.width(8.dp))
            Text("已捐赠到博物馆（点击取消）")
        }
    } else {
        Button(
            onClick = onClick,
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp),
        ) {
            Text("标记为已捐赠")
        }
    }
}

internal fun formatBells(amount: Int): String =
    NumberFormat.getIntegerInstance(Locale.US).format(amount)
