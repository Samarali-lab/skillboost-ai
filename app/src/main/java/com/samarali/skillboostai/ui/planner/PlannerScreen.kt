package com.samarali.skillboostai.ui.planner

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.samarali.skillboostai.R
import com.samarali.skillboostai.domain.templates.PlannerTemplateEngine
import com.samarali.skillboostai.ui.components.AiDisabledCard
import com.samarali.skillboostai.ui.components.EmptyOutputCard
import com.samarali.skillboostai.ui.components.GenerateButton
import com.samarali.skillboostai.ui.components.GenerationMode
import com.samarali.skillboostai.ui.components.ModeSelector
import com.samarali.skillboostai.ui.components.OutputCard
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlannerScreen(
    viewModel: PlannerViewModel,
    onNavigateToSettings: () -> Unit,
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    Scaffold(
        topBar = { TopAppBar(title = { Text("Study Planner") }) },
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
                    value = state.subjects,
                    onValueChange = { viewModel.update { copy(subjects = it) } },
                    label = { Text("Subjects (comma-separated)") },
                    minLines = 2,
                )
                OutlinedTextField(
                    value = state.hoursPerWeek,
                    onValueChange = { viewModel.update { copy(hoursPerWeek = it) } },
                    label = { Text("Study hours per week") },
                    singleLine = true,
                )
                OutlinedTextField(
                    value = state.targetDate,
                    onValueChange = { viewModel.update { copy(targetDate = it) } },
                    label = { Text("Target date (yyyy-MM-dd)") },
                    singleLine = true,
                )

                Text(
                    text = "Difficulty",
                    style = MaterialTheme.typography.labelMedium,
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    PlannerTemplateEngine.Difficulty.values().forEach { d ->
                        FilterChip(
                            selected = state.difficulty == d,
                            onClick = { viewModel.update { copy(difficulty = d) } },
                            label = { Text(d.name.lowercase().replaceFirstChar { it.uppercase() }) },
                        )
                    }
                }

                GenerateButton(onClick = viewModel::generate, isLoading = state.isLoading)

                if (state.output.isNotBlank()) {
                    OutputCard(
                        output = state.output,
                        onCopy = {
                            copyToClipboard(context, state.output)
                            scope.launch {
                                snackbarHostState.showSnackbar(context.getString(R.string.copied_to_clipboard))
                            }
                        },
                        onShare = { shareText(context, state.output) },
                    )
                } else if (!state.isLoading) {
                    EmptyOutputCard()
                }

                state.error?.let {
                    Text(text = it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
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
