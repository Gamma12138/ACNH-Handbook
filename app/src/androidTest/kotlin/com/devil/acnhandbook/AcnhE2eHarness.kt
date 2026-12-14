package com.devil.acnhandbook

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.os.Build
import android.view.KeyEvent
import android.view.inputmethod.InputMethodManager
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasScrollToNodeAction
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.AndroidComposeTestRule
import androidx.compose.ui.test.junit4.ComposeTestRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.performTextReplacement
import androidx.datastore.preferences.core.MutablePreferences
import androidx.datastore.preferences.core.edit
import androidx.test.platform.app.InstrumentationRegistry
import com.devil.acnhandbook.data.store.ProgressKeys
import com.devil.acnhandbook.data.store.progressDataStore
import com.devil.acnhandbook.designsystem.AcnhTestTags
import com.devil.acnhandbook.model.AppDesignStyle
import com.devil.acnhandbook.model.AppLanguage
import com.devil.acnhandbook.navigation.AcnhDestination
import kotlinx.coroutines.runBlocking
import org.junit.rules.ExternalResource

class AcnhStateResetRule(
    private val initialLanguage: AppLanguage = AppLanguage.ZhHans,
    private val seedPreferences: (MutablePreferences.() -> Unit)? = null,
) : ExternalResource() {

    private val targetContext: Context
        get() = InstrumentationRegistry.getInstrumentation().targetContext

    private var previousClip: ClipData? = null
    private var restoreClipboard = false

    override fun before() {
        check(targetContext.packageName == "com.devil.acnhandbook.e2e") {
            "Run :app:connectedDebugAndroidTest or build with -Pacnh.e2e=true"
        }
        runBlocking {
            targetContext.progressDataStore.edit { prefs ->
                prefs.clear()
                prefs[ProgressKeys.appLanguage] = initialLanguage.wire
                seedPreferences?.invoke(prefs)
            }
        }
        InstrumentationRegistry.getInstrumentation().runOnMainSync {
            AppLocaleManager.applyLanguage(targetContext, initialLanguage)
        }
    }

    override fun after() {
        runBlocking {
            targetContext.progressDataStore.edit { it.clear() }
        }
        InstrumentationRegistry.getInstrumentation().runOnMainSync {
            if (restoreClipboard) {
                val clipboard = checkNotNull(targetContext.getSystemService(ClipboardManager::class.java))
                val previous = previousClip
                when {
                    previous != null -> clipboard.setPrimaryClip(previous)
                    Build.VERSION.SDK_INT >= Build.VERSION_CODES.P -> clipboard.clearPrimaryClip()
                    else -> clipboard.setPrimaryClip(ClipData.newPlainText("", ""))
                }
            }
            AppLocaleManager.applyLanguage(targetContext, AppLanguage.System)
        }
    }

    fun setClipboardText(text: String) {
        InstrumentationRegistry.getInstrumentation().runOnMainSync {
            val clipboard = targetContext.getSystemService(ClipboardManager::class.java)
            clipboard?.setPrimaryClip(ClipData.newPlainText("acnh_test", text))
        }
    }

    fun preserveClipboard() {
        InstrumentationRegistry.getInstrumentation().runOnMainSync {
            previousClip = checkNotNull(targetContext.getSystemService(ClipboardManager::class.java)).primaryClip
            restoreClipboard = true
        }
    }

    companion object {
        fun miuixSeed(): MutablePreferences.() -> Unit = {
            this[ProgressKeys.appDesignStyle] = AppDesignStyle.Miuix.wire
        }

        val TEN_VALID_RESIDENT_IDS: List<String> = listOf(
            "villager-cat15",
            "villager-gor08",
            "villager-dog06",
            "villager-tig04",
            "villager-pbr00",
            "villager-ant01",
            "villager-rbt11",
            "villager-kal02",
            "villager-rhn02",
            "villager-squ05",
        )

        fun tenResidentsSeed(): MutablePreferences.() -> Unit = {
            val idsJson = TEN_VALID_RESIDENT_IDS.joinToString(",") { "\"$it\"" }
            this[ProgressKeys.islanders] =
                """{"version":1,"met":{"villagers":[$idsJson],"npcs":[],"archive":[]},"photos":{"villagers":[],"npcs":[],"archive":[]},"residents":[$idsJson]}"""
        }
    }
}

val verticalScrollListMatcher: SemanticsMatcher =
    hasScrollToNodeAction() and SemanticsMatcher.keyIsDefined(SemanticsProperties.VerticalScrollAxisRange)

val longClickableCardMatcher: SemanticsMatcher =
    SemanticsMatcher.keyIsDefined(SemanticsActions.OnLongClick) and !hasSetTextAction()

@OptIn(ExperimentalTestApi::class)
fun ComposeTestRule.navigateToTab(destination: AcnhDestination) {
    val matcher = hasTestTag(AcnhTestTags.navTab(destination.route))
    waitUntilAtLeastOneExists(matcher, timeoutMillis = 10_000)
    onAllNodesWithTag(AcnhTestTags.navTab(destination.route)).onFirst().performClick()
    waitForIdle()
}

