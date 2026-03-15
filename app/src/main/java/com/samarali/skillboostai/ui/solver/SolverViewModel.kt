package com.samarali.skillboostai.ui.solver

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.samarali.skillboostai.data.datastore.AppSettings
import com.samarali.skillboostai.data.db.dao.SolverDao
import com.samarali.skillboostai.data.db.entities.SolverEntity
import com.samarali.skillboostai.domain.llm.LocalLlmEngine
import com.samarali.skillboostai.domain.templates.SolverTemplateEngine
import com.samarali.skillboostai.ui.components.GenerationMode
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class SolverUiState(
    val problemType: SolverTemplateEngine.ProblemType = SolverTemplateEngine.ProblemType.MATH_WORD_PROBLEM,
    val question: String = "",
    val output: String = "",
    val isLoading: Boolean = false,
    val selectedMode: GenerationMode = GenerationMode.TEMPLATES,
    val aiEnabled: Boolean = false,
    val error: String? = null,
)

class SolverViewModel(
    private val solverDao: SolverDao,
    private val templateEngine: SolverTemplateEngine,
    private val llmEngine: LocalLlmEngine,
    private val appSettings: AppSettings,
) : ViewModel() {

    private val _uiState = MutableStateFlow(SolverUiState())
    val uiState: StateFlow<SolverUiState> = _uiState.asStateFlow()

    val history = solverDao.getAll()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    init {
        viewModelScope.launch {
            appSettings.aiEnabled.collect { enabled ->
                _uiState.update { it.copy(aiEnabled = enabled) }
            }
        }
    }

    fun update(block: SolverUiState.() -> SolverUiState) = _uiState.update(block)

    fun setMode(mode: GenerationMode) = _uiState.update { it.copy(selectedMode = mode) }

    fun generate() {
        val state = _uiState.value
        _uiState.update { it.copy(isLoading = true, error = null) }
        viewModelScope.launch {
            try {
                val result = when (state.selectedMode) {
                    GenerationMode.TEMPLATES -> {
                        templateEngine.generate(
                            SolverTemplateEngine.SolverInput(
                                problemType = state.problemType,
                                question = state.question,
                            )
                        )
                    }
                    GenerationMode.AI -> llmEngine.generate(buildAiPrompt(state))
                }
                _uiState.update { it.copy(output = result, isLoading = false) }
                solverDao.insert(
                    SolverEntity(
                        problemType = state.problemType.name,
                        question = state.question,
                        generatedAnswer = result,
                    )
                )
            } catch (e: Exception) {
                _uiState.update { it.copy(error = e.message, isLoading = false) }
            }
        }
    }

    fun deleteHistory(id: Long) = viewModelScope.launch { solverDao.deleteById(id) }

    private fun buildAiPrompt(state: SolverUiState): String = buildString {
        when (state.problemType) {
            SolverTemplateEngine.ProblemType.MATH_WORD_PROBLEM ->
                appendLine("Solve this math word problem step by step:")
            SolverTemplateEngine.ProblemType.SHORT_ANSWER ->
                appendLine("Answer this question concisely:")
            SolverTemplateEngine.ProblemType.ESSAY_OUTLINE ->
                appendLine("Create a detailed essay outline for:")
        }
        appendLine(state.question)
    }
}
