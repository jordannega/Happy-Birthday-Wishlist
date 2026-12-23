package com.example.ui

import android.Manifest
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Cake
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.CardGiftcard
import androidx.compose.material.icons.outlined.EditNote
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Cake
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.R
import com.example.alarms.AlarmPreferences
import com.example.alarms.BirthdayAlarmScheduler
import com.example.auth.signOutUser
import com.example.data.Birthday
import com.example.data.GiftItem
import com.example.data.MessageDraft
import com.example.data.UiState
import com.example.data.WishbookRepository
import com.example.ui.components.BirthdayEditorSheet
import com.example.ui.components.ConfettiBurstOverlay
import com.example.ui.components.GiftEditorSheet
import com.example.ui.components.MessageEditorSheet
import com.example.ui.components.ThemeStyleSheet
import com.example.ui.screens.AlarmsScreen
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.BirthdayDetailScreen
import com.example.ui.screens.CalendarScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.MessagesScreen
import com.example.ui.screens.PrepScreen
import com.example.ui.theme.WishbookStyle
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore

private enum class MainTab(
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
) {
    BIRTHDAYS("Birthdays", Icons.Rounded.Cake, Icons.Outlined.Cake),
    CALENDAR("Calendar", Icons.Rounded.CalendarMonth, Icons.Outlined.CalendarMonth),
    PREP("Gifts & List", Icons.Rounded.CardGiftcard, Icons.Outlined.CardGiftcard),
    WISHES("Wishes", Icons.Rounded.EditNote, Icons.Outlined.EditNote),
}

@Composable
fun WishbookApp(
    deepLinkBirthdayId: String?,
    onDeepLinkConsumed: () -> Unit,
    currentStyle: WishbookStyle,
    onSelectStyle: (WishbookStyle) -> Unit,
) {
    var currentUser by remember { mutableStateOf(Firebase.auth.currentUser) }

    DisposableEffect(Unit) {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            currentUser = auth.currentUser
        }
        Firebase.auth.addAuthStateListener(listener)
        onDispose { Firebase.auth.removeAuthStateListener(listener) }
    }

    val user = currentUser
    if (user == null) {
        AuthScreen(
            currentStyle = currentStyle,
            onSelectStyle = onSelectStyle,
            onAuthSuccess = { currentUser = Firebase.auth.currentUser },
        )
    } else {
        key(user.uid) {
            AuthenticatedWishbookShell(
                currentUserId = user.uid,
                userEmail = user.email,
                deepLinkBirthdayId = deepLinkBirthdayId,
                onDeepLinkConsumed = onDeepLinkConsumed,
                currentStyle = currentStyle,
                onSelectStyle = onSelectStyle,
            )
        }
    }
}

