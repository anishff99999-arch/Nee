package com.example

import com.example.core.ConfirmationRules
import com.example.model.AppLanguage
import com.example.model.ConfirmationActionType
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ConfirmationRulesTest {

    @Test
    fun `every consequential action requires explicit user confirmation`() {
        ConfirmationActionType.entries.forEach { actionType ->
            assertTrue(
                "Expected $actionType to require confirmation",
                ConfirmationRules.requiresConfirmation(actionType),
            )
        }
    }

    @Test
    fun `dialer confirmation clearly warns no automatic call is placed`() {
        val confirmation = ConfirmationRules.buildConfirmation(ConfirmationActionType.OPEN_DIALER, "1234567890")
        assertTrue(ConfirmationRules.descriptionFor(confirmation, AppLanguage.ENGLISH).contains("never place a call"))
        assertTrue(ConfirmationRules.descriptionFor(confirmation, AppLanguage.HINDI).contains("अपने आप कॉल नहीं"))
        assertFalse(ConfirmationRules.titleFor(confirmation, AppLanguage.ENGLISH).isBlank())
    }

    @Test
    fun `sms confirmation clearly states user presses send`() {
        val confirmation = ConfirmationRules.buildConfirmation(ConfirmationActionType.OPEN_SMS_COMPOSER, "Hello")
        assertTrue(ConfirmationRules.descriptionFor(confirmation, AppLanguage.ENGLISH).contains("Send"))
        assertTrue(ConfirmationRules.descriptionFor(confirmation, AppLanguage.HINDI).contains("संदेश भेजने का बटन आप खुद दबाएंगे"))
    }

    @Test
    fun `clear chat confirmation preserves saved settings message`() {
        val confirmation = ConfirmationRules.buildConfirmation(ConfirmationActionType.CLEAR_CHAT)
        assertTrue(ConfirmationRules.descriptionFor(confirmation, AppLanguage.ENGLISH).contains("settings"))
        assertTrue(ConfirmationRules.descriptionFor(confirmation, AppLanguage.HINDI).contains("सेटिंग्स"))
    }
}
