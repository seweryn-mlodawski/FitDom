package pl.sewer.cwiczenia.ui.components

import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay

/**
 * Wyświetla 2-klatkową animację ćwiczenia (naprzemiennie klatka A / B co ~1,1 s).
 * Jeśli pliki graficzne res/drawable-nodpi/ex_<id>_a / _b jeszcze nie istnieją,
 * bezpiecznie rysuje minimalistyczną ilustrację-placeholder w kolorze kategorii.
 */
@Composable
fun ExerciseAnimationView(
    frameAName: String,
    frameBName: String,
    category: String,
    exerciseName: String,
    modifier: Modifier = Modifier,
    animate: Boolean = true,
    showBadge: Boolean = true
) {
    val context = LocalContext.current
    val resA = remember(frameAName) {
        context.resources.getIdentifier(frameAName, "drawable", context.packageName)
    }
    val resB = remember(frameBName) {
        context.resources.getIdentifier(frameBName, "drawable", context.packageName)
    }

    var showFrameB by remember { mutableStateOf(false) }

    LaunchedEffect(animate, frameAName, frameBName) {
        if (!animate) {
            showFrameB = false
            return@LaunchedEffect
        }
        while (true) {
            delay(1100)
            showFrameB = !showFrameB
        }
    }

    val accent = categoryColor(category)
    val hasAiImages = resA != 0 && resB != 0
    val bg = if (hasAiImages) Color(0xFFF4F7F5) else accent.copy(alpha = 0.14f)

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(20.dp))
            .background(bg)
    ) {
        if (hasAiImages) {
            Crossfade(
                targetState = showFrameB,
                animationSpec = tween(durationMillis = 380),
                label = "exerciseFrameCrossfade"
            ) { isB ->
                Image(
                    painter = painterResource(id = if (isB) resB else resA),
                    contentDescription = exerciseName,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.fillMaxSize()
                )
            }
        } else {
            Crossfade(
                targetState = showFrameB,
                animationSpec = tween(durationMillis = 380),
                label = "placeholderFrameCrossfade"
            ) { isB ->
                SilhouettePlaceholder(
                    category = category,
                    accent = accent,
                    isSecondFrame = isB,
                    modifier = Modifier.fillMaxSize()
                )
            }
        }

        if (showBadge) {
            Surface(
                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.82f),
                shape = RoundedCornerShape(50),
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(10.dp)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(if (!showFrameB) accent else accent.copy(alpha = 0.3f))
                    )
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(if (showFrameB) accent else accent.copy(alpha = 0.3f))
                    )
                    Text(
                        text = if (showFrameB) "Koniec" else "Start",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }
    }
}

