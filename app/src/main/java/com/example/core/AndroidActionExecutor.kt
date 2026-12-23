package com.example.core

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.Settings

sealed class ActionExecutionResult {
    data class Success(val messageEn: String, val messageHi: String) : ActionExecutionResult()
    data class Failure(val messageEn: String, val messageHi: String) : ActionExecutionResult()
}

/**
 * Executes only safe, permission-friendly Android intents after user confirmation.
 * Never places calls automatically, never sends SMS automatically, and never executes shell code.
 */
object AndroidActionExecutor {

    fun openYouTube(context: Context): ActionExecutionResult {
        return try {
            val launchIntent = context.packageManager.getLaunchIntentForPackage("com.google.android.youtube")
            if (launchIntent != null) {
                launchIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                context.startActivity(launchIntent)
                ActionExecutionResult.Success(
                    messageEn = "Opened YouTube app.",
                    messageHi = "YouTube ऐप खुल गया।",
                )
            } else {
                val webIntent = Intent(Intent.ACTION_VIEW, Uri.parse("https://www.youtube.com")).apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                context.startActivity(webIntent)
                ActionExecutionResult.Success(
                    messageEn = "YouTube app not found, so opened youtube.com in your browser.",
                    messageHi = "YouTube ऐप नहीं मिला, इसलिए ब्राउज़र में youtube.com खोला गया।",
                )
            }
        } catch (_: Exception) {
            ActionExecutionResult.Failure(
                messageEn = "Could not open YouTube on this device.",
                messageHi = "इस फोन पर YouTube नहीं खुल सका।",
            )
        }
    }

    fun openDialer(context: Context, phoneNumber: String = ""): ActionExecutionResult {
        return try {
            val uri = if (phoneNumber.isNotBlank()) {
                Uri.parse("tel:$phoneNumber")
            } else {
                Uri.parse("tel:")
            }
            val intent = Intent(Intent.ACTION_DIAL, uri).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
            ActionExecutionResult.Success(
                messageEn = "Opened phone dialer. No call was placed automatically.",
                messageHi = "फोन डायलर खुल गया। कोई कॉल अपने आप नहीं की गई।",
            )
        } catch (_: Exception) {
            ActionExecutionResult.Failure(
                messageEn = "No phone dialer app is available on this device.",
                messageHi = "इस डिवाइस पर कोई डायलर ऐप उपलब्ध नहीं है।",
            )
        }
    }

    fun openSmsComposer(context: Context, draft: String = ""): ActionExecutionResult {
        return try {
            val intent = Intent(Intent.ACTION_SENDTO, Uri.parse("smsto:")).apply {
                if (draft.isNotBlank()) {
                    putExtra("sms_body", draft)
                }
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
            ActionExecutionResult.Success(
                messageEn = "Opened SMS composer. Review your draft and press Send yourself.",
                messageHi = "SMS ऐप खुल गया। मैसेज देखकर Send बटन आप खुद दबाएं।",
            )
        } catch (_: Exception) {
            ActionExecutionResult.Failure(
                messageEn = "No SMS messaging app is available on this device.",
                messageHi = "इस डिवाइस पर कोई SMS ऐप उपलब्ध नहीं है।",
            )
        }
    }

    fun openDeviceSettings(context: Context): ActionExecutionResult {
        return try {
            val intent = Intent(Settings.ACTION_SETTINGS).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
            ActionExecutionResult.Success(
                messageEn = "Opened Android Settings.",
                messageHi = "Android Settings खुल गईं।",
            )
        } catch (_: Exception) {
            ActionExecutionResult.Failure(
                messageEn = "Could not open Android Settings.",
                messageHi = "Android Settings नहीं खुल सकीं।",
            )
        }
    }

    fun openAppPermissionSettings(context: Context) {
        try {
            val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                data = Uri.fromParts("package", context.packageName, null)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        } catch (_: Exception) {
            openDeviceSettings(context)
        }
    }
}
