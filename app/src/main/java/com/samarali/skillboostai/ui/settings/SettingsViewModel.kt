package com.samarali.skillboostai.ui.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.samarali.skillboostai.data.datastore.AppSettings
import com.samarali.skillboostai.ui.theme.AppTheme
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class SettingsUiState(
    val theme: AppTheme = AppTheme.SYSTEM,
    val aiEnabled: Boolean = false,
    val modelPath: String = "",
    val defaultModeIsAi: Boolean = false,
)

class SettingsViewModel(private val appSettings: AppSettings) : ViewModel() {

    private val _uiState = MutableStateFlow(SettingsUiState())
    val uiState: StateFlow<SettingsUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            appSettings.theme.collect { theme ->
                _uiState.update { it.copy(theme = theme) }
            }
        }
        viewModelScope.launch {
            appSettings.aiEnabled.collect { enabled ->
                _uiState.update { it.copy(aiEnabled = enabled) }
            }
        }
        viewModelScope.launch {
            appSettings.modelPath.collect { path ->
                _uiState.update { it.copy(modelPath = path) }
            }
        }
        viewModelScope.launch {
            appSettings.defaultModeIsAi.collect { isAi ->
                _uiState.update { it.copy(defaultModeIsAi = isAi) }
            }
        }
    }

    fun setTheme(theme: AppTheme) = viewModelScope.launch { appSettings.setTheme(theme) }

    fun setAiEnabled(enabled: Boolean) = viewModelScope.launch { appSettings.setAiEnabled(enabled) }

    fun setModelPath(path: String) {
        _uiState.update { it.copy(modelPath = path) }
        viewModelScope.launch { appSettings.setModelPath(path) }
    }

    fun setDefaultModeIsAi(isAi: Boolean) = viewModelScope.launch { appSettings.setDefaultModeIsAi(isAi) }
}
