package com.samarali.skillboostai.ui.resume

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.History
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.samarali.skillboostai.R
import com.samarali.skillboostai.ui.components.AiDisabledCard
import com.samarali.skillboostai.ui.components.EmptyOutputCard
import com.samarali.skillboostai.ui.components.GenerateButton
import com.samarali.skillboostai.ui.components.GenerationMode
import com.samarali.skillboostai.ui.components.ModeSelector
import com.samarali.skillboostai.ui.components.OutputCard
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ResumeScreen(
    viewModel: ResumeViewModel,
    onNavigateToSettings: () -> Unit,
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    var showHistory by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Resume Builder") },
                actions = {
                    IconButton(onClick = { showHistory = !showHistory }) {
                        Icon(Icons.Filled.History, contentDescription = "History")
                    }
                }
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Spacer(Modifier.height(4.dp))

            ModeSelector(
                selectedMode = state.selectedMode,
                onModeSelected = viewModel::setMode,
            )

            if (state.selectedMode == GenerationMode.AI && !state.aiEnabled) {
                AiDisabledCard(onGoToSettings = onNavigateToSettings)
            } else {
                OutlinedTextField(
                    value = state.name,
                    onValueChange = { viewModel.update { copy(name = it) } },
                    label = { Text("Full Name") },
                    singleLine = true,
                )
                OutlinedTextField(
                    value = state.role,
                    onValueChange = { viewModel.update { copy(role = it) } },
                    label = { Text("Professional Role / Title") },
                    singleLine = true,
                )
                OutlinedTextField(
                    value = state.summary,
                    onValueChange = { viewModel.update { copy(summary = it) } },
                    label = { Text("Professional Summary") },
                    minLines = 2,
                    maxLines = 4,
                )
                OutlinedTextField(
                    value = state.skills,
                    onValueChange = { viewModel.update { copy(skills = it) } },
                    label = { Text("Skills (comma-separated)") },
                    minLines = 2,
                )
                OutlinedTextField(
                    value = state.experience,
                    onValueChange = { viewModel.update { copy(experience = it) } },
                    label = { Text("Work Experience") },
                    minLines = 3,
                )
                OutlinedTextField(
                    value = state.projects,
                    onValueChange = { viewModel.update { copy(projects = it) } },
                    label = { Text("Projects") },
                    minLines = 2,
                )

                GenerateButton(
                    onClick = viewModel::generate,
                    isLoading = state.isLoading,
                )

                if (state.output.isNotBlank()) {
                    OutputCard(
                        output = state.output,
                        onCopy = {
                            copyToClipboard(context, state.output)
                            scope.launch { snackbarHostState.showSnackbar(context.getString(R.string.copied_to_clipboard)) }
                        },
                        onShare = { shareText(context, state.output) },
                    )
                } else if (!state.isLoading) {
                    EmptyOutputCard()
                }

                state.error?.let {
                    Text(
                        text = it,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall,
                    )
                }
            }

            Spacer(Modifier.height(16.dp))
        }
    }
}

private fun copyToClipboard(context: Context, text: String) {
    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
    clipboard.setPrimaryClip(ClipData.newPlainText("SkillBoost Output", text))
}

private fun shareText(context: Context, text: String) {
    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_TEXT, text)
    }
    context.startActivity(Intent.createChooser(intent, "Share via"))
}
