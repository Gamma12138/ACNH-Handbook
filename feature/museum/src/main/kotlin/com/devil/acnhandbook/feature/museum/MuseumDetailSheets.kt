package com.devil.acnhandbook.feature.museum

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.displayCutoutPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.devil.acnhandbook.designsystem.AcnhAssetImage
import com.devil.acnhandbook.designsystem.AcnhButton
import com.devil.acnhandbook.designsystem.AcnhCard
import com.devil.acnhandbook.designsystem.AcnhFilterChip
import com.devil.acnhandbook.designsystem.AcnhHorizontalDivider
import com.devil.acnhandbook.designsystem.AcnhIconButton
import com.devil.acnhandbook.designsystem.AcnhIcons
import com.devil.acnhandbook.designsystem.AcnhModalBottomSheet
import com.devil.acnhandbook.designsystem.AcnhOutlinedButton
import com.devil.acnhandbook.designsystem.AcnhSegmentedTabs
import com.devil.acnhandbook.designsystem.AcnhStatusTag
import com.devil.acnhandbook.designsystem.AcnhTagTone
import com.devil.acnhandbook.designsystem.LocalAcnhSemanticColors
import com.devil.acnhandbook.designsystem.acnhCardBorder
import com.devil.acnhandbook.designsystem.acnhVerticalScroll
import com.devil.acnhandbook.domain.museum.CritterSchedule
import com.devil.acnhandbook.domain.save.Hemisphere
import com.devil.acnhandbook.model.Artwork
import com.devil.acnhandbook.model.Critter
import com.devil.acnhandbook.model.Fossil
import com.devil.acnhandbook.model.IslandOrdinance
import java.text.NumberFormat
import java.util.Locale

private data class ArtworkZoomTarget(
    val assetPath: String,
    val badgeLabel: String,
    val isFake: Boolean,
)

