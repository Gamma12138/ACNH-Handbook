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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.SecondaryTabRow
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.devil.acnhandbook.designsystem.AcnhAssetImage
import com.devil.acnhandbook.designsystem.AcnhEmptyState
import com.devil.acnhandbook.designsystem.AcnhHeroEyebrowPill
import com.devil.acnhandbook.designsystem.AcnhHeroPalette
import com.devil.acnhandbook.designsystem.AcnhHeroSurface
import com.devil.acnhandbook.designsystem.AcnhIcons
import com.devil.acnhandbook.designsystem.AcnhStatusTag
import com.devil.acnhandbook.designsystem.AcnhTagTone
import com.devil.acnhandbook.designsystem.rememberAcnhAdaptiveLayout
import com.devil.acnhandbook.designsystem.rememberAcnhModalSheetState
import com.devil.acnhandbook.model.Ingredient
import com.devil.acnhandbook.model.Recipe

@Composable
internal fun CookingScreen(
    state: CookingUiState.Ready,
    onSelectTab: (CookingTab) -> Unit,
    onQueryChange: (String) -> Unit,
    onCategoryChange: (CookingCategoryFilter) -> Unit,
    onSelectedIngredientChange: (String?) -> Unit,
    onSortOrderChange: (CookingSortOrder) -> Unit,
    onResetFilters: () -> Unit,
    onTogglePantryIngredient: (String) -> Unit,
    onClearPantryIngredients: () -> Unit,
    onInspectRecipesUsingIngredient: (String) -> Unit,
) {
    val adaptive = rememberAcnhAdaptiveLayout()
    val compactHeight = adaptive.isCompactHeight
    var selectedRecipeId by rememberSaveable { mutableStateOf<String?>(null) }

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
                    modifier = Modifier.weight(1f),
                )
                if (state.filters.selectedTab == CookingTab.Recipes) {
                    CookingSearchField(
                        query = state.filters.query,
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
                    onSelectedIngredientChange = onSelectedIngredientChange,
                    onSortOrderChange = onSortOrderChange,
                    onResetFilters = onResetFilters,
                    onOpenRecipe = { selectedRecipeId = it.id },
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
                    onClear = onClearPantryIngredients,
                    onOpenRecipe = { selectedRecipeId = it.id },
                )
            }
        }
    }

    selectedRecipe?.let { recipe ->
        RecipeDetailSheet(
            recipe = recipe,
            ingredientsByNameEn = state.ingredientsByNameEn,
            categoryLabel = state.groups.categoryLabels[recipe.category] ?: "料理",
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
) {
    SingleChoiceSegmentedButtonRow(modifier = modifier) {
        CookingTab.entries.forEachIndexed { index, tab ->
            SegmentedButton(
                selected = selected == tab,
                onClick = { onSelect(tab) },
                shape = SegmentedButtonDefaults.itemShape(index = index, count = CookingTab.entries.size),
            ) {
                Text(tab.label, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }
    }
}

@Composable
private fun RecipesTabContent(
    state: CookingUiState.Ready,
    compactHeight: Boolean,
    onQueryChange: (String) -> Unit,
    onCategoryChange: (CookingCategoryFilter) -> Unit,
    onSelectedIngredientChange: (String?) -> Unit,
    onSortOrderChange: (CookingSortOrder) -> Unit,
    onResetFilters: () -> Unit,
    onOpenRecipe: (Recipe) -> Unit,
) {
    val heroDishes = remember(state.catalog.recipes) {
        listOf("apple pie", "mushroom potage", "tomato curry", "fruit pizza").mapNotNull { en ->
            state.catalog.recipes.firstOrNull { it.nameEn == en }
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
                CookingSearchField(
                    query = state.filters.query,
                    onQueryChange = onQueryChange,
                    modifier = Modifier.fillMaxWidth(),
                )
                CookingCategoryTabs(
                    state = state,
                    onCategoryChange = onCategoryChange,
                )
            }
        }

        LazyVerticalGrid(
            columns = GridCells.Adaptive(minSize = 156.dp),
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                start = 16.dp,
                end = 16.dp,
                top = 10.dp,
                bottom = 24.dp,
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
                    onSelectedIngredientChange = onSelectedIngredientChange,
                    onSortOrderChange = onSortOrderChange,
                    onReset = onResetFilters,
                )
            }

            item(span = { GridItemSpan(maxLineSpan) }, key = "cooking_hero") {
                CookingHeroHeader(
                    heroDishes = heroDishes,
                    onDishClick = onOpenRecipe,
                )
            }

            item(span = { GridItemSpan(maxLineSpan) }, key = "cooking_count") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = when (state.filters.category) {
                            CookingCategoryFilter.All -> "全部料理"
                            CookingCategoryFilter.Savory -> "咸味料理"
                            CookingCategoryFilter.Sweet -> "甜味料理"
                        },
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = "匹配 ${state.recipes.size} / ${state.catalog.counts.recipes} 道",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            if (state.recipes.isEmpty()) {
                item(span = { GridItemSpan(maxLineSpan) }, key = "cooking_empty") {
                    AcnhEmptyState(
                        title = "没有找到符合条件的料理",
                        subtitle = "试试清除指定食材或关键词后再看",
                        icon = AcnhIcons.Cooking,
                        actionLabel = if (state.filters.hasRecipeFilter) "重置筛选" else null,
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
                        categoryLabel = state.groups.categoryLabels[recipe.category] ?: "料理",
                        onClick = { onOpenRecipe(recipe) },
                    )
                }
            }
        }
    }
}

