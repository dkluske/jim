package net.jim.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import cafe.adriel.lyricist.LocalStrings
import net.jim.components.utils.ListWrapper
import net.jim.data.models.Identifier
import net.jim.data.models.JsonExerciseType
import net.jim.theme.current
import kotlin.uuid.Uuid

data class WorkoutWidgetPlan(
    val id: Uuid,
    val name: String,
    val isDefault: Boolean,
    val primaryMuscles: List<JsonExerciseType.MuscleEnum>
)

@Composable
fun WorkoutPlansWidget(
    plans: List<WorkoutWidgetPlan>,
    onClick: (Identifier) -> Unit,
    onStart: (Identifier) -> Unit
) {
    if (plans.isEmpty()) {
        Card {
            ListWrapper(
                list = plans,
                wrap = 3,
                onEmpty = {
                    Text(
                        text = LocalStrings.current.noPlansCreateOne,
                        style = MaterialTheme.typography.bodyLarge
                    )
                },
                onShowMore = {
                    Button(
                        onClick = {
                            // TODO: navigate to listview
                        }
                    ) {
                        Text(
                            text = LocalStrings.current.showMore,
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }
            ) { plan ->
                ListItem(
                    colors = ListItemDefaults.colors().copy(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerHighest
                    ),
                    headlineContent = {
                        Text(
                            text = plan.name,
                            style = MaterialTheme.typography.titleMedium
                        )
                    },
                    trailingContent = {
                        IconButton(
                            onClick = {
                                onStart(
                                    Identifier(plan.id, plan.name)
                                )
                            },
                        ) {
                            Icon(imageVector = Icons.Default.PlayArrow, contentDescription = "start workout")
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                        .clickable {
                            onClick(
                                Identifier(plan.id, plan.name)
                            )
                        }
                )
            }
        }
    } else {
        Row(
        ) {
            plans.forEach { plan ->
                Column(
                    modifier = Modifier.padding(MaterialTheme.current.spacing.sm)
                ) {
                    Card {
                        ListItem(
                            headlineContent = {
                                Column(modifier = Modifier.fillMaxWidth()) {
                                    Row(
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Column {
                                            Text(
                                                text = plan.name,
                                                color = MaterialTheme.colorScheme.onBackground,
                                                style = MaterialTheme.typography.titleMedium,
                                                modifier = Modifier.clickable {
                                                    onClick(
                                                        Identifier(plan.id, plan.name)
                                                    )
                                                }
                                            )
                                        }
                                    }
                                    Row {
                                        Text(
                                            text = plan.primaryMuscles.joinToString(),
                                            color = MaterialTheme.colorScheme.onSecondary,
                                            style = MaterialTheme.typography.bodySmall
                                        )
                                    }
                                }
                            },
                            trailingContent = {
                                if (plan.isDefault) {
                                    Column(
                                        verticalArrangement = Arrangement.Top
                                    ) {
                                        Text(
                                            text = LocalStrings.current.defaultTag,
                                            color = MaterialTheme.colorScheme.primary,
                                            style = MaterialTheme.typography.labelSmall
                                        )
                                    }
                                }
                            },
                            supportingContent = {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.End,
                                ) {
                                    Button(
                                        onClick = { onStart(plan.let { Identifier(it.id, it.name) }) },
                                        colors = ButtonDefaults.textButtonColors(
                                            contentColor = MaterialTheme.colorScheme.onPrimary,
                                            containerColor = MaterialTheme.colorScheme.primary
                                        ),
                                        modifier = Modifier.padding(MaterialTheme.current.spacing.sm),
                                        shape = MaterialTheme.current.extraShapes.compact
                                    ) {
                                        Text(
                                            text = LocalStrings.current.startButton,
                                            color = MaterialTheme.colorScheme.onPrimary,
                                            style = MaterialTheme.typography.labelLarge
                                        )
                                    }
                                }
                            },
                            colors = ListItemDefaults.colors(
                                containerColor = MaterialTheme.colorScheme.surfaceContainerHighest
                            ),
                            modifier = Modifier.fillMaxWidth(0.7f)
                        )
                    }
                }
            }
        }
    }
}
