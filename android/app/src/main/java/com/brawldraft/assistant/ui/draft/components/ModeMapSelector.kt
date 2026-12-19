package com.brawldraft.assistant.ui.draft.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.brawldraft.assistant.ui.draft.*
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue

// Selector de mapa por modo (cascada) y campo tipo dropdown.

// ──────────────────────────────────────────────── Selector mapa por modo (cascada)

@Composable
internal fun ModeMapSelector(state: DraftUiState, vm: DraftViewModel) {
    var modeExpanded by remember { mutableStateOf(false) }

    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(
            "Elige por modo de juego",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
            // Dropdown de MODO
            Box(modifier = Modifier.weight(1f)) {
                DropdownAnchor(
                    label = "Modo",
                    value = state.selectedMode,
                    placeholder = "Elegir…",
                    enabled = state.catalog.isNotEmpty(),
                    onClick = { modeExpanded = true },
                )
                DropdownMenu(
                    expanded = modeExpanded,
                    onDismissRequest = { modeExpanded = false },
                    modifier = Modifier.heightIn(max = 360.dp),
                ) {
                    state.catalog.forEach { mm ->
                        DropdownMenuItem(
                            text = { Text("${mm.mode}  ·  ${mm.maps.size}", style = MaterialTheme.typography.bodyMedium) },
                            onClick = {
                                modeExpanded = false
                                vm.setMode(mm.mode)
                            },
                        )
                    }
                }
            }

            // Dropdown de MAPA (depende del modo elegido)
            Box(modifier = Modifier.weight(1f)) {
                DropdownAnchor(
                    label = "Mapa",
                    value = state.selectedMap?.name,
                    placeholder = "Elegir…",
                    enabled = state.mapsForSelectedMode.isNotEmpty(),
                    onClick = { vm.toggleModeMapDropdown(true) },
                )
                DropdownMenu(
                    expanded = state.modeMapDropdownExpanded && state.mapsForSelectedMode.isNotEmpty(),
                    onDismissRequest = { vm.toggleModeMapDropdown(false) },
                    modifier = Modifier.heightIn(max = 360.dp),
                ) {
                    state.mapsForSelectedMode.forEach { map ->
                        DropdownMenuItem(
                            text = { Text(map.name, style = MaterialTheme.typography.bodyMedium) },
                            onClick = { vm.selectMapFromCatalog(map) },
                        )
                    }
                }
            }
        }
    }
}

/** Campo con apariencia de input que abre un menú al tocarlo (etiqueta + valor + chevron). */
@Composable
internal fun DropdownAnchor(
    label: String,
    value: String?,
    placeholder: String,
    enabled: Boolean,
    onClick: () -> Unit,
) {
    Surface(
        onClick = onClick,
        enabled = enabled,
        shape = MaterialTheme.shapes.small,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    label,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    value ?: placeholder,
                    style = MaterialTheme.typography.bodyMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    color = if (value != null) MaterialTheme.colorScheme.onSurface
                            else MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Icon(
                Icons.Default.KeyboardArrowDown,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}
