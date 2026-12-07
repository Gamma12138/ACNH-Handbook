package com.devil.acnhandbook.feature.islanders

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.devil.acnhandbook.designsystem.AcnhAssetImage
import com.devil.acnhandbook.designsystem.AcnhCard
import com.devil.acnhandbook.designsystem.AcnhEmptyState
import com.devil.acnhandbook.designsystem.AcnhFilterChip
import com.devil.acnhandbook.designsystem.AcnhHeroEyebrowPill
import com.devil.acnhandbook.designsystem.AcnhHeroSurface
import com.devil.acnhandbook.designsystem.AcnhIcons
import com.devil.acnhandbook.designsystem.AcnhProgressBar
import com.devil.acnhandbook.designsystem.AcnhSecondaryTabs
import com.devil.acnhandbook.designsystem.AcnhStatusTag
import com.devil.acnhandbook.designsystem.AcnhTagTone
import com.devil.acnhandbook.designsystem.AcnhTestTags
import com.devil.acnhandbook.designsystem.AcnhTextButton
import com.devil.acnhandbook.designsystem.AcnhTextField
import com.devil.acnhandbook.designsystem.acnhVerticalScroll
import com.devil.acnhandbook.domain.islanders.ResidentGiftGuide
import com.devil.acnhandbook.domain.islanders.TodayBirthdayHighlight
import com.devil.acnhandbook.domain.islanders.UrgentCritterItem
import com.devil.acnhandbook.domain.save.Hemisphere
import com.devil.acnhandbook.domain.save.IslandersSave
import com.devil.acnhandbook.domain.save.TurnipPattern
import com.devil.acnhandbook.domain.turnip.TurnipForecastResult
import com.devil.acnhandbook.domain.turnip.TurnipSlotForecast
import com.devil.acnhandbook.model.Villager
import kotlin.math.roundToInt

@Composable
internal fun TodayTabContent(
    state: IslandersUiState.Ready,
    compactHeight: Boolean = false,
    onSelectTodayMode: (TodaySubMode) -> Unit,
    onOpenVillagersTabForResidents: () -> Unit,
    onOpenVillagerDetail: (Villager) -> Unit,
    onSetTurnipSundayPrice: (Int?) -> Unit,
    onSetTurnipHalfDayPrice: (Int, Int?) -> Unit,
    onSetTurnipPreviousPattern: (TurnipPattern?) -> Unit,
    onClearTurnipWeek: () -> Unit,
) {
    Column(modifier = Modifier.fillMaxSize()) {
        if (!compactHeight) {
            AcnhSecondaryTabs(
                options = TodaySubMode.entries.map { it.label },
                selectedIndex = state.options.todayMode.ordinal,
                onSelect = { index ->
                    TodaySubMode.entries.getOrNull(index)?.let(onSelectTodayMode)
                },
            )
        }

        when (state.options.todayMode) {
            TodaySubMode.Dashboard -> TodayDashboardSubTab(
                state = state,
                showInlineSubTabs = compactHeight,
                onSelectTodayMode = onSelectTodayMode,
                onOpenVillagersTabForResidents = onOpenVillagersTabForResidents,
                onOpenVillagerDetail = onOpenVillagerDetail,
                onOpenTurnipCalculator = { onSelectTodayMode(TodaySubMode.Turnips) },
            )

            TodaySubMode.Turnips -> TurnipForecastSubTab(
                state = state,
                showInlineSubTabs = compactHeight,
                onSelectTodayMode = onSelectTodayMode,
                onSetTurnipSundayPrice = onSetTurnipSundayPrice,
                onSetTurnipHalfDayPrice = onSetTurnipHalfDayPrice,
                onSetTurnipPreviousPattern = onSetTurnipPreviousPattern,
                onClearTurnipWeek = onClearTurnipWeek,
            )
        }
    }
}

