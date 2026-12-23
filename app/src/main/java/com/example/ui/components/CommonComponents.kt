package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.core.ConfirmationRules
import com.example.model.AppLanguage
import com.example.model.FeatureStatus
import com.example.model.NetworkStatus
import com.example.model.OrbState
import com.example.model.PendingConfirmation
import com.example.ui.theme.LocalVavasiyaAccents

@Composable
fun NetworkStatusBadge(
    status: NetworkStatus,
    language: AppLanguage,
    modifier: Modifier = Modifier,
) {
    val accents = LocalVavasiyaAccents.current
    val accentColor = if (status.isConnected) accents.onlineGreen else accents.offlineAmber
    val text = if (status.isConnected) {
        if (language == AppLanguage.HINDI) "${status.transportLabel} • लोकल" else status.transportLabel
    } else {
        if (language == AppLanguage.HINDI) "ऑफ़लाइन मोड" else "Offline Mode"
    }
    val cd = stringResource(R.string.cd_network_status)

    Surface(
        shape = CircleShape,
        color = accentColor.copy(alpha = 0.14f),
        border = BorderStroke(1.dp, accentColor.copy(alpha = 0.42f)),
        modifier = modifier.semantics { contentDescription = "$cd: $text" },
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
        ) {
            Icon(
                imageVector = if (status.isConnected) Icons.Rounded.Wifi else Icons.Rounded.CloudOff,
                contentDescription = null,
                tint = accentColor,
                modifier = Modifier.size(14.dp),
            )
            Text(
                text = text,
                style = MaterialTheme.typography.labelSmall,
                color = accentColor,
                maxLines = 1,
            )
        }
    }
}

@Composable
fun OrbStatusPill(
    orbState: OrbState,
    language: AppLanguage,
    modifier: Modifier = Modifier,
) {
    val accents = LocalVavasiyaAccents.current
    val (label, color) = when (orbState) {
        OrbState.IDLE -> (if (language == AppLanguage.HINDI) "तैयार • Idle" else "Ready • Idle") to accents.orbCyan
        OrbState.LISTENING -> (if (language == AppLanguage.HINDI) "सुन रहा हूँ..." else "Listening...") to Color(0xFF28F5E3)
        OrbState.THINKING -> (if (language == AppLanguage.HINDI) "सोच रहा हूँ..." else "Thinking...") to accents.orbViolet
        OrbState.SPEAKING -> (if (language == AppLanguage.HINDI) "बोल रहा हूँ..." else "Speaking...") to accents.orbBlue
        OrbState.ERROR -> (if (language == AppLanguage.HINDI) "त्रुटि • पुनः प्रयास करें" else "Issue • Tap to retry") to MaterialTheme.colorScheme.error
    }

    Surface(
        shape = CircleShape,
        color = color.copy(alpha = 0.14f),
        border = BorderStroke(1.dp, color.copy(alpha = 0.45f)),
        modifier = modifier,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .clip(CircleShape)
                    .background(color),
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = color,
                fontWeight = FontWeight.SemiBold,
            )
        }
    }
}

@Composable
fun PhaseTag(
    label: String,
    highlighted: Boolean = false,
    modifier: Modifier = Modifier,
) {
    val color = if (highlighted) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.tertiary
    Surface(
        shape = CircleShape,
        color = color.copy(alpha = 0.15f),
        border = BorderStroke(1.dp, color.copy(alpha = 0.4f)),
        modifier = modifier,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
        ) {
            Icon(
                imageVector = if (highlighted) Icons.Rounded.CheckCircle else Icons.Rounded.Schedule,
                contentDescription = null,
                tint = color,
                modifier = Modifier.size(13.dp),
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = color,
            )
        }
    }
}

