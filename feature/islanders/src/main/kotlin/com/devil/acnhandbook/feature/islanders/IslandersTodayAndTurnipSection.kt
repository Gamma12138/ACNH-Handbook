package com.devil.acnhandbook.feature.islanders

import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.runtime.withFrameNanos
import com.devil.acnhandbook.domain.save.TurnipWeekSave
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.devil.acnhandbook.designsystem.AcnhAlertDialog
import com.devil.acnhandbook.designsystem.AcnhAssetImage
import com.devil.acnhandbook.designsystem.AcnhCard
import com.devil.acnhandbook.designsystem.AcnhEmptyState
import com.devil.acnhandbook.designsystem.AcnhFilterChip
import com.devil.acnhandbook.designsystem.AcnhHeroEyebrowPill
import com.devil.acnhandbook.designsystem.AcnhHeroSurface
import com.devil.acnhandbook.designsystem.AcnhIcons
import com.devil.acnhandbook.designsystem.AcnhOrdinanceBookmarkTag
import com.devil.acnhandbook.designsystem.AcnhProgressBar
import com.devil.acnhandbook.designsystem.AcnhSecondaryTabs
import com.devil.acnhandbook.designsystem.AcnhStatusTag
import com.devil.acnhandbook.designsystem.AcnhTagTone
import com.devil.acnhandbook.designsystem.AcnhTestTags
import com.devil.acnhandbook.designsystem.AcnhTextButton
import com.devil.acnhandbook.designsystem.AcnhTextField
import com.devil.acnhandbook.designsystem.acnhRoundedShape
import com.devil.acnhandbook.designsystem.acnhVerticalScroll
import com.devil.acnhandbook.domain.BirthdayCalculator
import com.devil.acnhandbook.domain.islanders.ResidentGiftGuide
import com.devil.acnhandbook.domain.islanders.TodayBirthdayHighlight
import com.devil.acnhandbook.domain.islanders.UrgentCritterItem
import com.devil.acnhandbook.domain.islanders.VillagerSchedule
import com.devil.acnhandbook.domain.save.Hemisphere
import com.devil.acnhandbook.domain.save.IslandersSave
import com.devil.acnhandbook.domain.save.TurnipPattern
import com.devil.acnhandbook.model.IslandOrdinance
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.LocalTime
import com.devil.acnhandbook.domain.turnip.TurnipForecastResult
import com.devil.acnhandbook.domain.turnip.TurnipSlotForecast
import com.devil.acnhandbook.model.Villager
import kotlin.math.roundToInt