@Composable
private fun TodayDashboardSubTab(
    state: IslandersUiState.Ready,
    showInlineSubTabs: Boolean,
    onSelectTodayMode: (TodaySubMode) -> Unit,
    onOpenVillagersTabForResidents: () -> Unit,
    onOpenVillagerDetail: (Villager) -> Unit,
    onOpenTurnipCalculator: () -> Unit,
) {
    val dashboard = state.todayDashboard
    val hemiLabel = if (state.hemisphere == Hemisphere.North) "北半球" else "南半球"

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .acnhVerticalScroll(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        if (showInlineSubTabs) {
            item(key = "today_inline_tabs") {
                AcnhSecondaryTabs(
                    options = TodaySubMode.entries.map { it.label },
                    selectedIndex = state.options.todayMode.ordinal,
                    onSelect = { index ->
                        TodaySubMode.entries.getOrNull(index)?.let(onSelectTodayMode)
                    },
                    horizontalPadding = 0.dp,
                )
            }
        }
        item(key = "today_hero") {
            AcnhHeroSurface { palette ->
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        AcnhHeroEyebrowPill(
                            text = "DAILY ISLAND BRIEF",
                            palette = palette,
                            showAccentDot = true,
                        )
                        AcnhHeroEyebrowPill(
                            text = "$hemiLabel · ${state.today.monthValue}月${state.today.dayOfMonth}日 ${state.currentHour}时",
                            palette = palette,
                        )
                    }
                    Text(
                        text = "今日岛务看板",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = palette.content,
                    )
                    Text(
                        text = "现居邻居送礼速查、即将到来生日、此刻未捐紧迫生物与进行中活动",
                        style = MaterialTheme.typography.bodySmall,
                        color = palette.content.copy(alpha = 0.88f),
                    )
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        AcnhHeroEyebrowPill(
                            text = "现居 ${dashboard.residentVillagers.size} / ${IslandersSave.MAX_RESIDENTS}",
                            palette = palette,
                        )
                        AcnhHeroEyebrowPill(
                            text = "下月离开未捐 ${dashboard.urgentLeavingSoonCount} 种",
                            palette = palette,
                        )
                        AcnhHeroEyebrowPill(
                            text = "活动 ${dashboard.liveFestivals.size + dashboard.liveShoppingEvents.size} 项",
                            palette = palette,
                        )
                    }
                }
            }
        }

        item(key = "turnip_quick_entry") {
            AcnhCard(
                onClick = onOpenTurnipCalculator,
                cornerRadius = 16.dp,
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(2.dp),
                    ) {
                        Text(
                            text = "本周大头菜行情预测",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                        )
                        Text(
                            text = state.turnipForecast.headline,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.primary,
                        )
                    }
                    AcnhStatusTag(text = "前往试算 →", tone = AcnhTagTone.Accent)
                }
            }
        }

        item(key = "residents_gift_header") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "现居邻居送礼速查 (${dashboard.residentVillagers.size}/${IslandersSave.MAX_RESIDENTS})",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                )
                AcnhTextButton(onClick = onOpenVillagersTabForResidents) {
                    Text(if (dashboard.residentVillagers.isEmpty()) "去标记现居" else "管理现居")
                }
            }
        }

        if (dashboard.residentGiftGuides.isEmpty()) {
            item(key = "residents_gift_empty") {
                AcnhEmptyState(
                    title = "尚未标记现居小动物",
                    subtitle = "在「岛民」页任意小动物详情中开启「现居岛上」（最多 10 位），即可在此直接对照偏好颜色与安全礼物",
                    icon = AcnhIcons.Islanders,
                    actionLabel = "前往岛民名单",
                    onAction = onOpenVillagersTabForResidents,
                )
            }
        } else {
            item(key = "residents_gift_row") {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    items(dashboard.residentGiftGuides, key = { it.villager.id }) { guide ->
                        ResidentGiftCard(
                            guide = guide,
                            onClick = { onOpenVillagerDetail(guide.villager) },
                        )
                    }
                }
            }
        }

        item(key = "birthdays_header") {
            Text(
                text = "今日与近期生日",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
            )
        }

        if (dashboard.birthdayHighlights.isEmpty()) {
            item(key = "birthdays_empty") {
                AcnhCard(cornerRadius = 16.dp) {
                    Text(
                        text = "未来两周内暂未匹配到现居邻居或近期生日",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                    )
                }
            }
        } else {
            items(dashboard.birthdayHighlights.take(8), key = { it.id }) { item ->
                BirthdayHighlightRowCard(
                    item = item,
                    onClick = { item.villager?.let(onOpenVillagerDetail) },
                )
            }
        }

        item(key = "urgent_critters_header") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "此刻未捐生物提醒 (${dashboard.urgentCatchableNowCount})",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                )
                if (dashboard.urgentLeavingSoonCount > 0) {
                    AcnhStatusTag(
                        text = "下月离开 ${dashboard.urgentLeavingSoonCount}",
                        tone = AcnhTagTone.Caution,
                    )
                }
            }
        }

        if (dashboard.urgentCritters.isEmpty()) {
            item(key = "urgent_critters_empty") {
                AcnhCard(cornerRadius = 16.dp) {
                    Text(
                        text = "当前时段可出现的生物均已捐赠完成",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                    )
                }
            }
        } else {
            items(dashboard.urgentCritters.take(12), key = { it.critter.id }) { item ->
                UrgentCritterCard(item = item)
            }
        }

        if (dashboard.liveFestivals.isNotEmpty() || dashboard.liveShoppingEvents.isNotEmpty()) {
            item(key = "live_events_header") {
                Text(
                    text = "当季进行中活动",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                )
            }
            items(dashboard.liveFestivals, key = { "live_fest_${it.id}" }) { festival ->
                AcnhCard(
                    cornerRadius = 16.dp,
                    containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.25f),
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = festival.name,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                            )
                            AcnhStatusTag(text = "节日进行中", tone = AcnhTagTone.Positive)
                        }
                        festival.summary?.let {
                            Text(
                                text = it,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            }
            items(dashboard.liveShoppingEvents, key = { "live_shop_${it.id}" }) { event ->
                AcnhCard(cornerRadius = 16.dp) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = event.name,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.weight(1f),
                        )
                        AcnhStatusTag(text = "Nook 购物限定", tone = AcnhTagTone.Accent)
                    }
                }
            }
        }

        item(key = "today_bottom_spacer") {
            Spacer(Modifier.height(16.dp))
        }
    }
}

