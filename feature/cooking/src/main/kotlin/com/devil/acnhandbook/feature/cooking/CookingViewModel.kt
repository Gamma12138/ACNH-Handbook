package com.devil.acnhandbook.feature.cooking

import androidx.annotation.StringRes
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.devil.acnhandbook.data.ContentDataSource
import com.devil.acnhandbook.data.store.ProgressRepository
import com.devil.acnhandbook.domain.save.CookingSave
import com.devil.acnhandbook.model.ContentCatalog
import com.devil.acnhandbook.model.CookingCatalog
import com.devil.acnhandbook.model.CookingGroups
import com.devil.acnhandbook.model.Ingredient
import com.devil.acnhandbook.model.IslandOrdinance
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

enum class CookingTab(@get:StringRes val labelRes: Int) {
    Recipes(R.string.cooking_tab_recipes),
    Ingredients(R.string.cooking_tab_ingredients),
    PantryMatch(R.string.cooking_tab_pantry),
}

enum class CookingCategoryFilter(val wire: String?, @get:StringRes val labelRes: Int) {
    All(null, R.string.cooking_category_all),
    Savory("savory", R.string.cooking_category_savory),
    Sweet("sweet", R.string.cooking_category_sweet),
}

enum class CookingStatusFilter(@get:StringRes val labelRes: Int) {
    All(R.string.cooking_status_all),
    Learned(R.string.cooking_status_learned),
    Unlearned(R.string.cooking_status_unlearned),
}

enum class CookingSortOrder(@get:StringRes val labelRes: Int) {
    NameZh(R.string.cooking_sort_name),
    IngredientsAsc(R.string.cooking_sort_ingredients_asc),
    SellDesc(R.string.cooking_sort_sell_desc),
    NameEn(R.string.cooking_sort_name_en),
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
    val status: CookingStatusFilter = CookingStatusFilter.All,
    val selectedIngredientEn: String? = null,
    val sort: CookingSortOrder = CookingSortOrder.NameZh,
    val pantryIngredientNames: Set<String> = emptySet(),
) {
    val hasRecipeFilter: Boolean
        get() = query.isNotBlank() ||
            category != CookingCategoryFilter.All ||
            status != CookingStatusFilter.All ||
            selectedIngredientEn != null ||
            sort != CookingSortOrder.NameZh
}

sealed interface CookingUiState {
    data object Loading : CookingUiState
    data class Error(val message: String?) : CookingUiState
    data class Ready(
        val filters: CookingFilterState,
        val catalog: CookingCatalog,
        val groups: CookingGroups,
        val recipes: List<Recipe>,
        val learnedIds: Set<String>,
        val learnedCount: Int,
        val totalCount: Int,
        val atlasGroups: List<IngredientAtlasGroupUi>,
        val ingredientsByNameEn: Map<String, Ingredient>,
        val ingredientMatches: List<FridgeMatchResult>,
        val oneMissingRecipes: List<FridgeMatchResult>,
        val islandOrdinance: IslandOrdinance = IslandOrdinance.None,
    ) : CookingUiState
}

