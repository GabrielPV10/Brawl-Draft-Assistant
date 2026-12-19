package com.brawldraft.assistant.ui.draft.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.brawldraft.assistant.data.api.dto.DraftRecommendationDto
import com.brawldraft.assistant.ui.draft.*
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue

// Tarjeta de recomendación con barras de factores.

// ──────────────────────────────────────────────── Tarjeta de recomendación

@Composable
internal fun RecommendationCard(rec: DraftRecommendationDto, rank: Int, onClick: () -> Unit) {
    val maxScore = 1.5f
    val normalizedScore = (rec.score.toFloat() / maxScore).coerceIn(0f, 1f)
    val color = scoreColor(normalizedScore)

    Card(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        shape = MaterialTheme.shapes.small,
                        color = color.copy(alpha = 0.15f),
                        modifier = Modifier.size(28.dp),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                "#$rank",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = color,
                            )
                        }
                    }
                    Spacer(Modifier.width(10.dp))
                    Text(rec.brawlerName, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                }
                Text(
                    "%.2f".format(rec.score),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = color,
                )
            }

            Spacer(Modifier.height(8.dp))
            AnimatedBar(progress = normalizedScore, color = color)

            rec.explanation?.let {
                Spacer(Modifier.height(6.dp))
                Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }

            if (rec.breakdown.isNotEmpty()) {
                Spacer(Modifier.height(8.dp))
                rec.breakdown.entries
                    .filter { (_, v) -> v != 0.0 }
                    .sortedByDescending { (_, v) -> kotlin.math.abs(v) }
                    .take(4)
                    .forEach { (key, value) ->
                        FactorRow(label = FACTOR_LABELS[key] ?: key, value = value.toFloat())
                    }
            }
        }
    }
}

@Composable
internal fun AnimatedBar(progress: Float, color: Color) {
    var target by remember { mutableFloatStateOf(0f) }
    val animated by animateFloatAsState(targetValue = target, animationSpec = tween(600), label = "score_bar")
    LaunchedEffect(progress) { target = progress }
    LinearProgressIndicator(
        progress = { animated },
        modifier = Modifier.fillMaxWidth().height(6.dp),
        color = color,
        trackColor = color.copy(alpha = 0.15f),
        strokeCap = StrokeCap.Round,
    )
}

@Composable
internal fun FactorRow(label: String, value: Float) {
    val barColor = when {
        value > 0.01f  -> Color(0xFF4CAF50)
        value < -0.01f -> Color(0xFFF44336)
        else           -> MaterialTheme.colorScheme.outlineVariant
    }
    val absNorm = (kotlin.math.abs(value) / 0.6f).coerceIn(0f, 1f)
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            label,
            style = MaterialTheme.typography.labelSmall,
            modifier = Modifier.width(100.dp),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.width(8.dp))
        LinearProgressIndicator(
            progress = { absNorm },
            modifier = Modifier.weight(1f).height(4.dp),
            color = barColor,
            trackColor = barColor.copy(alpha = 0.12f),
            strokeCap = StrokeCap.Round,
        )
        Spacer(Modifier.width(8.dp))
        Text(
            "%+.2f".format(value),
            style = MaterialTheme.typography.labelSmall,
            color = barColor,
            modifier = Modifier.width(40.dp),
        )
    }
}
