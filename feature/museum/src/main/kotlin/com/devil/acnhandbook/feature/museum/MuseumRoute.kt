package com.devil.acnhandbook.feature.museum

import androidx.compose.runtime.Composable
import com.devil.acnhandbook.designsystem.AcnhIcons
import com.devil.acnhandbook.designsystem.PlaceholderScreen

@Composable
fun MuseumRoute() {
    PlaceholderScreen(
        title = "博物馆",
        subtitle = "艺术品真伪对照、生物出没时段与化石图鉴，支持南北半球切换与捐赠进度记录。",
        icon = AcnhIcons.Museum,
        badgeText = "M4 计划功能",
        highlights = listOf("43 件艺术品", "200 种生物", "73 件化石"),
    )
}