@Composable
private fun ResidentGiftCard(
    guide: ResidentGiftGuide,
    onClick: () -> Unit,
) {
    AcnhCard(
        onClick = onClick,
        modifier = Modifier.width(210.dp),
        cornerRadius = 16.dp,
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                    modifier = Modifier.size(44.dp),
                ) {
                    AcnhAssetImage(
                        assetPath = guide.villager.icon,
                        contentDescription = guide.villager.name,
                        modifier = Modifier.padding(4.dp),
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = guide.villager.name,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = guide.villager.personality ?: "居民",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            Text(
                text = "偏好颜色：${guide.colorsSummary}",
                style = MaterialTheme.typography.bodySmall,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = "偏好风格：${guide.stylesSummary}",
                style = MaterialTheme.typography.bodySmall,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = guide.safeGiftHint,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.primary,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun BirthdayHighlightRowCard(
    item: TodayBirthdayHighlight,
    onClick: () -> Unit,
) {
    val countdownLabel = when (item.daysUntil) {
        0 -> "就是今天"
        1 -> "明天"
        else -> "${item.daysUntil} 天后"
    }
    AcnhCard(
        onClick = if (item.villager != null) onClick else null,
        cornerRadius = 16.dp,
        containerColor = if (item.daysUntil == 0) {
            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f)
        } else {
            null
        },
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            item.iconAsset?.let { iconAsset ->
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                    modifier = Modifier.size(40.dp),
                ) {
                    AcnhAssetImage(
                        assetPath = iconAsset,
                        contentDescription = item.title,
                        modifier = Modifier.padding(4.dp),
                    )
                }
            }
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = item.title,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                    )
                    if (item.isResident) {
                        AcnhStatusTag(text = "现居", tone = AcnhTagTone.Positive)
                    }
                    if (item.isPlayer) {
                        AcnhStatusTag(text = "主角", tone = AcnhTagTone.Accent)
                    }
                }
                Text(
                    text = "${item.month}月${item.day}日",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            AcnhStatusTag(
                text = countdownLabel,
                tone = if (item.daysUntil <= 1) AcnhTagTone.Positive else AcnhTagTone.Neutral,
            )
        }
    }
}