@Composable
internal fun TodayTabContent(
    state: IslandersUiState.Ready,
    compactHeight: Boolean = false,
    onSelectTodayMode: (TodaySubMode) -> Unit,
    onManageResidents: () -> Unit,
    onOpenIslandGuide: () -> Unit = {},
    onOpenEventsTab: () -> Unit = {},
    onOpenSettings: () -> Unit = {},
    onOpenMuseumCritters: (kindWire: String?, leavingSoonOnly: Boolean, missingOnly: Boolean) -> Unit = { _, _, _ -> },
    onToggleCritterDonated: (String) -> Unit = {},
    onOpenOrdinancePicker: () -> Unit = {},
    onOpenVillagerDetail: (Villager) -> Unit,
    onSetTurnipSundayPrice: (Int?) -> Unit,
    onSetTurnipHalfDayPrice: (Int, Int?) -> Unit,
    onSetTurnipPreviousPattern: (TurnipPattern?) -> Unit,
    onClearTurnipWeek: () -> Unit,
) {
    Column(modifier = Modifier.fillMaxSize()) {
        if (!compactHeight) {
            AcnhSecondaryTabs(
                options = TodaySubMode.entries.map { stringResource(it.labelRes) },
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
                onManageResidents = onManageResidents,
                onOpenIslandGuide = onOpenIslandGuide,
                onOpenEventsTab = onOpenEventsTab,
                onOpenSettings = onOpenSettings,
                onOpenMuseumCritters = onOpenMuseumCritters,
                onToggleCritterDonated = onToggleCritterDonated,
                onOpenOrdinancePicker = onOpenOrdinancePicker,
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
    onManageResidents: () -> Unit,
    onOpenIslandGuide: () -> Unit,
    onOpenEventsTab: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenMuseumCritters: (kindWire: String?, leavingSoonOnly: Boolean, missingOnly: Boolean) -> Unit,
    onToggleCritterDonated: (String) -> Unit,
    onOpenOrdinancePicker: () -> Unit,
    onOpenVillagerDetail: (Villager) -> Unit,
    onOpenTurnipCalculator: () -> Unit,
) {
    val dashboard = state.todayDashboard
    val locale = currentUiLocale()
    val hemiLabel = stringResource(
        if (state.hemisphere == Hemisphere.North) R.string.islanders_hemi_north else R.string.islanders_hemi_south,
    )
    val todayFormatted = BirthdayCalculator.formatMonthDay(state.today.monthValue, state.today.dayOfMonth, locale)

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
                    options = TodaySubMode.entries.map { stringResource(it.labelRes) },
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
                            text = stringResource(R.string.islanders_today_hero_eyebrow),
                            palette = palette,
                            showAccentDot = true,
                        )
                        AcnhHeroEyebrowPill(
                            text = stringResource(
                                R.string.islanders_today_hero_time,
                                hemiLabel,
                                todayFormatted,
                                state.currentHour,
                            ),
                            palette = palette,
                        )
                    }
                    Text(
                        text = stringResource(R.string.islanders_today_hero_title),
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = palette.content,
                    )
                    Text(
                        text = stringResource(R.string.islanders_today_hero_subtitle),
                        style = MaterialTheme.typography.bodySmall,
                        color = palette.content.copy(alpha = 0.88f),
                    )
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        AcnhHeroEyebrowPill(
                            text = stringResource(
                                R.string.islanders_pill_residents,
                                dashboard.residentVillagers.size,
                                IslandersSave.MAX_RESIDENTS,
                            ),
                            palette = palette,
                        )
                        AcnhHeroEyebrowPill(
                            text = stringResource(
                                R.string.islanders_today_pill_leaving,
                                dashboard.urgentLeavingSoonCount,
                            ),
                            palette = palette,
                        )
                        AcnhHeroEyebrowPill(
                            text = stringResource(
                                R.string.islanders_today_pill_events,
                                dashboard.liveFestivals.size + dashboard.liveShoppingEvents.size,
                            ),
                            palette = palette,
                        )
                    }
                }
            }
        }

        item(key = "today_shops_status") {
            LiveShopsStatusStrip(
                currentHour = state.currentHour,
                islandOrdinance = state.islandOrdinance,
                onClick = onOpenIslandGuide,
                onOpenOrdinancePicker = onOpenOrdinancePicker,
            )
        }

        item(key = "turnip_quick_entry") {
            val hasTurnipInput = state.turnipWeek.sundayBuyPrice != null ||
                state.turnipWeek.prices.any { it != null }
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
                        modifier = Modifier
                            .weight(1f)
                            .padding(end = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(2.dp),
                    ) {
                        Text(
                            text = stringResource(R.string.islanders_turnip_entry_title),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                        )
                        Text(
                            text = if (hasTurnipInput) {
                                formatTurnipHeadline(state.turnipForecast.headline)
                            } else {
                                stringResource(R.string.islanders_turnip_entry_empty)
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = if (hasTurnipInput) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            },
                        )
                    }
                    AcnhStatusTag(
                        text = stringResource(R.string.islanders_turnip_entry_cta),
                        tone = AcnhTagTone.Accent,
                    )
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
                    text = stringResource(
                        R.string.islanders_residents_gift_header,
                        dashboard.residentVillagers.size,
                        IslandersSave.MAX_RESIDENTS,
                    ),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                )
                AcnhTextButton(onClick = onManageResidents) {
                    Text(
                        stringResource(
                            if (dashboard.residentVillagers.isEmpty()) {
                                R.string.islanders_residents_mark_cta
                            } else {
                                R.string.islanders_residents_manage_cta
                            },
                        ),
                    )
                }
            }
        }

        if (dashboard.residentGiftGuides.isEmpty()) {
            item(key = "residents_gift_empty") {
                AcnhCard(
                    onClick = onManageResidents,
                    cornerRadius = 16.dp,
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f),
                            modifier = Modifier.size(42.dp),
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = AcnhIcons.Islanders,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(22.dp),
                                )
                            }
                        }
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(2.dp),
                        ) {
                            Text(
                                text = stringResource(R.string.islanders_residents_empty_title),
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            Text(
                                text = stringResource(R.string.islanders_residents_empty_compact_sub),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        Icon(
                            imageVector = AcnhIcons.ChevronRight,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }
            }
        } else {
            item(key = "residents_gift_row") {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    items(dashboard.residentGiftGuides, key = { it.villager.id }) { guide ->
                        ResidentGiftCard(
                            guide = guide,
                            currentTime = state.currentTime,
                            islandOrdinance = state.islandOrdinance,
                            onClick = { onOpenVillagerDetail(guide.villager) },
                        )
                    }
                }
            }
        }

        item(key = "birthdays_header") {
            Text(
                text = stringResource(R.string.islanders_birthdays_header),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
            )
        }

        if (dashboard.birthdayHighlights.isEmpty()) {
            item(key = "birthdays_empty") {
                AcnhCard(cornerRadius = 16.dp) {
                    Text(
                        text = stringResource(R.string.islanders_birthdays_empty),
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
                    onClick = {
                        val villager = item.villager
                        when {
                            villager != null -> onOpenVillagerDetail(villager)
                            item.isPlayer -> onOpenSettings()
                        }
                    },
                )
            }
        }

        item(key = "urgent_critters_header") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = stringResource(R.string.islanders_urgent_header, dashboard.urgentCatchableNowCount),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    if (dashboard.urgentLeavingSoonCount > 0) {
                        Box(
                            modifier = Modifier
                                .clip(acnhRoundedShape(8.dp))
                                .clickable(role = Role.Button) {
                                    onOpenMuseumCritters(null, true, true)
                                },
                        ) {
                            AcnhStatusTag(
                                text = stringResource(R.string.islanders_urgent_leaving_tag, dashboard.urgentLeavingSoonCount),
                                tone = AcnhTagTone.Caution,
                            )
                        }
                    }
                }
                if (dashboard.urgentCritters.isNotEmpty()) {
                    AcnhTextButton(
                        onClick = {
                            onOpenMuseumCritters(null, false, true)
                        },
                    ) {
                        Text(stringResource(R.string.islanders_urgent_view_all))
                    }
                }
            }
        }

        if (dashboard.urgentCritters.isEmpty()) {
            item(key = "urgent_critters_empty") {
                AcnhCard(cornerRadius = 16.dp) {
                    Text(
                        text = stringResource(R.string.islanders_urgent_empty),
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
                UrgentCritterCard(
                    item = item,
                    islandOrdinance = state.islandOrdinance,
                    onClick = { onOpenMuseumCritters(item.kind, item.leavingSoon, true) },
                    onDonate = { onToggleCritterDonated(item.critter.id) },
                )
            }
        }

        if (dashboard.liveFestivals.isNotEmpty() || dashboard.liveShoppingEvents.isNotEmpty()) {
            item(key = "live_events_header") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = stringResource(R.string.islanders_live_events_header),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                    )
                    AcnhTextButton(onClick = onOpenEventsTab) {
                        Text(stringResource(R.string.islanders_urgent_view_all))
                    }
                }
            }
            items(dashboard.liveFestivals, key = { "live_fest_${it.id}" }) { festival ->
                AcnhCard(
                    onClick = onOpenEventsTab,
                    cornerRadius = 16.dp,
                    containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.25f)
                        .compositeOver(MaterialTheme.colorScheme.surfaceContainer),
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
                                modifier = Modifier.weight(1f),
                            )
                            AcnhStatusTag(
                                text = stringResource(R.string.islanders_tag_festival_live),
                                tone = AcnhTagTone.Positive,
                            )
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
                AcnhCard(
                    onClick = onOpenEventsTab,
                    cornerRadius = 16.dp,
                ) {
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
                        AcnhStatusTag(
                            text = stringResource(R.string.islanders_tag_nook_shopping),
                            tone = AcnhTagTone.Accent,
                        )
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
private fun LiveShopsStatusStrip(
    currentHour: Int,
    islandOrdinance: IslandOrdinance,
    onClick: () -> Unit,
    onOpenOrdinancePicker: () -> Unit,
) {
    val nooksOpenHour = if (islandOrdinance == IslandOrdinance.EarlyBird) 7 else 8
    val nooksCloseHour = if (islandOrdinance == IslandOrdinance.NightOwl) 23 else 22
    val ablesOpenHour = if (islandOrdinance == IslandOrdinance.EarlyBird) 8 else 9
    val ablesCloseHour = if (islandOrdinance == IslandOrdinance.NightOwl) 22 else 21
    val nooksOpen = currentHour in nooksOpenHour until nooksCloseHour
    val ablesOpen = currentHour in ablesOpenHour until ablesCloseHour

    val nooksStatus = if (nooksOpen) {
        stringResource(R.string.islanders_today_shop_status_open, nooksCloseHour)
    } else {
        stringResource(R.string.islanders_today_shop_status_closed, nooksOpenHour)
    }
    val ablesStatus = if (ablesOpen) {
        stringResource(R.string.islanders_today_shop_status_open, ablesCloseHour)
    } else {
        stringResource(R.string.islanders_today_shop_status_closed, ablesOpenHour)
    }
    val shopAffectedByOrdinance = islandOrdinance == IslandOrdinance.EarlyBird ||
        islandOrdinance == IslandOrdinance.NightOwl ||
        islandOrdinance == IslandOrdinance.BellBoom

    AcnhCard(
        onClick = onClick,
        cornerRadius = 16.dp,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = stringResource(R.string.islanders_today_shops_title),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    if (shopAffectedByOrdinance) {
                        AcnhOrdinanceBookmarkTag(
                            ordinance = islandOrdinance,
                            shortLabel = true,
                            onClick = onOpenOrdinancePicker,
                        )
                    }
                }
                Row(
                    horizontalArrangement = Arrangement.spacedBy(2.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = stringResource(R.string.islanders_today_shops_cta),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.SemiBold,
                    )
                    Icon(
                        imageVector = AcnhIcons.ChevronRight,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(16.dp),
                    )
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                ShopStatusTile(
                    name = stringResource(R.string.islanders_today_shop_nooks_name),
                    status = nooksStatus,
                    isOpen = nooksOpen,
                    modifier = Modifier.weight(1f),
                )
                ShopStatusTile(
                    name = stringResource(R.string.islanders_today_shop_ables_name),
                    status = ablesStatus,
                    isOpen = ablesOpen,
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

@Composable
private fun ShopStatusTile(
    name: String,
    status: String,
    isOpen: Boolean,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        shape = acnhRoundedShape(12.dp),
        color = if (isOpen) {
            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.28f)
        } else {
            MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.7f)
        },
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 9.dp),
            verticalArrangement = Arrangement.spacedBy(3.dp),
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Surface(
                    shape = CircleShape,
                    color = if (isOpen) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.outline
                    },
                    modifier = Modifier.size(7.dp),
                ) {}
                Text(
                    text = name,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Text(
                text = status,
                style = MaterialTheme.typography.bodySmall,
                color = if (isOpen) {
                    MaterialTheme.colorScheme.primary
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                },
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun ResidentGiftCard(
    guide: ResidentGiftGuide,
    currentTime: LocalTime,
    islandOrdinance: IslandOrdinance,
    onClick: () -> Unit,
) {
    val schedule = remember(guide.villager.personalityEn, islandOrdinance) {
        VillagerSchedule.forPersonality(guide.villager.personalityEn)
            ?.withHourOffset(islandOrdinance.scheduleOffsetHours)
    }
    val isAwake = schedule?.isAwakeAt(currentTime)
    AcnhCard(
        onClick = onClick,
        modifier = Modifier.width(216.dp),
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
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    Text(
                        text = guide.villager.name,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = guide.villager.personality ?: stringResource(R.string.islanders_villager_fallback_role),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false),
                        )
                        if (isAwake != null) {
                            if (isAwake) {
                                AcnhStatusTag(
                                    text = stringResource(R.string.islanders_detail_schedule_awake),
                                    tone = AcnhTagTone.Positive,
                                )
                            } else {
                                Surface(
                                    shape = acnhRoundedShape(6.dp),
                                    color = MaterialTheme.colorScheme.surfaceContainerHighest,
                                    border = BorderStroke(
                                        width = 0.75.dp,
                                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f),
                                    ),
                                ) {
                                    Text(
                                        text = stringResource(R.string.islanders_detail_schedule_asleep),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp),
                                    )
                                }
                            }
                        }
                    }
                }
            }
            val anyLabel = stringResource(R.string.islanders_gift_any)
            val colorsSummary = guide.colors.distinct().joinToString(" / ").ifBlank { anyLabel }
            val stylesSummary = guide.styles.distinct().joinToString(" / ").ifBlank { anyLabel }
            Text(
                text = stringResource(R.string.islanders_gift_colors_prefix, colorsSummary),
                style = MaterialTheme.typography.bodySmall,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = stringResource(R.string.islanders_gift_styles_prefix, stylesSummary),
                style = MaterialTheme.typography.bodySmall,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = stringResource(
                    R.string.islanders_gift_safe_hint,
                    guide.colors.firstOrNull() ?: anyLabel,
                    guide.styles.firstOrNull() ?: anyLabel,
                ),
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
    val locale = currentUiLocale()
    val displayTitle = if (item.isPlayer && item.title.isBlank()) {
        stringResource(R.string.islanders_player_birthday_title)
    } else {
        item.title
    }
    val countdownLabel = when (item.daysUntil) {
        0 -> stringResource(R.string.islanders_countdown_today)
        1 -> stringResource(R.string.islanders_countdown_tomorrow)
        else -> stringResource(R.string.islanders_countdown_days, item.daysUntil)
    }
    AcnhCard(
        onClick = if (item.villager != null || item.isPlayer) onClick else null,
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
                        contentDescription = displayTitle,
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
                        text = displayTitle,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false),
                    )
                    if (item.isResident) {
                        AcnhStatusTag(text = stringResource(R.string.islanders_tag_resident), tone = AcnhTagTone.Positive)
                    }
                    if (item.isPlayer) {
                        AcnhStatusTag(text = stringResource(R.string.islanders_tag_player), tone = AcnhTagTone.Accent)
                    }
                }
                Text(
                    text = BirthdayCalculator.formatMonthDay(item.month, item.day, locale),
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
private fun UrgentCritterCard(
    item: UrgentCritterItem,
    islandOrdinance: IslandOrdinance,
    onClick: () -> Unit,
    onDonate: () -> Unit,
) {
    val critter = item.critter
    AcnhCard(
        onClick = onClick,
        cornerRadius = 16.dp,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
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
                        modifier = Modifier.weight(1f, fill = false),
                    )
                    val kindLabel = when (item.kind) {
                        "fish" -> stringResource(R.string.islanders_critter_kind_fish)
                        "bug" -> stringResource(R.string.islanders_critter_kind_bug)
                        "sea" -> stringResource(R.string.islanders_critter_kind_sea)
                        else -> item.kind
                    }
                    AcnhStatusTag(text = kindLabel)
                    if (item.leavingSoon) {
                        AcnhStatusTag(
                            text = stringResource(R.string.islanders_critter_leaving_tag),
                            tone = AcnhTagTone.Caution,
                        )
                    }
                }
                val scheduleText = item.monthSchedule.takeIf { it.isNotBlank() }?.let { formatScheduleSpec(it) }
                val adjustedSell = islandOrdinance.applyBellPrice(critter.sell)
                val meta = listOfNotNull(
                    critter.place,
                    scheduleText,
                    stringResource(R.string.islanders_bells_format, formatIslanderBells(adjustedSell)),
                ).joinToString(" · ")
                Text(
                    text = meta,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            AcnhFilterChip(
                selected = false,
                onClick = onDonate,
                unselectedContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                modifier = Modifier.heightIn(min = 40.dp),
                label = {
                    Text(
                        text = stringResource(R.string.islanders_urgent_donate_cta),
                        maxLines = 1,
                        softWrap = false,
                    )
                },
            )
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
    val focusManager = LocalFocusManager.current
    var showClearConfirm by rememberSaveable { mutableStateOf(false) }
    var sundayDraft by rememberSaveable {
        mutableStateOf(week.sundayBuyPrice?.toString().orEmpty())
    }
    var sundayFocused by remember { mutableStateOf(false) }
    val hasAnyTurnipData = week.sundayBuyPrice != null ||
        week.previousPattern != null ||
        week.prices.any { it != null } ||
        sundayDraft.isNotEmpty()
    val currentSlotIndex = remember(state.today, state.currentHour) {
        currentTurnipSlotIndex(state.today, state.currentHour)
    }
    LaunchedEffect(week.sundayBuyPrice, sundayFocused) {
        if (!sundayFocused) {
            val normalized = week.sundayBuyPrice?.toString().orEmpty()
            if (sundayDraft != normalized) {
                sundayDraft = normalized
            }
        }
    }

    val slotFocus = remember { List(TurnipWeekSave.SLOT_COUNT) { FocusRequester() } }
    var lastEdited by rememberSaveable { mutableStateOf<Int?>(null) }
    val conflict = if (forecast.isConsistent) null else {
        lastEdited?.takeIf { week.prices.getOrNull(it) != null }
            ?: week.prices.indexOfLast { it != null }
    }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .acnhVerticalScroll()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        if (showInlineSubTabs) {
            AcnhSecondaryTabs(
                options = TodaySubMode.entries.map { stringResource(it.labelRes) },
                selectedIndex = state.options.todayMode.ordinal,
                onSelect = { index ->
                    TodaySubMode.entries.getOrNull(index)?.let(onSelectTodayMode)
                },
                horizontalPadding = 0.dp,
            )
        }
        TurnipSummaryCard(
            forecast = forecast,
            canClearWeek = hasAnyTurnipData,
            onClearWeek = { showClearConfirm = true },
        )

        val parsedSunday = sundayDraft.toIntOrNull()
        val showSundayRangeHint = sundayDraft.isNotEmpty() &&
            (parsedSunday == null || parsedSunday !in 90..110)
        AcnhCard(cornerRadius = 16.dp) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Text(
                    text = stringResource(R.string.islanders_turnip_setup_title),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                )
                if (showSundayRangeHint) {
                    Text(
                        text = week.sundayBuyPrice?.let {
                            stringResource(R.string.islanders_turnip_using_previous, it)
                        } ?: stringResource(R.string.islanders_turnip_sunday_range_hint),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error,
                    )
                }
                AcnhTextField(
                    value = sundayDraft,
                    onValueChange = { raw ->
                        val digits = raw.filter { it.isDigit() }.take(3)
                        sundayDraft = digits
                        val parsed = digits.toIntOrNull()
                        when {
                            digits.isEmpty() -> onSetTurnipSundayPrice(null)
                            parsed != null && parsed in 90..110 -> onSetTurnipSundayPrice(parsed)
                        }
                    },
                    label = stringResource(R.string.islanders_turnip_sunday_label),
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Number,
                        imeAction = ImeAction.Next,
                    ),
                    keyboardActions = KeyboardActions(
                        onNext = { if (!showSundayRangeHint) slotFocus.first().requestFocus() },
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag(AcnhTestTags.TURNIP_SUNDAY_INPUT)
                        .onFocusChanged { sundayFocused = it.isFocused },
                )
                Text(
                    text = stringResource(R.string.islanders_turnip_prev_pattern_label),
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold,
                )
                androidx.compose.foundation.layout.FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    AcnhFilterChip(
                        selected = week.previousPattern == null,
                        onClick = { onSetTurnipPreviousPattern(null) },
                        unselectedContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                        label = { Text(stringResource(R.string.islanders_turnip_pattern_unknown)) },
                    )
                    TurnipPattern.entries.forEach { pattern ->
                        AcnhFilterChip(
                            selected = week.previousPattern == pattern,
                            onClick = { onSetTurnipPreviousPattern(pattern) },
                            unselectedContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                            label = { Text(stringResource(pattern.labelRes())) },
                        )
                    }
                }
            }
        }

        if (forecast.isConsistent) {
            TurnipRangeChartCard(
                forecasts = forecast.slotForecasts,
                referenceBuyPrice = week.sundayBuyPrice ?: 100,
            )
        }

        Text(
            text = stringResource(R.string.islanders_turnip_grid_header),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
        )

        for (amSlot in slotFocus.indices step 2) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                for (slot in amSlot..amSlot + 1) {
                    TurnipHalfDaySlotField(
                        slotForecast = forecast.slotForecasts[slot],
                        observed = week.prices.getOrNull(slot),
                        isCurrentSlot = slot == currentSlotIndex,
                        requester = slotFocus[slot],
                        next = slotFocus.getOrNull(slot + 1),
                        conflict = conflict == slot,
                        onValueChange = {
                            lastEdited = slot
                            onSetTurnipHalfDayPrice(slot, it)
                        },
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }

        Spacer(Modifier.height(16.dp))
    }

    if (showClearConfirm) {
        AcnhAlertDialog(
            onDismissRequest = { showClearConfirm = false },
            title = stringResource(R.string.islanders_turnip_clear_dialog_title),
            summary = stringResource(R.string.islanders_turnip_clear_dialog_summary),
            confirmLabel = stringResource(R.string.islanders_turnip_clear_dialog_confirm),
            onConfirm = {
                showClearConfirm = false
                focusManager.clearFocus(force = true)
                sundayDraft = ""
                lastEdited = null
                onClearTurnipWeek()
            },
            dismissLabel = stringResource(R.string.islanders_turnip_clear_dialog_cancel),
            isDestructive = true,
        )
    }
}

