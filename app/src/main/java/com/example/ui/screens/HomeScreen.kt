package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.HelpOutline
import androidx.compose.material.icons.rounded.Hub
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Sms
import androidx.compose.material.icons.rounded.StickyNote2
import androidx.compose.material.icons.rounded.StopCircle
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.AutoMode
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.model.AppLanguage
import com.example.model.ConfirmationActionType
import com.example.model.OrbState
import com.example.ui.components.NetworkStatusBadge
import com.example.ui.components.OrbStatusPill
import com.example.ui.components.PhaseTag
import com.example.ui.components.VavasiyaOrb
import com.example.ui.navigation.VavasiyaDestination
import com.example.ui.theme.LocalVavasiyaAccents
import com.example.viewmodel.VavasiyaUiState

private data class QuickActionItem(
    val id: String,
    val labelEn: String,
    val labelHi: String,
    val command: String,
    val icon: ImageVector,
    val actionType: ConfirmationActionType?,
)

@Composable
fun HomeScreen(
    uiState: VavasiyaUiState,
    onOrbClick: () -> Unit,
    onStopVoice: () -> Unit,
    onQuickAction: (ConfirmationActionType) -> Unit,
    onAddNote: (String) -> Unit,
    onDeleteNote: (String) -> Unit,
    onNavigate: (VavasiyaDestination) -> Unit,
    modifier: Modifier = Modifier,
) {
    val lang = uiState.settings.language
    val isHi = lang == AppLanguage.HINDI
    val accents = LocalVavasiyaAccents.current
    var noteDraft by remember { mutableStateOf("") }
    var faqExpanded by remember { mutableStateOf(false) }

    val quickActions = remember {
        listOf(
            QuickActionItem(
                id = "youtube",
                labelEn = "YouTube kholo",
                labelHi = "YouTube खोलो",
                command = "YouTube kholo",
                icon = Icons.Rounded.PlayCircle,
                actionType = ConfirmationActionType.OPEN_YOUTUBE,
            ),
            QuickActionItem(
                id = "dialer",
                labelEn = "Call kholo",
                labelHi = "कॉल खोलो",
                command = "Call kholo",
                icon = Icons.Rounded.Call,
                actionType = ConfirmationActionType.OPEN_DIALER,
            ),
            QuickActionItem(
                id = "sms",
                labelEn = "Message likho",
                labelHi = "मैसेज लिखो",
                command = "Message likho",
                icon = Icons.Rounded.Sms,
                actionType = ConfirmationActionType.OPEN_SMS_COMPOSER,
            ),
            QuickActionItem(
                id = "settings",
                labelEn = "Settings kholo",
                labelHi = "सेटिंग्स खोलो",
                command = "Settings kholo",
                icon = Icons.Rounded.Settings,
                actionType = ConfirmationActionType.OPEN_SETTINGS,
            ),
        )
    }

    Box(
        contentAlignment = Alignment.TopCenter,
        modifier = modifier.fillMaxSize(),
    ) {
        LazyColumn(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 760.dp),
        ) {
            // Hero Glowing Orb Card
            item {
                Surface(
                    shape = MaterialTheme.shapes.extraLarge,
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    border = BorderStroke(1.dp, accents.subtleBorder),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(
                                        accents.orbBlue.copy(alpha = 0.14f),
                                        Color.Transparent,
                                        accents.orbViolet.copy(alpha = 0.10f),
                                    ),
                                ),
                            )
                            .padding(horizontal = 20.dp, vertical = 22.dp),
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                PhaseTag(
                                    label = if (isHi) "Phase 1 • चालू" else "Phase 1 • Active",
                                    highlighted = true,
                                )
                                NetworkStatusBadge(
                                    status = uiState.networkStatus,
                                    language = lang,
                                )
                            }

                            Spacer(modifier = Modifier.height(10.dp))

                            VavasiyaOrb(
                                orbState = uiState.orbState,
                                audioLevel = uiState.audioLevel,
                                size = 188.dp,
                                onClick = onOrbClick,
                            )

                            OrbStatusPill(
                                orbState = uiState.orbState,
                                language = lang,
                            )

                            Spacer(modifier = Modifier.height(12.dp))

                            Text(
                                text = "Vavasiya AI",
                                style = MaterialTheme.typography.displaySmall,
                                color = MaterialTheme.colorScheme.onSurface,
                                textAlign = TextAlign.Center,
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = if (isHi) {
                                    "आपका पर्सनल AI. आपकी डिजिटल दुनिया."
                                } else {
                                    "Your Personal AI. Your Digital World."
                                },
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center,
                            )

                            if (uiState.partialTranscript.isNotBlank()) {
                                Spacer(modifier = Modifier.height(10.dp))
                                Text(
                                    text = "\"${uiState.partialTranscript}\"",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.primary,
                                    textAlign = TextAlign.Center,
                                )
                            } else if (uiState.statusMessage.isNotBlank()) {
                                Spacer(modifier = Modifier.height(10.dp))
                                Text(
                                    text = uiState.statusMessage,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = if (uiState.orbState == OrbState.ERROR) {
                                        MaterialTheme.colorScheme.error
                                    } else {
                                        MaterialTheme.colorScheme.onSurfaceVariant
                                    },
                                    textAlign = TextAlign.Center,
                                )
                            }

                            Spacer(modifier = Modifier.height(16.dp))

                            Row(
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Button(
                                    onClick = onOrbClick,
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = MaterialTheme.colorScheme.primary,
                                        contentColor = MaterialTheme.colorScheme.onPrimary,
                                    ),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .testTag("home_talk_button"),
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Mic,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp),
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = when {
                                            uiState.isListening -> if (isHi) "रोकें" else "Stop"
                                            else -> if (isHi) "बोलें" else "Talk"
                                        },
                                    )
                                }

                                if (uiState.isListening || uiState.isSpeaking) {
                                    OutlinedButton(
                                        onClick = onStopVoice,
                                        modifier = Modifier
                                            .height(48.dp)
                                            .testTag("home_stop_button"),
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.StopCircle,
                                            contentDescription = null,
                                            modifier = Modifier.size(18.dp),
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(if (isHi) "बंद" else "Stop")
                                    }
                                } else {
                                    OutlinedButton(
                                        onClick = { onNavigate(VavasiyaDestination.AI_CHAT) },
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(48.dp)
                                            .testTag("home_chat_button"),
                                    ) {
                                        Text(if (isHi) "AI चैट खोलें" else "Open Chat")
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                            contentDescription = null,
                                            modifier = Modifier.size(18.dp),
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Safe Offline Command Shortcuts
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = if (isHi) "सुरक्षित ऑफ़लाइन कमांड" else "Safe Offline Commands",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onBackground,
                        modifier = Modifier.padding(horizontal = 4.dp),
                    )
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        items(quickActions, key = { it.id }) { item ->
                            Surface(
                                shape = MaterialTheme.shapes.medium,
                                color = MaterialTheme.colorScheme.surfaceContainer,
                                border = BorderStroke(1.dp, accents.subtleBorder),
                                modifier = Modifier
                                    .testTag("quick_action_${item.id}")
                                    .clickable {
                                        item.actionType?.let(onQuickAction)
                                    },
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 14.dp),
                                ) {
                                    Surface(
                                        shape = CircleShape,
                                        color = MaterialTheme.colorScheme.primaryContainer,
                                        modifier = Modifier.size(36.dp),
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(
                                                imageVector = item.icon,
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.primary,
                                                modifier = Modifier.size(20.dp),
                                            )
                                        }
                                    }
                                    Column {
                                        Text(
                                            text = if (isHi) item.labelHi else item.labelEn,
                                            style = MaterialTheme.typography.titleSmall,
                                            color = MaterialTheme.colorScheme.onSurface,
                                        )
                                        Text(
                                            text = if (isHi) "पुष्टि जरूरी" else "Confirms first",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Local Quick Notes (Offline-friendly utility)
            item {
                Card(
                    shape = MaterialTheme.shapes.large,
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainer,
                    ),
                    border = BorderStroke(1.dp, accents.subtleBorder),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.padding(16.dp),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.StickyNote2,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(20.dp),
                            )
                            Text(
                                text = if (isHi) "ऑफ़लाइन लोकल नोट्स" else "Offline Quick Notes",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            OutlinedTextField(
                                value = noteDraft,
                                onValueChange = { noteDraft = it },
                                placeholder = {
                                    Text(
                                        if (isHi) "एक लोकल नोट लिखें..." else "Save a quick note...",
                                        style = MaterialTheme.typography.bodyMedium,
                                    )
                                },
                                singleLine = true,
                                shape = MaterialTheme.shapes.medium,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("home_note_input"),
                            )
                            Button(
                                onClick = {
                                    if (noteDraft.isNotBlank()) {
                                        onAddNote(noteDraft)
                                        noteDraft = ""
                                    }
                                },
                                modifier = Modifier
                                    .height(52.dp)
                                    .testTag("home_note_add_button"),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Add,
                                    contentDescription = if (isHi) "नोट जोड़ें" else "Add note",
                                )
                            }
                        }

                        uiState.localNotes.take(4).forEach { note ->
                            Surface(
                                shape = MaterialTheme.shapes.small,
                                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(start = 12.dp, top = 4.dp, bottom = 4.dp, end = 4.dp),
                                ) {
                                    Text(
                                        text = note.text,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier.weight(1f),
                                    )
                                    IconButton(
                                        onClick = { onDeleteNote(note.id) },
                                        modifier = Modifier.testTag("delete_note_${note.id}"),
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.DeleteOutline,
                                            contentDescription = if (isHi) "नोट हटाएं" else "Delete note",
                                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.size(18.dp),
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Explore Modules (Transparent roadmap — no fake buttons)
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = if (isHi) "मॉड्यूल्स (आने वाले Phases)" else "Modules & Roadmap",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onBackground,
                        modifier = Modifier.padding(horizontal = 4.dp),
                    )
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        RoadmapTile(
                            title = if (isHi) "एजेंट्स" else "Agents",
                            subtitle = if (isHi) "Phase 3" else "Phase 3",
                            icon = Icons.Rounded.Hub,
                            onClick = { onNavigate(VavasiyaDestination.AGENTS) },
                            modifier = Modifier.weight(1f),
                        )
                        RoadmapTile(
                            title = if (isHi) "स्टूडियो" else "Studio",
                            subtitle = if (isHi) "आगे का Phase" else "Later phase",
                            icon = Icons.Rounded.AutoAwesome,
                            onClick = { onNavigate(VavasiyaDestination.STUDIO) },
                            modifier = Modifier.weight(1f),
                        )
                        RoadmapTile(
                            title = if (isHi) "ऑटोमेशन" else "Auto",
                            subtitle = if (isHi) "आगे का Phase" else "Later phase",
                            icon = Icons.Rounded.AutoMode,
                            onClick = { onNavigate(VavasiyaDestination.AUTOMATION) },
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }

            // Cached Help / FAQ
            item {
                Card(
                    shape = MaterialTheme.shapes.large,
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainer,
                    ),
                    border = BorderStroke(1.dp, accents.subtleBorder),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { faqExpanded = !faqExpanded }
                        .testTag("home_faq_card"),
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.HelpOutline,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.secondary,
                                modifier = Modifier.size(20.dp),
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = if (isHi) "मदद / FAQ (ऑफ़लाइन)" else "Help & FAQ (Cached Offline)",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.weight(1f),
                            )
                            Icon(
                                imageVector = if (faqExpanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        AnimatedVisibility(visible = faqExpanded) {
                            Column(
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.padding(top = 12.dp),
                            ) {
                                Text(
                                    text = if (isHi) {
                                        "• Phase 1 में क्या काम करता है? एनिमेटेड ऑर्ब, हिंदी/अंग्रेज़ी चैट, TextToSpeech, वॉइस इनपुट, और 5 सुरक्षित ऑफ़लाइन कमांड।\n" +
                                            "• क्या इंटरनेट बिना AI चैट चलेगा? लाइव रिसर्च और क्लाउड Gemini AI Phase 2 में जुड़ेंगे और उनके लिए इंटरनेट जरूरी होगा।\n" +
                                            "• क्या Vavasiya अपने आप कॉल या SMS करता है? कभी नहीं। हमेशा आपकी पुष्टि के बाद केवल डायलर या SMS ऐप खुलता है।"
                                    } else {
                                        "• What works in Phase 1? Animated glowing orb, Hindi/English chat, Android TextToSpeech, voice input, and 5 safe offline commands.\n" +
                                            "• Does cloud AI work offline? No. Live research and cloud Gemini AI arrive in Phase 2 and require internet.\n" +
                                            "• Does Vavasiya call or SMS silently? Never. It always shows a confirmation sheet and only opens the dialer or composer."
                                    },
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(8.dp)) }
        }
    }
}

@Composable
private fun RoadmapTile(
    title: String,
    subtitle: String,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val accents = LocalVavasiyaAccents.current
    Surface(
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surfaceContainer,
        border = BorderStroke(1.dp, accents.subtleBorder),
        modifier = modifier.clickable(onClick = onClick),
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 14.dp),
        ) {
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.tertiaryContainer,
                modifier = Modifier.size(38.dp),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.tertiary,
                        modifier = Modifier.size(20.dp),
                    )
                }
            }
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
            )
        }
    }
}
