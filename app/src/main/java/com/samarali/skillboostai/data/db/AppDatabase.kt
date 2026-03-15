package com.samarali.skillboostai.data.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.samarali.skillboostai.data.db.dao.ProposalDao
import com.samarali.skillboostai.data.db.dao.ResumeDao
import com.samarali.skillboostai.data.db.dao.SolverDao
import com.samarali.skillboostai.data.db.dao.StudyPlanDao
import com.samarali.skillboostai.data.db.dao.VoiceNoteDao
import com.samarali.skillboostai.data.db.entities.ProposalEntity
import com.samarali.skillboostai.data.db.entities.ResumeDraftEntity
import com.samarali.skillboostai.data.db.entities.SolverEntity
import com.samarali.skillboostai.data.db.entities.StudyPlanEntity
import com.samarali.skillboostai.data.db.entities.VoiceNoteEntity

@Database(
    entities = [
        ResumeDraftEntity::class,
        ProposalEntity::class,
        StudyPlanEntity::class,
        SolverEntity::class,
        VoiceNoteEntity::class,
    ],
    version = 1,
    exportSchema = false,
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun resumeDao(): ResumeDao
    abstract fun proposalDao(): ProposalDao
    abstract fun studyPlanDao(): StudyPlanDao
    abstract fun solverDao(): SolverDao
    abstract fun voiceNoteDao(): VoiceNoteDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase =
            INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "skillboost_db",
                ).build().also { INSTANCE = it }
            }
    }
}
