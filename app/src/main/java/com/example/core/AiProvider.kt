package com.example.core

import com.example.model.AppLanguage

/**
 * Provider abstraction so Phase 2 (Gemini via Firebase AI Logic) or other model providers
 * can be plugged in without refactoring the UI or ViewModel.
 */
data class AiRequest(
    val prompt: String,
    val language: AppLanguage,
    val isOnline: Boolean,
    val currentTimeText: String = "",
)

data class AiResponse(
    val routeResult: RouteResult,
    val providerLabel: String,
)

interface AiProvider {
    val providerId: String
    suspend fun respond(request: AiRequest): AiResponse
}

class Phase1OfflineProvider : AiProvider {
    override val providerId: String = "phase1_offline_router"

    override suspend fun respond(request: AiRequest): AiResponse {
        val result = CommandRouter.route(
            rawInput = request.prompt,
            isOnline = request.isOnline,
            currentTimeText = request.currentTimeText,
        )
        return AiResponse(
            routeResult = result,
            providerLabel = "Offline Router • Phase 1",
        )
    }
}
