package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.AppLanguage
import com.example.model.ChatMessage
import com.example.model.ChatSender
import com.example.model.ConfirmationActionType
import com.example.model.MessageTag
import com.example.ui.components.NetworkStatusBadge
import com.example.ui.components.OrbStatusPill
import com.example.ui.theme.LocalVavasiyaAccents
import com.example.viewmodel.VavasiyaUiState
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun ChatScreen(
    uiState: VavasiyaUiState,
    onSendMessage: (String) -> Unit,
    onMicClick: () -> Unit,
    onStopVoice: () -> Unit,
    onSpeakMessage: (String) -> Unit,
    onClearChatRequest: (ConfirmationActionType) -> Unit,
    modifier: Modifier = Modifier,
) {
    val lang = uiState.settings.language
    val isHi = lang == AppLanguage.HINDI
    val accents = LocalVavasiyaAccents.current
    val clipboardManager = LocalClipboardManager.current
    var inputText by remember { mutableStateOf("") }
    val listState = rememberLazyListState()

    val quickChips = remember {
        listOf(
            "YouTube kholo",
            "Call kholo",
            "Message likho",
            "Settings kholo",
            "Band ho jao",
            "Time kya hua",
            "Help",
        )
    }

    LaunchedEffect(uiState.messages.size) {
        if (uiState.messages.isNotEmpty()) {
            listState.animateScrollToItem(uiState.messages.lastIndex)
        }
    }

    Box(
        contentAlignment = Alignment.TopCenter,
        modifier = modifier
            .fillMaxSize()
            .imePadding(),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 820.dp),
        ) {
            // Compact status & honest offline bar
            Surface(
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                border = BorderStroke(0.5.dp, accents.subtleBorder),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        NetworkStatusBadge(status = uiState.networkStatus, language = lang)
                        OrbStatusPill(orbState = uiState.orbState, language = lang)
                    }
                    IconButton(
                        onClick = { onClearChatRequest(ConfirmationActionType.CLEAR_CHAT) },
                        modifier = Modifier.testTag("chat_clear_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.DeleteSweep,
                            contentDescription = if (isHi) "चैट साफ़ करें" else "Clear chat",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }

            // Message List
            LazyColumn(
                state = listState,
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
            ) {
                // Honest Phase 1 banner
                item(key = "phase1_banner") {
                    Surface(
                        shape = MaterialTheme.shapes.medium,
                        color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.35f)),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(
                            text = if (isHi) {
                                "Phase 1 ऑफ़लाइन कमांड राउटर सक्रिय है। क्लाउड Gemini AI (Firebase AI Logic) Phase 2 में जोड़ा जाएगा।"
                            } else {
                                "Phase 1 offline command router is active. Cloud Gemini AI (via Firebase AI Logic) arrives in Phase 2."
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        )
                    }
                }

                items(uiState.messages, key = { it.id }) { msg ->
                    ChatMessageBubble(
                        message = msg,
                        language = lang,
                        onSpeak = { onSpeakMessage(msg.text) },
                        onCopy = { clipboardManager.setText(AnnotatedString(msg.text)) },
                    )
                }

                if (uiState.partialTranscript.isNotBlank()) {
                    item(key = "partial_transcript") {
                        Surface(
                            shape = MaterialTheme.shapes.medium,
                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Text(
                                text = "🎙 ${uiState.partialTranscript}...",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.padding(12.dp),
                            )
                        }
                    }
                }
            }

            // Quick suggestion chips
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                items(quickChips, key = { it }) { chip ->
                    AssistChip(
                        onClick = { onSendMessage(chip) },
                        label = {
                            Text(
                                text = chip,
                                style = MaterialTheme.typography.labelMedium,
                            )
                        },
                        colors = AssistChipDefaults.assistChipColors(
                            containerColor = MaterialTheme.colorScheme.surfaceContainer,
                            labelColor = MaterialTheme.colorScheme.onSurface,
                        ),
                        border = BorderStroke(1.dp, accents.subtleBorder),
                        modifier = Modifier.testTag("chip_${chip.lowercase().replace(" ", "_")}"),
                    )
                }
            }

            // Input Composer
            Surface(
                color = MaterialTheme.colorScheme.surfaceContainer,
                border = BorderStroke(0.5.dp, accents.subtleBorder),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                ) {
                    FilledIconButton(
                        onClick = if (uiState.isSpeaking) onStopVoice else onMicClick,
                        colors = IconButtonDefaults.filledIconButtonColors(
                            containerColor = if (uiState.isListening || uiState.isSpeaking) {
                                MaterialTheme.colorScheme.error
                            } else {
                                MaterialTheme.colorScheme.primaryContainer
                            },
                            contentColor = if (uiState.isListening || uiState.isSpeaking) {
                                MaterialTheme.colorScheme.onError
                            } else {
                                MaterialTheme.colorScheme.primary
                            },
                        ),
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("chat_mic_button"),
                    ) {
                        Icon(
                            imageVector = if (uiState.isListening || uiState.isSpeaking) {
                                Icons.Rounded.Stop
                            } else {
                                Icons.Rounded.Mic
                            },
                            contentDescription = if (uiState.isListening || uiState.isSpeaking) {
                                stringResource(R.string.cd_stop_speech)
                            } else {
                                stringResource(R.string.cd_voice_input)
                            },
                        )
                    }

                    OutlinedTextField(
                        value = inputText,
                        onValueChange = { inputText = it },
                        placeholder = {
                            Text(
                                text = if (isHi) "हिंदी या English में लिखें..." else "Type in Hindi or English...",
                                style = MaterialTheme.typography.bodyMedium,
                            )
                        },
                        maxLines = 3,
                        shape = RoundedCornerShape(24.dp),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("chat_message_input"),
                    )

                    FilledIconButton(
                        onClick = {
                            if (inputText.isNotBlank()) {
                                onSendMessage(inputText)
                                inputText = ""
                            }
                        },
                        enabled = inputText.isNotBlank(),
                        colors = IconButtonDefaults.filledIconButtonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary,
                        ),
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("chat_send_button"),
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.Send,
                            contentDescription = stringResource(R.string.cd_send_message),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ChatMessageBubble(
    message: ChatMessage,
    language: AppLanguage,
    onSpeak: () -> Unit,
    onCopy: () -> Unit,
) {
    val isHi = language == AppLanguage.HINDI
    val isUser = message.sender == ChatSender.USER
    val isSystem = message.sender == ChatSender.SYSTEM
    val accents = LocalVavasiyaAccents.current
    val timeText = remember(message.timestampMillis) {
        SimpleDateFormat("hh:mm a", Locale.getDefault()).format(Date(message.timestampMillis))
    }

    val bubbleShape = when {
        isUser -> RoundedCornerShape(20.dp, 20.dp, 6.dp, 20.dp)
        else -> RoundedCornerShape(20.dp, 20.dp, 20.dp, 6.dp)
    }

    val bgColor = when {
        isUser -> MaterialTheme.colorScheme.primaryContainer
        isSystem -> MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.65f)
        else -> MaterialTheme.colorScheme.surfaceContainer
    }

    val borderColor = when {
        isUser -> MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)
        isSystem -> MaterialTheme.colorScheme.tertiary.copy(alpha = 0.35f)
        else -> accents.subtleBorder
    }

    Column(
        horizontalAlignment = if (isUser) Alignment.End else Alignment.Start,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Surface(
            shape = bubbleShape,
            color = bgColor,
            border = BorderStroke(1.dp, borderColor),
            modifier = Modifier.widthIn(max = 520.dp),
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            ) {
                message.tag?.let { tag ->
                    val tagLabel = when (tag) {
                        MessageTag.OFFLINE_ROUTER -> if (isHi) "ऑफ़लाइन राउटर" else "Offline Router"
                        MessageTag.CONFIRMATION -> if (isHi) "पुष्टि जरूरी" else "Confirmation Required"
                        MessageTag.OFFLINE_FALLBACK -> if (isHi) "Phase 2 क्लाउड AI" else "Requires Phase 2 / Internet"
                        MessageTag.VOICE -> if (isHi) "वॉइस इनपुट" else "Voice"
                        MessageTag.HELP -> if (isHi) "मदद" else "Help"
                        MessageTag.STATUS -> if (isHi) "सिस्टम" else "System"
                    }
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.8f),
                        modifier = Modifier.padding(bottom = 6.dp),
                    ) {
                        Text(
                            text = tagLabel,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                        )
                    }
                }

                Text(
                    text = message.text,
                    style = MaterialTheme.typography.bodyLarge,
                    color = if (isUser) {
                        MaterialTheme.colorScheme.onPrimaryContainer
                    } else {
                        MaterialTheme.colorScheme.onSurface
                    },
                )

                Spacer(modifier = Modifier.height(6.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    Text(
                        text = timeText,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    if (!isUser) {
                        Spacer(modifier = Modifier.width(6.dp))
                        IconButton(
                            onClick = onSpeak,
                            modifier = Modifier.testTag("speak_msg_${message.id}"),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.VolumeUp,
                                contentDescription = stringResource(R.string.cd_speak_message),
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(18.dp),
                            )
                        }
                        IconButton(
                            onClick = onCopy,
                            modifier = Modifier.testTag("copy_msg_${message.id}"),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.ContentCopy,
                                contentDescription = stringResource(R.string.cd_copy_message),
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