@Composable
internal fun ArtworkDetailSheet(
    artwork: Artwork,
    isDonated: Boolean,
    onToggleDonated: () -> Unit,
    onDismiss: () -> Unit,
) {
    val hasFakeComparison = !artwork.isAlwaysGenuine && artwork.fakeIcon != null
    val fakeDetailVariants = artwork.allFakeDetailIcons
    val hasBothDetailCrops = artwork.detailIcon != null && fakeDetailVariants.isNotEmpty()
    val hasMultipleFakeVariants = fakeDetailVariants.size > 1
    var showDetailCrops by rememberSaveable(artwork.id) { mutableStateOf(hasBothDetailCrops) }
    var selectedFakeVariantIndex by rememberSaveable(artwork.id) { mutableIntStateOf(0) }
    val clampedFakeVariantIndex = selectedFakeVariantIndex.coerceIn(0, (fakeDetailVariants.size - 1).coerceAtLeast(0))
    var zoomTarget by remember(artwork.id) { mutableStateOf<ArtworkZoomTarget?>(null) }

    AcnhModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .acnhVerticalScroll()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    Text(
                        text = artwork.name,
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    val subtitle = listOfNotNull(
                        stringResource(
                            if (artwork.kind == "painting") {
                                R.string.museum_art_kind_painting
                            } else {
                                R.string.museum_art_kind_sculpture
                            },
                        ),
                        artwork.nameEn?.takeIf { !it.equals(artwork.name, ignoreCase = true) },
                    ).joinToString(" · ")
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }

                AcnhStatusTag(
                    text = stringResource(
                        if (artwork.isAlwaysGenuine) {
                            R.string.museum_art_detail_always_real
                        } else {
                            R.string.museum_art_detail_has_fake
                        },
                    ),
                    tone = if (artwork.isAlwaysGenuine) AcnhTagTone.Positive else AcnhTagTone.Caution,
                    large = true,
                )
            }

            if (hasFakeComparison) {
                if (hasBothDetailCrops) {
                    AcnhSegmentedTabs(
                        options = listOf(
                            stringResource(R.string.museum_art_compare_detail),
                            stringResource(R.string.museum_art_compare_full),
                        ),
                        selectedIndex = if (showDetailCrops) 0 else 1,
                        onSelect = { showDetailCrops = it == 0 },
                        modifier = Modifier.fillMaxWidth(),
                        compact = true,
                    )
                }

                if (hasMultipleFakeVariants && !showDetailCrops) {
                    Text(
                        text = stringResource(R.string.museum_art_full_shared),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                if (hasMultipleFakeVariants && showDetailCrops) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = stringResource(R.string.museum_art_fake_variant_label),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        fakeDetailVariants.indices.forEach { index ->
                            AcnhFilterChip(
                                selected = clampedFakeVariantIndex == index,
                                onClick = { selectedFakeVariantIndex = index },
                                label = { Text(artworkFakeVariantLabel(index)) },
                                unselectedContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                            )
                        }
                    }
                }

                val genuinePath = if (showDetailCrops && hasBothDetailCrops) {
                    artwork.detailIcon ?: artwork.icon
                } else {
                    artwork.icon
                }
                val fakePath = if (showDetailCrops && hasBothDetailCrops) {
                    fakeDetailVariants.getOrNull(clampedFakeVariantIndex) ?: artwork.fakeIcon ?: artwork.icon
                } else {
                    artwork.fakeIcon ?: artwork.icon
                }
                val genuineLabel = stringResource(R.string.museum_art_tab_genuine)
                val fakeLabel = if (showDetailCrops && hasMultipleFakeVariants) {
                    stringResource(R.string.museum_art_tab_fake_variant, artworkFakeVariantLabel(clampedFakeVariantIndex))
                } else {
                    stringResource(R.string.museum_art_tab_fake)
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    ArtworkCompareTile(
                        assetPath = genuinePath,
                        badgeLabel = genuineLabel,
                        isFake = false,
                        contentDescription = "${artwork.name} · $genuineLabel",
                        onClick = { zoomTarget = ArtworkZoomTarget(genuinePath, genuineLabel, false) },
                        modifier = Modifier.weight(1f),
                    )
                    ArtworkCompareTile(
                        assetPath = fakePath,
                        badgeLabel = fakeLabel,
                        isFake = true,
                        contentDescription = "${artwork.name} · $fakeLabel",
                        onClick = { zoomTarget = ArtworkZoomTarget(fakePath, fakeLabel, true) },
                        modifier = Modifier.weight(1f),
                    )
                }

                Text(
                    text = stringResource(R.string.museum_art_tap_to_zoom_hint),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.fillMaxWidth(),
                    textAlign = TextAlign.Center,
                )
            } else {
                val genuineLabel = stringResource(R.string.museum_art_tab_genuine)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    ArtworkCompareTile(
                        assetPath = artwork.icon,
                        badgeLabel = genuineLabel,
                        isFake = false,
                        contentDescription = artwork.name,
                        onClick = { zoomTarget = ArtworkZoomTarget(artwork.icon, genuineLabel, false) },
                        modifier = Modifier.weight(1f),
                    )
                    artwork.detailIcon?.let { detailImage ->
                        val cropLabel = stringResource(R.string.museum_art_detail_crop_label)
                        ArtworkCompareTile(
                            assetPath = detailImage,
                            badgeLabel = cropLabel,
                            isFake = false,
                            contentDescription = stringResource(R.string.museum_art_detail_crop_cd, artwork.name),
                            onClick = { zoomTarget = ArtworkZoomTarget(detailImage, cropLabel, false) },
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }

            val semanticColors = LocalAcnhSemanticColors.current
            Surface(
                shape = MaterialTheme.shapes.medium,
                color = if (artwork.isAlwaysGenuine) {
                    semanticColors.positiveContainer
                } else {
                    semanticColors.cautionContainer
                },
                border = if (artwork.isAlwaysGenuine) {
                    null
                } else {
                    BorderStroke(1.dp, semanticColors.caution.copy(alpha = 0.28f))
                },
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    val clueTextColor = if (artwork.isAlwaysGenuine) {
                        semanticColors.onPositiveContainer
                    } else {
                        semanticColors.onCautionContainer
                    }
                    Text(
                        text = stringResource(R.string.museum_art_clue_title),
                        style = MaterialTheme.typography.titleSmall,
                        color = clueTextColor,
                    )
                    Text(
                        text = artwork.forgeryClue ?: stringResource(R.string.museum_art_clue_always_real),
                        style = MaterialTheme.typography.bodyMedium,
                        color = clueTextColor,
                    )
                    if ((artwork.forgeryVariants ?: 0) > 1) {
                        Text(
                            text = stringResource(R.string.museum_art_fake_variants_note, artwork.forgeryVariants ?: 0),
                            style = MaterialTheme.typography.bodySmall,
                            color = clueTextColor.copy(alpha = 0.85f),
                        )
                    }
                }
            }

            AcnhCard(
                cornerRadius = 16.dp,
                containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                border = acnhCardBorder(MaterialTheme.colorScheme.outlineVariant),
                tonalElevation = 0.dp,
                contentPadding = androidx.compose.foundation.layout.PaddingValues(14.dp),
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Text(
                        text = stringResource(R.string.museum_art_original_title),
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = listOfNotNull(
                            artwork.originalTitleZh,
                            artwork.originalTitle?.takeIf { !it.equals(artwork.originalTitleZh, ignoreCase = true) },
                        ).joinToString(" · ").ifEmpty { stringResource(R.string.museum_unknown) },
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = artwork.artist ?: stringResource(R.string.museum_art_artist_unknown),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            DonationActionButton(
                isDonated = isDonated,
                onClick = onToggleDonated,
            )
        }
    }

    zoomTarget?.let { target ->
        ArtworkZoomDialog(
            artworkName = artwork.name,
            target = target,
            onDismiss = { zoomTarget = null },
        )
    }
}

