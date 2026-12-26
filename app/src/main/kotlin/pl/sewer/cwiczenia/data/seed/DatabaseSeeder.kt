package pl.sewer.cwiczenia.data.seed

import android.content.Context
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import pl.sewer.cwiczenia.data.db.ExerciseDao
import pl.sewer.cwiczenia.data.db.ExerciseEntity
import pl.sewer.cwiczenia.data.db.PlanDao
import pl.sewer.cwiczenia.data.db.PlanDayEntity
import pl.sewer.cwiczenia.data.db.PlanDayExerciseEntity
import pl.sewer.cwiczenia.data.db.WorkoutPlanEntity
import javax.inject.Inject
import javax.inject.Singleton

@Serializable
data class SeedExercise(
    val id: String,
    val name: String,
    val category: String,
    val muscleGroups: String,
    val difficulty: Int,
    val metricType: String,
    val met: Double,
    val defaultReps: Int,
    val defaultDurationSec: Int,
    val description: String,
    val tips: String,
    val commonMistakes: String,
    val a6wOrder: Int = 0,
    val frameA: String,
    val frameB: String
)

@Serializable
data class SeedPlanExercise(
    val exerciseId: String,
    val sets: Int,
    val reps: Int,
    val durationSec: Int,
    val restSec: Int
)

@Serializable
data class SeedPlanDay(
    val dayOfWeek: Int,
    val title: String,
    val isRest: Boolean,
    val estimatedMinutes: Int,
    val exercises: List<SeedPlanExercise>
)

@Serializable
data class SeedPlan(
    val id: String,
    val name: String,
    val subtitle: String,
    val description: String,
    val weeks: Int,
    val difficulty: Int,
    val goalTag: String,
    val days: List<SeedPlanDay>
)

@Singleton
class DatabaseSeeder @Inject constructor(
    @ApplicationContext private val context: Context,
    private val exerciseDao: ExerciseDao,
    private val planDao: PlanDao,
    private val json: Json
) {
    suspend fun ensureSeeded() = withContext(Dispatchers.IO) {
        if (exerciseDao.count() == 0) {
            val raw = context.assets.open("exercises.json").bufferedReader().use { it.readText() }
            val items = json.decodeFromString<List<SeedExercise>>(raw)
            exerciseDao.insertAll(
                items.map {
                    ExerciseEntity(
                        id = it.id,
                        name = it.name,
                        category = it.category,
                        muscleGroups = it.muscleGroups,
                        difficulty = it.difficulty,
                        metricType = it.metricType,
                        met = it.met,
                        defaultReps = it.defaultReps,
                        defaultDurationSec = it.defaultDurationSec,
                        description = it.description,
                        tips = it.tips,
                        commonMistakes = it.commonMistakes,
                        a6wOrder = it.a6wOrder,
                        frameA = it.frameA,
                        frameB = it.frameB
                    )
                }
            )
        }

        if (planDao.countPlans() == 0) {
            val raw = context.assets.open("plans.json").bufferedReader().use { it.readText() }
            val plans = json.decodeFromString<List<SeedPlan>>(raw)
            plans.forEach { sp ->
                val planEntity = WorkoutPlanEntity(
                    id = sp.id,
                    name = sp.name,
                    subtitle = sp.subtitle,
                    description = sp.description,
                    weeks = sp.weeks,
                    difficulty = sp.difficulty,
                    goalTag = sp.goalTag
                )
                val dayPairs = sp.days.map { day ->
                    val dayEntity = PlanDayEntity(
                        planId = sp.id,
                        dayOfWeek = day.dayOfWeek,
                        title = day.title,
                        isRest = day.isRest,
                        estimatedMinutes = day.estimatedMinutes
                    )
                    val exEntities = day.exercises.mapIndexed { idx, ex ->
                        PlanDayExerciseEntity(
                            planDayId = 0,
                            exerciseId = ex.exerciseId,
                            orderIndex = idx,
                            sets = ex.sets,
                            reps = ex.reps,
                            durationSec = ex.durationSec,
                            restSec = ex.restSec
                        )
                    }
                    dayEntity to exEntities
                }
                planDao.clearAndSeedPlan(planEntity, dayPairs)
            }
        }
    }
}
