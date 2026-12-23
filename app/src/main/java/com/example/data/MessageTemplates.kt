package com.example.data

data class MessageTemplate(
    val id: String,
    val title: String,
    val tone: DraftTone,
    val body: String,
)

object MessageTemplates {
    val all: List<MessageTemplate> = listOf(
        MessageTemplate(
            id = "heartfelt_1",
            title = "Grateful for You",
            tone = DraftTone.HEARTFELT,
            body = "Happy birthday, {name}! Thank you for bringing so much warmth, honesty, and laughter into my life. I hope this new chapter surprises you with quiet joy, brave adventures, and everything your heart has been wishing for.",
        ),
        MessageTemplate(
            id = "heartfelt_2",
            title = "Milestone Toast",
            tone = DraftTone.HEARTFELT,
            body = "Happy {age}birthday, {name}! Watching you grow into the person you are has been one of my favorite gifts. Wishing you a year filled with deep peace, unforgettable dinners, and people who cherish you loudly.",
        ),
        MessageTemplate(
            id = "funny_1",
            title = "Age Is Just Vibes",
            tone = DraftTone.FUNNY,
            body = "Happy birthday, {name}! Congrats on successfully completing another orbit around the sun without losing your sparkle (or your snacks). Today's official rules: eat the cake first and ignore every unread email.",
        ),
        MessageTemplate(
            id = "funny_2",
            title = "Candle Warning",
            tone = DraftTone.FUNNY,
            body = "Happy birthday, {name}! I was going to count the candles on your cake, then I realized we might need a tiny permit. So here is to good coffee, zero drama, and celebrating you all week long!",
        ),
        MessageTemplate(
            id = "short_1",
            title = "Bright & Simple",
            tone = DraftTone.SHORT,
            body = "Happy birthday, {name}! Wishing you sunshine, sweet cake, and the very best year ahead.",
        ),
        MessageTemplate(
            id = "short_2",
            title = "Sweet Text",
            tone = DraftTone.SHORT,
            body = "Thinking of you today, {name}! Hope your birthday feels calm, celebrated, and completely yours.",
        ),
        MessageTemplate(
            id = "poetic_1",
            title = "Lantern & Gold",
            tone = DraftTone.POETIC,
            body = "Dearest {name}, may this year arrive like morning light on linen—soft at the edges, golden in the middle, and full of gentle wonders waiting to be opened. Happy birthday.",
        ),
        MessageTemplate(
            id = "warm_1",
            title = "Cozy Celebration",
            tone = DraftTone.WARM,
            body = "Happy birthday, {name}! Here is to unhurried mornings, favorite songs turned all the way up, spontaneous plans, and a year that treats you as kindly as you treat everyone around you.",
        ),
    )

    fun format(template: MessageTemplate, name: String, turningAge: Int?): String {
        val safeName = name.ifBlank { "friend" }
        val ageChunk = if (turningAge != null) "${ordinal(turningAge)} " else ""
        return template.body
            .replace("{name}", safeName)
            .replace("{age}", ageChunk)
    }

    private fun ordinal(number: Int): String {
        val mod100 = number % 100
        val suffix = if (mod100 in 11..13) "th" else when (number % 10) {
            1 -> "st"
            2 -> "nd"
            3 -> "rd"
            else -> "th"
        }
        return "$number$suffix"
    }
}
