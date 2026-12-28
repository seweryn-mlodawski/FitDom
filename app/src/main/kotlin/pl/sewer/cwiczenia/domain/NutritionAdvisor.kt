package pl.sewer.cwiczenia.domain

import kotlin.math.roundToInt

data class NutritionGuidance(
    val suggestedDailyDeficitKcal: Int,
    val proteinMinGrams: Int,
    val proteinMaxGrams: Int,
    val waterLiters: Float,
    val tips: List<String>
)

/**
 * Praktyczne wskazówki żywieniowe wspierające redukcję tkanki tłuszczowej i regenerację.
 */
object NutritionAdvisor {

    fun calculateGuidance(weightKg: Float, targetWeightKg: Float): NutritionGuidance {
        val isCutting = targetWeightKg < weightKg - 0.5f
        val deficit = if (isCutting) 400 else 0
        val proteinMin = (weightKg * 1.4f).roundToInt().coerceAtLeast(60)
        val proteinMax = (weightKg * 1.8f).roundToInt().coerceAtLeast(proteinMin + 20)
        val waterLiters = ((weightKg * 35f) / 1000f).coerceIn(1.8f, 4.0f)

        val tips = buildList {
            if (isCutting) {
                add("Utrzymuj umiarkowany deficyt ok. 300–500 kcal dziennie — bez głodówek.")
            } else {
                add("Jedz na poziomie zera kalorycznego, stawiając na jakość produktów.")
            }
            add("Celuj w $proteinMin–$proteinMax g białka dziennie (jaja, drób, ryby, twaróg, strączki).")
            add("Pij ok. ${String.format("%.1f", waterLiters)} l wody dziennie — szczególnie przed treningiem i po nim.")
            add("Zadbaj o 7–8 godzin snu; brak snu utrudnia regenerację i zwiększa apetyt.")
        }

        return NutritionGuidance(
            suggestedDailyDeficitKcal = deficit,
            proteinMinGrams = proteinMin,
            proteinMaxGrams = proteinMax,
            waterLiters = waterLiters,
            tips = tips
        )
    }
}
