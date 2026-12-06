package com.devil.acnhandbook

import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteScaffold
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteType
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.devil.acnhandbook.designsystem.AcnhHemisphereToggleButton
import com.devil.acnhandbook.designsystem.AcnhIcons
import com.devil.acnhandbook.designsystem.rememberAcnhAdaptiveLayout
import com.devil.acnhandbook.domain.save.Hemisphere
import com.devil.acnhandbook.feature.cooking.CookingRoute
import com.devil.acnhandbook.feature.flowers.FlowersRoute
import com.devil.acnhandbook.feature.islanders.IslandersRoute
import com.devil.acnhandbook.feature.museum.MuseumRoute
import com.devil.acnhandbook.feature.songs.SongsRoute
import com.devil.acnhandbook.navigation.AcnhDestination

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AcnhHandbookApp(
    shellViewModel: AppShellViewModel = hiltViewModel(),
) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val current = AcnhDestination.entries.firstOrNull { it.route == currentRoute }
        ?: AcnhDestination.Flowers
    val adaptiveLayout = rememberAcnhAdaptiveLayout()
    val archiveSummary by shellViewModel.archiveSummary.collectAsStateWithLifecycle()
    val backupFeedback by shellViewModel.backupFeedback.collectAsStateWithLifecycle()
    val haptic = LocalHapticFeedback.current
    val coroutineScope = rememberCoroutineScope()

    var showHelpSheet by rememberSaveable { mutableStateOf(false) }
    var showArchiveSheet by rememberSaveable { mutableStateOf(false) }

    val scaffoldInsets = if (adaptiveLayout.navigationSuiteType == NavigationSuiteType.NavigationBar) {
        WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal + WindowInsetsSides.Top)
    } else {
        WindowInsets.safeDrawing.only(
            WindowInsetsSides.End + WindowInsetsSides.Top + WindowInsetsSides.Bottom,
        )
    }

    NavigationSuiteScaffold(
        layoutType = adaptiveLayout.navigationSuiteType,
        navigationSuiteItems = {
            AcnhDestination.entries.forEach { destination ->
                item(
                    selected = current == destination,
                    onClick = {
                        if (current != destination) {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            navController.navigateToTopLevel(destination)
                        }
                    },
                    icon = {
                        Icon(
                            imageVector = destination.icon,
                            contentDescription = stringResource(destination.labelRes),
                        )
                    },
                    label = { Text(stringResource(destination.labelRes)) },
                )
            }
        },
    ) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = {
                        Text(
                            text = stringResource(current.labelRes),
                            style = MaterialTheme.typography.titleLarge,
                        )
                    },
                    expandedHeight = if (adaptiveLayout.isCompactHeight) {
                        48.dp
                    } else {
                        TopAppBarDefaults.TopAppBarExpandedHeight
                    },
                    actions = {
                        IconButton(onClick = { showHelpSheet = true }) {
                            Icon(
                                imageVector = AcnhIcons.Help,
                                contentDescription = stringResource(R.string.action_help),
                            )
                        }
                        AcnhHemisphereToggleButton(
                            isNorth = archiveSummary.hemisphere == Hemisphere.North,
                            onToggle = {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                shellViewModel.toggleHemisphere()
                            },
                        )
                        IconButton(onClick = { showArchiveSheet = true }) {
                            Icon(
                                imageVector = AcnhIcons.Archive,
                                contentDescription = stringResource(R.string.action_archive),
                            )
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.surface,
                        titleContentColor = MaterialTheme.colorScheme.onSurface,
                        actionIconContentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    ),
                )
            },
            contentWindowInsets = scaffoldInsets,
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
            ) {
                NavHost(
                    navController = navController,
                    startDestination = AcnhDestination.Flowers.route,
                    enterTransition = { fadeIn(animationSpec = tween(90)) },
                    exitTransition = { fadeOut(animationSpec = tween(60)) },
                ) {
                    composable(AcnhDestination.Flowers.route) { FlowersRoute() }
                    composable(AcnhDestination.Museum.route) { MuseumRoute() }
                    composable(AcnhDestination.Islanders.route) { IslandersRoute() }
                    composable(AcnhDestination.Songs.route) { SongsRoute() }
                    composable(AcnhDestination.Cooking.route) { CookingRoute() }
                }
            }
        }
    }

    if (showHelpSheet) {
        HelpBottomSheet(
            destination = current,
            sourceCommit = archiveSummary.sourceCommit,
            onDismiss = { showHelpSheet = false },
        )
    }

    if (showArchiveSheet) {
        ArchiveBottomSheet(
            summary = archiveSummary,
            feedback = backupFeedback,
            coroutineScope = coroutineScope,
            onPrepareExport = shellViewModel::prepareExportJson,
            onReportExport = shellViewModel::reportExportResult,
            onImportJson = shellViewModel::importModuleJson,
            onBuildShareText = { shellViewModel.formatShareSummary(archiveSummary) },
            onDismiss = {
                shellViewModel.clearBackupFeedback()
                showArchiveSheet = false
            },
        )
    }
}

private fun NavHostController.navigateToTopLevel(destination: AcnhDestination) {
    navigate(destination.route) {
        popUpTo(graph.findStartDestination().id) { saveState = true }
        launchSingleTop = true
        restoreState = true
    }
}
