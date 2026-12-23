package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.Alarm
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.alarms.DefaultAlarmSettings
import com.example.data.Birthday
import com.example.data.BirthdayUtils
import com.example.ui.components.AlarmOffsetChipGroup
import com.example.ui.components.SectionHeader
import com.example.ui.components.ThemeStyleSelector
import com.example.ui.components.WaxSealAvatar
import com.example.ui.theme.WishbookStyle

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AlarmsScreen(
    birthdays: List<Birthday>,
    userEmail: String?,
    currentStyle: WishbookStyle,
    onSelectStyle: (WishbookStyle) -> Unit,
    hasNotificationPermission: Boolean,
    canScheduleExactAlarms: Boolean,
    defaults: DefaultAlarmSettings,
    onUpdateDefaults: (DefaultAlarmSettings) -> Unit,
    onRequestNotificationPermission: () -> Unit,
    onOpenExactAlarmSettings: () -> Unit,
    onSendTestAlarm: () -> Unit,
    onOpenBirthday: (Birthday) -> Unit,
    onSignOut: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    BackHandler(onBack = onBack)

    val upcoming = remember(birthdays) { BirthdayUtils.upcomingAlarms(birthdays) }
    var showTimePicker by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        TopAppBar(
            title = { Text("Alarms & Settings", style = MaterialTheme.typography.headlineSmall) },
            navigationIcon = {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                }
            },
            colors = TopAppBarDefaults.topAppBarColors(
                containerColor = MaterialTheme.colorScheme.background,
            ),
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 36.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            // App color style card
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(22.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Text("App Color Style", style = MaterialTheme.typography.titleMedium)
                        Text(
                            text = "Choose your preferred look anytime.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        ThemeStyleSelector(
                            selected = currentStyle,
                            onSelect = onSelectStyle,
                        )
                    }
                }
            }

            // Permission health card
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(22.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Text("Alarm System Status", style = MaterialTheme.typography.titleMedium)

                        PermissionRow(
                            title = "Notifications",
                            granted = hasNotificationPermission,
                            subtitle = if (hasNotificationPermission) "Ready to deliver birthday alerts" else "Tap Allow so alerts appear",
                            actionLabel = "Allow",
                            onAction = onRequestNotificationPermission,
                        )

                        PermissionRow(
                            title = "Exact Alarm Timing",
                            granted = canScheduleExactAlarms,
                            subtitle = if (canScheduleExactAlarms) "Alarms ring precisely on the minute" else "Allow exact alarms for punctual alerts",
                            actionLabel = "Settings",
                            onAction = onOpenExactAlarmSettings,
                        )

                        Button(
                            onClick = onSendTestAlarm,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("test_alarm_button"),
                            shape = RoundedCornerShape(50),
                        ) {
                            Icon(Icons.Rounded.NotificationsActive, contentDescription = null)
                            Spacer(Modifier.width(8.dp))
                            Text("Send Test Alarm Notification")
                        }
                    }
                }
            }

            // Default preferences for new birthdays
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(22.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Text("Default Reminder Preset", style = MaterialTheme.typography.titleMedium)
                        Text(
                            text = "Applied automatically when you add a new birthday.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        AlarmOffsetChipGroup(
                            selectedOffsets = defaults.offsets,
                            onToggleOffset = { offset ->
                                val next = if (offset in defaults.offsets) {
                                    defaults.offsets - offset
                                } else {
                                    (defaults.offsets + offset).sorted()
                                }
                                onUpdateDefaults(defaults.copy(offsets = next.ifEmpty { listOf(0L) }))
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
                                Text(BirthdayUtils.formatTime(defaults.hour, defaults.minute))
                            }
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Text("Alarm sound", style = MaterialTheme.typography.labelLarge)
                                Switch(
                                    checked = defaults.soundEnabled,
                                    onCheckedChange = { onUpdateDefaults(defaults.copy(soundEnabled = it)) },
                                )
                            }
                        }
                    }
                }
            }

            // Upcoming scheduled alarm timeline
            item {
                SectionHeader(
                    title = "Scheduled Alarm Queue",
                    subtitle = "${upcoming.size} upcoming alerts active",
                )
            }

            if (upcoming.isEmpty()) {
                item {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(20.dp),
                        color = MaterialTheme.colorScheme.surfaceContainer,
                    ) {
                        Text(
                            text = "No alarms scheduled yet. Add a birthday or enable reminders on an existing entry.",
                            modifier = Modifier.padding(16.dp),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            } else {
                items(upcoming.take(20), key = { "${it.birthdayId}_${it.offsetDays}" }) { alarm ->
                    val person = birthdays.firstOrNull { it.id == alarm.birthdayId }
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        onClick = { if (person != null) onOpenBirthday(person) },
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            WaxSealAvatar(alarm.personName, alarm.accentTheme, size = 42.dp)
                            Column(modifier = Modifier.weight(1f)) {
                                Text(alarm.personName, style = MaterialTheme.typography.titleSmall)
                                Text(
                                    text = "${BirthdayUtils.offsetLabel(alarm.offsetDays)} · ${if (alarm.soundEnabled) "Sound" else "Silent"}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            Text(
                                text = BirthdayUtils.formatAlarmDateTime(alarm.triggerTimeMillis),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary,
                            )
                        }
                    }
                }
            }

            // Account card
            item {
                Spacer(Modifier.height(6.dp))
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(22.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Google Cloud Sync", style = MaterialTheme.typography.titleSmall)
                            Text(
                                text = userEmail ?: "Signed in",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        OutlinedButton(
                            onClick = onSignOut,
                            shape = RoundedCornerShape(50),
                            modifier = Modifier.testTag("sign_out_button"),
                        ) {
                            Icon(Icons.AutoMirrored.Rounded.Logout, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Sign Out")
                        }
                    }
                }
            }
        }
    }

    if (showTimePicker) {
        val state = rememberTimePickerState(
            initialHour = defaults.hour,
            initialMinute = defaults.minute,
            is24Hour = false,
        )
        AlertDialog(
            onDismissRequest = { showTimePicker = false },
            title = { Text("Default Alarm Time") },
            text = { TimePicker(state = state) },
            confirmButton = {
                TextButton(
                    onClick = {
                        onUpdateDefaults(defaults.copy(hour = state.hour, minute = state.minute))
                        showTimePicker = false
                    }
                ) { Text("Save") }
            },
            dismissButton = {
                TextButton(onClick = { showTimePicker = false }) { Text("Cancel") }
            },
        )
    }
}

@Composable
private fun PermissionRow(
    title: String,
    granted: Boolean,
    subtitle: String,
    actionLabel: String,
    onAction: () -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Icon(
            imageVector = if (granted) Icons.Rounded.CheckCircle else Icons.Rounded.Warning,
            contentDescription = null,
            tint = if (granted) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.secondary,
        )
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleSmall)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        if (!granted) {
            OutlinedButton(onClick = onAction, shape = RoundedCornerShape(50)) {
                Text(actionLabel)
            }
        }
    }
}