@Composable
private fun CookingHeroHeader(
    heroDishes: List<Recipe>,
    onDishClick: (Recipe) -> Unit,
) {
    AcnhHeroSurface { palette ->
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                AcnhHeroEyebrowPill(
                    text = "ISLAND KITCHEN & PANTRY",
                    palette = palette,
                    showAccentDot = true,
                )
                Text(
                    text = "料理图鉴",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = palette.content,
                )
                Text(
                    text = "循着岛上的四季食材，把 2.0 版本的每一道料理端上餐桌",
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.content.copy(alpha = 0.88f),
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
    SecondaryTabRow(
        selectedTabIndex = state.filters.category.ordinal,
        containerColor = MaterialTheme.colorScheme.surface,
    ) {
        CookingCategoryFilter.entries.forEach { cat ->
            val count = when (cat) {
                CookingCategoryFilter.All -> state.catalog.counts.recipes
                CookingCategoryFilter.Savory -> state.catalog.counts.savory
                CookingCategoryFilter.Sweet -> state.catalog.counts.sweet
            }
            Tab(
                selected = state.filters.category == cat,
                onClick = { onCategoryChange(cat) },
                text = { Text("${cat.label} $count", maxLines = 1) },
            )
        }
    }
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
            var ingMenuOpen by remember { mutableStateOf(false) }
            val activeIngLabel = state.filters.selectedIngredientEn
                ?.let { state.ingredientsByNameEn[it]?.nameZh ?: it }
                ?: "指定食材"
            Box {
                FilterChip(
                    selected = state.filters.selectedIngredientEn != null,
                    onClick = { ingMenuOpen = true },
                    label = { Text(activeIngLabel) },
                    trailingIcon = {
                        Icon(AcnhIcons.ExpandMore, contentDescription = null, modifier = Modifier.size(16.dp))
                    },
                )
                DropdownMenu(
                    expanded = ingMenuOpen,
                    onDismissRequest = { ingMenuOpen = false },
                ) {
                    DropdownMenuItem(
                        text = { Text("任意食材") },
                        onClick = {
                            ingMenuOpen = false
                            onSelectedIngredientChange(null)
                        },
                    )
                    state.catalog.ingredients.forEach { ing ->
                        val nameEn = ing.nameEn ?: return@forEach
                        DropdownMenuItem(
                            text = { Text("${ing.nameZh} (${ing.recipeCount})") },
                            onClick = {
                                ingMenuOpen = false
                                onSelectedIngredientChange(nameEn)
                            },
                        )
                    }
                }
            }

            var sortMenuOpen by remember { mutableStateOf(false) }
            Box {
                FilterChip(
                    selected = state.filters.sort != CookingSortOrder.NameZh,
                    onClick = { sortMenuOpen = true },
                    label = { Text(state.filters.sort.label) },
                    trailingIcon = {
                        Icon(AcnhIcons.ExpandMore, contentDescription = null, modifier = Modifier.size(16.dp))
                    },
                )
                DropdownMenu(
                    expanded = sortMenuOpen,
                    onDismissRequest = { sortMenuOpen = false },
                ) {
                    CookingSortOrder.entries.forEach { order ->
                        DropdownMenuItem(
                            text = { Text(order.label) },
                            onClick = {
                                sortMenuOpen = false
                                onSortOrderChange(order)
                            },
                        )
                    }
                }
            }

            AnimatedVisibility(visible = state.filters.hasRecipeFilter) {
                FilterChip(
                    selected = false,
                    onClick = onReset,
                    leadingIcon = {
                        Icon(Icons.Filled.Close, contentDescription = null, modifier = Modifier.size(16.dp))
                    },
                    label = { Text("重置") },
                )
            }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun RecipeCardItem(
    recipe: Recipe,
    categoryLabel: String,
    tagTone: AcnhTagTone = if (recipe.category == "sweet") AcnhTagTone.Accent else AcnhTagTone.Positive,
    onClick: () -> Unit,
) {
    OutlinedCard(
        onClick = onClick,
        shape = MaterialTheme.shapes.medium,
        border = BorderStroke(
            width = 1.dp,
            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f),
        ),
        colors = CardDefaults.outlinedCardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        ),
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(104.dp),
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

            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = recipe.nameZh,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                recipe.nameEn?.let { en ->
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
                    text = "${recipe.sell} 铃钱",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                    maxLines = 1,
                )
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
        modifier = Modifier.fillMaxSize(),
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
                        text = "COOKING INGREDIENTS ATLAS",
                        palette = palette,
                        showAccentDot = true,
                    )
                    Text(
                        text = "食材图鉴",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = palette.content,
                    )
                    Text(
                        text = "按植物、海鲜与基础加工分类查找，点击食材可直接查看相关料理",
                        style = MaterialTheme.typography.bodySmall,
                        color = palette.content.copy(alpha = 0.88f),
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        AcnhHeroEyebrowPill(text = "共 ${state.catalog.counts.ingredients} 种食材", palette = palette)
                        AcnhHeroEyebrowPill(text = "植物原料 ${state.catalog.counts.plantIngredients} 种", palette = palette)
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
                        text = "${group.ingredients.size} 种",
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
                ElevatedCard(
                    onClick = { onIngredientClick(ing) },
                    shape = MaterialTheme.shapes.medium,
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
                            text = "${ing.recipeCount} 道料理",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary,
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
    onClear: () -> Unit,
    onOpenRecipe: (Recipe) -> Unit,
) {
    val haptic = LocalHapticFeedback.current
    val selected = state.filters.pantryIngredientNames

    LazyVerticalGrid(
        columns = GridCells.Adaptive(minSize = 156.dp),
        modifier = Modifier.fillMaxSize(),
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
                        text = "SMART PANTRY MATCH",
                        palette = palette,
                        showAccentDot = true,
                    )
                    Text(
                        text = "冰箱现有食材反查",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = palette.content,
                    )
                    Text(
                        text = "勾选包里或收纳里的现有食材，立刻算出可直接下锅和只差 1 种材料的料理",
                        style = MaterialTheme.typography.bodySmall,
                        color = palette.content.copy(alpha = 0.88f),
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        AcnhHeroEyebrowPill(text = "已选 ${selected.size} 种食材", palette = palette)
                        AcnhHeroEyebrowPill(text = "立即可做 ${state.readyToCook.size} 道", palette = palette)
                    }
                }
            }
        }

        item(span = { GridItemSpan(maxLineSpan) }, key = "pantry_picker") {
            Surface(
                shape = MaterialTheme.shapes.medium,
                color = MaterialTheme.colorScheme.surfaceContainerLow,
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
                            text = "点选已有食材",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                        )
                        if (selected.isNotEmpty()) {
                            TextButton(onClick = onClear) {
                                Text("清空 (${selected.size})")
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
                    title = "先勾选手头拥有的食材",
                    subtitle = "点击上方如面粉、砂糖、番茄或海鲜，系统会自动配对可制作的料理",
                    icon = AcnhIcons.Cooking,
                )
            }
        } else {
            if (state.readyToCook.isNotEmpty()) {
                item(span = { GridItemSpan(maxLineSpan) }, key = "pantry_ready_head") {
                    Text(
                        text = "材料齐备 · 立即可做 (${state.readyToCook.size} 道)",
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
                        categoryLabel = "材料齐备",
                        tagTone = AcnhTagTone.Positive,
                        onClick = { onOpenRecipe(match.recipe) },
                    )
                }
            }

            if (state.oneMissingRecipes.isNotEmpty()) {
                item(span = { GridItemSpan(maxLineSpan) }, key = "pantry_almost_head") {
                    Text(
                        text = "仅差 1 种材料 (${state.oneMissingRecipes.size} 道)",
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
                        categoryLabel = "缺 ${match.missingIngredientNames.firstOrNull().orEmpty()}",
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
        MaterialTheme.colorScheme.surface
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun RecipeDetailSheet(
    recipe: Recipe,
    ingredientsByNameEn: Map<String, Ingredient>,
    categoryLabel: String,
    onFilterByIngredient: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    val sheetState = rememberAcnhModalSheetState()
    val haptic = LocalHapticFeedback.current
    var portions by remember(recipe.id) { mutableIntStateOf(1) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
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
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        AcnhStatusTag(
                            text = categoryLabel,
                            tone = if (recipe.category == "sweet") AcnhTagTone.Accent else AcnhTagTone.Positive,
                        )
                        AcnhStatusTag(text = "单份 ${recipe.sell} 铃钱")
                    }
                    Text(
                        text = recipe.nameZh,
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                    )
                    recipe.nameEn?.let { en ->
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
                color = MaterialTheme.colorScheme.surfaceContainer,
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column {
                        Text(
                            text = "批量烹饪份数换算",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                        )
                        AnimatedContent(
                            targetState = recipe.sell * portions,
                            label = "total_bells_roll",
                        ) { bells ->
                            Text(
                                text = "总售价 $bells 铃钱",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.SemiBold,
                            )
                        }
                    }

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        FilledTonalIconButton(
                            onClick = {
                                if (portions > 1) {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    portions--
                                }
                            },
                            enabled = portions > 1,
                        ) {
                            Icon(AcnhIcons.Remove, contentDescription = "减少份数")
                        }
                        AnimatedContent(
                            targetState = portions,
                            label = "portion_count_roll",
                        ) { count ->
                            Text(
                                text = "${count} 份",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                        FilledTonalIconButton(
                            onClick = {
                                if (portions < 20) {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    portions++
                                }
                            },
                            enabled = portions < 20,
                        ) {
                            Icon(AcnhIcons.Add, contentDescription = "增加份数")
                        }
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "所需食材清单 (点击食材筛选同款料理)",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                )
                recipe.ingredients.forEach { item ->
                    val matchedIngredient = item.nameEn?.let { ingredientsByNameEn[it] }
                    OutlinedCard(
                        onClick = { item.nameEn?.let(onFilterByIngredient) },
                        shape = MaterialTheme.shapes.small,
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
                                item.nameEn?.let {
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
                                    text = "× $qty",
                                    tone = AcnhTagTone.Positive,
                                    large = true,
                                )
                            }
                        }
                    }
                }
            }

            HorizontalDivider()
            Button(
                onClick = onDismiss,
                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
            ) {
                Text("完成查看")
            }
        }
    }
}

@Composable
private fun CookingSearchField(
    query: String,
    onQueryChange: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    OutlinedTextField(
        value = query,
        onValueChange = onQueryChange,
        modifier = modifier,
        singleLine = true,
        shape = MaterialTheme.shapes.large,
        leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
        trailingIcon = {
            if (query.isNotEmpty()) {
                IconButton(onClick = { onQueryChange("") }) {
                    Icon(Icons.Filled.Close, contentDescription = "清除搜索")
                }
            }
        },
        placeholder = {
            Text(
                text = "搜索料理名称或所需食材",
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        },
        colors = OutlinedTextFieldDefaults.colors(
            focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
            unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
        ),
    )
}
