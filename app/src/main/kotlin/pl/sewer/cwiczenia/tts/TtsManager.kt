package pl.sewer.cwiczenia.tts

import android.content.Context
import android.speech.tts.TextToSpeech
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.Locale
import javax.inject.Inject
import javax.inject.Singleton

data class TtsStatus(
    val ready: Boolean = false,
    val polishAvailable: Boolean = false,
    val fallbackMessage: String? = null
)

@Singleton
class TtsManager @Inject constructor(
    @ApplicationContext private val context: Context
) : TextToSpeech.OnInitListener {

    private var tts: TextToSpeech? = null
    private val _status = MutableStateFlow(TtsStatus())
    val status: StateFlow<TtsStatus> = _status.asStateFlow()

    fun ensureInitialized() {
        if (tts == null) {
            tts = TextToSpeech(context, this)
        }
    }

    override fun onInit(statusCode: Int) {
        val engine = tts ?: return
        if (statusCode != TextToSpeech.SUCCESS) {
            _status.value = TtsStatus(
                ready = false,
                polishAvailable = false,
                fallbackMessage = "Syntezator mowy nie jest dostępny na tym urządzeniu."
            )
            return
        }
        val pl = Locale.forLanguageTag("pl-PL")
        val res = engine.setLanguage(pl)
        if (res == TextToSpeech.LANG_MISSING_DATA || res == TextToSpeech.LANG_NOT_SUPPORTED) {
            val fallback = Locale.getDefault()
            engine.setLanguage(fallback)
            _status.value = TtsStatus(
                ready = true,
                polishAvailable = false,
                fallbackMessage = "Brak głosu polskiego (pl-PL) — używam domyślnego języka urządzenia."
            )
        } else {
            engine.setSpeechRate(1.02f)
            _status.value = TtsStatus(
                ready = true,
                polishAvailable = true,
                fallbackMessage = null
            )
        }
    }

    fun speak(text: String, queueFlush: Boolean = true) {
        val engine = tts ?: return
        if (!_status.value.ready || text.isBlank()) return
        val mode = if (queueFlush) TextToSpeech.QUEUE_FLUSH else TextToSpeech.QUEUE_ADD
        engine.speak(text, mode, null, "fitdom_${System.nanoTime()}")
    }

    fun stop() {
        tts?.stop()
    }
}
