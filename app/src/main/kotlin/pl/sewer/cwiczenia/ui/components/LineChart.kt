package pl.sewer.cwiczenia.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import java.util.Locale

data class ChartPoint(
    val label: String,
    val value: Float
)

@Composable
fun MetricLineChart(
    points: List<ChartPoint>,
    lineColor: Color,
    unit: String,
    modifier: Modifier = Modifier,
    targetValue: Float? = null,
    targetColor: Color = MaterialTheme.colorScheme.tertiary
) {
    if (points.isEmpty()) {
        Text(
            text = "Brak pomiarów do wyświetlenia wykresu.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = modifier.padding(vertical = 24.dp)
        )
        return
    }

    val values = points.map { it.value } + listOfNotNull(targetValue)
    val rawMin = values.minOrNull() ?: 0f
    val rawMax = values.maxOrNull() ?: 1f
    val padding = ((rawMax - rawMin).coerceAtLeast(1f)) * 0.2f
    val minY = rawMin - padding
    val maxY = rawMax + padding
    val rangeY = (maxY - minY).coerceAtLeast(0.5f)
    val gridColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)

    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = String.format(Locale.forLanguageTag("pl"), "max %.1f %s", rawMax, unit),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            if (targetValue != null) {
                Text(
                    text = String.format(Locale.forLanguageTag("pl"), "cel %.1f %s", targetValue, unit),
                    style = MaterialTheme.typography.labelMedium,
                    color = targetColor
                )
            }
        }

        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(170.dp)
                .padding(vertical = 10.dp)
        ) {
            val w = size.width
            val h = size.height
            val padH = 12f

            // Linie siatki
            for (i in 0..3) {
                val y = h * (i / 3f)
                drawLine(
                    color = gridColor,
                    start = Offset(0f, y),
                    end = Offset(w, y),
                    strokeWidth = 1.5f
                )
            }

            // Linia celu
            if (targetValue != null) {
                val ty = h - ((targetValue - minY) / rangeY) * h
                drawLine(
                    color = targetColor,
                    start = Offset(0f, ty),
                    end = Offset(w, ty),
                    strokeWidth = 3f,
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 10f))
                )
            }

            val coords = points.mapIndexed { idx, pt ->
                val x = if (points.size == 1) w / 2f else padH + (w - 2 * padH) * (idx.toFloat() / (points.size - 1))
                val y = h - ((pt.value - minY) / rangeY) * h
                Offset(x, y)
            }

            if (coords.size >= 2) {
                val linePath = Path().apply {
                    moveTo(coords.first().x, coords.first().y)
                    for (i in 1 until coords.size) {
                        lineTo(coords[i].x, coords[i].y)
                    }
                }
                drawPath(
                    path = linePath,
                    color = lineColor,
                    style = Stroke(width = 6f, cap = StrokeCap.Round, join = StrokeJoin.Round)
                )
            }

            coords.forEach { pt ->
                drawCircle(color = lineColor, radius = 9f, center = pt)
                drawCircle(color = Color(0xFF0E1311), radius = 4f, center = pt)
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = points.first().label,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = String.format(Locale.forLanguageTag("pl"), "min %.1f %s", rawMin, unit),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            if (points.size > 1) {
                Text(
                    text = points.last().label,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
