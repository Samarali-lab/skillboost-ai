package com.samarali.skillboostai.ui.components

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.samarali.skillboostai.R

enum class GenerationMode { TEMPLATES, AI }

@Composable
fun ModeSelector(
    selectedMode: GenerationMode,
    onModeSelected: (GenerationMode) -> Unit,
    modifier: Modifier = Modifier,
) {
    SingleChoiceSegmentedButtonRow(modifier = modifier.fillMaxWidth()) {
        SegmentedButton(
            shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2),
            onClick = { onModeSelected(GenerationMode.TEMPLATES) },
            selected = selectedMode == GenerationMode.TEMPLATES,
            label = { Text(stringResource(R.string.mode_templates)) },
        )
        SegmentedButton(
            shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2),
            onClick = { onModeSelected(GenerationMode.AI) },
            selected = selectedMode == GenerationMode.AI,
            label = { Text(stringResource(R.string.mode_ai)) },
        )
    }
}