@HiltViewModel
class CookingViewModel @Inject constructor(
    private val contentRepository: ContentDataSource,
    private val progressRepository: ProgressRepository,
    private val savedStateHandle: SavedStateHandle,
) : ViewModel() {

    private sealed interface LoadState {
        data object Loading : LoadState
        data class Loaded(
            val catalog: ContentCatalog,
            val ingredientsByNameEn: Map<String, Ingredient>,
            val atlasGroups: List<IngredientAtlasGroupUi>,
        ) : LoadState
        data class Failed(val message: String?) : LoadState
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
            status = savedStateHandle.get<String>(KEY_STATUS)
                ?.let { name -> CookingStatusFilter.entries.firstOrNull { it.name == name } }
                ?: CookingStatusFilter.All,
            selectedIngredientEn = savedStateHandle.get<String>(KEY_INGREDIENT),
            sort = savedStateHandle.get<String>(KEY_SORT)
                ?.let { name -> CookingSortOrder.entries.firstOrNull { it.name == name } }
                ?: CookingSortOrder.NameZh,
            pantryIngredientNames = savedStateHandle.get<List<String>>(KEY_PANTRY).orEmpty().toSet(),
        ),
    )

    val uiState: StateFlow<CookingUiState> = combine(
        loadState,
        progressRepository.cooking,
        filters,
        progressRepository.islandOrdinance,
    ) { state, cookingSave, currentFilters, ordinance ->
        when (state) {
            is LoadState.Loading -> CookingUiState.Loading
            is LoadState.Failed -> CookingUiState.Error(state.message)
            is LoadState.Loaded -> buildReadyState(state, cookingSave, currentFilters, ordinance)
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
                contentRepository.observeCatalog().collect { catalog ->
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
                }
            } catch (e: CancellationException) {
                throw e
            } catch (error: Throwable) {
                loadState.value = LoadState.Failed(error.message)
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

    fun setStatusFilter(status: CookingStatusFilter) {
        savedStateHandle[KEY_STATUS] = status.name
        filters.value = filters.value.copy(status = status)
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
        savedStateHandle[KEY_STATUS] = CookingStatusFilter.All.name
        savedStateHandle[KEY_INGREDIENT] = null
        savedStateHandle[KEY_SORT] = CookingSortOrder.NameZh.name
        filters.value = filters.value.copy(
            query = "",
            category = CookingCategoryFilter.All,
            status = CookingStatusFilter.All,
            selectedIngredientEn = null,
            sort = CookingSortOrder.NameZh,
        )
    }

    fun toggleLearned(recipeId: String) {
        viewModelScope.launch {
            progressRepository.updateCooking { current ->
                val updated = if (recipeId in current.learned) {
                    current.learned - recipeId
                } else {
                    current.learned + recipeId
                }
                CookingSave(learned = updated)
            }
        }
    }

    fun batchSetLearned(recipeIds: Set<String>, learned: Boolean) {
        if (recipeIds.isEmpty()) return
        viewModelScope.launch {
            progressRepository.updateCooking { current ->
                val updated = if (learned) {
                    current.learned + recipeIds.filterNot { it in current.learned }
                } else {
                    current.learned.filterNot { it in recipeIds }
                }
                CookingSave(learned = updated)
            }
        }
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
        savedStateHandle[KEY_STATUS] = CookingStatusFilter.All.name
        savedStateHandle[KEY_QUERY] = ""
        filters.value = filters.value.copy(
            selectedTab = CookingTab.Recipes,
            selectedIngredientEn = nameEn,
            category = CookingCategoryFilter.All,
            status = CookingStatusFilter.All,
            query = "",
        )
    }

    fun setIslandOrdinance(ordinance: IslandOrdinance) {
        viewModelScope.launch {
            progressRepository.saveIslandOrdinance(ordinance)
        }
    }

    private fun buildReadyState(
        loaded: LoadState.Loaded,
        cookingSave: CookingSave,
        filters: CookingFilterState,
        islandOrdinance: IslandOrdinance,
    ): CookingUiState.Ready {
        val catalog = loaded.catalog
        val cooking = catalog.cooking
        val groups = catalog.cookingGroups
        val ingredientMap = loaded.ingredientsByNameEn
        val learnedSet = cookingSave.learned.toHashSet()

        val query = filters.query.trim().lowercase(Locale.ROOT)
        val filteredRecipes = cooking.recipes.filter { recipe ->
            val matchesCategory = filters.category.wire == null || recipe.category == filters.category.wire
            val matchesStatus = when (filters.status) {
                CookingStatusFilter.All -> true
                CookingStatusFilter.Learned -> recipe.id in learnedSet
                CookingStatusFilter.Unlearned -> recipe.id !in learnedSet
            }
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
            matchesCategory && matchesStatus && matchesIng && matchesQuery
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
        val ingredientMatches = mutableListOf<FridgeMatchResult>()
        val oneMissing = mutableListOf<FridgeMatchResult>()
        if (selectedPantry.isNotEmpty()) {
            cooking.recipes.forEach { recipe ->
                val missing = recipe.ingredients.mapNotNull { ing ->
                    val en = ing.nameEn
                    if (en != null && en !in selectedPantry) ing.nameZh ?: en else null
                }
                when (missing.size) {
                    0 -> ingredientMatches += FridgeMatchResult(recipe, emptyList())
                    1 -> oneMissing += FridgeMatchResult(recipe, missing)
                }
            }
        }

        return CookingUiState.Ready(
            filters = filters,
            catalog = cooking,
            groups = groups,
            recipes = sortedRecipes,
            learnedIds = learnedSet,
            learnedCount = learnedSet.size,
            totalCount = cooking.recipes.size,
            atlasGroups = atlasGroups,
            ingredientsByNameEn = ingredientMap,
            ingredientMatches = ingredientMatches.sortedByDescending { it.recipe.sell },
            oneMissingRecipes = oneMissing.sortedBy { it.recipe.nameZh },
            islandOrdinance = islandOrdinance,
        )
    }

    companion object {
        private const val KEY_TAB = "cooking_tab"
        private const val KEY_QUERY = "cooking_query"
        private const val KEY_CATEGORY = "cooking_category"
        private const val KEY_STATUS = "cooking_status"
        const val KEY_INGREDIENT = "cooking_ingredient"
        private const val KEY_SORT = "cooking_sort"
        private const val KEY_PANTRY = "cooking_pantry"
    }
}
