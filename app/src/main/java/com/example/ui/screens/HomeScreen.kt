package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Alarm
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.Birthday
import com.example.data.BirthdayUtils
import com.example.data.ChecklistItem
import com.example.data.GiftItem
import com.example.data.GiftStatus
import com.example.data.MessageDraft
import com.example.data.Relationship
import com.example.data.UiState
import com.example.ui.components.AlarmStatusPill
import com.example.ui.components.CountdownBadge
import com.example.ui.components.SectionHeader
import com.example.ui.components.StationeryEmptyState
import com.example.ui.components.WaxSealAvatar
import com.example.ui.components.styleArtworkColorFilter
import com.example.ui.theme.CaveatFontFamily
import com.example.ui.theme.FrauncesFontFamily
import com.example.ui.theme.LocalWishbookStyle
import com.example.ui.theme.toPalette

private enum class HomeFilter(val label: String) {
    ALL("All"),
    FAVORITES("Pinned"),
    THIS_MONTH("This Month"),
    FAMILY("Family"),
    FRIEND("Friends"),
    PARTNER("Partner"),
}

@Composable
fun HomeScreen(
    birthdaysState: UiState<List<Birthday>>,
    gifts: List<GiftItem>,
    checklists: List<ChecklistItem>,
    drafts: List<MessageDraft>,
    hasNotificationPermission: Boolean,
    onRequestNotificationPermission: () -> Unit,
    onOpenAlarms: () -> Unit,
    onOpenThemePicker: () -> Unit,
    onAddBirthday: () -> Unit,
    onOpenBirthday: (Birthday) -> Unit,
    onQuickAddGift: (Birthday) -> Unit,
    onQuickDraftWish: (Birthday) -> Unit,
    onToggleFavorite: (Birthday) -> Unit,
    modifier: Modifier = Modifier,
) {
    var searchQuery by remember { mutableStateOf("") }
    var activeFilter by remember { mutableStateOf(HomeFilter.ALL) }

    val birthdays = (birthdaysState as? UiState.Success)?.data.orEmpty()
    val sortedAll = remember(birthdays) {
        birthdays.sortedWith(
            compareBy<Birthday> { BirthdayUtils.daysUntil(it.month.toInt(), it.day.toInt()) }
                .thenBy { it.name.lowercase() }
        )
    }

    val spotlight = sortedAll.firstOrNull()
    val filtered by remember(sortedAll, searchQuery, activeFilter) {
        derivedStateOf {
            val currentMonth = BirthdayUtils.currentMonth()
            val q = searchQuery.trim().lowercase()
            sortedAll.filter { b ->
                val matchesQuery = q.isEmpty() ||
                    b.name.lowercase().contains(q) ||
                    b.notes.lowercase().contains(q) ||
                    b.relationshipEnum.label.lowercase().contains(q)
                val matchesFilter = when (activeFilter) {
                    HomeFilter.ALL -> true
                    HomeFilter.FAVORITES -> b.favorite
                    HomeFilter.THIS_MONTH -> b.month.toInt() == currentMonth
                    HomeFilter.FAMILY -> b.relationshipEnum == Relationship.FAMILY
                    HomeFilter.FRIEND -> b.relationshipEnum == Relationship.FRIEND
                    HomeFilter.PARTNER -> b.relationshipEnum == Relationship.PARTNER
                }
                matchesQuery && matchesFilter
            }
        }
    }

    val pendingGiftsCount = remember(gifts) { gifts.count { it.statusEnum == GiftStatus.IDEA } }
    val activeAlarmsCount = remember(birthdays) { birthdays.count { it.alarmEnabled } }
    val readyDraftsCount = remember(drafts) { drafts.count { !it.sent } }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 104.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        // Editorial hero header
        item {
            HeroBannerHeader(
                totalCount = birthdays.size,
                activeAlarmsCount = activeAlarmsCount,
                pendingGiftsCount = pendingGiftsCount,
                readyDraftsCount = readyDraftsCount,
                onOpenAlarms = onOpenAlarms,
                onOpenThemePicker = onOpenThemePicker,
            )
        }

        // Notification permission prompt banner
        if (!hasNotificationPermission) {
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.25f)),
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.NotificationsActive,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.secondary,
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Enable Birthday Alarms", style = MaterialTheme.typography.titleSmall)
                            Text(
                                "Allow notifications so Wishbook can alarm you before every birthday.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                            )
                        }
                        Button(
                            onClick = onRequestNotificationPermission,
                            shape = RoundedCornerShape(50),
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                        ) {
                            Text("Allow")
                        }
                    }
                }
            }
        }

        when (birthdaysState) {
            UiState.Loading -> {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 48.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                    }
                }
            }
            is UiState.Error -> {
                item {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(20.dp),
                        color = MaterialTheme.colorScheme.errorContainer,
                    ) {
                        Text(
                            text = birthdaysState.message,
                            modifier = Modifier.padding(16.dp),
                            color = MaterialTheme.colorScheme.onErrorContainer,
                            style = MaterialTheme.typography.bodyMedium,
                        )
                    }
                }
            }
            is UiState.Success -> {
                if (sortedAll.isEmpty()) {
                    item {
                        StationeryEmptyState(
                            imageRes = R.drawable.img_empty_wishlist,
                            title = "Your Wishbook awaits",
                            message = "Add your favorite people to unlock countdown alarms, gift checklists, and drafted birthday notes.",
                            ctaLabel = "Add First Birthday",
                            onCtaClick = onAddBirthday,
                        )
                    }
                } else {
                    if (spotlight != null) {
                        item {
                            SpotlightBirthdayCard(
                                birthday = spotlight,
                                giftCount = gifts.count { it.birthdayId == spotlight.id },
                                pendingChecks = checklists.count { it.birthdayId == spotlight.id && !it.completed },
                                draftCount = drafts.count { it.birthdayId == spotlight.id },
                                onOpen = { onOpenBirthday(spotlight) },
                                onAddGift = { onQuickAddGift(spotlight) },
                                onDraftWish = { onQuickDraftWish(spotlight) },
                            )
                        }
                    }

                    // Search bar
                    item {
                        OutlinedTextField(
                            value = searchQuery,
                            onValueChange = { searchQuery = it },
                            placeholder = { Text("Search names, cake flavors, gift hints...") },
                            leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                            trailingIcon = {
                                if (searchQuery.isNotEmpty()) {
                                    IconButton(onClick = { searchQuery = "" }) {
                                        Icon(Icons.Rounded.Close, contentDescription = "Clear search")
                                    }
                                }
                            },
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("home_search_input"),
                            shape = RoundedCornerShape(50),
                            colors = OutlinedTextFieldDefaults.colors(
                                unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                                focusedContainerColor = MaterialTheme.colorScheme.surface,
                                unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
                            ),
                        )
                    }

                    // Filter chips
                    item {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            HomeFilter.entries.forEach { filter ->
                                FilterChip(
                                    selected = activeFilter == filter,
                                    onClick = { activeFilter = filter },
                                    label = { Text(filter.label) },
                                    shape = RoundedCornerShape(50),
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                        selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                    ),
                                )
                            }
                        }
                    }

                    item {
                        SectionHeader(
                            title = if (activeFilter == HomeFilter.ALL) "Upcoming Birthdays" else activeFilter.label,
                            subtitle = "${filtered.size} saved",
                        )
                    }

                    if (filtered.isEmpty()) {
                        item {
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(20.dp),
                                color = MaterialTheme.colorScheme.surface,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            ) {
                                Text(
                                    text = "No birthdays match your filter yet.",
                                    modifier = Modifier.padding(20.dp),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    } else {
                        items(filtered, key = { it.id }) { birthday ->
                            BirthdayListCard(
                                birthday = birthday,
                                giftCount = gifts.count { it.birthdayId == birthday.id },
                                wrappedOrBoughtCount = gifts.count {
                                    it.birthdayId == birthday.id &&
                                        it.statusEnum in listOf(GiftStatus.BOUGHT, GiftStatus.WRAPPED, GiftStatus.GIFTED)
                                },
                                draftCount = drafts.count { it.birthdayId == birthday.id },
                                openCheckCount = checklists.count { it.birthdayId == birthday.id && !it.completed },
                                onClick = { onOpenBirthday(birthday) },
                                onToggleFavorite = { onToggleFavorite(birthday) },
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun HeroBannerHeader(
    totalCount: Int,
    activeAlarmsCount: Int,
    pendingGiftsCount: Int,
    readyDraftsCount: Int,
    onOpenAlarms: () -> Unit,
    onOpenThemePicker: () -> Unit,
) {
    val isDark = isSystemInDarkTheme()
    val currentStyle = LocalWishbookStyle.current
    val bgColor = MaterialTheme.colorScheme.background
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(28.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        tonalElevation = 1.dp,
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            Image(
                painter = painterResource(id = R.drawable.img_hero_celebration),
                contentDescription = "Stationery envelopes, ribbons, candles, and confetti",
                modifier = Modifier
                    .fillMaxWidth()
                    .height(176.dp),
                contentScale = ContentScale.Crop,
                alpha = if (isDark) 0.22f else 0.78f,
                colorFilter = styleArtworkColorFilter(currentStyle),
            )
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(176.dp)
                    .background(
                        Brush.horizontalGradient(
                            colors = if (isDark) {
                                listOf(
                                    MaterialTheme.colorScheme.surface.copy(alpha = 0.96f),
                                    MaterialTheme.colorScheme.surface.copy(alpha = 0.74f),
                                )
                            } else {
                                listOf(
                                    bgColor.copy(alpha = 0.97f),
                                    bgColor.copy(alpha = 0.76f),
                                    bgColor.copy(alpha = 0.14f),
                                )
                            }
                        )
                    )
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "every date, gift & wish",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontFamily = CaveatFontFamily,
                                fontSize = 20.sp,
                            ),
                            color = MaterialTheme.colorScheme.primary,
                        )
                        Text(
                            text = "Wishbook",
                            style = MaterialTheme.typography.displayMedium,
                            color = MaterialTheme.colorScheme.onBackground,
                        )
                        Text(
                            text = "$totalCount special dates kept close",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.92f),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        ) {
                            IconButton(
                                onClick = onOpenThemePicker,
                                modifier = Modifier.testTag("open_theme_picker_button"),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Palette,
                                    contentDescription = "Choose app color style",
                                    tint = MaterialTheme.colorScheme.primary,
                                )
                            }
                        }
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.92f),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        ) {
                            IconButton(
                                onClick = onOpenAlarms,
                                modifier = Modifier.testTag("open_alarms_button"),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Alarm,
                                    contentDescription = "Alarms and settings",
                                    tint = MaterialTheme.colorScheme.primary,
                                )
                            }
                        }
                    }
                }

                Spacer(Modifier.height(2.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    HeroMetricPill("$activeAlarmsCount alarms")
                    HeroMetricPill("$pendingGiftsCount gifts")
                    HeroMetricPill("$readyDraftsCount wishes")
                }
            }
        }
    }
}

