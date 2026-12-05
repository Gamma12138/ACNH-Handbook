package com.devil.acnhandbook.navigation

import androidx.annotation.StringRes
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.Star
import androidx.compose.ui.graphics.vector.ImageVector
import com.devil.acnhandbook.R

/**
 * The five top level destinations. Each feature module renders its own content, the app module only
 * owns the destination table and the navigation shell.
 */
enum class AcnhDestination(
    val route: String,
    @param:StringRes val labelRes: Int,
    val icon: ImageVector,
) {
    Flowers("flowers", R.string.nav_flowers, Icons.Filled.Home),
    Museum("museum", R.string.nav_museum, Icons.AutoMirrored.Filled.List),
    Islanders("islanders", R.string.nav_islanders, Icons.Filled.Menu),
    Songs("songs", R.string.nav_songs, Icons.Filled.Star),
    Cooking("cooking", R.string.nav_cooking, Icons.Filled.ShoppingCart),
}
