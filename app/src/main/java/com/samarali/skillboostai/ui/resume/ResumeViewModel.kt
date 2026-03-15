package com.samarali.skillboostai.ui.resume

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.samarali.skillboostai.data.datastore.AppSettings
import com.samarali.skillboostai.data.db.dao.ResumeDao
import com.samarali.skillboostai.data.db.entities.ResumeDraftEntity
import com.samarali.skillboostai.domain.llm.LocalLlmEngine
import com.samarali.skillboostai.domain.templates.ResumeTemplateEngine
import com.samarali.skillboostai.ui.components.GenerationMode
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ResumeUiState(
    val name: String = "",
    val role: String = "",
    val summary: String = "",
    val skills: String = "",
    val experience: String = "",
    val projects: String = "",
    val output: String = "",
    val isLoading: Boolean = false,
    val selectedMode: GenerationMode = GenerationMode.TEMPLATES,
    val aiEnabled: Boolean = false,
    val error: String? = null,
)

class ResumeViewModel(
    private val resumeDao: ResumeDao,
    private val templateEngine: ResumeTemplateEngine,
    private val llmEngine: LocalLlmEngine,
    private val appSettings: AppSettings,
) : ViewModel() {

    private val _uiState = MutableStateFlow(ResumeUiState())
    val uiState: StateFlow<ResumeUiState> = _uiState.asStateFlow()

    val history = resumeDao.getAll()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    init {
        viewModelScope.launch {
            appSettings.aiEnabled.collect { enabled ->
                _uiState.update { it.copy(aiEnabled = enabled) }
            }
        }
    }

    fun update(block: ResumeUiState.() -> ResumeUiState) = _uiState.update(block)

    fun setMode(mode: GenerationMode) = _uiState.update { it.copy(selectedMode = mode) }

    fun generate() {
        val state = _uiState.value
        _uiState.update { it.copy(isLoading = true, error = null) }
        viewModelScope.launch {
            try {
                val result = when (state.selectedMode) {
                    GenerationMode.TEMPLATES -> {
                        templateEngine.generate(
                            ResumeTemplateEngine.ResumeInput(
                                name = state.name,
                                role = state.role,
                                summary = state.summary,
                                skills = state.skills,
                                experience = state.experience,
                                projects = state.projects,
                            )
                        )
                    }
                    GenerationMode.AI -> {
                        val prompt = buildAiPrompt(state)
                        llmEngine.generate(prompt)
                    }
                }
                _uiState.update { it.copy(output = result, isLoading = false) }
            } catch (e: Exception) {
                _uiState.update { it.copy(error = e.message, isLoading = false) }
            }
        }
    }

    fun saveDraft() {
        val state = _uiState.value
        if (state.output.isBlank()) return
        viewModelScope.launch {
            resumeDao.insert(
                ResumeDraftEntity(
                    name = state.name,
                    role = state.role,
                    summary = state.summary,
                    skills = state.skills,
                    experience = state.experience,
                    projects = state.projects,
                    generatedText = state.output,
                )
            )
        }
    }

    fun deleteDraft(id: Long) = viewModelScope.launch { resumeDao.deleteById(id) }

    private fun buildAiPrompt(state: ResumeUiState): String = buildString {
        appendLine("Create a professional resume in Markdown format for the following person:")
        if (state.name.isNotBlank()) appendLine("Name: ${state.name}")
        if (state.role.isNotBlank()) appendLine("Role: ${state.role}")
        if (state.summary.isNotBlank()) appendLine("Summary: ${state.summary}")
        if (state.skills.isNotBlank()) appendLine("Skills: ${state.skills}")
        if (state.experience.isNotBlank()) appendLine("Experience: ${state.experience}")
        if (state.projects.isNotBlank()) appendLine("Projects: ${state.projects}")
    }
}
