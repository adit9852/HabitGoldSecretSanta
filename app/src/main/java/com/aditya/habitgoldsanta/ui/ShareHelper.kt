package com.aditya.habitgoldsanta.ui

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent

/** Real WhatsApp share (falls back to the system share sheet when WhatsApp isn't installed). */
object ShareHelper {
    private const val WHATSAPP = "com.whatsapp"

    fun shareToWhatsApp(context: Context, text: String) {
        val base = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, text)
        }
        try {
            context.startActivity(Intent(base).setPackage(WHATSAPP).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        } catch (e: ActivityNotFoundException) {
            val chooser = Intent.createChooser(base, "Send your Secret Santa gift").addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(chooser)
        }
    }

    fun giftMessage(friendFirstName: String, note: String, code: String): String =
        "🎅 Ho ho ho, $friendFirstName! A Secret Santa just sent you a gift on HabitGold: 700 gold coins, free.\n\n" +
            "\"$note\"\n\n" +
            "Unwrap it and guess who it's from 😉\n" +
            "https://habitgold.com/santa/$code"

    fun groupMessage(groupName: String, note: String, code: String): String =
        "🎅 Secret Santa alert, $groupName! Someone in this group just dropped 5 HabitGold gifts: 700 gold coins each.\n\n" +
            "\"$note\"\n\n" +
            "First 5 to open win. Then guess which of us is your Santa 👀\n" +
            "https://habitgold.com/santa/$code"
}
