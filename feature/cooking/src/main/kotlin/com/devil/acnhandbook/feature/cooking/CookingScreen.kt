package com.devil.acnhandbook.feature.cooking

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.devil.acnhandbook.designsystem.AcnhAssetImage
import com.devil.acnhandbook.designsystem.AcnhBatchAction
import com.devil.acnhandbook.designsystem.AcnhBatchSelectionBar
import com.devil.acnhandbook.designsystem.AcnhButton
import com.devil.acnhandbook.designsystem.AcnhCard
import com.devil.acnhandbook.designsystem.AcnhCheckbox
import com.devil.acnhandbook.designsystem.AcnhCollectionCountHeader
import com.devil.acnhandbook.designsystem.AcnhDropdownFilterChip
import com.devil.acnhandbook.designsystem.AcnhEmptyState
import com.devil.acnhandbook.designsystem.AcnhHeroEyebrowPill
import com.devil.acnhandbook.designsystem.AcnhHeroPalette
import com.devil.acnhandbook.designsystem.AcnhHeroSurface
import com.devil.acnhandbook.designsystem.AcnhIconButton
import com.devil.acnhandbook.designsystem.AcnhIcons
import com.devil.acnhandbook.designsystem.AcnhModalBottomSheet
import com.devil.acnhandbook.designsystem.AcnhOrdinanceBookmarkRibbon
import com.devil.acnhandbook.designsystem.AcnhOrdinancePickerSheet
import com.devil.acnhandbook.designsystem.AcnhOutlinedButton
import com.devil.acnhandbook.designsystem.AcnhResetFiltersChip
import com.devil.acnhandbook.designsystem.AcnhSearchField
import com.devil.acnhandbook.designsystem.AcnhSecondaryTabs
import com.devil.acnhandbook.designsystem.AcnhSegmentedTabs
import com.devil.acnhandbook.designsystem.AcnhSelectableCard
import com.devil.acnhandbook.designsystem.AcnhSelectableCardDefaults
import com.devil.acnhandbook.designsystem.AcnhStatusTag
import com.devil.acnhandbook.designsystem.AcnhStringSetSaver
import com.devil.acnhandbook.designsystem.AcnhTagTone
import com.devil.acnhandbook.designsystem.AcnhTestTags
import com.devil.acnhandbook.designsystem.AcnhTextButton
import com.devil.acnhandbook.designsystem.acnhVerticalScroll
import com.devil.acnhandbook.designsystem.rememberAcnhAdaptiveLayout
import com.devil.acnhandbook.model.Ingredient
import com.devil.acnhandbook.model.IslandOrdinance
import com.devil.acnhandbook.model.Recipe
import java.util.Locale

