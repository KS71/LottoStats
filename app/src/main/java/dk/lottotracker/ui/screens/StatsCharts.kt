package dk.lottotracker.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import dk.lottotracker.R
import dk.lottotracker.ui.theme.WinGreen

/** Én søjle i søjlediagrammet og én række i måneds-/årstabellen. */
data class ChartBucket(
    val label: String,
    val shortLabel: String,
    val bought: Double,
    val won: Double
) {
    /** null når der intet er købt — så kan der ikke regnes en procent. */
    val percent: Double? get() = if (bought > 0) won / bought * 100.0 else null

    /** Udgiften kan ikke blive negativ; en gevinst uden køb er 0 kr brugt, ikke minus. */
    val expense: Double get() = (bought - won).coerceAtLeast(0.0)
}

/** Købt og vundet side om side for hver måned eller hvert år. */
@Composable
fun BucketBarCard(title: String, buckets: List<ChartBucket>) {
    val boughtColor = MaterialTheme.colorScheme.onSurfaceVariant
    val wonColor = WinGreen

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)

            val maxValue = buckets.maxOfOrNull { maxOf(it.bought, it.won) } ?: 0.0
            if (buckets.isEmpty() || maxValue <= 0.0) {
                Text(
                    stringResource(R.string.chart_no_data),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                return@Column
            }

            Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                LegendDot(stringResource(R.string.stat_bought), boughtColor)
                LegendDot(stringResource(R.string.stat_won), wonColor)
            }

            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(140.dp)
            ) {
                val slot = size.width / buckets.size
                // To søjler pr. periode med lidt luft omkring.
                val barWidth = (slot * 0.30f).coerceAtMost(18f)
                val gap = slot * 0.08f

                buckets.forEachIndexed { i, b ->
                    val centre = slot * i + slot / 2f
                    val boughtHeight = (b.bought / maxValue * size.height).toFloat()
                    val wonHeight = (b.won / maxValue * size.height).toFloat()

                    if (boughtHeight > 0f) {
                        drawRect(
                            color = boughtColor,
                            topLeft = Offset(centre - barWidth - gap / 2f, size.height - boughtHeight),
                            size = Size(barWidth, boughtHeight)
                        )
                    }
                    if (wonHeight > 0f) {
                        drawRect(
                            color = wonColor,
                            topLeft = Offset(centre + gap / 2f, size.height - wonHeight),
                            size = Size(barWidth, wonHeight)
                        )
                    }
                }
            }

            // Etiketterne ligger uden for tegnefladen, så de deler bredde med søjlerne.
            Row(modifier = Modifier.fillMaxWidth()) {
                buckets.forEach { b ->
                    Text(
                        b.shortLabel,
                        modifier = Modifier.weight(1f),
                        textAlign = TextAlign.Center,
                        maxLines = 1,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
private fun LegendDot(label: String, color: Color) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            Modifier
                .size(10.dp)
                .clip(RoundedCornerShape(3.dp))
                .background(color)
        )
        Text(
            "  $label",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
