package com.example

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.example.alarms.AlarmPreferences
import com.example.alarms.BirthdayAlarmScheduler
import com.example.ui.WishbookApp
import com.example.ui.theme.WishbookStyle
import com.example.ui.theme.WishbookTheme

class MainActivity : ComponentActivity() {
    private var deepLinkBirthdayId by mutableStateOf<String?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        BirthdayAlarmScheduler.ensureChannels(this)
        deepLinkBirthdayId = intent?.getStringExtra(BirthdayAlarmScheduler.EXTRA_BIRTHDAY_ID)
        enableEdgeToEdge()
        setContent {
            var currentStyle by remember {
                mutableStateOf(WishbookStyle.fromKey(AlarmPreferences.loadThemeStyle(this)))
            }
            WishbookTheme(style = currentStyle) {
                WishbookApp(
                    deepLinkBirthdayId = deepLinkBirthdayId,
                    onDeepLinkConsumed = { deepLinkBirthdayId = null },
                    currentStyle = currentStyle,
                    onSelectStyle = { nextStyle ->
                        currentStyle = nextStyle
                        AlarmPreferences.saveThemeStyle(this, nextStyle.storageKey)
                    },
                )
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        val targetId = intent.getStringExtra(BirthdayAlarmScheduler.EXTRA_BIRTHDAY_ID)
        if (!targetId.isNullOrBlank()) {
            deepLinkBirthdayId = targetId
        }
    }
}
