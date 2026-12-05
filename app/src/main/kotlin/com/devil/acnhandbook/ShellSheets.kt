package com.devil.acnhandbook

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.devil.acnhandbook.domain.save.Hemisphere
import com.devil.acnhandbook.navigation.AcnhDestination

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HelpBottomSheet(
    destination: AcnhDestination,
    sourceCommit: String,
    onDismiss: () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val content = helpContentFor(destination)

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
                .padding(bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Text(
                text = content.title,
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = content.summary,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            Surface(
                shape = MaterialTheme.shapes.medium,
                color = MaterialTheme.colorScheme.surfaceContainer,
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    content.tips.forEachIndexed { index, tip ->
                        ListItem(
                            headlineContent = {
                                Text(
                                    text = tip.heading,
                                    style = MaterialTheme.typography.titleSmall,
                                )
                            },
                            supportingContent = {
                                Text(
                                    text = tip.body,
                                    style = MaterialTheme.typography.bodyMedium,
                                )
                            },
                            colors = ListItemDefaults.colors(containerColor = Color.Transparent),
                        )
                        if (index < content.tips.lastIndex) {
                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                        }
                    }
                }
            }

            Text(
                text = "离线数据快照：$sourceCommit · 全本地运行，无需网络权限",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ArchiveBottomSheet(
    summary: ArchiveSummaryUiState,
    onDismiss: () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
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
                .padding(bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Text(
                text = "存档与备份概览",
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = "当前设备进度保存在本地 DataStore，JSON 结构与网页版手册完全兼容。",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            Surface(
                shape = MaterialTheme.shapes.medium,
                color = MaterialTheme.colorScheme.surfaceContainer,
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    ProgressRow(
                        label = "博物馆收集 (${if (summary.hemisphere == Hemisphere.North) "北半球" else "南半球"})",
                        current = summary.museumDonatedCount,
                        total = summary.museumTotalCount,
                        detail = "生物 ${summary.crittersDonated}/${summary.crittersTotal} · 艺术品 ${summary.artworksDonated}/${summary.artworksTotal} · 化石 ${summary.fossilsDonated}/${summary.fossilsTotal}",
                    )
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    ProgressRow(
                        label = "K.K. 唱片",
                        current = summary.songsOwned,
                        total = summary.songsTotal,
                    )
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    ProgressRow(
                        label = "岛民档案",
                        current = summary.villagersMet,
                        total = summary.villagersTotal,
                        detail = "已相遇 ${summary.villagersMet}/${summary.villagersTotal} · 已获照片 ${summary.villagerPhotos}/${summary.villagersTotal}",
                    )
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "玩家生日",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            text = summary.birthday?.let { "${it.month} 月 ${it.day} 日" } ?: "未设置",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }

            Surface(
                shape = MaterialTheme.shapes.medium,
                color = MaterialTheme.colorScheme.secondaryContainer,
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Text(
                        text = "网页版存档迁移",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                    )
                    Text(
                        text = "完整的 SAF 文件导出/导入与校验预览界面将在 M8 统一备份里程碑上线；当前已接通四类存档协议校验与本地持久化。",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                    )
                }
            }
            Spacer(Modifier.height(4.dp))
        }
    }
}

@Composable
private fun ProgressRow(
    label: String,
    current: Int,
    total: Int,
    detail: String? = null,
) {
    val progress = if (total > 0) current.toFloat() / total.toFloat() else 0f
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = "$current / $total",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary,
            )
        }
        LinearProgressIndicator(
            progress = { progress.coerceIn(0f, 1f) },
            modifier = Modifier.fillMaxWidth(),
        )
        if (detail != null) {
            Text(
                text = detail,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

private data class HelpTip(val heading: String, val body: String)
private data class HelpContent(
    val title: String,
    val summary: String,
    val tips: List<HelpTip>,
)

private fun helpContentFor(destination: AcnhDestination): HelpContent = when (destination) {
    AcnhDestination.Flowers -> HelpContent(
        title = "花卉培育与配种帮助",
        summary = "涵盖动森全部 8 个花种的培育路线、商店种子基因与孟德尔双亲配种概率计算器。",
        tips = listOf(
            HelpTip("培育路线", "选择目标花色即可查看从商店种子出发的逐代杂交路径与每步概率，点击任意步骤可直接带入计算器试算。"),
            HelpTip("配种计算器", "点击亲本卡片弹出选择面板，可选商店种子、已育出的中间代数或“未知来源”；未知来源会自动给出最小到最大概率区间。"),
            HelpTip("培育指南", "包含 5×5 / 3×3 棋盘格布局、浇水倍率与克隆隔离要点；金玫瑰需用金水壶浇黑玫瑰获得。"),
        ),
    )
    AcnhDestination.Museum -> HelpContent(
        title = "博物馆收集帮助",
        summary = "将在 M4 上线艺术品真伪对照、200 种生物出没时间/地点筛选与 73 件化石图鉴。",
        tips = listOf(
            HelpTip("半球切换", "生物图鉴支持北半球与南半球切换，设置会同步写入博物馆存档。"),
            HelpTip("捐赠统计", "艺术品、生物与化石共享同一份博物馆 v3 存档结构。"),
        ),
    )
    AcnhDestination.Islanders -> HelpContent(
        title = "岛民与活动帮助",
        summary = "将在 M5 上线 417 位岛民、52 位固定 NPC、解锁流程、节日日历与生日记录。",
        tips = listOf(
            HelpTip("独立进度", "岛民、固定 NPC 与历代 NPC 档案分开记录“相遇”与“照片”，互不干扰。"),
            HelpTip("农历与节日", "支持南北半球季节节日与复活节/农历日期推算。"),
        ),
    )
    AcnhDestination.Songs -> HelpContent(
        title = "K.K. 唱片帮助",
        summary = "将在 M6 上线 107 张 K.K. 唱片图鉴与已拥有状态管理。",
        tips = listOf(
            HelpTip("筛选收藏", "支持按名称检索以及“已拥有 / 未拥有”筛选。"),
            HelpTip("网页兼容", "唱片 v1 存档可与网页端直接互相导入导出。"),
        ),
    )
    AcnhDestination.Cooking -> HelpContent(
        title = "料理与食材帮助",
        summary = "将在 M7 上线 141 道料理、42 种食材与 23 种植物原料查询。",
        tips = listOf(
            HelpTip("配方筛选", "支持按料理分类、所需食材筛选以及售价/回复量排序。"),
            HelpTip("植物原料", "可查看农作物种植与果树、蘑菇等采集来源。"),
        ),
    )
}
