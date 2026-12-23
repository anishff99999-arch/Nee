package com.example.core

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import com.example.model.AppLanguage
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.Locale
import java.util.UUID

/**
 * Manages native Android TextToSpeech and SpeechRecognizer lifecycles safely.
 * No background recording or secret audio capture is ever performed.
 */
class VoiceManager(
    context: Context,
    private val onTranscriptReady: (String) -> Unit,
    private val onVoiceError: (String) -> Unit,
) : TextToSpeech.OnInitListener {

    private val appContext = context.applicationContext

    private var tts: TextToSpeech? = null
    private var speechRecognizer: SpeechRecognizer? = null
    private var currentLanguage: AppLanguage = AppLanguage.ENGLISH
    private var currentSpeechRate: Float = 1.0f

    private val _ttsReady = MutableStateFlow(false)
    val ttsReady: StateFlow<Boolean> = _ttsReady.asStateFlow()

    private val _ttsStatusHint = MutableStateFlow("")
    val ttsStatusHint: StateFlow<String> = _ttsStatusHint.asStateFlow()

    private val _isSpeaking = MutableStateFlow(false)
    val isSpeaking: StateFlow<Boolean> = _isSpeaking.asStateFlow()

    private val _isListening = MutableStateFlow(false)
    val isListening: StateFlow<Boolean> = _isListening.asStateFlow()

    private val _partialTranscript = MutableStateFlow("")
    val partialTranscript: StateFlow<String> = _partialTranscript.asStateFlow()

    private val _audioLevel = MutableStateFlow(0f)
    val audioLevel: StateFlow<Float> = _audioLevel.asStateFlow()

    val isSpeechRecognitionAvailable: Boolean
        get() = try {
            SpeechRecognizer.isRecognitionAvailable(appContext)
        } catch (_: Exception) {
            false
        }

    init {
        try {
            tts = TextToSpeech(appContext, this)
        } catch (_: Exception) {
            _ttsReady.value = false
            _ttsStatusHint.value = "Text-to-Speech unavailable on this device."
        }
    }

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            tts?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                override fun onStart(utteranceId: String?) {
                    _isSpeaking.value = true
                }

                override fun onDone(utteranceId: String?) {
                    _isSpeaking.value = false
                }

                @Deprecated("Deprecated in Java")
                override fun onError(utteranceId: String?) {
                    _isSpeaking.value = false
                }

                override fun onError(utteranceId: String?, errorCode: Int) {
                    _isSpeaking.value = false
                }
            })
            _ttsReady.value = true
            applyTtsConfig()
        } else {
            _ttsReady.value = false
            _ttsStatusHint.value = "Android TTS engine did not initialize."
        }
    }

    fun updateSettings(language: AppLanguage, speechRate: Float) {
        currentLanguage = language
        currentSpeechRate = speechRate.coerceIn(0.6f, 1.6f)
        if (_ttsReady.value) {
            applyTtsConfig()
        }
    }

    private fun applyTtsConfig() {
        val engine = tts ?: return
        val targetLocale = Locale.forLanguageTag(currentLanguage.localeTag)
        val result = engine.setLanguage(targetLocale)
        _ttsStatusHint.value = when (result) {
            TextToSpeech.LANG_MISSING_DATA, TextToSpeech.LANG_NOT_SUPPORTED -> {
                if (currentLanguage == AppLanguage.HINDI) {
                    "Hindi voice pack missing; falling back to default device voice."
                } else {
                    "Selected voice pack missing; using device default voice."
                }
            }
            else -> ""
        }
        engine.setSpeechRate(currentSpeechRate)
    }

    fun speak(text: String) {
        if (text.isBlank()) return
        if (!_ttsReady.value) {
            onVoiceError(
                if (currentLanguage == AppLanguage.HINDI) {
                    "इस डिवाइस पर Text-to-Speech अभी उपलब्ध नहीं है।"
                } else {
                    "Text-to-Speech is not ready on this device yet."
                },
            )
            return
        }
        stopListening()
        val utteranceId = UUID.randomUUID().toString()
        tts?.setSpeechRate(currentSpeechRate)
        tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, utteranceId)
    }

    fun stopSpeaking() {
        try {
            tts?.stop()
        } catch (_: Exception) {
            // Ignore
        }
        _isSpeaking.value = false
    }

    fun startListening() {
        stopSpeaking()
        if (!isSpeechRecognitionAvailable) {
            _isListening.value = false
            onVoiceError(
                if (currentLanguage == AppLanguage.HINDI) {
                    "इस डिवाइस पर Android Speech Recognition उपलब्ध नहीं है। आप टाइप करके चैट कर सकते हैं।"
                } else {
                    "Android Speech Recognition is unavailable on this device. You can type commands in AI Chat."
                },
            )
            return
        }

        try {
            if (speechRecognizer == null) {
                speechRecognizer = SpeechRecognizer.createSpeechRecognizer(appContext).apply {
                    setRecognitionListener(recognitionListener)
                }
            }
            val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                putExtra(RecognizerIntent.EXTRA_LANGUAGE, currentLanguage.localeTag)
                putExtra(RecognizerIntent.EXTRA_LANGUAGE_PREFERENCE, currentLanguage.localeTag)
                putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
                putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 1)
            }
            _partialTranscript.value = ""
            _audioLevel.value = 0f
            _isListening.value = true
            speechRecognizer?.startListening(intent)
        } catch (_: Exception) {
            _isListening.value = false
            _audioLevel.value = 0f
            onVoiceError(
                if (currentLanguage == AppLanguage.HINDI) {
                    "माइक्रोफ़ोन शुरू नहीं हो सका। कृपया अनुमति जाँचें और दोबारा कोशिश करें।"
                } else {
                    "Could not start microphone listening. Please check permission and try again."
                },
            )
        }
    }

    fun stopListening() {
        try {
            speechRecognizer?.stopListening()
            speechRecognizer?.cancel()
        } catch (_: Exception) {
            // Ignore
        }
        _isListening.value = false
        _audioLevel.value = 0f
    }

    fun stopAll() {
        stopListening()
        stopSpeaking()
    }

    fun release() {
        stopAll()
        try {
            speechRecognizer?.destroy()
        } catch (_: Exception) {
            // Ignore
        }
        speechRecognizer = null
        try {
            tts?.shutdown()
        } catch (_: Exception) {
            // Ignore
        }
        tts = null
    }

    private val recognitionListener = object : RecognitionListener {
        override fun onReadyForSpeech(params: Bundle?) {
            _isListening.value = true
        }

        override fun onBeginningOfSpeech() {
            _isListening.value = true
        }

        override fun onRmsChanged(rmsdB: Float) {
            val normalized = ((rmsdB + 2f) / 12f).coerceIn(0f, 1f)
            _audioLevel.value = normalized
        }

        override fun onBufferReceived(buffer: ByteArray?) = Unit

        override fun onEndOfSpeech() {
            _audioLevel.value = 0f
        }

        override fun onError(error: Int) {
            _isListening.value = false
            _audioLevel.value = 0f
            val isHi = currentLanguage == AppLanguage.HINDI
            val message = when (error) {
                SpeechRecognizer.ERROR_NO_MATCH -> if (isHi) "आवाज़ साफ़ नहीं सुनी गई। कृपया फिर बोलें।" else "I didn't catch that. Please try speaking again."
                SpeechRecognizer.ERROR_SPEECH_TIMEOUT -> if (isHi) "कोई आवाज़ नहीं मिली। माइक दबाकर फिर कोशिश करें।" else "No speech detected. Tap the orb to try again."
                SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS -> if (isHi) "माइक्रोफ़ोन अनुमति जरूरी है।" else "Microphone permission is required for voice input."
                SpeechRecognizer.ERROR_NETWORK, SpeechRecognizer.ERROR_NETWORK_TIMEOUT -> if (isHi) "वॉइस पहचान के लिए इंटरनेट या ऑफ़लाइन लैंग्वेज पैक चाहिए। आप टाइप भी कर सकते हैं।" else "Speech recognition needs internet or an offline voice pack. You can also type commands."
                SpeechRecognizer.ERROR_AUDIO -> if (isHi) "माइक्रोफ़ोन ऑडियो त्रुटि हुई।" else "Audio recording error occurred."
                SpeechRecognizer.ERROR_RECOGNIZER_BUSY -> if (isHi) "स्पीच रिकॉग्नाइज़र व्यस्त है। एक सेकंड बाद कोशिश करें।" else "Speech recognizer is busy. Try again in a moment."
                else -> if (isHi) "वॉइस इनपुट उपलब्ध नहीं रहा। कृपया दोबारा कोशिश करें।" else "Voice input encountered an issue. Please try again."
            }
            onVoiceError(message)
        }

        override fun onResults(results: Bundle?) {
            _isListening.value = false
            _audioLevel.value = 0f
            val matches = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
            val best = matches?.firstOrNull()?.trim().orEmpty()
            _partialTranscript.value = ""
            if (best.isNotEmpty()) {
                onTranscriptReady(best)
            }
        }

        override fun onPartialResults(partialResults: Bundle?) {
            val matches = partialResults?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
            _partialTranscript.value = matches?.firstOrNull()?.trim().orEmpty()
        }

        override fun onEvent(eventType: Int, params: Bundle?) = Unit
    }
}
