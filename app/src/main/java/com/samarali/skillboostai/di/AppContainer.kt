package com.samarali.skillboostai.di

import android.content.Context
import com.samarali.skillboostai.data.datastore.AppSettings
import com.samarali.skillboostai.data.db.AppDatabase
import com.samarali.skillboostai.domain.llm.StubLlmEngine
import com.samarali.skillboostai.domain.templates.PlannerTemplateEngine
import com.samarali.skillboostai.domain.templates.ProposalTemplateEngine
import com.samarali.skillboostai.domain.templates.ResumeTemplateEngine
import com.samarali.skillboostai.domain.templates.SolverTemplateEngine
import com.samarali.skillboostai.domain.templates.VoiceSummaryEngine
import com.samarali.skillboostai.ui.planner.PlannerViewModel
import com.samarali.skillboostai.ui.proposal.ProposalViewModel
import com.samarali.skillboostai.ui.resume.ResumeViewModel
import com.samarali.skillboostai.ui.settings.SettingsViewModel
import com.samarali.skillboostai.ui.solver.SolverViewModel
import com.samarali.skillboostai.ui.voice.VoiceViewModel

/**
 * Manual dependency injection container.
 * Keeps the app lightweight without requiring Hilt or Koin.
 */
class AppContainer(context: Context) {

    private val appContext = context.applicationContext

    val appSettings = AppSettings(appContext)

    private val db = AppDatabase.getInstance(appContext)

    private val llmEngine = StubLlmEngine()

    val resumeViewModel by lazy {
        ResumeViewModel(
            resumeDao = db.resumeDao(),
            templateEngine = ResumeTemplateEngine(),
            llmEngine = llmEngine,
            appSettings = appSettings,
        )
    }

    val proposalViewModel by lazy {
        ProposalViewModel(
            proposalDao = db.proposalDao(),
            templateEngine = ProposalTemplateEngine(),
            llmEngine = llmEngine,
            appSettings = appSettings,
        )
    }

    val plannerViewModel by lazy {
        PlannerViewModel(
            studyPlanDao = db.studyPlanDao(),
            templateEngine = PlannerTemplateEngine(),
            llmEngine = llmEngine,
            appSettings = appSettings,
        )
    }

    val solverViewModel by lazy {
        SolverViewModel(
            solverDao = db.solverDao(),
            templateEngine = SolverTemplateEngine(),
            llmEngine = llmEngine,
            appSettings = appSettings,
        )
    }

    val voiceViewModel by lazy {
        VoiceViewModel(
            voiceNoteDao = db.voiceNoteDao(),
            summaryEngine = VoiceSummaryEngine(),
            llmEngine = llmEngine,
            appSettings = appSettings,
        )
    }

    val settingsViewModel by lazy {
        SettingsViewModel(appSettings = appSettings)
    }
}
