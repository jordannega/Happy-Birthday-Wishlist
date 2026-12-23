package com.example.data

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

enum class Relationship(val label: String) {
    FRIEND("Friend"),
    FAMILY("Family"),
    PARTNER("Partner"),
    COLLEAGUE("Colleague"),
    OTHER("Other"),
}

enum class AccentTheme(val label: String) {
    CORAL("Coral"),
    GOLD("Gold"),
    SAGE("Sage"),
    LAVENDER("Lavender"),
    SKY("Sky"),
    ROSE("Rose"),
}

enum class GiftCategory(val label: String) {
    GIFT("Gift"),
    EXPERIENCE("Experience"),
    CAKE_FLOWERS("Cake & Flowers"),
    CARD("Card"),
    OTHER("Other"),
}

enum class GiftStatus(val label: String) {
    IDEA("Idea"),
    BOUGHT("Bought"),
    WRAPPED("Wrapped"),
    GIFTED("Gifted");

    fun next(): GiftStatus = when (this) {
        IDEA -> BOUGHT
        BOUGHT -> WRAPPED
        WRAPPED -> GIFTED
        GIFTED -> IDEA
    }
}

enum class ChecklistGroup(val label: String) {
    SHOPPING("To Buy"),
    PARTY_PREP("Party Prep"),
    ERRANDS("Errands"),
}

enum class DraftTone(val label: String) {
    HEARTFELT("Heartfelt"),
    FUNNY("Funny"),
    SHORT("Short"),
    POETIC("Poetic"),
    WARM("Warm"),
}

inline fun <reified T : Enum<T>> enumOrDefault(raw: String?, default: T): T =
    enumValues<T>().firstOrNull { it.name == raw } ?: default

@Keep
@IgnoreExtraProperties
data class Birthday(
    @DocumentId val id: String = "",
    val userId: String = "",
    val name: String = "",
    val relationship: String = Relationship.FRIEND.name,
    val month: Long = 1L,
    val day: Long = 1L,
    val birthYear: Long? = null,
    val notes: String = "",
    val accentTheme: String = AccentTheme.CORAL.name,
    val favorite: Boolean = false,
    val alarmEnabled: Boolean = true,
    val alarmDaysBefore: List<Long> = listOf(0L, 1L, 7L),
    val alarmHour: Long = 9L,
    val alarmMinute: Long = 0L,
    val alarmSoundEnabled: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
) {
    val relationshipEnum: Relationship get() = enumOrDefault(relationship, Relationship.FRIEND)
    val accentThemeEnum: AccentTheme get() = enumOrDefault(accentTheme, AccentTheme.CORAL)
}

@Keep
@IgnoreExtraProperties
data class GiftItem(
    @DocumentId val id: String = "",
    val userId: String = "",
    val birthdayId: String = "",
    val personName: String = "",
    val title: String = "",
    val category: String = GiftCategory.GIFT.name,
    val price: Double = 0.0,
    val storeOrLink: String = "",
    val status: String = GiftStatus.IDEA.name,
    val notes: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
) {
    val categoryEnum: GiftCategory get() = enumOrDefault(category, GiftCategory.GIFT)
    val statusEnum: GiftStatus get() = enumOrDefault(status, GiftStatus.IDEA)
}

@Keep
@IgnoreExtraProperties
data class ChecklistItem(
    @DocumentId val id: String = "",
    val userId: String = "",
    val birthdayId: String = "",
    val personName: String = "",
    val title: String = "",
    val group: String = ChecklistGroup.SHOPPING.name,
    val completed: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
) {
    val groupEnum: ChecklistGroup get() = enumOrDefault(group, ChecklistGroup.SHOPPING)
}

@Keep
@IgnoreExtraProperties
data class MessageDraft(
    @DocumentId val id: String = "",
    val userId: String = "",
    val birthdayId: String = "",
    val personName: String = "",
    val title: String = "",
    val tone: String = DraftTone.HEARTFELT.name,
    val body: String = "",
    val sent: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
) {
    val toneEnum: DraftTone get() = enumOrDefault(tone, DraftTone.HEARTFELT)
}

object FieldLimits {
    const val NAME_MAX = 80
    const val NOTES_MAX = 2000
    const val GIFT_TITLE_MAX = 120
    const val STORE_MAX = 300
    const val GIFT_NOTES_MAX = 600
    const val CHECKLIST_TITLE_MAX = 160
    const val DRAFT_TITLE_MAX = 100
    const val DRAFT_BODY_MAX = 3000
    const val MAX_PRICE = 100_000.0
    val ALLOWED_ALARM_OFFSETS = listOf(0L, 1L, 3L, 7L, 14L, 30L)
}
