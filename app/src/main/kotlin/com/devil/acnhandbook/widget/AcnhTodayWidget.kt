package com.devil.acnhandbook.widget

import android.content.Context
import android.content.Intent
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.GlanceTheme
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.action.actionStartActivity
import androidx.glance.appwidget.appWidgetBackground
import androidx.glance.appwidget.cornerRadius
import androidx.glance.appwidget.provideContent
import androidx.glance.appwidget.updateAll
import androidx.glance.background
import androidx.glance.layout.Alignment
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.material3.ColorProviders
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import com.devil.acnhandbook.AppLocaleManager
import com.devil.acnhandbook.MainActivity
import com.devil.acnhandbook.R
import com.devil.acnhandbook.data.AcnhTimeSource
import com.devil.acnhandbook.data.ContentDataSource
import com.devil.acnhandbook.data.store.ProgressRepository
import com.devil.acnhandbook.designsystem.DarkColors
import com.devil.acnhandbook.designsystem.LightColors
import com.devil.acnhandbook.domain.BirthdayCalculator
import com.devil.acnhandbook.domain.islanders.TodayDashboardCalculator
import com.devil.acnhandbook.domain.islanders.TodayDashboardData
import com.devil.acnhandbook.domain.save.Hemisphere
import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.android.EntryPointAccessors
import dagger.hilt.components.SingletonComponent
import java.time.LocalDate
import java.util.Locale
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext

@EntryPoint
@InstallIn(SingletonComponent::class)
interface AcnhWidgetEntryPoint {
    fun contentDataSource(): ContentDataSource
    fun progressRepository(): ProgressRepository
    fun timeSource(): AcnhTimeSource
}

internal data class TodayWidgetSummary(
    val title: String,
    val dateLine: String,
    val residentBadge: String,
    val birthdayLine: String,
    val crittersLine: String,
    val hasLeavingUrgent: Boolean,
    val bottomLine: String,
)

internal interface TodayWidgetStrings {
    val locale: Locale
    val title: String
    val northHemisphere: String
    val southHemisphere: String
    val birthdayNone: String
    val birthdayPlayerToday: String
    fun birthdayVillagerToday(name: String): String
    fun birthdayPlayerIn(days: Int): String
    fun birthdayVillagerIn(days: Int, name: String): String
    fun residentBadge(count: Int): String
    fun crittersLeaving(catchable: Int, leaving: Int): String
    fun crittersNow(catchable: Int): String
    fun eventToday(name: String): String
    fun summaryBottom(museumDonated: Int, museumTotal: Int, cookingLearned: Int, cookingTotal: Int): String
}

internal class ContextTodayWidgetStrings(private val context: Context) : TodayWidgetStrings {
    override val locale: Locale = AppLocaleManager.currentLocale(context)
    override val title: String = context.getString(R.string.widget_today_title)
    override val northHemisphere: String = context.getString(R.string.hemisphere_north)
    override val southHemisphere: String = context.getString(R.string.hemisphere_south)
    override val birthdayNone: String = context.getString(R.string.widget_birthday_none)
    override val birthdayPlayerToday: String = context.getString(R.string.widget_birthday_player_today)
    override fun birthdayVillagerToday(name: String): String = context.getString(R.string.widget_birthday_villager_today, name)
    override fun birthdayPlayerIn(days: Int): String =
        context.resources.getQuantityString(R.plurals.widget_birthday_player_in, days, days)
    override fun birthdayVillagerIn(days: Int, name: String): String =
        context.resources.getQuantityString(R.plurals.widget_birthday_villager_in, days, days, name)
    override fun residentBadge(count: Int): String = context.getString(R.string.widget_resident_badge, count)
    override fun crittersLeaving(catchable: Int, leaving: Int): String = context.getString(R.string.widget_critters_leaving, catchable, leaving)
    override fun crittersNow(catchable: Int): String =
        context.resources.getQuantityString(R.plurals.widget_critters_now, catchable, catchable)
    override fun eventToday(name: String): String = context.getString(R.string.widget_event_today, name)
    override fun summaryBottom(museumDonated: Int, museumTotal: Int, cookingLearned: Int, cookingTotal: Int): String =
        context.getString(R.string.widget_summary_bottom, museumDonated, museumTotal, cookingLearned, cookingTotal)
}

