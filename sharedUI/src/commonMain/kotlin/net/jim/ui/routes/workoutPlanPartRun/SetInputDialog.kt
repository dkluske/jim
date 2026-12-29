package net.jim.ui.routes.workoutPlanPartRun

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import cafe.adriel.lyricist.LocalStrings
import net.jim.theme.current

@Composable
fun SetInputDialog(
    title: String,
    value: String,
    isWeight: Boolean,
    onValueChange: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val focusRequester = remember { FocusRequester() }
    LaunchedEffect(Unit) { focusRequester.requestFocus() }
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background
        ) {
            Column(
                modifier = Modifier.fillMaxSize()
                    .padding(horizontal = MaterialTheme.current.spacing.screenHorizontal)
                    .padding(top = MaterialTheme.current.spacing.md, bottom = MaterialTheme.current.spacing.xl)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    TextButton(onClick = onDismiss) {
                        Text("×", style = MaterialTheme.typography.headlineSmall)
                    }
                    Text(title, style = MaterialTheme.typography.titleLarge)
                    TextButton(onClick = onDismiss) { Text(LocalStrings.current.save) }
                }
                Spacer(Modifier.height(MaterialTheme.current.spacing.xxxl))
                Text(
                    title,
                    modifier = Modifier.fillMaxWidth(),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.titleSmall,
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center
                )
                Spacer(Modifier.height(MaterialTheme.current.spacing.md))
                BasicTextField(
                    value = value,
                    onValueChange = onValueChange,
                    modifier = Modifier.fillMaxWidth()
                        .focusRequester(focusRequester)
                        .background(MaterialTheme.colorScheme.surfaceContainerLow, MaterialTheme.shapes.small)
                        .border(
                            MaterialTheme.current.sizes.borderWidth,
                            MaterialTheme.current.extendedColors.activeFieldOutline,
                            MaterialTheme.shapes.small
                        )
                        .padding(vertical = MaterialTheme.current.spacing.xl),
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = if (isWeight) KeyboardType.Decimal else KeyboardType.Number,
                        imeAction = ImeAction.Done
                    ),
                    textStyle = MaterialTheme.typography.displaySmall.copy(
                        color = MaterialTheme.colorScheme.onSurface,
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center
                    ),
                    decorationBox = { innerTextField ->
                        Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                            if (value.isBlank()) {
                                Text("—", color = MaterialTheme.current.extendedColors.inactiveValue)
                            }
                            innerTextField()
                        }
                    }
                )
                Spacer(Modifier.weight(1f))
                val keypadRows = listOf(
                    listOf("1", "2", "3"),
                    listOf("4", "5", "6"),
                    listOf("7", "8", "9"),
                    listOf("DEL", "0", if (isWeight) "." else "C")
                )
                Column(verticalArrangement = Arrangement.spacedBy(MaterialTheme.current.spacing.sm)) {
                    keypadRows.forEach { row ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(MaterialTheme.current.spacing.sm)
                        ) {
                            row.forEach { key ->
                                Button(
                                    onClick = {
                                        onValueChange(
                                            when (key) {
                                                "DEL" -> value.dropLast(1)
                                                "C" -> ""
                                                "." -> if ('.' in value || ',' in value) value else value + "."
                                                else -> value + key
                                            }
                                        )
                                    },
                                    modifier = Modifier.weight(1f).height(MaterialTheme.current.sizes.stepperButton),
                                    shape = MaterialTheme.shapes.small,
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                                        contentColor = MaterialTheme.colorScheme.onSurface
                                    )
                                ) {
                                    Text(
                                        key,
                                        style = if (key.length == 1) MaterialTheme.typography.titleLarge
                                        else MaterialTheme.typography.labelLarge
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

