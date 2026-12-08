package com.devil.acnhandbook

import android.content.Intent
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createEmptyComposeRule
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithText
import androidx.test.core.app.ActivityScenario
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.devil.acnhandbook.navigation.AcnhDestination
import com.devil.acnhandbook.widget.AcnhTodayWidget
import org.junit.Rule
import org.junit.Test
import org.junit.rules.RuleChain
import org.junit.runner.RunWith

@OptIn(ExperimentalTestApi::class)
@RunWith(AndroidJUnit4::class)
class ShellAndNavigationE2eTest {

    private val composeRule = createAndroidComposeRule<MainActivity>()

    @get:Rule
    val ruleChain: RuleChain = RuleChain
        .outerRule(AcnhStateResetRule())
        .around(composeRule)

    @Test
    fun topLevelNavigationSwitchesAllFiveScreensAndShowsContextHelp() {
        // App now launches directly into the Center "小岛" tab on "今日".
        composeRule.waitUntilAtLeastOneExists(hasText("今日岛务看板"), timeoutMillis = 10_000)

        composeRule.openHelp()
        composeRule.waitUntilAtLeastOneExists(hasText("小岛帮助", substring = true), timeoutMillis = 5_000)
        composeRule.pressSystemBack()

        composeRule.navigateToTab(AcnhDestination.Flowers)
        composeRule.waitUntilAtLeastOneExists(hasText("花卉培育手册"), timeoutMillis = 10_000)
        composeRule.onNodeWithText("花卉培育手册").assertIsDisplayed()

        composeRule.navigateToTab(AcnhDestination.Museum)
        composeRule.waitUntilAtLeastOneExists(hasText("艺术品"), timeoutMillis = 10_000)
        composeRule.onAllNodesWithText("艺术品").onFirst().assertIsDisplayed()

        composeRule.navigateToTab(AcnhDestination.Islanders)
        composeRule.waitUntilAtLeastOneExists(hasText("今日岛务看板"), timeoutMillis = 10_000)
        composeRule.clickClickableText("岛民")
        composeRule.waitUntilAtLeastOneExists(hasText("岛民图鉴"), timeoutMillis = 10_000)
        composeRule.onNodeWithText("岛民图鉴").assertIsDisplayed()

        composeRule.navigateToTab(AcnhDestination.Songs)
        composeRule.waitUntilAtLeastOneExists(hasText("K.K. 唱片收藏"), timeoutMillis = 10_000)
        composeRule.onNodeWithText("K.K. 唱片收藏").assertIsDisplayed()

        composeRule.navigateToTab(AcnhDestination.Cooking)
        composeRule.waitUntilAtLeastOneExists(hasText("料理食谱"), timeoutMillis = 10_000)
        composeRule.onNodeWithText("食材图鉴").assertIsDisplayed()
    }
}

@OptIn(ExperimentalTestApi::class)
@RunWith(AndroidJUnit4::class)
class WidgetDeepLinkE2eTest {

    private val composeRule = createEmptyComposeRule()

    @get:Rule
    val ruleChain: RuleChain = RuleChain
        .outerRule(AcnhStateResetRule())
        .around(composeRule)

    @Test
    fun openTodayIntentLaunchesDirectlyIntoTodayDashboard() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val intent = Intent(context, MainActivity::class.java).apply {
            putExtra(AcnhTodayWidget.EXTRA_OPEN_TODAY, true)
        }
        ActivityScenario.launch<MainActivity>(intent).use {
            composeRule.waitUntilAtLeastOneExists(hasText("今日岛务看板"), timeoutMillis = 10_000)
            composeRule.onNodeWithText("今日岛务看板").assertIsDisplayed()
        }
    }
}
