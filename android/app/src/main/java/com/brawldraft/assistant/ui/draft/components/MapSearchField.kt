package com.brawldraft.assistant.ui.draft.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import com.brawldraft.assistant.data.api.dto.MapDto
import com.brawldraft.assistant.ui.draft.*

// Buscador de mapa.

// ──────────────────────────────────────────────── Buscador de mapa

@Composable
internal fun MapSearchField(
    query: String,
    suggestions: List<MapDto>,
    expanded: Boolean,
    selectedMap: MapDto?,
    onQueryChange: (String) -> Unit,
    onSelect: (MapDto) -> Unit,
    onDismiss: () -> Unit,
) {
    Box(modifier = Modifier.fillMaxWidth()) {
        OutlinedTextField(
            value = query,
            onValueChange = onQueryChange,
            label = { Text("Mapa") },
            placeholder = { Text("Ej: Hard Rock Mine…") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
            supportingText = selectedMap?.let {
                { Text("ID ${it.id} · ${it.game_mode}", style = MaterialTheme.typography.labelSmall) }
            },
            isError = selectedMap == null && query.isNotEmpty(),
        )
        DropdownMenu(
            expanded = expanded && suggestions.isNotEmpty(),
            onDismissRequest = onDismiss,
            modifier = Modifier.fillMaxWidth(),
        ) {
            suggestions.forEachIndexed { index, map ->
                DropdownMenuItem(
                    text = {
                        Column {
                            Text(map.name, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
                            Text(
                                "${map.game_mode} · ID ${map.id}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    },
                    onClick = { onSelect(map) },
                )
                if (index < suggestions.lastIndex) HorizontalDivider()
            }
        }
    }
}
