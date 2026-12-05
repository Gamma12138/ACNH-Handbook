package com.devil.acnhandbook.feature.songs

import androidx.compose.runtime.Composable
import com.devil.acnhandbook.designsystem.AcnhIcons
import com.devil.acnhandbook.designsystem.PlaceholderScreen

@Composable
fun SongsRoute() {
    PlaceholderScreen(
        title = "唱片",
        subtitle = "K.K. 唱片全集浏览、搜索与已拥有收藏状态管理。",
        icon = AcnhIcons.Songs,
        badgeText = "M6 计划功能",
        highlights = listOf("107 张 K.K. 唱片", "已拥有统计", "网页存档互通"),
    )
}
