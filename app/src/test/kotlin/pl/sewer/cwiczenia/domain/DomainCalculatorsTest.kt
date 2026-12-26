package pl.sewer.cwiczenia.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class DomainCalculatorsTest {

    @Test
    fun progression_easy_addsRepsOrSeconds() {
        val repsRes = ProgressionEngine.nextTarget("REPS", 10, 0, 0, RpeRating.EASY)
        assertEquals(12, repsRes.nextTargetReps)
        assertEquals(0, repsRes.nextOkStreak)

        val timeRes = ProgressionEngine.nextTarget("TIME", 0, 30, 0, RpeRating.EASY)
        assertEquals(35, timeRes.nextTargetDurationSec)
    }

    @Test
    fun progression_ok_increasesEverySecondSession() {
        val first = ProgressionEngine.nextTarget("REPS", 10, 0, 0, RpeRating.OK)
        assertEquals(10, first.nextTargetReps)
        assertEquals(1, first.nextOkStreak)

        val second = ProgressionEngine.nextTarget("REPS", 10, 0, first.nextOkStreak, RpeRating.OK)
        assertEquals(11, second.nextTargetReps)
        assertEquals(0, second.nextOkStreak)

        val timeSecond = ProgressionEngine.nextTarget("TIME", 0, 30, 1, RpeRating.OK)
        assertEquals(33, timeSecond.nextTargetDurationSec)
    }

    @Test
    fun progression_hard_reducesByTenPercentWithFloor() {
        val repsRes = ProgressionEngine.nextTarget("REPS", 10, 0, 1, RpeRating.HARD)
        assertEquals(9, repsRes.nextTargetReps)
        assertEquals(0, repsRes.nextOkStreak)

        val floorRes = ProgressionEngine.nextTarget("REPS", 3, 0, 0, RpeRating.HARD)
        assertEquals(3, floorRes.nextTargetReps)

        val timeRes = ProgressionEngine.nextTarget("TIME", 0, 30, 0, RpeRating.HARD)
        assertEquals(27, timeRes.nextTargetDurationSec)
    }

    @Test
    fun readiness_tired_scalesToSeventyPercent() {
        assertEquals(7, ProgressionEngine.applyReadiness(10, ReadinessLevel.TIRED, 3))
        assertEquals(10, ProgressionEngine.applyReadiness(10, ReadinessLevel.OK, 3))
        assertEquals(10, ProgressionEngine.applyReadiness(10, ReadinessLevel.GREAT, 3))
    }

    @Test
    fun calorieEstimator_computesReasonableKcal() {
        // MET 6.0 * 80 kg * 0.5 h = 240 kcal
        assertEquals(240, CalorieEstimator.estimateKcal(6.0, 80f, 1800))
        assertEquals(0, CalorieEstimator.estimateKcal(0.0, 80f, 1800))
    }

    @Test
    fun goalForecast_predictsDaysOnDownwardTrend() {
        val points = listOf(
            WeightPoint(0.0, 82.0),
            WeightPoint(7.0, 81.5),
            WeightPoint(14.0, 81.0)
        )
        val res = GoalForecast.forecast(points, 76f)
        assertNotNull(res.estimatedDaysToGoal)
        assertTrue(res.weeklyChangeKg < -0.4 && res.weeklyChangeKg > -0.6)
        assertEquals(70, res.estimatedDaysToGoal)
    }

    @Test
    fun goalForecast_returnsNullOnInsufficientData() {
        val res = GoalForecast.forecast(listOf(WeightPoint(0.0, 82.0)), 76f)
        assertNull(res.estimatedDaysToGoal)
    }

    @Test
    fun goalForecast_bmiCalculatesCorrectly() {
        val bmi = GoalForecast.bmi(80f, 180)
        assertTrue(bmi in 24.6f..24.8f)
        assertEquals("Prawidłowa", GoalForecast.bmiLabel(bmi))
    }

    @Test
    fun streakCalculator_countsConsecutiveDays() {
        val days = setOf(100L, 101L, 102L, 105L)
        assertEquals(1, StreakCalculator.currentStreak(days, 105L))
        assertEquals(3, StreakCalculator.currentStreak(days, 103L))
        assertEquals(3, StreakCalculator.currentStreak(days, 102L))
        assertEquals(0, StreakCalculator.currentStreak(days, 108L))
    }
}
