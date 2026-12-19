package com.brawldraft.assistant.ui.draft.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.brawldraft.assistant.ui.theme.GamerButton
import com.brawldraft.assistant.ui.draft.*

// Fase de bans y selector de moneda.

// ──────────────────────────────────────────────── Fase de bans

@Composable
internal fun BansPhase(state: DraftUiState, vm: DraftViewModel) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            "Fase de bans · ${state.bans.size}/$MAX_BANS",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
        )
        Text(
            "Agrega los 6 brawlers baneados (3 tuyos + 3 del rival). Puedes empezar con menos.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        if (state.bans.size < MAX_BANS) {
            BrawlerSearchBox(
                search = state.search,
                hint = "Busca un brawler para banear…",
                onQueryChange = vm::setSearchQuery,
                onSelect = vm::addBan,
                onDismiss = vm::dismissSearchDropdown,
            )
        }

        // Selector de moneda: ¿somos primer pick (azul) o último pick (roja)?
        Spacer(Modifier.height(2.dp))
        Text("¿Qué moneda te tocó?", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
            CoinOption(
                emoji = "🔵",
                title = "Azul",
                subtitle = "Primer pick",
                color = Color(0xFF2196F3),
                selected = state.weAreFirstPick,
                onClick = { vm.setSide(true) },
                modifier = Modifier.weight(1f),
            )
            CoinOption(
                emoji = "🔴",
                title = "Roja",
                subtitle = "Último pick",
                color = ENEMY_COLOR,
                selected = !state.weAreFirstPick,
                onClick = { vm.setSide(false) },
                modifier = Modifier.weight(1f),
            )
        }

        GamerButton(
            text = "EMPEZAR PICKS →",
            onClick = vm::startPicks,
            enabled = state.selectedMap != null,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

@Composable
internal fun CoinOption(
    emoji: String,
    title: String,
    subtitle: String,
    color: Color,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val border = if (selected) color else MaterialTheme.colorScheme.outline
    Surface(
        onClick = onClick,
        shape = MaterialTheme.shapes.medium,
        color = if (selected) color.copy(alpha = 0.16f) else MaterialTheme.colorScheme.surface,
        border = androidx.compose.foundation.BorderStroke(if (selected) 2.dp else 1.dp, border),
        modifier = modifier,
    ) {
        Column(
            modifier = Modifier.padding(12.dp).fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(emoji, style = MaterialTheme.typography.headlineSmall)
            Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold,
                color = if (selected) color else MaterialTheme.colorScheme.onSurface)
            Text(subtitle, style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