@Composable
private fun artworkFakeVariantLabel(index: Int): String = when (index) {
    0 -> stringResource(R.string.museum_art_fake_variant_day)
    1 -> stringResource(R.string.museum_art_fake_variant_night)
    else -> stringResource(R.string.museum_art_fake_variant_indexed, index + 1)
}

@Composable
private fun ArtworkCompareTile(
    assetPath: String,
    badgeLabel: String,
    isFake: Boolean,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val semanticColors = LocalAcnhSemanticColors.current
    val borderColor = if (isFake) {
        semanticColors.caution.copy(alpha = 0.45f)
    } else {
        semanticColors.positive.copy(alpha = 0.40f)
    }
    Surface(
        modifier = modifier
            .height(186.dp)
            .clip(MaterialTheme.shapes.large)
            .clickable(role = Role.Button, onClick = onClick),
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        border = acnhCardBorder(borderColor),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            AcnhAssetImage(
                assetPath = assetPath,
                contentDescription = contentDescription,
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
            )
            AcnhStatusTag(
                text = badgeLabel,
                tone = if (isFake) AcnhTagTone.Caution else AcnhTagTone.Positive,
            )
        }
    }
}

@Composable
private fun ArtworkZoomDialog(
    artworkName: String,
    target: ArtworkZoomTarget,
    onDismiss: () -> Unit,
) {
    var scale by remember(target.assetPath) { mutableFloatStateOf(1f) }
    var offset by remember(target.assetPath) { mutableStateOf(Offset.Zero) }
    var containerSize by remember { mutableStateOf(IntSize.Zero) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.90f))
                .onSizeChanged { containerSize = it },
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .pointerInput(target.assetPath) {
                        detectTapGestures(
                            onDoubleTap = {
                                if (scale > 1.05f) {
                                    scale = 1f
                                    offset = Offset.Zero
                                } else {
                                    scale = 2.2f
                                }
                            },
                        )
                    }
                    .pointerInput(target.assetPath, containerSize) {
                        detectTransformGestures { _, pan, zoom, _ ->
                            val nextScale = (scale * zoom).coerceIn(1f, 4f)
                            scale = nextScale
                            if (nextScale <= 1.01f) {
                                offset = Offset.Zero
                            } else {
                                val maxX = (containerSize.width * (nextScale - 1f) / 2f).coerceAtLeast(0f)
                                val maxY = (containerSize.height * (nextScale - 1f) / 2f).coerceAtLeast(0f)
                                val next = offset + pan
                                offset = Offset(
                                    x = next.x.coerceIn(-maxX, maxX),
                                    y = next.y.coerceIn(-maxY, maxY),
                                )
                            }
                        }
                    },
                contentAlignment = Alignment.Center,
            ) {
                AcnhAssetImage(
                    assetPath = target.assetPath,
                    contentDescription = "$artworkName · ${target.badgeLabel}",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 24.dp, vertical = 72.dp)
                        .graphicsLayer {
                            scaleX = scale
                            scaleY = scale
                            translationX = offset.x
                            translationY = offset.y
                        },
                )
            }

            Row(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .displayCutoutPadding()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f),
                ) {
                    Text(
                        text = artworkName,
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false),
                    )
                    AcnhStatusTag(
                        text = target.badgeLabel,
                        tone = if (target.isFake) AcnhTagTone.Caution else AcnhTagTone.Positive,
                    )
                }
                AcnhIconButton(onClick = onDismiss) {
                    Icon(
                        imageVector = Icons.Filled.Close,
                        contentDescription = stringResource(R.string.museum_art_zoom_close),
                        tint = Color.White,
                    )
                }
            }
        }
    }
}

