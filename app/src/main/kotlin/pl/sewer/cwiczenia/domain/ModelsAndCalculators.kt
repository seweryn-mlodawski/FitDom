package pl.sewer.cwiczenia.domain

import kotlin.math.ceil
import kotlin.math.max
import kotlin.math.roundToInt

enum class ReadinessLevel(val code: Int, val label: String, val volumeScale: Float) {
    TIRED(1, "Zmęczony — lżejsza sesja (70%)", 0.70f),
    OK(2, "Normalnie (100%)", 1.0f),
    GREAT(3, "Pełna energia (100%)", 1.0f);

    companion object {
        fun fromCode(code: Int): ReadinessLevel = entries.find { it.code == code } ?: OK
    }
}

enum class RpeRating(val code: Int, val label: String, val subtitle: String) {
    EASY(1, "Za łatwo", "+2 powt. / +5 s następnym razem"),
    OK(2, "W sam raz", "+1 powt. / +3 s co 2 sesje"),
    HARD(3, "Za ciężko", "Bez zmian lub -10% dla komfortu");

    companion object {
        fun fromCode(code: Int): RpeRating = entries.find { it.code == code } ?: OK
    }
}

data class ProgressionResult(
    val nextTargetReps: Int,
    val nextTargetDurationSec: Int,
    val nextOkStreak: Int,
    val note: String
)

object ProgressionEngine {
    /**
     * Oblicza kolejny cel na podstawie oceny RPE oraz dotychczasowego streak'u sesji "W sam raz".
     */
    fun nextTarget(
        metricType: String,
        currentReps: Int,
        currentDurationSec: Int,
        previousOkStreak: Int,
        rpe: RpeRating
    ): ProgressionResult {
        val isTime = metricType == "TIME"
        return when (rpe) {
            RpeRating.EASY -> {
                if (isTime) {
                    val next = (currentDurationSec + 5).coerceAtMost(300)
                    ProgressionResult(0, next, 0, "+5 s do następnego treningu")
                } else {
                    val next = (currentReps + 2).coerceAtMost(100)
                    ProgressionResult(next, 0, 0, "+2 powtórzenia do następnego treningu")
                }
            }

            RpeRating.OK -> {
                val streak = previousOkStreak + 1
                if (streak >= 2) {
                    if (isTime) {
                        val next = (currentDurationSec + 3).coerceAtMost(300)
                        ProgressionResult(0, next, 0, "Stały progres: +3 s")
                    } else {
                        val next = (currentReps + 1).coerceAtMost(100)
                        ProgressionResult(next, 0, 0, "Stały progres: +1 powtórzenie")
                    }
                } else {
                    ProgressionResult(
                        currentReps,
                        currentDurationSec,
                        streak,
                        "Utrzymaj cel jeszcze raz — kolejna sesja +progres"
                    )
                }
            }

            RpeRating.HARD -> {
                if (isTime) {
                    val reduced = max(10, (currentDurationSec * 0.9f).roundToInt())
                    ProgressionResult(0, reduced, 0, "Lżej dla regeneracji: ${reduced} s")
                } else {
                    val reduced = max(3, (currentReps * 0.9f).roundToInt())
                    ProgressionResult(reduced, 0, 0, "Lżej dla techniki: $reduced powt.")
                }
            }
        }
    }

    /**
     * Skaluje cel ćwiczenia na bazie ankiety samopoczucia przed treningiem.
     */
    fun applyReadiness(baseValue: Int, readiness: ReadinessLevel, minFloor: Int): Int {
        if (baseValue <= 0) return 0
        if (readiness.volumeScale >= 0.99f) return baseValue
        return max(minFloor, (baseValue * readiness.volumeScale).roundToInt())
    }
}

object CalorieEstimator {
    /**
     * Szacuje spalone kalorie metodą MET: MET * waga (kg) * czas (godz).
     */
    fun estimateKcal(met: Double, weightKg: Float, durationSeconds: Int): Int {
        if (met <= 0.0 || weightKg <= 0f || durationSeconds <= 0) return 0
        val hours = durationSeconds / 3600.0
        return (met * weightKg * hours).roundToInt().coerceAtLeast(1)
    }
}

data class WeightPoint(
    val dayOffset: Double,
    val weightKg: Double
)

data class GoalForecastResult(
    val weeklyChangeKg: Double,
    val estimatedDaysToGoal: Int?,
    val message: String
)

