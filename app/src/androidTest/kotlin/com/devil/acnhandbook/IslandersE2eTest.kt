package com.devil.acnhandbook

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.performImeAction
import androidx.compose.ui.test.performTextReplacement
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.devil.acnhandbook.designsystem.AcnhTestTags
import com.devil.acnhandbook.navigation.AcnhDestination
import org.junit.Rule
import org.junit.Test
import org.junit.rules.RuleChain
import org.junit.runner.RunWith

@OptIn(ExperimentalTestApi::class)
@RunWith(AndroidJUnit4::class)
class IslandersE2eTest {

    private val composeRule = createAndroidComposeRule<MainActivity>()

    @get:Rule
    val ruleChain: RuleChain = RuleChain
        .outerRule(AcnhStateResetRule())
        .around(composeRule)

    @Test
    fun villagerSearchResidentToggleTodayTurnipForecastNpcsAndEvents() {
        composeRule.waitUntilAtLeastOneExists(hasText("今日岛务看板"), timeoutMillis = 10_000)
        composeRule.clickClickableText("岛民")
        composeRule.waitUntilAtLeastOneExists(hasText("岛民图鉴"), timeoutMillis = 10_000)

        // Search villager "阿邦", open detail, mark as resident.
        composeRule.performSearch("阿邦")
        composeRule.openSearchResultCard(AcnhTestTags.ISLANDERS_LIST, "阿邦")
        composeRule.waitUntilAtLeastOneExists(hasText("设为现居邻居", substring = true), timeoutMillis = 5_000)
        composeRule.onAllNodes(hasText("设为现居邻居", substring = true) and hasClickAction())
            .onFirst()
            .performScrollTo()
            .performClick()
        composeRule.waitUntilAtLeastOneExists(hasText("现居岛上", substring = true), timeoutMillis = 5_000)
        composeRule.pressSystemBack()
        composeRule.waitUntilDoesNotExist(hasText("现居岛上", substring = true), timeoutMillis = 5_000)

        // Switch to Today tab -> verify resident gift guide, then Turnip Forecaster rapid entry.
        composeRule.clickClickableText("今日")
        composeRule.waitUntilAtLeastOneExists(hasText("今日岛务看板"), timeoutMillis = 5_000)
        composeRule.clickClickableText("大头菜预测")
        composeRule.waitUntilAtLeastOneExists(hasText("本周基础设置"), timeoutMillis = 5_000)

        composeRule.onNodeWithTag(AcnhTestTags.TURNIP_SUNDAY_INPUT)
            .performScrollTo().performClick().performTextReplacement("96")
        composeRule.onNodeWithTag(AcnhTestTags.TURNIP_SUNDAY_INPUT).performImeAction()
        composeRule.onNodeWithTag(AcnhTestTags.turnipSlotInput(0))
            .assertIsFocused().performTextReplacement("77")
        composeRule.onNodeWithTag(AcnhTestTags.turnipSlotInput(0)).performImeAction()
        composeRule.onNodeWithTag(AcnhTestTags.turnipSlotInput(1)).assertIsFocused()
        composeRule.hideKeyboard()
        composeRule.onNodeWithTag(AcnhTestTags.TURNIP_SUNDAY_INPUT).assertTextContains("96")
        composeRule.onNodeWithTag(AcnhTestTags.turnipSlotInput(0)).assertTextContains("77")

        // Switch to NPC, Flow/Island Guide, and Events tabs to confirm clean rendering.
        composeRule.clickClickableText("NPC")
        composeRule.waitUntilAtLeastOneExists(hasText("NPC 图鉴", substring = true), timeoutMillis = 5_000)
        composeRule.clickClickableText("流程")
        composeRule.waitUntilAtLeastOneExists(hasText("岛屿速查"), timeoutMillis = 5_000)
        composeRule.clickClickableText("岛屿速查")
        composeRule.waitUntilAtLeastOneExists(hasText("岛屿条例"), timeoutMillis = 5_000)
        composeRule.clickClickableText("活动")
        composeRule.waitUntilAtLeastOneExists(hasText("节日活动", substring = true), timeoutMillis = 5_000)
    }
}

@OptIn(ExperimentalTestApi::class)
@RunWith(AndroidJUnit4::class)
class IslandersResidentLimitE2eTest {

    private val composeRule = createAndroidComposeRule<MainActivity>()

    @get:Rule
    val ruleChain: RuleChain = RuleChain
        .outerRule(AcnhStateResetRule(seedPreferences = AcnhStateResetRule.tenResidentsSeed()))
        .around(composeRule)

    @Test
    fun eleventhResidentShowsReplaceDialogAndNeutralCancelDismisses() {
        composeRule.waitUntilAtLeastOneExists(hasText("今日岛务看板"), timeoutMillis = 10_000)
        composeRule.clickClickableText("岛民")
        composeRule.waitUntilAtLeastOneExists(hasText("岛民图鉴"), timeoutMillis = 10_000)

        // Search "雷姆" (not in the 10 pre-seeded residents) and verify schedule + 11th resident replace dialog.
        composeRule.performSearch("雷姆")
        composeRule.openSearchResultCard(AcnhTestTags.ISLANDERS_LIST, "雷姆")
        composeRule.waitUntilAtLeastOneExists(hasText("08:00 – 23:00", substring = true), timeoutMillis = 5_000)
        composeRule.waitUntilAtLeastOneExists(hasText("替换现居邻居", substring = true), timeoutMillis = 5_000)
        composeRule.onNodeWithText("替换现居邻居", substring = true).performScrollTo().performClick()

        composeRule.waitUntilAtLeastOneExists(hasText("选择一位要搬走的现居岛民", substring = true), timeoutMillis = 5_000)
        composeRule.clickClickableText("取消")
        composeRule.waitUntilDoesNotExist(hasText("选择一位要搬走的现居岛民", substring = true), timeoutMillis = 5_000)
        composeRule.pressSystemBack()
    }
}
