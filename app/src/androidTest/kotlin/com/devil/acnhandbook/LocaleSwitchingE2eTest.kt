package com.devil.acnhandbook

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.devil.acnhandbook.designsystem.AcnhTestTags
import com.devil.acnhandbook.model.AppLanguage
import com.devil.acnhandbook.navigation.AcnhDestination
import org.junit.Rule
import org.junit.Test
import org.junit.rules.RuleChain
import org.junit.runner.RunWith

/**
 * End-to-end verification of live in-app language switching across all 4 supported locales
 * (Simplified Chinese, Traditional Chinese, Japanese, English), verifying both UI resources
 * and official Nintendo localized game data overlays across tabs.
 */
@OptIn(ExperimentalTestApi::class)
@RunWith(AndroidJUnit4::class)
class LocaleSwitchingE2eTest {

    private val resetRule = AcnhStateResetRule(initialLanguage = AppLanguage.ZhHans)
    private val composeRule = createAndroidComposeRule<MainActivity>()

    @get:Rule
    val chain: RuleChain = RuleChain.outerRule(resetRule).around(composeRule)

    @Test
    fun switches_across_all_four_locales_and_renders_official_nintendo_names() {
        // 1. Start in Simplified Chinese (Island -> Today)
        composeRule.waitUntilAtLeastOneExists(hasText("今日岛务看板"), timeoutMillis = 10_000)

        // 2. Switch to Traditional Chinese
        switchLanguageInSettings(AppLanguage.ZhHant, expectedSettingsSectionTitle = "外觀與風格")
        composeRule.waitUntilAtLeastOneExists(hasText("今日島務看板"), timeoutMillis = 10_000)
        composeRule.clickClickableText("島民")
        composeRule.waitUntilAtLeastOneExists(hasText("島民圖鑑"), timeoutMillis = 10_000)
        composeRule.navigateToTab(AcnhDestination.Flowers)
        composeRule.waitUntilAtLeastOneExists(hasText("花卉培育手冊"), timeoutMillis = 10_000)
        composeRule.navigateToTab(AcnhDestination.Museum)
        composeRule.waitUntilAtLeastOneExists(hasText("藝術品收集"), timeoutMillis = 10_000)
        composeRule.navigateToTab(AcnhDestination.Songs)
        composeRule.waitUntilAtLeastOneExists(hasText("K.K. 唱片收藏"), timeoutMillis = 10_000)
        composeRule.navigateToTab(AcnhDestination.Cooking)
        composeRule.waitUntilAtLeastOneExists(hasText("料理圖鑑"), timeoutMillis = 10_000)

        // 3. Switch to Japanese (official JPja Nintendo names)
        switchLanguageInSettings(AppLanguage.Japanese, expectedSettingsSectionTitle = "外観とスタイル")
        composeRule.waitUntilAtLeastOneExists(hasText("料理図鑑"), timeoutMillis = 10_000)
        composeRule.navigateToTab(AcnhDestination.Flowers)
        composeRule.waitUntilAtLeastOneExists(hasText("花の交配ガイド"), timeoutMillis = 10_000)
        composeRule.navigateToTab(AcnhDestination.Museum)
        composeRule.waitUntilAtLeastOneExists(hasText("美術品コレクション"), timeoutMillis = 10_000)
        composeRule.navigateToTab(AcnhDestination.Islanders)
        composeRule.waitUntilAtLeastOneExists(hasText("住民図鑑"), timeoutMillis = 10_000)
        composeRule.performSearch("ジュン")
        composeRule.waitUntilAtLeastOneExists(longClickableCardMatcher and hasText("ジュン"), timeoutMillis = 10_000)
        composeRule.clearSearch()
        composeRule.navigateToTab(AcnhDestination.Songs)
        composeRule.waitUntilAtLeastOneExists(hasText("とたけけの曲"), timeoutMillis = 10_000)
        composeRule.performSearch("けけさんびか")
        composeRule.waitUntilAtLeastOneExists(longClickableCardMatcher and hasText("けけさんびか"), timeoutMillis = 10_000)
        composeRule.clearSearch()

        // 4. Switch to English (official USen Nintendo names)
        switchLanguageInSettings(AppLanguage.English, expectedSettingsSectionTitle = "Appearance & Style")
        composeRule.waitUntilAtLeastOneExists(hasText("K.K. Slider Collection"), timeoutMillis = 10_000)
        composeRule.performSearch("K.K. Chorale")
        composeRule.waitUntilAtLeastOneExists(longClickableCardMatcher and hasText("K.K. Chorale"), timeoutMillis = 10_000)
        composeRule.clearSearch()
        composeRule.navigateToTab(AcnhDestination.Flowers)
        composeRule.waitUntilAtLeastOneExists(hasText("Flower Breeding Guide"), timeoutMillis = 10_000)
        composeRule.navigateToTab(AcnhDestination.Museum)
        composeRule.waitUntilAtLeastOneExists(hasText("Art Wing"), timeoutMillis = 10_000)
        composeRule.navigateToTab(AcnhDestination.Islanders)
        composeRule.waitUntilAtLeastOneExists(hasText("Villager Directory"), timeoutMillis = 10_000)
        composeRule.performSearch("Marshal")
        composeRule.waitUntilAtLeastOneExists(longClickableCardMatcher and hasText("Marshal"), timeoutMillis = 10_000)
        composeRule.clearSearch()
        composeRule.navigateToTab(AcnhDestination.Cooking)
        composeRule.waitUntilAtLeastOneExists(hasText("Cooking Guide"), timeoutMillis = 10_000)

        // 5. Switch back to Simplified Chinese
        switchLanguageInSettings(AppLanguage.ZhHans, expectedSettingsSectionTitle = "外观与风格")
        composeRule.waitUntilAtLeastOneExists(hasText("料理图鉴"), timeoutMillis = 10_000)
    }

    private fun switchLanguageInSettings(
        language: AppLanguage,
        expectedSettingsSectionTitle: String,
    ) {
        composeRule.openSettings()
        composeRule.onNodeWithTag(AcnhTestTags.SETTINGS_LIST)
            .performScrollToNode(hasTestTag(AcnhTestTags.SETTINGS_LANGUAGE_ACTION))
        composeRule.onNodeWithTag(AcnhTestTags.SETTINGS_LANGUAGE_ACTION).performClick()
        val optionTag = AcnhTestTags.settingsLanguageOption(language.wire)
        composeRule.waitUntilAtLeastOneExists(hasTestTag(optionTag), timeoutMillis = 5_000)
        composeRule.onNodeWithTag(optionTag).performClick()
        composeRule.waitUntilAtLeastOneExists(
            hasText(expectedSettingsSectionTitle),
            timeoutMillis = 15_000,
        )
        composeRule.closeSettings()
    }
}
