package pl.sewer.cwiczenia.data.db

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(
    entities = [
        ExerciseEntity::class,
        WorkoutPlanEntity::class,
        PlanDayEntity::class,
        PlanDayExerciseEntity::class,
        WorkoutSessionEntity::class,
        SessionSetEntity::class,
        BodyMeasurementEntity::class,
        PersonalRecordEntity::class,
        FitnessTestEntity::class,
        ProgressionTargetEntity::class
    ],
    version = 1,
    exportSchema = true
)
abstract class FitDomDatabase : RoomDatabase() {
    abstract fun exerciseDao(): ExerciseDao
    abstract fun planDao(): PlanDao
    abstract fun workoutDao(): WorkoutDao
    abstract fun bodyDao(): BodyDao
}
