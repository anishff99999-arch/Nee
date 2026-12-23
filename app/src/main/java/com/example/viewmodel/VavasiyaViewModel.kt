package com.example.viewmodel

import android.app.Application
import android.content.pm.PackageManager
import android.Manifest
import androidx.core.content.ContextCompat
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.core.ActionExecutionResult
import com.example.core.AiProvider
import com.example.core.AiRequest
import com.example.core.AndroidActionExecutor
import com.example.core.ConfirmationRules
import com.example.core.NetworkMonitor
import com.example.core.Phase1OfflineProvider
import com.example.core.RouteResult
import com.example.core.SettingsRepository
import com.example.core.VoiceManager
import com.example.model.AppLanguage
import com.example.model.AppSettings
import com.example.model.ChatMessage
import com.example.model.ChatSender
import com.example.model.ConfirmationActionType
import com.example.model.LocalNote
import com.example.model.MessageTag
import com.example.model.NetworkStatus
import com.example.model.OrbState
import com.example.model.PendingConfirmation
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

data class VavasiyaUiState(
    val settings: AppSettings = AppSettings(),
    val networkStatus: NetworkStatus = NetworkStatus(),
    val orbState: OrbState = OrbState.IDLE,
    val statusMessage: String = "",
    val messages: List<ChatMessage> = emptyList(),
    val localNotes: List<LocalNote> = emptyList(),
    val pendingConfirmation: PendingConfirmation? = null,
    val showMicRationale: Boolean = false,
    val micPermissionGranted: Boolean = false,
    val isListening: Boolean = false,
    val isSpeaking: Boolean = false,
    val ttsReady: Boolean = false,
    val ttsStatusHint: String = "",
    val partialTranscript: String = "",
    val audioLevel: Float = 0f,
    val speechRecognitionAvailable: Boolean = true,
)

class VavasiyaViewModel(application: Application) : AndroidViewModel(application) {

    private val settingsRepository = SettingsRepository(application)
    private val networkMonitor = NetworkMonitor(application)
    private val aiProvider: AiProvider = Phase1OfflineProvider()

    private val voiceManager = VoiceManager(
        context = application,
        onTranscriptReady = { transcript ->
            handleUserMessage(text = transcript, fromVoice = true)
        },
        onVoiceError = { errorMsg ->
            showTemporaryOrbError(errorMsg)
        },
    )

