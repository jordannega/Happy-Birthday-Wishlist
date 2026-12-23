package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.isSystemInDarkTheme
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
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Share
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
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AccentTheme
import com.example.data.Birthday
import com.example.data.BirthdayUtils
import com.example.data.DraftTone
import com.example.data.FieldLimits
import com.example.data.GiftCategory
import com.example.data.GiftItem
import com.example.data.GiftStatus
import com.example.data.MessageDraft
import com.example.data.MessageTemplates
import com.example.ui.theme.CaveatFontFamily
import com.example.ui.theme.toPalette

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun GiftEditorSheet(
    birthdays: List<Birthday>,
    preselectedBirthdayId: String?,
    existing: GiftItem?,
    onDismiss: () -> Unit,
    onSave: (GiftItem) -> Unit,
    onDelete: ((String) -> Unit)? = null,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val initialBirthday = birthdays.firstOrNull { it.id == (existing?.birthdayId ?: preselectedBirthdayId) }
        ?: birthdays.firstOrNull()

    var selectedBirthday by remember { mutableStateOf(initialBirthday) }
    var personMenuOpen by remember { mutableStateOf(false) }
    var title by remember { mutableStateOf(existing?.title.orEmpty()) }
    var category by remember { mutableStateOf(existing?.categoryEnum ?: GiftCategory.GIFT) }
    var priceText by remember {
        mutableStateOf(
            if (existing != null && existing.price > 0.0) {
                if (existing.price % 1.0 == 0.0) existing.price.toInt().toString()
                else existing.price.toString()
            } else ""
        )
    }
    var storeOrLink by remember { mutableStateOf(existing?.storeOrLink.orEmpty()) }
    var status by remember { mutableStateOf(existing?.statusEnum ?: GiftStatus.IDEA) }
    var notes by remember { mutableStateOf(existing?.notes.orEmpty()) }
    var errorText by remember { mutableStateOf<String?>(null) }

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
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = if (existing == null) "New Gift Idea" else "Edit Gift",
                    style = MaterialTheme.typography.headlineMedium,
                )
                if (existing != null && onDelete != null) {
                    TextButton(onClick = { onDelete(existing.id) }) {
                        Text("Delete", color = MaterialTheme.colorScheme.error)
                    }
                }
            }

            if (existing == null && birthdays.isNotEmpty()) {
                ExposedDropdownMenuBox(
                    expanded = personMenuOpen,
                    onExpandedChange = { personMenuOpen = !personMenuOpen },
                ) {
                    OutlinedTextField(
                        value = selectedBirthday?.name ?: "Choose person",
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("For") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(personMenuOpen) },
                        modifier = Modifier
                            .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                            .fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                    )
                    ExposedDropdownMenu(
                        expanded = personMenuOpen,
                        onDismissRequest = { personMenuOpen = false },
                    ) {
                        birthdays.forEach { person ->
                            DropdownMenuItem(
                                text = { Text("${person.name} · ${BirthdayUtils.formatMonthDay(person.month.toInt(), person.day.toInt())}") },
                                onClick = {
                                    selectedBirthday = person
                                    personMenuOpen = false
                                },
                            )
                        }
                    }
                }
            }

            OutlinedTextField(
                value = title,
                onValueChange = {
                    if (it.length <= FieldLimits.GIFT_TITLE_MAX) {
                        title = it
                        errorText = null
                    }
                },
                label = { Text("Gift idea") },
                placeholder = { Text("e.g., Ceramic matcha bowl set") },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("gift_title_input"),
                shape = RoundedCornerShape(16.dp),
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                OutlinedTextField(
                    value = priceText,
                    onValueChange = { raw ->
                        if (raw.matches(Regex("^\\d*(\\.\\d{0,2})?$"))) {
                            priceText = raw
                        }
                    },
                    label = { Text("Price") },
                    placeholder = { Text("0.00") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.weight(0.9f),
                    shape = RoundedCornerShape(16.dp),
                )
                OutlinedTextField(
                    value = storeOrLink,
                    onValueChange = { if (it.length <= FieldLimits.STORE_MAX) storeOrLink = it },
                    label = { Text("Store or link") },
                    placeholder = { Text("Local shop / URL") },
                    singleLine = true,
                    modifier = Modifier.weight(1.4f),
                    shape = RoundedCornerShape(16.dp),
                )
            }

            Text("Category", style = MaterialTheme.typography.titleSmall)
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                GiftCategory.entries.forEach { cat ->
                    FilterChip(
                        selected = category == cat,
                        onClick = { category = cat },
                        label = { Text(cat.label) },
                        shape = RoundedCornerShape(50),
                    )
                }
            }

            Text("Status", style = MaterialTheme.typography.titleSmall)
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                GiftStatus.entries.forEach { st ->
                    FilterChip(
                        selected = status == st,
                        onClick = { status = st },
                        label = { Text(st.label) },
                        shape = RoundedCornerShape(50),
                    )
                }
            }

            OutlinedTextField(
                value = notes,
                onValueChange = { if (it.length <= FieldLimits.GIFT_NOTES_MAX) notes = it },
                label = { Text("Notes (color, size, wrap ideas)") },
                minLines = 2,
                maxLines = 4,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
            )

            if (errorText != null) {
                Text(errorText.orEmpty(), color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                OutlinedButton(
                    onClick = onDismiss,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(50),
                ) { Text("Cancel") }
                Button(
                    onClick = {
                        val person = selectedBirthday
                        if (person == null) {
                            errorText = "Add a birthday first."
                            return@Button
                        }
                        if (title.trim().isEmpty()) {
                            errorText = "Please enter a gift idea."
                            return@Button
                        }
                        val parsedPrice = priceText.toDoubleOrNull()?.coerceIn(0.0, FieldLimits.MAX_PRICE) ?: 0.0
                        onSave(
                            (existing ?: GiftItem()).copy(
                                birthdayId = existing?.birthdayId ?: person.id,
                                personName = person.name,
                                title = title.trim(),
                                category = category.name,
                                price = parsedPrice,
                                storeOrLink = storeOrLink.trim(),
                                status = status.name,
                                notes = notes.trim(),
                            )
                        )
                    },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("save_gift_button"),
                    shape = RoundedCornerShape(50),
                ) { Text("Save Gift") }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun MessageEditorSheet(
    birthdays: List<Birthday>,
    preselectedBirthdayId: String?,
    existing: MessageDraft?,
    onDismiss: () -> Unit,
    onSave: (MessageDraft) -> Unit,
    onCopy: (String) -> Unit,
    onShare: (String, String) -> Unit,
    onDelete: ((String) -> Unit)? = null,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val isDark = isSystemInDarkTheme()
    val initialBirthday = birthdays.firstOrNull { it.id == (existing?.birthdayId ?: preselectedBirthdayId) }
        ?: birthdays.firstOrNull()

    val isEditing = existing != null && existing.id.isNotBlank()
    var selectedBirthday by remember { mutableStateOf(initialBirthday) }
    var personMenuOpen by remember { mutableStateOf(false) }
    var title by remember { mutableStateOf(existing?.title.orEmpty().ifBlank { "Birthday Card Note" }) }
    var tone by remember { mutableStateOf(existing?.toneEnum ?: DraftTone.HEARTFELT) }
    var body by remember { mutableStateOf(existing?.body.orEmpty()) }
    var sent by remember { mutableStateOf(existing?.sent ?: false) }
    var errorText by remember { mutableStateOf<String?>(null) }

    val cardPalette = (selectedBirthday?.accentThemeEnum ?: AccentTheme.CORAL).toPalette(isDark)
    val templatesForTone = remember(tone) { MessageTemplates.all.filter { it.tone == tone } }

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
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = if (!isEditing) "Draft a Wish" else "Edit Draft",
                    style = MaterialTheme.typography.headlineMedium,
                )
                if (isEditing && onDelete != null) {
                    TextButton(onClick = { onDelete(existing!!.id) }) {
                        Text("Delete", color = MaterialTheme.colorScheme.error)
                    }
                }
            }

            if (!isEditing && birthdays.isNotEmpty()) {
                ExposedDropdownMenuBox(
                    expanded = personMenuOpen,
                    onExpandedChange = { personMenuOpen = !personMenuOpen },
                ) {
                    OutlinedTextField(
                        value = selectedBirthday?.name ?: "Choose person",
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("For") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(personMenuOpen) },
                        modifier = Modifier
                            .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                            .fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                    )
                    ExposedDropdownMenu(
                        expanded = personMenuOpen,
                        onDismissRequest = { personMenuOpen = false },
                    ) {
                        birthdays.forEach { person ->
                            DropdownMenuItem(
                                text = { Text(person.name) },
                                onClick = {
                                    selectedBirthday = person
                                    personMenuOpen = false
                                },
                            )
                        }
                    }
                }
            }

            OutlinedTextField(
                value = title,
                onValueChange = { if (it.length <= FieldLimits.DRAFT_TITLE_MAX) title = it },
                label = { Text("Draft label") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
            )

            Text("Tone", style = MaterialTheme.typography.titleSmall)
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                DraftTone.entries.forEach { t ->
                    FilterChip(
                        selected = tone == t,
                        onClick = { tone = t },
                        label = { Text(t.label) },
                        shape = RoundedCornerShape(50),
                    )
                }
            }

            // Quick template chips
            if (templatesForTone.isNotEmpty()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    templatesForTone.forEach { template ->
                        OutlinedButton(
                            onClick = {
                                val age = selectedBirthday?.let {
                                    BirthdayUtils.turningAge(it.month.toInt(), it.day.toInt(), it.birthYear)
                                }
                                body = MessageTemplates.format(
                                    template,
                                    selectedBirthday?.name.orEmpty(),
                                    age,
                                )
                                title = template.title
                                errorText = null
                            },
                            shape = RoundedCornerShape(50),
                        ) {
                            Icon(Icons.Rounded.AutoAwesome, contentDescription = null)
                            Spacer(Modifier.width(6.dp))
                            Text("Use: ${template.title}")
                        }
                    }
                }
            }

            OutlinedTextField(
                value = body,
                onValueChange = {
                    if (it.length <= FieldLimits.DRAFT_BODY_MAX) {
                        body = it
                        errorText = null
                    }
                },
                label = { Text("Your message") },
                placeholder = { Text("Write something warm, funny, or unforgettable...") },
                minLines = 4,
                maxLines = 8,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("message_body_input"),
                shape = RoundedCornerShape(16.dp),
            )

            // Live handwritten keepsake card preview
            if (body.isNotBlank()) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(22.dp),
                    color = cardPalette.container,
                    border = BorderStroke(1.5.dp, cardPalette.border),
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Text(
                            text = "KEEPSAKE CARD PREVIEW",
                            style = MaterialTheme.typography.labelSmall,
                            color = cardPalette.accent,
                        )
                        Text(
                            text = body,
                            style = MaterialTheme.typography.bodyLarge.copy(
                                fontFamily = CaveatFontFamily,
                                fontSize = 22.sp,
                                lineHeight = 27.sp,
                            ),
                            color = MaterialTheme.colorScheme.onBackground,
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = MaterialTheme.colorScheme.tertiary)
                    Text("Mark as sent", style = MaterialTheme.typography.bodyMedium)
                }
                Switch(checked = sent, onCheckedChange = { sent = it })
            }

            if (body.isNotBlank()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    OutlinedButton(
                        onClick = { onCopy(body) },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(50),
                    ) {
                        Icon(Icons.Rounded.ContentCopy, contentDescription = null)
                        Spacer(Modifier.width(6.dp))
                        Text("Copy")
                    }
                    OutlinedButton(
                        onClick = { onShare(selectedBirthday?.name.orEmpty(), body) },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(50),
                    ) {
                        Icon(Icons.Rounded.Share, contentDescription = null)
                        Spacer(Modifier.width(6.dp))
                        Text("Share")
                    }
                }
            }

            if (errorText != null) {
                Text(errorText.orEmpty(), color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                OutlinedButton(
                    onClick = onDismiss,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(50),
                ) { Text("Cancel") }
                Button(
                    onClick = {
                        val person = selectedBirthday
                        if (person == null) {
                            errorText = "Add a birthday first."
                            return@Button
                        }
                        if (body.trim().isEmpty()) {
                            errorText = "Write a short message first."
                            return@Button
                        }
                        onSave(
                            (existing ?: MessageDraft()).copy(
                                birthdayId = existing?.birthdayId ?: person.id,
                                personName = person.name,
                                title = title.trim().ifBlank { "Birthday Wish" },
                                tone = tone.name,
                                body = body.trim(),
                                sent = sent,
                            )
                        )
                    },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("save_draft_button"),
                    shape = RoundedCornerShape(50),
                ) { Text("Save Draft") }
            }
            Spacer(Modifier.height(4.dp))
        }
    }
}
