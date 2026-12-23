package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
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
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Alarm
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.Birthday
import com.example.data.BirthdayUtils
import com.example.data.ChecklistGroup
import com.example.data.ChecklistItem
import com.example.data.FieldLimits
import com.example.data.GiftItem
import com.example.data.MessageDraft
import com.example.ui.components.CountdownBadge
import com.example.ui.components.WaxSealAvatar
import com.example.ui.theme.toPalette

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BirthdayDetailScreen(
    birthday: Birthday,
    gifts: List<GiftItem>,
    checklists: List<ChecklistItem>,
    drafts: List<MessageDraft>,
    onBack: () -> Unit,
    onEditBirthday: () -> Unit,
    onDeleteBirthday: () -> Unit,
    onToggleFavorite: () -> Unit,
    onAddGift: () -> Unit,
    onEditGift: (GiftItem) -> Unit,
    onCycleGiftStatus: (GiftItem) -> Unit,
    onSaveChecklistItem: (ChecklistItem) -> Unit,
    onToggleChecklistItem: (ChecklistItem) -> Unit,
    onDeleteChecklistItem: (String) -> Unit,
    onAddDraft: () -> Unit,
    onEditDraft: (MessageDraft) -> Unit,
    onToggleDraftSent: (MessageDraft) -> Unit,
    onCopyText: (String) -> Unit,
    onShareText: (String, String) -> Unit,
    modifier: Modifier = Modifier,
) {
    BackHandler(onBack = onBack)

    val isDark = isSystemInDarkTheme()
    val palette = birthday.accentThemeEnum.toPalette(isDark)
    val days = BirthdayUtils.daysUntil(birthday.month.toInt(), birthday.day.toInt())
    val age = BirthdayUtils.turningAge(birthday.month.toInt(), birthday.day.toInt(), birthday.birthYear)
    val zodiac = BirthdayUtils.zodiacSign(birthday.month.toInt(), birthday.day.toInt())
    val birthstone = BirthdayUtils.birthstone(birthday.month.toInt())

    var selectedTab by remember { mutableIntStateOf(0) }
    var showDeleteConfirm by remember { mutableStateOf(false) }
    var newCheckText by remember { mutableStateOf("") }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        // Stationery tinted header
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = palette.container,
            shape = RoundedCornerShape(bottomStart = 28.dp, bottomEnd = 28.dp),
            border = BorderStroke(1.dp, palette.border),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                    }
                    Row {
                        IconButton(onClick = onToggleFavorite) {
                            Icon(
                                imageVector = if (birthday.favorite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                                contentDescription = "Favorite",
                                tint = palette.accent,
                            )
                        }
                        IconButton(onClick = onEditBirthday) {
                            Icon(Icons.Rounded.Edit, contentDescription = "Edit birthday")
                        }
                        IconButton(onClick = { showDeleteConfirm = true }) {
                            Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete birthday", tint = MaterialTheme.colorScheme.error)
                        }
                    }
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp)
                        .padding(bottom = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    WaxSealAvatar(birthday.name, birthday.accentThemeEnum, size = 66.dp, showSparkle = days <= 7)
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Text(
                            text = birthday.name,
                            style = MaterialTheme.typography.headlineLarge,
                            color = MaterialTheme.colorScheme.onBackground,
                        )
                        Text(
                            text = BirthdayUtils.formatFullDate(birthday.month.toInt(), birthday.day.toInt(), birthday.birthYear),
                            style = MaterialTheme.typography.bodyMedium,
                            color = palette.accent,
                        )
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            CountdownBadge(daysUntil = days, accentTheme = birthday.accentThemeEnum)
                            if (age != null) {
                                Text("Turns $age", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Text("· $zodiac", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
        }

        // 4 focused internal tabs
        PrimaryTabRow(
            selectedTabIndex = selectedTab,
            containerColor = MaterialTheme.colorScheme.background,
        ) {
            listOf("Notes", "Gifts (${gifts.size})", "List (${checklists.size})", "Wishes (${drafts.size})").forEachIndexed { index, label ->
                Tab(
                    selected = selectedTab == index,
                    onClick = { selectedTab = index },
                    text = { Text(label, maxLines = 1) },
                )
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 36.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            when (selectedTab) {
                0 -> {
                    item {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(22.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    Icon(Icons.Rounded.Alarm, contentDescription = null, tint = palette.accent)
                                    Text("Alarm & Reminder Schedule", style = MaterialTheme.typography.titleMedium)
                                }
                                if (birthday.alarmEnabled && birthday.alarmDaysBefore.isNotEmpty()) {
                                    val offsetsText = birthday.alarmDaysBefore.sorted().joinToString(" · ") {
                                        BirthdayUtils.offsetLabel(it.toInt())
                                    }
                                    Text(
                                        text = "Rings at ${BirthdayUtils.formatTime(birthday.alarmHour.toInt(), birthday.alarmMinute.toInt())} (${if (birthday.alarmSoundEnabled) "Sound on" else "Silent"})",
                                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                                        color = palette.accent,
                                    )
                                    Text(
                                        text = offsetsText,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                } else {
                                    Text(
                                        text = "Alarms are currently paused for ${birthday.name}.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                                OutlinedButton(onClick = onEditBirthday, shape = RoundedCornerShape(50)) {
                                    Text("Customize Alarm")
                                }
                            }
                        }
                    }

                    item {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(22.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Text("Personal Notes & Hints", style = MaterialTheme.typography.titleMedium)
                                Text(
                                    text = birthday.notes.ifBlank {
                                        "Tap Edit to jot down their favorite cake, clothing size, hobbies, allergies, or gift hints."
                                    },
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = if (birthday.notes.isBlank()) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface,
                                )
                            }
                        }
                    }

                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            InfoFactCard("Relationship", birthday.relationshipEnum.label, Modifier.weight(1f))
                            InfoFactCard("Zodiac", zodiac, Modifier.weight(1f))
                            InfoFactCard("Birthstone", birthstone, Modifier.weight(1f))
                        }
                    }
                }

                1 -> {
                    item {
                        Button(
                            onClick = onAddGift,
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(50),
                        ) {
                            Icon(Icons.Rounded.CardGiftcard, contentDescription = null)
                            Spacer(Modifier.width(8.dp))
                            Text("Add Gift Idea for ${birthday.name}")
                        }
                    }
                    if (gifts.isEmpty()) {
                        item {
                            Text(
                                text = "No gift ideas yet. Start tracking hints, links, and prices!",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(12.dp),
                            )
                        }
                    } else {
                        items(gifts, key = { it.id }) { gift ->
                            GiftTrackerCard(
                                gift = gift,
                                showPersonName = false,
                                onEdit = { onEditGift(gift) },
                                onAdvanceStatus = { onCycleGiftStatus(gift) },
                            )
                        }
                    }
                }

                2 -> {
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            OutlinedTextField(
                                value = newCheckText,
                                onValueChange = { if (it.length <= FieldLimits.CHECKLIST_TITLE_MAX) newCheckText = it },
                                placeholder = { Text("Add cake, card, balloons...") },
                                singleLine = true,
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(16.dp),
                            )
                            Button(
                                onClick = {
                                    val t = newCheckText.trim()
                                    if (t.isNotEmpty()) {
                                        onSaveChecklistItem(
                                            ChecklistItem(
                                                birthdayId = birthday.id,
                                                personName = birthday.name,
                                                title = t,
                                                group = ChecklistGroup.SHOPPING.name,
                                                completed = false,
                                            )
                                        )
                                        newCheckText = ""
                                    }
                                },
                                shape = RoundedCornerShape(50),
                            ) {
                                Icon(Icons.Rounded.Add, contentDescription = "Add checklist item")
                            }
                        }
                    }
                    if (checklists.isEmpty()) {
                        item {
                            Text(
                                text = "Add things to buy or prep before ${birthday.name}'s birthday!",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(12.dp),
                            )
                        }
                    } else {
                        items(checklists.sortedBy { it.completed }, key = { it.id }) { item ->
                            ChecklistRowCard(
                                item = item,
                                showPersonName = false,
                                onToggle = { onToggleChecklistItem(item) },
                                onDelete = { onDeleteChecklistItem(item.id) },
                            )
                        }
                    }
                }

                3 -> {
                    item {
                        Button(
                            onClick = onAddDraft,
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(50),
                        ) {
                            Icon(Icons.Rounded.EditNote, contentDescription = null)
                            Spacer(Modifier.width(8.dp))
                            Text("Draft Message for ${birthday.name}")
                        }
                    }
                    if (drafts.isEmpty()) {
                        item {
                            Text(
                                text = "No birthday wishes drafted yet. Write a heartfelt note or pick a starter template!",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(12.dp),
                            )
                        }
                    } else {
                        items(drafts, key = { it.id }) { draft ->
                            WishKeepsakeCard(
                                draft = draft,
                                accentTheme = birthday.accentThemeEnum,
                                onEdit = { onEditDraft(draft) },
                                onToggleSent = { onToggleDraftSent(draft) },
                                onCopy = { onCopyText(draft.body) },
                                onShare = { onShareText(birthday.name, draft.body) },
                            )
                        }
                    }
                }
            }
            item { Spacer(Modifier.height(16.dp)) }
        }
    }

    if (showDeleteConfirm) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            title = { Text("Remove ${birthday.name}?") },
            text = { Text("This deletes their birthday entry, linked gifts, checklist items, drafts, and scheduled alarms.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDeleteConfirm = false
                        onDeleteBirthday()
                    }
                ) { Text("Delete", color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirm = false }) { Text("Cancel") }
            },
        )
    }
}

@Composable
private fun InfoFactCard(label: String, value: String, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(value, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface)
        }
    }
}
