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
import com.devil.acnhandbook.MainActivity
import com.devil.acnhandbook.data.AcnhTimeSource
import com.devil.acnhandbook.data.ContentDataSource
import com.devil.acnhandbook.data.store.ProgressRepository
import com.devil.acnhandbook.designsystem.DarkColors
import com.devil.acnhandbook.designsystem.LightColors
import com.devil.acnhandbook.domain.islanders.TodayDashboardCalculator
import com.devil.acnhandbook.domain.save.Hemisphere
import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.android.EntryPointAccessors
import dagger.hilt.components.SingletonComponent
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

private data class TodayWidgetSummary(
    val dateLine: String,
    val residentBadge: String,
    val birthdayLine: String,
    val crittersLine: String,
    val hasLeavingUrgent: Boolean,
    val bottomLine: String,
)

class AcnhTodayWidget : GlanceAppWidget() {

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val summary = withContext(Dispatchers.IO) {
            loadSummary(context.applicationContext)
        }
        val launchIntent = Intent(context, MainActivity::class.java).apply {
            action = Intent.ACTION_VIEW
            putExtra(EXTRA_OPEN_TODAY, true)
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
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

    private suspend fun loadSummary(appContext: Context): TodayWidgetSummary {
        val entryPoint = EntryPointAccessors.fromApplication(appContext, AcnhWidgetEntryPoint::class.java)
        val timeSource = entryPoint.timeSource()
        timeSource.refresh()
        val now = timeSource.now()
        val today = now.toLocalDate()
        val repo = entryPoint.progressRepository()

        val catalog = entryPoint.contentDataSource().loadCatalog()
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

        val hemiLabel = if (museum.hemisphere == Hemisphere.North) "北半球" else "南半球"
        val topBirthday = dashboard.birthdayHighlights.firstOrNull()
        val birthdayLine = when {
            topBirthday == null -> "近期无邻居生日"
            topBirthday.daysUntil == 0 -> "今天是 ${topBirthday.title} 生日"
            else -> "${topBirthday.daysUntil} 天后 ${topBirthday.title} 生日"
        }

        val crittersLine = when {
            dashboard.urgentLeavingSoonCount > 0 ->
                "此刻可抓 ${dashboard.urgentCatchableNowCount} 种未捐 · 下月离开 ${dashboard.urgentLeavingSoonCount} 种"
            else ->
                "此刻可抓 ${dashboard.urgentCatchableNowCount} 种未捐生物"
        }

        val museumTotal = catalog.critters.size + catalog.artworks.size + catalog.fossils.size
        val museumDonated = museum.critters.size + museum.artworks.size + museum.fossils.size
        val liveFestival = dashboard.liveFestivals.firstOrNull()?.name
        val bottomLine = if (liveFestival != null) {
            "今日活动：$liveFestival"
        } else {
            "博物馆 $museumDonated/$museumTotal · 料理 ${cooking.learned.size}/${catalog.cooking.recipes.size}"
        }

        return TodayWidgetSummary(
            dateLine = "${today.monthValue}月${today.dayOfMonth}日 · $hemiLabel",
            residentBadge = "现居 ${islanders.residents.size}/10",
            birthdayLine = birthdayLine,
            crittersLine = crittersLine,
            hasLeavingUrgent = dashboard.urgentLeavingSoonCount > 0,
            bottomLine = bottomLine,
        )
    }

    companion object {
        const val EXTRA_OPEN_TODAY = "com.devil.acnhandbook.extra.OPEN_TODAY"

        suspend fun refreshAll(context: Context) {
            runCatching {
                AcnhTodayWidget().updateAll(context.applicationContext)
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
                    text = "动森今日岛务",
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
            maxLines = 1,
        )

        Spacer(GlanceModifier.height(4.dp))

        Text(
            text = summary.bottomLine,
            style = TextStyle(
                color = GlanceTheme.colors.onSurfaceVariant,
                fontSize = 11.sp,
            ),
            maxLines = 1,
        )
    }
}