@OptIn(ExperimentalTestApi::class)
fun ComposeTestRule.openSettings() {
    waitUntilAtLeastOneExists(hasTestTag(AcnhTestTags.TOP_BAR_SETTINGS), timeoutMillis = 10_000)
    onNodeWithTag(AcnhTestTags.TOP_BAR_SETTINGS).performClick()
    waitUntilAtLeastOneExists(hasTestTag(AcnhTestTags.SETTINGS_LIST), timeoutMillis = 5_000)
}

@OptIn(ExperimentalTestApi::class)
fun ComposeTestRule.closeSettings() {
    onNodeWithTag(AcnhTestTags.SETTINGS_BACK).performClick()
    waitUntilDoesNotExist(hasTestTag(AcnhTestTags.SETTINGS_LIST), timeoutMillis = 5_000)
}

@OptIn(ExperimentalTestApi::class)
fun ComposeTestRule.openHelp() {
    waitUntilAtLeastOneExists(hasTestTag(AcnhTestTags.TOP_BAR_HELP), timeoutMillis = 10_000)
    onNodeWithTag(AcnhTestTags.TOP_BAR_HELP).performClick()
}

fun AndroidComposeTestRule<*, MainActivity>.hideKeyboard() {
    runOnUiThread {
        val imm = activity.getSystemService(InputMethodManager::class.java)
        val token = activity.currentFocus?.windowToken ?: activity.window.decorView.windowToken
        imm?.hideSoftInputFromWindow(token, 0)
        activity.currentFocus?.clearFocus()
    }
    waitForIdle()
}

@OptIn(ExperimentalTestApi::class)
fun AndroidComposeTestRule<*, MainActivity>.performSearch(query: String) {
    waitUntilAtLeastOneExists(hasTestTag(AcnhTestTags.SEARCH_FIELD), timeoutMillis = 10_000)
    val field = onNodeWithTag(AcnhTestTags.SEARCH_FIELD)
    field.performClick()
    field.performTextReplacement(query)
    waitUntilAtLeastOneExists(
        hasTestTag(AcnhTestTags.SEARCH_FIELD) and hasText(query),
        timeoutMillis = 5_000,
    )
    hideKeyboard()
}

@OptIn(ExperimentalTestApi::class)
fun ComposeTestRule.clearSearch() {
    if (onAllNodesWithTag(AcnhTestTags.SEARCH_CLEAR).fetchSemanticsNodes().isNotEmpty()) {
        onNodeWithTag(AcnhTestTags.SEARCH_CLEAR).performClick()
    }
}

fun AndroidComposeTestRule<*, MainActivity>.pressSystemBack() {
    waitForIdle()
    InstrumentationRegistry.getInstrumentation().sendKeyDownUpSync(KeyEvent.KEYCODE_BACK)
    waitForIdle()
}

/**
 * Opens the song vinyl sheet while temporarily disabling Compose auto-advance so the continuous
 * 60fps `withFrameNanos` turntable spin loop does not stall `waitForIdle()`, pauses the turntable
 * via semantic OnClick (avoiding `performScrollTo` which requires autoAdvance=true), and re-enables
 * auto-advance once settled.
 */
@OptIn(ExperimentalTestApi::class)
fun ComposeTestRule.openVinylSheetAndPause(openAction: () -> Unit) {
    mainClock.autoAdvance = false
    try {
        openAction()
        repeat(20) {
            mainClock.advanceTimeBy(50L)
        }
        onNodeWithTag(AcnhTestTags.SONG_VINYL_TOGGLE)
            .performSemanticsAction(SemanticsActions.OnClick)
        repeat(35) {
            mainClock.advanceTimeBy(50L)
        }
    } finally {
        mainClock.autoAdvance = true
    }
    waitUntilAtLeastOneExists(hasText("旋转唱盘"), timeoutMillis = 5_000)
}

fun ComposeTestRule.clickClickableText(text: String, substring: Boolean = false) {
    onAllNodes(hasText(text, substring = substring) and hasClickAction() and !hasSetTextAction())
        .onFirst()
        .performClick()
}

@OptIn(ExperimentalTestApi::class)
fun ComposeTestRule.openSearchResultCard(
    listTag: String,
    text: String,
    substring: Boolean = false,
) {
    val cardMatcher = hasText(text, substring = substring) and hasClickAction() and !hasSetTextAction()
    onNodeWithTag(listTag).performScrollToNode(cardMatcher)
    waitUntilAtLeastOneExists(cardMatcher, timeoutMillis = 5_000)
    onAllNodes(cardMatcher).onFirst().performClick()
    waitForIdle()
}

fun ComposeTestRule.hasTextNode(text: String, substring: Boolean = false): Boolean =
    onAllNodes(hasText(text, substring = substring)).fetchSemanticsNodes().isNotEmpty()
