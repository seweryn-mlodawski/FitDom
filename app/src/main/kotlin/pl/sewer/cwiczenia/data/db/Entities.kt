package pl.sewer.cwiczenia.data.db

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "exercises")
data class ExerciseEntity(
    @PrimaryKey val id: String,
    val name: String,
    /** CALISTHENICS, CORE, CARDIO, A6W, STRETCH */
    val category: String,
    val muscleGroups: String,
    /** 1 = łatwe, 2 = średnie, 3 = trudniejsze */
    val difficulty: Int,
    /** REPS lub TIME */
    val metricType: String,
    val met: Double,
    val defaultReps: Int,
    val defaultDurationSec: Int,
    val description: String,
    val tips: String,
    val commonMistakes: String,
    val a6wOrder: Int,
    val frameA: String,
    val frameB: String
)

@Entity(tableName = "workout_plans")
data class WorkoutPlanEntity(
    @PrimaryKey val id: String,
    val name: String,
    val subtitle: String,
    val description: String,
    val weeks: Int,
    val difficulty: Int,
    val goalTag: String
)

@Entity(
    tableName = "plan_days",
    foreignKeys = [
        ForeignKey(
            entity = WorkoutPlanEntity::class,
            parentColumns = ["id"],
            childColumns = ["planId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("planId")]
)
data class PlanDayEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val planId: String,
    /** 1 = poniedziałek ... 7 = niedziela */
    val dayOfWeek: Int,
    val title: String,
    val isRest: Boolean,
    val estimatedMinutes: Int
)

@Entity(
    tableName = "plan_day_exercises",
    foreignKeys = [
        ForeignKey(
            entity = PlanDayEntity::class,
            parentColumns = ["id"],
            childColumns = ["planDayId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = ExerciseEntity::class,
            parentColumns = ["id"],
            childColumns = ["exerciseId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("planDayId"), Index("exerciseId")]
)
data class PlanDayExerciseEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val planDayId: Long,
    val exerciseId: String,
    val orderIndex: Int,
    val sets: Int,
    val reps: Int,
    val durationSec: Int,
    val restSec: Int
)

@Entity(tableName = "workout_sessions")
data class WorkoutSessionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val planId: String?,
    val planDayTitle: String,
    val startedAtMillis: Long,
    val completedAtMillis: Long,
    val durationSeconds: Int,
    val estimatedCalories: Int,
    /** 1 = za łatwo, 2 = ok, 3 = za ciężko */
    val overallRpe: Int,
    /** 1 = słabo (lżejszy trening 70%), 2 = średnio, 3 = świetnie */
    val readinessLevel: Int,
    val volumeScale: Float,
    val notes: String = ""
)

@Entity(
    tableName = "session_sets",
    foreignKeys = [
        ForeignKey(
            entity = WorkoutSessionEntity::class,
            parentColumns = ["id"],
            childColumns = ["sessionId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("sessionId"), Index("exerciseId")]
)
data class SessionSetEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val sessionId: Long,
    val exerciseId: String,
    val setNumber: Int,
    val targetReps: Int,
    val actualReps: Int,
    val targetDurationSec: Int,
    val actualDurationSec: Int,
    val rpe: Int
)

@Entity(tableName = "body_measurements")
data class BodyMeasurementEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val dateMillis: Long,
    val weightKg: Float,
    val waistCm: Float?
)

@Entity(tableName = "personal_records")
data class PersonalRecordEntity(
    @PrimaryKey val exerciseId: String,
    val bestReps: Int,
    val bestDurationSec: Int,
    val achievedAtMillis: Long
)

@Entity(tableName = "fitness_tests")
data class FitnessTestEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val dateMillis: Long,
    val pushupsMax: Int,
    val plankSec: Int,
    val squats60s: Int
)

/**
 * Zapisuje spersonalizowany cel z ProgressionEngine (ile powtórzeń lub sekund na kolejną sesję).
 */
@Entity(tableName = "progression_targets")
data class ProgressionTargetEntity(
    @PrimaryKey val exerciseId: String,
    val targetReps: Int,
    val targetDurationSec: Int,
    val okSessionsStreak: Int,
    val updatedAtMillis: Long
)
