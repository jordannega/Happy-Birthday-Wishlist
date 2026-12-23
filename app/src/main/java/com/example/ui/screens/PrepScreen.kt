package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.Checklist
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.Birthday
import com.example.data.BirthdayUtils
import com.example.data.ChecklistGroup
import com.example.data.ChecklistItem
import com.example.data.FieldLimits
import com.example.data.GiftItem
import com.example.data.GiftStatus
import com.example.ui.components.StationeryEmptyState
import com.example.ui.theme.FrauncesFontFamily

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PrepScreen(
    birthdays: List<Birthday>,
    gifts: List<GiftItem>,
    checklists: List<ChecklistItem>,
    onAddGift: () -> Unit,
    onEditGift: (GiftItem) -> Unit,
    onCycleGiftStatus: (GiftItem) -> Unit,
    onSaveChecklistItem: (ChecklistItem) -> Unit,
    onToggleChecklistItem: (ChecklistItem) -> Unit,
    onDeleteChecklistItem: (String) -> Unit,
    onAddBirthday: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var selectedTab by remember { mutableIntStateOf(0) } // 0 = Gifts, 1 = Checklist
    var giftStatusFilter by remember { mutableStateOf<GiftStatus?>(null) }

    var quickItemText by remember { mutableStateOf("") }
    var quickGroup by remember { mutableStateOf(ChecklistGroup.SHOPPING) }
    var quickPerson by remember(birthdays) { mutableStateOf(birthdays.firstOrNull()) }
    var personDropdownOpen by remember { mutableStateOf(false) }

    val filteredGifts = remember(gifts, giftStatusFilter) {
        gifts
            .filter { giftStatusFilter == null || it.statusEnum == giftStatusFilter }
            .sortedWith(compareBy<GiftItem> { it.statusEnum.ordinal }.thenBy { it.personName.lowercase() })
    }

    val totalBudget = remember(gifts) { gifts.sumOf { it.price } }
    val spentBudget = remember(gifts) {
        gifts.filter { it.statusEnum != GiftStatus.IDEA }.sumOf { it.price }
    }
    val completedChecks = remember(checklists) { checklists.count { it.completed } }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 104.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "Gifts & Checklist",
                    style = MaterialTheme.typography.displayMedium,
                    color = MaterialTheme.colorScheme.onBackground,
                )
                Text(
                    text = "Track ideas, wrapping progress, budget, and things to buy.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        item {
            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                SegmentedButton(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    shape = SegmentedButtonDefaults.itemShape(0, 2),
                    icon = { Icon(Icons.Rounded.CardGiftcard, contentDescription = null, modifier = Modifier.size(18.dp)) },
                ) {
                    Text("Gifts (${gifts.size})")
                }
                SegmentedButton(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    shape = SegmentedButtonDefaults.itemShape(1, 2),
                    icon = { Icon(Icons.Rounded.Checklist, contentDescription = null, modifier = Modifier.size(18.dp)) },
                ) {
                    Text("To Buy (${checklists.size - completedChecks})")
                }
            }
        }

        if (birthdays.isEmpty()) {
            item {
                StationeryEmptyState(
                    imageRes = R.drawable.img_empty_wishlist,
                    title = "Add someone first",
                    message = "Once you add a birthday, you can collect gift ideas, budgets, and shopping checklists here.",
                    ctaLabel = "Add Birthday",
                    onCtaClick = onAddBirthday,
                )
            }
        } else if (selectedTab == 0) {
            // Budget overview card
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column {
                            Text("GIFT BUDGET", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onPrimaryContainer)
                            Text(
                                text = BirthdayUtils.formatPrice(spentBudget),
                                style = MaterialTheme.typography.headlineMedium.copy(fontFamily = FrauncesFontFamily),
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                            )
                            Text(
                                text = "spent of ${BirthdayUtils.formatPrice(totalBudget)} planned",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        Button(
                            onClick = onAddGift,
                            shape = RoundedCornerShape(50),
                            modifier = Modifier.testTag("prep_add_gift_button"),
                        ) {
                            Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("New Gift")
                        }
                    }
                }
            }

            // Status filter chips
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    FilterChip(
                        selected = giftStatusFilter == null,
                        onClick = { giftStatusFilter = null },
                        label = { Text("All") },
                        shape = RoundedCornerShape(50),
                    )
                    GiftStatus.entries.forEach { st ->
                        FilterChip(
                            selected = giftStatusFilter == st,
                            onClick = { giftStatusFilter = st },
                            label = { Text("${st.label} (${gifts.count { it.statusEnum == st }})") },
                            shape = RoundedCornerShape(50),
                        )
                    }
                }
            }

            if (filteredGifts.isEmpty()) {
                item {
                    StationeryEmptyState(
                        imageRes = R.drawable.img_empty_wishlist,
                        title = "No gifts listed here yet",
                        message = "Save ideas as soon as you hear a hint so you're never scrambling last minute.",
                        ctaLabel = "Add Gift Idea",
                        onCtaClick = onAddGift,
                    )
                }
            } else {
                items(filteredGifts, key = { it.id }) { gift ->
                    GiftTrackerCard(
                        gift = gift,
                        showPersonName = true,
                        onEdit = { onEditGift(gift) },
                        onAdvanceStatus = { onCycleGiftStatus(gift) },
                    )
                }
            }
        } else {
            // Checklist progress header
            item {
                val ratio = if (checklists.isEmpty()) 0f else completedChecks.toFloat() / checklists.size
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(22.dp),
                    color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.65f),
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text("Shopping & Prep Progress", style = MaterialTheme.typography.titleSmall)
                            Text(
                                text = "$completedChecks / ${checklists.size}",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.tertiary,
                            )
                        }
                        LinearProgressIndicator(
                            progress = { ratio },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(RoundedCornerShape(50)),
                            color = MaterialTheme.colorScheme.tertiary,
                        )
                    }
                }
            }

            // Quick add card
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(22.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        OutlinedTextField(
                            value = quickItemText,
                            onValueChange = { if (it.length <= FieldLimits.CHECKLIST_TITLE_MAX) quickItemText = it },
                            placeholder = { Text("Add item: candles, ribbon, cake order...") },
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("quick_checklist_input"),
                            shape = RoundedCornerShape(16.dp),
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            ExposedDropdownMenuBox(
                                expanded = personDropdownOpen,
                                onExpandedChange = { personDropdownOpen = !personDropdownOpen },
                                modifier = Modifier.weight(1f),
                            ) {
                                OutlinedTextField(
                                    value = quickPerson?.name ?: "Person",
                                    onValueChange = {},
                                    readOnly = true,
                                    singleLine = true,
                                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(personDropdownOpen) },
                                    modifier = Modifier
                                        .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                                        .fillMaxWidth(),
                                    shape = RoundedCornerShape(16.dp),
                                )
                                ExposedDropdownMenu(
                                    expanded = personDropdownOpen,
                                    onDismissRequest = { personDropdownOpen = false },
                                ) {
                                    birthdays.forEach { person ->
                                        DropdownMenuItem(
                                            text = { Text(person.name) },
                                            onClick = {
                                                quickPerson = person
                                                personDropdownOpen = false
                                            },
                                        )
                                    }
                                }
                            }
                            Button(
                                onClick = {
                                    val person = quickPerson ?: birthdays.firstOrNull() ?: return@Button
                                    val title = quickItemText.trim()
                                    if (title.isEmpty()) return@Button
                                    onSaveChecklistItem(
                                        ChecklistItem(
                                            birthdayId = person.id,
                                            personName = person.name,
                                            title = title,
                                            group = quickGroup.name,
                                            completed = false,
                                        )
                                    )
                                    quickItemText = ""
                                },
                                shape = RoundedCornerShape(50),
                                modifier = Modifier.testTag("quick_add_checklist_button"),
                            ) {
                                Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Add")
                            }
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            ChecklistGroup.entries.forEach { group ->
                                FilterChip(
                                    selected = quickGroup == group,
                                    onClick = { quickGroup = group },
                                    label = { Text(group.label) },
                                    shape = RoundedCornerShape(50),
                                )
                            }
                        }
                    }
                }
            }

            ChecklistGroup.entries.forEach { group ->
                val groupItems = checklists
                    .filter { it.groupEnum == group }
                    .sortedWith(compareBy<ChecklistItem> { it.completed }.thenBy { it.personName.lowercase() })
                if (groupItems.isNotEmpty()) {
                    item {
                        Text(
                            text = group.label,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onBackground,
                        )
                    }
                    items(groupItems, key = { it.id }) { item ->
                        ChecklistRowCard(
                            item = item,
                            showPersonName = true,
                            onToggle = { onToggleChecklistItem(item) },
                            onDelete = { onDeleteChecklistItem(item.id) },
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun GiftTrackerCard(
    gift: GiftItem,
    showPersonName: Boolean,
    onEdit: () -> Unit,
    onAdvanceStatus: () -> Unit,
) {
    val badgeColor = when (gift.statusEnum) {
        GiftStatus.IDEA -> MaterialTheme.colorScheme.secondaryContainer
        GiftStatus.BOUGHT -> MaterialTheme.colorScheme.primaryContainer
        GiftStatus.WRAPPED -> MaterialTheme.colorScheme.tertiaryContainer
        GiftStatus.GIFTED -> MaterialTheme.colorScheme.tertiary
    }
    val badgeText = when (gift.statusEnum) {
        GiftStatus.IDEA -> MaterialTheme.colorScheme.onSecondaryContainer
        GiftStatus.BOUGHT -> MaterialTheme.colorScheme.onPrimaryContainer
        GiftStatus.WRAPPED -> MaterialTheme.colorScheme.onTertiaryContainer
        GiftStatus.GIFTED -> MaterialTheme.colorScheme.onTertiary
    }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onEdit),
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                if (showPersonName) {
                    Text(
                        text = gift.personName.uppercase(),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
                Text(
                    text = gift.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                val meta = buildString {
                    append(gift.categoryEnum.label)
                    if (gift.price > 0.0) append(" · ${BirthdayUtils.formatPrice(gift.price)}")
                    if (gift.storeOrLink.isNotBlank()) append(" · ${gift.storeOrLink}")
                }
                Text(
                    text = meta,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                if (gift.notes.isNotBlank()) {
                    Text(
                        text = gift.notes,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            Surface(
                modifier = Modifier.clickable(onClick = onAdvanceStatus),
                shape = RoundedCornerShape(50),
                color = badgeColor,
            ) {
                Text(
                    text = gift.statusEnum.label,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                    color = badgeText,
                )
            }
        }
    }
}

@Composable
fun ChecklistRowCard(
    item: ChecklistItem,
    showPersonName: Boolean,
    onToggle: () -> Unit,
    onDelete: () -> Unit,
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onToggle),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 6.dp, end = 4.dp, top = 4.dp, bottom = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Checkbox(checked = item.completed, onCheckedChange = { onToggle() })
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = item.title,
                    style = MaterialTheme.typography.bodyLarge.copy(
                        textDecoration = if (item.completed) TextDecoration.LineThrough else TextDecoration.None,
                    ),
                    color = if (item.completed) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface,
                )
                if (showPersonName) {
                    Text(
                        text = "${item.personName} · ${item.groupEnum.label}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            IconButton(onClick = onDelete) {
                Icon(
                    imageVector = Icons.Rounded.DeleteOutline,
                    contentDescription = "Delete item",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}
