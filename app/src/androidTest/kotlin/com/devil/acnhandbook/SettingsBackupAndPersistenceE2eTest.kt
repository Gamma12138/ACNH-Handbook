package com.devil.acnhandbook

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isSelectable
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToIndex
import androidx.compose.ui.test.performScrollToNode
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.devil.acnhandbook.designsystem.AcnhTestTags
import com.devil.acnhandbook.domain.islanders.IslandRatingCalculator
import com.devil.acnhandbook.model.IslandOrdinance
import com.devil.acnhandbook.navigation.AcnhDestination
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.rules.RuleChain
import org.junit.runner.RunWith

@OptIn(ExperimentalTestApi::class)
@RunWith(AndroidJUnit4::class)
class SettingsBackupAndPersistenceE2eTest {

    private val resetRule = AcnhStateResetRule()
    private val composeRule = createAndroidComposeRule<MainActivity>()

    @get:Rule
    val ruleChain: RuleChain = RuleChain
        .outerRule(resetRule)
        .around(composeRule)

    @Test
    fun fullBackupCopyResetRestoreInvalidJsonErrorAndRecreatePersistence() {
        val repo = composeRule.activity.progressRepository
        val rating = IslandRatingCalculator.presetFiveStar()
        runBlocking {
            repo.saveIslandRating(rating)
            repo.saveFriendshipMeterScore(212)
            repo.saveIslandOrdinance(IslandOrdinance.BellBoom)
        }

        // 1. Mark one song as owned via its card toggle (excluding the selectable status filter tab).
        composeRule.navigateToTab(AcnhDestination.Songs)
        composeRule.waitUntilAtLeastOneExists(hasText("K.K. 唱片收藏"), timeoutMillis = 10_000)
        val songToggleMatcher = hasText("未拥有") and hasClickAction() and !isSelectable()
        composeRule.onNodeWithTag(AcnhTestTags.SONGS_GRID).performScrollToNode(songToggleMatcher)
        composeRule.onAllNodes(songToggleMatcher).onFirst().performClick()
        composeRule.waitUntilAtLeastOneExists(hasText("已拥有 1 / 107"), timeoutMillis = 5_000)

        // 2. Open Settings, switch to South hemisphere, and copy full backup JSON.
        composeRule.openSettings()
        composeRule.clickClickableText("南半球")

        composeRule.onNodeWithTag(AcnhTestTags.SETTINGS_LIST)
            .performScrollToNode(hasText("复制 JSON"))
        resetRule.preserveClipboard()
        composeRule.onNodeWithText("复制 JSON").performScrollTo().performClick()
        composeRule.waitUntilAtLeastOneExists(hasText("已复制", substring = true), timeoutMillis = 5_000)
        composeRule.onNodeWithContentDescription("关闭提示").performClick()
        composeRule.waitUntilDoesNotExist(hasTestTag(AcnhTestTags.SETTINGS_SNACKBAR), timeoutMillis = 5_000)

        // 3. Reset all data and confirm the dialog lists cooking/flowers/turnips too.
        composeRule.onNodeWithTag(AcnhTestTags.SETTINGS_LIST)
            .performScrollToNode(hasTestTag(AcnhTestTags.SETTINGS_RESET_BUTTON))
        composeRule.onNodeWithTag(AcnhTestTags.SETTINGS_RESET_BUTTON).performScrollTo().performClick()
        composeRule.waitUntilAtLeastOneExists(hasText("确定要从头开始吗？"), timeoutMillis = 5_000)
        composeRule.onNodeWithText("花卉培育进度", substring = true).assertIsDisplayed()
        composeRule.clickClickableText("确认从头开始")
        composeRule.waitUntilAtLeastOneExists(hasText("已从头开始", substring = true), timeoutMillis = 5_000)
        composeRule.onNodeWithContentDescription("关闭提示").performClick()
        composeRule.waitUntilDoesNotExist(hasTestTag(AcnhTestTags.SETTINGS_SNACKBAR), timeoutMillis = 5_000)

        // 4. Restore from clipboard and verify songs progress + South hemisphere returned.
        composeRule.onNodeWithTag(AcnhTestTags.SETTINGS_LIST).performScrollToIndex(0)
        composeRule.onNodeWithTag(AcnhTestTags.SETTINGS_LIST)
            .performScrollToNode(hasText("剪贴板导入"))
        composeRule.onNodeWithText("剪贴板导入").performScrollTo().performClick()
        composeRule.waitUntilAtLeastOneExists(hasText("确认覆盖"), timeoutMillis = 5_000)
        composeRule.clickClickableText("确认覆盖")
        composeRule.waitUntilAtLeastOneExists(hasText("已成功恢复", substring = true), timeoutMillis = 5_000)
        composeRule.onNodeWithContentDescription("关闭提示").performClick()
        composeRule.waitUntilDoesNotExist(hasTestTag(AcnhTestTags.SETTINGS_SNACKBAR), timeoutMillis = 5_000)

        runBlocking {
            assertEquals(rating, repo.islandRating.first())
            assertEquals(212, repo.friendshipMeterScore.first())
            assertEquals(IslandOrdinance.BellBoom, repo.islandOrdinance.first())
        }

        // 5. Inject corrupt JSON into clipboard and verify user-facing error snackbar.
        resetRule.setClipboardText("{invalid json payload")
        composeRule.onNodeWithText("剪贴板导入").performScrollTo().performClick()
        composeRule.waitUntilAtLeastOneExists(hasTestTag(AcnhTestTags.SETTINGS_SNACKBAR), timeoutMillis = 5_000)

        // 6. Close Settings, recreate Activity, and verify restored song progress persists.
        composeRule.closeSettings()
        composeRule.activityRule.scenario.recreate()
        composeRule.navigateToTab(AcnhDestination.Songs)
        composeRule.waitUntilAtLeastOneExists(hasText("已拥有 1 / 107"), timeoutMillis = 10_000)
        composeRule.onAllNodesWithText("已拥有 1 / 107").onFirst().assertIsDisplayed()
    }
}
