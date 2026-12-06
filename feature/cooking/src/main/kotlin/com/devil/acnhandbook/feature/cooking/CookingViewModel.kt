package com.devil.acnhandbook.feature.cooking

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.devil.acnhandbook.data.ContentDataSource
import com.devil.acnhandbook.model.ContentCatalog
import com.devil.acnhandbook.model.CookingCatalog
import com.devil.acnhandbook.model.CookingGroups
import com.devil.acnhandbook.model.Ingredient
import com.devil.acnhandbook.model.Recipe
import dagger.hilt.android.lifecycle.HiltViewModel
import java.util.Locale
import javax.inject.Inject
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class CookingTab(val label: String) {
    Recipes("料理食谱"),
    Ingredients("食材图鉴"),
    PantryMatch("冰箱反查"),
}

enum class CookingCategoryFilter(val wire: String?, val label: String) {
    All(null, "全部"),
    Savory("savory", "咸味"),
    Sweet("sweet", "甜味"),
}

enum class CookingSortOrder(val label: String) {
    NameZh("中文名"),
    IngredientsAsc("食材数量"),
    SellDesc("售价从高到低"),
    NameEn("英文名"),
}

data class IngredientAtlasGroupUi(
    val id: String,
    val label: String,
    val ingredients: List<Ingredient>,
)

data class FridgeMatchResult(
    val recipe: Recipe,
    val missingIngredientNames: List<String>,
)

data class CookingFilterState(
    val selectedTab: CookingTab = CookingTab.Recipes,
    val query: String = "",
    val category: CookingCategoryFilter = CookingCategoryFilter.All,
    val selectedIngredientEn: String? = null,
    val sort: CookingSortOrder = CookingSortOrder.NameZh,
    val pantryIngredientNames: Set<String> = emptySet(),
) {
    val hasRecipeFilter: Boolean
        get() = query.isNotBlank() ||
            category != CookingCategoryFilter.All ||
            selectedIngredientEn != null ||
            sort != CookingSortOrder.NameZh
}

sealed interface CookingUiState {
    data object Loading : CookingUiState
    data class Error(val message: String) : CookingUiState
    data class Ready(
        val filters: CookingFilterState,
        val catalog: CookingCatalog,
        val groups: CookingGroups,
        val recipes: List<Recipe>,
        val atlasGroups: List<IngredientAtlasGroupUi>,
        val ingredientsByNameEn: Map<String, Ingredient>,
        val readyToCook: List<FridgeMatchResult>,
        val oneMissingRecipes: List<FridgeMatchResult>,
    ) : CookingUiState
}

