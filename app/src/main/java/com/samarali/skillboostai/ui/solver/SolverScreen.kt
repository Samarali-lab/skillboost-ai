package com.samarali.skillboostai.ui.solver

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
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
import com.samarali.skillboostai.domain.templates.SolverTemplateEngine
import com.samarali.skillboostai.ui.components.AiDisabledCard
import com.samarali.skillboostai.ui.components.EmptyOutputCard
import com.samarali.skillboostai.ui.components.GenerateButton
import com.samarali.skillboostai.ui.components.GenerationMode
import com.samarali.skillboostai.ui.components.ModeSelector
import com.samarali.skillboostai.ui.components.OutputCard
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SolverScreen(
    viewModel: SolverViewModel,
    onNavigateToSettings: () -> Unit,
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    val problemTypes = SolverTemplateEngine.ProblemType.values()
    val problemTypeLabels = mapOf(
        SolverTemplateEngine.ProblemType.MATH_WORD_PROBLEM to "Math",
        SolverTemplateEngine.ProblemType.SHORT_ANSWER to "Short Answer",
        SolverTemplateEngine.ProblemType.ESSAY_OUTLINE to "Essay",
    )

    Scaffold(
        topBar = { TopAppBar(title = { Text("Homework Solver") }) },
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
                Text(text = "Problem Type", style = MaterialTheme.typography.labelMedium)

                SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                    problemTypes.forEachIndexed { index, type ->
                        SegmentedButton(
                            shape = SegmentedButtonDefaults.itemShape(index = index, count = problemTypes.size),
                            onClick = { viewModel.update { copy(problemType = type) } },
                            selected = state.problemType == type,
                            label = { Text(problemTypeLabels[type] ?: type.name) },
                        )
                    }
                }

                OutlinedTextField(
                    value = state.question,
                    onValueChange = { viewModel.update { copy(question = it) } },
                    label = { Text("Enter your question or problem") },
                    minLines = 3,
                    maxLines = 8,
                    modifier = Modifier.fillMaxWidth(),
                )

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
