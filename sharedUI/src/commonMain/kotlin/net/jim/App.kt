package net.jim

import androidx.compose.animation.Crossfade
import androidx.compose.runtime.*
import cafe.adriel.lyricist.ProvideStrings
import cafe.adriel.lyricist.rememberStrings
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import net.jim.data.DatabaseDriverManager
import net.jim.data.JimDatabaseManager
import net.jim.data.TableHolder
import net.jim.data.models.JsonExerciseChangeset
import net.jim.data.table.JsonExerciseTable
import net.jim.theme.AppTheme
import net.jim.ui.HomeRoute
import net.jim.ui.Route
import net.jim.ui.navigation.NavStack
import net.jim.ui.navigation.NavigationRoot
import net.jim.ui.splash.SplashScreen

@Composable
fun App(
    databaseDriverManager: DatabaseDriverManager
) {
    val lyricist = rememberStrings()
    ProvideStrings(lyricist) {
        AppTheme {
            var tableHolder by remember {
                mutableStateOf<TableHolder?>(null)
            }

            val backStack = remember { mutableStateOf(NavStack<Route>(HomeRoute)) }

            val root = remember {
                Root(
                    navStack = backStack
                )
            }
            Crossfade(targetState = tableHolder, label = "app startup") { readyTableHolder ->
                if (readyTableHolder != null) {
                    NavigationRoot(
                        root = root,
                        tableHolder = readyTableHolder
                    )
                } else {
                    SplashScreen()
                }
            }

            LaunchedEffect(Unit) {
                tableHolder = withContext(Dispatchers.Default) {
                    val database = JimDatabaseManager.createDatabase(databaseDriverManager)
                    val initializedTableHolder = TableHolder(database)
                    loadMissingRevisions(initializedTableHolder.jsonExerciseTable)
                    initializedTableHolder
                }
            }
        }
    }
}

private suspend fun loadMissingRevisions(jsonExerciseTable: JsonExerciseTable) {
    ((jsonExerciseTable.getMaxStoredRevision() + 1)..jsonExerciseTable.MAX_REVISION).forEach { revision ->
        val bytes = jim.sharedui.generated.resources.Res.readBytes("files/exercises/exercises_$revision.json")
        JimDatabaseManager.json.decodeFromString<JsonExerciseChangeset>(bytes.decodeToString()).let {
            it.exercises.forEach { exercise ->
                when (it.dbOperationType) {
                    JsonExerciseChangeset.DBOperationType.INSERT -> jsonExerciseTable.save(entity = exercise)
                    JsonExerciseChangeset.DBOperationType.UPDATE -> jsonExerciseTable.update(
                        id = exercise.id,
                        entity = exercise
                    )

                    JsonExerciseChangeset.DBOperationType.DELETE -> jsonExerciseTable.delete(id = exercise.id)
                }
            }
        }
    }
}
