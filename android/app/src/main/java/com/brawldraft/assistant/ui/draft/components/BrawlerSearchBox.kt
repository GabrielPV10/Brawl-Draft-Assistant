package com.brawldraft.assistant.ui.draft.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.brawldraft.assistant.data.api.dto.BrawlerDto
import com.brawldraft.assistant.ui.draft.*

// Buscador de brawlers reutilizable.

// ──────────────────────────────────────────────── Buscador de brawlers reutilizable

@Composable
internal fun BrawlerSearchBox(
    search: SearchState,
    hint: String,
    onQueryChange: (String) -> Unit,
    onSelect: (BrawlerDto) -> Unit,
    onDismiss: () -> Unit,
) {
    Box(modifier = Modifier.fillMaxWidth()) {
        OutlinedTextField(
            value = search.query,
            onValueChange = onQueryChange,
            placeholder = { Text(hint, style = MaterialTheme.typography.bodySmall) },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
            textStyle = MaterialTheme.typography.bodyMedium,
        )
        DropdownMenu(
            expanded = search.expanded && search.suggestions.isNotEmpty(),
            onDismissRequest = onDismiss,
            modifier = Modifier.fillMaxWidth(),
        ) {
            search.suggestions.forEachIndexed { index, brawler ->
                DropdownMenuItem(
                    text = { Text(brawler.name, style = MaterialTheme.typography.bodyMedium) },
                    onClick = { onSelect(brawler) },
                )
                if (index < search.suggestions.lastIndex) HorizontalDivider()
            }
        }
    }
}
