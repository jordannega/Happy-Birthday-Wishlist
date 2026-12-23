package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.AccentTheme
import com.example.data.Birthday
import com.example.data.DraftTone
import com.example.data.MessageDraft
import com.example.data.MessageTemplates
import com.example.ui.components.SectionHeader
import com.example.ui.components.StationeryEmptyState
import com.example.ui.theme.CaveatFontFamily
import com.example.ui.theme.toPalette

@Composable
fun MessagesScreen(
    birthdays: List<Birthday>,
    drafts: List<MessageDraft>,
    onNewDraft: (preselectedBody: String?, title: String?, tone: DraftTone?) -> Unit,
    onEditDraft: (MessageDraft) -> Unit,
    onToggleSent: (MessageDraft) -> Unit,
    onCopyText: (String) -> Unit,
    onShareText: (String, String) -> Unit,
    onAddBirthday: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var toneFilter by remember { mutableStateOf<DraftTone?>(null) }
    val filteredDrafts = remember(drafts, toneFilter) {
        drafts
            .filter { toneFilter == null || it.toneEnum == toneFilter }
            .sortedWith(compareBy<MessageDraft> { it.sent }.thenBy { it.personName.lowercase() })
    }
    val themeByBirthdayId = remember(birthdays) {
        birthdays.associate { it.id to it.accentThemeEnum }
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 104.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Wish Studio",
                        style = MaterialTheme.typography.displayMedium,
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                    Text(
                        text = "Draft heartfelt notes ahead of the big day.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                if (birthdays.isNotEmpty()) {
                    Button(
                        onClick = { onNewDraft(null, null, null) },
                        shape = RoundedCornerShape(50),
                        modifier = Modifier.testTag("new_draft_button"),
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Write")
                    }
                }
            }
        }

        if (birthdays.isEmpty()) {
            item {
                StationeryEmptyState(
                    imageRes = R.drawable.img_empty_wishlist,
                    title = "No recipients yet",
                    message = "Add a birthday first so you can draft, save, and share personalized wishes here.",
                    ctaLabel = "Add Birthday",
                    onCtaClick = onAddBirthday,
                )
            }
        } else {
            // Tone filters
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    FilterChip(
                        selected = toneFilter == null,
                        onClick = { toneFilter = null },
                        label = { Text("All (${drafts.size})") },
                        shape = RoundedCornerShape(50),
                    )
                    DraftTone.entries.forEach { t ->
                        FilterChip(
                            selected = toneFilter == t,
                            onClick = { toneFilter = t },
                            label = { Text(t.label) },
                            shape = RoundedCornerShape(50),
                        )
                    }
                }
            }

            // Starters carousel
            item {
                SectionHeader(title = "Quick Starters", subtitle = "Tap any card to open in the editor")
            }
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    MessageTemplates.all.forEach { template ->
                        Surface(
                            modifier = Modifier
                                .width(230.dp)
                                .clickable { onNewDraft(template.body, template.title, template.tone) },
                            shape = RoundedCornerShape(20.dp),
                            color = MaterialTheme.colorScheme.surfaceContainer,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Text(
                                    text = template.tone.label.uppercase(),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary,
                                )
                                Text(template.title, style = MaterialTheme.typography.titleSmall)
                                Text(
                                    text = template.body,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 3,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                    }
                }
            }

            item {
                SectionHeader(
                    title = "Saved Drafts",
                    subtitle = "${drafts.count { it.sent }} sent · ${drafts.count { !it.sent }} ready",
                )
            }

            if (filteredDrafts.isEmpty()) {
                item {
                    StationeryEmptyState(
                        imageRes = R.drawable.img_empty_wishlist,
                        title = "Your inkwell is ready",
                        message = "Draft a message whenever inspiration strikes — then copy or share it right on their birthday.",
                        ctaLabel = "Write First Wish",
                        onCtaClick = { onNewDraft(null, null, null) },
                    )
                }
            } else {
                items(filteredDrafts, key = { it.id }) { draft ->
                    WishKeepsakeCard(
                        draft = draft,
                        accentTheme = themeByBirthdayId[draft.birthdayId] ?: AccentTheme.CORAL,
                        onEdit = { onEditDraft(draft) },
                        onToggleSent = { onToggleSent(draft) },
                        onCopy = { onCopyText(draft.body) },
                        onShare = { onShareText(draft.personName, draft.body) },
                    )
                }
            }
        }
    }
}

@Composable
fun WishKeepsakeCard(
    draft: MessageDraft,
    accentTheme: AccentTheme,
    onEdit: () -> Unit,
    onToggleSent: () -> Unit,
    onCopy: () -> Unit,
    onShare: () -> Unit,
) {
    val isDark = isSystemInDarkTheme()
    val palette = accentTheme.toPalette(isDark)
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onEdit),
        shape = RoundedCornerShape(24.dp),
        color = palette.container,
        border = BorderStroke(1.2.dp, palette.border),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "${draft.personName} · ${draft.toneEnum.label}",
                        style = MaterialTheme.typography.labelMedium,
                        color = palette.accent,
                    )
                    Text(
                        text = draft.title,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                }
                IconButton(onClick = onToggleSent) {
                    Icon(
                        imageVector = if (draft.sent) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                        contentDescription = if (draft.sent) "Mark as unsent" else "Mark as sent",
                        tint = if (draft.sent) MaterialTheme.colorScheme.tertiary else palette.accent,
                    )
                }
            }

            Text(
                text = draft.body,
                style = MaterialTheme.typography.bodyLarge.copy(
                    fontFamily = CaveatFontFamily,
                    fontSize = 21.sp,
                    lineHeight = 26.sp,
                ),
                color = MaterialTheme.colorScheme.onBackground,
                maxLines = 5,
                overflow = TextOverflow.Ellipsis,
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = if (draft.sent) MaterialTheme.colorScheme.tertiaryContainer else palette.softBadge,
                ) {
                    Text(
                        text = if (draft.sent) "Sent" else "Draft",
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        style = MaterialTheme.typography.labelSmall,
                        color = if (draft.sent) MaterialTheme.colorScheme.onTertiaryContainer else palette.accent,
                    )
                }
                Row {
                    IconButton(onClick = onCopy) {
                        Icon(
                            imageVector = Icons.Rounded.ContentCopy,
                            contentDescription = "Copy message",
                            tint = palette.accent,
                        )
                    }
                    IconButton(onClick = onShare) {
                        Icon(
                            imageVector = Icons.Rounded.Share,
                            contentDescription = "Share message",
                            tint = palette.accent,
                        )
                    }
                }
            }
        }
    }
}
