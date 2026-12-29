package net.jim.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import cafe.adriel.lyricist.LocalStrings
import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.LocalDate
import net.jim.theme.current

data class CalendarWidgetEntry(
    val date: LocalDate,
    val hasWorkedOut: Boolean
)

@Composable
fun CalendarWidget(
    dates: List<CalendarWidgetEntry>
) {
    LazyRow(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        items(dates) { date ->
            CalendarWidgetEntry(value = date)
        }
    }
}

@Composable
private fun CalendarWidgetEntry(
    value: CalendarWidgetEntry
) {
    val date = value.date
    Column(
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.background(
            color = if (value.hasWorkedOut) {
                MaterialTheme.colorScheme.primary
            } else {
                Color.Transparent
            },
            shape = MaterialTheme.current.extraShapes.compact
        ).padding(start = MaterialTheme.current.spacing.md, end = MaterialTheme.current.spacing.md)
    ) {
        Row(
            modifier = Modifier.padding(top = 0.dp, bottom = MaterialTheme.current.spacing.sm),
        ) {
            Text(
                text = date.dayOfWeek.toAbbreviatedString(),
                style = MaterialTheme.typography.titleSmall,
                color = if (value.hasWorkedOut) {
                    MaterialTheme.colorScheme.onPrimary
                } else {
                    MaterialTheme.colorScheme.onBackground
                }
            )
        }
        Row(
            modifier = Modifier.padding(top = MaterialTheme.current.spacing.sm, bottom = 0.dp),
        ) {
            Text(
                text = date.day.toString(),
                style = MaterialTheme.typography.titleMedium,
                color = if (value.hasWorkedOut) {
                    MaterialTheme.colorScheme.onPrimary
                } else {
                    MaterialTheme.colorScheme.onBackground
                }
            )
        }
    }
}

@Composable
private fun DayOfWeek.toAbbreviatedString(): String {
    return when (this) {
        DayOfWeek.MONDAY -> LocalStrings.current.mondayAbbreviated
        DayOfWeek.TUESDAY -> LocalStrings.current.tuesdayAbbreviated
        DayOfWeek.WEDNESDAY -> LocalStrings.current.wednesdayAbbreviated
        DayOfWeek.THURSDAY -> LocalStrings.current.thursdayAbbreviated
        DayOfWeek.FRIDAY -> LocalStrings.current.fridayAbbreviated
        DayOfWeek.SATURDAY -> LocalStrings.current.saturdayAbbreviated
        DayOfWeek.SUNDAY -> LocalStrings.current.sundayAbbreviated
    }
}
