package pl.sewer.cwiczenia.widget

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.action.actionStartActivity
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.cornerRadius
import androidx.glance.appwidget.provideContent
import androidx.glance.background
import androidx.glance.layout.Alignment
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import pl.sewer.cwiczenia.MainActivity

/**
 * Widget na ekran główny (Jetpack Glance) pokazujący dzisiejszy status treningu FitDom.
 */
class FitDomWidget : GlanceAppWidget() {

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        provideContent {
            FitDomWidgetContent()
        }
    }
}

@Composable
private fun FitDomWidgetContent() {
    val bgDark = Color(0xFF1A1F1D)
    val limeAccent = Color(0xFF5DC23E)
    val textPrimary = Color(0xFFF4F7F5)
    val textSecondary = Color(0xFFB0BAB5)

    Column(
        modifier = GlanceModifier
            .fillMaxSize()
            .background(ColorProvider(bgDark))
            .cornerRadius(16.dp)
            .padding(14.dp)
            .clickable(actionStartActivity<MainActivity>()),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            modifier = GlanceModifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "FitDom",
                style = TextStyle(
                    color = ColorProvider(limeAccent),
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold
                )
            )
        }
        Spacer(modifier = GlanceModifier.height(4.dp))
        Text(
            text = "Dziś: Trening w domu",
            style = TextStyle(
                color = ColorProvider(textPrimary),
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium
            )
        )
        Spacer(modifier = GlanceModifier.height(2.dp))
        Text(
            text = "Dotknij, aby rozpocząć sesję",
            style = TextStyle(
                color = ColorProvider(textSecondary),
                fontSize = 12.sp
            )
        )
    }
}

class FitDomWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = FitDomWidget()
}
