package com.example.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Alarm
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.alarms.DefaultAlarmSettings
import com.example.data.AccentTheme
import com.example.data.Birthday
import com.example.data.BirthdayUtils
import com.example.data.FieldLimits
import com.example.data.Relationship

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun BirthdayEditorSheet(
    existing: Birthday?,
    defaults: DefaultAlarmSettings,
    onDismiss: () -> Unit,
    onSave: (Birthday) -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var name by remember { mutableStateOf(existing?.name.orEmpty()) }
    var relationship by remember { mutableStateOf(existing?.relationshipEnum ?: Relationship.FRIEND) }
    var month by remember { mutableIntStateOf(existing?.month?.toInt() ?: BirthdayUtils.currentMonth()) }
    var day by remember { mutableIntStateOf(existing?.day?.toInt() ?: BirthdayUtils.currentDay()) }
    var birthYearText by remember { mutableStateOf(existing?.birthYear?.toString().orEmpty()) }
    var notes by remember { mutableStateOf(existing?.notes.orEmpty()) }
    val defaultAccent = com.example.ui.theme.LocalWishbookStyle.current.defaultAccent()
    var accentTheme by remember { mutableStateOf(existing?.accentThemeEnum ?: defaultAccent) }
    var favorite by remember { mutableStateOf(existing?.favorite ?: false) }

    var alarmEnabled by remember { mutableStateOf(existing?.alarmEnabled ?: true) }
    var alarmOffsets by remember { mutableStateOf(existing?.alarmDaysBefore ?: defaults.offsets) }
    var alarmHour by remember { mutableIntStateOf(existing?.alarmHour?.toInt() ?: defaults.hour) }
    var alarmMinute by remember { mutableIntStateOf(existing?.alarmMinute?.toInt() ?: defaults.minute) }
    var alarmSoundEnabled by remember { mutableStateOf(existing?.alarmSoundEnabled ?: defaults.soundEnabled) }

    var monthMenuOpen by remember { mutableStateOf(false) }
    var dayMenuOpen by remember { mutableStateOf(false) }
    var showTimePicker by remember { mutableStateOf(false) }
    var errorText by remember { mutableStateOf<String?>(null) }

    val maxDays = remember(month) {
        if (month == 2) 29 else BirthdayUtils.daysInMonth(month, 2024)
    }
    if (day > maxDays) day = maxDays

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.background,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = if (existing == null) "Add Birthday" else "Edit Birthday",
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onBackground,
                )
                FilterChip(
                    selected = favorite,
                    onClick = { favorite = !favorite },
                    label = { Text(if (favorite) "Pinned" else "Pin") },
                    leadingIcon = {
                        Icon(
                            imageVector = if (favorite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                            contentDescription = null,
                        )
                    },
                    shape = RoundedCornerShape(50),
                )
            }

            OutlinedTextField(
                value = name,
                onValueChange = {
                    if (it.length <= FieldLimits.NAME_MAX) {
                        name = it
                        errorText = null
                    }
                },
                label = { Text("Name") },
                placeholder = { Text("e.g., Maya Lin") },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("birthday_name_input"),
                shape = RoundedCornerShape(16.dp),
            )

            Text("Relationship", style = MaterialTheme.typography.titleSmall)
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Relationship.entries.forEach { rel ->
                    FilterChip(
                        selected = relationship == rel,
                        onClick = { relationship = rel },
                        label = { Text(rel.label) },
                        shape = RoundedCornerShape(50),
                    )
                }
            }

            Text("Birthday Date", style = MaterialTheme.typography.titleSmall)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                ExposedDropdownMenuBox(
                    expanded = monthMenuOpen,
                    onExpandedChange = { monthMenuOpen = !monthMenuOpen },
                    modifier = Modifier.weight(1.2f),
                ) {
                    OutlinedTextField(
                        value = BirthdayUtils.monthName(month),
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Month") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(monthMenuOpen) },
                        modifier = Modifier
                            .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                            .fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                    )
                    ExposedDropdownMenu(
                        expanded = monthMenuOpen,
                        onDismissRequest = { monthMenuOpen = false },
                    ) {
                        (1..12).forEach { m ->
                            DropdownMenuItem(
                                text = { Text(BirthdayUtils.monthName(m)) },
                                onClick = {
                                    month = m
                                    monthMenuOpen = false
                                },
                            )
                        }
                    }
                }

                ExposedDropdownMenuBox(
                    expanded = dayMenuOpen,
                    onExpandedChange = { dayMenuOpen = !dayMenuOpen },
                    modifier = Modifier.weight(0.8f),
                ) {
                    OutlinedTextField(
                        value = day.toString(),
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Day") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(dayMenuOpen) },
                        modifier = Modifier
                            .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                            .fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                    )
                    ExposedDropdownMenu(
                        expanded = dayMenuOpen,
                        onDismissRequest = { dayMenuOpen = false },
                    ) {
                        (1..maxDays).forEach { d ->
                            DropdownMenuItem(
                                text = { Text(d.toString()) },
                                onClick = {
                                    day = d
                                    dayMenuOpen = false
                                },
                            )
                        }
                    }
                }
            }

            OutlinedTextField(
                value = birthYearText,
                onValueChange = { raw ->
                    if (raw.length <= 4 && raw.all { it.isDigit() }) {
                        birthYearText = raw
                        errorText = null
                    }
                },
                label = { Text("Birth year (optional)") },
                placeholder = { Text("Used to calculate turning age") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
            )

            Text("Stationery Color", style = MaterialTheme.typography.titleSmall)
            AccentColorSwatchRow(selected = accentTheme, onSelect = { accentTheme = it })

            OutlinedTextField(
                value = notes,
                onValueChange = { if (it.length <= FieldLimits.NOTES_MAX) notes = it },
                label = { Text("Notes, likes, cake flavor, sizes & hints") },
                placeholder = { Text("Loves matcha, wears size M, allergic to nuts...") },
                minLines = 3,
                maxLines = 5,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
            )

            // Alarms & Reminders section
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surfaceContainer,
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
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Alarm,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                            )
                            Column {
                                Text("Alarms & Reminders", style = MaterialTheme.typography.titleSmall)
                                Text(
                                    "Alerts before & on their birthday",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                        Switch(checked = alarmEnabled, onCheckedChange = { alarmEnabled = it })
                    }

                    if (alarmEnabled) {
                        AlarmOffsetChipGroup(
                            selectedOffsets = alarmOffsets,
                            onToggleOffset = { offset ->
                                alarmOffsets = if (offset in alarmOffsets) {
                                    alarmOffsets - offset
                                } else {
                                    (alarmOffsets + offset).sorted()
                                }
                            },
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            OutlinedButton(
                                onClick = { showTimePicker = true },
                                shape = RoundedCornerShape(50),
                            ) {
                                Icon(Icons.Rounded.Alarm, contentDescription = null)
                                Spacer(Modifier.width(6.dp))
                                Text("Time: ${BirthdayUtils.formatTime(alarmHour, alarmMinute)}")
                            }
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Text("Sound", style = MaterialTheme.typography.labelLarge)
                                Switch(
                                    checked = alarmSoundEnabled,
                                    onCheckedChange = { alarmSoundEnabled = it },
                                )
                            }
                        }
                    }
                }
            }

            if (errorText != null) {
                Text(
                    text = errorText.orEmpty(),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error,
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                OutlinedButton(
                    onClick = onDismiss,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(50),
                ) {
                    Text("Cancel")
                }
                Button(
                    onClick = {
                        val trimmed = name.trim()
                        if (trimmed.isEmpty()) {
                            errorText = "Please enter a name."
                            return@Button
                        }
                        val parsedYear = if (birthYearText.isBlank()) {
                            null
                        } else {
                            val y = birthYearText.toLongOrNull()
                            if (y == null || y !in 1900L..2100L) {
                                errorText = "Birth year must be between 1900 and 2100."
                                return@Button
                            }
                            y
                        }
                        val model = (existing ?: Birthday()).copy(
                            name = trimmed,
                            relationship = relationship.name,
                            month = month.toLong(),
                            day = day.toLong(),
                            birthYear = parsedYear,
                            notes = notes.trim(),
                            accentTheme = accentTheme.name,
                            favorite = favorite,
                            alarmEnabled = alarmEnabled,
                            alarmDaysBefore = if (alarmEnabled) alarmOffsets.ifEmpty { listOf(0L) } else alarmOffsets,
                            alarmHour = alarmHour.toLong(),
                            alarmMinute = alarmMinute.toLong(),
                            alarmSoundEnabled = alarmSoundEnabled,
                        )
                        onSave(model)
                    },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("save_birthday_button"),
                    shape = RoundedCornerShape(50),
                ) {
                    Text("Save Birthday")
                }
            }
            Spacer(Modifier.height(8.dp))
        }
    }

    if (showTimePicker) {
        val state = rememberTimePickerState(
            initialHour = alarmHour,
            initialMinute = alarmMinute,
            is24Hour = false,
        )
        AlertDialog(
            onDismissRequest = { showTimePicker = false },
            title = { Text("Choose Alarm Time") },
            text = { TimePicker(state = state) },
            confirmButton = {
                TextButton(
                    onClick = {
                        alarmHour = state.hour
                        alarmMinute = state.minute
                        showTimePicker = false
                    }
                ) { Text("Set Time") }
            },
            dismissButton = {
                TextButton(onClick = { showTimePicker = false }) { Text("Cancel") }
            },
        )
    }
}
