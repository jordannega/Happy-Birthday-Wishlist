package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.Birthday
import com.example.data.BirthdayUtils
import com.example.ui.components.CountdownBadge
import com.example.ui.components.SectionHeader
import com.example.ui.components.WaxSealAvatar
import com.example.ui.theme.FrauncesFontFamily
import com.example.ui.theme.toPalette

@Composable
fun CalendarScreen(
    birthdays: List<Birthday>,
    onOpenBirthday: (Birthday) -> Unit,
    onAddBirthday: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val isDark = isSystemInDarkTheme()
    val currentMonth = BirthdayUtils.currentMonth()
    val currentDay = BirthdayUtils.currentDay()
    val currentYear = BirthdayUtils.currentYear()

    var selectedMonth by remember { mutableIntStateOf(currentMonth) }
    val monthBirthdays = remember(birthdays, selectedMonth) {
        birthdays
            .filter { it.month.toInt() == selectedMonth }
            .sortedBy { it.day }
    }
    val dayMap = remember(monthBirthdays) {
        monthBirthdays.groupBy { it.day.toInt() }
    }

    val daysInMonth = remember(selectedMonth, currentYear) {
        BirthdayUtils.daysInMonth(selectedMonth, currentYear)
    }
    val leadingBlanks = remember(selectedMonth, currentYear) {
        BirthdayUtils.firstDayOfWeekOffset(selectedMonth, currentYear)
    }

    val totalCells = leadingBlanks + daysInMonth
    val rows = (totalCells + 6) / 7

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 104.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "Birthday Calendar",
                    style = MaterialTheme.typography.displayMedium,
                    color = MaterialTheme.colorScheme.onBackground,
                )
                Text(
                    text = "$currentYear · ${BirthdayUtils.birthstone(selectedMonth)} month",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        // Month selector chips
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                (1..12).forEach { m ->
                    val count = birthdays.count { it.month.toInt() == m }
                    FilterChip(
                        selected = selectedMonth == m,
                        onClick = { selectedMonth = m },
                        label = {
                            Text(
                                text = if (count > 0) "${BirthdayUtils.shortMonthName(m)} ($count)"
                                else BirthdayUtils.shortMonthName(m)
                            )
                        },
                        shape = RoundedCornerShape(50),
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer,
                        ),
                    )
                }
            }
        }

        // Visual month grid
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                tonalElevation = 1.dp,
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = BirthdayUtils.monthName(selectedMonth),
                            style = MaterialTheme.typography.headlineSmall,
                        )
                        Text(
                            text = "${monthBirthdays.size} celebration${if (monthBirthdays.size == 1) "" else "s"}",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary,
                        )
                    }

                    Row(modifier = Modifier.fillMaxWidth()) {
                        listOf("S", "M", "T", "W", "T", "F", "S").forEach { dayLabel ->
                            Text(
                                text = dayLabel,
                                modifier = Modifier.weight(1f),
                                textAlign = TextAlign.Center,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }

                    for (r in 0 until rows) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            for (c in 0 until 7) {
                                val cellIndex = r * 7 + c
                                val dayNum = cellIndex - leadingBlanks + 1
                                if (dayNum !in 1..daysInMonth) {
                                    Spacer(modifier = Modifier.weight(1f).aspectRatio(1f))
                                } else {
                                    val hits = dayMap[dayNum].orEmpty()
                                    val isToday = selectedMonth == currentMonth && dayNum == currentDay
                                    val primaryHit = hits.firstOrNull()
                                    val hitPalette = primaryHit?.accentThemeEnum?.toPalette(isDark)

                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .aspectRatio(1f)
                                            .clip(RoundedCornerShape(14.dp))
                                            .background(
                                                when {
                                                    hitPalette != null -> hitPalette.softBadge
                                                    isToday -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
                                                    else -> MaterialTheme.colorScheme.surfaceContainerLow
                                                }
                                            )
                                            .clickable(enabled = primaryHit != null) {
                                                if (primaryHit != null) onOpenBirthday(primaryHit)
                                            },
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Column(
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            verticalArrangement = Arrangement.Center,
                                        ) {
                                            Text(
                                                text = dayNum.toString(),
                                                style = MaterialTheme.typography.labelMedium.copy(
                                                    fontFamily = if (hitPalette != null) FrauncesFontFamily else MaterialTheme.typography.labelMedium.fontFamily,
                                                    fontWeight = if (hitPalette != null || isToday) FontWeight.Bold else FontWeight.Medium,
                                                ),
                                                color = when {
                                                    hitPalette != null -> hitPalette.accent
                                                    isToday -> MaterialTheme.colorScheme.primary
                                                    else -> MaterialTheme.colorScheme.onSurface
                                                },
                                            )
                                            if (hits.isNotEmpty()) {
                                                Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                                                    hits.take(3).forEach { person ->
                                                        Box(
                                                            modifier = Modifier
                                                                .size(5.dp)
                                                                .clip(CircleShape)
                                                                .background(person.accentThemeEnum.toPalette(isDark).accent)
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
            }
        }

        item {
            SectionHeader(
                title = "${BirthdayUtils.monthName(selectedMonth)} Celebrations",
                subtitle = if (monthBirthdays.isEmpty()) "No dates saved in this month yet" else "${monthBirthdays.size} upcoming",
            )
        }

        if (monthBirthdays.isEmpty()) {
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(22.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Text(
                            text = "A calm month — nobody's birthday is saved in ${BirthdayUtils.monthName(selectedMonth)} yet.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center,
                        )
                        OutlinedButton(onClick = onAddBirthday, shape = RoundedCornerShape(50)) {
                            Icon(Icons.Rounded.Add, contentDescription = null)
                            Spacer(Modifier.size(6.dp))
                            Text("Add a Birthday")
                        }
                    }
                }
            }
        } else {
            items(monthBirthdays, key = { it.id }) { birthday ->
                val age = BirthdayUtils.turningAge(birthday.month.toInt(), birthday.day.toInt(), birthday.birthYear)
                val days = BirthdayUtils.daysUntil(birthday.month.toInt(), birthday.day.toInt())
                val zodiac = BirthdayUtils.zodiacSign(birthday.month.toInt(), birthday.day.toInt())
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onOpenBirthday(birthday) },
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        WaxSealAvatar(birthday.name, birthday.accentThemeEnum, size = 46.dp)
                        Column(modifier = Modifier.weight(1f)) {
                            Text(birthday.name, style = MaterialTheme.typography.titleMedium)
                            Text(
                                text = buildString {
                                    append("${BirthdayUtils.monthName(birthday.month.toInt())} ${birthday.day}")
                                    if (age != null) append(" · Turns $age")
                                    append(" · $zodiac")
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        CountdownBadge(daysUntil = days, accentTheme = birthday.accentThemeEnum)
                    }
                }
            }
        }

        item {
            Spacer(Modifier.height(4.dp))
            SectionHeader(title = "Year-at-a-Glance", subtitle = "Tap any month to jump")
        }

        item {
            val months = (1..12).chunked(3)
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                months.forEach { rowMonths ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        rowMonths.forEach { m ->
                            val count = birthdays.count { it.month.toInt() == m }
                            Surface(
                                modifier = Modifier
                                    .weight(1f)
                                    .clickable { selectedMonth = m },
                                shape = RoundedCornerShape(16.dp),
                                color = if (m == selectedMonth) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface,
                                border = BorderStroke(
                                    1.dp,
                                    if (m == selectedMonth) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
                                ),
                            ) {
                                Column(
                                    modifier = Modifier.padding(vertical = 10.dp, horizontal = 10.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                ) {
                                    Text(
                                        text = BirthdayUtils.shortMonthName(m),
                                        style = MaterialTheme.typography.titleSmall,
                                    )
                                    Text(
                                        text = if (count == 0) "—" else "$count",
                                        style = MaterialTheme.typography.labelLarge.copy(fontFamily = FrauncesFontFamily),
                                        color = if (count > 0) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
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
