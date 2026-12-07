package com.devil.acnhandbook

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.devil.acnhandbook.designsystem.AcnhCard
import com.devil.acnhandbook.designsystem.AcnhModalBottomSheet
import com.devil.acnhandbook.designsystem.acnhVerticalScroll
import com.devil.acnhandbook.navigation.AcnhDestination

@Composable
fun HelpBottomSheet(
    destination: AcnhDestination,
    sourceCommit: String,
    onDismiss: () -> Unit,
) {
    val content = helpContentFor(destination)

    AcnhModalBottomSheet(
        onDismissRequest = onDismiss,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .acnhVerticalScroll()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp)
                .padding(bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Text(
                text = content.title,
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = content.summary,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            AcnhCard(
                cornerRadius = 16.dp,
                shape = MaterialTheme.shapes.medium,
                containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                tonalElevation = 0.dp,
            ) {
                content.tips.forEachIndexed { index, tip ->
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Text(
                            text = tip.heading,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            text = tip.body,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    if (index < content.tips.lastIndex) {
                        HorizontalDivider(
                            color = MaterialTheme.colorScheme.outlineVariant,
                            modifier = Modifier.padding(horizontal = 16.dp),
                        )
                    }
                }
            }

            Text(
                text = stringResource(R.string.help_footer, sourceCommit),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

private data class HelpTip(val heading: String, val body: String)
private data class HelpContent(
    val title: String,
    val summary: String,
    val tips: List<HelpTip>,
)

@Composable
private fun helpContentFor(destination: AcnhDestination): HelpContent = when (destination) {
    AcnhDestination.Flowers -> HelpContent(
        title = stringResource(R.string.help_flowers_title),
        summary = stringResource(R.string.help_flowers_summary),
        tips = listOf(
            HelpTip(stringResource(R.string.help_flowers_tip1_h), stringResource(R.string.help_flowers_tip1_b)),
            HelpTip(stringResource(R.string.help_flowers_tip2_h), stringResource(R.string.help_flowers_tip2_b)),
            HelpTip(stringResource(R.string.help_flowers_tip3_h), stringResource(R.string.help_flowers_tip3_b)),
        ),
    )
    AcnhDestination.Museum -> HelpContent(
        title = stringResource(R.string.help_museum_title),
        summary = stringResource(R.string.help_museum_summary),
        tips = listOf(
            HelpTip(stringResource(R.string.help_museum_tip1_h), stringResource(R.string.help_museum_tip1_b)),
            HelpTip(stringResource(R.string.help_museum_tip2_h), stringResource(R.string.help_museum_tip2_b)),
            HelpTip(stringResource(R.string.help_museum_tip3_h), stringResource(R.string.help_museum_tip3_b)),
        ),
    )
    AcnhDestination.Islanders -> HelpContent(
        title = stringResource(R.string.help_islanders_title),
        summary = stringResource(R.string.help_islanders_summary),
        tips = listOf(
            HelpTip(stringResource(R.string.help_islanders_tip1_h), stringResource(R.string.help_islanders_tip1_b)),
            HelpTip(stringResource(R.string.help_islanders_tip2_h), stringResource(R.string.help_islanders_tip2_b)),
            HelpTip(stringResource(R.string.help_islanders_tip3_h), stringResource(R.string.help_islanders_tip3_b)),
        ),
    )
    AcnhDestination.Songs -> HelpContent(
        title = stringResource(R.string.help_songs_title),
        summary = stringResource(R.string.help_songs_summary),
        tips = listOf(
            HelpTip(stringResource(R.string.help_songs_tip1_h), stringResource(R.string.help_songs_tip1_b)),
            HelpTip(stringResource(R.string.help_songs_tip2_h), stringResource(R.string.help_songs_tip2_b)),
        ),
    )
    AcnhDestination.Cooking -> HelpContent(
        title = stringResource(R.string.help_cooking_title),
        summary = stringResource(R.string.help_cooking_summary),
        tips = listOf(
            HelpTip(stringResource(R.string.help_cooking_tip1_h), stringResource(R.string.help_cooking_tip1_b)),
            HelpTip(stringResource(R.string.help_cooking_tip2_h), stringResource(R.string.help_cooking_tip2_b)),
        ),
    )
}