object GoalForecast {
    /**
     * Wylicza trend wagi metodą regresji liniowej i estymuje liczbę dni do osiągnięcia celu.
     */
    fun forecast(points: List<WeightPoint>, targetWeightKg: Float): GoalForecastResult {
        if (points.size < 2) {
            return GoalForecastResult(
                weeklyChangeKg = 0.0,
                estimatedDaysToGoal = null,
                message = "Dodaj co najmniej 2 pomiary wagi z różnych dni, aby wyznaczyć prognozę."
            )
        }
        val sorted = points.sortedBy { it.dayOffset }
        val span = sorted.last().dayOffset - sorted.first().dayOffset
        if (span < 0.5) {
            return GoalForecastResult(
                weeklyChangeKg = 0.0,
                estimatedDaysToGoal = null,
                message = "Zbierz pomiary z kilku dni — wtedy prognoza będzie wiarygodna."
            )
        }

        val n = sorted.size.toDouble()
        val meanX = sorted.sumOf { it.dayOffset } / n
        val meanY = sorted.sumOf { it.weightKg } / n
        val num = sorted.sumOf { (it.dayOffset - meanX) * (it.weightKg - meanY) }
        val den = sorted.sumOf { (it.dayOffset - meanX) * (it.dayOffset - meanX) }
        if (den == 0.0) {
            return GoalForecastResult(0.0, null, "Zbyt mały odstęp między pomiarami.")
        }

        val slopePerDay = num / den
        val weeklyChange = slopePerDay * 7.0
        val currentWeight = sorted.last().weightKg
        val diffToTarget = currentWeight - targetWeightKg

        if (diffToTarget <= 0.1 && targetWeightKg <= sorted.first().weightKg) {
            return GoalForecastResult(weeklyChange, 0, "Cel wagowy osiągnięty! Świetna robota.")
        }

        if (diffToTarget > 0 && slopePerDay >= -0.005) {
            return GoalForecastResult(
                weeklyChangeKg = weeklyChange,
                estimatedDaysToGoal = null,
                message = "Waga stoi lub lekko rośnie — kluczem do redukcji oponki jest umiarkowany deficyt kaloryczny."
            )
        }

        if (diffToTarget < 0 && slopePerDay <= 0.005) {
            return GoalForecastResult(
                weeklyChangeKg = weeklyChange,
                estimatedDaysToGoal = null,
                message = "Obecny trend nie zbliża Cię do wagi docelowej."
            )
        }

        val daysRemaining = ceil(kotlin.math.abs(diffToTarget / slopePerDay)).toInt().coerceAtMost(730)
        val weeksRemaining = (daysRemaining / 7.0).roundToInt().coerceAtLeast(1)
        val rateText = String.format(java.util.Locale.forLanguageTag("pl"), "%.2f", weeklyChange)
        val paceAssessment = when {
            diffToTarget > 0 && weeklyChange < -0.8 -> "Uwaga: tempo jest dość szybkie — dla zdrowia i utrzymania mięśni celuj w 0,3–0,5 kg/tydz."
            diffToTarget > 0 && weeklyChange in -0.65..-0.2 -> "Zdrowe, bezpieczne tempo redukcji."
            diffToTarget > 0 -> "Łagodne, bezpieczne tempo."
            else -> ""
        }
        return GoalForecastResult(
            weeklyChangeKg = weeklyChange,
            estimatedDaysToGoal = daysRemaining,
            message = "Tempo: $rateText kg/tydz. • Szacowany czas do celu: ok. $weeksRemaining tyg.${if (paceAssessment.isNotEmpty()) "\n$paceAssessment" else ""}"
        )
    }

    fun bmi(weightKg: Float, heightCm: Int): Float {
        if (heightCm <= 0) return 0f
        val h = heightCm / 100f
        return weightKg / (h * h)
    }

    fun bmiLabel(bmi: Float): String = when {
        bmi <= 0f -> "—"
        bmi < 18.5f -> "Niedowaga"
        bmi < 25f -> "Prawidłowa"
        bmi < 30f -> "Nadwaga"
        else -> "Otyłość"
    }
}

object StreakCalculator {
    /**
     * Liczy aktualną serię dni treningowych z rzędu (akceptuje start od dziś lub wczoraj).
     */
    fun currentStreak(completedEpochsDays: Set<Long>, todayEpochDay: Long): Int {
        if (completedEpochsDays.isEmpty()) return 0
        var cursor = when {
            completedEpochsDays.contains(todayEpochDay) -> todayEpochDay
            completedEpochsDays.contains(todayEpochDay - 1) -> todayEpochDay - 1
            else -> return 0
        }
        var streak = 0
        while (completedEpochsDays.contains(cursor)) {
            streak++
            cursor--
        }
        return streak
    }
}
