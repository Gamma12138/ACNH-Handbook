package com.devil.acnhandbook

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.devil.acnhandbook.designsystem.AcnhTestTags
import com.devil.acnhandbook.navigation.AcnhDestination
import org.junit.Rule
import org.junit.Test
import org.junit.rules.RuleChain
import org.junit.runner.RunWith

@OptIn(ExperimentalTestApi::class)
@RunWith(AndroidJUnit4::class)
class CrossTabFlowsE2eTest {

    private val composeRule = createAndroidComposeRule<MainActivity>()

    @get:Rule
    val ruleChain: RuleChain = RuleChain
        .outerRule(AcnhStateResetRule())
        .around(composeRule)

    @Test
    fun villagerFavoriteSongAndSongFanChipRoundTripAndHemisphereSync() {
        // 1. Switch to Villagers sub-tab, open "阿邦", and tap his favorite song -> Songs vinyl sheet.
        composeRule.waitUntilAtLeastOneExists(hasText("今日岛务看板"), timeoutMillis = 10_000)
        composeRule.clickClickableText("岛民")
        composeRule.waitUntilAtLeastOneExists(hasText("岛民图鉴"), timeoutMillis = 10_000)
        composeRule.performSearch("阿邦")
        composeRule.openSearchResultCard(AcnhTestTags.ISLANDERS_LIST, "阿邦")
        composeRule.waitUntilAtLeastOneExists(
            androidx.compose.ui.test.hasTestTag(AcnhTestTags.VILLAGER_FAVORITE_SONG_BUTTON),
            timeoutMillis = 5_000,
        )

        composeRule.openVinylSheetAndPause {
            composeRule.onNodeWithTag(AcnhTestTags.VILLAGER_FAVORITE_SONG_BUTTON)
                .performScrollTo()
                .performClick()
        }

        // 2. Inside vinyl sheet, tap fan chip "阿邦" -> returns to Islanders with 阿邦 detail open.
        composeRule.onAllNodes(hasText("阿邦") and hasClickAction())
            .onFirst()
            .performScrollTo()
            .performClick()
        composeRule.waitUntilAtLeastOneExists(
            androidx.compose.ui.test.hasTestTag(AcnhTestTags.VILLAGER_FAVORITE_SONG_BUTTON),
            timeoutMillis = 5_000,
        )
        composeRule.pressSystemBack()

        composeRule.waitUntilAtLeastOneExists(hasText("旋转唱盘"), timeoutMillis = 5_000)
        composeRule.pressSystemBack()

        // 3. Switch hemisphere to South in Settings -> verify Museum critters reflects 南半球 immediately.
        composeRule.openSettings()
        composeRule.clickClickableText("南半球")
        composeRule.closeSettings()

        composeRule.navigateToTab(AcnhDestination.Museum)
        composeRule.waitUntilAtLeastOneExists(hasText("生物"), timeoutMillis = 10_000)
        composeRule.clickClickableText("生物")
        composeRule.waitUntilAtLeastOneExists(hasText("南半球", substring = true), timeoutMillis = 5_000)
        composeRule.onAllNodesWithText("南半球", substring = true).onFirst().assertIsDisplayed()
    }
}
