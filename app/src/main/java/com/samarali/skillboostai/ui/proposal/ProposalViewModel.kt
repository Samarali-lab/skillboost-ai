package com.samarali.skillboostai.ui.proposal

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.samarali.skillboostai.data.datastore.AppSettings
import com.samarali.skillboostai.data.db.dao.ProposalDao
import com.samarali.skillboostai.data.db.entities.ProposalEntity
import com.samarali.skillboostai.domain.llm.LocalLlmEngine
import com.samarali.skillboostai.domain.templates.ProposalTemplateEngine
import com.samarali.skillboostai.ui.components.GenerationMode
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ProposalUiState(
    val clientName: String = "",
    val projectSummary: String = "",
    val deliverables: String = "",
    val timeline: String = "",
    val budget: String = "",
    val tone: ProposalTemplateEngine.Tone = ProposalTemplateEngine.Tone.PROFESSIONAL,
    val output: String = "",
    val isLoading: Boolean = false,
    val selectedMode: GenerationMode = GenerationMode.TEMPLATES,
    val aiEnabled: Boolean = false,
    val error: String? = null,
)

class ProposalViewModel(
    private val proposalDao: ProposalDao,
    private val templateEngine: ProposalTemplateEngine,
    private val llmEngine: LocalLlmEngine,
    private val appSettings: AppSettings,
) : ViewModel() {

    private val _uiState = MutableStateFlow(ProposalUiState())
    val uiState: StateFlow<ProposalUiState> = _uiState.asStateFlow()

    val history = proposalDao.getAll()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    init {
        viewModelScope.launch {
            appSettings.aiEnabled.collect { enabled ->
                _uiState.update { it.copy(aiEnabled = enabled) }
            }
        }
    }

    fun update(block: ProposalUiState.() -> ProposalUiState) = _uiState.update(block)

    fun setMode(mode: GenerationMode) = _uiState.update { it.copy(selectedMode = mode) }

    fun generate() {
        val state = _uiState.value
        _uiState.update { it.copy(isLoading = true, error = null) }
        viewModelScope.launch {
            try {
                val result = when (state.selectedMode) {
                    GenerationMode.TEMPLATES -> {
                        templateEngine.generate(
                            ProposalTemplateEngine.ProposalInput(
                                clientName = state.clientName,
                                projectSummary = state.projectSummary,
                                deliverables = state.deliverables,
                                timeline = state.timeline,
                                budget = state.budget,
                                tone = state.tone,
                            )
                        )
                    }
                    GenerationMode.AI -> {
                        llmEngine.generate(buildAiPrompt(state))
                    }
                }
                _uiState.update { it.copy(output = result, isLoading = false) }
                // Auto-save to history
                proposalDao.insert(
                    ProposalEntity(
                        clientName = state.clientName,
                        projectSummary = state.projectSummary,
                        deliverables = state.deliverables,
                        timeline = state.timeline,
                        budget = state.budget,
                        tone = state.tone.name,
                        generatedText = result,
                    )
                )
            } catch (e: Exception) {
                _uiState.update { it.copy(error = e.message, isLoading = false) }
            }
        }
    }

    fun deleteHistory(id: Long) = viewModelScope.launch { proposalDao.deleteById(id) }

    private fun buildAiPrompt(state: ProposalUiState): String = buildString {
        appendLine("Write a professional freelance proposal with ${state.tone.name.lowercase()} tone:")
        if (state.clientName.isNotBlank()) appendLine("Client: ${state.clientName}")
        if (state.projectSummary.isNotBlank()) appendLine("Project: ${state.projectSummary}")
        if (state.deliverables.isNotBlank()) appendLine("Deliverables: ${state.deliverables}")
        if (state.timeline.isNotBlank()) appendLine("Timeline: ${state.timeline}")
        if (state.budget.isNotBlank()) appendLine("Budget: ${state.budget}")
    }
}
