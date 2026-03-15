package com.samarali.skillboostai.data.db.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.samarali.skillboostai.data.db.entities.ProposalEntity
import com.samarali.skillboostai.data.db.entities.ResumeDraftEntity
import com.samarali.skillboostai.data.db.entities.SolverEntity
import com.samarali.skillboostai.data.db.entities.StudyPlanEntity
import com.samarali.skillboostai.data.db.entities.VoiceNoteEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ResumeDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: ResumeDraftEntity): Long

    @Query("SELECT * FROM resume_drafts ORDER BY createdAt DESC")
    fun getAll(): Flow<List<ResumeDraftEntity>>

    @Query("DELETE FROM resume_drafts WHERE id = :id")
    suspend fun deleteById(id: Long)
}

@Dao
interface ProposalDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: ProposalEntity): Long

    @Query("SELECT * FROM proposal_history ORDER BY createdAt DESC")
    fun getAll(): Flow<List<ProposalEntity>>

    @Query("DELETE FROM proposal_history WHERE id = :id")
    suspend fun deleteById(id: Long)
}

@Dao
interface StudyPlanDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: StudyPlanEntity): Long

    @Query("SELECT * FROM study_plans ORDER BY createdAt DESC")
    fun getAll(): Flow<List<StudyPlanEntity>>

    @Query("DELETE FROM study_plans WHERE id = :id")
    suspend fun deleteById(id: Long)
}

@Dao
interface SolverDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: SolverEntity): Long

    @Query("SELECT * FROM solver_history ORDER BY createdAt DESC")
    fun getAll(): Flow<List<SolverEntity>>

    @Query("DELETE FROM solver_history WHERE id = :id")
    suspend fun deleteById(id: Long)
}

@Dao
interface VoiceNoteDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: VoiceNoteEntity): Long

    @Query("SELECT * FROM voice_notes ORDER BY createdAt DESC")
    fun getAll(): Flow<List<VoiceNoteEntity>>

    @Query("DELETE FROM voice_notes WHERE id = :id")
    suspend fun deleteById(id: Long)
}
