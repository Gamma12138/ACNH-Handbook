package com.devil.acnhandbook

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.longClick
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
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
class MuseumE2eTest {

    private val composeRule = createAndroidComposeRule<MainActivity>()

    @get:Rule
    val ruleChain: RuleChain = RuleChain
        .outerRule(AcnhStateResetRule())
        .around(composeRule)

    @Test
    fun artworksBatchDonateAndUndoAndDetailForgeryToggle() {
        composeRule.navigateToTab(AcnhDestination.Museum)
        val artworkCard = longClickableCardMatcher and hasText("赝品", substring = true)
        composeRule.waitUntilAtLeastOneExists(artworkCard, timeoutMillis = 10_000)

        // Long-press enters batch mode, commit donation, verify count rises, then undo.
        composeRule.onAllNodes(artworkCard).onFirst().performTouchInput { longClick() }
        composeRule.waitUntilAtLeastOneExists(hasText("已选 1 项"), timeoutMillis = 5_000)
        composeRule.clickClickableText("标为已捐赠")
        composeRule.waitUntilDoesNotExist(hasText("已选 1 项"), timeoutMillis = 5_000)
        composeRule.waitUntilAtLeastOneExists(hasText("1 / 43", substring = true), timeoutMillis = 5_000)

        composeRule.clickClickableText("名画")
        composeRule.clickClickableText("多选")
        composeRule.onNodeWithTag(AcnhTestTags.BATCH_SELECT_ALL).performClick()
        composeRule.waitUntilAtLeastOneExists(hasText("已选 30 项"), timeoutMillis = 5_000)
        composeRule.clickClickableText("雕塑")
        composeRule.waitUntilAtLeastOneExists(hasText("共选 30 · 可见 0"), timeoutMillis = 5_000)
        composeRule.onNodeWithTag(AcnhTestTags.BATCH_SELECT_ALL).performClick()
        composeRule.waitUntilAtLeastOneExists(hasText("共选 43 · 可见 13"), timeoutMillis = 5_000)
        composeRule.clickClickableText("全部")
        composeRule.waitUntilAtLeastOneExists(hasText("已选 43 项"), timeoutMillis = 5_000)
        composeRule.onNodeWithTag(AcnhTestTags.BATCH_EXIT).performClick()

        // Enter batch via header button, select all visible, exit cleanly.
        composeRule.clickClickableText("多选")
        composeRule.waitUntilAtLeastOneExists(hasText("已选 0 项"), timeoutMillis = 5_000)
        composeRule.onNodeWithTag(AcnhTestTags.BATCH_SELECT_ALL).performClick()
        composeRule.waitUntilAtLeastOneExists(hasText("取消全选"), timeoutMillis = 5_000)
        composeRule.clickClickableText("取消捐赠")
        composeRule.waitUntilAtLeastOneExists(hasText("0 / 43", substring = true), timeoutMillis = 5_000)

        // Search a known painting with a fake ("雪中猎人") and toggle fake view inside detail.
        composeRule.performSearch("雪中猎人")
        composeRule.openSearchResultCard(AcnhTestTags.MUSEUM_GRID, "优美的名画")
        composeRule.waitUntilAtLeastOneExists(hasText("全图对比"), timeoutMillis = 5_000)
        composeRule.clickClickableText("全图对比")
        composeRule.pressSystemBack()
        composeRule.waitUntilDoesNotExist(hasText("全图对比"), timeoutMillis = 5_000)
    }

    @Test
    fun crittersScheduleNowPresetAndFossilsSearchAndDetail() {
        composeRule.navigateToTab(AcnhDestination.Museum)
        composeRule.waitUntilAtLeastOneExists(hasText("生物"), timeoutMillis = 10_000)

        // Switch to Critters, enable "此刻可抓", open schedule sheet, tap "此刻" and verify filter stays active.
        composeRule.clickClickableText("生物")
        composeRule.waitUntilAtLeastOneExists(hasText("此刻可抓"), timeoutMillis = 5_000)
        composeRule.clickClickableText("此刻可抓")
        composeRule.waitUntilAtLeastOneExists(hasText("月 ", substring = true), timeoutMillis = 5_000)
        composeRule.clickClickableText("月 ", substring = true)
        composeRule.waitUntilAtLeastOneExists(hasText("按出没时段筛选"), timeoutMillis = 5_000)
        composeRule.clickClickableText("此刻 (", substring = true)
        composeRule.waitUntilDoesNotExist(hasText("按出没时段筛选"), timeoutMillis = 5_000)
        // Verify "此刻可抓" remains active (non-toggling preset).
        composeRule.waitUntilAtLeastOneExists(hasText("月 ", substring = true), timeoutMillis = 5_000)

        // Switch to Fossils, search "甲龙", open skeleton detail.
        composeRule.clickClickableText("化石")
        composeRule.waitUntilAtLeastOneExists(hasText("化石收藏", substring = true), timeoutMillis = 5_000)
        composeRule.performSearch("甲龙")
        composeRule.openSearchResultCard(AcnhTestTags.MUSEUM_GRID, "甲龙", substring = true)
        composeRule.waitUntilAtLeastOneExists(hasText("所属骨架组", substring = true), timeoutMillis = 5_000)
        composeRule.onNodeWithText("所属骨架组", substring = true).performScrollTo().assertIsDisplayed()
        composeRule.pressSystemBack()
    }
}
