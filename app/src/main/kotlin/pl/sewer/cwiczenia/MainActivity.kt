package pl.sewer.cwiczenia

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import dagger.hilt.android.AndroidEntryPoint
import pl.sewer.cwiczenia.ui.FitDomRoot
import pl.sewer.cwiczenia.ui.theme.FitDomTheme

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            FitDomTheme(darkTheme = true, dynamicColor = false) {
                FitDomRoot()
            }
        }
    }
}
