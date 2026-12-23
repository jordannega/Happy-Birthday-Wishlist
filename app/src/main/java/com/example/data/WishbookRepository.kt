package com.example.data

import android.content.Context
import com.example.R
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class WishbookRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth,
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUserId(): String =
        auth.currentUser?.uid
            ?: throw IllegalStateException("Please sign in with Google to save changes.")

    private fun userRoot(uid: String) = db.collection("users").document(uid)

    private fun <T> observeUserSubcollection(
        userId: String,
        collectionName: String,
        clazz: Class<T>,
    ): Flow<List<T>> = flow {
        val path = "users/$userId/$collectionName"
        emitAll(
            userRoot(userId).collection(collectionName)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(clazz, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == userId) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observeBirthdays(userId: String): Flow<List<Birthday>> =
        observeUserSubcollection(userId, "birthdays", Birthday::class.java)

    fun observeGifts(userId: String): Flow<List<GiftItem>> =
        observeUserSubcollection(userId, "gifts", GiftItem::class.java)

    fun observeChecklists(userId: String): Flow<List<ChecklistItem>> =
        observeUserSubcollection(userId, "checklists", ChecklistItem::class.java)

    fun observeDrafts(userId: String): Flow<List<MessageDraft>> =
        observeUserSubcollection(userId, "drafts", MessageDraft::class.java)

    suspend fun saveBirthday(birthday: Birthday): Result<String> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/birthdays"
        return try {
            val uid = requireUserId()
            val trimmedName = birthday.name.trim()
            require(trimmedName.isNotEmpty() && trimmedName.length <= FieldLimits.NAME_MAX) {
                "Name must be 1 to ${FieldLimits.NAME_MAX} characters."
            }
            val safeMonth = birthday.month.coerceIn(1L, 12L)
            val safeDay = birthday.day.coerceIn(1L, 31L)
            val safeYear = birthday.birthYear?.takeIf { it in 1900L..2100L }
            val safeNotes = birthday.notes.trim().take(FieldLimits.NOTES_MAX)
            val safeOffsets = birthday.alarmDaysBefore
                .filter { it in FieldLimits.ALLOWED_ALARM_OFFSETS }
                .distinct()
                .sorted()
            val safeHour = birthday.alarmHour.coerceIn(0L, 23L)
            val safeMinute = birthday.alarmMinute.coerceIn(0L, 59L)

            val collection = userRoot(uid).collection("birthdays")
            if (birthday.id.isBlank()) {
                val docRef = collection.document()
                docPath = docRef.path
                val payload = buildMap<String, Any> {
                    put("userId", uid)
                    put("name", trimmedName)
                    put("relationship", enumOrDefault(birthday.relationship, Relationship.FRIEND).name)
                    put("month", safeMonth)
                    put("day", safeDay)
                    if (safeYear != null) put("birthYear", safeYear)
                    put("notes", safeNotes)
                    put("accentTheme", enumOrDefault(birthday.accentTheme, AccentTheme.CORAL).name)
                    put("favorite", birthday.favorite)
                    put("alarmEnabled", birthday.alarmEnabled)
                    put("alarmDaysBefore", safeOffsets)
                    put("alarmHour", safeHour)
                    put("alarmMinute", safeMinute)
                    put("alarmSoundEnabled", birthday.alarmSoundEnabled)
                    put("createdAt", FieldValue.serverTimestamp())
                    put("updatedAt", FieldValue.serverTimestamp())
                }
                docRef.set(payload).await()
                Result.success(docRef.id)
            } else {
                val docRef = collection.document(birthday.id)
                docPath = docRef.path
                val updatePayload = mutableMapOf<String, Any>(
                    "name" to trimmedName,
                    "relationship" to enumOrDefault(birthday.relationship, Relationship.FRIEND).name,
                    "month" to safeMonth,
                    "day" to safeDay,
                    "birthYear" to (safeYear ?: FieldValue.delete()),
                    "notes" to safeNotes,
                    "accentTheme" to enumOrDefault(birthday.accentTheme, AccentTheme.CORAL).name,
                    "favorite" to birthday.favorite,
                    "alarmEnabled" to birthday.alarmEnabled,
                    "alarmDaysBefore" to safeOffsets,
                    "alarmHour" to safeHour,
                    "alarmMinute" to safeMinute,
                    "alarmSoundEnabled" to birthday.alarmSoundEnabled,
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
                docRef.update(updatePayload).await()
                Result.success(birthday.id)
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, if (birthday.id.isBlank()) OperationType.CREATE else OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun toggleBirthdayFavorite(birthdayId: String, favorite: Boolean): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/birthdays/$birthdayId"
        return try {
            val uid = requireUserId()
            require(birthdayId.isNotBlank())
            val docRef = userRoot(uid).collection("birthdays").document(birthdayId)
            docPath = docRef.path
            docRef.update(
                mapOf(
                    "favorite" to favorite,
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteBirthdayCascade(
        birthdayId: String,
        giftIds: List<String>,
        checklistIds: List<String>,
        draftIds: List<String>,
    ): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/birthdays/$birthdayId"
        return try {
            val uid = requireUserId()
            require(birthdayId.isNotBlank())
            val root = userRoot(uid)
            docPath = root.collection("birthdays").document(birthdayId).path

            val refs = buildList {
                add(root.collection("birthdays").document(birthdayId))
                giftIds.forEach { add(root.collection("gifts").document(it)) }
                checklistIds.forEach { add(root.collection("checklists").document(it)) }
                draftIds.forEach { add(root.collection("drafts").document(it)) }
            }
            refs.chunked(400).forEach { chunk ->
                val batch = db.batch()
                chunk.forEach { batch.delete(it) }
                batch.commit().await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    suspend fun saveGift(gift: GiftItem): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/gifts"
        return try {
            val uid = requireUserId()
            val trimmedTitle = gift.title.trim()
            require(trimmedTitle.isNotEmpty() && trimmedTitle.length <= FieldLimits.GIFT_TITLE_MAX) {
                "Gift title must be 1 to ${FieldLimits.GIFT_TITLE_MAX} characters."
            }
            require(gift.birthdayId.isNotBlank()) { "Please select a birthday." }
            val safePrice = gift.price.coerceIn(0.0, FieldLimits.MAX_PRICE)
            val safeStore = gift.storeOrLink.trim().take(FieldLimits.STORE_MAX)
            val safeNotes = gift.notes.trim().take(FieldLimits.GIFT_NOTES_MAX)
            val safePerson = gift.personName.trim().take(FieldLimits.NAME_MAX).ifBlank { "Friend" }

            val collection = userRoot(uid).collection("gifts")
            if (gift.id.isBlank()) {
                val docRef = collection.document()
                docPath = docRef.path
                docRef.set(
                    mapOf(
                        "userId" to uid,
                        "birthdayId" to gift.birthdayId,
                        "personName" to safePerson,
                        "title" to trimmedTitle,
                        "category" to enumOrDefault(gift.category, GiftCategory.GIFT).name,
                        "price" to safePrice,
                        "storeOrLink" to safeStore,
                        "status" to enumOrDefault(gift.status, GiftStatus.IDEA).name,
                        "notes" to safeNotes,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                ).await()
            } else {
                val docRef = collection.document(gift.id)
                docPath = docRef.path
                docRef.update(
                    mapOf(
                        "personName" to safePerson,
                        "title" to trimmedTitle,
                        "category" to enumOrDefault(gift.category, GiftCategory.GIFT).name,
                        "price" to safePrice,
                        "storeOrLink" to safeStore,
                        "status" to enumOrDefault(gift.status, GiftStatus.IDEA).name,
                        "notes" to safeNotes,
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, if (gift.id.isBlank()) OperationType.CREATE else OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun updateGiftStatus(giftId: String, status: GiftStatus): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/gifts/$giftId"
        return try {
            val uid = requireUserId()
            require(giftId.isNotBlank())
            val docRef = userRoot(uid).collection("gifts").document(giftId)
            docPath = docRef.path
            docRef.update(
                mapOf(
                    "status" to status.name,
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteGift(giftId: String): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/gifts/$giftId"
        return try {
            val uid = requireUserId()
            val docRef = userRoot(uid).collection("gifts").document(giftId)
            docPath = docRef.path
            docRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    suspend fun saveChecklistItem(item: ChecklistItem): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/checklists"
        return try {
            val uid = requireUserId()
            val trimmedTitle = item.title.trim()
            require(trimmedTitle.isNotEmpty() && trimmedTitle.length <= FieldLimits.CHECKLIST_TITLE_MAX) {
                "Item must be 1 to ${FieldLimits.CHECKLIST_TITLE_MAX} characters."
            }
            require(item.birthdayId.isNotBlank()) { "Please select a birthday." }
            val safePerson = item.personName.trim().take(FieldLimits.NAME_MAX).ifBlank { "Friend" }

            val collection = userRoot(uid).collection("checklists")
            if (item.id.isBlank()) {
                val docRef = collection.document()
                docPath = docRef.path
                docRef.set(
                    mapOf(
                        "userId" to uid,
                        "birthdayId" to item.birthdayId,
                        "personName" to safePerson,
                        "title" to trimmedTitle,
                        "group" to enumOrDefault(item.group, ChecklistGroup.SHOPPING).name,
                        "completed" to item.completed,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                ).await()
            } else {
                val docRef = collection.document(item.id)
                docPath = docRef.path
                docRef.update(
                    mapOf(
                        "personName" to safePerson,
                        "title" to trimmedTitle,
                        "group" to enumOrDefault(item.group, ChecklistGroup.SHOPPING).name,
                        "completed" to item.completed,
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, if (item.id.isBlank()) OperationType.CREATE else OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun toggleChecklistItem(itemId: String, completed: Boolean): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/checklists/$itemId"
        return try {
            val uid = requireUserId()
            val docRef = userRoot(uid).collection("checklists").document(itemId)
            docPath = docRef.path
            docRef.update(
                mapOf(
                    "completed" to completed,
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteChecklistItem(itemId: String): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/checklists/$itemId"
        return try {
            val uid = requireUserId()
            val docRef = userRoot(uid).collection("checklists").document(itemId)
            docPath = docRef.path
            docRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    suspend fun saveDraft(draft: MessageDraft): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/drafts"
        return try {
            val uid = requireUserId()
            val trimmedTitle = draft.title.trim().ifBlank { "Birthday Wish" }.take(FieldLimits.DRAFT_TITLE_MAX)
            val trimmedBody = draft.body.trim()
            require(trimmedBody.isNotEmpty() && trimmedBody.length <= FieldLimits.DRAFT_BODY_MAX) {
                "Message must be 1 to ${FieldLimits.DRAFT_BODY_MAX} characters."
            }
            require(draft.birthdayId.isNotBlank()) { "Please select a birthday." }
            val safePerson = draft.personName.trim().take(FieldLimits.NAME_MAX).ifBlank { "Friend" }

            val collection = userRoot(uid).collection("drafts")
            if (draft.id.isBlank()) {
                val docRef = collection.document()
                docPath = docRef.path
                docRef.set(
                    mapOf(
                        "userId" to uid,
                        "birthdayId" to draft.birthdayId,
                        "personName" to safePerson,
                        "title" to trimmedTitle,
                        "tone" to enumOrDefault(draft.tone, DraftTone.HEARTFELT).name,
                        "body" to trimmedBody,
                        "sent" to draft.sent,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                ).await()
            } else {
                val docRef = collection.document(draft.id)
                docPath = docRef.path
                docRef.update(
                    mapOf(
                        "personName" to safePerson,
                        "title" to trimmedTitle,
                        "tone" to enumOrDefault(draft.tone, DraftTone.HEARTFELT).name,
                        "body" to trimmedBody,
                        "sent" to draft.sent,
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, if (draft.id.isBlank()) OperationType.CREATE else OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun toggleDraftSent(draftId: String, sent: Boolean): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/drafts/$draftId"
        return try {
            val uid = requireUserId()
            val docRef = userRoot(uid).collection("drafts").document(draftId)
            docPath = docRef.path
            docRef.update(
                mapOf(
                    "sent" to sent,
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteDraft(draftId: String): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/drafts/$draftId"
        return try {
            val uid = requireUserId()
            val docRef = userRoot(uid).collection("drafts").document(draftId)
            docPath = docRef.path
            docRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }
}