@Composable
internal fun CookingScreen(
    state: CookingUiState.Ready,
    onSelectTab: (CookingTab) -> Unit,
    onQueryChange: (String) -> Unit,
    onCategoryChange: (CookingCategoryFilter) -> Unit,
    onStatusFilterChange: (CookingStatusFilter) -> Unit,
    onSelectedIngredientChange: (String?) -> Unit,
    onSortOrderChange: (CookingSortOrder) -> Unit,
    onResetFilters: () -> Unit,
    onToggleLearned: (String) -> Unit,
    onBatchSetLearned: (Set<String>, Boolean) -> Unit,
    onTogglePantryIngredient: (String) -> Unit,
    onClearPantryIngredients: () -> Unit,
    onInspectRecipesUsingIngredient: (String) -> Unit,
    onSetIslandOrdinance: (IslandOrdinance) -> Unit = {},
) {
    val adaptive = rememberAcnhAdaptiveLayout()
    val compactHeight = adaptive.isCompactHeight
    var selectedRecipeId by rememberSaveable { mutableStateOf<String?>(null) }
    var showOrdinancePicker by rememberSaveable { mutableStateOf(false) }

    val selectedRecipe = remember(selectedRecipeId, state.catalog.recipes) {
        selectedRecipeId?.let { id -> state.catalog.recipes.firstOrNull { it.id == id } }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        if (compactHeight) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                CookingTabRow(
                    selected = state.filters.selectedTab,
                    onSelect = onSelectTab,
                    compact = true,
                    modifier = Modifier.weight(1f),
                )
                if (state.filters.selectedTab == CookingTab.Recipes) {
                    AcnhSearchField(
                        query = state.filters.query,
                        placeholder = stringResource(R.string.cooking_search_placeholder),
                        onQueryChange = onQueryChange,
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        } else {
            CookingTabRow(
                selected = state.filters.selectedTab,
                onSelect = onSelectTab,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
            )
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
        ) {
            when (state.filters.selectedTab) {
                CookingTab.Recipes -> RecipesTabContent(
                    state = state,
                    compactHeight = compactHeight,
                    onQueryChange = onQueryChange,
                    onCategoryChange = onCategoryChange,
                    onStatusFilterChange = onStatusFilterChange,
                    onSelectedIngredientChange = onSelectedIngredientChange,
                    onSortOrderChange = onSortOrderChange,
                    onResetFilters = onResetFilters,
                    onToggleLearned = onToggleLearned,
                    onBatchSetLearned = onBatchSetLearned,
                    onOpenRecipe = { selectedRecipeId = it.id },
                    onOpenOrdinancePicker = { showOrdinancePicker = true },
                )

                CookingTab.Ingredients -> IngredientsAtlasTabContent(
                    state = state,
                    compactHeight = compactHeight,
                    onIngredientClick = { ing ->
                        ing.nameEn?.let(onInspectRecipesUsingIngredient)
                    },
                )

                CookingTab.PantryMatch -> PantryMatchTabContent(
                    state = state,
                    compactHeight = compactHeight,
                    onToggleIngredient = onTogglePantryIngredient,
                    onToggleLearned = onToggleLearned,
                    onClear = onClearPantryIngredients,
                    onOpenRecipe = { selectedRecipeId = it.id },
                )
            }
        }
    }

    if (showOrdinancePicker) {
        AcnhOrdinancePickerSheet(
            selectedOrdinance = state.islandOrdinance,
            onSelect = onSetIslandOrdinance,
            onDismiss = { showOrdinancePicker = false },
        )
    }

    selectedRecipe?.let { recipe ->
        RecipeDetailSheet(
            recipe = recipe,
            ingredientsByNameEn = state.ingredientsByNameEn,
            categoryLabel = state.groups.categoryLabels[recipe.category]
                ?: stringResource(R.string.cooking_category_fallback),
            learned = recipe.id in state.learnedIds,
            islandOrdinance = state.islandOrdinance,
            onToggleLearned = { onToggleLearned(recipe.id) },
            onFilterByIngredient = { nameEn ->
                selectedRecipeId = null
                onInspectRecipesUsingIngredient(nameEn)
            },
            onDismiss = { selectedRecipeId = null },
        )
    }
}

@Composable
private fun CookingTabRow(
    selected: CookingTab,
    onSelect: (CookingTab) -> Unit,
    modifier: Modifier = Modifier,
    compact: Boolean = false,
) {
    AcnhSegmentedTabs(
        options = CookingTab.entries.map { stringResource(it.labelRes) },
        selectedIndex = CookingTab.entries.indexOf(selected).coerceAtLeast(0),
        onSelect = { index ->
            CookingTab.entries.getOrNull(index)?.let(onSelect)
        },
        compact = compact,
        modifier = modifier,
    )
}

@Composable
private fun RecipesTabContent(
    state: CookingUiState.Ready,
    compactHeight: Boolean,
    onQueryChange: (String) -> Unit,
    onCategoryChange: (CookingCategoryFilter) -> Unit,
    onStatusFilterChange: (CookingStatusFilter) -> Unit,
    onSelectedIngredientChange: (String?) -> Unit,
    onSortOrderChange: (CookingSortOrder) -> Unit,
    onResetFilters: () -> Unit,
    onToggleLearned: (String) -> Unit,
    onBatchSetLearned: (Set<String>, Boolean) -> Unit,
    onOpenRecipe: (Recipe) -> Unit,
    onOpenOrdinancePicker: () -> Unit = {},
) {
    val heroDishes = remember(state.catalog.recipes) {
        listOf("apple pie", "mushroom potage", "tomato curry", "fruit pizza").mapNotNull { en ->
            state.catalog.recipes.firstOrNull { it.nameEn.equals(en, ignoreCase = true) }
        }
    }
    var batchMode by rememberSaveable { mutableStateOf(false) }
    var selectedBatchIds by rememberSaveable(stateSaver = AcnhStringSetSaver) {
        mutableStateOf(emptySet())
    }
    val toggleBatchId: (String) -> Unit = { id ->
        selectedBatchIds = if (id in selectedBatchIds) selectedBatchIds - id else selectedBatchIds + id
    }
    val enterBatchWithItem: (String) -> Unit = { id ->
        batchMode = true
        selectedBatchIds = selectedBatchIds + id
    }
    val visibleIds = remember(state.recipes) { state.recipes.map { it.id } }
    LaunchedEffect(visibleIds, batchMode) {
        if (batchMode && selectedBatchIds.isNotEmpty()) {
            val visibleSet = visibleIds.toSet()
            val pruned = selectedBatchIds.filterTo(LinkedHashSet()) { it in visibleSet }
            if (pruned.size != selectedBatchIds.size) {
                selectedBatchIds = pruned
            }
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        if (!compactHeight) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                AcnhSearchField(
                    query = state.filters.query,
                    placeholder = stringResource(R.string.cooking_search_placeholder),
                    onQueryChange = onQueryChange,
                    modifier = Modifier.fillMaxWidth(),
                )
                CookingCategoryTabs(
                    state = state,
                    onCategoryChange = onCategoryChange,
                )
            }
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
        ) {
            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 156.dp),
                modifier = Modifier
                    .fillMaxSize()
                    .testTag(AcnhTestTags.COOKING_GRID)
                    .acnhVerticalScroll(),
                contentPadding = PaddingValues(
                    start = 16.dp,
                    end = 16.dp,
                    top = 10.dp,
                    bottom = if (batchMode) 112.dp else 24.dp,
                ),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                if (compactHeight) {
                    item(span = { GridItemSpan(maxLineSpan) }, key = "recipes_compact_tabs") {
                        CookingCategoryTabs(
                            state = state,
                            onCategoryChange = onCategoryChange,
                        )
                    }
                }

                item(span = { GridItemSpan(maxLineSpan) }, key = "recipes_secondary_chips") {
                    RecipesFilterStrip(
                        state = state,
                        onStatusFilterChange = onStatusFilterChange,
                        onSelectedIngredientChange = onSelectedIngredientChange,
                        onSortOrderChange = onSortOrderChange,
                        onReset = onResetFilters,
                    )
                }

                item(span = { GridItemSpan(maxLineSpan) }, key = "cooking_hero") {
                    CookingHeroHeader(
                        learnedCount = state.learnedCount,
                        totalCount = state.totalCount,
                        heroDishes = heroDishes,
                        bellBoomActive = state.islandOrdinance == IslandOrdinance.BellBoom,
                        onOpenOrdinancePicker = onOpenOrdinancePicker,
                        onDishClick = onOpenRecipe,
                    )
                }

                item(span = { GridItemSpan(maxLineSpan) }, key = "cooking_count") {
                    val categoryTitle = when (state.filters.category) {
                        CookingCategoryFilter.All -> stringResource(R.string.cooking_title_all)
                        CookingCategoryFilter.Savory -> stringResource(R.string.cooking_title_savory)
                        CookingCategoryFilter.Sweet -> stringResource(R.string.cooking_title_sweet)
                    }
                    AcnhCollectionCountHeader(
                        title = categoryTitle,
                        countSummary = stringResource(
                            R.string.cooking_count_summary,
                            state.recipes.size,
                            state.catalog.counts.recipes,
                        ),
                        batchActive = batchMode,
                        onEnterBatchMode = if (state.recipes.isNotEmpty()) {
                            { batchMode = true }
                        } else {
                            null
                        },
                    )
                }

                if (state.recipes.isEmpty()) {
                    item(span = { GridItemSpan(maxLineSpan) }, key = "cooking_empty") {
                        AcnhEmptyState(
                            title = stringResource(R.string.cooking_empty_title),
                            subtitle = stringResource(R.string.cooking_empty_subtitle),
                            icon = AcnhIcons.Cooking,
                            actionLabel = if (state.filters.hasRecipeFilter) {
                                stringResource(R.string.cooking_reset_filters)
                            } else {
                                null
                            },
                            onAction = if (state.filters.hasRecipeFilter) onResetFilters else null,
                        )
                    }
                } else {
                    items(
                        items = state.recipes,
                        key = { it.id },
                        contentType = { "recipe_card" },
                    ) { recipe ->
                        RecipeCardItem(
                            recipe = recipe,
                            categoryLabel = state.groups.categoryLabels[recipe.category]
                                ?: stringResource(R.string.cooking_category_fallback),
                            learned = recipe.id in state.learnedIds,
                            islandOrdinance = state.islandOrdinance,
                            batchMode = batchMode,
                            selected = recipe.id in selectedBatchIds,
                            onToggleLearned = {
                                if (batchMode) toggleBatchId(recipe.id) else onToggleLearned(recipe.id)
                            },
                            onClick = {
                                if (batchMode) toggleBatchId(recipe.id) else onOpenRecipe(recipe)
                            },
                            onLongClick = {
                                if (!batchMode) enterBatchWithItem(recipe.id)
                            },
                        )
                    }
                }
            }

            val allVisibleSelected = visibleIds.isNotEmpty() && visibleIds.all { it in selectedBatchIds }
            AcnhBatchSelectionBar(
                visible = batchMode,
                selectedCount = selectedBatchIds.size,
                totalVisibleCount = visibleIds.size,
                allVisibleSelected = allVisibleSelected,
                onToggleSelectAllVisible = {
                    selectedBatchIds = if (allVisibleSelected) {
                        selectedBatchIds - visibleIds.toSet()
                    } else {
                        selectedBatchIds + visibleIds
                    }
                },
                onClearSelection = { selectedBatchIds = emptySet() },
                onExitBatchMode = {
                    batchMode = false
                    selectedBatchIds = emptySet()
                },
                actions = listOf(
                    AcnhBatchAction(
                        label = stringResource(R.string.cooking_batch_mark_learned),
                        emphasized = true,
                        onClick = {
                            onBatchSetLearned(selectedBatchIds, true)
                            selectedBatchIds = emptySet()
                            batchMode = false
                        },
                    ),
                    AcnhBatchAction(
                        label = stringResource(R.string.cooking_batch_mark_unlearned),
                        onClick = {
                            onBatchSetLearned(selectedBatchIds, false)
                            selectedBatchIds = emptySet()
                            batchMode = false
                        },
                    ),
                ),
                modifier = Modifier.align(Alignment.BottomCenter),
            )
        }
    }
}

