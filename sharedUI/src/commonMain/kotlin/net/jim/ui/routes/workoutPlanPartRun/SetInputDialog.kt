package net.jim.ui.routes.workoutPlanPartRun

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.input.key.Key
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
    val draftValue = remember(value, isWeight) {
        mutableStateOf(if (isWeight) value.trimWeightZeros() else value)
    }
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
                    IconButton(onClick = onDismiss) {
                        Icon(
                            imageVector = Icons.Filled.Close,
                            contentDescription = LocalStrings.current.cancel,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Text(title, style = MaterialTheme.typography.titleLarge)
                    Button(
                        onClick = {
                            onValueChange(draftValue.value)
                            onDismiss()
                        },
                        shape = MaterialTheme.shapes.large,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.background
                        ),
                        contentPadding = PaddingValues(
                            horizontal = MaterialTheme.current.spacing.cardPadding,
                            vertical = MaterialTheme.current.spacing.buttonInset
                        )
                    ) {
                        Text(LocalStrings.current.save, fontWeight = androidx.compose.ui.text.font.FontWeight.SemiBold)
                    }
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
                    value = draftValue.value,
                    onValueChange = { draftValue.value = it },
                    modifier = Modifier.fillMaxWidth()
                        .focusRequester(focusRequester)
                        .background(MaterialTheme.colorScheme.surfaceContainerLow, MaterialTheme.shapes.small)
                        .border(
                            MaterialTheme.current.sizes.borderWidth,
                            MaterialTheme.colorScheme.primary,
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
                            if (draftValue.value.isBlank()) {
                                Text("—", color = MaterialTheme.current.extendedColors.inactiveValue)
                            }
                            innerTextField()
                        }
                    }
                )
                Spacer(Modifier.height(MaterialTheme.current.spacing.md))
                val adjustments = if (isWeight) {
                    listOf("-1" to -1.0, "-0.5" to -0.5, "+0.5" to 0.5, "+1" to 1.0)
                } else {
                    listOf("-1" to -1.0, "+1" to 1.0)
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(MaterialTheme.current.spacing.sm)
                ) {
                    adjustments.forEach { (label, amount) ->
                        Button(
                            onClick = {
                                val current = draftValue.value.replace(',', '.').toDoubleOrNull() ?: 0.0
                                val adjusted = (current + amount).coerceAtLeast(0.0)
                                val result = if (isWeight) {
                                    val rounded = (adjusted * 100).toInt() / 100.0
                                    rounded.toString().removeSuffix(".0")
                                } else {
                                    adjusted.toInt().toString()
                                }
                                draftValue.value = result
                            },
                            modifier = Modifier.weight(1f).height(MaterialTheme.current.sizes.stepperButton),
                            shape = MaterialTheme.shapes.small,
                            contentPadding = PaddingValues(
                                horizontal = MaterialTheme.current.spacing.xs,
                                vertical = MaterialTheme.current.spacing.buttonInset
                            ),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                                contentColor = MaterialTheme.colorScheme.onSurface
                            )
                        ) {
                            Text(label, style = MaterialTheme.typography.labelLarge, maxLines = 1)
                        }
                    }
                }
                Spacer(Modifier.weight(1f))
                val keypadRows = listOf(
                    listOf(Key.One, Key.Two, Key.Three),
                    listOf(Key.Four, Key.Five, Key.Six),
                    listOf(Key.Seven, Key.Eight, Key.Nine),
                    listOf(if (isWeight) Key.Comma else null, Key.Zero, Key.Backspace)
                )
                Column(verticalArrangement = Arrangement.spacedBy(MaterialTheme.current.spacing.sm)) {
                    keypadRows.forEach { row ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(MaterialTheme.current.spacing.sm)
                        ) {
                            row.forEach { key ->
                                val label = when (key) {
                                    Key.One -> "1"
                                    Key.Two -> "2"
                                    Key.Three -> "3"
                                    Key.Four -> "4"
                                    Key.Five -> "5"
                                    Key.Six -> "6"
                                    Key.Seven -> "7"
                                    Key.Eight -> "8"
                                    Key.Nine -> "9"
                                    Key.Zero -> "0"
                                    Key.Comma -> ","
                                    Key.Backspace -> "<"
                                    else -> ""
                                }
                                if (key == null) {
                                    Spacer(
                                        Modifier.weight(1f).height(MaterialTheme.current.sizes.stepperButton)
                                    )
                                } else {
                                    Button(
                                        onClick = {
                                            draftValue.value = when (key) {
                                                Key.Backspace -> draftValue.value.dropLast(1)
                                                Key.Comma -> if ('.' in draftValue.value || ',' in draftValue.value) {
                                                    draftValue.value
                                                } else {
                                                    draftValue.value + "."
                                                }

                                                else -> draftValue.value + label
                                            }
                                        },
                                        modifier = Modifier.weight(1f)
                                            .height(MaterialTheme.current.sizes.stepperButton),
                                        shape = MaterialTheme.shapes.small,
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                                            contentColor = MaterialTheme.colorScheme.onSurface
                                        )
                                    ) {
                                        Text(
                                            label,
                                            style = if (label.length == 1) MaterialTheme.typography.titleLarge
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
}

private fun String.trimWeightZeros(): String {
    if (isBlank() || ('.' !in this && ',' !in this)) return this
    return trimEnd('0').trimEnd('.', ',').ifEmpty { "0" }
}

