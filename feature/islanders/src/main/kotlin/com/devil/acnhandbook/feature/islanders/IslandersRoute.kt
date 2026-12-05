package com.devil.acnhandbook.feature.islanders

import androidx.compose.runtime.Composable
import com.devil.acnhandbook.designsystem.AcnhIcons
import com.devil.acnhandbook.designsystem.PlaceholderScreen

@Composable
fun IslandersRoute() {
    PlaceholderScreen(
        title = "岛民",
        subtitle = "岛民性格筛选、固定 NPC 解锁流程、节日日历、委托清单与生日记录。",
        icon = AcnhIcons.Islanders,
        badgeText = "M5 计划功能",
        highlights = listOf("417 位岛民", "52 位固定 NPC", "19 位历代 NPC"),
    )
}
