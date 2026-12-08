package com.devil.acnhandbook.navigation

import androidx.annotation.StringRes
import androidx.compose.ui.graphics.vector.ImageVector
import com.devil.acnhandbook.R
import com.devil.acnhandbook.designsystem.AcnhIcons

/**
 * The five top level destinations. Each feature module renders its own content; the app module
 * owns only the destination table, adaptive navigation shell, and shared top-bar sheets.
 */
enum class AcnhDestination(
    val route: String,
    @param:StringRes val labelRes: Int,
    val icon: ImageVector,
) {
    Flowers("flowers", R.string.nav_flowers, AcnhIcons.Flower),
    Museum("museum", R.string.nav_museum, AcnhIcons.Museum),
    Islanders("islanders", R.string.nav_islanders, AcnhIcons.IslandLeaf),
    Songs("songs", R.string.nav_songs, AcnhIcons.Songs),
    Cooking("cooking", R.string.nav_cooking, AcnhIcons.Cooking),
}
