package pl.sewer.cwiczenia.di

import android.content.Context
import androidx.room.Room
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import kotlinx.serialization.json.Json
import pl.sewer.cwiczenia.data.db.BodyDao
import pl.sewer.cwiczenia.data.db.ExerciseDao
import pl.sewer.cwiczenia.data.db.FitDomDatabase
import pl.sewer.cwiczenia.data.db.PlanDao
import pl.sewer.cwiczenia.data.db.WorkoutDao
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    fun provideJson(): Json = Json {
        ignoreUnknownKeys = true
        isLenient = true
    }

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): FitDomDatabase =
        Room.databaseBuilder(
            context,
            FitDomDatabase::class.java,
            "fitdom.db"
        ).fallbackToDestructiveMigration(true).build()

    @Provides
    fun provideExerciseDao(db: FitDomDatabase): ExerciseDao = db.exerciseDao()

    @Provides
    fun providePlanDao(db: FitDomDatabase): PlanDao = db.planDao()

    @Provides
    fun provideWorkoutDao(db: FitDomDatabase): WorkoutDao = db.workoutDao()

    @Provides
    fun provideBodyDao(db: FitDomDatabase): BodyDao = db.bodyDao()
}
