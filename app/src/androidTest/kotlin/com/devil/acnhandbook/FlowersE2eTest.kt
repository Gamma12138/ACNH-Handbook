package com.devil.acnhandbook

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithTag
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
    fun routesStepCheckNoteTrialInCalculatorMirrorAndGuide() {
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

        composeRule.clickClickableText("编辑花圃备注")
        composeRule.clickClickableText("清空文本")
        composeRule.clickClickableText("取消")
        composeRule.clickClickableText("编辑花圃备注")
        composeRule.onNode(hasSetTextAction() and hasText("后山斜坡花圃")).assertIsDisplayed()
        composeRule.clickClickableText("取消")

        // Check off step 1 ("标记完成") and verify progress updates to "已完成".
        composeRule.onNodeWithTag(AcnhTestTags.FLOWERS_ROUTES_LIST)
            .performScrollToNode(hasText("标记完成"))
        composeRule.onAllNodes(hasText("标记完成") and hasClickAction()).onFirst().performClick()
        composeRule.waitUntilAtLeastOneExists(hasText("已完成"), timeoutMillis = 5_000)

        // Jump from a route step directly into the breeding calculator ("试算此步").
        composeRule.onNodeWithTag(AcnhTestTags.FLOWERS_ROUTES_LIST)
            .performScrollToNode(hasText("试算此步"))
        composeRule.onAllNodes(hasText("试算此步") and hasClickAction()).onFirst().performClick()
        composeRule.waitUntilAtLeastOneExists(hasTestTag(AcnhTestTags.FLOWERS_CALC_LIST), timeoutMillis = 5_000)

        composeRule.onNodeWithTag(AcnhTestTags.FLOWERS_CALC_LIST)
            .performScrollToNode(hasText("亲本 B 同亲本 A", substring = true))
        composeRule.clickClickableText("亲本 B 同亲本 A", substring = true)
        composeRule.onAllNodesWithText("亲本 B 同亲本 A", substring = true).onFirst().assertIsNotEnabled()

        // Switch to Guide and verify corrected R/Y/W/S genotype documentation.
        composeRule.clickClickableText("培育指南")
        composeRule.waitUntilAtLeastOneExists(hasText("Rr-Yy-Ww-ss", substring = true), timeoutMillis = 5_000)
        composeRule.onNode(hasText("Rr-Yy-Ww-ss", substring = true)).assertIsDisplayed()
    }
}
