package com.devil.acnhandbook.designsystem

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector

/** Empty state used by top level destinations until their feature milestones land. */
@Composable
fun PlaceholderScreen(
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier,
    icon: ImageVector = AcnhIcons.Info,
    badgeText: String? = "即将上线",
    highlights: List<String> = emptyList(),
) {
    AcnhEmptyState(
        title = title,
        subtitle = subtitle,
        modifier = modifier,
        icon = icon,
        badgeText = badgeText,
        highlights = highlights,
    )
}