@Composable
internal fun CritterDetailSheet(
    critter: Critter,
    scientificName: String?,
    hemisphere: Hemisphere,
    currentMonth: Int,
    currentHour: Int,
    islandOrdinance: IslandOrdinance = IslandOrdinance.None,
    isDonated: Boolean,
    onToggleDonated: () -> Unit,
    onDismiss: () -> Unit,
) {
    val schedule = CritterSchedule.scheduleFor(critter, hemisphere)
    val availableNow = CritterSchedule.isActive(critter, hemisphere, currentMonth, currentHour)
    val kindLabel = when (critter.kind) {
        "fish" -> stringResource(R.string.museum_critter_kind_fish)
        "bug" -> stringResource(R.string.museum_critter_kind_bug)
        "sea" -> stringResource(R.string.museum_critter_kind_sea_full)
        else -> critter.kind
    }

    AcnhModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .acnhVerticalScroll()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Surface(
                    shape = MaterialTheme.shapes.large,
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                    modifier = Modifier.size(84.dp),
                ) {
                    AcnhAssetImage(
                        assetPath = MuseumViewModel.critterPortraitAsset(critter.id),
                        contentDescription = critter.name,
                        modifier = Modifier.padding(8.dp),
                    )
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Text(
                            text = critter.name,
                            style = MaterialTheme.typography.headlineSmall,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false),
                        )
                        if (availableNow) {
                            AcnhStatusTag(
                                text = stringResource(R.string.museum_critter_now),
                                tone = AcnhTagTone.Positive,
                                large = true,
                            )
                        }
                    }
                    Text(
                        text = stringResource(R.string.museum_critter_num_format, kindLabel, critter.num),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    if (!scientificName.isNullOrBlank()) {
                        Text(
                            text = scientificName,
                            style = MaterialTheme.typography.bodySmall,
                            fontStyle = FontStyle.Italic,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }

            AcnhCard(
                cornerRadius = 16.dp,
                containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                border = acnhCardBorder(MaterialTheme.colorScheme.outlineVariant),
                tonalElevation = 0.dp,
                contentPadding = androidx.compose.foundation.layout.PaddingValues(14.dp),
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    MetadataLine(
                        stringResource(R.string.museum_critter_meta_location),
                        critter.place ?: stringResource(R.string.museum_unknown),
                    )
                    if (critter.sell > 0) {
                        val baseSell = islandOrdinance.applyBellPrice(critter.sell)
                        val specialSell = (critter.sell * 1.5).toInt()
                        val bellBoomSuffix = if (islandOrdinance == IslandOrdinance.BellBoom) {
                            " · ${stringResource(R.string.museum_bell_boom_tag)}"
                        } else {
                            ""
                        }
                        MetadataLine(
                            stringResource(R.string.museum_critter_meta_sell),
                            stringResource(R.string.museum_bells_format, formatBells(baseSell)) + bellBoomSuffix,
                        )
                        when (critter.kind) {
                            "fish" -> MetadataLine(
                                stringResource(R.string.museum_critter_meta_cj),
                                stringResource(R.string.museum_bells_format, formatBells(specialSell)),
                            )
                            "bug" -> MetadataLine(
                                stringResource(R.string.museum_critter_meta_flick),
                                stringResource(R.string.museum_bells_format, formatBells(specialSell)),
                            )
                        }
                    }
                    if (!critter.weather.isNullOrBlank()) {
                        MetadataLine(stringResource(R.string.museum_critter_meta_weather), critter.weather.orEmpty())
                    }
                    if (!critter.shadow.isNullOrBlank()) {
                        MetadataLine(stringResource(R.string.museum_critter_meta_shadow), critter.shadow.orEmpty())
                    }
                    if (!critter.speed.isNullOrBlank()) {
                        MetadataLine(stringResource(R.string.museum_critter_meta_speed), critter.speed.orEmpty())
                    }
                    if (critter.unlock > 0) {
                        MetadataLine(
                            stringResource(R.string.museum_critter_meta_unlock),
                            stringResource(R.string.museum_critter_unlock_format, critter.unlock),
                        )
                    }
                    val thisMonthSpec = schedule.getOrNull(currentMonth - 1)?.takeIf { it.isNotBlank() }
                    MetadataLine(
                        stringResource(R.string.museum_critter_meta_this_month),
                        if (thisMonthSpec != null) {
                            formatScheduleSpec(thisMonthSpec)
                        } else {
                            stringResource(R.string.museum_critter_not_this_month)
                        },
                    )
                }
            }

            val hemiText = stringResource(
                if (hemisphere == Hemisphere.North) {
                    R.string.museum_hero_hemi_north
                } else {
                    R.string.museum_hero_hemi_south
                },
            )
            Text(
                text = stringResource(R.string.museum_critter_calendar_title, hemiText),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )
            val distinctActiveSpecs = schedule.filter { it.isNotBlank() }.distinct()
            if (distinctActiveSpecs.isNotEmpty()) {
                val formattedSummary = distinctActiveSpecs
                    .map { formatScheduleSpec(it) }
                    .distinct()
                    .joinToString(" / ")
                Text(
                    text = stringResource(R.string.museum_critter_calendar_hours_summary, formattedSummary),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                for (row in 0 until 3) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        for (col in 0 until 4) {
                            val month = row * 4 + col + 1
                            val spec = schedule.getOrNull(month - 1).orEmpty()
                            val active = spec.isNotBlank()
                            val isCurrent = month == currentMonth
                            Surface(
                                modifier = Modifier.weight(1f),
                                shape = MaterialTheme.shapes.small,
                                color = if (active) {
                                    MaterialTheme.colorScheme.primaryContainer
                                } else {
                                    MaterialTheme.colorScheme.surfaceContainerHigh
                                },
                                border = if (isCurrent) {
                                    BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary)
                                } else {
                                    null
                                },
                            ) {
                                Column(
                                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 8.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(2.dp),
                                ) {
                                    Text(
                                        text = formatShortMonth(month),
                                        style = MaterialTheme.typography.labelLarge,
                                        color = if (active) {
                                            MaterialTheme.colorScheme.onPrimaryContainer
                                        } else {
                                            MaterialTheme.colorScheme.onSurfaceVariant
                                        },
                                    )
                                    Text(
                                        text = if (active) formatCompactCellSpec(spec) else "—",
                                        style = MaterialTheme.typography.labelSmall,
                                        textAlign = TextAlign.Center,
                                        color = if (active) {
                                            MaterialTheme.colorScheme.onPrimaryContainer
                                        } else {
                                            MaterialTheme.colorScheme.onSurfaceVariant
                                        },
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                            }
                        }
                    }
                }
            }

            DonationActionButton(
                isDonated = isDonated,
                onClick = onToggleDonated,
            )
        }
    }
}