@Composable
private fun HeroMetricPill(text: String) {
    Surface(
        shape = RoundedCornerShape(50),
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.88f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Text(
            text = text,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
            color = MaterialTheme.colorScheme.onSurface,
        )
    }
}

@Composable
private fun SpotlightBirthdayCard(
    birthday: Birthday,
    giftCount: Int,
    pendingChecks: Int,
    draftCount: Int,
    onOpen: () -> Unit,
    onAddGift: () -> Unit,
    onDraftWish: () -> Unit,
) {
    val isDark = isSystemInDarkTheme()
    val palette = birthday.accentThemeEnum.toPalette(isDark)
    val days = BirthdayUtils.daysUntil(birthday.month.toInt(), birthday.day.toInt())
    val age = BirthdayUtils.turningAge(birthday.month.toInt(), birthday.day.toInt(), birthday.birthYear)
    val zodiac = BirthdayUtils.zodiacSign(birthday.month.toInt(), birthday.day.toInt())

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onOpen)
            .testTag("spotlight_birthday_card"),
        shape = RoundedCornerShape(26.dp),
        color = palette.container,
        border = BorderStroke(1.5.dp, palette.border),
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = palette.accent,
                ) {
                    Text(
                        text = if (days == 0) "IT'S PARTY DAY!" else "NEXT UP",
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = palette.onAccent,
                    )
                }
                Text(
                    text = "${BirthdayUtils.formatMonthDay(birthday.month.toInt(), birthday.day.toInt())} · $zodiac",
                    style = MaterialTheme.typography.labelMedium,
                    color = palette.accent,
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                WaxSealAvatar(
                    name = birthday.name,
                    accentTheme = birthday.accentThemeEnum,
                    size = 62.dp,
                    showSparkle = days <= 7,
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = birthday.name,
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onBackground,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    val subtitle = buildString {
                        append(BirthdayUtils.countdownHeadline(days))
                        if (age != null) append(" · Turning $age")
                    }
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = palette.accent,
                    )
                    Text(
                        text = "$giftCount gifts · $pendingChecks to buy · $draftCount wishes",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Text(
                    text = if (days == 0) "★" else days.toString(),
                    style = MaterialTheme.typography.displayLarge.copy(
                        fontFamily = FrauncesFontFamily,
                        fontSize = 38.sp,
                    ),
                    color = palette.accent,
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OutlinedButton(
                    onClick = onDraftWish,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(50),
                    border = BorderStroke(1.dp, palette.accent.copy(alpha = 0.5f)),
                ) {
                    Icon(Icons.Rounded.EditNote, contentDescription = null, tint = palette.accent, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Draft Wish", color = palette.accent, maxLines = 1)
                }
                Button(
                    onClick = onAddGift,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(50),
                    colors = ButtonDefaults.buttonColors(containerColor = palette.accent, contentColor = palette.onAccent),
                ) {
                    Icon(Icons.Rounded.CardGiftcard, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Add Gift", maxLines = 1)
                }
            }
        }
    }
}

@Composable
private fun BirthdayListCard(
    birthday: Birthday,
    giftCount: Int,
    wrappedOrBoughtCount: Int,
    draftCount: Int,
    openCheckCount: Int,
    onClick: () -> Unit,
    onToggleFavorite: () -> Unit,
) {
    val isDark = isSystemInDarkTheme()
    val palette = birthday.accentThemeEnum.toPalette(isDark)
    val days = BirthdayUtils.daysUntil(birthday.month.toInt(), birthday.day.toInt())
    val age = BirthdayUtils.turningAge(birthday.month.toInt(), birthday.day.toInt(), birthday.birthYear)

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag("birthday_card_${birthday.id}"),
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, if (days <= 7) palette.border else MaterialTheme.colorScheme.outlineVariant),
        tonalElevation = 1.dp,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 14.dp, end = 6.dp, top = 12.dp, bottom = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            WaxSealAvatar(
                name = birthday.name,
                accentTheme = birthday.accentThemeEnum,
                size = 50.dp,
                showSparkle = birthday.favorite,
            )

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        text = birthday.name,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false),
                    )
                    CountdownBadge(daysUntil = days, accentTheme = birthday.accentThemeEnum)
                }

                val meta = buildString {
                    append(BirthdayUtils.formatMonthDay(birthday.month.toInt(), birthday.day.toInt()))
                    if (age != null) append(" · Turns $age")
                    append(" · ${birthday.relationshipEnum.label}")
                }
                Text(
                    text = meta,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    AlarmStatusPill(
                        enabled = birthday.alarmEnabled,
                        timeText = BirthdayUtils.formatTime(birthday.alarmHour.toInt(), birthday.alarmMinute.toInt()),
                        accentTheme = birthday.accentThemeEnum,
                    )
                    if (giftCount > 0) {
                        MiniChip("$wrappedOrBoughtCount/$giftCount gifts")
                    }
                    if (openCheckCount > 0) {
                        MiniChip("$openCheckCount left")
                    }
                    if (draftCount > 0) {
                        MiniChip("$draftCount note${if (draftCount == 1) "" else "s"}")
                    }
                }
            }

            IconButton(onClick = onToggleFavorite) {
                Icon(
                    imageVector = if (birthday.favorite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                    contentDescription = if (birthday.favorite) "Unpin birthday" else "Pin birthday",
                    tint = if (birthday.favorite) palette.accent else MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun MiniChip(text: String) {
    Surface(
        shape = RoundedCornerShape(50),
        color = MaterialTheme.colorScheme.surfaceContainer,
    ) {
        Text(
            text = text,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}
