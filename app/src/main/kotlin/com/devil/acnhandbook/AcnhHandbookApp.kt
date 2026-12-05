package com.devil.acnhandbook

import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteScaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.res.stringResource
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.devil.acnhandbook.feature.cooking.CookingRoute
import com.devil.acnhandbook.feature.flowers.FlowersRoute
import com.devil.acnhandbook.feature.islanders.IslandersRoute
import com.devil.acnhandbook.feature.museum.MuseumRoute
import com.devil.acnhandbook.feature.songs.SongsRoute
import com.devil.acnhandbook.navigation.AcnhDestination

@Composable
fun AcnhHandbookApp() {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val current = AcnhDestination.entries.firstOrNull { it.route == currentRoute }
        ?: AcnhDestination.Flowers

    NavigationSuiteScaffold(
        navigationSuiteItems = {
            AcnhDestination.entries.forEach { destination ->
                item(
                    selected = current == destination,
                    onClick = { navController.navigateToTopLevel(destination) },
                    icon = { Icon(destination.icon, contentDescription = null) },
                    label = { Text(stringResource(destination.labelRes)) },
                )
            }
        },
    ) {
        NavHost(
            navController = navController,
            startDestination = AcnhDestination.Flowers.route,
        ) {
            composable(AcnhDestination.Flowers.route) { FlowersRoute() }
            composable(AcnhDestination.Museum.route) { MuseumRoute() }
            composable(AcnhDestination.Islanders.route) { IslandersRoute() }
            composable(AcnhDestination.Songs.route) { SongsRoute() }
            composable(AcnhDestination.Cooking.route) { CookingRoute() }
        }
    }
}

private fun androidx.navigation.NavHostController.navigateToTopLevel(destination: AcnhDestination) {
    navigate(destination.route) {
        popUpTo(graph.findStartDestination().id) { saveState = true }
        launchSingleTop = true
        restoreState = true
    }
}
