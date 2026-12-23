package com.example.core

import com.example.model.AppLanguage
import com.example.model.ConfirmationActionType
import java.util.Locale

sealed class RouteResult {
    data class ActionRequest(
        val actionType: ConfirmationActionType,
        val payload: String = "",
        val responseEn: String,
        val responseHi: String,
    ) : RouteResult()

    data class StopListeningAndSpeech(
        val responseEn: String,
        val responseHi: String,
    ) : RouteResult()

    data class DirectReply(
        val responseEn: String,
        val responseHi: String,
        val isHelp: Boolean = false,
    ) : RouteResult()

    data class OfflineFallback(
        val originalQuery: String,
        val responseEn: String,
        val responseHi: String,
    ) : RouteResult()

    data class SaveNote(
        val noteText: String,
        val responseEn: String,
        val responseHi: String,
    ) : RouteResult()

    fun textFor(language: AppLanguage): String = when (this) {
        is ActionRequest -> if (language == AppLanguage.HINDI) responseHi else responseEn
        is StopListeningAndSpeech -> if (language == AppLanguage.HINDI) responseHi else responseEn
        is DirectReply -> if (language == AppLanguage.HINDI) responseHi else responseEn
        is OfflineFallback -> if (language == AppLanguage.HINDI) responseHi else responseEn
        is SaveNote -> if (language == AppLanguage.HINDI) responseHi else responseEn
    }
}

/**
 * Pure Kotlin offline command router supporting safe Hindi, Hinglish, and English commands.
 * Never performs hidden device control or arbitrary shell execution.
 */
object CommandRouter {

