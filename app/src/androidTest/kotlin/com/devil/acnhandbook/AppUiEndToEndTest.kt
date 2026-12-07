package com.devil.acnhandbook

import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasScrollToNodeAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isSelectable
import androidx.compose.ui.test.isSelected
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.longClick
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTouchInput
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@OptIn(ExperimentalTestApi::class)
@RunWith(AndroidJUnit4::class)
class AppUiEndToEndTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun topLevelNavigationSwitchesAllFiveScreens() {
        composeRule.waitUntilAtLeastOneExists(hasText("花卉培育手册"), timeoutMillis = 10_000)

        navigateToTab("博物馆")
        composeRule.waitUntilAtLeastOneExists(hasText("艺术品"), timeoutMillis = 10_000)
        composeRule.onAllNodesWithText("艺术品").onFirst().assertIsDisplayed()

        navigateToTab("岛民")
        composeRule.waitUntilAtLeastOneExists(hasText("岛民图鉴"), timeoutMillis = 10_000)
        composeRule.onNodeWithText("岛民图鉴").assertIsDisplayed()

        navigateToTab("唱片")
        composeRule.waitUntilAtLeastOneExists(hasText("K.K. 唱片收藏"), timeoutMillis = 10_000)
        composeRule.onNodeWithText("K.K. 唱片收藏").assertIsDisplayed()

