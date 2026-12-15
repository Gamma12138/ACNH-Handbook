package com.devil.acnhandbook.feature.islanders

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.devil.acnhandbook.designsystem.AcnhAssetImage
import com.devil.acnhandbook.designsystem.AcnhModalBottomSheet
import com.devil.acnhandbook.designsystem.AcnhSearchField
import com.devil.acnhandbook.designsystem.AcnhTextButton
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
    val rows = if (adding) {
        state.allVillagers.filter {
            it.id !in residents && (it.name.contains(term, true) || it.nameEn?.contains(term, true) == true)
        }
    } else {
        state.residentsOrdered.mapNotNull { id -> state.allVillagers.find { it.id == id } }
    }
    val title = stringResource(R.string.islanders_resident_list, residents.size)
    val add = stringResource(R.string.islanders_add_resident)
    AcnhModalBottomSheet(onDismissRequest = onDismiss) {
        Column(Modifier.padding(horizontal = 20.dp, vertical = 8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(if (adding) add else title, Modifier.weight(1f), style = MaterialTheme.typography.titleMedium)
                AcnhTextButton(onClick = { adding = !adding }) { Text(if (adding) title else add) }
            }
            if (adding) {
                AcnhSearchField(
                    query = query,
                    onQueryChange = { query = it },
                    placeholder = stringResource(R.string.islanders_resident_search),
                    modifier = Modifier.fillMaxWidth(),
                )
                Text(stringResource(R.string.islanders_resident_add_hint), style = MaterialTheme.typography.bodySmall)
            }
            if (rows.isEmpty()) {
                Text(stringResource(if (adding) R.string.islanders_villagers_empty_title else R.string.islanders_residents_empty_title))
            }
            LazyColumn(Modifier.heightIn(max = 480.dp)) {
                items(rows, key = { it.id }) { villager ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        AcnhAssetImage(villager.icon, null, Modifier.size(44.dp))
                        Text(villager.name, Modifier.weight(1f))
                        AcnhTextButton(onClick = {
                            if (adding && !full) {
                                onAdd(villager.id)
                                query = ""
                                adding = false
                            } else {
                                onOpen(villager.id)
                            }
                        }) {
                            Text(if (adding && !full) add else stringResource(R.string.islanders_residents_manage_cta))
                        }
                    }
                }
            }
        }
    }
}