    fun route(rawInput: String, isOnline: Boolean, currentTimeText: String = ""): RouteResult {
        val cleaned = rawInput.trim().replace(Regex("\\s+"), " ")
        if (cleaned.isEmpty()) {
            return RouteResult.DirectReply(
                responseEn = "Say or type a safe command such as \"YouTube kholo\", \"Call kholo\", \"Message likho\", \"Settings kholo\", or \"Help\".",
                responseHi = "कोई सुरक्षित कमांड बोलें या लिखें, जैसे \"YouTube kholo\", \"Call kholo\", \"Message likho\", \"Settings kholo\", या \"Help\"।",
                isHelp = true,
            )
        }

        val normalized = cleaned.lowercase(Locale.ROOT)

        // 1. Safety Stop (immediate, no confirmation required)
        if (matchesStop(normalized)) {
            return RouteResult.StopListeningAndSpeech(
                responseEn = "Stopped speaking and listening. I am standing by whenever you need me.",
                responseHi = "बोलना और सुनना बंद कर दिया गया है। जब जरूरत हो, मुझे फिर से बुलाएं।",
            )
        }

        // 2. YouTube launch
        if (matchesYouTube(normalized)) {
            return RouteResult.ActionRequest(
                actionType = ConfirmationActionType.OPEN_YOUTUBE,
                responseEn = "Ready to open YouTube. Please confirm below to launch the app or browser.",
                responseHi = "YouTube खोलने के लिए तैयार हूँ। ऐप या ब्राउज़र खोलने के लिए नीचे पुष्टि करें।",
            )
        }

        // 3. Dialer only (never auto-call)
        if (matchesDialer(normalized)) {
            val phoneDigits = extractPhoneNumber(cleaned)
            return RouteResult.ActionRequest(
                actionType = ConfirmationActionType.OPEN_DIALER,
                payload = phoneDigits,
                responseEn = if (phoneDigits.isNotEmpty()) {
                    "I prepared the phone dialer with $phoneDigits. Confirm first—I will not place the call automatically."
                } else {
                    "Ready to open the phone dialer. Confirm below—I will never place a call automatically."
                },
                responseHi = if (phoneDigits.isNotEmpty()) {
                    "मैंने $phoneDigits के साथ फोन डायलर तैयार किया है। पहले पुष्टि करें—मैं अपने आप कॉल नहीं करूंगा।"
                } else {
                    "फोन डायलर खोलने के लिए तैयार हूँ। नीचे पुष्टि करें—मैं कभी अपने आप कॉल नहीं करूंगा।"
                },
            )
        }

        // 4. SMS Composer only (never auto-send)
        if (matchesSms(normalized)) {
            val draft = extractMessageDraft(cleaned)
            return RouteResult.ActionRequest(
                actionType = ConfirmationActionType.OPEN_SMS_COMPOSER,
                payload = draft,
                responseEn = "Ready to open your SMS composer. You review the draft and tap Send yourself.",
                responseHi = "आपका SMS ऐप खोलने के लिए तैयार हूँ। ड्राफ्ट देखकर Send बटन आप खुद दबाएंगे।",
            )
        }

        // 5. Android Settings
        if (matchesSettings(normalized)) {
            return RouteResult.ActionRequest(
                actionType = ConfirmationActionType.OPEN_SETTINGS,
                responseEn = "Ready to open Android Settings. Please confirm below to continue.",
                responseHi = "Android Settings खोलने के लिए तैयार हूँ। आगे बढ़ने के लिए नीचे पुष्टि करें।",
            )
        }

        // 6. Clear Chat
        if (matchesClearChat(normalized)) {
            return RouteResult.ActionRequest(
                actionType = ConfirmationActionType.CLEAR_CHAT,
                responseEn = "Please confirm if you want to clear this session's chat history.",
                responseHi = "कृपया पुष्टि करें कि क्या आप इस सेशन का चैट इतिहास साफ़ करना चाहते हैं।",
            )
        }

        // 7. Save quick local note ("note: buy milk" / "note buy milk")
        val noteContent = extractNoteText(cleaned)
        if (noteContent != null) {
            return RouteResult.SaveNote(
                noteText = noteContent,
                responseEn = "Saved locally to your quick notes on Home: \"$noteContent\"",
                responseHi = "होम स्क्रीन के लोकल नोट्स में सेव किया गया: \"$noteContent\"",
            )
        }

        // 8. Time inquiry
        if (matchesTime(normalized)) {
            val label = currentTimeText.ifBlank { "check your device clock" }
            return RouteResult.DirectReply(
                responseEn = "Current device time is $label.",
                responseHi = "आपके फोन का वर्तमान समय $label है।",
            )
        }

        // 9. Greetings
        if (matchesGreeting(normalized)) {
            return RouteResult.DirectReply(
                responseEn = "Hello! I am Vavasiya AI (Phase 1 offline foundation). Try saying \"YouTube kholo\", \"Call kholo\", \"Message likho\", or \"Settings kholo\".",
                responseHi = "नमस्ते! मैं Vavasiya AI (Phase 1 ऑफ़लाइन फाउंडेशन) हूँ। आप \"YouTube kholo\", \"Call kholo\", \"Message likho\", या \"Settings kholo\" बोल या लिख सकते हैं।",
            )
        }

        // 10. Help / FAQ
        if (matchesHelp(normalized)) {
            return RouteResult.DirectReply(
                responseEn = "Available Phase 1 safe offline commands:\n" +
                    "• \"YouTube kholo\" — Opens YouTube app or browser (with confirmation)\n" +
                    "• \"Call kholo\" — Opens dialer only, never auto-calls\n" +
                    "• \"Message likho\" — Opens SMS composer only, never auto-sends\n" +
                    "• \"Settings kholo\" — Opens Android Settings\n" +
                    "• \"Band ho jao\" — Stops speaking and listening\n" +
                    "• \"Note: ...\" — Saves a local note on Home\n" +
                    "• \"Time kya hua\" — Reads current device time",
                responseHi = "Phase 1 में उपलब्ध सुरक्षित ऑफ़लाइन कमांड:\n" +
                    "• \"YouTube kholo\" — पुष्टि के बाद YouTube ऐप या ब्राउज़र खोलता है\n" +
                    "• \"Call kholo\" — केवल डायलर खोलता है, अपने आप कॉल नहीं करता\n" +
                    "• \"Message likho\" — केवल SMS ऐप खोलता है, अपने आप भेजता नहीं\n" +
                    "• \"Settings kholo\" — Android Settings खोलता है\n" +
                    "• \"Band ho jao\" — बोलना और सुनना तुरंत रोकता है\n" +
                    "• \"Note: ...\" — होम स्क्रीन पर लोकल नोट सेव करता है\n" +
                    "• \"Time kya hua\" — फोन का समय बताता है",
                isHelp = true,
            )
        }

        // 11. Honest offline / Phase 1 fallback
        return if (isOnline) {
            RouteResult.OfflineFallback(
                originalQuery = cleaned,
                responseEn = "You are online, but cloud AI (Gemini via Firebase AI Logic) is scheduled for Phase 2. " +
                    "In Phase 1, I only execute the safe local command router. Try \"Help\" to see supported commands.",
                responseHi = "आपका फोन ऑनलाइन है, लेकिन क्लाउड AI (Firebase AI Logic के साथ Gemini) Phase 2 में जोड़ा जाएगा। " +
                    "Phase 1 में अभी केवल सुरक्षित लोकल कमांड राउटर काम करता है। उपलब्ध कमांड देखने के लिए \"Help\" लिखें।",
            )
        } else {
            RouteResult.OfflineFallback(
                originalQuery = cleaned,
                responseEn = "You are currently offline. Live research, cloud AI, and online media search require internet. " +
                    "I can still run local commands (\"YouTube kholo\", \"Call kholo\", \"Message likho\", \"Settings kholo\", \"Band ho jao\"), save notes, and read the time.",
                responseHi = "आप अभी ऑफ़लाइन हैं। लाइव रिसर्च, क्लाउड AI और ऑनलाइन सर्च के लिए इंटरनेट जरूरी है। " +
                    "मैं अभी भी लोकल कमांड (\"YouTube kholo\", \"Call kholo\", \"Message likho\", \"Settings kholo\", \"Band ho jao\"), नोट सेव करना और समय बताना कर सकता हूँ।",
            )
        }
    }

