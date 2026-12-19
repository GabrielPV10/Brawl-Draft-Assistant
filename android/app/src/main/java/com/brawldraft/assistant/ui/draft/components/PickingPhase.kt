package com.brawldraft.assistant.ui.draft.components

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.FilterChip
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.brawldraft.assistant.data.api.dto.BrawlerDto
import com.brawldraft.assistant.ui.draft.*

// Fase de picks: turnos, recomendaciones y estrategia.

// ──────────────────────────────────────────────── Fase de picks

@Composable
internal fun PickingPhase(state: DraftUiState, vm: DraftViewModel) {
    val turn = state.currentTurn ?: return
    val turnNum = state.turnIndex + 1

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        // Cabecera del turno
        val (titulo, color) = if (turn.team == Team.OURS) {
            "Turno $turnNum/6 · Tu pick" to ALLY_COLOR
        } else {
            "Turno $turnNum/6 · Pick del rival" to ENEMY_COLOR
        }
        Surface(
            shape = MaterialTheme.shapes.medium,
            color = color.copy(alpha = 0.12f),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text(
                titulo,
                modifier = Modifier.padding(12.dp),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = color,
            )
        }

        if (turn.team == Team.ENEMY) {
            Text(
                "¿Qué brawler eligió el rival?",
                style = MaterialTheme.typography.bodyMedium,
            )
            BrawlerSearchBox(
                search = state.search,
                hint = "Busca el pick del rival…",
                onQueryChange = vm::setSearchQuery,
                onSelect = vm::pickCurrentTurn,
                onDismiss = vm::dismissSearchDropdown,
            )
        } else {
            // Turno nuestro: selector de estrategia + recomendaciones + búsqueda manual
            StrategySelector(selected = state.strategy, onSelect = vm::setStrategy)

            if (state.loading) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
                    CircularProgressIndicator()
                }
            }
            if (state.recommendations.isNotEmpty()) {
                Text(
                    "Recomendados · ${state.computedInMs} ms · toca para elegir",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                state.recommendations.forEachIndexed { index, rec ->
                    RecommendationCard(
                        rec = rec,
                        rank = index + 1,
                        onClick = {
                            vm.pickCurrentTurn(BrawlerDto(id = rec.brawlerId, name = rec.brawlerName, slug = ""))
                        },
                    )
                }
            }
            Text(
                "¿Prefieres otro? Búscalo:",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            BrawlerSearchBox(
                search = state.search,
                hint = "Elegir otro brawler…",
                onQueryChange = vm::setSearchQuery,
                onSelect = vm::pickCurrentTurn,
                onDismiss = vm::dismissSearchDropdown,
            )
        }

        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth(),
        ) {
            OutlinedButton(
                onClick = vm::undoLastStep,
                enabled = state.canUndo,
                modifier = Modifier.weight(1f),
            ) { Text("← Atrás") }
            OutlinedButton(onClick = vm::resetDraft, modifier = Modifier.weight(1f)) {
                Text("Reiniciar")
            }
        }
    }
}

@Composable
internal fun StrategySelector(selected: Strategy, onSelect: (Strategy) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(
            "¿Qué priorizar?",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Row(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
        ) {
            Strategy.entries.forEach { strat ->
                FilterChip(
                    selected = selected == strat,
                    onClick = { onSelect(strat) },
                    label = { Text(strat.label, style = MaterialTheme.typography.labelMedium) },
                )
            }
        }
    }
}