@HiltViewModel
class CookingViewModel @Inject constructor(
    private val contentRepository: ContentDataSource,
    private val savedStateHandle: SavedStateHandle,
) : ViewModel() {

    private sealed interface LoadState {
        data object Loading : LoadState
        data class Loaded(
            val catalog: ContentCatalog,
            val ingredientsByNameEn: Map<String, Ingredient>,
            val atlasGroups: List<IngredientAtlasGroupUi>,
        ) : LoadState
        data class Failed(val message: String) : LoadState
    }

    private val loadState = MutableStateFlow<LoadState>(LoadState.Loading)
    private var loadJob: Job? = null
    private val filters = MutableStateFlow(
        CookingFilterState(
            selectedTab = savedStateHandle.get<String>(KEY_TAB)
                ?.let { name -> CookingTab.entries.firstOrNull { it.name == name } }
                ?: CookingTab.Recipes,
            query = savedStateHandle.get<String>(KEY_QUERY).orEmpty(),
            category = savedStateHandle.get<String>(KEY_CATEGORY)
                ?.let { name -> CookingCategoryFilter.entries.firstOrNull { it.name == name } }
                ?: CookingCategoryFilter.All,
            selectedIngredientEn = savedStateHandle.get<String>(KEY_INGREDIENT),
            sort = savedStateHandle.get<String>(KEY_SORT)
                ?.let { name -> CookingSortOrder.entries.firstOrNull { it.name == name } }
                ?: CookingSortOrder.NameZh,
            pantryIngredientNames = savedStateHandle.get<List<String>>(KEY_PANTRY).orEmpty().toSet(),
        ),
    )

    val uiState: StateFlow<CookingUiState> = combine(
        loadState,
        filters,
    ) { state, currentFilters ->
        when (state) {
            is LoadState.Loading -> CookingUiState.Loading
            is LoadState.Failed -> CookingUiState.Error(state.message)
            is LoadState.Loaded -> buildReadyState(state, currentFilters)
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = CookingUiState.Loading,
    )

    init {
        retryLoad()
    }

    fun retryLoad() {
        loadJob?.cancel()
        loadState.value = LoadState.Loading
        loadJob = viewModelScope.launch {
            try {
                val catalog = contentRepository.loadCatalog()
                val ingredientMap = catalog.cooking.ingredients.mapNotNull { ing ->
                    ing.nameEn?.let { it to ing }
                }.toMap()
                val atlasGroups = catalog.cookingGroups.ingredientAtlasCategories.map { group ->
                    IngredientAtlasGroupUi(
                        id = group.id,
                        label = group.label,
                        ingredients = group.names.mapNotNull { ingredientMap[it] },
                    )
                }
                loadState.value = LoadState.Loaded(
                    catalog = catalog,
                    ingredientsByNameEn = ingredientMap,
                    atlasGroups = atlasGroups,
                )
            } catch (e: CancellationException) {
                throw e
            } catch (error: Throwable) {
                loadState.value = LoadState.Failed(error.message ?: "无法加载料理图鉴数据")
            }
        }
    }

    fun selectTab(tab: CookingTab) {
        savedStateHandle[KEY_TAB] = tab.name
        filters.value = filters.value.copy(selectedTab = tab)
    }

    fun setQuery(query: String) {
        savedStateHandle[KEY_QUERY] = query
        filters.value = filters.value.copy(query = query)
    }

    fun setCategory(category: CookingCategoryFilter) {
        savedStateHandle[KEY_CATEGORY] = category.name
        filters.value = filters.value.copy(category = category)
    }

    fun setSelectedIngredient(nameEn: String?) {
        savedStateHandle[KEY_INGREDIENT] = nameEn
        filters.value = filters.value.copy(selectedIngredientEn = nameEn)
    }

    fun setSortOrder(sort: CookingSortOrder) {
        savedStateHandle[KEY_SORT] = sort.name
        filters.value = filters.value.copy(sort = sort)
    }

    fun resetRecipeFilters() {
        savedStateHandle[KEY_QUERY] = ""
        savedStateHandle[KEY_CATEGORY] = CookingCategoryFilter.All.name
        savedStateHandle[KEY_INGREDIENT] = null
        savedStateHandle[KEY_SORT] = CookingSortOrder.NameZh.name
        filters.value = filters.value.copy(
            query = "",
            category = CookingCategoryFilter.All,
            selectedIngredientEn = null,
            sort = CookingSortOrder.NameZh,
        )
    }

    fun togglePantryIngredient(nameEn: String) {
        val current = filters.value.pantryIngredientNames
        val updated = if (nameEn in current) current - nameEn else current + nameEn
        savedStateHandle[KEY_PANTRY] = updated.toList()
        filters.value = filters.value.copy(pantryIngredientNames = updated)
    }

    fun clearPantryIngredients() {
        savedStateHandle[KEY_PANTRY] = emptyList<String>()
        filters.value = filters.value.copy(pantryIngredientNames = emptySet())
    }

    fun inspectRecipesUsingIngredient(nameEn: String) {
        savedStateHandle[KEY_TAB] = CookingTab.Recipes.name
        savedStateHandle[KEY_INGREDIENT] = nameEn
        savedStateHandle[KEY_CATEGORY] = CookingCategoryFilter.All.name
        savedStateHandle[KEY_QUERY] = ""
        filters.value = filters.value.copy(
            selectedTab = CookingTab.Recipes,
            selectedIngredientEn = nameEn,
            category = CookingCategoryFilter.All,
            query = "",
        )
    }

    private fun buildReadyState(
        loaded: LoadState.Loaded,
        filters: CookingFilterState,
    ): CookingUiState.Ready {
        val catalog = loaded.catalog
        val cooking = catalog.cooking
        val groups = catalog.cookingGroups
        val ingredientMap = loaded.ingredientsByNameEn

        val query = filters.query.trim().lowercase(Locale.ROOT)
        val filteredRecipes = cooking.recipes.filter { recipe ->
            val matchesCategory = filters.category.wire == null || recipe.category == filters.category.wire
            val matchesIng = filters.selectedIngredientEn == null ||
                recipe.ingredients.any { it.nameEn == filters.selectedIngredientEn }
            val matchesQuery = query.isEmpty() ||
                recipe.nameZh.lowercase(Locale.ROOT).contains(query) ||
                (recipe.nameEn?.lowercase(Locale.ROOT)?.contains(query) == true) ||
                (groups.categoryLabels[recipe.category]?.lowercase(Locale.ROOT)?.contains(query) == true) ||
                recipe.ingredients.any { ing ->
                    (ing.nameZh?.lowercase(Locale.ROOT)?.contains(query) == true) ||
                        (ing.nameEn?.lowercase(Locale.ROOT)?.contains(query) == true)
                }
            matchesCategory && matchesIng && matchesQuery
        }

        val sortedRecipes = when (filters.sort) {
            CookingSortOrder.NameZh -> filteredRecipes.sortedBy { it.nameZh }
            CookingSortOrder.IngredientsAsc -> filteredRecipes.sortedWith(
                compareBy<Recipe> { it.ingredients.size }.thenBy { it.nameZh },
            )
            CookingSortOrder.SellDesc -> filteredRecipes.sortedWith(
                compareByDescending<Recipe> { it.sell }.thenBy { it.nameZh },
            )
            CookingSortOrder.NameEn -> filteredRecipes.sortedBy { it.nameEn ?: it.nameZh }
        }

        val atlasGroups = loaded.atlasGroups

        val selectedPantry = filters.pantryIngredientNames
        val readyToCook = mutableListOf<FridgeMatchResult>()
        val oneMissing = mutableListOf<FridgeMatchResult>()
        if (selectedPantry.isNotEmpty()) {
            cooking.recipes.forEach { recipe ->
                val missing = recipe.ingredients.mapNotNull { ing ->
                    val en = ing.nameEn
                    if (en != null && en !in selectedPantry) ing.nameZh ?: en else null
                }
                when (missing.size) {
                    0 -> readyToCook += FridgeMatchResult(recipe, emptyList())
                    1 -> oneMissing += FridgeMatchResult(recipe, missing)
                }
            }
        }

        return CookingUiState.Ready(
            filters = filters,
            catalog = cooking,
            groups = groups,
            recipes = sortedRecipes,
            atlasGroups = atlasGroups,
            ingredientsByNameEn = ingredientMap,
            readyToCook = readyToCook.sortedByDescending { it.recipe.sell },
            oneMissingRecipes = oneMissing.sortedBy { it.recipe.nameZh },
        )
    }

    private companion object {
        const val KEY_TAB = "cooking_tab"
        const val KEY_QUERY = "cooking_query"
        const val KEY_CATEGORY = "cooking_category"
        const val KEY_INGREDIENT = "cooking_ingredient"
        const val KEY_SORT = "cooking_sort"
        const val KEY_PANTRY = "cooking_pantry"
    }
}
