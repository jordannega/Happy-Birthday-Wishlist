package com.example.ui

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.Birthday
import com.example.data.ChecklistItem
import com.example.data.GiftItem
import com.example.data.GiftStatus
import com.example.data.MessageDraft
import com.example.data.UiState
import com.example.data.WishbookRepository
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface WishbookEvent {
    data class Snackbar(val message: String, val isError: Boolean = false) : WishbookEvent
    data object Celebrate : WishbookEvent
}

class WishbookViewModel(
    private val repository: WishbookRepository,
    val currentUserId: String,
) : ViewModel() {

    val birthdaysState: StateFlow<UiState<List<Birthday>>> =
        repository.observeBirthdays(currentUserId).toUiStateFlow("birthdays")

    val giftsState: StateFlow<UiState<List<GiftItem>>> =
        repository.observeGifts(currentUserId).toUiStateFlow("gifts")

    val checklistsState: StateFlow<UiState<List<ChecklistItem>>> =
        repository.observeChecklists(currentUserId).toUiStateFlow("checklists")

    val draftsState: StateFlow<UiState<List<MessageDraft>>> =
        repository.observeDrafts(currentUserId).toUiStateFlow("drafts")

    private val _events = MutableSharedFlow<WishbookEvent>(extraBufferCapacity = 8)
    val events: SharedFlow<WishbookEvent> = _events.asSharedFlow()

    private fun <T> Flow<List<T>>.toUiStateFlow(label: String): StateFlow<UiState<List<T>>> =
        map<List<T>, UiState<List<T>>> { UiState.Success(it) }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val rootError = firestoreError ?: error
                Log.w(TAG, "Error observing $label", rootError)
                emit(UiState.Error(rootError.message ?: "Unable to load $label right now."))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
                initialValue = UiState.Loading,
            )

    fun saveBirthday(birthday: Birthday, onSaved: (String) -> Unit = {}) {
        viewModelScope.launch {
            val isNew = birthday.id.isBlank()
            repository.saveBirthday(birthday)
                .onSuccess { id ->
                    _events.tryEmit(
                        WishbookEvent.Snackbar(
                            if (isNew) "Added ${birthday.name} & scheduled reminders!"
                            else "Updated ${birthday.name}'s page."
                        )
                    )
                    if (isNew) _events.tryEmit(WishbookEvent.Celebrate)
                    onSaved(id)
                }
                .onFailure { error ->
                    _events.tryEmit(WishbookEvent.Snackbar(friendlyError(error, "save birthday"), isError = true))
                }
        }
    }

    fun toggleFavorite(birthday: Birthday) {
        viewModelScope.launch {
            repository.toggleBirthdayFavorite(birthday.id, !birthday.favorite)
                .onFailure { error ->
                    _events.tryEmit(WishbookEvent.Snackbar(friendlyError(error, "update favorite"), isError = true))
                }
        }
    }

    fun deleteBirthday(birthday: Birthday, onDeleted: () -> Unit = {}) {
        val gifts = (giftsState.value as? UiState.Success)?.data.orEmpty()
            .filter { it.birthdayId == birthday.id }
            .map { it.id }
        val checks = (checklistsState.value as? UiState.Success)?.data.orEmpty()
            .filter { it.birthdayId == birthday.id }
            .map { it.id }
        val drafts = (draftsState.value as? UiState.Success)?.data.orEmpty()
            .filter { it.birthdayId == birthday.id }
            .map { it.id }

        viewModelScope.launch {
            repository.deleteBirthdayCascade(birthday.id, gifts, checks, drafts)
                .onSuccess {
                    _events.tryEmit(WishbookEvent.Snackbar("Removed ${birthday.name} from Wishbook."))
                    onDeleted()
                }
                .onFailure { error ->
                    _events.tryEmit(WishbookEvent.Snackbar(friendlyError(error, "delete birthday"), isError = true))
                }
        }
    }

    fun saveGift(gift: GiftItem, onSaved: () -> Unit = {}) {
        viewModelScope.launch {
            repository.saveGift(gift)
                .onSuccess {
                    _events.tryEmit(
                        WishbookEvent.Snackbar(
                            if (gift.id.isBlank()) "Gift idea saved!" else "Gift updated."
                        )
                    )
                    onSaved()
                }
                .onFailure { error ->
                    _events.tryEmit(WishbookEvent.Snackbar(friendlyError(error, "save gift"), isError = true))
                }
        }
    }

    fun setGiftStatus(gift: GiftItem, newStatus: GiftStatus) {
        viewModelScope.launch {
            repository.updateGiftStatus(gift.id, newStatus)
                .onSuccess {
                    if (newStatus == GiftStatus.WRAPPED || newStatus == GiftStatus.GIFTED) {
                        _events.tryEmit(WishbookEvent.Celebrate)
                    }
                }
                .onFailure { error ->
                    _events.tryEmit(WishbookEvent.Snackbar(friendlyError(error, "update gift"), isError = true))
                }
        }
    }

    fun deleteGift(giftId: String) {
        viewModelScope.launch {
            repository.deleteGift(giftId)
                .onSuccess { _events.tryEmit(WishbookEvent.Snackbar("Gift removed.")) }
                .onFailure { error ->
                    _events.tryEmit(WishbookEvent.Snackbar(friendlyError(error, "remove gift"), isError = true))
                }
        }
    }

    fun saveChecklistItem(item: ChecklistItem, onSaved: () -> Unit = {}) {
        viewModelScope.launch {
            repository.saveChecklistItem(item)
                .onSuccess { onSaved() }
                .onFailure { error ->
                    _events.tryEmit(WishbookEvent.Snackbar(friendlyError(error, "save item"), isError = true))
                }
        }
    }

    fun toggleChecklistItem(item: ChecklistItem) {
        viewModelScope.launch {
            val next = !item.completed
            repository.toggleChecklistItem(item.id, next)
                .onSuccess {
                    if (next) {
                        val all = (checklistsState.value as? UiState.Success)?.data.orEmpty()
                            .filter { it.birthdayId == item.birthdayId }
                        val remaining = all.count { it.id != item.id && !it.completed }
                        if (all.isNotEmpty() && remaining == 0) {
                            _events.tryEmit(WishbookEvent.Celebrate)
                            _events.tryEmit(WishbookEvent.Snackbar("All checklist items done for ${item.personName}!"))
                        }
                    }
                }
                .onFailure { error ->
                    _events.tryEmit(WishbookEvent.Snackbar(friendlyError(error, "update item"), isError = true))
                }
        }
    }

    fun deleteChecklistItem(itemId: String) {
        viewModelScope.launch {
            repository.deleteChecklistItem(itemId)
                .onFailure { error ->
                    _events.tryEmit(WishbookEvent.Snackbar(friendlyError(error, "delete item"), isError = true))
                }
        }
    }

    fun saveDraft(draft: MessageDraft, onSaved: () -> Unit = {}) {
        viewModelScope.launch {
            repository.saveDraft(draft)
                .onSuccess {
                    _events.tryEmit(
                        WishbookEvent.Snackbar(
                            if (draft.id.isBlank()) "Wish saved to drafts!" else "Draft updated."
                        )
                    )
                    onSaved()
                }
                .onFailure { error ->
                    _events.tryEmit(WishbookEvent.Snackbar(friendlyError(error, "save draft"), isError = true))
                }
        }
    }

    fun toggleDraftSent(draft: MessageDraft) {
        viewModelScope.launch {
            val next = !draft.sent
            repository.toggleDraftSent(draft.id, next)
                .onSuccess {
                    if (next) {
                        _events.tryEmit(WishbookEvent.Celebrate)
                        _events.tryEmit(WishbookEvent.Snackbar("Marked wish as sent!"))
                    }
                }
                .onFailure { error ->
                    _events.tryEmit(WishbookEvent.Snackbar(friendlyError(error, "update draft"), isError = true))
                }
        }
    }

    fun deleteDraft(draftId: String) {
        viewModelScope.launch {
            repository.deleteDraft(draftId)
                .onSuccess { _events.tryEmit(WishbookEvent.Snackbar("Draft deleted.")) }
                .onFailure { error ->
                    _events.tryEmit(WishbookEvent.Snackbar(friendlyError(error, "delete draft"), isError = true))
                }
        }
    }

    fun notifyMessage(message: String, isError: Boolean = false) {
        _events.tryEmit(WishbookEvent.Snackbar(message, isError))
    }

    private fun friendlyError(error: Throwable, action: String): String =
        error.message?.takeIf { it.isNotBlank() } ?: "Could not $action. Please check your connection."

    private companion object {
        const val TAG = "WishbookVM"
        const val STOP_TIMEOUT_MS = 5_000L
    }
}
