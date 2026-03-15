package com.samarali.skillboostai.ui.planner

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.samarali.skillboostai.data.datastore.AppSettings
import com.samarali.skillboostai.data.db.dao.StudyPlanDao
import com.samarali.skillboostai.data.db.entities.StudyPlanEntity
import com.samarali.skillboostai.domain.llm.LocalLlmEngine
import com.samarali.skillboostai.domain.templates.PlannerTemplateEngine
import com.samarali.skillboostai.ui.components.GenerationMode
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class PlannerUiState(
    val subjects: String = "",
    val hoursPerWeek: String = "",
    val targetDate: String = "",
    val difficulty: PlannerTemplateEngine.Difficulty = PlannerTemplateEngine.Difficulty.MEDIUM,
    val output: String = "",
    val isLoading: Boolean = false,
    val selectedMode: GenerationMode = GenerationMode.TEMPLATES,
    val aiEnabled: Boolean = false,
    val error: String? = null,
)

class PlannerViewModel(
    private val studyPlanDao: StudyPlanDao,
    private val templateEngine: PlannerTemplateEngine,
    private val llmEngine: LocalLlmEngine,
    private val appSettings: AppSettings,
) : ViewModel() {

    private val _uiState = MutableStateFlow(PlannerUiState())
    val uiState: StateFlow<PlannerUiState> = _uiState.asStateFlow()

    val history = studyPlanDao.getAll()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    init {
        viewModelScope.launch {
            appSettings.aiEnabled.collect { enabled ->
                _uiState.update { it.copy(aiEnabled = enabled) }
            }
        }
    }

    fun update(block: PlannerUiState.() -> PlannerUiState) = _uiState.update(block)

    fun setMode(mode: GenerationMode) = _uiState.update { it.copy(selectedMode = mode) }

    fun generate() {
        val state = _uiState.value
        _uiState.update { it.copy(isLoading = true, error = null) }
        viewModelScope.launch {
            try {
                val result = when (state.selectedMode) {
                    GenerationMode.TEMPLATES -> {
                        templateEngine.generate(
                            PlannerTemplateEngine.PlannerInput(
                                subjects = state.subjects,
                                hoursPerWeek = state.hoursPerWeek,
                                targetDate = state.targetDate,
                                difficulty = state.difficulty,
                            )
                        )
                    }
                    GenerationMode.AI -> llmEngine.generate(buildAiPrompt(state))
                }
                _uiState.update { it.copy(output = result, isLoading = false) }
                studyPlanDao.insert(
                    StudyPlanEntity(
                        subjects = state.subjects,
                        hoursPerWeek = state.hoursPerWeek,
                        targetDate = state.targetDate,
                        difficulty = state.difficulty.name,
                        generatedPlan = result,
                    )
                )
            } catch (e: Exception) {
                _uiState.update { it.copy(error = e.message, isLoading = false) }
            }
        }
    }

    fun deletePlan(id: Long) = viewModelScope.launch { studyPlanDao.deleteById(id) }

    private fun buildAiPrompt(state: PlannerUiState): String = buildString {
        appendLine("Create a detailed weekly study plan:")
        if (state.subjects.isNotBlank()) appendLine("Subjects: ${state.subjects}")
        if (state.hoursPerWeek.isNotBlank()) appendLine("Hours per week: ${state.hoursPerWeek}")
        if (state.targetDate.isNotBlank()) appendLine("Target date: ${state.targetDate}")
        appendLine("Difficulty level: ${state.difficulty.name.lowercase()}")
    }
}
