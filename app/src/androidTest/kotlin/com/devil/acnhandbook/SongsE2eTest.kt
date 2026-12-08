package com.devil.acnhandbook

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.longClick
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTouchInput
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.devil.acnhandbook.navigation.AcnhDestination
import org.junit.Rule
import org.junit.Test
import org.junit.rules.RuleChain
import org.junit.runner.RunWith

@OptIn(ExperimentalTestApi::class)
@RunWith(AndroidJUnit4::class)
class SongsE2eTest {

    private val composeRule = createAndroidComposeRule<MainActivity>()

    @get:Rule
    val ruleChain: RuleChain = RuleChain
        .outerRule(AcnhStateResetRule())
        .around(composeRule)

    @Test
    fun moodDropdownFilterVinylPauseOwnedToggleAndBatchMode() {
        composeRule.navigateToTab(AcnhDestination.Songs)
        composeRule.waitUntilAtLeastOneExists(hasText("全部心情"), timeoutMillis = 10_000)

        // Filter by hidden request mood via adaptive dropdown.
        composeRule.onNodeWithText("全部心情").performClick()
        composeRule.waitUntilAtLeastOneExists(hasText("隐藏点歌", substring = true), timeoutMillis = 5_000)
        composeRule.onNode(hasText("隐藏点歌", substring = true)).performClick()
        composeRule.waitUntilAtLeastOneExists(hasText("匹配 3 / 107 张"), timeoutMillis = 5_000)

        // Open vinyl detail sheet, pause spin, toggle owned, and dismiss.
        composeRule.openVinylSheetAndPause {
            composeRule.onNodeWithText("动物城镇").performClick()
        }
        composeRule.onNodeWithText("已暂停").assertIsDisplayed()
        composeRule.onAllNodes(hasText("标为已拥有") and hasClickAction())
            .onFirst()
            .performScrollTo()
            .performClick()
        composeRule.waitUntilAtLeastOneExists(hasText("已收入唱片架"), timeoutMillis = 5_000)
        composeRule.pressSystemBack()

        // Verify counter updated and test long-press batch selection.
        composeRule.waitUntilAtLeastOneExists(hasText("已拥有 1 / 107"), timeoutMillis = 5_000)
        composeRule.onAllNodes(longClickableCardMatcher and hasText("动物城镇"))
            .onFirst()
            .performTouchInput { longClick() }
        composeRule.waitUntilAtLeastOneExists(hasText("已选 1 项"), timeoutMillis = 5_000)
        composeRule.clickClickableText("标为未拥有")
        composeRule.waitUntilAtLeastOneExists(hasText("已拥有 0 / 107"), timeoutMillis = 5_000)
    }
}
