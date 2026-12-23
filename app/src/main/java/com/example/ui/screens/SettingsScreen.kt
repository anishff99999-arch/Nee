package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.Policy
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.model.AppLanguage
import com.example.model.ConfirmationActionType
import com.example.model.FeatureMatrixItem
import com.example.model.FeatureStatus
import com.example.ui.components.FeatureStatusChip
import com.example.ui.components.PhaseTag
import com.example.ui.theme.LocalVavasiyaAccents
import com.example.viewmodel.VavasiyaUiState
import kotlin.math.roundToInt

@Composable
fun SettingsScreen(
    uiState: VavasiyaUiState,
    onLanguageChange: (AppLanguage) -> Unit,
    onSpeechRateChange: (Float) -> Unit,
    onDarkModeChange: (Boolean) -> Unit,
    onAutoSpeakChange: (Boolean) -> Unit,
    onTestVoice: () -> Unit,
    onRequestMicPermission: () -> Unit,
    onOpenAppSettings: () -> Unit,
    onClearChatRequest: (ConfirmationActionType) -> Unit,
    modifier: Modifier = Modifier,
) {
    val settings = uiState.settings
    val lang = settings.language
    val isHi = lang == AppLanguage.HINDI
    val accents = LocalVavasiyaAccents.current
    var privacyExpanded by remember { mutableStateOf(false) }

    val featureMatrix = remember {
        listOf(
            FeatureMatrixItem(
                titleEn = "Animated 3D AI Orb & Dark Navy UI",
                titleHi = "एनिमेटेड 3D AI ऑर्ब व डार्क नेवी UI",
                detailEn = "Idle, listening, thinking, speaking, and error states.",
                detailHi = "Idle, listening, thinking, speaking और error स्टेट्स।",
                status = FeatureStatus.WORKING,
            ),
            FeatureMatrixItem(
                titleEn = "Hindi & English Chat + Offline Router",
                titleHi = "हिंदी/इंग्लिश चैट + ऑफ़लाइन राउटर",
                detailEn = "YouTube, dialer, SMS draft, Settings, Stop, Time, Help, Notes.",
                detailHi = "YouTube, डायलर, SMS ड्राफ्ट, Settings, Stop, समय, मदद, नोट्स।",
                status = FeatureStatus.WORKING,
            ),
            FeatureMatrixItem(
                titleEn = "Android TextToSpeech & Speech Input",
                titleHi = "Android TextToSpeech व वॉइस इनपुट",
                detailEn = "Uses device TTS/STT; Hindi voice pack may need download.",
                detailHi = "फोन का TTS/STT उपयोग करता है; हिंदी पैक डाउनलोड करना पड़ सकता है।",
                status = FeatureStatus.WORKING,
            ),
            FeatureMatrixItem(
                titleEn = "Cloud Gemini AI (Firebase AI Logic)",
                titleHi = "क्लाउड Gemini AI (Firebase AI Logic)",
                detailEn = "Scheduled for Phase 2. No API keys are embedded in Phase 1.",
                detailHi = "Phase 2 के लिए नियोजित। Phase 1 में कोई API key नहीं रखी गई।",
                status = FeatureStatus.REQUIRES_SETUP,
            ),
            FeatureMatrixItem(
                titleEn = "Multi-Agent System & Studio",
                titleHi = "मल्टी-एजेंट सिस्टम व स्टूडियो",
                detailEn = "Coding, Research, Creative, Study, Manager, DeviceActions.",
                detailHi = "Phase 3 में सुरक्षा पुष्टि के साथ जुड़ेंगे।",
                status = FeatureStatus.COMING_LATER,
            ),
            FeatureMatrixItem(
                titleEn = "Always-On Background Wake / Silent Calls",
                titleHi = "साइलेंट कॉल / बैकग्राउंड निगरानी",
                detailEn = "Restricted by Android security and Google Play policy.",
                detailHi = "Android सुरक्षा व Google Play नीति के कारण सीमित / अस्वीकृत।",
                status = FeatureStatus.NOT_SUPPORTED,
            ),
        )
    }

    Box(contentAlignment = Alignment.TopCenter, modifier = modifier.fillMaxSize()) {
        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 760.dp),
        ) {
            item {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        text = if (isHi) "सेटिंग्स और प्राइवेसी" else "Settings & Privacy",
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                    PhaseTag(label = "v1.0 • Phase 1", highlighted = true)
                }
            }

            // Language & Theme
            item {
                Card(
                    shape = MaterialTheme.shapes.large,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
                    border = BorderStroke(1.dp, accents.subtleBorder),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(14.dp),
                        modifier = Modifier.padding(16.dp),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Icon(Icons.Rounded.Translate, null, tint = MaterialTheme.colorScheme.primary)
                            Text(
                                text = if (isHi) "भाषा (Language)" else "Language",
                                style = MaterialTheme.typography.titleMedium,
                            )
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            AppLanguage.entries.forEach { option ->
                                FilterChip(
                                    selected = settings.language == option,
                                    onClick = { onLanguageChange(option) },
                                    label = { Text(option.displayName) },
                                    modifier = Modifier.testTag("settings_lang_${option.code}"),
                                )
                            }
                        }

                        HorizontalDivider(color = accents.subtleBorder)

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier.weight(1f),
                            ) {
                                Icon(Icons.Rounded.DarkMode, null, tint = MaterialTheme.colorScheme.secondary)
                                Column {
                                    Text(
                                        text = if (isHi) "डार्क नेवी थीम" else "Dark Navy Theme",
                                        style = MaterialTheme.typography.titleSmall,
                                    )
                                    Text(
                                        text = if (isHi) "ऑफ़ करने पर लाइट थीम" else "Turn off for Light theme",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                            }
                            Switch(
                                checked = settings.darkMode,
                                onCheckedChange = onDarkModeChange,
                                modifier = Modifier.testTag("settings_dark_mode_switch"),
                            )
                        }
                    }
                }
            }

            // Speech & Voice Controls
            item {
                Card(
                    shape = MaterialTheme.shapes.large,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
                    border = BorderStroke(1.dp, accents.subtleBorder),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.padding(16.dp),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Icon(Icons.Rounded.RecordVoiceOver, null, tint = MaterialTheme.colorScheme.primary)
                            Text(
                                text = if (isHi) "आवाज़ (Text-to-Speech)" else "Speech & Voice",
                                style = MaterialTheme.typography.titleMedium,
                            )
                        }

                        val speedLabel = ((settings.speechRate * 10f).roundToInt() / 10f)
                        Row(
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Text(
                                text = if (isHi) "बोलने की गति" else "Speech Rate",
                                style = MaterialTheme.typography.bodyMedium,
                            )
                            Text(
                                text = "${speedLabel}x",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.primary,
                            )
                        }
                        Slider(
                            value = settings.speechRate,
                            onValueChange = onSpeechRateChange,
                            valueRange = 0.6f..1.6f,
                            steps = 9,
                            modifier = Modifier.testTag("settings_speech_rate_slider"),
                        )

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = if (isHi) "उत्तर अपने आप बोलें" else "Auto-speak Replies",
                                    style = MaterialTheme.typography.titleSmall,
                                )
                                Text(
                                    text = if (isHi) "चैट के उत्तर आवाज़ में पढ़ें" else "Read assistant replies aloud",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            Switch(
                                checked = settings.autoSpeakReplies,
                                onCheckedChange = onAutoSpeakChange,
                                modifier = Modifier.testTag("settings_auto_speak_switch"),
                            )
                        }

                        OutlinedButton(
                            onClick = onTestVoice,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("settings_test_voice_button"),
                        ) {
                            Icon(Icons.Rounded.RecordVoiceOver, null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(if (isHi) "आवाज़ टेस्ट करें" else "Test Voice Output")
                        }
                    }
                }
            }

            // Permissions Status
            item {
                Card(
                    shape = MaterialTheme.shapes.large,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
                    border = BorderStroke(1.dp, accents.subtleBorder),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.padding(16.dp),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Icon(Icons.Rounded.Security, null, tint = MaterialTheme.colorScheme.primary)
                            Text(
                                text = if (isHi) "अनुमतियाँ (Least Privilege)" else "Permissions",
                                style = MaterialTheme.typography.titleMedium,
                            )
                        }

                        Surface(
                            shape = MaterialTheme.shapes.medium,
                            color = MaterialTheme.colorScheme.surfaceContainerHigh,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier.padding(12.dp),
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    modifier = Modifier.weight(1f),
                                ) {
                                    Icon(Icons.Rounded.Mic, null, tint = MaterialTheme.colorScheme.primary)
                                    Column {
                                        Text("RECORD_AUDIO", style = MaterialTheme.typography.titleSmall)
                                        Text(
                                            text = if (uiState.micPermissionGranted) {
                                                if (isHi) "स्वीकृत (केवल माइक दबाने पर)" else "Granted (push-to-talk only)"
                                            } else {
                                                if (isHi) "नहीं दी गई" else "Not granted"
                                            },
                                            style = MaterialTheme.typography.bodySmall,
                                            color = if (uiState.micPermissionGranted) accents.onlineGreen else accents.offlineAmber,
                                        )
                                    }
                                }
                                if (!uiState.micPermissionGranted) {
                                    Button(
                                        onClick = onRequestMicPermission,
                                        modifier = Modifier.testTag("settings_grant_mic_button"),
                                    ) {
                                        Text(if (isHi) "अनुमति दें" else "Grant")
                                    }
                                }
                            }
                        }

                        Text(
                            text = if (isHi) {
                                "सुरक्षा के लिए CALL_PHONE, SEND_SMS, READ_CONTACTS और स्टोरेज अनुमतियाँ Phase 1 में नहीं माँगी जातीं।"
                            } else {
                                "For safety, CALL_PHONE, SEND_SMS, READ_CONTACTS, and broad storage permissions are intentionally NOT requested in Phase 1."
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )

                        OutlinedButton(
                            onClick = onOpenAppSettings,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("settings_open_app_info_button"),
                        ) {
                            Text(if (isHi) "Android ऐप अनुमतियाँ खोलें" else "Open App Permissions")
                        }
                    }
                }
            }

            // Data & Privacy Policy
            item {
                Card(
                    shape = MaterialTheme.shapes.large,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
                    border = BorderStroke(1.dp, accents.subtleBorder),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.padding(16.dp),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { privacyExpanded = !privacyExpanded }
                                .testTag("settings_privacy_toggle"),
                        ) {
                            Icon(Icons.Rounded.Policy, null, tint = MaterialTheme.colorScheme.secondary)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = if (isHi) "प्राइवेसी पॉलिसी (Phase 1)" else "Privacy Policy (Phase 1)",
                                style = MaterialTheme.typography.titleMedium,
                                modifier = Modifier.weight(1f),
                            )
                            Icon(
                                imageVector = if (privacyExpanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                                contentDescription = null,
                            )
                        }
                        AnimatedVisibility(visible = privacyExpanded) {
                            Text(
                                text = if (isHi) {
                                    "• कोई डेटा बाहरी सर्वर पर नहीं भेजा जाता (Phase 1 लोकल है)।\n" +
                                        "• कोई गुप्त ऑडियो रिकॉर्डिंग, स्क्रीन मॉनिटरिंग या लॉक बायपास नहीं होता।\n" +
                                        "• भाषा और आवाज़ सेटिंग्स केवल आपके फोन (DataStore) में सेव होती हैं।\n" +
                                        "• कॉल/SMS/Settings से पहले हमेशा आपसे स्पष्ट पुष्टि ली जाती है।"
                                } else {
                                    "• No chat data is sent to cloud servers in Phase 1 (runs locally).\n" +
                                        "• No covert audio recording, hidden monitoring, or lock bypassing.\n" +
                                        "• Preferences are stored locally on device using Android DataStore.\n" +
                                        "• Calls, SMS drafts, Settings, and Clear Chat always require confirmation."
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }

                        OutlinedButton(
                            onClick = { onClearChatRequest(ConfirmationActionType.CLEAR_CHAT) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("settings_clear_chat_button"),
                        ) {
                            Icon(Icons.Rounded.DeleteSweep, null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(if (isHi) "सेशन चैट साफ़ करें" else "Clear Session Chat")
                        }
                    }
                }
            }

            // Honest Feature Matrix
            item {
                Text(
                    text = if (isHi) "फीचर मैट्रिक्स (ईमानदार स्थिति)" else "Feature Matrix",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.padding(horizontal = 4.dp),
                )
            }

            items(featureMatrix, key = { it.titleEn }) { row ->
                Surface(
                    shape = MaterialTheme.shapes.medium,
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    border = BorderStroke(1.dp, accents.subtleBorder),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.padding(14.dp),
                    ) {
                        Column(
                            verticalArrangement = Arrangement.spacedBy(2.dp),
                            modifier = Modifier.weight(1f),
                        ) {
                            Text(
                                text = if (isHi) row.titleHi else row.titleEn,
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            Text(
                                text = if (isHi) row.detailHi else row.detailEn,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        FeatureStatusChip(status = row.status, language = lang)
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(12.dp)) }
        }
    }
}