    private fun matchesStop(n: String): Boolean =
        listOf("band ho jao", "band karo", "chup", "stop", "ruk jao", "shant", "बंद हो जाओ", "रुक जाओ", "चुप हो जाओ")
            .any { n.contains(it) }

    private fun matchesYouTube(n: String): Boolean =
        listOf("youtube", "यूट्यूब").any { n.contains(it) }

    private fun matchesDialer(n: String): Boolean =
        listOf("call kholo", "open dialer", "dialer", "phone kholo", "call karo", "कॉल खोलो", "डायलर", "फोन खोलो", "call ")
            .any { n.contains(it) } || n == "call"

    private fun matchesSms(n: String): Boolean =
        listOf("message likho", "sms kholo", "open sms", "write message", "send sms", "message kholo", "मैसेज लिखो", "संदेश लिखो", "sms ")
            .any { n.contains(it) } || n == "message" || n == "sms"

    private fun matchesSettings(n: String): Boolean =
        listOf("settings kholo", "open settings", "setting kholo", "सेटिंग्स खोलो", "सेटिंग खोलो")
            .any { n.contains(it) } || n == "settings" || n == "setting"

    private fun matchesClearChat(n: String): Boolean =
        listOf("clear chat", "chat saaf", "delete chat", "चैट साफ", "चैट साफ़").any { n.contains(it) }

    private fun matchesTime(n: String): Boolean =
        listOf("time kya", "what time", "samay", "kitne baje", "समय", "टाइम").any { n.contains(it) } || n == "time"

    private fun matchesGreeting(n: String): Boolean =
        listOf("hello", "hi", "hey", "namaste", "namaskar", "नमस्ते", "नमस्कार", "हेलो")
            .any { n == it || n.startsWith("$it ") }

    private fun matchesHelp(n: String): Boolean =
        listOf("help", "madad", "commands", "kya kar sakte", "मदद", "सहायता").any { n.contains(it) }

    private fun extractPhoneNumber(input: String): String {
        val match = Regex("\\+?[0-9][0-9\\s-]{5,14}").find(input)
        return match?.value?.replace(Regex("[\\s-]"), "") ?: ""
    }

    private fun extractMessageDraft(input: String): String {
        val markers = listOf("message likho", "write message", "open sms", "sms kholo", "मैसेज लिखो")
        val lower = input.lowercase(Locale.ROOT)
        for (marker in markers) {
            val idx = lower.indexOf(marker)
            if (idx >= 0) {
                val tail = input.substring(idx + marker.length).trim(' ', ':', '-', ',')
                if (tail.isNotBlank()) return tail
            }
        }
        return ""
    }

    private fun extractNoteText(input: String): String? {
        val trimmed = input.trim()
        val prefixes = listOf("note:", "note ", "yaad rakho:", "yaad rakho ", "नोट:", "नोट ")
        val lower = trimmed.lowercase(Locale.ROOT)
        for (prefix in prefixes) {
            if (lower.startsWith(prefix)) {
                val content = trimmed.substring(prefix.length).trim()
                if (content.isNotBlank()) return content
            }
        }
        return null
    }
}