@Composable
private fun CookingHeroHeader(
    learnedCount: Int,
    totalCount: Int,
    heroDishes: List<Recipe>,
    bellBoomActive: Boolean = false,
    onOpenOrdinancePicker: (() -> Unit)? = null,
    onDishClick: (Recipe) -> Unit,
) {
    AcnhHeroSurface(
        topEndBookmark = if (bellBoomActive) {
            {
                AcnhOrdinanceBookmarkRibbon(
                    ordinance = IslandOrdinance.BellBoom,
                    onClick = onOpenOrdinancePicker,
                )
            }
        } else {
            null
        },
    ) { palette ->
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                AcnhHeroEyebrowPill(
                    text = stringResource(R.string.cooking_hero_eyebrow),
                    palette = palette,
                    showAccentDot = true,
                )
                Text(
                    text = stringResource(R.string.cooking_hero_title),
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = palette.content,
                )
                Text(
                    text = stringResource(R.string.cooking_hero_subtitle),
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.content.copy(alpha = 0.88f),
                )
                AcnhHeroEyebrowPill(
                    text = stringResource(R.string.cooking_hero_progress, learnedCount, totalCount),
                    palette = palette,
                )
            }

            if (heroDishes.isNotEmpty()) {
                val tilts = listOf(-4f, -1f, 2f, 5f)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    heroDishes.forEachIndexed { idx, dish ->
                        HeroDishMiniCard(
                            recipe = dish,
                            tiltDegrees = tilts.getOrElse(idx) { 0f },
                            palette = palette,
                            onClick = { onDishClick(dish) },
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CookingCategoryTabs(
    state: CookingUiState.Ready,
    onCategoryChange: (CookingCategoryFilter) -> Unit,
) {
    AcnhSecondaryTabs(
        options = CookingCategoryFilter.entries.map { cat ->
            val count = when (cat) {
                CookingCategoryFilter.All -> state.catalog.counts.recipes
                CookingCategoryFilter.Savory -> state.catalog.counts.savory
                CookingCategoryFilter.Sweet -> state.catalog.counts.sweet
            }
            stringResource(R.string.cooking_tab_count_format, stringResource(cat.labelRes), count)
        },
        selectedIndex = state.filters.category.ordinal,
        onSelect = { index ->
            CookingCategoryFilter.entries.getOrNull(index)?.let(onCategoryChange)
        },
        horizontalPadding = 0.dp,
    )
}

@Composable
private fun HeroDishMiniCard(
    recipe: Recipe,
    tiltDegrees: Float,
    palette: AcnhHeroPalette,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        onClick = onClick,
        modifier = modifier.graphicsLayer { rotationZ = tiltDegrees },
        shape = MaterialTheme.shapes.small,
        color = palette.pill,
        border = BorderStroke(1.dp, palette.content.copy(alpha = 0.25f)),
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 4.dp, vertical = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            recipe.image?.let { img ->
                AcnhAssetImage(
                    assetPath = img,
                    contentDescription = recipe.nameZh,
                    modifier = Modifier.size(40.dp),
                )
            }
            Text(
                text = recipe.nameZh,
                style = MaterialTheme.typography.labelSmall,
                color = palette.content,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun RecipesFilterStrip(
    state: CookingUiState.Ready,
    onStatusFilterChange: (CookingStatusFilter) -> Unit,
    onSelectedIngredientChange: (String?) -> Unit,
    onSortOrderChange: (CookingSortOrder) -> Unit,
    onReset: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        val statusLabel = when (state.filters.status) {
            CookingStatusFilter.All -> stringResource(R.string.cooking_status_chip_default)
            CookingStatusFilter.Learned -> stringResource(R.string.cooking_status_learned)
            CookingStatusFilter.Unlearned -> stringResource(R.string.cooking_status_unlearned)
        }
        AcnhDropdownFilterChip(
            label = statusLabel,
            selected = state.filters.status != CookingStatusFilter.All,
            options = CookingStatusFilter.entries.map { it to stringResource(it.labelRes) },
            current = state.filters.status,
            onSelect = onStatusFilterChange,
        )

        val activeIngLabel = state.filters.selectedIngredientEn
            ?.let { state.ingredientsByNameEn[it]?.nameZh ?: it }
            ?: stringResource(R.string.cooking_ingredient_chip_default)
        val anyIngredientLabel = stringResource(R.string.cooking_ingredient_any)
        val ingredientOptions = buildList<Pair<String?, String>> {
            add(null to anyIngredientLabel)
            state.catalog.ingredients.forEach { ing ->
                val nameEn = ing.nameEn ?: return@forEach
                add(nameEn to stringResource(R.string.cooking_ingredient_option_format, ing.nameZh, ing.recipeCount))
            }
        }
        AcnhDropdownFilterChip(
            label = activeIngLabel,
            selected = state.filters.selectedIngredientEn != null,
            options = ingredientOptions,
            current = state.filters.selectedIngredientEn,
            onSelect = onSelectedIngredientChange,
        )

        val isEnglishLocale = androidx.compose.ui.platform.LocalConfiguration.current.locales.let { list ->
            val locale = if (!list.isEmpty) list[0] else java.util.Locale.getDefault()
            locale.language.equals("en", ignoreCase = true)
        }
        val sortOptions = CookingSortOrder.entries
            .filterNot { isEnglishLocale && it == CookingSortOrder.NameEn }
            .map { it to stringResource(it.labelRes) }
        AcnhDropdownFilterChip(
            label = stringResource(state.filters.sort.labelRes),
            selected = state.filters.sort != CookingSortOrder.NameZh,
            options = sortOptions,
            current = state.filters.sort,
            onSelect = onSortOrderChange,
        )

        AnimatedVisibility(visible = state.filters.hasRecipeFilter) {
            AcnhResetFiltersChip(onClick = onReset)
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun RecipeCardItem(
    recipe: Recipe,
    categoryLabel: String,
    learned: Boolean,
    islandOrdinance: IslandOrdinance = IslandOrdinance.None,
    batchMode: Boolean,
    selected: Boolean,
    onToggleLearned: () -> Unit,
    onClick: () -> Unit,
    onLongClick: (() -> Unit)? = null,
    tagTone: AcnhTagTone = if (recipe.category == "sweet") AcnhTagTone.Accent else AcnhTagTone.Positive,
) {
    val haptic = LocalHapticFeedback.current
    val isBatchSelected = batchMode && selected
    val toggleBg = when {
        batchMode && selected -> MaterialTheme.colorScheme.primary
        batchMode -> MaterialTheme.colorScheme.surfaceContainerHigh
        learned -> MaterialTheme.colorScheme.primaryContainer
        else -> MaterialTheme.colorScheme.surfaceContainerHigh
    }
    val toggleFg = when {
        batchMode && selected -> MaterialTheme.colorScheme.onPrimary
        batchMode -> MaterialTheme.colorScheme.onSurfaceVariant
        learned -> MaterialTheme.colorScheme.onPrimaryContainer
        else -> MaterialTheme.colorScheme.onSurfaceVariant
    }

    AcnhSelectableCard(
        selected = isBatchSelected,
        onClick = onClick,
        onLongClick = onLongClick,
        shape = MaterialTheme.shapes.medium,
        border = AcnhSelectableCardDefaults.border(isBatchSelected),
        containerColor = if (isBatchSelected) {
            AcnhSelectableCardDefaults.containerColor(true)
        } else {
            MaterialTheme.colorScheme.surfaceContainerLow
        },
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(104.dp),
            ) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    shape = MaterialTheme.shapes.small,
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        recipe.image?.let { img ->
                            AcnhAssetImage(
                                assetPath = img,
                                contentDescription = recipe.nameZh,
                                modifier = Modifier.size(84.dp),
                            )
                        }
                    }
                }
                if (batchMode) {
                    AcnhCheckbox(
                        checked = selected,
                        onCheckedChange = { onToggleLearned() },
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(4.dp),
                    )
                } else if (learned) {
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(6.dp)
                            .size(24.dp),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = AcnhIcons.Check,
                                contentDescription = stringResource(R.string.cooking_status_learned),
                                tint = MaterialTheme.colorScheme.onPrimary,
                                modifier = Modifier.size(15.dp),
                            )
                        }
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = recipe.nameZh,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                recipe.nameEn?.takeIf { !it.equals(recipe.nameZh, ignoreCase = true) }?.let { en ->
                    Text(
                        text = en,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }

            Text(
                text = recipe.ingredients.joinToString(" · ") {
                    "${it.nameZh ?: it.nameEn ?: ""}×${it.quantity}"
                },
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                minLines = 2,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(modifier = Modifier.weight(1f)) {
                    AcnhStatusTag(
                        text = categoryLabel,
                        tone = tagTone,
                    )
                }
                Text(
                    text = stringResource(
                        R.string.cooking_bells_format,
                        formatBells(islandOrdinance.applyBellPrice(recipe.sell)),
                    ),
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                    maxLines = 1,
                )
            }

            Surface(
                onClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onToggleLearned()
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 38.dp),
                shape = MaterialTheme.shapes.small,
                color = toggleBg,
            ) {
                Row(
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        imageVector = when {
                            batchMode -> AcnhIcons.Check
                            learned -> AcnhIcons.Check
                            else -> AcnhIcons.Cooking
                        },
                        contentDescription = null,
                        tint = toggleFg,
                        modifier = Modifier.size(15.dp),
                    )
                    Spacer(Modifier.width(5.dp))
                    Text(
                        text = when {
                            batchMode && selected -> stringResource(R.string.cooking_card_selected)
                            batchMode -> stringResource(R.string.cooking_card_tap_select)
                            learned -> stringResource(R.string.cooking_status_learned)
                            else -> stringResource(R.string.cooking_status_unlearned)
                        },
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = if (learned || selected) FontWeight.SemiBold else FontWeight.Medium,
                        color = toggleFg,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}

@Composable
private fun IngredientsAtlasTabContent(
    state: CookingUiState.Ready,
    compactHeight: Boolean,
    onIngredientClick: (Ingredient) -> Unit,
) {
    LazyVerticalGrid(
        columns = GridCells.Adaptive(minSize = 112.dp),
        modifier = Modifier
            .fillMaxSize()
            .acnhVerticalScroll(),
        contentPadding = PaddingValues(
            start = 16.dp,
            end = 16.dp,
            top = if (compactHeight) 6.dp else 8.dp,
            bottom = 24.dp,
        ),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        item(span = { GridItemSpan(maxLineSpan) }, key = "ing_hero") {
            AcnhHeroSurface { palette ->
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    AcnhHeroEyebrowPill(
                        text = stringResource(R.string.cooking_atlas_eyebrow),
                        palette = palette,
                        showAccentDot = true,
                    )
                    Text(
                        text = stringResource(R.string.cooking_atlas_title),
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = palette.content,
                    )
                    Text(
                        text = stringResource(R.string.cooking_atlas_subtitle),
                        style = MaterialTheme.typography.bodySmall,
                        color = palette.content.copy(alpha = 0.88f),
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        AcnhHeroEyebrowPill(
                            text = stringResource(R.string.cooking_atlas_total_pill, state.catalog.counts.ingredients),
                            palette = palette,
                        )
                        AcnhHeroEyebrowPill(
                            text = stringResource(R.string.cooking_atlas_plant_pill, state.catalog.counts.plantIngredients),
                            palette = palette,
                        )
                    }
                }
            }
        }

        state.atlasGroups.forEach { group ->
            item(span = { GridItemSpan(maxLineSpan) }, key = "ing_group_${group.id}") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = group.label,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = stringResource(R.string.cooking_atlas_group_count, group.ingredients.size),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            items(
                items = group.ingredients,
                key = { "${group.id}_${it.id}" },
                contentType = { "ingredient_card" },
            ) { ing ->
                AcnhCard(
                    onClick = { onIngredientClick(ing) },
                    cornerRadius = 16.dp,
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(10.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        ing.image?.let { img ->
                            AcnhAssetImage(
                                assetPath = img,
                                contentDescription = ing.nameZh,
                                modifier = Modifier.size(52.dp),
                            )
                        }
                        Text(
                            text = ing.nameZh,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = stringResource(R.string.cooking_atlas_recipe_count, ing.recipeCount),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun PantryMatchTabContent(
    state: CookingUiState.Ready,
    compactHeight: Boolean,
    onToggleIngredient: (String) -> Unit,
    onToggleLearned: (String) -> Unit,
    onClear: () -> Unit,
    onOpenRecipe: (Recipe) -> Unit,
) {
    val haptic = LocalHapticFeedback.current
    val selected = state.filters.pantryIngredientNames

    LazyVerticalGrid(
        columns = GridCells.Adaptive(minSize = 156.dp),
        modifier = Modifier
            .fillMaxSize()
            .acnhVerticalScroll(),
        contentPadding = PaddingValues(
            start = 16.dp,
            end = 16.dp,
            top = if (compactHeight) 6.dp else 8.dp,
            bottom = 24.dp,
        ),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item(span = { GridItemSpan(maxLineSpan) }, key = "pantry_hero") {
            AcnhHeroSurface { palette ->
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    AcnhHeroEyebrowPill(
                        text = stringResource(R.string.cooking_pantry_eyebrow),
                        palette = palette,
                        showAccentDot = true,
                    )
                    Text(
                        text = stringResource(R.string.cooking_pantry_title),
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = palette.content,
                    )
                    Text(
                        text = stringResource(R.string.cooking_pantry_subtitle),
                        style = MaterialTheme.typography.bodySmall,
                        color = palette.content.copy(alpha = 0.88f),
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        AcnhHeroEyebrowPill(
                            text = stringResource(R.string.cooking_pantry_selected_pill, selected.size),
                            palette = palette,
                        )
                        AcnhHeroEyebrowPill(
                            text = stringResource(R.string.cooking_pantry_ready_pill, state.readyToCook.size),
                            palette = palette,
                        )
                    }
                }
            }
        }

        item(span = { GridItemSpan(maxLineSpan) }, key = "pantry_picker") {
            AcnhCard(
                cornerRadius = 16.dp,
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = stringResource(R.string.cooking_pantry_picker_title),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                        )
                        if (selected.isNotEmpty()) {
                            AcnhTextButton(onClick = onClear) {
                                Text(stringResource(R.string.cooking_pantry_clear_count, selected.size))
                            }
                        }
                    }

                    state.atlasGroups.forEach { group ->
                        Text(
                            text = group.label,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            group.ingredients.forEach { ing ->
                                val nameEn = ing.nameEn ?: return@forEach
                                val isSelected = nameEn in selected
                                PantryIngredientChip(
                                    nameZh = ing.nameZh,
                                    imagePath = ing.image,
                                    selected = isSelected,
                                    onClick = {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        onToggleIngredient(nameEn)
                                    },
                                )
                            }
                        }
                    }
                }
            }
        }

        if (selected.isEmpty()) {
            item(span = { GridItemSpan(maxLineSpan) }, key = "pantry_empty") {
                AcnhEmptyState(
                    title = stringResource(R.string.cooking_pantry_empty_title),
                    subtitle = stringResource(R.string.cooking_pantry_empty_subtitle),
                    icon = AcnhIcons.Cooking,
                )
            }
        } else if (state.readyToCook.isEmpty() && state.oneMissingRecipes.isEmpty()) {
            item(span = { GridItemSpan(maxLineSpan) }, key = "pantry_no_match") {
                AcnhEmptyState(
                    title = stringResource(R.string.cooking_pantry_no_match_title),
                    subtitle = stringResource(R.string.cooking_pantry_no_match_subtitle),
                    icon = AcnhIcons.Cooking,
                    actionLabel = stringResource(R.string.cooking_pantry_clear_selected),
                    onAction = onClear,
                )
            }
        } else {
            if (state.readyToCook.isNotEmpty()) {
                item(span = { GridItemSpan(maxLineSpan) }, key = "pantry_ready_head") {
                    Text(
                        text = stringResource(R.string.cooking_pantry_ready_header, state.readyToCook.size),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
                items(
                    items = state.readyToCook,
                    key = { "ready_${it.recipe.id}" },
                    contentType = { "recipe_card" },
                ) { match ->
                    RecipeCardItem(
                        recipe = match.recipe,
                        categoryLabel = stringResource(R.string.cooking_pantry_ready_tag),
                        learned = match.recipe.id in state.learnedIds,
                        islandOrdinance = state.islandOrdinance,
                        batchMode = false,
                        selected = false,
                        onToggleLearned = { onToggleLearned(match.recipe.id) },
                        tagTone = AcnhTagTone.Positive,
                        onClick = { onOpenRecipe(match.recipe) },
                    )
                }
            }

            if (state.oneMissingRecipes.isNotEmpty()) {
                item(span = { GridItemSpan(maxLineSpan) }, key = "pantry_almost_head") {
                    Text(
                        text = stringResource(R.string.cooking_pantry_almost_header, state.oneMissingRecipes.size),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                    )
                }
                items(
                    items = state.oneMissingRecipes,
                    key = { "almost_${it.recipe.id}" },
                    contentType = { "recipe_card" },
                ) { match ->
                    RecipeCardItem(
                        recipe = match.recipe,
                        categoryLabel = stringResource(
                            R.string.cooking_pantry_missing_tag,
                            match.missingIngredientNames.firstOrNull().orEmpty(),
                        ),
                        learned = match.recipe.id in state.learnedIds,
                        islandOrdinance = state.islandOrdinance,
                        batchMode = false,
                        selected = false,
                        onToggleLearned = { onToggleLearned(match.recipe.id) },
                        tagTone = AcnhTagTone.Caution,
                        onClick = { onOpenRecipe(match.recipe) },
                    )
                }
            }
        }
    }
}

@Composable
private fun PantryIngredientChip(
    nameZh: String,
    imagePath: String?,
    selected: Boolean,
    onClick: () -> Unit,
) {
    val containerColor = if (selected) {
        MaterialTheme.colorScheme.secondaryContainer
    } else {
        MaterialTheme.colorScheme.surfaceContainerHigh
    }
    val contentColor = if (selected) {
        MaterialTheme.colorScheme.onSecondaryContainer
    } else {
        MaterialTheme.colorScheme.onSurface
    }
    val border = if (selected) {
        BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.55f))
    } else {
        BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    }

    Surface(
        onClick = onClick,
        shape = MaterialTheme.shapes.small,
        color = containerColor,
        contentColor = contentColor,
        border = border,
    ) {
        Row(
            modifier = Modifier
                .heightIn(min = 38.dp)
                .padding(start = 8.dp, end = 12.dp, top = 5.dp, bottom = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            if (imagePath != null) {
                AcnhAssetImage(
                    assetPath = imagePath,
                    contentDescription = null,
                    modifier = Modifier.size(26.dp),
                )
            }
            Text(
                text = nameZh,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            if (selected) {
                Icon(
                    imageVector = AcnhIcons.Check,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(16.dp),
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun RecipeDetailSheet(
    recipe: Recipe,
    ingredientsByNameEn: Map<String, Ingredient>,
    categoryLabel: String,
    learned: Boolean,
    islandOrdinance: IslandOrdinance = IslandOrdinance.None,
    onToggleLearned: () -> Unit,
    onFilterByIngredient: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    val haptic = LocalHapticFeedback.current
    var portions by remember(recipe.id) { mutableIntStateOf(1) }

    AcnhModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .acnhVerticalScroll()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Surface(
                    shape = MaterialTheme.shapes.medium,
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                    modifier = Modifier.size(80.dp),
                ) {
                    recipe.image?.let { img ->
                        AcnhAssetImage(
                            assetPath = img,
                            contentDescription = recipe.nameZh,
                            modifier = Modifier.padding(8.dp),
                        )
                    }
                }
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    val unitSell = islandOrdinance.applyBellPrice(recipe.sell)
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        AcnhStatusTag(
                            text = categoryLabel,
                            tone = if (recipe.category == "sweet") AcnhTagTone.Accent else AcnhTagTone.Positive,
                        )
                        AcnhStatusTag(
                            text = stringResource(R.string.cooking_detail_unit_price, formatBells(unitSell)),
                        )
                        if (islandOrdinance == IslandOrdinance.BellBoom) {
                            AcnhStatusTag(
                                text = stringResource(R.string.cooking_bell_boom_tag),
                                tone = AcnhTagTone.Positive,
                            )
                        }
                    }
                    Text(
                        text = recipe.nameZh,
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                    )
                    recipe.nameEn?.takeIf { !it.equals(recipe.nameZh, ignoreCase = true) }?.let { en ->
                        Text(
                            text = en,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.medium,
                color = MaterialTheme.colorScheme.surfaceContainerHigh,
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column {
                        Text(
                            text = stringResource(R.string.cooking_detail_batch_title),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                        )
                        AnimatedContent(
                            targetState = islandOrdinance.applyBellPrice(recipe.sell) * portions,
                            label = "total_bells_roll",
                        ) { bells ->
                            Text(
                                text = stringResource(R.string.cooking_detail_total_price, formatBells(bells)),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.SemiBold,
                            )
                        }
                    }

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        AcnhIconButton(
                            onClick = {
                                if (portions > 1) {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    portions--
                                }
                            },
                            enabled = portions > 1,
                            modifier = Modifier.testTag(AcnhTestTags.RECIPE_PORTION_DEC),
                        ) {
                            Icon(
                                AcnhIcons.Remove,
                                contentDescription = stringResource(R.string.cooking_detail_dec_portions),
                            )
                        }
                        AnimatedContent(
                            targetState = portions,
                            label = "portion_count_roll",
                        ) { count ->
                            Text(
                                text = stringResource(R.string.cooking_detail_portions_format, count),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                        AcnhIconButton(
                            onClick = {
                                if (portions < 20) {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    portions++
                                }
                            },
                            enabled = portions < 20,
                            modifier = Modifier.testTag(AcnhTestTags.RECIPE_PORTION_INC),
                        ) {
                            Icon(
                                AcnhIcons.Add,
                                contentDescription = stringResource(R.string.cooking_detail_inc_portions),
                            )
                        }
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = stringResource(R.string.cooking_detail_ingredients_header),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                )
                recipe.ingredients.forEach { item ->
                    val matchedIngredient = item.nameEn?.let { ingredientsByNameEn[it] }
                    AcnhCard(
                        onClick = { item.nameEn?.let(onFilterByIngredient) },
                        cornerRadius = 12.dp,
                        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            matchedIngredient?.image?.let { img ->
                                AcnhAssetImage(
                                    assetPath = img,
                                    contentDescription = item.nameZh,
                                    modifier = Modifier.size(32.dp),
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = item.nameZh ?: item.nameEn.orEmpty(),
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.SemiBold,
                                )
                                item.nameEn?.takeIf { !it.equals(item.nameZh, ignoreCase = true) }?.let {
                                    Text(
                                        text = it,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                            }
                            AnimatedContent(
                                targetState = item.quantity * portions,
                                label = "ing_qty_roll",
                            ) { qty ->
                                AcnhStatusTag(
                                    text = stringResource(R.string.cooking_detail_qty_format, qty),
                                    tone = AcnhTagTone.Positive,
                                    large = true,
                                )
                            }
                        }
                    }
                }
            }

            HorizontalDivider()
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                AcnhOutlinedButton(
                    onClick = onDismiss,
                    modifier = Modifier.weight(1f).heightIn(min = 48.dp),
                ) {
                    Text(stringResource(R.string.cooking_detail_done))
                }
                AcnhButton(
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        onToggleLearned()
                    },
                    modifier = Modifier.weight(1f).heightIn(min = 48.dp),
                ) {
                    Icon(
                        imageVector = if (learned) AcnhIcons.Check else AcnhIcons.Cooking,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        stringResource(
                            if (learned) R.string.cooking_status_learned else R.string.cooking_batch_mark_learned,
                        ),
                    )
                }
            }
        }
    }
}

private fun formatBells(amount: Int): String = String.format(Locale.US, "%,d", amount)
