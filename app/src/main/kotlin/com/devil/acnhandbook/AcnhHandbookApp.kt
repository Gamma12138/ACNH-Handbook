package com.devil.acnhandbook

import com.devil.acnhandbook.feature.cooking.CookingViewModel
import androidx.activity.BackEventCompat
import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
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
import androidx.compose.runtime.movableContentOf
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
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.isTraversalGroup
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected as semanticsSelected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.devil.acnhandbook.designsystem.AcnhIconButton
import com.devil.acnhandbook.designsystem.AcnhIcons
import com.devil.acnhandbook.designsystem.AcnhTestTags
import com.devil.acnhandbook.designsystem.LocalAppDesignStyle
import com.devil.acnhandbook.designsystem.rememberAcnhAdaptiveLayout
import com.devil.acnhandbook.feature.cooking.CookingRoute
import com.devil.acnhandbook.feature.flowers.FlowersRoute
import com.devil.acnhandbook.feature.islanders.IslandersRoute
import com.devil.acnhandbook.feature.museum.MuseumRoute
import com.devil.acnhandbook.feature.songs.SongsRoute
import com.devil.acnhandbook.model.AppDesignStyle
import com.devil.acnhandbook.model.AppLanguage
import com.devil.acnhandbook.navigation.AcnhDestination
import kotlinx.coroutines.CancellationException
import top.yukonga.miuix.kmp.basic.MiuixScrollBehavior
import top.yukonga.miuix.kmp.basic.NavigationBar as MiuixNavigationBar
import top.yukonga.miuix.kmp.basic.NavigationBarDisplayMode
import top.yukonga.miuix.kmp.basic.NavigationBarItem as MiuixNavigationBarItem
import top.yukonga.miuix.kmp.basic.NavigationRail as MiuixNavigationRail
import top.yukonga.miuix.kmp.basic.NavigationRailDisplayMode
import top.yukonga.miuix.kmp.basic.NavigationRailItem as MiuixNavigationRailItem
import top.yukonga.miuix.kmp.basic.Scaffold as MiuixScaffold
import top.yukonga.miuix.kmp.basic.SmallTopAppBar as MiuixSmallTopAppBar
import top.yukonga.miuix.kmp.basic.TopAppBar as MiuixTopAppBar
import top.yukonga.miuix.kmp.theme.MiuixTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AcnhHandbookApp(
    initialOpenToday: Boolean = false,
    onConsumeInitialOpenToday: () -> Unit = {},
    onApplyAppLanguage: (AppLanguage) -> Unit = {},
    shellViewModel: AppShellViewModel = hiltViewModel(),
) {
    val context = LocalContext.current
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val current = when (currentRoute) {
        RELATED_RECIPES -> AcnhDestination.Cooking
        else -> AcnhDestination.entries.firstOrNull { it.route == currentRoute } ?: AcnhDestination.Islanders
    }
    val adaptiveLayout = rememberAcnhAdaptiveLayout()
    val archiveSummary by shellViewModel.archiveSummary.collectAsStateWithLifecycle()
    val backupFeedback by shellViewModel.backupFeedback.collectAsStateWithLifecycle()
    val pendingImport by shellViewModel.pendingImport.collectAsStateWithLifecycle()
    val canUndoImport by shellViewModel.canUndoImport.collectAsStateWithLifecycle()
    val themeColorMode by shellViewModel.themeColorMode.collectAsStateWithLifecycle()
    val appDesignStyle by shellViewModel.appDesignStyle.collectAsStateWithLifecycle()
    val dynamicColor by shellViewModel.dynamicColor.collectAsStateWithLifecycle()
    val appLanguage by shellViewModel.appLanguage.collectAsStateWithLifecycle()
    val islandOrdinance by shellViewModel.islandOrdinance.collectAsStateWithLifecycle()
    val haptic = LocalHapticFeedback.current

    var showHelpSheet by rememberSaveable { mutableStateOf(false) }
    var showSettingsPage by rememberSaveable { mutableStateOf(false) }
    var pendingVillagerId by rememberSaveable { mutableStateOf<String?>(null) }
    var pendingSongQuery by rememberSaveable { mutableStateOf<String?>(null) }
    var pendingOpenToday by rememberSaveable { mutableStateOf(false) }
    var pendingMuseumJump by rememberSaveable { mutableStateOf<String?>(null) }
    var returnDestinationAfterCrossLink by rememberSaveable { mutableStateOf<String?>(null) }

    LaunchedEffect(initialOpenToday) {
        if (initialOpenToday) {
            showSettingsPage = false
            showHelpSheet = false
            pendingOpenToday = true
            navController.navigateToTopLevel(AcnhDestination.Islanders)
            onConsumeInitialOpenToday()
        }
    }

    val settingsListState = rememberLazyListState()
    val settingsReveal = remember { Animatable(if (showSettingsPage) 1f else 0f) }
    val predictiveBackProgress = remember { Animatable(0f) }
    var backSwipeEdge by remember { mutableIntStateOf(BackEventCompat.EDGE_LEFT) }
    val showSettingsOverlay by remember {
        derivedStateOf { showSettingsPage || settingsReveal.value > 0.001f }
    }

    LaunchedEffect(showSettingsPage) {
        if (showSettingsPage) {
            settingsListState.scrollToItem(0)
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

    val returnTargetDestination = remember(returnDestinationAfterCrossLink) {
        AcnhDestination.entries.firstOrNull { it.route == returnDestinationAfterCrossLink }
    }
    BackHandler(
        enabled = returnTargetDestination != null &&
            returnTargetDestination != current &&
            !showSettingsPage &&
            !showHelpSheet,
    ) {
        val target = returnTargetDestination
        returnDestinationAfterCrossLink = null
        if (target != null) {
            navController.navigateToTopLevel(target)
        }
    }

    val openSettings = remember(haptic) {
        {
            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            backSwipeEdge = BackEventCompat.EDGE_LEFT
            showSettingsPage = true
        }
    }

    val closeSettings = remember(shellViewModel) {
        {
            shellViewModel.clearBackupFeedback()
            showSettingsPage = false
        }
    }

    val scaffoldInsets = if (adaptiveLayout.navigationSuiteType == NavigationSuiteType.NavigationBar) {
        WindowInsets.safeDrawing
            .only(WindowInsetsSides.Horizontal + WindowInsetsSides.Top)
            .union(WindowInsets.ime)
    } else {
        WindowInsets.safeDrawing
            .only(WindowInsetsSides.End + WindowInsetsSides.Top + WindowInsetsSides.Bottom)
            .union(WindowInsets.ime)
    }

    val topBarExpandedHeight = if (adaptiveLayout.isCompactHeight) {
        48.dp
    } else {
        TopAppBarDefaults.TopAppBarExpandedHeight
    }

    val isMiuix = LocalAppDesignStyle.current == AppDesignStyle.Miuix
    val navHostContent = remember(navController, openSettings) {
        movableContentOf {
            NavHost(
                navController = navController,
                startDestination = AcnhDestination.Islanders.route,
                enterTransition = { fadeIn(animationSpec = tween(90)) },
                exitTransition = { fadeOut(animationSpec = tween(60)) },
            ) {
                composable(AcnhDestination.Flowers.route) { FlowersRoute() }
                composable(AcnhDestination.Museum.route) {
                    MuseumRoute(
                        pendingCritterJump = pendingMuseumJump,
                        onConsumePendingCritterJump = { pendingMuseumJump = null },
                    )
                }
                composable(AcnhDestination.Islanders.route) {
                    IslandersRoute(
                        onOpenSettings = openSettings,
                        pendingVillagerId = pendingVillagerId,
                        onConsumePendingVillager = { pendingVillagerId = null },
                        onDismissLinkedVillager = {
                            returnDestinationAfterCrossLink = null
                            navController.navigateToTopLevel(AcnhDestination.Songs)
                        },
                        pendingOpenToday = pendingOpenToday,
                        onConsumePendingOpenToday = { pendingOpenToday = false },
                        onOpenFavoriteSong = { songQuery ->
                            pendingSongQuery = songQuery
                            returnDestinationAfterCrossLink = AcnhDestination.Islanders.route
                            navController.navigateToTopLevel(AcnhDestination.Songs)
                        },
                        onOpenMuseumCritters = { kindWire, leavingSoonOnly, missingOnly ->
                            pendingMuseumJump = "${kindWire.orEmpty()}|${if (leavingSoonOnly) 1 else 0}|${if (missingOnly) 1 else 0}"
                            returnDestinationAfterCrossLink = AcnhDestination.Islanders.route
                            navController.navigateToTopLevel(AcnhDestination.Museum)
                        },
                    )
                }
                composable(AcnhDestination.Songs.route) {
                    SongsRoute(
                        pendingSongQuery = pendingSongQuery,
                        onConsumePendingSongQuery = { pendingSongQuery = null },
                        onNavigateToVillager = { villagerId ->
                            pendingVillagerId = villagerId
                            returnDestinationAfterCrossLink = AcnhDestination.Songs.route
                            navController.navigateToTopLevel(AcnhDestination.Islanders)
                        },
                    )
                }
                val openRelated: (String) -> Unit = { ingredient ->
                    navController.navigate("related/${android.net.Uri.encode(ingredient)}")
                }
                composable(AcnhDestination.Cooking.route) {
                    BackHandler(enabled = !showSettingsPage && !showHelpSheet) {
                        navController.navigateToTopLevel(AcnhDestination.Islanders)
                    }
                    CookingRoute(onOpenRelatedRecipes = openRelated)
                }
                composable(RELATED_RECIPES) { CookingRoute(onOpenRelatedRecipes = openRelated) }
            }
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .then(if (showSettingsPage) Modifier.clearAndSetSemantics {} else Modifier),
        ) {
            if (isMiuix) {
                val topBarActions: @Composable androidx.compose.foundation.layout.RowScope.() -> Unit = {
                    val iconTint = MiuixTheme.colorScheme.onBackgroundVariant
                    AcnhIconButton(
                        onClick = { showHelpSheet = true },
                        modifier = Modifier.testTag(AcnhTestTags.TOP_BAR_HELP),
                    ) {
                        Icon(
                            imageVector = AcnhIcons.Help,
                            contentDescription = stringResource(R.string.action_help),
                            tint = iconTint,
                        )
                    }
                    AcnhIconButton(
                        onClick = openSettings,
                        modifier = Modifier.padding(end = 8.dp).testTag(AcnhTestTags.TOP_BAR_SETTINGS),
                    ) {
                        Icon(
                            imageVector = AcnhIcons.Settings,
                            contentDescription = stringResource(R.string.action_settings),
                            tint = iconTint,
                        )
                    }
                }
                if (adaptiveLayout.navigationSuiteType == NavigationSuiteType.NavigationBar) {
                    MiuixScaffold(
                        topBar = {
                            MiuixSmallTopAppBar(
                                title = stringResource(current.labelRes),
                                color = MiuixTheme.colorScheme.surface,
                                actions = topBarActions,
                            )
                        },
                        bottomBar = {
                            MiuixNavigationBar(
                                color = MiuixTheme.colorScheme.surface,
                                mode = NavigationBarDisplayMode.IconAndText,
                            ) {
                                AcnhDestination.entries.forEach { destination ->
                                    val navLabel = stringResource(destination.labelRes)
                                    val isSelected = current == destination
                                    val onSelectDest = {
                                        if (navController.currentDestination?.route != destination.route) {
                                            returnDestinationAfterCrossLink = null
                                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            navController.navigateToTopLevel(destination)
                                        }
                                    }
                                    MiuixNavigationBarItem(
                                        selected = isSelected,
                                        onClick = onSelectDest,
                                        icon = destination.icon,
                                        label = navLabel,
                                        modifier = Modifier
                                            .testTag(AcnhTestTags.navTab(destination.route))
                                            .clearAndSetSemantics {
                                                role = Role.Tab
                                                contentDescription = navLabel
                                                semanticsSelected = isSelected
                                                onClick {
                                                    onSelectDest()
                                                    true
                                                }
                                            },
                                    )
                                }
                            }
                        },
                        containerColor = MiuixTheme.colorScheme.surface,
                        contentWindowInsets = scaffoldInsets,
                    ) { innerPadding ->
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(innerPadding)
                                .consumeWindowInsets(innerPadding)
                                .imePadding(),
                        ) {
                            navHostContent()
                        }
                    }
                } else {
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(MiuixTheme.colorScheme.surface),
                    ) {
                        MiuixNavigationRail(
                            color = MiuixTheme.colorScheme.surface,
                            mode = if (adaptiveLayout.isCompactHeight) {
                                NavigationRailDisplayMode.IconOnly
                            } else {
                                NavigationRailDisplayMode.IconAndText
                            },
                        ) {
                            AcnhDestination.entries.forEach { destination ->
                                val navLabel = stringResource(destination.labelRes)
                                val isSelected = current == destination
                                val onSelectDest = {
                                    if (navController.currentDestination?.route != destination.route) {
                                        returnDestinationAfterCrossLink = null
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        navController.navigateToTopLevel(destination)
                                    }
                                }
                                MiuixNavigationRailItem(
                                    selected = isSelected,
                                    onClick = onSelectDest,
                                    icon = destination.icon,
                                    label = navLabel,
                                    modifier = Modifier
                                        .testTag(AcnhTestTags.navTab(destination.route))
                                        .clearAndSetSemantics {
                                            role = Role.Tab
                                            contentDescription = navLabel
                                            semanticsSelected = isSelected
                                            onClick {
                                                onSelectDest()
                                                true
                                            }
                                        },
                                )
                            }
                        }
                        MiuixScaffold(
                            modifier = Modifier.weight(1f),
                            topBar = {
                                MiuixSmallTopAppBar(
                                    title = stringResource(current.labelRes),
                                    color = MiuixTheme.colorScheme.surface,
                                    defaultWindowInsetsPadding = false,
                                    modifier = Modifier.windowInsetsPadding(
                                        WindowInsets.safeDrawing.only(WindowInsetsSides.End),
                                    ),
                                    actions = topBarActions,
                                )
                            },
                            containerColor = MiuixTheme.colorScheme.surface,
                            contentWindowInsets = scaffoldInsets,
                        ) { innerPadding ->
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(innerPadding)
                                    .consumeWindowInsets(innerPadding),
                            ) {
                                navHostContent()
                            }
                        }
                    }
                }
            } else {
                val md3TopBar: @Composable () -> Unit = {
                    TopAppBar(
                        title = {
                            Text(
                                text = stringResource(current.labelRes),
                                style = MaterialTheme.typography.titleLarge,
                            )
                        },
                        expandedHeight = topBarExpandedHeight,
                        actions = {
                            AcnhIconButton(
                                onClick = { showHelpSheet = true },
                                modifier = Modifier.testTag(AcnhTestTags.TOP_BAR_HELP),
                            ) {
                                Icon(
                                    imageVector = AcnhIcons.Help,
                                    contentDescription = stringResource(R.string.action_help),
                                )
                            }
                            AcnhIconButton(
                                onClick = openSettings,
                                modifier = Modifier.testTag(AcnhTestTags.TOP_BAR_SETTINGS),
                            ) {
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
                }
                if (adaptiveLayout.navigationSuiteType == NavigationSuiteType.NavigationBar) {
                    Scaffold(
                        topBar = md3TopBar,
                        bottomBar = {
                            NavigationBar {
                                AcnhDestination.entries.forEach { destination ->
                                    NavigationBarItem(
                                        selected = current == destination,
                                        onClick = {
                                            if (navController.currentDestination?.route != destination.route) {
                                                returnDestinationAfterCrossLink = null
                                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                navController.navigateToTopLevel(destination)
                                            }
                                        },
                                        modifier = Modifier.testTag(AcnhTestTags.navTab(destination.route)),
                                        icon = {
                                            Icon(
                                                imageVector = destination.icon,
                                                contentDescription = null,
                                            )
                                        },
                                        label = {
                                            Text(
                                                text = stringResource(destination.labelRes),
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                            )
                                        },
                                    )
                                }
                            }
                        },
                        contentWindowInsets = scaffoldInsets,
                    ) { innerPadding ->
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(innerPadding)
                                .consumeWindowInsets(innerPadding)
                                .imePadding(),
                        ) {
                            navHostContent()
                        }
                    }
                } else {
                    NavigationSuiteScaffold(
                        layoutType = adaptiveLayout.navigationSuiteType,
                        navigationSuiteItems = {
                            AcnhDestination.entries.forEach { destination ->
                                val showRailLabel = !adaptiveLayout.isCompactHeight
                                item(
                                    selected = current == destination,
                                    onClick = {
                                        if (navController.currentDestination?.route != destination.route) {
                                            returnDestinationAfterCrossLink = null
                                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            navController.navigateToTopLevel(destination)
                                        }
                                    },
                                    modifier = Modifier.testTag(AcnhTestTags.navTab(destination.route)),
                                    icon = {
                                        Icon(
                                            imageVector = destination.icon,
                                            contentDescription = if (showRailLabel) {
                                                null
                                            } else {
                                                stringResource(destination.labelRes)
                                            },
                                        )
                                    },
                                    label = if (showRailLabel) {
                                        {
                                            Text(
                                                text = stringResource(destination.labelRes),
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                            )
                                        }
                                    } else {
                                        null
                                    },
                                )
                            }
                        },
                    ) {
                        Scaffold(
                            topBar = md3TopBar,
                            contentWindowInsets = scaffoldInsets,
                        ) { innerPadding ->
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(innerPadding)
                                    .consumeWindowInsets(innerPadding),
                            ) {
                                navHostContent()
                            }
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
                val settingsBody: @Composable (androidx.compose.foundation.layout.PaddingValues, NestedScrollConnection?) -> Unit = { settingsPadding, nestedScroll ->
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(settingsPadding),
                    ) {
                        SettingsScreen(
                            themeColorMode = themeColorMode,
                            appDesignStyle = appDesignStyle,
                            dynamicColor = dynamicColor,
                            appLanguage = appLanguage,
                            islandOrdinance = islandOrdinance,
                            summary = archiveSummary,
                            feedback = backupFeedback,
                            pendingImport = pendingImport,
                            canUndoImport = canUndoImport,
                            onSelectThemeColorMode = shellViewModel::setThemeColorMode,
                            onSelectAppDesignStyle = shellViewModel::setAppDesignStyle,
                            onToggleDynamicColor = shellViewModel::setDynamicColor,
                            onSelectAppLanguage = { language ->
                                shellViewModel.setAppLanguage(language)
                                onApplyAppLanguage(language)
                            },
                            onSelectIslandOrdinance = shellViewModel::setIslandOrdinance,
                            onSelectHemisphere = shellViewModel::setHemisphere,
                            onSaveBirthday = shellViewModel::saveBirthday,
                            onClearBirthday = shellViewModel::clearBirthday,
                            onNotifyBirthdayRequiredForExport = shellViewModel::notifyBirthdayRequiredForExport,
                            onNotifyClipboardUnavailable = shellViewModel::notifyClipboardUnavailable,
                            onDismissFeedback = shellViewModel::clearBackupFeedback,
                            onExportToUri = shellViewModel::exportToUri,
                            onImportFromUri = shellViewModel::stageImportFromUri,
                            onExportToClipboard = shellViewModel::exportToClipboard,
                            onImportFromRawText = shellViewModel::stageImportFromRawText,
                            onConfirmPendingImport = shellViewModel::confirmPendingImport,
                            onDismissPendingImport = shellViewModel::dismissPendingImport,
                            onUndoLastImport = shellViewModel::undoLastImport,
                            onBuildShareText = { shellViewModel.formatShareSummary(context, archiveSummary) },
                            onResetAllData = shellViewModel::resetAllData,
                            listState = settingsListState,
                            nestedScrollConnection = nestedScroll,
                        )
                    }
                }
                if (isMiuix) {
                    val settingsScrollBehavior = MiuixScrollBehavior()
                    LaunchedEffect(showSettingsPage) {
                        if (showSettingsPage) settingsScrollBehavior.state.heightOffset = 0f
                    }
                    val useLargeSettingsBar = !adaptiveLayout.isCompactHeight
                    MiuixScaffold(
                        topBar = {
                            val navIcon: @Composable () -> Unit = {
                                AcnhIconButton(
                                    onClick = {
                                        backSwipeEdge = BackEventCompat.EDGE_LEFT
                                        closeSettings()
                                    },
                                    modifier = Modifier.testTag(AcnhTestTags.SETTINGS_BACK),
                                ) {
                                    Icon(
                                        imageVector = AcnhIcons.ArrowBack,
                                        contentDescription = stringResource(R.string.action_back),
                                        tint = MiuixTheme.colorScheme.onBackground,
                                    )
                                }
                            }
                            if (useLargeSettingsBar) {
                                MiuixTopAppBar(
                                    title = stringResource(R.string.action_settings),
                                    color = MiuixTheme.colorScheme.surface,
                                    navigationIcon = navIcon,
                                    scrollBehavior = settingsScrollBehavior,
                                )
                            } else {
                                MiuixSmallTopAppBar(
                                    title = stringResource(R.string.action_settings),
                                    color = MiuixTheme.colorScheme.surface,
                                    navigationIcon = navIcon,
                                )
                            }
                        },
                        containerColor = MiuixTheme.colorScheme.surface,
                        contentWindowInsets = WindowInsets.safeDrawing,
                    ) { settingsPadding ->
                        settingsBody(
                            settingsPadding,
                            if (useLargeSettingsBar) settingsScrollBehavior.nestedScrollConnection else null,
                        )
                    }
                } else {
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
                                    AcnhIconButton(
                                        onClick = {
                                            backSwipeEdge = BackEventCompat.EDGE_LEFT
                                            closeSettings()
                                        },
                                        modifier = Modifier.testTag(AcnhTestTags.SETTINGS_BACK),
                                    ) {
                                        Icon(
                                            imageVector = AcnhIcons.ArrowBack,
                                            contentDescription = stringResource(R.string.action_back),
                                            tint = MaterialTheme.colorScheme.onSurface,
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
                        settingsBody(settingsPadding, null)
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

private const val RELATED_RECIPES = "related/{${CookingViewModel.KEY_INGREDIENT}}"

private fun NavHostController.navigateToTopLevel(destination: AcnhDestination) {
    navigate(destination.route) {
        popUpTo(graph.findStartDestination().id) { saveState = true }
        launchSingleTop = true
        restoreState = true
    }
}
