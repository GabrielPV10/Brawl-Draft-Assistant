package com.brawldraft.assistant.ui.draft.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.InputChip
import androidx.compose.material3.InputChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.brawldraft.assistant.data.api.dto.BrawlerDto
import com.brawldraft.assistant.ui.draft.*

// Resumen de equipos: tus picks, rival y baneados.

// ──────────────────────────────────────────────── Resumen de equipos

@Composable
internal fun TeamsSummary(
    allies: List<BrawlerDto>,
    enemies: List<BrawlerDto>,
    bans: List<BrawlerDto>,
    onRemoveBan: ((BrawlerDto) -> Unit)?,
) {
    if (allies.isEmpty() && enemies.isEmpty() && bans.isEmpty()) return
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        if (allies.isNotEmpty()) ChipLine("Tu equipo", allies, ALLY_COLOR, null)
        if (enemies.isNotEmpty()) ChipLine("Rival", enemies, ENEMY_COLOR, null)
        if (bans.isNotEmpty()) ChipLine("Baneados (${bans.size}/$MAX_BANS)", bans, BAN_COLOR, onRemoveBan)
    }
}

@Composable
internal fun ChipLine(
    label: String,
    brawlers: List<BrawlerDto>,
    color: Color,
    onRemove: ((BrawlerDto) -> Unit)?,
) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(label, style = MaterialTheme.typography.labelMedium, color = color, fontWeight = FontWeight.Bold)
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            brawlers.chunked(3).forEach { rowChips ->
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    rowChips.forEach { brawler ->
                        BrawlerChip(brawler, color, onRemove)
                    }
                }
            }
        }
    }
}

@Composable
internal fun BrawlerChip(brawler: BrawlerDto, color: Color, onRemove: ((BrawlerDto) -> Unit)?) {
    InputChip(
        selected = true,
        onClick = { onRemove?.invoke(brawler) },
        enabled = onRemove != null,
        label = { Text(brawler.name, style = MaterialTheme.typography.labelMedium) },
        trailingIcon = onRemove?.let {
            { Icon(Icons.Default.Close, contentDescription = "Quitar", modifier = Modifier.size(14.dp)) }
        },
        colors = InputChipDefaults.inputChipColors(
            selectedContainerColor = color.copy(alpha = 0.18f),
            selectedLabelColor = color,
            selectedTrailingIconColor = color,
            disabledSelectedContainerColor = color.copy(alpha = 0.18f),
        ),
    )
}
