package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material.icons.rounded.StopCircle
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.model.AppLanguage
import com.example.model.OrbState
import com.example.ui.components.NetworkStatusBadge
import com.example.ui.components.OrbStatusPill
import com.example.ui.components.VavasiyaOrb
import com.example.ui.theme.LocalVavasiyaAccents
import com.example.viewmodel.VavasiyaUiState

@Composable
fun VoiceScreen(
    uiState: VavasiyaUiState,
    onOrbClick: () -> Unit,
    onStopAll: () -> Unit,
    onTestVoice: () -> Unit,
    onLanguageChange: (AppLanguage) -> Unit,
    onCommandTap: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val lang = uiState.settings.language
    val isHi = lang == AppLanguage.HINDI
    val accents = LocalVavasiyaAccents.current

    val voicePhrases = listOf(
        "YouTube kholo",
        "Call kholo",
        "Message likho",
        "Settings kholo",
        "Band ho jao",
    )

    Box(
        contentAlignment = Alignment.TopCenter,
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.radialGradient(
                    colors = listOf(
                        accents.orbBlue.copy(alpha = 0.14f),
                        Color.Transparent,
                    ),
                    radius = 900f,
                ),
            ),
    ) {
        LazyColumn(
            horizontalAlignment = Alignment.CenterHorizontally,
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp),
        ) {
            item {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    NetworkStatusBadge(status = uiState.networkStatus, language = lang)
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Translate,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(16.dp),
                        )
                        FilterChip(
                            selected = lang == AppLanguage.ENGLISH,
                            onClick = { onLanguageChange(AppLanguage.ENGLISH) },
                            label = { Text("EN") },
                            modifier = Modifier.testTag("voice_lang_en"),
                        )
                        FilterChip(
                            selected = lang == AppLanguage.HINDI,
                            onClick = { onLanguageChange(AppLanguage.HINDI) },
                            label = { Text("हिं") },
                            modifier = Modifier.testTag("voice_lang_hi"),
                        )
                    }
                }
            }

            item {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        text = if (isHi) "वॉइस असिस्टेंट" else "Voice Studio",
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = if (isHi) {
                            "पुश-टू-टॉक मोड • कोई गुप्त बैकग्राउंड रिकॉर्डिंग नहीं"
                        } else {
                            "Push-to-talk default • No covert background recording"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    VavasiyaOrb(
                        orbState = uiState.orbState,
                        audioLevel = uiState.audioLevel,
                        size = 250.dp,
                        onClick = onOrbClick,
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    OrbStatusPill(orbState = uiState.orbState, language = lang)
                }
            }

            item {
                Surface(
                    shape = MaterialTheme.shapes.large,
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    border = BorderStroke(1.dp, accents.subtleBorder),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.padding(16.dp),
                    ) {
                        val displayLine = when {
                            uiState.partialTranscript.isNotBlank() -> uiState.partialTranscript
                            uiState.statusMessage.isNotBlank() -> uiState.statusMessage
                            uiState.isListening -> if (isHi) "बोलिए, मैं सुन रहा हूँ..." else "Speak now, I am listening..."
                            uiState.isSpeaking -> if (isHi) "उत्तर बोल रहा हूँ..." else "Speaking response..."
                            else -> if (isHi) {
                                "बोलने के लिए ऑर्ब या नीचे वाला बटन दबाएं।"
                            } else {
                                "Tap the glowing orb or button below to speak a command."
                            }
                        }
                        Text(
                            text = displayLine,
                            style = MaterialTheme.typography.bodyLarge,
                            color = if (uiState.orbState == OrbState.ERROR) {
                                MaterialTheme.colorScheme.error
                            } else {
                                MaterialTheme.colorScheme.onSurface
                            },
                            textAlign = TextAlign.Center,
                        )
                        if (uiState.ttsStatusHint.isNotBlank()) {
                            Text(
                                text = uiState.ttsStatusHint,
                                style = MaterialTheme.typography.bodySmall,
                                color = accents.offlineAmber,
                                textAlign = TextAlign.Center,
                            )
                        }
                        if (!uiState.speechRecognitionAvailable) {
                            Text(
                                text = if (isHi) {
                                    "नोट: इस डिवाइस पर Speech Recognition सेवा उपलब्ध नहीं है।"
                                } else {
                                    "Note: Android Speech Recognition service is unavailable on this device."
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.error,
                                textAlign = TextAlign.Center,
                            )
                        }
                    }
                }
            }

            item {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Button(
                        onClick = onOrbClick,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (uiState.isListening) {
                                MaterialTheme.colorScheme.error
                            } else {
                                MaterialTheme.colorScheme.primary
                            },
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .height(52.dp)
                            .testTag("voice_ptt_button"),
                    ) {
                        Icon(
                            imageVector = if (uiState.isListening) Icons.Rounded.StopCircle else Icons.Rounded.Mic,
                            contentDescription = null,
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (uiState.isListening) {
                                if (isHi) "सुनना रोकें" else "Stop Listening"
                            } else {
                                if (isHi) "बोलें" else "Push to Talk"
                            },
                        )
                    }

                    OutlinedButton(
                        onClick = if (uiState.isSpeaking || uiState.isListening) onStopAll else onTestVoice,
                        modifier = Modifier
                            .height(52.dp)
                            .testTag("voice_secondary_button"),
                    ) {
                        Icon(
                            imageVector = if (uiState.isSpeaking || uiState.isListening) {
                                Icons.Rounded.StopCircle
                            } else {
                                Icons.Rounded.RecordVoiceOver
                            },
                            contentDescription = null,
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (uiState.isSpeaking || uiState.isListening) {
                                if (isHi) "बंद" else "Stop"
                            } else {
                                if (isHi) "टेस्ट" else "Test"
                            },
                        )
                    }
                }
            }

            item {
                Surface(
                    shape = MaterialTheme.shapes.large,
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    border = BorderStroke(1.dp, accents.subtleBorder),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.padding(16.dp),
                    ) {
                        Text(
                            text = if (isHi) "आजमाएं ये सुरक्षित कमांड" else "Try These Safe Commands",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        voicePhrases.forEach { phrase ->
                            OutlinedButton(
                                onClick = { onCommandTap(phrase) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("voice_cmd_${phrase.lowercase().replace(" ", "_")}"),
                            ) {
                                Text("\"$phrase\"")
                            }
                        }
                    }
                }
            }

            item {
                Text(
                    text = if (isHi) {
                        "वेक वर्ड \"Vavasiya\" (बैकग्राउंड फ़ोरग्राउंड सर्विस) Phase 5 के लिए नियोजित है।"
                    } else {
                        "Optional wake phrase \"Vavasiya\" (with persistent foreground-service notification) is planned for Phase 5."
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                )
            }
        }
    }
}