@Composable
internal fun FossilDetailSheet(
    fossil: Fossil,
    groupParts: List<Fossil>,
    donatedFossilIds: Set<String>,
    islandOrdinance: IslandOrdinance = IslandOrdinance.None,
    onToggleFossilDonated: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    val isDonated = fossil.id in donatedFossilIds

    AcnhModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .acnhVerticalScroll()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Surface(
                    shape = MaterialTheme.shapes.large,
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                    modifier = Modifier.size(80.dp),
                ) {
                    AcnhAssetImage(
                        assetPath = fossil.icon,
                        contentDescription = fossil.name,
                        modifier = Modifier.padding(10.dp),
                    )
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Text(
                        text = fossil.name,
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    fossil.nameEn
                        ?.takeIf { it.isNotBlank() && !it.equals(fossil.name, ignoreCase = true) }
                        ?.let { en ->
                            Text(
                                text = en,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    val adjustedSell = islandOrdinance.applyBellPrice(fossil.sell)
                    val headerSellLabel = stringResource(R.string.museum_fossil_sell_label, formatBells(adjustedSell)) +
                        if (islandOrdinance == IslandOrdinance.BellBoom) {
                            " · ${stringResource(R.string.museum_bell_boom_tag)}"
                        } else {
                            ""
                        }
                    Text(
                        text = headerSellLabel,
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
            }

            if (groupParts.size > 1) {
                val donatedInGroup = groupParts.count { it.id in donatedFossilIds }
                Text(
                    text = stringResource(
                        R.string.museum_fossil_group_title,
                        fossil.group.orEmpty(),
                        donatedInGroup,
                        groupParts.size,
                    ),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                )

                Surface(
                    shape = MaterialTheme.shapes.medium,
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                ) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        groupParts.forEachIndexed { index, part ->
                            val partDonated = part.id in donatedFossilIds
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 56.dp)
                                    .padding(horizontal = 14.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(2.dp),
                                ) {
                                    Text(
                                        text = part.name,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = MaterialTheme.colorScheme.onSurface,
                                    )
                                    val partSell = islandOrdinance.applyBellPrice(part.sell)
                                    val sellLabel = stringResource(R.string.museum_bells_format, formatBells(partSell)) +
                                        if (islandOrdinance == IslandOrdinance.BellBoom) {
                                            " · ${stringResource(R.string.museum_bell_boom_tag)}"
                                        } else {
                                            ""
                                        }
                                    Text(
                                        text = sellLabel,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                                AcnhFilterChip(
                                    selected = partDonated,
                                    onClick = { onToggleFossilDonated(part.id) },
                                    unselectedContainerColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                                    label = {
                                        Text(
                                            stringResource(
                                                if (partDonated) R.string.museum_chip_donated else R.string.museum_chip_donate,
                                            ),
                                        )
                                    },
                                    modifier = Modifier.heightIn(min = 48.dp),
                                )
                            }
                            if (index < groupParts.lastIndex) {
                                AcnhHorizontalDivider(
                                    color = MaterialTheme.colorScheme.outlineVariant,
                                    modifier = Modifier.padding(horizontal = 14.dp),
                                )
                            }
                        }
                    }
                }
            }

            DonationActionButton(
                isDonated = isDonated,
                onClick = { onToggleFossilDonated(fossil.id) },
            )
        }
    }
}

