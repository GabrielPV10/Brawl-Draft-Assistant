package com.brawldraft.assistant.ui.draft.components

import androidx.compose.ui.graphics.Color
import com.brawldraft.assistant.ui.draft.*

// Colores y etiquetas compartidos del draft.

internal val ALLY_COLOR = Color(0xFF4CAF50)
internal val ENEMY_COLOR = Color(0xFFF44336)
internal val BAN_COLOR = Color(0xFF9E9E9E)

internal fun scoreColor(score: Float): Color = when {
    score >= 0.6f -> Color(0xFF4CAF50)
    score >= 0.3f -> Color(0xFFFFC107)
    else          -> Color(0xFFF44336)
}

internal val FACTOR_LABELS = mapOf(
    "winrate_mapa"         to "Winrate mapa",
    "counter_score"        to "Counter",
    "sinergia"             to "Sinergia",
    "pickrate_relativo"    to "Pickrate",
    "ban_risk"             to "Ban risk",
    "counterable"          to "Counterable",
    "personal_proficiency" to "Proficiencia",
)
