package com.devil.acnhandbook.model

import kotlinx.serialization.Serializable

@Serializable
data class RecipeIngredient(
    val nameEn: String? = null,
    val nameZh: String? = null,
    val quantity: Int = 0,
)

@Serializable
data class Recipe(
    val id: String,
    val recipeInternalId: Int? = null,
    val craftedItemId: Int? = null,
    val nameEn: String? = null,
    val nameZh: String,
    val category: String? = null,
    val sell: Int = 0,
    val image: String? = null,
    val ingredients: List<RecipeIngredient> = emptyList(),
)

@Serializable
data class Ingredient(
    val id: String,
    val internalId: Int? = null,
    val nameEn: String? = null,
    val canonicalNameEn: String? = null,
    val nameZh: String,
    val category: String? = null,
    val recipeCount: Int = 0,
    val image: String? = null,
)

@Serializable
data class CookingCounts(
    val recipes: Int = 0,
    val savory: Int = 0,
    val sweet: Int = 0,
    val ingredients: Int = 0,
    val plantIngredients: Int = 0,
)

@Serializable
data class CookingCatalog(
    val version: Int = 1,
    val counts: CookingCounts = CookingCounts(),
    val sources: Map<String, String> = emptyMap(),
    val recipes: List<Recipe> = emptyList(),
    val ingredients: List<Ingredient> = emptyList(),
    val plantIngredients: List<Ingredient> = emptyList(),
)

@Serializable
data class IngredientAtlasCategory(
    val id: String,
    val label: String,
    val names: List<String> = emptyList(),
)

@Serializable
data class CookingGroups(
    val categoryLabels: Map<String, String> = emptyMap(),
    val ingredientCategoryLabels: Map<String, String> = emptyMap(),
    val ingredientAtlasCategories: List<IngredientAtlasCategory> = emptyList(),
    val sortLabels: Map<String, String> = emptyMap(),
)