@Composable
fun FeatureStatusChip(
    status: FeatureStatus,
    language: AppLanguage,
) {
    val accents = LocalVavasiyaAccents.current
    val (label, color) = when (status) {
        FeatureStatus.WORKING -> (if (language == AppLanguage.HINDI) "चालू है" else "Working") to accents.onlineGreen
        FeatureStatus.REQUIRES_SETUP -> (if (language == AppLanguage.HINDI) "सेटअप जरूरी" else "Requires Setup") to accents.offlineAmber
        FeatureStatus.COMING_LATER -> (if (language == AppLanguage.HINDI) "आगे के Phase में" else "Later Phase") to MaterialTheme.colorScheme.tertiary
        FeatureStatus.NOT_SUPPORTED -> (if (language == AppLanguage.HINDI) "Android द्वारा सीमित" else "Not Supported") to MaterialTheme.colorScheme.error
    }

    Surface(
        shape = RoundedCornerShape(8.dp),
        color = color.copy(alpha = 0.14f),
        border = BorderStroke(1.dp, color.copy(alpha = 0.36f)),
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = color,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ConfirmationBottomSheet(
    confirmation: PendingConfirmation,
    language: AppLanguage,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surfaceContainer,
        dragHandle = {
            Box(
                modifier = Modifier
                    .padding(top = 12.dp, bottom = 8.dp)
                    .size(width = 40.dp, height = 4.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.outline),
            )
        },
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
                .padding(bottom = 28.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.primaryContainer,
                    modifier = Modifier.size(44.dp),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.Security,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(22.dp),
                        )
                    }
                }
                Column {
                    Text(
                        text = if (language == AppLanguage.HINDI) "सुरक्षा पुष्टि" else "Safety Confirmation",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary,
                    )
                    Text(
                        text = ConfirmationRules.titleFor(confirmation, language),
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = ConfirmationRules.descriptionFor(confirmation, language),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            if (confirmation.payload.isNotBlank()) {
                Spacer(modifier = Modifier.height(12.dp))
                Surface(
                    shape = MaterialTheme.shapes.small,
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(12.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Lock,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.size(16.dp),
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = confirmation.payload,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(22.dp))

            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                OutlinedButton(
                    onClick = onDismiss,
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp)
                        .testTag("confirm_cancel_button"),
                ) {
                    Text(if (language == AppLanguage.HINDI) "रद्द करें" else "Cancel")
                }
                Button(
                    onClick = onConfirm,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary,
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp)
                        .testTag("confirm_proceed_button"),
                ) {
                    Text(ConfirmationRules.confirmLabelFor(confirmation, language))
                }
            }
        }
    }
}

@Composable
fun PermissionRationaleDialog(
    language: AppLanguage,
    onContinue: () -> Unit,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surfaceContainer,
        icon = {
            Icon(
                imageVector = Icons.Rounded.Mic,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(30.dp),
            )
        },
        title = {
            Text(
                text = if (language == AppLanguage.HINDI) {
                    "माइक्रोफ़ोन अनुमति क्यों चाहिए?"
                } else {
                    "Microphone Permission"
                },
            )
        },
        text = {
            Text(
                text = if (language == AppLanguage.HINDI) {
                    "Vavasiya AI केवल तभी आपकी आवाज़ सुनता है जब आप ऑर्ब या माइक बटन दबाते हैं। कोई गुप्त रिकॉर्डिंग या बैकग्राउंड मॉनिटरिंग नहीं होती।"
                } else {
                    "Vavasiya AI only listens when you tap the orb or microphone button. It never records audio secretly or listens in the background in Phase 1."
                },
            )
        },
        confirmButton = {
            Button(
                onClick = onContinue,
                modifier = Modifier.testTag("mic_rationale_allow_button"),
            ) {
                Text(if (language == AppLanguage.HINDI) "आगे बढ़ें" else "Continue")
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.testTag("mic_rationale_cancel_button"),
            ) {
                Text(if (language == AppLanguage.HINDI) "अभी नहीं" else "Not Now")
            }
        },
    )
}
