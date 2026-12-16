package com.devil.acnhandbook.feature.islanders

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.devil.acnhandbook.designsystem.AcnhAssetImage
import com.devil.acnhandbook.designsystem.AcnhModalBottomSheet
import com.devil.acnhandbook.designsystem.AcnhSearchField
import com.devil.acnhandbook.designsystem.AcnhTextButton
import com.devil.acnhandbook.designsystem.acnhVerticalScroll
import com.devil.acnhandbook.domain.save.IslandersSave

@Composable
internal fun ResidentManager(
    state: IslandersUiState.Ready,
    onAdd: (String) -> Unit,
    onOpen: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    var adding by rememberSaveable { mutableStateOf(state.residentsOrdered.isEmpty()) }
    var query by rememberSaveable { mutableStateOf("") }
    val residents = state.residentVillagers
    val full = residents.size >= IslandersSave.MAX_RESIDENTS
    val term = query.trim()
    val rows = remember(adding, term, state.allVillagers, residents, state.residentsOrdered) {
        if (adding) {
            state.allVillagers.filter {
                it.id !in residents && (it.name.contains(term, true) || it.nameEn?.contains(term, true) == true)
            }
        } else {
            val byId = state.allVillagers.associateBy { it.id }
            state.residentsOrdered.mapNotNull { byId[it] }
        }
    }
    val title = stringResource(R.string.islanders_resident_list, residents.size)
    val add = stringResource(R.string.islanders_add_resident)
    AcnhModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(top = 8.dp, bottom = 16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = if (adding) add else title,
                    modifier = Modifier.weight(1f),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                )
                AcnhTextButton(onClick = { adding = !adding }) {
                    Text(if (adding) title else add)
                }
            }
            if (adding) {
                AcnhSearchField(
                    query = query,
                    onQueryChange = { query = it },
                    placeholder = stringResource(R.string.islanders_resident_search),
                    modifier = Modifier.fillMaxWidth(),
                )
                Text(
                    text = stringResource(R.string.islanders_resident_add_hint),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            if (rows.isEmpty()) {
                Text(
                    text = stringResource(
                        if (adding) R.string.islanders_villagers_empty_title else R.string.islanders_residents_empty_title,
                    ),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(vertical = 20.dp),
                )
            }
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 460.dp)
                    .acnhVerticalScroll(),
                verticalArrangement = Arrangement.spacedBy(6.dp),
                contentPadding = PaddingValues(bottom = 16.dp),
            ) {
                items(rows, key = { it.id }) { villager ->
                    val onRowAction = {
                        if (adding && !full) {
                            onAdd(villager.id)
                            query = ""
                            if (residents.size + 1 >= IslandersSave.MAX_RESIDENTS) {
                                adding = false
                            }
                        } else {
                            onOpen(villager.id)
                        }
                    }
                    Surface(
                        shape = MaterialTheme.shapes.medium,
                        color = MaterialTheme.colorScheme.surfaceContainerHigh,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(MaterialTheme.shapes.medium)
                            .clickable(role = Role.Button, onClick = onRowAction),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            AcnhAssetImage(villager.icon, null, Modifier.size(40.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = villager.name,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                val meta = listOfNotNull(villager.species, villager.personality).joinToString(" · ")
                                if (meta.isNotBlank()) {
                                    Text(
                                        text = meta,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                            }
                            AcnhTextButton(onClick = onRowAction) {
                                Text(
                                    text = when {
                                        !adding -> stringResource(R.string.islanders_resident_view_detail)
                                        full -> stringResource(R.string.islanders_resident_replace_short)
                                        else -> add
                                    },
                                    maxLines = 1,
                                    softWrap = false,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