@Composable
private fun AuthenticatedWishbookShell(
    currentUserId: String,
    userEmail: String?,
    deepLinkBirthdayId: String?,
    onDeepLinkConsumed: () -> Unit,
    currentStyle: WishbookStyle,
    onSelectStyle: (WishbookStyle) -> Unit,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }
    val snackbarHostState = remember { SnackbarHostState() }

    val vm: WishbookViewModel = viewModel(
        key = currentUserId,
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY]) {
                    "APPLICATION_KEY missing from CreationExtras"
                }
                val databaseId = app.getString(R.string.firestore_database_id)
                val db = FirebaseFirestore.getInstance(databaseId)
                WishbookViewModel(WishbookRepository(db), currentUserId)
            }
        },
    )

    val birthdaysState by vm.birthdaysState.collectAsStateWithLifecycle()
    val giftsState by vm.giftsState.collectAsStateWithLifecycle()
    val checklistsState by vm.checklistsState.collectAsStateWithLifecycle()
    val draftsState by vm.draftsState.collectAsStateWithLifecycle()

    val birthdays = (birthdaysState as? UiState.Success)?.data.orEmpty()
    val gifts = (giftsState as? UiState.Success)?.data.orEmpty()
    val checklists = (checklistsState as? UiState.Success)?.data.orEmpty()
    val drafts = (draftsState as? UiState.Success)?.data.orEmpty()

    var currentTab by remember { mutableStateOf(MainTab.BIRTHDAYS) }
    var selectedBirthdayId by remember { mutableStateOf<String?>(null) }
    var showAlarmsScreen by remember { mutableStateOf(false) }
    var showThemeSheet by remember { mutableStateOf(false) }

    var editingBirthday by remember { mutableStateOf<Birthday?>(null) }
    var showBirthdaySheet by remember { mutableStateOf(false) }

    var editingGift by remember { mutableStateOf<GiftItem?>(null) }
    var giftPreselectedBirthdayId by remember { mutableStateOf<String?>(null) }
    var showGiftSheet by remember { mutableStateOf(false) }

    var editingDraft by remember { mutableStateOf<MessageDraft?>(null) }
    var draftPreselectedBirthdayId by remember { mutableStateOf<String?>(null) }
    var showDraftSheet by remember { mutableStateOf(false) }

    var confettiTrigger by remember { mutableIntStateOf(0) }
    var defaults by remember { mutableStateOf(AlarmPreferences.loadDefaults(context)) }
    var hasNotificationPermission by remember {
        mutableStateOf(BirthdayAlarmScheduler.hasNotificationPermission(context))
    }
    var canScheduleExactAlarms by remember {
        mutableStateOf(BirthdayAlarmScheduler.canScheduleExactAlarms(context))
    }

    val notificationLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) { granted ->
        hasNotificationPermission = granted
        vm.notifyMessage(
            if (granted) "Birthday alarm notifications enabled!"
            else "Notifications denied — enable them anytime in Alarms & Settings."
        )
    }

    // Keep real Android AlarmManager in sync with Firestore birthday list
    LaunchedEffect(birthdaysState) {
        if (birthdaysState is UiState.Success) {
            BirthdayAlarmScheduler.syncAllAlarms(
                context = context.applicationContext,
                birthdays = (birthdaysState as UiState.Success<List<Birthday>>).data,
            )
        }
    }

    // Refresh permission checks when returning from settings
    LaunchedEffect(showAlarmsScreen) {
        hasNotificationPermission = BirthdayAlarmScheduler.hasNotificationPermission(context)
        canScheduleExactAlarms = BirthdayAlarmScheduler.canScheduleExactAlarms(context)
    }

    // Handle notification tap deep-link
    LaunchedEffect(deepLinkBirthdayId, birthdays) {
        if (!deepLinkBirthdayId.isNullOrBlank() && birthdays.any { it.id == deepLinkBirthdayId }) {
            selectedBirthdayId = deepLinkBirthdayId
            showAlarmsScreen = false
            onDeepLinkConsumed()
        }
    }

    // Collect one-shot UI events
    LaunchedEffect(vm) {
        vm.events.collect { event ->
            when (event) {
                is WishbookEvent.Snackbar -> snackbarHostState.showSnackbar(event.message)
                WishbookEvent.Celebrate -> confettiTrigger++
            }
        }
    }

    fun copyToClipboard(text: String) {
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
        clipboard?.setPrimaryClip(ClipData.newPlainText("Birthday Wish", text))
        vm.notifyMessage("Copied wish to clipboard!")
    }

    fun shareWish(personName: String, text: String) {
        val sendIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, "Happy Birthday, $personName!")
            putExtra(Intent.EXTRA_TEXT, text)
        }
        context.startActivity(Intent.createChooser(sendIntent, "Send Birthday Wish"))
    }

    fun requestNotificationAccess() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            notificationLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        } else {
            hasNotificationPermission = true
        }
    }

    fun openExactAlarmSettings() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val intent = Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM).apply {
                data = Uri.parse("package:${context.packageName}")
            }
            context.startActivity(intent)
        }
    }

    val activeDetailBirthday = birthdays.firstOrNull { it.id == selectedBirthdayId }
    val showBottomOrRailNav = activeDetailBirthday == null && !showAlarmsScreen

    Box(modifier = Modifier.fillMaxSize()) {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val isExpanded = maxWidth >= 700.dp

            Scaffold(
                modifier = Modifier.fillMaxSize(),
                containerColor = MaterialTheme.colorScheme.background,
                contentWindowInsets = WindowInsets.safeDrawing,
                snackbarHost = { SnackbarHost(snackbarHostState) },
                floatingActionButton = {
                    if (showBottomOrRailNav && currentTab == MainTab.BIRTHDAYS) {
                        ExtendedFloatingActionButton(
                            onClick = {
                                editingBirthday = null
                                showBirthdaySheet = true
                            },
                            icon = { Icon(Icons.Rounded.Add, contentDescription = null) },
                            text = { Text("Add Birthday") },
                            shape = RoundedCornerShape(50),
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier.testTag("fab_add_birthday"),
                        )
                    }
                },
                bottomBar = {
                    if (showBottomOrRailNav && !isExpanded) {
                        NavigationBar(
                            containerColor = MaterialTheme.colorScheme.surface,
                            windowInsets = WindowInsets.navigationBars,
                        ) {
                            MainTab.entries.forEach { tab ->
                                val selected = currentTab == tab
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = { currentTab = tab },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                            contentDescription = tab.label,
                                        )
                                    },
                                    label = { Text(tab.label) },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = MaterialTheme.colorScheme.primary,
                                        selectedTextColor = MaterialTheme.colorScheme.primary,
                                        indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                                    ),
                                )
                            }
                        }
                    }
                },
            ) { innerPadding ->
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                ) {
                    if (showBottomOrRailNav && isExpanded) {
                        NavigationRail(
                            modifier = Modifier.fillMaxHeight(),
                            containerColor = MaterialTheme.colorScheme.surface,
                        ) {
                            MainTab.entries.forEach { tab ->
                                val selected = currentTab == tab
                                NavigationRailItem(
                                    selected = selected,
                                    onClick = { currentTab = tab },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                            contentDescription = tab.label,
                                        )
                                    },
                                    label = { Text(tab.label) },
                                )
                            }
                        }
                    }

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight(),
                        contentAlignment = Alignment.TopCenter,
                    ) {
                        val contentModifier = if (isExpanded) Modifier.widthIn(max = 760.dp) else Modifier

                        when {
                            showAlarmsScreen -> {
                                AlarmsScreen(
                                    birthdays = birthdays,
                                    userEmail = userEmail,
                                    currentStyle = currentStyle,
                                    onSelectStyle = onSelectStyle,
                                    hasNotificationPermission = hasNotificationPermission,
                                    canScheduleExactAlarms = canScheduleExactAlarms,
                                    defaults = defaults,
                                    onUpdateDefaults = { updated ->
                                        defaults = updated
                                        AlarmPreferences.saveDefaults(context, updated)
                                    },
                                    onRequestNotificationPermission = ::requestNotificationAccess,
                                    onOpenExactAlarmSettings = ::openExactAlarmSettings,
                                    onSendTestAlarm = {
                                        if (!hasNotificationPermission) {
                                            requestNotificationAccess()
                                        } else {
                                            BirthdayAlarmScheduler.sendTestAlarmNotification(context, defaults.soundEnabled)
                                            vm.notifyMessage("Test birthday alarm sent!")
                                            confettiTrigger++
                                        }
                                    },
                                    onOpenBirthday = { person ->
                                        showAlarmsScreen = false
                                        selectedBirthdayId = person.id
                                    },
                                    onSignOut = {
                                        signOutUser(
                                            credentialManager = credentialManager,
                                            scope = scope,
                                            onBeforeSignOut = { BirthdayAlarmScheduler.cancelAllAlarms(context) },
                                        )
                                    },
                                    onBack = { showAlarmsScreen = false },
                                    modifier = contentModifier,
                                )
                            }

                            activeDetailBirthday != null -> {
                                val personGifts = gifts.filter { it.birthdayId == activeDetailBirthday.id }
                                val personChecks = checklists.filter { it.birthdayId == activeDetailBirthday.id }
                                val personDrafts = drafts.filter { it.birthdayId == activeDetailBirthday.id }
                                BirthdayDetailScreen(
                                    birthday = activeDetailBirthday,
                                    gifts = personGifts,
                                    checklists = personChecks,
                                    drafts = personDrafts,
                                    onBack = { selectedBirthdayId = null },
                                    onEditBirthday = {
                                        editingBirthday = activeDetailBirthday
                                        showBirthdaySheet = true
                                    },
                                    onDeleteBirthday = {
                                        vm.deleteBirthday(activeDetailBirthday) {
                                            selectedBirthdayId = null
                                        }
                                    },
                                    onToggleFavorite = { vm.toggleFavorite(activeDetailBirthday) },
                                    onAddGift = {
                                        editingGift = null
                                        giftPreselectedBirthdayId = activeDetailBirthday.id
                                        showGiftSheet = true
                                    },
                                    onEditGift = { gift ->
                                        editingGift = gift
                                        giftPreselectedBirthdayId = gift.birthdayId
                                        showGiftSheet = true
                                    },
                                    onCycleGiftStatus = { gift -> vm.setGiftStatus(gift, gift.statusEnum.next()) },
                                    onSaveChecklistItem = { item -> vm.saveChecklistItem(item) },
                                    onToggleChecklistItem = { item -> vm.toggleChecklistItem(item) },
                                    onDeleteChecklistItem = { id -> vm.deleteChecklistItem(id) },
                                    onAddDraft = {
                                        editingDraft = null
                                        draftPreselectedBirthdayId = activeDetailBirthday.id
                                        showDraftSheet = true
                                    },
                                    onEditDraft = { draft ->
                                        editingDraft = draft
                                        draftPreselectedBirthdayId = draft.birthdayId
                                        showDraftSheet = true
                                    },
                                    onToggleDraftSent = { draft -> vm.toggleDraftSent(draft) },
                                    onCopyText = ::copyToClipboard,
                                    onShareText = ::shareWish,
                                    modifier = contentModifier,
                                )
                            }

                            else -> {
                                when (currentTab) {
                                    MainTab.BIRTHDAYS -> HomeScreen(
                                        birthdaysState = birthdaysState,
                                        gifts = gifts,
                                        checklists = checklists,
                                        drafts = drafts,
                                        hasNotificationPermission = hasNotificationPermission,
                                        onRequestNotificationPermission = ::requestNotificationAccess,
                                        onOpenAlarms = { showAlarmsScreen = true },
                                        onOpenThemePicker = { showThemeSheet = true },
                                        onAddBirthday = {
                                            editingBirthday = null
                                            showBirthdaySheet = true
                                        },
                                        onOpenBirthday = { selectedBirthdayId = it.id },
                                        onQuickAddGift = { person ->
                                            editingGift = null
                                            giftPreselectedBirthdayId = person.id
                                            showGiftSheet = true
                                        },
                                        onQuickDraftWish = { person ->
                                            editingDraft = null
                                            draftPreselectedBirthdayId = person.id
                                            showDraftSheet = true
                                        },
                                        onToggleFavorite = { vm.toggleFavorite(it) },
                                        modifier = contentModifier,
                                    )

                                    MainTab.CALENDAR -> CalendarScreen(
                                        birthdays = birthdays,
                                        onOpenBirthday = { selectedBirthdayId = it.id },
                                        onAddBirthday = {
                                            editingBirthday = null
                                            showBirthdaySheet = true
                                        },
                                        modifier = contentModifier,
                                    )

                                    MainTab.PREP -> PrepScreen(
                                        birthdays = birthdays,
                                        gifts = gifts,
                                        checklists = checklists,
                                        onAddGift = {
                                            editingGift = null
                                            giftPreselectedBirthdayId = birthdays.firstOrNull()?.id
                                            showGiftSheet = true
                                        },
                                        onEditGift = { gift ->
                                            editingGift = gift
                                            giftPreselectedBirthdayId = gift.birthdayId
                                            showGiftSheet = true
                                        },
                                        onCycleGiftStatus = { gift -> vm.setGiftStatus(gift, gift.statusEnum.next()) },
                                        onSaveChecklistItem = { item -> vm.saveChecklistItem(item) },
                                        onToggleChecklistItem = { item -> vm.toggleChecklistItem(item) },
                                        onDeleteChecklistItem = { id -> vm.deleteChecklistItem(id) },
                                        onAddBirthday = {
                                            editingBirthday = null
                                            showBirthdaySheet = true
                                        },
                                        modifier = contentModifier,
                                    )

                                    MainTab.WISHES -> MessagesScreen(
                                        birthdays = birthdays,
                                        drafts = drafts,
                                        onNewDraft = { templateBody, templateTitle, templateTone ->
                                            val defaultPerson = birthdays.firstOrNull()
                                            editingDraft = if (templateBody != null) {
                                                val formatted = templateBody
                                                    .replace("{name}", defaultPerson?.name ?: "friend")
                                                    .replace("{age}", "")
                                                MessageDraft(
                                                    birthdayId = defaultPerson?.id.orEmpty(),
                                                    personName = defaultPerson?.name.orEmpty(),
                                                    title = templateTitle.orEmpty(),
                                                    tone = (templateTone ?: com.example.data.DraftTone.HEARTFELT).name,
                                                    body = formatted,
                                                )
                                            } else null
                                            draftPreselectedBirthdayId = defaultPerson?.id
                                            showDraftSheet = true
                                        },
                                        onEditDraft = { draft ->
                                            editingDraft = draft
                                            draftPreselectedBirthdayId = draft.birthdayId
                                            showDraftSheet = true
                                        },
                                        onToggleSent = { draft -> vm.toggleDraftSent(draft) },
                                        onCopyText = ::copyToClipboard,
                                        onShareText = ::shareWish,
                                        onAddBirthday = {
                                            editingBirthday = null
                                            showBirthdaySheet = true
                                        },
                                        modifier = contentModifier,
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Celebration confetti overlay
        ConfettiBurstOverlay(triggerId = confettiTrigger)
    }

    if (showBirthdaySheet) {
        BirthdayEditorSheet(
            existing = editingBirthday,
            defaults = defaults,
            onDismiss = { showBirthdaySheet = false },
            onSave = { model ->
                vm.saveBirthday(model) {
                    showBirthdaySheet = false
                }
            },
        )
    }

    if (showGiftSheet) {
        GiftEditorSheet(
            birthdays = birthdays,
            preselectedBirthdayId = giftPreselectedBirthdayId,
            existing = editingGift,
            onDismiss = { showGiftSheet = false },
            onSave = { gift ->
                vm.saveGift(gift) {
                    showGiftSheet = false
                }
            },
            onDelete = { giftId ->
                vm.deleteGift(giftId)
                showGiftSheet = false
            },
        )
    }

    if (showDraftSheet) {
        MessageEditorSheet(
            birthdays = birthdays,
            preselectedBirthdayId = draftPreselectedBirthdayId,
            existing = editingDraft,
            onDismiss = { showDraftSheet = false },
            onSave = { draft ->
                vm.saveDraft(draft) {
                    showDraftSheet = false
                }
            },
            onCopy = ::copyToClipboard,
            onShare = ::shareWish,
            onDelete = { draftId ->
                vm.deleteDraft(draftId)
                showDraftSheet = false
            },
        )
    }

    if (showThemeSheet) {
        ThemeStyleSheet(
            selected = currentStyle,
            onSelect = onSelectStyle,
            onDismiss = { showThemeSheet = false },
        )
    }
}