private fun currentTurnipSlotIndex(today: LocalDate, currentHour: Int): Int? {
    val dayIndex = when (today.dayOfWeek) {
        DayOfWeek.MONDAY -> 0
        DayOfWeek.TUESDAY -> 1
        DayOfWeek.WEDNESDAY -> 2
        DayOfWeek.THURSDAY -> 3
        DayOfWeek.FRIDAY -> 4
        DayOfWeek.SATURDAY -> 5
        DayOfWeek.SUNDAY -> return null
    }
    return dayIndex * 2 + if (currentHour < 12) 0 else 1
}

@Composable
private fun TurnipSummaryCard(
    forecast: TurnipForecastResult,
    canClearWeek: Boolean,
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
                    text = stringResource(R.string.islanders_turnip_eyebrow),
                    palette = palette,
                    showAccentDot = true,
                )
                if (canClearWeek) {
                    AcnhTextButton(
                        onClick = onClearWeek,
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                    ) {
                        Text(stringResource(R.string.islanders_turnip_clear_week), color = palette.content)
                    }
                }
            }
            Text(
                text = formatTurnipHeadline(forecast.headline),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = palette.content,
            )
            Text(
                text = formatTurnipAdvice(forecast.advice),
                style = MaterialTheme.typography.bodySmall,
                color = palette.content.copy(alpha = 0.9f),
            )
            if (forecast.isConsistent) {
                androidx.compose.foundation.layout.FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    AcnhHeroEyebrowPill(
                        text = stringResource(R.string.islanders_turnip_guaranteed, forecast.guaranteedMinPrice),
                        palette = palette,
                    )
                    AcnhHeroEyebrowPill(
                        text = stringResource(R.string.islanders_turnip_potential_max, forecast.potentialMaxPrice),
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
                                text = stringResource(entry.pattern.labelRes()),
                                style = MaterialTheme.typography.labelSmall,
                                color = palette.content,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.width(84.dp),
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
private fun TurnipRangeChartCard(
    forecasts: List<TurnipSlotForecast>,
    referenceBuyPrice: Int,
) {
    val primary = MaterialTheme.colorScheme.primary
    val bandColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
    val gridColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)

    AcnhCard(cornerRadius = 16.dp) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(R.string.islanders_turnip_chart_title),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )
                Text(
                    text = stringResource(R.string.islanders_turnip_chart_legend),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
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

                // Sunday buy-price reference line (falls back to 100 Bells when unset)
                val buyRefY = yFor(referenceBuyPrice)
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
                stringArrayResource(R.array.islanders_turnip_days).forEach { day ->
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
    isCurrentSlot: Boolean,
    requester: FocusRequester,
    next: FocusRequester?,
    conflict: Boolean,
    onValueChange: (Int?) -> Unit,
    modifier: Modifier = Modifier,
) {
    val focusManager = LocalFocusManager.current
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

    val card = remember { BringIntoViewRequester() }
    LaunchedEffect(isFocused, conflict) {
        if (isFocused) {
            withFrameNanos { }
            card.bringIntoView()
        }
    }
    AcnhCard(
        modifier = modifier.bringIntoViewRequester(card),
        cornerRadius = 16.dp,
        border = if (isCurrentSlot) {
            BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary)
        } else {
            null
        },
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = formatTurnipSlotLabel(slotForecast),
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        color = if (isCurrentSlot) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.onSurface
                        },
                        modifier = Modifier.weight(1f, fill = false),
                    )
                    if (isCurrentSlot) {
                        AcnhStatusTag(
                            text = stringResource(R.string.islanders_turnip_slot_now),
                            tone = AcnhTagTone.Positive,
                        )
                    }
                }
                val hint = if (observed != null) {
                    stringResource(R.string.islanders_turnip_slot_entered)
                } else if (slotForecast.maxPrice > 0) {
                    "${slotForecast.minPrice}~${slotForecast.maxPrice}"
                } else {
                    "—"
                }
                Text(
                    text = hint,
                    style = MaterialTheme.typography.labelSmall,
                    maxLines = 1,
                    softWrap = false,
                    color = if (observed != null) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            if (conflict) {
                Text(
                    text = stringResource(R.string.islanders_turnip_check_prices),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error,
                )
            }
            AcnhTextField(
                value = draft,
                onValueChange = { raw ->
                    val digits = raw.filter { it.isDigit() }.take(3)
                    draft = digits
                    val parsed = digits.toIntOrNull()
                    if (digits.isEmpty()) {
                        onValueChange(null)
                    } else if (parsed != null && parsed in 1..999) {
                        onValueChange(parsed)
                    }
                },
                placeholder = stringResource(R.string.islanders_turnip_slot_placeholder),
                singleLine = true,
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Number,
                    imeAction = if (next == null) ImeAction.Done else ImeAction.Next,
                ),
                keyboardActions = KeyboardActions(
                    onNext = { next?.requestFocus() },
                    onDone = { focusManager.clearFocus() },
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .focusRequester(requester)
                    .testTag(AcnhTestTags.turnipSlotInput(slotForecast.slotIndex))
                    .onFocusChanged { isFocused = it.isFocused },
            )
        }
    }
}