internal object DefaultTodayWidgetStrings : TodayWidgetStrings {
    override val locale: Locale = Locale.US
    override val title: String = "Island Today"
    override val northHemisphere: String = "Northern"
    override val southHemisphere: String = "Southern"
    override val birthdayNone: String = "No upcoming villager birthdays"
    override val birthdayPlayerToday: String = "Happy Birthday to you today!"
    override fun birthdayVillagerToday(name: String): String = "$name's birthday today"
    override fun birthdayPlayerIn(days: Int): String = if (days == 1) "Your birthday tomorrow" else "Your birthday in $days days"
    override fun birthdayVillagerIn(days: Int, name: String): String = if (days == 1) "$name's birthday tomorrow" else "$name's birthday · ${days}d"
    override fun residentBadge(count: Int): String = "Residents $count/10"
    override fun crittersLeaving(catchable: Int, leaving: Int): String = "$catchable undonated now · $leaving leaving"
    override fun crittersNow(catchable: Int): String = if (catchable == 1) "1 undonated critter catchable now" else "$catchable undonated critters catchable now"
    override fun eventToday(name: String): String = "Today: $name"
    override fun summaryBottom(museumDonated: Int, museumTotal: Int, cookingLearned: Int, cookingTotal: Int): String =
        "Museum $museumDonated/$museumTotal · Recipes $cookingLearned/$cookingTotal"
}

internal fun buildTodayWidgetSummary(
    today: LocalDate,
    hemisphere: Hemisphere,
    residentCount: Int,
    dashboard: TodayDashboardData,
    museumDonated: Int,
    museumTotal: Int,
    cookingLearned: Int,
    cookingTotal: Int,
    strings: TodayWidgetStrings = DefaultTodayWidgetStrings,
): TodayWidgetSummary {
    val hemiLabel = if (hemisphere == Hemisphere.North) strings.northHemisphere else strings.southHemisphere
    val topBirthday = dashboard.birthdayHighlights.firstOrNull()
    val birthdayLine = when {
        topBirthday == null -> strings.birthdayNone
        topBirthday.daysUntil == 0 && topBirthday.isPlayer -> strings.birthdayPlayerToday
        topBirthday.daysUntil == 0 -> strings.birthdayVillagerToday(topBirthday.title)
        topBirthday.isPlayer -> strings.birthdayPlayerIn(topBirthday.daysUntil)
        else -> strings.birthdayVillagerIn(topBirthday.daysUntil, topBirthday.title)
    }

    val crittersLine = when {
        dashboard.urgentLeavingSoonCount > 0 ->
            strings.crittersLeaving(dashboard.urgentCatchableNowCount, dashboard.urgentLeavingSoonCount)
        else ->
            strings.crittersNow(dashboard.urgentCatchableNowCount)
    }

    val liveFestival = dashboard.liveFestivals.firstOrNull()?.name
    val bottomLine = if (liveFestival != null) {
        strings.eventToday(liveFestival)
    } else {
        strings.summaryBottom(museumDonated, museumTotal, cookingLearned, cookingTotal)
    }

    val datePart = BirthdayCalculator.formatMonthDay(today.monthValue, today.dayOfMonth, strings.locale)
    return TodayWidgetSummary(
        title = strings.title,
        dateLine = "$datePart · $hemiLabel",
        residentBadge = strings.residentBadge(residentCount),
        birthdayLine = birthdayLine,
        crittersLine = crittersLine,
        hasLeavingUrgent = dashboard.urgentLeavingSoonCount > 0,
        bottomLine = bottomLine,
    )
}

class AcnhTodayWidget : GlanceAppWidget() {

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val appContext = context.applicationContext
        val localizedContext = AppLocaleManager.localizedWidgetContext(appContext)
        val summary = withContext(Dispatchers.IO) {
            try {
                loadSummary(appContext, localizedContext)
            } catch (e: kotlinx.coroutines.CancellationException) {
                throw e
            } catch (_: Throwable) {
                TodayWidgetSummary(
                    title = localizedContext.getString(R.string.widget_today_title),
                    dateLine = localizedContext.getString(R.string.app_name),
                    residentBadge = localizedContext.getString(R.string.widget_today_label),
                    birthdayLine = localizedContext.getString(R.string.widget_fallback_birthday),
                    crittersLine = localizedContext.getString(R.string.widget_fallback_critters),
                    hasLeavingUrgent = false,
                    bottomLine = localizedContext.getString(R.string.widget_fallback_bottom),
                )
            }
        }
        val launchIntent = Intent(context, MainActivity::class.java).apply {
            action = Intent.ACTION_VIEW
            putExtra(EXTRA_OPEN_TODAY, true)
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or
                Intent.FLAG_ACTIVITY_CLEAR_TOP or
                Intent.FLAG_ACTIVITY_SINGLE_TOP
        }
        val colorProviders = ColorProviders(
            light = LightColors,
            dark = DarkColors,
        )

