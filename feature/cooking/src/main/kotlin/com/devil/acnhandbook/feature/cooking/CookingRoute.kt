package com.devil.acnhandbook.feature.cooking

import androidx.compose.runtime.Composable
import com.devil.acnhandbook.designsystem.AcnhIcons
import com.devil.acnhandbook.designsystem.PlaceholderScreen

@Composable
fun CookingRoute() {
    PlaceholderScreen(
        title = "料理",
        subtitle = "料理配方筛选、材料用量明细与种植食材图鉴。",
        icon = AcnhIcons.Cooking,
        badgeText = "M7 计划功能",
        highlights = listOf("141 道料理", "42 种食材", "23 种植物原料"),
    )
}
