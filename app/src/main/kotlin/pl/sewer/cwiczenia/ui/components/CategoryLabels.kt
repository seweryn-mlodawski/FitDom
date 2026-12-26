package pl.sewer.cwiczenia.ui.components

import androidx.compose.ui.graphics.Color
import pl.sewer.cwiczenia.ui.theme.AmberTertiary
import pl.sewer.cwiczenia.ui.theme.LimePrimary
import pl.sewer.cwiczenia.ui.theme.TealSecondary

fun categoryLabel(category: String): String = when (category) {
    "CALISTHENICS" -> "Kalistenika"
    "CORE" -> "Brzuch / Core"
    "CARDIO" -> "Cardio"
    "A6W" -> "6 Weidera"
    "STRETCH" -> "Rozciąganie"
    else -> category
}

fun categoryColor(category: String): Color = when (category) {
    "CALISTHENICS" -> LimePrimary
    "CORE" -> AmberTertiary
    "CARDIO" -> Color(0xFFFF7A59)
    "A6W" -> Color(0xFFB388FF)
    "STRETCH" -> TealSecondary
    else -> LimePrimary
}

fun difficultyLabel(difficulty: Int): String = when (difficulty) {
    1 -> "Początkujący"
    2 -> "Średni"
    else -> "Zaawansowany"
}

fun dayOfWeekShort(day: Int): String = when (day) {
    1 -> "Pn"
    2 -> "Wt"
    3 -> "Śr"
    4 -> "Cz"
    5 -> "Pt"
    6 -> "So"
    7 -> "Nd"
    else -> ""
}

fun dayOfWeekFull(day: Int): String = when (day) {
    1 -> "Poniedziałek"
    2 -> "Wtorek"
    3 -> "Środa"
    4 -> "Czwartek"
    5 -> "Piątek"
    6 -> "Sobota"
    7 -> "Niedziela"
    else -> ""
}

fun formatSeconds(seconds: Int): String {
    val m = seconds / 60
    val s = seconds % 60
    return if (m > 0) String.format("%d:%02d", m, s) else "${s} s"
}
