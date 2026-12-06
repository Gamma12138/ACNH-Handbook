package com.devil.acnhandbook

import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.devil.acnhandbook.designsystem.AcnhProgressBar
import com.devil.acnhandbook.designsystem.rememberAcnhModalSheetState
import com.devil.acnhandbook.domain.save.Hemisphere
import com.devil.acnhandbook.navigation.AcnhDestination
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HelpBottomSheet(
    destination: AcnhDestination,
    sourceCommit: String,
    onDismiss: () -> Unit,
) {
    val sheetState = rememberAcnhModalSheetState()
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
                            supportingContent = {
                                Text(
                                    text = tip.body,
                                    style = MaterialTheme.typography.bodyMedium,
                                )
                            },
                            colors = ListItemDefaults.colors(containerColor = Color.Transparent),
                        ) {
                            Text(
                                text = tip.heading,
                                style = MaterialTheme.typography.titleSmall,
                            )
                        }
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

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ArchiveBottomSheet(
    summary: ArchiveSummaryUiState,
    feedback: BackupFeedback?,
    coroutineScope: CoroutineScope,
    onPrepareExport: suspend (BackupModule) -> String?,
    onReportExport: (Boolean, BackupModule, String?) -> Unit,
    onImportJson: (BackupModule, String) -> Unit,
    onBuildShareText: () -> String,
    onDismiss: () -> Unit,
) {
    val sheetState = rememberAcnhModalSheetState()
    val context = LocalContext.current
    var selectedModule by remember { mutableStateOf(BackupModule.Museum) }
    var pendingExportJson by remember { mutableStateOf<String?>(null) }

    val exportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json"),
    ) { uri ->
        val json = pendingExportJson
        pendingExportJson = null
        if (uri == null || json == null) return@rememberLauncherForActivityResult
        runCatching {
            context.contentResolver.openOutputStream(uri)?.bufferedWriter()?.use { writer ->
                writer.write(json)
            } ?: error("无法写入目标文件")
        }.onSuccess {
            onReportExport(true, selectedModule, null)
        }.onFailure { err ->
            onReportExport(false, selectedModule, err.message)
        }
    }

    val importLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument(),
    ) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        runCatching {
            context.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() }
                ?: error("无法读取所选文件")
        }.onSuccess { raw ->
            onImportJson(selectedModule, raw)
        }.onFailure { err ->
            onReportExport(false, selectedModule, err.message)
        }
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
                .padding(bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Text(
                text = "存档与备份概览",
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = "本地进度保存于 DataStore，支持通过系统文件选择器导出或恢复与网页版互通的 JSON 备份",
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
                color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Text(
                        text = "网页版 JSON 备份导入导出",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                    )
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        BackupModule.entries.forEach { module ->
                            FilterChip(
                                selected = selectedModule == module,
                                onClick = { selectedModule = module },
                                label = { Text(module.label) },
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Button(
                            onClick = {
                                coroutineScope.launch {
                                    val json = onPrepareExport(selectedModule)
                                    if (json != null) {
                                        pendingExportJson = json
                                        exportLauncher.launch(selectedModule.defaultFileName)
                                    }
                                }
                            },
                            modifier = Modifier.weight(1f).heightIn(min = 48.dp),
                        ) {
                            Text("导出 JSON")
                        }
                        OutlinedButton(
                            onClick = {
                                importLauncher.launch(arrayOf("application/json", "text/plain", "*/*"))
                            },
                            modifier = Modifier.weight(1f).heightIn(min = 48.dp),
                        ) {
                            Text("导入恢复")
                        }
                    }

                    TextButton(
                        onClick = {
                            val sendIntent = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(Intent.EXTRA_TEXT, onBuildShareText())
                            }
                            context.startActivity(Intent.createChooser(sendIntent, "分享小岛图鉴进度"))
                        },
                        modifier = Modifier.align(Alignment.End),
                    ) {
                        Text("分享小岛进度摘要")
                    }

                    AnimatedVisibility(visible = feedback != null) {
                        feedback?.let { fb ->
                            Surface(
                                shape = MaterialTheme.shapes.small,
                                color = if (fb.isError) {
                                    MaterialTheme.colorScheme.errorContainer
                                } else {
                                    MaterialTheme.colorScheme.primaryContainer
                                },
                            ) {
                                Text(
                                    text = fb.message,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = if (fb.isError) {
                                        MaterialTheme.colorScheme.onErrorContainer
                                    } else {
                                        MaterialTheme.colorScheme.onPrimaryContainer
                                    },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(10.dp),
                                )
                            }
                        }
                    }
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
        AcnhProgressBar(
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
        summary = "涵盖动森全部 8 个花种的培育路线、商店种子基因与孟德尔双亲配种概率计算器",
        tips = listOf(
            HelpTip("培育路线", "选择目标花色即可查看从商店种子出发的逐代杂交路径与每步概率，点击“试算此步”可直接带入计算器"),
            HelpTip("配种计算", "点击亲本卡片弹出选择面板，可选商店种子、已育出的中间代数或“未知来源”；未知来源会计算最小到最大概率区间"),
            HelpTip("培育指南", "收录种子袋基因、Aa × Aa 遗传方格、成对隔离种植、克隆区分与概率读法说明"),
        ),
    )
    AcnhDestination.Museum -> HelpContent(
        title = "博物馆收集帮助",
        summary = "包含 43 件艺术品真伪对照、200 种生物出没时段筛选与 73 件化石图鉴管理",
        tips = listOf(
            HelpTip("艺术品真伪", "点击任意名画或雕塑可切换正品与赝品对比图、放大局部线索并标记捐赠状态"),
            HelpTip("生物出没", "右上角地球图标支持全局切换北半球 / 南半球；支持“此刻可抓”、自定义月份小时筛选与下月离开提醒"),
            HelpTip("化石收藏", "支持按图鉴顺序或售价排序，查看完整恐龙骨架组合部件"),
        ),
    )
    AcnhDestination.Islanders -> HelpContent(
        title = "岛民与活动帮助",
        summary = "涵盖 417 位岛民、52 位 NPC、19 位非常驻 NPC 档案、好感与解锁流程、节日日历与生日记录",
        tips = listOf(
            HelpTip("独立进度", "岛民、NPC（46 位含照片）与 15 位可通过 amiibo 邀请的非常驻 NPC 分开记录“相遇”与“照片”，互不干扰"),
            HelpTip("好感与解锁", "流程页提供 0–255 好感度与照片判定概率模拟器，以及本体、免费更新与 DLC 解锁路线"),
            HelpTip("日历与生日", "支持按所在半球与农历/复活节算法自动换算节日排期，并支持记录你的小岛生日倒计时"),
        ),
    )
    AcnhDestination.Songs -> HelpContent(
        title = "K.K. 唱片帮助",
        summary = "收录 107 张 K.K. 唱片图鉴、旋转黑胶唱盘详情与已拥有收集管理",
        tips = listOf(
            HelpTip("筛选与试看", "支持搜索名称、切换已拥有/未拥有、按时长排序，以及“随机金曲”抽取未收集唱片"),
            HelpTip("岛民偏好", "点击任意唱片打开黑胶唱盘详情，可查看最喜欢这首歌的岛民名单并一键标记拥有"),
        ),
    )
    AcnhDestination.Cooking -> HelpContent(
        title = "料理与食材帮助",
        summary = "收录 141 道料理食谱、42 种分类食材图鉴与冰箱现有食材反查匹配",
        tips = listOf(
            HelpTip("批量换算", "点击任意料理卡片可打开食材清单，并支持 1–20 份批量加减换算总售价与用料"),
            HelpTip("冰箱反查", "在“冰箱反查”页勾选手头食材，即可立刻算出“材料齐备可制作”和“仅差 1 种材料”的料理"),
        ),
    )
}
