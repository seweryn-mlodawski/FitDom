package pl.sewer.cwiczenia.data.db

import androidx.room.Dao
import androidx.room.Embedded
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

data class PlanDayExerciseWithInfo(
    @Embedded val planItem: PlanDayExerciseEntity,
    val exerciseName: String,
    val category: String,
    val metricType: String,
    val met: Double,
    val frameA: String,
    val frameB: String
)

data class SessionWithExerciseStats(
    @Embedded val session: WorkoutSessionEntity
)

@Dao
interface ExerciseDao {
    @Query("SELECT * FROM exercises ORDER BY category, a6wOrder, name")
    fun observeAll(): Flow<List<ExerciseEntity>>

    @Query("SELECT * FROM exercises WHERE id = :id")
    fun observeById(id: String): Flow<ExerciseEntity?>

    @Query("SELECT * FROM exercises WHERE id = :id")
    suspend fun getById(id: String): ExerciseEntity?

    @Query("SELECT COUNT(*) FROM exercises")
    suspend fun count(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(items: List<ExerciseEntity>)
}

@Dao
interface PlanDao {
    @Query("SELECT * FROM workout_plans")
    fun observeAllPlans(): Flow<List<WorkoutPlanEntity>>

    @Query("SELECT * FROM workout_plans WHERE id = :id")
    suspend fun getPlanById(id: String): WorkoutPlanEntity?

    @Query("SELECT * FROM workout_plans WHERE id = :id")
    fun observePlanById(id: String): Flow<WorkoutPlanEntity?>

    @Query("SELECT * FROM plan_days WHERE planId = :planId ORDER BY dayOfWeek")
    fun observeDaysForPlan(planId: String): Flow<List<PlanDayEntity>>

    @Query("SELECT * FROM plan_days WHERE planId = :planId AND dayOfWeek = :dayOfWeek LIMIT 1")
    suspend fun getDayForPlanAndWeekday(planId: String, dayOfWeek: Int): PlanDayEntity?

    @Query(
        """
        SELECT pde.*, e.name AS exerciseName, e.category, e.metricType, e.met, e.frameA, e.frameB
        FROM plan_day_exercises pde
        INNER JOIN exercises e ON e.id = pde.exerciseId
        WHERE pde.planDayId = :planDayId
        ORDER BY pde.orderIndex
        """
    )
    suspend fun getExercisesForDay(planDayId: Long): List<PlanDayExerciseWithInfo>

    @Query(
        """
        SELECT pde.*, e.name AS exerciseName, e.category, e.metricType, e.met, e.frameA, e.frameB
        FROM plan_day_exercises pde
        INNER JOIN exercises e ON e.id = pde.exerciseId
        WHERE pde.planDayId = :planDayId
        ORDER BY pde.orderIndex
        """
    )
    fun observeExercisesForDay(planDayId: Long): Flow<List<PlanDayExerciseWithInfo>>

    @Query("SELECT COUNT(*) FROM workout_plans")
    suspend fun countPlans(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPlan(plan: WorkoutPlanEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPlanDay(day: PlanDayEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPlanDayExercises(items: List<PlanDayExerciseEntity>)

    @Transaction
    suspend fun clearAndSeedPlan(
        plan: WorkoutPlanEntity,
        days: List<Pair<PlanDayEntity, List<PlanDayExerciseEntity>>>
    ) {
        insertPlan(plan)
        days.forEach { (day, exercises) ->
            val dayId = insertPlanDay(day)
            insertPlanDayExercises(exercises.map { it.copy(planDayId = dayId) })
        }
    }
}

@Dao
interface WorkoutDao {
    @Query("SELECT * FROM workout_sessions ORDER BY completedAtMillis DESC")
    fun observeAllSessions(): Flow<List<WorkoutSessionEntity>>

    @Query("SELECT * FROM workout_sessions ORDER BY completedAtMillis DESC LIMIT :limit")
    fun observeRecentSessions(limit: Int): Flow<List<WorkoutSessionEntity>>

    @Query("SELECT * FROM workout_sessions WHERE completedAtMillis >= :sinceMillis")
    fun observeSessionsSince(sinceMillis: Long): Flow<List<WorkoutSessionEntity>>

    @Insert
    suspend fun insertSession(session: WorkoutSessionEntity): Long

    @Insert
    suspend fun insertSets(sets: List<SessionSetEntity>)

    @Query("SELECT * FROM session_sets WHERE sessionId = :sessionId")
    suspend fun getSetsForSession(sessionId: Long): List<SessionSetEntity>

    @Query("SELECT * FROM personal_records")
    fun observeAllRecords(): Flow<List<PersonalRecordEntity>>

    @Query("SELECT * FROM personal_records WHERE exerciseId = :exerciseId")
    suspend fun getRecord(exerciseId: String): PersonalRecordEntity?

    @Query("SELECT * FROM personal_records WHERE exerciseId = :exerciseId")
    fun observeRecord(exerciseId: String): Flow<PersonalRecordEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertRecord(record: PersonalRecordEntity)

    @Query("SELECT * FROM progression_targets")
    fun observeAllProgressionTargets(): Flow<List<ProgressionTargetEntity>>

    @Query("SELECT * FROM progression_targets WHERE exerciseId = :exerciseId")
    suspend fun getProgressionTarget(exerciseId: String): ProgressionTargetEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertProgressionTarget(target: ProgressionTargetEntity)
}

@Dao
interface BodyDao {
    @Query("SELECT * FROM body_measurements ORDER BY dateMillis ASC")
    fun observeMeasurements(): Flow<List<BodyMeasurementEntity>>

    @Query("SELECT * FROM body_measurements ORDER BY dateMillis DESC LIMIT 1")
    fun observeLatestMeasurement(): Flow<BodyMeasurementEntity?>

    @Query("SELECT * FROM body_measurements ORDER BY dateMillis DESC LIMIT 1")
    suspend fun getLatestMeasurement(): BodyMeasurementEntity?

    @Insert
    suspend fun insertMeasurement(measurement: BodyMeasurementEntity)

    @Query("DELETE FROM body_measurements WHERE id = :id")
    suspend fun deleteMeasurement(id: Long)

    @Query("SELECT * FROM fitness_tests ORDER BY dateMillis DESC")
    fun observeFitnessTests(): Flow<List<FitnessTestEntity>>

    @Insert
    suspend fun insertFitnessTest(test: FitnessTestEntity)
}