    private val _uiState = MutableStateFlow(
        VavasiyaUiState(
            micPermissionGranted = hasMicPermission(),
            messages = listOf(welcomeMessage(AppLanguage.ENGLISH)),
            localNotes = listOf(
                LocalNote(
                    id = "starter-note-1",
                    text = "Say \"YouTube kholo\", \"Call kholo\", \"Message likho\", or \"Settings kholo\".",
                ),
            ),
            speechRecognitionAvailable = voiceManager.isSpeechRecognitionAvailable,
        ),
    )
    val uiState: StateFlow<VavasiyaUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            settingsRepository.settingsFlow.collect { loadedSettings ->
                voiceManager.updateSettings(loadedSettings.language, loadedSettings.speechRate)
                _uiState.update { state ->
                    val updatedMessages = if (state.messages.size == 1 && state.messages.first().id == "welcome") {
                        listOf(welcomeMessage(loadedSettings.language))
                    } else {
                        state.messages
                    }
                    state.copy(settings = loadedSettings, messages = updatedMessages)
                }
            }
        }

        viewModelScope.launch {
            networkMonitor.status.collect { net ->
                _uiState.update { it.copy(networkStatus = net) }
            }
        }

        viewModelScope.launch {
            voiceManager.isListening.collect { listening ->
                _uiState.update { state ->
                    state.copy(
                        isListening = listening,
                        orbState = computeOrbState(
                            current = state.orbState,
                            isListening = listening,
                            isSpeaking = state.isSpeaking,
                        ),
                    )
                }
            }
        }

        viewModelScope.launch {
            voiceManager.isSpeaking.collect { speaking ->
                _uiState.update { state ->
                    state.copy(
                        isSpeaking = speaking,
                        orbState = computeOrbState(
                            current = state.orbState,
                            isListening = state.isListening,
                            isSpeaking = speaking,
                        ),
                    )
                }
            }
        }

        viewModelScope.launch {
            voiceManager.ttsReady.collect { ready ->
                _uiState.update { it.copy(ttsReady = ready) }
            }
        }

        viewModelScope.launch {
            voiceManager.ttsStatusHint.collect { hint ->
                _uiState.update { it.copy(ttsStatusHint = hint) }
            }
        }

        viewModelScope.launch {
            voiceManager.partialTranscript.collect { partial ->
                _uiState.update { it.copy(partialTranscript = partial) }
            }
        }

        viewModelScope.launch {
            voiceManager.audioLevel.collect { level ->
                _uiState.update { it.copy(audioLevel = level) }
            }
        }
    }

    private fun computeOrbState(
        current: OrbState,
        isListening: Boolean,
        isSpeaking: Boolean,
    ): OrbState = when {
        isListening -> OrbState.LISTENING
        isSpeaking -> OrbState.SPEAKING
        current == OrbState.THINKING -> OrbState.THINKING
        current == OrbState.ERROR -> OrbState.ERROR
        else -> OrbState.IDLE
    }

    private fun hasMicPermission(): Boolean =
        ContextCompat.checkSelfPermission(
            getApplication(),
            Manifest.permission.RECORD_AUDIO,
        ) == PackageManager.PERMISSION_GRANTED

    fun refreshPermissions() {
        _uiState.update {
            it.copy(
                micPermissionGranted = hasMicPermission(),
                speechRecognitionAvailable = voiceManager.isSpeechRecognitionAvailable,
            )
        }
    }

    fun requestOrToggleListening() {
        refreshPermissions()
        val state = _uiState.value
        if (state.isListening) {
            voiceManager.stopListening()
            _uiState.update { it.copy(orbState = OrbState.IDLE, statusMessage = "") }
            return
        }
        if (state.isSpeaking) {
            voiceManager.stopSpeaking()
        }
        if (!state.micPermissionGranted) {
            _uiState.update { it.copy(showMicRationale = true) }
            return
        }
        _uiState.update { it.copy(statusMessage = "", orbState = OrbState.LISTENING) }
        voiceManager.startListening()
    }

    fun dismissMicRationale() {
        _uiState.update { it.copy(showMicRationale = false) }
    }

    fun onMicPermissionResult(granted: Boolean) {
        _uiState.update { it.copy(micPermissionGranted = granted, showMicRationale = false) }
        if (granted) {
            voiceManager.startListening()
        } else {
            val lang = _uiState.value.settings.language
            showTemporaryOrbError(
                if (lang == AppLanguage.HINDI) {
                    "माइक्रोफ़ोन अनुमति नहीं दी गई। आप टाइप करके चैट जारी रख सकते हैं।"
                } else {
                    "Microphone permission was denied. You can continue using text chat."
                },
            )
        }
    }

    fun stopAllVoice() {
        voiceManager.stopAll()
        val lang = _uiState.value.settings.language
        _uiState.update {
            it.copy(
                orbState = OrbState.IDLE,
                statusMessage = if (lang == AppLanguage.HINDI) "आवाज़ और सुनना बंद किया गया।" else "Stopped speaking and listening.",
            )
        }
    }

    fun speakMessage(text: String) {
        _uiState.update { it.copy(statusMessage = "") }
        voiceManager.speak(text)
    }

    fun testVoice() {
        val lang = _uiState.value.settings.language
        val sample = if (lang == AppLanguage.HINDI) {
            "नमस्ते, मैं Vavasiya AI हूँ। आपका पर्सनल AI, आपकी डिजिटल दुनिया।"
        } else {
            "Hello, I am Vavasiya AI. Your Personal AI. Your Digital World."
        }
        voiceManager.speak(sample)
    }

    fun handleUserMessage(text: String, fromVoice: Boolean = false) {
        val cleaned = text.trim()
        if (cleaned.isEmpty()) return

        val lang = _uiState.value.settings.language
        val userMsg = ChatMessage(
            id = UUID.randomUUID().toString(),
            sender = ChatSender.USER,
            text = cleaned,
            tag = if (fromVoice) MessageTag.VOICE else null,
        )

        _uiState.update { state ->
            state.copy(
                messages = state.messages + userMsg,
                orbState = OrbState.THINKING,
                statusMessage = "",
            )
        }

        viewModelScope.launch {
            delay(380)
            val timeFormat = SimpleDateFormat("hh:mm a", Locale.getDefault()).format(Date())
            val response = aiProvider.respond(
                AiRequest(
                    prompt = cleaned,
                    language = lang,
                    isOnline = _uiState.value.networkStatus.isConnected,
                    currentTimeText = timeFormat,
                ),
            )
            val replyText = response.routeResult.textFor(lang)
            val tag = when (response.routeResult) {
                is RouteResult.ActionRequest -> MessageTag.CONFIRMATION
                is RouteResult.StopListeningAndSpeech -> MessageTag.STATUS
                is RouteResult.DirectReply -> if (response.routeResult.isHelp) MessageTag.HELP else MessageTag.OFFLINE_ROUTER
                is RouteResult.OfflineFallback -> MessageTag.OFFLINE_FALLBACK
                is RouteResult.SaveNote -> MessageTag.OFFLINE_ROUTER
            }

            val assistantMsg = ChatMessage(
                id = UUID.randomUUID().toString(),
                sender = ChatSender.ASSISTANT,
                text = replyText,
                tag = tag,
            )

            _uiState.update { state ->
                val updatedNotes = if (response.routeResult is RouteResult.SaveNote) {
                    listOf(
                        LocalNote(
                            id = UUID.randomUUID().toString(),
                            text = response.routeResult.noteText,
                        ),
                    ) + state.localNotes
                } else {
                    state.localNotes
                }

                val pending = if (response.routeResult is RouteResult.ActionRequest &&
                    ConfirmationRules.requiresConfirmation(response.routeResult.actionType)
                ) {
                    ConfirmationRules.buildConfirmation(
                        actionType = response.routeResult.actionType,
                        payload = response.routeResult.payload,
                    )
                } else {
                    state.pendingConfirmation
                }

                state.copy(
                    messages = state.messages + assistantMsg,
                    localNotes = updatedNotes,
                    pendingConfirmation = pending,
                    orbState = OrbState.IDLE,
                )
            }

            when (response.routeResult) {
                is RouteResult.StopListeningAndSpeech -> {
                    voiceManager.stopAll()
                }
                else -> {
                    if (_uiState.value.settings.autoSpeakReplies && _uiState.value.ttsReady) {
                        voiceManager.speak(replyText)
                    }
                }
            }
        }
    }

    fun requestConfirmation(actionType: ConfirmationActionType, payload: String = "") {
        _uiState.update {
            it.copy(
                pendingConfirmation = ConfirmationRules.buildConfirmation(actionType, payload),
            )
        }
    }

    fun dismissConfirmation() {
        _uiState.update { it.copy(pendingConfirmation = null) }
    }

    fun confirmPendingAction() {
        val pending = _uiState.value.pendingConfirmation ?: return
        val lang = _uiState.value.settings.language
        _uiState.update { it.copy(pendingConfirmation = null) }

        val ctx = getApplication<Application>()
        if (pending.actionType == ConfirmationActionType.CLEAR_CHAT) {
            _uiState.update {
                it.copy(
                    messages = listOf(welcomeMessage(lang)),
                    statusMessage = if (lang == AppLanguage.HINDI) "चैट इतिहास साफ़ कर दिया गया।" else "Chat history cleared.",
                )
            }
            return
        }

        val result = when (pending.actionType) {
            ConfirmationActionType.OPEN_YOUTUBE -> AndroidActionExecutor.openYouTube(ctx)
            ConfirmationActionType.OPEN_DIALER -> AndroidActionExecutor.openDialer(ctx, pending.payload)
            ConfirmationActionType.OPEN_SMS_COMPOSER -> AndroidActionExecutor.openSmsComposer(ctx, pending.payload)
            ConfirmationActionType.OPEN_SETTINGS -> AndroidActionExecutor.openDeviceSettings(ctx)
            ConfirmationActionType.CLEAR_CHAT -> return
        }

        val (text, isError) = when (result) {
            is ActionExecutionResult.Success -> (if (lang == AppLanguage.HINDI) result.messageHi else result.messageEn) to false
            is ActionExecutionResult.Failure -> (if (lang == AppLanguage.HINDI) result.messageHi else result.messageEn) to true
        }

        _uiState.update { state ->
            state.copy(
                messages = state.messages + ChatMessage(
                    id = UUID.randomUUID().toString(),
                    sender = ChatSender.SYSTEM,
                    text = text,
                    tag = MessageTag.STATUS,
                ),
                statusMessage = text,
                orbState = if (isError) OrbState.ERROR else state.orbState,
            )
        }

        if (isError) {
            viewModelScope.launch {
                delay(2800)
                _uiState.update { if (it.orbState == OrbState.ERROR) it.copy(orbState = OrbState.IDLE) else it }
            }
        }
    }

    fun addLocalNote(text: String) {
        val cleaned = text.trim()
        if (cleaned.isEmpty()) return
        _uiState.update { state ->
            state.copy(
                localNotes = listOf(
                    LocalNote(id = UUID.randomUUID().toString(), text = cleaned),
                ) + state.localNotes,
            )
        }
    }

    fun deleteLocalNote(noteId: String) {
        _uiState.update { state ->
            state.copy(localNotes = state.localNotes.filterNot { it.id == noteId })
        }
    }

    fun setLanguage(language: AppLanguage) {
        viewModelScope.launch { settingsRepository.setLanguage(language) }
    }

    fun setSpeechRate(rate: Float) {
        viewModelScope.launch { settingsRepository.setSpeechRate(rate) }
    }

    fun setDarkMode(enabled: Boolean) {
        viewModelScope.launch { settingsRepository.setDarkMode(enabled) }
    }

    fun setAutoSpeak(enabled: Boolean) {
        viewModelScope.launch { settingsRepository.setAutoSpeak(enabled) }
    }

    fun openAppSettings() {
        AndroidActionExecutor.openAppPermissionSettings(getApplication())
    }

    fun clearStatusBanner() {
        _uiState.update { it.copy(statusMessage = "") }
    }

    private fun showTemporaryOrbError(message: String) {
        _uiState.update { it.copy(orbState = OrbState.ERROR, statusMessage = message) }
        viewModelScope.launch {
            delay(3200)
            _uiState.update { state ->
                if (state.orbState == OrbState.ERROR && !state.isListening && !state.isSpeaking) {
                    state.copy(orbState = OrbState.IDLE)
                } else {
                    state
                }
            }
        }
    }

    override fun onCleared() {
        voiceManager.release()
        networkMonitor.unregister()
        super.onCleared()
    }

    companion object {
        private fun welcomeMessage(language: AppLanguage): ChatMessage = ChatMessage(
            id = "welcome",
            sender = ChatSender.ASSISTANT,
            text = if (language == AppLanguage.HINDI) {
                "नमस्ते! मैं Vavasiya AI हूँ — आपका पर्सनल AI (Phase 1)।\nअभी सुरक्षित ऑफ़लाइन कमांड राउटर तैयार है: \"YouTube kholo\", \"Call kholo\", \"Message likho\", \"Settings kholo\", \"Band ho jao\"।"
            } else {
                "Welcome! I am Vavasiya AI — Your Personal AI (Phase 1).\nMy safe offline command router is active. Try: \"YouTube kholo\", \"Call kholo\", \"Message likho\", \"Settings kholo\", or \"Band ho jao\"."
            },
            tag = MessageTag.OFFLINE_ROUTER,
        )
    }
}
