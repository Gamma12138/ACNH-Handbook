package com.devil.acnhandbook

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.click
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isSelected
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.longClick
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToIndex
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTouchInput
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.devil.acnhandbook.designsystem.AcnhTestTags
import com.devil.acnhandbook.model.AppDesignStyle
import com.devil.acnhandbook.navigation.AcnhDestination
import org.junit.Rule
import org.junit.Test
import org.junit.rules.RuleChain
import org.junit.runner.RunWith

@OptIn(ExperimentalTestApi::class)
@RunWith(AndroidJUnit4::class)
class MiuixParityE2eTest {

    private val composeRule = createAndroidComposeRule<MainActivity>()

    @get:Rule
    val ruleChain: RuleChain = RuleChain
        .outerRule(AcnhStateResetRule(seedPreferences = AcnhStateResetRule.miuixSeed()))
        .around(composeRule)

    @Test
    fun reselectCurrentTabThenReturnByTouch() {
        composeRule.waitUntilAtLeastOneExists(hasText("今日岛务看板"), timeoutMillis = 10_000)
        fun tap(destination: AcnhDestination) {
            composeRule.onNodeWithTag(AcnhTestTags.navTab(destination.route)).performTouchInput { click() }
            composeRule.waitForIdle()
        }
        tap(AcnhDestination.Islanders)
        tap(AcnhDestination.Museum)
        composeRule.waitUntilAtLeastOneExists(longClickableCardMatcher, timeoutMillis = 5_000)
        tap(AcnhDestination.Islanders)
        composeRule.waitUntilAtLeastOneExists(hasText("今日岛务看板"), timeoutMillis = 5_000)
    }

    @Test
    fun miuixFullShellNavigationPopupsSheetsDialogsLongPressBatchAndSwitchBack() {
        // Verify start screen under Miuix style (Center Island tab -> Today dashboard).
        composeRule.waitUntilAtLeastOneExists(hasText("今日岛务看板"), timeoutMillis = 10_000)

        // Open Settings -> verify Miuix option selected, WindowBottomSheet (birthday), WindowDialog (reset).
        composeRule.openSettings()
        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodes(
                hasTestTag(AcnhTestTags.settingsStyleOption(AppDesignStyle.Miuix.wire)) and isSelected(),
            ).fetchSemanticsNodes().isNotEmpty()
        }
        // Material You dynamic color is intentionally disabled under Miuix to preserve the pure HyperOS palette.
        composeRule.onNodeWithTag(AcnhTestTags.SETTINGS_DYNAMIC_COLOR).assertIsNotEnabled()
        composeRule.onNodeWithText("Miuix 风格固定使用", substring = true).assertIsDisplayed()

        composeRule.onNodeWithTag(AcnhTestTags.SETTINGS_LIST)
            .performScrollToNode(hasTestTag(AcnhTestTags.SETTINGS_BIRTHDAY_ACTION))
        composeRule.onNodeWithTag(AcnhTestTags.SETTINGS_BIRTHDAY_ACTION).performClick()
        composeRule.waitUntilAtLeastOneExists(hasText("设置玩家生日"), timeoutMillis = 5_000)
        composeRule.pressSystemBack()
        composeRule.waitUntilDoesNotExist(hasText("设置玩家生日"), timeoutMillis = 5_000)

        composeRule.onNodeWithTag(AcnhTestTags.SETTINGS_LIST)
            .performScrollToNode(hasTestTag(AcnhTestTags.SETTINGS_RESET_BUTTON))
        composeRule.onNodeWithTag(AcnhTestTags.SETTINGS_RESET_BUTTON).performScrollTo().performClick()
        composeRule.waitUntilAtLeastOneExists(hasText("确定要从头开始吗？"), timeoutMillis = 5_000)
        composeRule.clickClickableText("取消")
        composeRule.waitUntilDoesNotExist(hasText("确定要从头开始吗？"), timeoutMillis = 5_000)
        composeRule.closeSettings()

        // Navigate across MiuixNavigationBar: Museum long-press batch + Songs WindowListPopup dropdown.
        composeRule.navigateToTab(AcnhDestination.Museum)
        val artworkCard = longClickableCardMatcher and hasText("赝品", substring = true)
        composeRule.waitUntilAtLeastOneExists(artworkCard, timeoutMillis = 10_000)
        composeRule.onAllNodes(artworkCard).onFirst().performTouchInput { longClick() }
        composeRule.waitUntilAtLeastOneExists(hasTestTag(AcnhTestTags.BATCH_BAR), timeoutMillis = 5_000)
        composeRule.onNodeWithTag(AcnhTestTags.BATCH_EXIT).performClick()
        composeRule.waitUntilDoesNotExist(hasTestTag(AcnhTestTags.BATCH_BAR), timeoutMillis = 5_000)

        composeRule.navigateToTab(AcnhDestination.Songs)
        composeRule.waitUntilAtLeastOneExists(hasText("全部心情"), timeoutMillis = 10_000)
        composeRule.onNodeWithText("全部心情").performClick()
        composeRule.waitUntilAtLeastOneExists(hasText("隐藏点歌", substring = true), timeoutMillis = 5_000)
        composeRule.onNode(hasText("隐藏点歌", substring = true)).performClick()
        composeRule.waitUntilAtLeastOneExists(hasText("匹配 3 / 107 张"), timeoutMillis = 5_000)

        // Switch back to Material Design 3 from Settings (scroll back to top since scroll state is preserved).
        val md3Tag = AcnhTestTags.settingsStyleOption(AppDesignStyle.Material3.wire)
        composeRule.openSettings()
        composeRule.onNodeWithTag(AcnhTestTags.SETTINGS_LIST).performScrollToIndex(0)
        composeRule.onNodeWithTag(AcnhTestTags.SETTINGS_LIST)
            .performScrollToNode(hasTestTag(md3Tag))
        composeRule.onNodeWithTag(md3Tag).performClick()
        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodes(hasTestTag(md3Tag) and isSelected())
                .fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag(md3Tag).assertIsDisplayed()
    }
}
