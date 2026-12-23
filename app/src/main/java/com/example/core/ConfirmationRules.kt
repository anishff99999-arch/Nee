package com.example.core

import com.example.model.AppLanguage
import com.example.model.ConfirmationActionType
import com.example.model.PendingConfirmation

/**
 * Pure Kotlin confirmation policy rules for Vavasiya AI.
 * Consequential actions always require explicit user confirmation before executing.
 */
object ConfirmationRules {

    fun requiresConfirmation(actionType: ConfirmationActionType): Boolean = when (actionType) {
        ConfirmationActionType.OPEN_DIALER,
        ConfirmationActionType.OPEN_SMS_COMPOSER,
        ConfirmationActionType.OPEN_SETTINGS,
        ConfirmationActionType.CLEAR_CHAT,
        ConfirmationActionType.OPEN_YOUTUBE,
        -> true
    }

    fun buildConfirmation(
        actionType: ConfirmationActionType,
        payload: String = "",
    ): PendingConfirmation = when (actionType) {
        ConfirmationActionType.OPEN_YOUTUBE -> PendingConfirmation(
            actionType = actionType,
            titleEn = "Open YouTube?",
            titleHi = "YouTube खोलें?",
            descriptionEn = "Vavasiya AI will open the YouTube app if installed, or youtube.com in your browser.",
            descriptionHi = "Vavasiya AI आपके फोन में YouTube ऐप या ब्राउज़र में youtube.com खोलेगा।",
            confirmLabelEn = "Open YouTube",
            confirmLabelHi = "YouTube खोलें",
            payload = payload,
        )

        ConfirmationActionType.OPEN_DIALER -> PendingConfirmation(
            actionType = actionType,
            titleEn = "Open Phone Dialer?",
            titleHi = "फोन डायलर खोलें?",
            descriptionEn = "This only opens the Android dialer screen. Vavasiya AI will never place a call automatically.",
            descriptionHi = "यह केवल Android डायलर स्क्रीन खोलेगा। Vavasiya AI कभी अपने आप कॉल नहीं करेगा।",
            confirmLabelEn = "Open Dialer",
            confirmLabelHi = "डायलर खोलें",
            payload = payload,
        )

        ConfirmationActionType.OPEN_SMS_COMPOSER -> PendingConfirmation(
            actionType = actionType,
            titleEn = "Open SMS Composer?",
            titleHi = "SMS ऐप खोलें?",
            descriptionEn = "This opens your default messaging app with an optional draft. You decide if and when to press Send.",
            descriptionHi = "यह आपका SMS ऐप ड्राफ्ट के साथ खोलेगा। संदेश भेजने का बटन आप खुद दबाएंगे।",
            confirmLabelEn = "Open Messages",
            confirmLabelHi = "मैसेज ऐप खोलें",
            payload = payload,
        )

        ConfirmationActionType.OPEN_SETTINGS -> PendingConfirmation(
            actionType = actionType,
            titleEn = "Open Android Settings?",
            titleHi = "Android Settings खोलें?",
            descriptionEn = "Vavasiya AI will open your phone's system Settings screen. No setting will be changed automatically.",
            descriptionHi = "Vavasiya AI आपके फोन की Settings खोलेगा। कोई सेटिंग अपने आप नहीं बदलेगी।",
            confirmLabelEn = "Open Settings",
            confirmLabelHi = "Settings खोलें",
            payload = payload,
        )

        ConfirmationActionType.CLEAR_CHAT -> PendingConfirmation(
            actionType = actionType,
            titleEn = "Clear chat history?",
            titleHi = "चैट इतिहास साफ़ करें?",
            descriptionEn = "All messages from this session will be removed. Your saved settings will stay intact.",
            descriptionHi = "इस सेशन के सभी मैसेज हट जाएंगे। आपकी सेव की गई सेटिंग्स सुरक्षित रहेंगी।",
            confirmLabelEn = "Clear Chat",
            confirmLabelHi = "चैट साफ़ करें",
            payload = payload,
        )
    }

    fun titleFor(confirmation: PendingConfirmation, language: AppLanguage): String =
        if (language == AppLanguage.HINDI) confirmation.titleHi else confirmation.titleEn

    fun descriptionFor(confirmation: PendingConfirmation, language: AppLanguage): String =
        if (language == AppLanguage.HINDI) confirmation.descriptionHi else confirmation.descriptionEn

    fun confirmLabelFor(confirmation: PendingConfirmation, language: AppLanguage): String =
        if (language == AppLanguage.HINDI) confirmation.confirmLabelHi else confirmation.confirmLabelEn
}
