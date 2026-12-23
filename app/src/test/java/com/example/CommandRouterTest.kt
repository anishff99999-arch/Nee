package com.example

import com.example.core.CommandRouter
import com.example.core.RouteResult
import com.example.model.AppLanguage
import com.example.model.ConfirmationActionType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CommandRouterTest {

    @Test
    fun `youtube kholo routes to OPEN_YOUTUBE`() {
        val result = CommandRouter.route("YouTube kholo", isOnline = false)
        assertTrue(result is RouteResult.ActionRequest)
        val action = result as RouteResult.ActionRequest
        assertEquals(ConfirmationActionType.OPEN_YOUTUBE, action.actionType)
    }

    @Test
    fun `hindi devanagari youtube routes to OPEN_YOUTUBE`() {
        val result = CommandRouter.route("यूट्यूब खोलो", isOnline = false)
        assertTrue(result is RouteResult.ActionRequest)
        assertEquals(
            ConfirmationActionType.OPEN_YOUTUBE,
            (result as RouteResult.ActionRequest).actionType,
        )
    }

    @Test
    fun `call kholo routes to OPEN_DIALER and extracts phone number`() {
        val result = CommandRouter.route("Call kholo 9876543210", isOnline = false)
        assertTrue(result is RouteResult.ActionRequest)
        val action = result as RouteResult.ActionRequest
        assertEquals(ConfirmationActionType.OPEN_DIALER, action.actionType)
        assertEquals("9876543210", action.payload)
    }

    @Test
    fun `message likho routes to OPEN_SMS_COMPOSER with draft`() {
        val result = CommandRouter.route("Message likho: Main 10 minute mein aa raha hoon", isOnline = false)
        assertTrue(result is RouteResult.ActionRequest)
        val action = result as RouteResult.ActionRequest
        assertEquals(ConfirmationActionType.OPEN_SMS_COMPOSER, action.actionType)
        assertEquals("Main 10 minute mein aa raha hoon", action.payload)
    }

    @Test
    fun `settings kholo routes to OPEN_SETTINGS`() {
        val result = CommandRouter.route("Settings kholo", isOnline = false)
        assertTrue(result is RouteResult.ActionRequest)
        assertEquals(
            ConfirmationActionType.OPEN_SETTINGS,
            (result as RouteResult.ActionRequest).actionType,
        )
    }

    @Test
    fun `band ho jao routes to immediate StopListeningAndSpeech`() {
        val result = CommandRouter.route("Band ho jao", isOnline = true)
        assertTrue(result is RouteResult.StopListeningAndSpeech)
    }

    @Test
    fun `clear chat requires CLEAR_CHAT action request`() {
        val result = CommandRouter.route("clear chat", isOnline = false)
        assertTrue(result is RouteResult.ActionRequest)
        assertEquals(
            ConfirmationActionType.CLEAR_CHAT,
            (result as RouteResult.ActionRequest).actionType,
        )
    }

    @Test
    fun `note prefix saves local note`() {
        val result = CommandRouter.route("Note: Buy milk tomorrow", isOnline = false)
        assertTrue(result is RouteResult.SaveNote)
        assertEquals("Buy milk tomorrow", (result as RouteResult.SaveNote).noteText)
    }

    @Test
    fun `time command returns current time text`() {
        val result = CommandRouter.route("Time kya hua", isOnline = false, currentTimeText = "09:45 AM")
        assertTrue(result is RouteResult.DirectReply)
        assertTrue(result.textFor(AppLanguage.ENGLISH).contains("09:45 AM"))
        assertTrue(result.textFor(AppLanguage.HINDI).contains("09:45 AM"))
    }

    @Test
    fun `unknown query offline returns honest offline fallback`() {
        val result = CommandRouter.route("Tell me quantum physics news", isOnline = false)
        assertTrue(result is RouteResult.OfflineFallback)
        assertTrue(result.textFor(AppLanguage.ENGLISH).contains("offline", ignoreCase = true))
        assertTrue(result.textFor(AppLanguage.HINDI).contains("ऑफ़लाइन"))
    }

    @Test
    fun `unknown query online honestly states Phase 2 cloud AI is pending`() {
        val result = CommandRouter.route("Write me a poem", isOnline = true)
        assertTrue(result is RouteResult.OfflineFallback)
        assertTrue(result.textFor(AppLanguage.ENGLISH).contains("Phase 2"))
        assertTrue(result.textFor(AppLanguage.HINDI).contains("Phase 2"))
    }
}
