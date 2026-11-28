package com.ariyantopup.smsreader

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.provider.Telephony
import org.json.JSONArray
import org.json.JSONObject

/** Captures only incoming bKash/Nagad-looking messages. No SMS is uploaded. */
class PaymentSmsReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Telephony.Sms.Intents.SMS_RECEIVED_ACTION) return
        val prefs = context.getSharedPreferences("payment_sms", Context.MODE_PRIVATE)
        if (!prefs.getBoolean("capture_enabled", false)) return
        val old = JSONArray(prefs.getString("items", "[]"))
        Telephony.Sms.Intents.getMessagesFromIntent(intent).forEach { sms ->
            val body = sms.messageBody.orEmpty()
            val sender = sms.originatingAddress.orEmpty()
            val lower = (sender + " " + body).lowercase()
            val method = when {
                "bkash" in lower || "বিকাশ" in lower -> "bKash"
                "nagad" in lower || "নগদ" in lower -> "Nagad"
                else -> null
            } ?: return@forEach
            val trx = Regex("(?i)(?:trx(?:id)?|transaction\\s*id)\\s*[:#-]?\\s*([A-Z0-9-]{6,30})")
                .find(body)?.groupValues?.getOrNull(1)?.uppercase().orEmpty()
            val amount = Regex("(?i)(?:tk|bdt|৳)\\s*([0-9,]+(?:\\.[0-9]{1,2})?)|([0-9,]+(?:\\.[0-9]{1,2})?)\\s*(?:tk|bdt|৳)")
                .find(body)?.let { (it.groupValues[1].ifBlank { it.groupValues[2] }).replace(",", "") }.orEmpty()
            val item = JSONObject().apply {
                put("method", method); put("sender", sender); put("body", body)
                put("trxId", trx); put("amount", amount); put("time", sms.timestampMillis)
                put("status", if (trx.isNotBlank() && amount.isNotBlank()) "Matched" else "Review needed")
            }
            old.put(item)
        }
        while (old.length() > 200) old.remove(0)
        prefs.edit().putString("items", old.toString()).apply()
    }
}
