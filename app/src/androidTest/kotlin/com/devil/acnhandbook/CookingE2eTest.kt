package com.devil.acnhandbook

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.longClick
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTouchInput
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.devil.acnhandbook.designsystem.AcnhTestTags
import com.devil.acnhandbook.navigation.AcnhDestination
import org.junit.Rule
import org.junit.Test
import org.junit.rules.RuleChain
import org.junit.runner.RunWith

@OptIn(ExperimentalTestApi::class)
@RunWith(AndroidJUnit4::class)
class CookingE2eTest {

    private val composeRule = createAndroidComposeRule<MainActivity>()

    @get:Rule
    val ruleChain: RuleChain = RuleChain
        .outerRule(AcnhStateResetRule())
        .around(composeRule)

    @Test
    fun ingredientLookupReturnsToOriginalPortionsAndPantry() {
        composeRule.navigateToTab(AcnhDestination.Cooking)
        composeRule.waitUntilAtLeastOneExists(hasText("冰箱反查"), timeoutMillis = 10_000)
        composeRule.clickClickableText("冰箱反查")
        composeRule.onNode(verticalScrollListMatcher).performScrollToNode(hasText("苹果"))
        composeRule.clickClickableText("苹果")
        composeRule.onNode(verticalScrollListMatcher).performScrollToNode(hasText("苹果果酱"))
        composeRule.clickClickableText("苹果果酱")
        composeRule.waitUntilAtLeastOneExists(hasTestTag(AcnhTestTags.RECIPE_PORTION_INC), timeoutMillis = 5_000)
        repeat(2) { composeRule.onNodeWithTag(AcnhTestTags.RECIPE_PORTION_INC).performClick() }
        composeRule.waitUntilAtLeastOneExists(hasText("3 份"), timeoutMillis = 5_000)
        val ingredient = hasText("苹果") and hasText("× 9") and hasClickAction()
        composeRule.waitUntilAtLeastOneExists(ingredient, timeoutMillis = 5_000)
        composeRule.onNode(ingredient).performScrollTo().performClick()
        composeRule.waitUntilAtLeastOneExists(hasTestTag(AcnhTestTags.COOKING_GRID), timeoutMillis = 5_000)
        composeRule.pressSystemBack()
        composeRule.waitUntilAtLeastOneExists(hasText("3 份"), timeoutMillis = 5_000)
        composeRule.pressSystemBack()
        composeRule.waitUntilAtLeastOneExists(hasText("苹果果酱"), timeoutMillis = 5_000)
        composeRule.pressSystemBack()
        composeRule.navigateToTab(AcnhDestination.Cooking)
        composeRule.onNode(verticalScrollListMatcher).performScrollToNode(hasText("清空 (1)"))
    }

    @Test
    fun recipesSearchDetailPortionsAtlasCrossLinkPantryMatchAndBatch() {
        composeRule.navigateToTab(AcnhDestination.Cooking)
        composeRule.waitUntilAtLeastOneExists(hasText("料理食谱"), timeoutMillis = 10_000)

        // Search "磅蛋糕", open detail, increment portions, toggle learned.
        composeRule.performSearch("磅蛋糕")
        composeRule.openSearchResultCard(AcnhTestTags.COOKING_GRID, "磅蛋糕")
        composeRule.waitUntilAtLeastOneExists(hasTestTag(AcnhTestTags.RECIPE_PORTION_INC), timeoutMillis = 5_000)

        composeRule.onNodeWithTag(AcnhTestTags.RECIPE_PORTION_INC).performClick()
        composeRule.waitUntilAtLeastOneExists(hasText("2 份"), timeoutMillis = 5_000)
        composeRule.onNodeWithTag(AcnhTestTags.RECIPE_PORTION_DEC).performClick()
        composeRule.waitUntilAtLeastOneExists(hasText("1 份"), timeoutMillis = 5_000)

        composeRule.onAllNodes(hasText("标为已学会") and hasClickAction())
            .onFirst()
            .performScrollTo()
            .performClick()
        composeRule.waitUntilAtLeastOneExists(hasText("已学会"), timeoutMillis = 5_000)
        composeRule.pressSystemBack()

        // Switch to Ingredients Atlas, scroll to "面粉", and tap to verify cross-tab filter.
        composeRule.clickClickableText("食材图鉴")
        composeRule.waitUntilAtLeastOneExists(hasText("植物原料", substring = true), timeoutMillis = 5_000)
        composeRule.onNode(verticalScrollListMatcher).performScrollToNode(hasText("面粉"))
        composeRule.waitUntilAtLeastOneExists(hasText("面粉"), timeoutMillis = 5_000)
        composeRule.onAllNodes(hasText("面粉") and hasClickAction()).onFirst().performClick()
        composeRule.waitUntilAtLeastOneExists(hasText("全部料理", substring = true), timeoutMillis = 5_000)
        composeRule.onAllNodesWithText("面粉").onFirst().assertIsDisplayed()

        composeRule.clickClickableText("冰箱反查")
        composeRule.waitUntilAtLeastOneExists(hasText("冰箱现有食材反查"), timeoutMillis = 5_000)
        composeRule.onNode(verticalScrollListMatcher).performScrollToNode(hasText("面粉"))
        composeRule.clickClickableText("面粉")
        composeRule.clickClickableText("砂糖")
        composeRule.onNode(verticalScrollListMatcher)
            .performScrollToNode(hasText("食材种类匹配", substring = true))
        composeRule.waitUntilAtLeastOneExists(hasText("食材种类匹配", substring = true), timeoutMillis = 5_000)
        composeRule.onNode(verticalScrollListMatcher).performScrollToNode(hasText("清空 (2)"))
        composeRule.clickClickableText("清空 (2)")
        composeRule.onNode(verticalScrollListMatcher).performScrollToNode(hasText("先勾选手头拥有的食材"))
        composeRule.waitUntilAtLeastOneExists(hasText("先勾选手头拥有的食材"), timeoutMillis = 5_000)

        // Return to Recipes and test long-press batch selection on a recipe card.
        composeRule.clickClickableText("料理食谱")
        val recipeCard = longClickableCardMatcher and hasText("铃钱", substring = true)
        composeRule.onNodeWithTag(AcnhTestTags.COOKING_GRID).performScrollToNode(recipeCard)
        composeRule.waitUntilAtLeastOneExists(recipeCard, timeoutMillis = 5_000)
        composeRule.onAllNodes(recipeCard).onFirst().performTouchInput {
            longClick(position = Offset(centerX, height * 0.25f))
        }
        composeRule.waitUntilAtLeastOneExists(hasText("已选 1 项"), timeoutMillis = 5_000)
        composeRule.onNodeWithTag(AcnhTestTags.BATCH_EXIT).performClick()
        composeRule.waitUntilDoesNotExist(hasText("已选 1 项"), timeoutMillis = 5_000)
    }
}
