package com.habib.android1.di

import android.content.Context
import com.habib.android1.data.local.CcnaDatabase
import com.habib.android1.data.local.dao.*
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Singleton
    @Provides
    fun provideDatabase(@ApplicationContext context: Context): CcnaDatabase {
        return CcnaDatabase.getDatabase(context)
    }

    @Provides
    fun provideDomainDao(db: CcnaDatabase): DomainDao = db.domainDao()

    @Provides
    fun provideTopicDao(db: CcnaDatabase): TopicDao = db.topicDao()

    @Provides
    fun provideFlashcardDao(db: CcnaDatabase): FlashcardDao = db.flashcardDao()

    @Provides
    fun provideCommandDao(db: CcnaDatabase): CommandDao = db.commandDao()

    @Provides
    fun provideLabDao(db: CcnaDatabase): LabDao = db.labDao()

    @Provides
    fun provideQuestionDao(db: CcnaDatabase): QuestionDao = db.questionDao()

    @Provides
    fun provideSessionDao(db: CcnaDatabase): SessionDao = db.sessionDao()

    @Provides
    fun provideAttemptDao(db: CcnaDatabase): AttemptDao = db.attemptDao()

    @Provides
    fun provideActivityDao(db: CcnaDatabase): ActivityDao = db.activityDao()

    @Provides
    fun provideSettingsDao(db: CcnaDatabase): SettingsDao = db.settingsDao()
}
