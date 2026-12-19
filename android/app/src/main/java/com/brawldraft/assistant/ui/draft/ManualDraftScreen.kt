package com.brawldraft.assistant.ui.draft

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.brawldraft.assistant.ui.theme.FireGradient
import com.brawldraft.assistant.ui.draft.components.*
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue

@Composable
fun ManualDraftScreen(
    vm: DraftViewModel = viewModel(),
    modifier: Modifier = Modifier,
) {
    val state by vm.state.collectAsState()

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(
            "BRAWL DRAFT",
            style = MaterialTheme.typography.headlineMedium.copy(brush = FireGradient),
            fontWeight = FontWeight.Black,
        )

        // Selección de mapa: por modo (cascada) o por buscador.
        ModeMapSelector(state = state, vm = vm)
        if (state.catalogLoading && state.catalog.isEmpty()) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                Text(
                    "Cargando modos… (primer uso puede tardar ~30s)",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        MapSearchField(
            query = state.mapQuery,
            suggestions = state.mapSuggestions,
            expanded = state.mapDropdownExpanded,
            selectedMap = state.selectedMap,
            onQueryChange = vm::setMapQuery,
            onSelect = vm::selectMap,
            onDismiss = vm::dismissMapDropdown,
        )

        DraftProgressBar(stage = state.stage, turnIndex = state.turnIndex, pickOrder = state.pickOrder)

        // Estado actual de los tres equipos (siempre visible una vez hay picks/bans).
        TeamsSummary(
            allies = state.allies,
            enemies = state.enemies,
            bans = state.bans,
            onRemoveBan = if (state.stage == DraftStage.BANS) vm::removeBan else null,
        )

        when (state.stage) {
            DraftStage.BANS    -> BansPhase(state, vm)
            DraftStage.PICKING -> PickingPhase(state, vm)
            DraftStage.DONE    -> DonePhase(state, vm)
        }

        state.error?.let { err ->
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(
                    "Error: $err",
                    modifier = Modifier.padding(12.dp),
                    color = MaterialTheme.colorScheme.onErrorContainer,
                )
            }
        }
    }
}
