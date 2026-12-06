package com.devil.acnhandbook

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.devil.acnhandbook.designsystem.rememberAcnhModalSheetState
import com.devil.acnhandbook.navigation.AcnhDestination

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
            HelpTip("生物出没", "可在右上角设置页全局切换北半球 / 南半球；支持“此刻可抓”、自定义月份小时筛选与下月离开提醒"),
            HelpTip("化石收藏", "支持按图鉴顺序或售价排序，查看完整恐龙骨架组合部件"),
        ),
    )
    AcnhDestination.Islanders -> HelpContent(
        title = "岛民与活动帮助",
        summary = "涵盖 417 位岛民、52 位 NPC、19 位非常驻 NPC 档案、好感与解锁流程、节日日历与生日记录",
        tips = listOf(
            HelpTip("独立进度", "岛民、NPC（46 位含照片）与 15 位可通过 amiibo 邀请的非常驻 NPC 分开记录“相遇”与“照片”，互不干扰"),
            HelpTip("好感与解锁", "流程页提供 0–255 好感度与照片判定概率模拟器，以及本体、免费更新与 DLC 解锁路线"),
            HelpTip("日历与生日", "支持按所在半球与农历/复活节算法自动换算节日排期；在设置中记录生日后可查看倒计时与同天岛民"),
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