@Composable
private fun SilhouettePlaceholder(
    category: String,
    accent: Color,
    isSecondFrame: Boolean,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier.padding(16.dp)) {
        val w = size.width
        val h = size.height
        val cx = w / 2f
        val stroke = (minOf(w, h) * 0.055f).coerceIn(5f, 16f)
        val headRadius = minOf(w, h) * 0.085f
        val floorY = h * 0.84f

        // Podłoże
        drawLine(
            color = accent.copy(alpha = 0.25f),
            start = Offset(w * 0.14f, floorY),
            end = Offset(w * 0.86f, floorY),
            strokeWidth = stroke * 0.45f,
            cap = StrokeCap.Round
        )

        when (category) {
            "CORE", "A6W" -> {
                // Pozycja leżąca / deska
                val hipY = if (isSecondFrame) h * 0.62f else h * 0.68f
                val head = Offset(w * 0.28f, if (isSecondFrame) h * 0.48f else h * 0.60f)
                val shoulder = Offset(w * 0.36f, if (isSecondFrame) h * 0.56f else h * 0.65f)
                val hip = Offset(w * 0.56f, hipY)
                val knee = Offset(w * 0.69f, if (isSecondFrame) h * 0.46f else h * 0.68f)
                val foot = Offset(w * 0.80f, if (isSecondFrame) h * 0.58f else h * 0.66f)
                drawCircle(accent, headRadius, head)
                drawLine(accent, shoulder, hip, stroke, StrokeCap.Round)
                drawLine(accent, hip, knee, stroke, StrokeCap.Round)
                drawLine(accent, knee, foot, stroke, StrokeCap.Round)
                drawLine(accent, shoulder, Offset(w * 0.48f, if (isSecondFrame) h * 0.46f else h * 0.58f), stroke * 0.8f, StrokeCap.Round)
            }

            "STRETCH" -> {
                // Łagodny łuk rozciągania
                val head = Offset(if (isSecondFrame) w * 0.66f else w * 0.34f, if (isSecondFrame) h * 0.34f else h * 0.44f)
                val shoulder = Offset(if (isSecondFrame) w * 0.58f else w * 0.40f, if (isSecondFrame) h * 0.44f else h * 0.54f)
                val hip = Offset(w * 0.46f, h * 0.68f)
                drawCircle(accent, headRadius, head)
                drawLine(accent, shoulder, hip, stroke, StrokeCap.Round)
                drawLine(accent, hip, Offset(w * 0.26f, floorY), stroke, StrokeCap.Round)
                drawLine(accent, hip, Offset(w * 0.66f, floorY), stroke, StrokeCap.Round)
                drawLine(accent, shoulder, Offset(if (isSecondFrame) w * 0.72f else w * 0.28f, h * 0.24f), stroke * 0.8f, StrokeCap.Round)
            }

            "CARDIO" -> {
                // Dynamiczna sylwetka pajacyka / biegu
                val jumpOffset = if (isSecondFrame) -h * 0.08f else 0f
                val head = Offset(cx, h * 0.24f + jumpOffset)
                val shoulder = Offset(cx, h * 0.36f + jumpOffset)
                val hip = Offset(cx, h * 0.58f + jumpOffset)
                drawCircle(accent, headRadius, head)
                drawLine(accent, shoulder, hip, stroke, StrokeCap.Round)
                val armY = if (isSecondFrame) h * 0.18f else h * 0.50f
                val armDx = if (isSecondFrame) w * 0.16f else w * 0.18f
                drawLine(accent, shoulder, Offset(cx - armDx, armY + jumpOffset), stroke * 0.85f, StrokeCap.Round)
                drawLine(accent, shoulder, Offset(cx + armDx, armY + jumpOffset), stroke * 0.85f, StrokeCap.Round)
                val legDx = if (isSecondFrame) w * 0.17f else w * 0.07f
                drawLine(accent, hip, Offset(cx - legDx, floorY + jumpOffset), stroke, StrokeCap.Round)
                drawLine(accent, hip, Offset(cx + legDx, floorY + jumpOffset), stroke, StrokeCap.Round)
            }

            else -> {
                // Kalistenika — przysiad / pompka pionowa
                val drop = if (isSecondFrame) h * 0.12f else 0f
                val head = Offset(cx, h * 0.22f + drop)
                val shoulder = Offset(cx, h * 0.35f + drop)
                val hip = Offset(if (isSecondFrame) cx - w * 0.06f else cx, h * 0.56f + drop)
                val kneeL = Offset(cx - w * (if (isSecondFrame) 0.13f else 0.09f), h * 0.69f + drop * 0.4f)
                val kneeR = Offset(cx + w * (if (isSecondFrame) 0.13f else 0.09f), h * 0.69f + drop * 0.4f)
                drawCircle(accent, headRadius, head)
                drawLine(accent, shoulder, hip, stroke, StrokeCap.Round)
                drawLine(accent, hip, kneeL, stroke, StrokeCap.Round)
                drawLine(accent, kneeL, Offset(cx - w * 0.10f, floorY), stroke, StrokeCap.Round)
                drawLine(accent, hip, kneeR, stroke, StrokeCap.Round)
                drawLine(accent, kneeR, Offset(cx + w * 0.10f, floorY), stroke, StrokeCap.Round)
                val handY = if (isSecondFrame) h * 0.40f + drop else h * 0.52f
                drawLine(accent, shoulder, Offset(cx + w * 0.18f, handY), stroke * 0.85f, StrokeCap.Round)
                drawLine(accent, shoulder, Offset(cx - w * 0.18f, handY), stroke * 0.85f, StrokeCap.Round)
            }
        }
    }
}
