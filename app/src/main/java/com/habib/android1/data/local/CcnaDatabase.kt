package com.habib.android1.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.habib.android1.data.asset.AssetImporter
import com.habib.android1.data.local.dao.*
import com.habib.android1.data.local.entity.*
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(
    entities = [
        DomainEntity::class,
        TopicEntity::class,
        FlashcardEntity::class,
        CommandEntity::class,
        LabEntity::class,
        QuestionEntity::class,
        SessionEntity::class,
        AttemptEntity::class,
        ActivityEntity::class,
        SettingsEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class CcnaDatabase : RoomDatabase() {
    abstract fun domainDao(): DomainDao
    abstract fun topicDao(): TopicDao
    abstract fun flashcardDao(): FlashcardDao
    abstract fun commandDao(): CommandDao
    abstract fun labDao(): LabDao
    abstract fun questionDao(): QuestionDao
    abstract fun sessionDao(): SessionDao
    abstract fun attemptDao(): AttemptDao
    abstract fun activityDao(): ActivityDao
    abstract fun settingsDao(): SettingsDao

    companion object {
        @Volatile
        private var INSTANCE: CcnaDatabase? = null

        fun getDatabase(context: Context): CcnaDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    CcnaDatabase::class.java,
                    "ccna_study_hub.db"
                )
                    .addCallback(CcnaDatabaseCallback(context))
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }

    private class CcnaDatabaseCallback(
        private val context: Context
    ) : RoomDatabase.Callback() {
        override fun onCreate(db: SupportSQLiteDatabase) {
            super.onCreate(db)
            CoroutineScope(Dispatchers.IO).launch {
                AssetImporter.importAssets(context, getDatabase(context))
            }
        }

        override fun onOpen(db: SupportSQLiteDatabase) {
            super.onOpen(db)
            CoroutineScope(Dispatchers.IO).launch {
                AssetImporter.importAssets(context, getDatabase(context))
            }
        }
    }
}
