package resume.ai.core.di

import android.content.Context
import androidx.room.Room
import resume.ai.ai.AiProvider
import resume.ai.ai.GeminiAiProvider
import resume.ai.data.database.ResumeDatabase
import resume.ai.data.database.dao.ResumeDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    fun provideDatabase(
        @ApplicationContext context: Context,
    ): ResumeDatabase = Room.databaseBuilder(
        context,
        ResumeDatabase::class.java,
        ResumeDatabase.DATABASE_NAME,
    ).build()

    @Provides
    @Singleton
    fun provideResumeDao(database: ResumeDatabase): ResumeDao =
        database.resumeDao()

    @Provides
    @Singleton
    fun provideAiProvider(settingsRepository: resume.ai.data.repository.SettingsRepository): AiProvider = 
        resume.ai.ai.DynamicAiProvider(settingsRepository)
}
