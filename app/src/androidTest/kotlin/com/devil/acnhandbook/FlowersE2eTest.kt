package com.devil.acnhandbook

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTextInput
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.devil.acnhandbook.designsystem.AcnhTestTags
import com.devil.acnhandbook.navigation.AcnhDestination
import org.junit.Rule
import org.junit.Test
import org.junit.rules.RuleChain
import org.junit.runner.RunWith

@OptIn(ExperimentalTestApi::class)
@RunWith(AndroidJUnit4::class)
class FlowersE2eTest {

    private val composeRule = createAndroidComposeRule<MainActivity>()

    @get:Rule
    val ruleChain: RuleChain = RuleChain
        .outerRule(AcnhStateResetRule())
        .around(composeRule)

    @Test
    fun routesStepCheckNoteTrialInCalculatorSwapAndGuide() {
        composeRule.navigateToTab(AcnhDestination.Flowers)
        composeRule.waitUntilAtLeastOneExists(hasText("花卉培育手册"), timeoutMillis = 10_000)

        // Check a route step and persist a garden note via the dialog.
        composeRule.onNodeWithTag(AcnhTestTags.FLOWERS_ROUTES_LIST)
            .performScrollToNode(hasText("记录花圃备注"))
        composeRule.clickClickableText("记录花圃备注")
        composeRule.waitUntilAtLeastOneExists(hasSetTextAction(), timeoutMillis = 5_000)
        composeRule.onNode(hasSetTextAction()).performTextInput("后山斜坡花圃")
        composeRule.clickClickableText("保存")
        composeRule.waitUntilAtLeastOneExists(hasText("后山斜坡花圃", substring = true), timeoutMillis = 5_000)

        // Check off step 1 ("打卡") and verify progress updates to "已完成".
        composeRule.onNodeWithTag(AcnhTestTags.FLOWERS_ROUTES_LIST)
            .performScrollToNode(hasText("打卡"))
        composeRule.onAllNodes(hasText("打卡") and hasClickAction()).onFirst().performClick()
        composeRule.waitUntilAtLeastOneExists(hasText("已完成"), timeoutMillis = 5_000)

        // Jump from a route step directly into the breeding calculator ("试算此步").
        composeRule.onNodeWithTag(AcnhTestTags.FLOWERS_ROUTES_LIST)
            .performScrollToNode(hasText("试算此步"))
        composeRule.onAllNodes(hasText("试算此步") and hasClickAction()).onFirst().performClick()
        composeRule.waitUntilAtLeastOneExists(hasTestTag(AcnhTestTags.FLOWERS_CALC_LIST), timeoutMillis = 5_000)

        // Swap parents inside the calculator.
        composeRule.onNodeWithTag(AcnhTestTags.FLOWERS_CALC_LIST)
            .performScrollToNode(hasText("交换亲本", substring = true))
        composeRule.clickClickableText("交换亲本", substring = true)
        composeRule.onAllNodesWithText("交换亲本", substring = true).onFirst().assertIsDisplayed()

        // Switch to Guide and verify corrected R/Y/W/S genotype documentation.
        composeRule.clickClickableText("培育指南")
        composeRule.waitUntilAtLeastOneExists(hasText("Rr-Yy-Ww-ss", substring = true), timeoutMillis = 5_000)
        composeRule.onNode(hasText("Rr-Yy-Ww-ss", substring = true)).assertIsDisplayed()
    }
}