@Composable
internal fun CritterScheduleSheet(
    selectedMonth: Int?,
    selectedHour: Int?,
    currentMonth: Int,
    currentHour: Int,
    onSelectMonth: (Int?) -> Unit,
    onSelectHour: (Int?) -> Unit,
    onSelectNow: () -> Unit,
    onDismiss: () -> Unit,
) {
    AcnhModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .acnhVerticalScroll()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(R.string.museum_schedule_sheet_title),
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )
                val nowSummary = stringResource(
                    R.string.museum_schedule_month_hour,
                    formatShortMonth(currentMonth),
                    formatHour(currentHour),
                )
                AcnhOutlinedButton(
                    onClick = {
                        onSelectNow()
                        onDismiss()
                    },
                    modifier = Modifier.heightIn(min = 48.dp),
                ) {
                    Text(stringResource(R.string.museum_schedule_now_cta, nowSummary), maxLines = 1)
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(R.string.museum_schedule_month),
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                AcnhFilterChip(
                    selected = selectedMonth == null,
                    onClick = { onSelectMonth(null) },
                    unselectedContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                    label = { Text(stringResource(R.string.museum_schedule_all_year)) },
                    modifier = Modifier.heightIn(min = 48.dp),
                )
            }
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                for (row in 0 until 3) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        for (col in 0 until 4) {
                            val month = row * 4 + col + 1
                            ScheduleGridCell(
                                label = formatShortMonth(month),
                                selected = selectedMonth == month,
                                onClick = {
                                    onSelectMonth(if (selectedMonth == month) null else month)
                                },
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(R.string.museum_schedule_hour),
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                AcnhFilterChip(
                    selected = selectedHour == null,
                    onClick = { onSelectHour(null) },
                    unselectedContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                    label = { Text(stringResource(R.string.museum_schedule_all_day)) },
                    modifier = Modifier.heightIn(min = 48.dp),
                )
            }
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                for (row in 0 until 4) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        for (col in 0 until 6) {
                            val hour = row * 6 + col
                            ScheduleGridCell(
                                label = hour.toString().padStart(2, '0'),
                                selected = selectedHour == hour,
                                monospace = true,
                                onClick = {
                                    onSelectHour(if (selectedHour == hour) null else hour)
                                },
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }
                }
            }

            AcnhButton(
                onClick = onDismiss,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp),
            ) {
                Text(stringResource(R.string.museum_schedule_done))
            }
        }
    }
}

