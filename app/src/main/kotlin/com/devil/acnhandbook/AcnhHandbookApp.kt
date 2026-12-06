package com.devil.acnhandbook

import androidx.activity.BackEventCompat
import androidx.activity.compose.PredictiveBackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteScaffold
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteType
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.isTraversalGroup
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.devil.acnhandbook.designsystem.AcnhIcons
import com.devil.acnhandbook.designsystem.rememberAcnhAdaptiveLayout
import com.devil.acnhandbook.feature.cooking.CookingRoute
import com.devil.acnhandbook.feature.flowers.FlowersRoute
import com.devil.acnhandbook.feature.islanders.IslandersRoute
import com.devil.acnhandbook.feature.museum.MuseumRoute
import com.devil.acnhandbook.feature.songs.SongsRoute
import com.devil.acnhandbook.navigation.AcnhDestination
import kotlinx.coroutines.CancellationException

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
    val themeColorMode by shellViewModel.themeColorMode.collectAsStateWithLifecycle()
    val appDesignStyle by shellViewModel.appDesignStyle.collectAsStateWithLifecycle()
    val haptic = LocalHapticFeedback.current

    var showHelpSheet by rememberSaveable { mutableStateOf(false) }
    var showSettingsPage by rememberSaveable { mutableStateOf(false) }

    val settingsReveal = remember { Animatable(if (showSettingsPage) 1f else 0f) }
    val predictiveBackProgress = remember { Animatable(0f) }
    var backSwipeEdge by remember { mutableIntStateOf(BackEventCompat.EDGE_LEFT) }
    val showSettingsOverlay by remember {
        derivedStateOf { showSettingsPage || settingsReveal.value > 0.001f }
    }

    LaunchedEffect(showSettingsPage) {
        if (showSettingsPage) {
            predictiveBackProgress.snapTo(0f)
            settingsReveal.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 260, easing = FastOutSlowInEasing),
            )
        } else {
            settingsReveal.animateTo(
                targetValue = 0f,
                animationSpec = tween(durationMillis = 220, easing = FastOutSlowInEasing),
            )
            predictiveBackProgress.snapTo(0f)
        }
    }

    val openSettings = {
        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        backSwipeEdge = BackEventCompat.EDGE_LEFT
        showSettingsPage = true
    }

    val closeSettings = {
        shellViewModel.clearBackupFeedback()
        showSettingsPage = false
    }

    val scaffoldInsets = if (adaptiveLayout.navigationSuiteType == NavigationSuiteType.NavigationBar) {
        WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal + WindowInsetsSides.Top)
    } else {
        WindowInsets.safeDrawing.only(
            WindowInsetsSides.End + WindowInsetsSides.Top + WindowInsetsSides.Bottom,
        )
    }

    val topBarExpandedHeight = if (adaptiveLayout.isCompactHeight) {
        48.dp
    } else {
        TopAppBarDefaults.TopAppBarExpandedHeight
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .then(if (showSettingsPage) Modifier.clearAndSetSemantics {} else Modifier),
        ) {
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
                            expandedHeight = topBarExpandedHeight,
                            actions = {
                                IconButton(onClick = { showHelpSheet = true }) {
                                    Icon(
                                        imageVector = AcnhIcons.Help,
                                        contentDescription = stringResource(R.string.action_help),
                                    )
                                }
                                IconButton(onClick = openSettings) {
                                    Icon(
                                        imageVector = AcnhIcons.Settings,
                                        contentDescription = stringResource(R.string.action_settings),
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
                            composable(AcnhDestination.Islanders.route) {
                                IslandersRoute(onOpenSettings = openSettings)
                            }
                            composable(AcnhDestination.Songs.route) { SongsRoute() }
                            composable(AcnhDestination.Cooking.route) { CookingRoute() }
                        }
                    }
                }
            }
        }

        if (showSettingsOverlay) {
            PredictiveBackHandler(enabled = showSettingsPage) { progressFlow ->
                try {
                    progressFlow.collect { backEvent ->
                        backSwipeEdge = backEvent.swipeEdge
                        predictiveBackProgress.snapTo(backEvent.progress.coerceIn(0f, 1f))
                    }
                    closeSettings()
                } catch (_: CancellationException) {
                    predictiveBackProgress.animateTo(
                        targetValue = 0f,
                        animationSpec = spring(
                            dampingRatio = Spring.DampingRatioNoBouncy,
                            stiffness = Spring.StiffnessMedium,
                        ),
                    )
                }
            }

            // Scrim behind Settings clearly separates the foreground card from the underlying tab during swipe.
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .drawBehind {
                        val reveal = settingsReveal.value
                        val predictive = predictiveBackProgress.value
                        drawRect(Color.Black.copy(alpha = 0.24f * reveal * (1f - predictive * 0.55f)))
                    },
            )

            Surface(
                color = MaterialTheme.colorScheme.background,
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        val reveal = settingsReveal.value
                        val predictive = predictiveBackProgress.value
                        val isLeftEdge = backSwipeEdge == BackEventCompat.EDGE_LEFT
                        val cornerPx = (40f * predictive).coerceAtMost(32f).dp.toPx()
                        shape = RoundedCornerShape(cornerPx)
                        clip = true
                        shadowElevation = if (predictive > 0f) 16.dp.toPx() else 0f
                        val predictiveScale = 1f - 0.11f * predictive
                        scaleX = predictiveScale
                        scaleY = predictiveScale
                        transformOrigin = TransformOrigin(
                            pivotFractionX = if (isLeftEdge) 0.72f else 0.28f,
                            pivotFractionY = 0.5f,
                        )
                        val exitSlide = (1f - reveal) * size.width * 0.35f * if (isLeftEdge) 1f else -1f
                        val gestureShift = predictive * 96.dp.toPx() * if (isLeftEdge) 1f else -1f
                        translationX = exitSlide + gestureShift
                        alpha = reveal.coerceIn(0f, 1f)
                    }
                    .semantics { isTraversalGroup = true }
                    .pointerInput(Unit) {
                        detectTapGestures {}
                    },
            ) {
                Scaffold(
                    topBar = {
                        TopAppBar(
                            title = {
                                Text(
                                    text = stringResource(R.string.action_settings),
                                    style = MaterialTheme.typography.titleLarge,
                                )
                            },
                            navigationIcon = {
                                IconButton(
                                    onClick = {
                                        backSwipeEdge = BackEventCompat.EDGE_LEFT
                                        closeSettings()
                                    },
                                ) {
                                    Icon(
                                        imageVector = AcnhIcons.ArrowBack,
                                        contentDescription = stringResource(R.string.action_back),
                                    )
                                }
                            },
                            expandedHeight = topBarExpandedHeight,
                            colors = TopAppBarDefaults.topAppBarColors(
                                containerColor = MaterialTheme.colorScheme.surface,
                                titleContentColor = MaterialTheme.colorScheme.onSurface,
                                navigationIconContentColor = MaterialTheme.colorScheme.onSurface,
                            ),
                        )
                    },
                    contentWindowInsets = WindowInsets.safeDrawing,
                ) { settingsPadding ->
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(settingsPadding),
                    ) {
                        SettingsScreen(
                            themeColorMode = themeColorMode,
                            appDesignStyle = appDesignStyle,
                            summary = archiveSummary,
                            feedback = backupFeedback,
                            onSelectThemeColorMode = shellViewModel::setThemeColorMode,
                            onSelectAppDesignStyle = shellViewModel::setAppDesignStyle,
                            onSelectHemisphere = shellViewModel::setHemisphere,
                            onSaveBirthday = shellViewModel::saveBirthday,
                            onClearBirthday = shellViewModel::clearBirthday,
                            onNotifyBirthdayRequiredForExport = shellViewModel::notifyBirthdayRequiredForExport,
                            onExportToUri = shellViewModel::exportToUri,
                            onImportFromUri = shellViewModel::importFromUri,
                            onExportToClipboard = shellViewModel::exportToClipboard,
                            onImportFromRawText = shellViewModel::importFromRawText,
                            onBuildShareText = { shellViewModel.formatShareSummary(archiveSummary) },
                            onResetAllData = shellViewModel::resetAllData,
                        )
                    }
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
}

private fun NavHostController.navigateToTopLevel(destination: AcnhDestination) {
    navigate(destination.route) {
        popUpTo(graph.findStartDestination().id) { saveState = true }
        launchSingleTop = true
        restoreState = true
    }
}