@Composable
private fun UrgentCritterCard(item: UrgentCritterItem) {
    val critter = item.critter
    AcnhCard(cornerRadius = 16.dp) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Surface(
                shape = MaterialTheme.shapes.small,
                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                modifier = Modifier.size(44.dp),
            ) {
                AcnhAssetImage(
                    assetPath = "critters/${critter.id}.webp",
                    contentDescription = critter.name,
                    modifier = Modifier.padding(4.dp),
                )
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = critter.name,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    AcnhStatusTag(text = item.kindLabel)
                    if (item.leavingSoon) {
                        AcnhStatusTag(text = "下月离开", tone = AcnhTagTone.Caution)
                    }
                }
                val meta = listOfNotNull(
                    critter.place,
                    item.monthSchedule.takeIf { it.isNotBlank() },
                    "${critter.sell} 铃钱",
                ).joinToString(" · ")
                Text(
                    text = meta,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
private fun TurnipForecastSubTab(
    state: IslandersUiState.Ready,
    showInlineSubTabs: Boolean,
    onSelectTodayMode: (TodaySubMode) -> Unit,
    onSetTurnipSundayPrice: (Int?) -> Unit,
    onSetTurnipHalfDayPrice: (Int, Int?) -> Unit,
    onSetTurnipPreviousPattern: (TurnipPattern?) -> Unit,
    onClearTurnipWeek: () -> Unit,
) {
    val week = state.turnipWeek
    val forecast = state.turnipForecast
    var sundayDraft by rememberSaveable {
        mutableStateOf(week.sundayBuyPrice?.toString().orEmpty())
    }
    var sundayFocused by remember { mutableStateOf(false) }
    LaunchedEffect(week.sundayBuyPrice, sundayFocused) {
        if (!sundayFocused) {
            val normalized = week.sundayBuyPrice?.toString().orEmpty()
            if (sundayDraft != normalized) {
                sundayDraft = normalized
            }
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .acnhVerticalScroll(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        if (showInlineSubTabs) {
            item(key = "turnip_inline_tabs") {
                AcnhSecondaryTabs(
                    options = TodaySubMode.entries.map { it.label },
                    selectedIndex = state.options.todayMode.ordinal,
                    onSelect = { index ->
                        TodaySubMode.entries.getOrNull(index)?.let(onSelectTodayMode)
                    },
                    horizontalPadding = 0.dp,
                )
            }
        }
        item(key = "turnip_hero") {
            TurnipSummaryCard(
                forecast = forecast,
                onClearWeek = {
                    sundayDraft = ""
                    onClearTurnipWeek()
                },
            )
        }

        item(key = "turnip_setup") {
            AcnhCard(cornerRadius = 16.dp) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Text(
                        text = "本周基础设置",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                    )
                    AcnhTextField(
                        value = sundayDraft,
                        onValueChange = { raw ->
                            val digits = raw.filter { it.isDigit() }.take(3)
                            sundayDraft = digits
                            onSetTurnipSundayPrice(digits.toIntOrNull())
                        },
                        label = "周日曹卖买入价 (90–110)",
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag(AcnhTestTags.TURNIP_SUNDAY_INPUT)
                            .onFocusChanged { sundayFocused = it.isFocused },
                    )
                    Text(
                        text = "上周价格走势",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold,
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        AcnhFilterChip(
                            selected = week.previousPattern == null,
                            onClick = { onSetTurnipPreviousPattern(null) },
                            unselectedContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                            label = { Text("未知") },
                        )
                        TurnipPattern.entries.forEach { pattern ->
                            AcnhFilterChip(
                                selected = week.previousPattern == pattern,
                                onClick = { onSetTurnipPreviousPattern(pattern) },
                                unselectedContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                                label = { Text(pattern.label) },
                            )
                        }
                    }
                }
            }
        }

        if (forecast.isConsistent) {
            item(key = "turnip_chart") {
                TurnipRangeChartCard(forecasts = forecast.slotForecasts)
            }
        }

        item(key = "turnip_grid_header") {
            Text(
                text = "周一至周六 AM/PM 报价录入",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
            )
        }

        val dayPairs = (0 until 6).map { day -> day * 2 to day * 2 + 1 }
        items(dayPairs, key = { "${it.first}_${it.second}" }) { (amSlot, pmSlot) ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                TurnipHalfDaySlotField(
                    slotForecast = forecast.slotForecasts[amSlot],
                    observed = week.prices.getOrNull(amSlot),
                    onValueChange = { onSetTurnipHalfDayPrice(amSlot, it) },
                    modifier = Modifier.weight(1f),
                )
                TurnipHalfDaySlotField(
                    slotForecast = forecast.slotForecasts[pmSlot],
                    observed = week.prices.getOrNull(pmSlot),
                    onValueChange = { onSetTurnipHalfDayPrice(pmSlot, it) },
                    modifier = Modifier.weight(1f),
                )
            }
        }

        item(key = "turnip_bottom_spacer") {
            Spacer(Modifier.height(16.dp))
        }
    }
}

@Composable
private fun TurnipSummaryCard(
    forecast: TurnipForecastResult,
    onClearWeek: () -> Unit,
) {
    AcnhHeroSurface { palette ->
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                AcnhHeroEyebrowPill(
                    text = "STALK MARKET FORECAST",
                    palette = palette,
                    showAccentDot = true,
                )
                TextButton(
                    onClick = onClearWeek,
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                ) {
                    Text("清空本周", color = palette.content)
                }
            }
            Text(
                text = forecast.headline,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = palette.content,
            )
            Text(
                text = forecast.advice,
                style = MaterialTheme.typography.bodySmall,
                color = palette.content.copy(alpha = 0.9f),
            )
            if (forecast.isConsistent) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    AcnhHeroEyebrowPill(
                        text = "保底 ≥ ${forecast.guaranteedMinPrice}",
                        palette = palette,
                    )
                    AcnhHeroEyebrowPill(
                        text = "预期峰值 ${forecast.potentialMaxPrice}",
                        palette = palette,
                    )
                }
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    forecast.patternForecasts.forEach { entry ->
                        val pct = (entry.probability * 100).roundToInt()
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Text(
                                text = entry.pattern.label,
                                style = MaterialTheme.typography.labelSmall,
                                color = palette.content,
                                modifier = Modifier.width(72.dp),
                            )
                            AcnhProgressBar(
                                progress = { entry.probability.toFloat().coerceIn(0f, 1f) },
                                modifier = Modifier.weight(1f),
                                trackColor = palette.content.copy(alpha = 0.22f),
                                color = palette.content,
                            )
                            Text(
                                text = "$pct%",
                                style = MaterialTheme.typography.labelSmall,
                                color = palette.content,
                                modifier = Modifier.width(34.dp),
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TurnipRangeChartCard(forecasts: List<TurnipSlotForecast>) {
    val primary = MaterialTheme.colorScheme.primary
    val bandColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
    val gridColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)

    AcnhCard(cornerRadius = 16.dp) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "半日预测区间图",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    text = "阴影为预测区间 · 圆点为实际报价",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            val maxY = ((forecasts.maxOfOrNull { it.maxPrice } ?: 200) * 1.12f).coerceAtLeast(160f)
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(132.dp)
                    .padding(vertical = 6.dp),
            ) {
                if (forecasts.size < 2) return@Canvas
                val stepX = size.width / (forecasts.size - 1)
                fun yFor(price: Int): Float = size.height * (1f - (price / maxY).coerceIn(0f, 1f))

                // 100-bell reference line
                val buyRefY = yFor(100)
                drawLine(
                    color = gridColor,
                    start = Offset(0f, buyRefY),
                    end = Offset(size.width, buyRefY),
                    strokeWidth = 1.dp.toPx(),
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f)),
                )

                val areaPath = Path().apply {
                    moveTo(0f, yFor(forecasts.first().maxPrice))
                    for (i in 1 until forecasts.size) {
                        lineTo(i * stepX, yFor(forecasts[i].maxPrice))
                    }
                    for (i in forecasts.lastIndex downTo 0) {
                        lineTo(i * stepX, yFor(forecasts[i].minPrice))
                    }
                    close()
                }
                drawPath(path = areaPath, color = bandColor)

                val upperPath = Path().apply {
                    moveTo(0f, yFor(forecasts.first().maxPrice))
                    for (i in 1 until forecasts.size) {
                        lineTo(i * stepX, yFor(forecasts[i].maxPrice))
                    }
                }
                drawPath(
                    path = upperPath,
                    color = primary.copy(alpha = 0.85f),
                    style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round),
                )

                val lowerPath = Path().apply {
                    moveTo(0f, yFor(forecasts.first().minPrice))
                    for (i in 1 until forecasts.size) {
                        lineTo(i * stepX, yFor(forecasts[i].minPrice))
                    }
                }
                drawPath(
                    path = lowerPath,
                    color = primary.copy(alpha = 0.45f),
                    style = Stroke(width = 1.5.dp.toPx(), cap = StrokeCap.Round),
                )

                forecasts.forEachIndexed { idx, slot ->
                    val obs = slot.observedPrice
                    if (obs != null) {
                        drawCircle(
                            color = primary,
                            radius = 4.dp.toPx(),
                            center = Offset(idx * stepX, yFor(obs)),
                        )
                    }
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                listOf("周一", "周二", "周三", "周四", "周五", "周六").forEach { day ->
                    Text(
                        text = day,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}

@Composable
private fun TurnipHalfDaySlotField(
    slotForecast: TurnipSlotForecast,
    observed: Int?,
    onValueChange: (Int?) -> Unit,
    modifier: Modifier = Modifier,
) {
    var draft by rememberSaveable(slotForecast.slotIndex) {
        mutableStateOf(observed?.toString().orEmpty())
    }
    var isFocused by remember { mutableStateOf(false) }
    LaunchedEffect(observed, isFocused) {
        if (!isFocused) {
            val normalized = observed?.toString().orEmpty()
            if (draft != normalized) {
                draft = normalized
            }
        }
    }

    AcnhCard(
        modifier = modifier,
        cornerRadius = 12.dp,
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = slotForecast.label,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                )
                val hint = if (observed != null) {
                    "已填"
                } else if (slotForecast.maxPrice > 0) {
                    "${slotForecast.minPrice}~${slotForecast.maxPrice}"
                } else {
                    "—"
                }
                Text(
                    text = hint,
                    style = MaterialTheme.typography.labelSmall,
                    color = if (observed != null) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            AcnhTextField(
                value = draft,
                onValueChange = { raw ->
                    val digits = raw.filter { it.isDigit() }.take(3)
                    draft = digits
                    onValueChange(digits.toIntOrNull())
                },
                placeholder = "报价",
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag(AcnhTestTags.turnipSlotInput(slotForecast.slotIndex))
                    .onFocusChanged { isFocused = it.isFocused },
            )
        }
    }
}