@Composable
private fun ScheduleGridCell(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    monospace: Boolean = false,
) {
    Surface(
        onClick = onClick,
        modifier = modifier.heightIn(min = 48.dp),
        shape = MaterialTheme.shapes.small,
        color = if (selected) {
            MaterialTheme.colorScheme.primaryContainer
        } else {
            MaterialTheme.colorScheme.surfaceContainerHigh
        },
        border = if (selected) {
            BorderStroke(1.dp, MaterialTheme.colorScheme.primary)
        } else {
            null
        },
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                fontFamily = if (monospace) FontFamily.Monospace else FontFamily.Default,
                color = if (selected) {
                    MaterialTheme.colorScheme.onPrimaryContainer
                } else {
                    MaterialTheme.colorScheme.onSurface
                },
                textAlign = TextAlign.Center,
                maxLines = 1,
            )
        }
    }
}

@Composable
private fun MetadataLine(
    label: String,
    value: String,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Top,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.width(12.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface,
            fontWeight = FontWeight.Medium,
            textAlign = TextAlign.End,
            modifier = Modifier.weight(1f, fill = false),
        )
    }
}

@Composable
private fun DonationActionButton(
    isDonated: Boolean,
    onClick: () -> Unit,
) {
    if (isDonated) {
        AcnhOutlinedButton(
            onClick = onClick,
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp),
        ) {
            Icon(
                imageVector = AcnhIcons.Check,
                contentDescription = null,
                modifier = Modifier.size(18.dp),
            )
            Spacer(Modifier.width(8.dp))
            Text(stringResource(R.string.museum_action_donated_undo))
        }
    } else {
        AcnhButton(
            onClick = onClick,
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp),
        ) {
            Text(stringResource(R.string.museum_action_mark_donated))
        }
    }
}

@Composable
internal fun formatShortMonth(month1To12: Int): String {
    val months = stringArrayResource(R.array.museum_months_short)
    return months.getOrElse(month1To12 - 1) { month1To12.toString() }
}

@Composable
internal fun formatHour(hour0To23: Int): String =
    stringResource(R.string.museum_hour_format, hour0To23)

@Composable
internal fun formatScheduleSpec(spec: String): String {
    val trimmed = spec.trim()
    return if (
        trimmed == "全天" ||
        trimmed.equals("ALL_DAY", ignoreCase = true) ||
        trimmed.equals("All day", ignoreCase = true)
    ) {
        stringResource(R.string.museum_schedule_all_day)
    } else {
        val separator = stringResource(R.string.museum_schedule_list_separator)
        trimmed.replace("、", separator)
    }
}

@Composable
internal fun formatCompactCellSpec(spec: String): String {
    val trimmed = spec.trim()
    if (
        trimmed == "全天" ||
        trimmed.equals("ALL_DAY", ignoreCase = true) ||
        trimmed.equals("All day", ignoreCase = true)
    ) {
        return stringResource(R.string.museum_schedule_all_day)
    }
    return trimmed
        .replace(":00", "")
        .replace(" ", "")
        .replace("、", "\n")
        .replace(",", "\n")
        .replace("&", "\n")
        .replace("/", "\n")
}

internal fun formatBells(amount: Int): String =
    NumberFormat.getIntegerInstance(Locale.US).format(amount)
