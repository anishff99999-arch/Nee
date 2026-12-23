package com.example.model

import androidx.compose.runtime.Immutable

enum class OrbState {
    IDLE,
    LISTENING,
    THINKING,
    SPEAKING,
    ERROR,
}

enum class AppLanguage(val code: String, val localeTag: String, val displayName: String) {
    ENGLISH("en", "en-US", "English"),
    HINDI("hi", "hi-IN", "हिंदी (Hindi)"),
}

enum class ChatSender {
    USER,
    ASSISTANT,
    SYSTEM,
}

enum class MessageTag {
    OFFLINE_ROUTER,
    CONFIRMATION,
    OFFLINE_FALLBACK,
    VOICE,
    HELP,
    STATUS,
}

@Immutable
data class ChatMessage(
    val id: String,
    val sender: ChatSender,
    val text: String,
    val timestampMillis: Long = System.currentTimeMillis(),
    val tag: MessageTag? = null,
    val commandActionId: String? = null,
)

@Immutable
data class LocalNote(
    val id: String,
    val text: String,
    val createdAtMillis: Long = System.currentTimeMillis(),
)

enum class ConfirmationActionType {
    OPEN_YOUTUBE,
    OPEN_DIALER,
    OPEN_SMS_COMPOSER,
    OPEN_SETTINGS,
    CLEAR_CHAT,
}

@Immutable
data class PendingConfirmation(
    val actionType: ConfirmationActionType,
    val titleEn: String,
    val titleHi: String,
    val descriptionEn: String,
    val descriptionHi: String,
    val confirmLabelEn: String,
    val confirmLabelHi: String,
    val payload: String = "",
)

@Immutable
data class AppSettings(
    val language: AppLanguage = AppLanguage.ENGLISH,
    val speechRate: Float = 1.0f,
    val darkMode: Boolean = true,
    val autoSpeakReplies: Boolean = true,
)

@Immutable
data class NetworkStatus(
    val isConnected: Boolean = false,
    val transportLabel: String = "Offline",
)

enum class FeatureStatus {
    WORKING,
    REQUIRES_SETUP,
    COMING_LATER,
    NOT_SUPPORTED,
}

@Immutable
data class FeatureMatrixItem(
    val titleEn: String,
    val titleHi: String,
    val detailEn: String,
    val detailHi: String,
    val status: FeatureStatus,
)

@Immutable
data class PlannedAgent(
    val id: String,
    val name: String,
    val roleEn: String,
    val roleHi: String,
    val capabilities: List<String>,
    val permissions: List<String>,
    val phase: String,
)