        navigateToTab("料理")
        composeRule.waitUntilAtLeastOneExists(hasText("料理食谱"), timeoutMillis = 10_000)
        composeRule.onNodeWithText("食材图鉴").assertIsDisplayed()
    }

    @Test
    fun museumBatchSelectionModeTogglesAndSelectsVisible() {
        navigateToTab("博物馆")
        val longClickableCard = SemanticsMatcher.keyIsDefined(SemanticsActions.OnLongClick) and
            hasText("赝品", substring = true)
        composeRule.waitUntilAtLeastOneExists(longClickableCard, timeoutMillis = 10_000)

        composeRule.onAllNodes(longClickableCard).onFirst().performTouchInput { longClick() }
        composeRule.waitUntilAtLeastOneExists(hasText("已选 1 项"), timeoutMillis = 5_000)
        composeRule.onNode(hasText("全选当前", substring = true)).performClick()
        composeRule.waitUntilAtLeastOneExists(hasText("取消全选"), timeoutMillis = 5_000)

        composeRule.runOnUiThread {
            composeRule.activity.onBackPressedDispatcher.onBackPressed()
        }
        composeRule.waitUntilDoesNotExist(hasText("取消全选"), timeoutMillis = 5_000)
        composeRule.waitUntilAtLeastOneExists(hasText("多选"), timeoutMillis = 5_000)

        composeRule.onNodeWithText("多选").performClick()
        composeRule.waitUntilAtLeastOneExists(hasText("已选 0 项"), timeoutMillis = 5_000)
        composeRule.onNodeWithContentDescription("退出多选").performClick()
        composeRule.waitUntilDoesNotExist(hasText("已选 0 项"), timeoutMillis = 5_000)
    }

    @Test
    fun songsMoodFilterAndVinylSpectrumSheetTogglePause() {
        navigateToTab("唱片")
        composeRule.waitUntilAtLeastOneExists(hasText("全部心情"), timeoutMillis = 10_000)

        composeRule.onNodeWithText("全部心情").performClick()
        composeRule.waitUntilAtLeastOneExists(hasText("隐藏点歌", substring = true), timeoutMillis = 5_000)
        composeRule.onNode(hasText("隐藏点歌", substring = true)).performClick()
        composeRule.waitUntilAtLeastOneExists(hasText("匹配 3 / 107 张"), timeoutMillis = 5_000)

        composeRule.mainClock.autoAdvance = false
        try {
            composeRule.onNodeWithText("动物城镇").performClick()
            repeat(15) {
                composeRule.mainClock.advanceTimeBy(50L)
            }
            composeRule.onNodeWithText("暂停唱盘")
                .performScrollTo()
                .performClick()
            repeat(30) {
                composeRule.mainClock.advanceTimeBy(50L)
            }
        } finally {
            composeRule.mainClock.autoAdvance = true
        }

        composeRule.waitUntilAtLeastOneExists(hasText("旋转唱盘"), timeoutMillis = 5_000)
        composeRule.onNodeWithText("已暂停").assertIsDisplayed()
        composeRule.runOnUiThread {
            composeRule.activity.onBackPressedDispatcher.onBackPressed()
        }
    }

    @Test
    fun settingsOverlayShowsAndExecutesClipboardBackupCopy() {
        composeRule.waitUntilAtLeastOneExists(hasText("花卉培育手册"), timeoutMillis = 10_000)

        composeRule.onNodeWithContentDescription("设置").performClick()
        composeRule.waitUntilAtLeastOneExists(hasText("外观与风格"), timeoutMillis = 5_000)

        composeRule.onNode(verticalScrollListMatcher)
            .performScrollToNode(hasText("复制 JSON"))
        composeRule.onNodeWithText("复制 JSON")
            .performScrollTo()
            .performClick()

        composeRule.waitUntilAtLeastOneExists(
            hasText("已复制", substring = true),
            timeoutMillis = 5_000,
        )
        composeRule.onNodeWithText("剪贴板导入").assertIsDisplayed()

        composeRule.onNodeWithContentDescription("返回").performClick()
        composeRule.waitUntilDoesNotExist(hasText("外观与风格"), timeoutMillis = 5_000)
    }

    @Test
    fun islandersTodayTabAndTurnipForecasterRenderAndSwitchCleanly() {
        navigateToTab("岛民")
        composeRule.waitUntilAtLeastOneExists(hasText("今日"), timeoutMillis = 10_000)

        composeRule.onNode(hasText("今日") and hasClickAction()).performClick()
        composeRule.waitUntilAtLeastOneExists(hasText("今日岛务看板"), timeoutMillis = 5_000)
        composeRule.onNodeWithText("今日岛务看板").assertIsDisplayed()

        composeRule.onNode(hasText("大头菜预测") and hasClickAction()).performClick()
        composeRule.waitUntilAtLeastOneExists(hasText("本周基础设置"), timeoutMillis = 5_000)
        composeRule.onNode(verticalScrollListMatcher)
            .performScrollToNode(hasText("周日曹卖买入价", substring = true))
        composeRule.onNode(hasText("周日曹卖买入价", substring = true)).assertIsDisplayed()
    }

    @Test
    fun settingsSwitchesBetweenMiuixAndMaterial3AndRestoresDefault() {
        composeRule.waitUntilAtLeastOneExists(hasText("花卉培育手册"), timeoutMillis = 10_000)

        composeRule.onNodeWithContentDescription("设置").performClick()
        composeRule.waitUntilAtLeastOneExists(hasText("外观与风格"), timeoutMillis = 5_000)

        composeRule.onNode(hasText("Miuix") and isSelectable()).performClick()
        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodes(hasText("Miuix") and isSelected())
                .fetchSemanticsNodes().isNotEmpty()
        }

        try {
            // Verify Miuix Settings native controls, WindowBottomSheet, and WindowDialog.
            composeRule.onNode(verticalScrollListMatcher).performScrollToNode(hasText("玩家生日"))
            composeRule.onNode(hasText("玩家生日") and hasClickAction()).performClick()
            composeRule.waitUntilAtLeastOneExists(hasText("设置玩家生日"), timeoutMillis = 5_000)
            composeRule.runOnUiThread {
                composeRule.activity.onBackPressedDispatcher.onBackPressed()
            }
            composeRule.waitUntilDoesNotExist(hasText("设置玩家生日"), timeoutMillis = 5_000)

            composeRule.onNode(verticalScrollListMatcher).performScrollToNode(hasText("清空数据"))
            composeRule.onNodeWithText("清空数据").performScrollTo().performClick()
            composeRule.waitUntilAtLeastOneExists(hasText("确定要从头开始吗"), timeoutMillis = 5_000)
            composeRule.onNodeWithText("取消").performClick()
            composeRule.waitUntilDoesNotExist(hasText("确定要从头开始吗"), timeoutMillis = 5_000)

            // Verify Miuix main screens and bottom sheet render cleanly.
            composeRule.onNodeWithContentDescription("返回").performClick()
            composeRule.waitUntilDoesNotExist(hasText("外观与风格"), timeoutMillis = 5_000)

            navigateToTab("博物馆")
            composeRule.waitUntilAtLeastOneExists(hasText("艺术品"), timeoutMillis = 10_000)
            composeRule.onNode(hasText("生物") and hasClickAction()).performClick()
            composeRule.waitUntilAtLeastOneExists(hasText("此刻可抓"), timeoutMillis = 5_000)

            composeRule.onNodeWithContentDescription("设置").performClick()
            composeRule.waitUntilAtLeastOneExists(hasText("外观与风格"), timeoutMillis = 5_000)
        } finally {
            // Restore Material Design 3 default even if an assertion above fails.
            if (composeRule.onAllNodes(hasText("外观与风格")).fetchSemanticsNodes().isEmpty()) {
                composeRule.onNodeWithContentDescription("设置").performClick()
                composeRule.waitUntilAtLeastOneExists(hasText("外观与风格"), timeoutMillis = 5_000)
            }
            composeRule.onNode(verticalScrollListMatcher).performScrollToNode(hasText("Material Design 3"))
            composeRule.onNode(hasText("Material Design 3") and isSelectable()).performClick()
            composeRule.waitUntil(timeoutMillis = 5_000) {
                composeRule.onAllNodes(hasText("Material Design 3") and isSelected())
                    .fetchSemanticsNodes().isNotEmpty()
            }
            composeRule.onNodeWithContentDescription("返回").performClick()
            composeRule.waitUntilDoesNotExist(hasText("外观与风格"), timeoutMillis = 5_000)
        }
    }

    private val verticalScrollListMatcher: SemanticsMatcher =
        hasScrollToNodeAction() and SemanticsMatcher.keyIsDefined(SemanticsProperties.VerticalScrollAxisRange)

    private fun navigateToTab(label: String) {
        val matcher = hasText(label) and hasClickAction()
        composeRule.waitUntilAtLeastOneExists(matcher, timeoutMillis = 10_000)
        composeRule.onNode(matcher).performClick()
    }
}
