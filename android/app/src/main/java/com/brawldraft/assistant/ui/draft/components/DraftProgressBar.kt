package com.brawldraft.assistant.ui.draft.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.brawldraft.assistant.ui.draft.*

// Barra de progreso del draft (bans + picks).

// ──────────────────────────────────────────────── Barra de progreso del draft

@Composable
internal fun DraftProgressBar(stage: DraftStage, turnIndex: Int, pickOrder: List<PickTurn>) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            // Punto de bans
            StepDot(
                label = "B",
                color = BAN_COLOR,
                active = stage == DraftStage.BANS,
                done = stage != DraftStage.BANS,
            )
            Text("›", color = MaterialTheme.colorScheme.onSurfaceVariant)
            // Puntos de cada pick (el color refleja quién elige en cada turno)
            pickOrder.forEachIndexed { index, turn ->
                val color = if (turn.team == Team.OURS) ALLY_COLOR else ENEMY_COLOR
                StepDot(
                    label = "${index + 1}",
                    color = color,
                    active = stage == DraftStage.PICKING && turnIndex == index,
                    done = stage == DraftStage.DONE || (stage == DraftStage.PICKING && turnIndex > index),
                )
            }
        }
        Text(
            "🟢 tú · 🔴 rival · orden 1-2-2-1",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
internal fun StepDot(label: String, color: Color, active: Boolean, done: Boolean) {
    val bg = when {
        active -> color
        done   -> color.copy(alpha = 0.30f)
        else   -> MaterialTheme.colorScheme.surfaceVariant
    }
    val fg = if (active) Color.White else color
    Box(
        modifier = Modifier.size(26.dp).background(bg, CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        Text(label, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = fg)
    }
}
