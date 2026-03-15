package com.samarali.skillboostai.data.db.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "resume_drafts")
data class ResumeDraftEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val role: String,
    val summary: String,
    val skills: String,
    val experience: String,
    val projects: String,
    val generatedText: String,
    val createdAt: Long = System.currentTimeMillis(),
)

@Entity(tableName = "proposal_history")
data class ProposalEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val clientName: String,
    val projectSummary: String,
    val deliverables: String,
    val timeline: String,
    val budget: String,
    val tone: String,
    val generatedText: String,
    val createdAt: Long = System.currentTimeMillis(),
)

@Entity(tableName = "study_plans")
data class StudyPlanEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val subjects: String,
    val hoursPerWeek: String,
    val targetDate: String,
    val difficulty: String,
    val generatedPlan: String,
    val createdAt: Long = System.currentTimeMillis(),
)

@Entity(tableName = "solver_history")
data class SolverEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val problemType: String,
    val question: String,
    val generatedAnswer: String,
    val createdAt: Long = System.currentTimeMillis(),
)

@Entity(tableName = "voice_notes")
data class VoiceNoteEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val transcript: String,
    val summary: String,
    val audioFilePath: String = "",
    val createdAt: Long = System.currentTimeMillis(),
)