        provideContent {
            GlanceTheme(colors = colorProviders) {
                AcnhTodayWidgetContent(
                    summary = summary,
                    launchIntent = launchIntent,
                )
            }
        }
    }

    private suspend fun loadSummary(appContext: Context, localizedContext: Context): TodayWidgetSummary {
        val entryPoint = EntryPointAccessors.fromApplication(appContext, AcnhWidgetEntryPoint::class.java)
        val timeSource = entryPoint.timeSource()
        timeSource.refresh()
        val now = timeSource.now()
        val today = now.toLocalDate()
        val repo = entryPoint.progressRepository()

        val overlayKey = AppLocaleManager.resolveOverlayKey(localizedContext)
        val catalog = entryPoint.contentDataSource().loadCatalog(overlayKey)
        val museum = repo.museum.first()
        val islanders = repo.islanders.first()
        val cooking = repo.cooking.first()
        val birthday = repo.birthday.first()

        val dashboard = TodayDashboardCalculator.compute(
            today = today,
            currentHour = now.hour,
            hemisphere = museum.hemisphere,
            residentIds = islanders.residents,
            playerBirthday = birthday,
            donatedCritterIds = museum.critters.toHashSet(),
            villagers = catalog.villagers,
            critters = catalog.critters,
            eventGuide = catalog.eventGuide,
            scientificNames = catalog.scientificNames,
        )

        val museumTotal = catalog.critters.size + catalog.artworks.size + catalog.fossils.size
        val museumDonated = museum.critters.size + museum.artworks.size + museum.fossils.size
        return buildTodayWidgetSummary(
            today = today,
            hemisphere = museum.hemisphere,
            residentCount = islanders.residents.size,
            dashboard = dashboard,
            museumDonated = museumDonated,
            museumTotal = museumTotal,
            cookingLearned = cooking.learned.size,
            cookingTotal = catalog.cooking.recipes.size,
            strings = ContextTodayWidgetStrings(localizedContext),
        )
    }

    companion object {
        const val EXTRA_OPEN_TODAY = "com.devil.acnhandbook.extra.OPEN_TODAY"

        suspend fun refreshAll(context: Context) {
            try {
                AcnhTodayWidget().updateAll(context.applicationContext)
            } catch (e: kotlinx.coroutines.CancellationException) {
                throw e
            } catch (_: Throwable) {
                Unit
            }
        }
    }
}

class AcnhTodayWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = AcnhTodayWidget()
}

@Composable
private fun AcnhTodayWidgetContent(
    summary: TodayWidgetSummary,
    launchIntent: Intent,
) {
    Column(
        modifier = GlanceModifier
            .fillMaxSize()
            .appWidgetBackground()
            .background(GlanceTheme.colors.surface)
            .cornerRadius(20.dp)
            .clickable(actionStartActivity(launchIntent))
            .padding(14.dp),
        verticalAlignment = Alignment.Top,
    ) {
        Row(
            modifier = GlanceModifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = GlanceModifier.defaultWeight()) {
                Text(
                    text = summary.title,
                    style = TextStyle(
                        color = GlanceTheme.colors.primary,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                    ),
                    maxLines = 1,
                )
                Text(
                    text = summary.dateLine,
                    style = TextStyle(
                        color = GlanceTheme.colors.onSurfaceVariant,
                        fontSize = 11.sp,
                    ),
                    maxLines = 1,
                )
            }
            Text(
                text = summary.residentBadge,
                style = TextStyle(
                    color = GlanceTheme.colors.onPrimaryContainer,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium,
                ),
                modifier = GlanceModifier
                    .background(GlanceTheme.colors.primaryContainer)
                    .cornerRadius(10.dp)
                    .padding(horizontal = 8.dp, vertical = 4.dp),
                maxLines = 1,
            )
        }

        Spacer(GlanceModifier.height(8.dp))

        Text(
            text = summary.birthdayLine,
            style = TextStyle(
                color = GlanceTheme.colors.onSurface,
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium,
            ),
            maxLines = 1,
        )

        Spacer(GlanceModifier.height(4.dp))

        Text(
            text = summary.crittersLine,
            style = TextStyle(
                color = if (summary.hasLeavingUrgent) {
                    GlanceTheme.colors.error
                } else {
                    GlanceTheme.colors.onSurface
                },
                fontSize = 12.sp,
                fontWeight = if (summary.hasLeavingUrgent) FontWeight.Bold else FontWeight.Normal,
            ),
            maxLines = 2,
        )

        Spacer(GlanceModifier.height(4.dp))

        Text(
            text = summary.bottomLine,
            style = TextStyle(
                color = GlanceTheme.colors.onSurfaceVariant,
                fontSize = 11.sp,
            ),
            maxLines = 2,
        )
    }
}
