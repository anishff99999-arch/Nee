package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.AutoMode
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.example.model.AppLanguage
import com.example.model.PlannedAgent
import com.example.ui.components.PhaseTag
import com.example.ui.theme.LocalVavasiyaAccents

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AgentsScreen(
    language: AppLanguage,
    modifier: Modifier = Modifier,
) {
    val isHi = language == AppLanguage.HINDI
    val accents = LocalVavasiyaAccents.current

    val plannedAgents = listOf(
        PlannedAgent(
            id = "coding",
            name = "CodingAgent",
            roleEn = "Kotlin, Android debugging, code explanation, and architecture guidance.",
            roleHi = "Kotlin, Android डिबगिंग, कोड समझाना और आर्किटेक्चर मदद।",
            capabilities = listOf("Explain code", "Generate snippets", "Debug logs"),
            permissions = listOf("Internet (Phase 2 AI)"),
            phase = "Phase 3",
        ),
        PlannedAgent(
            id = "research",
            name = "ResearchAgent",
            roleEn = "Structured topic summaries and source-backed online research.",
            roleHi = "सटीक विषय सारांश और स्रोत-आधारित ऑनलाइन रिसर्च।",
            capabilities = listOf("Topic briefs", "Comparisons", "Citations"),
            permissions = listOf("Internet (Phase 2 AI)"),
            phase = "Phase 3",
        ),
        PlannedAgent(
            id = "creative",
            name = "CreativeAgent",
            roleEn = "Drafts scripts, Hindi/English captions, ideas, and emails.",
            roleHi = "स्क्रिप्ट, हिंदी/इंग्लिश कैप्शन, आइडिया और ईमेल ड्राफ्ट।",
            capabilities = listOf("Writing drafts", "Brainstorming", "Translation"),
            permissions = listOf("Internet (Phase 2 AI)"),
            phase = "Phase 3",
        ),
        PlannedAgent(
            id = "study",
            name = "StudyAgent",
            roleEn = "Simple explanations, quizzes, revision plans, and exam notes.",
            roleHi = "सरल समझाना, क्विज़, रिवीजन प्लान और परीक्षा नोट्स।",
            capabilities = listOf("Step-by-step lessons", "Practice quizzes", "Flashcards"),
            permissions = listOf("Local storage / Phase 2 AI"),
            phase = "Phase 3",
        ),
        PlannedAgent(
            id = "manager",
            name = "PersonalManagerAgent",
            roleEn = "Organizes local notes, reminders, and daily task checklists.",
            roleHi = "लोकल नोट्स, रिमाइंडर और दैनिक कार्य सूची प्रबंधन।",
            capabilities = listOf("Notes", "Reminders", "Daily plan"),
            permissions = listOf("Local storage only"),
            phase = "Phase 3",
        ),
        PlannedAgent(
            id = "device",
            name = "DeviceActionsAgent",
            roleEn = "Permission-based safe intents only—always asks confirmation first.",
            roleHi = "केवल अनुमति-आधारित सुरक्षित इंटेंट्स—हमेशा पहले पुष्टि पूछता है।",
            capabilities = listOf("ACTION_DIAL", "ACTION_SENDTO", "App shortcuts"),
            permissions = listOf("Confirmation Sheet", "Optional Contacts"),
            phase = "Phase 3–4",
        ),
    )

    val iconsMap = mapOf(
        "coding" to Icons.Rounded.Code,
        "research" to Icons.Rounded.Public,
        "creative" to Icons.Rounded.Palette,
        "study" to Icons.Rounded.MenuBook,
        "manager" to Icons.Rounded.Schedule,
        "device" to Icons.Rounded.PhoneAndroid,
    )

    Box(contentAlignment = Alignment.TopCenter, modifier = modifier.fillMaxSize()) {
        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 760.dp),
        ) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    PhaseTag(label = if (isHi) "आगे के Phase में आ रहा है (Phase 3)" else "Coming in a later phase • Phase 3")
                    Text(
                        text = if (isHi) "Agent Coordinator आर्किटेक्चर" else "Agent Coordinator",
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                    Text(
                        text = if (isHi) {
                            "ये एजेंट्स अभी सक्रिय नहीं हैं। Phase 3 में हर एजेंट अपनी अनुमति और क्षमताओं की घोषणा करेगा और कभी भी अनियंत्रित शेल कमांड नहीं चलाएगा।"
                        } else {
                            "These agents are not active yet. In Phase 3, each agent will declare its capabilities and required permissions, always requiring confirmation before consequential actions."
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            items(plannedAgents, key = { it.id }) { agent ->
                Card(
                    shape = MaterialTheme.shapes.large,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
                    border = BorderStroke(1.dp, accents.subtleBorder),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.padding(16.dp),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.tertiaryContainer,
                                modifier = Modifier.size(44.dp),
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = iconsMap[agent.id] ?: Icons.Rounded.Security,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.tertiary,
                                    )
                                }
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = agent.name,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                                Text(
                                    text = if (isHi) "आगे के Phase में (${agent.phase})" else "Coming in a later phase (${agent.phase})",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.tertiary,
                                )
                            }
                        }
                        Text(
                            text = if (isHi) agent.roleHi else agent.roleEn,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            agent.capabilities.forEach { cap ->
                                Surface(
                                    shape = MaterialTheme.shapes.small,
                                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                                ) {
                                    Text(
                                        text = cap,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                    )
                                }
                            }
                        }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Security,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(14.dp),
                            )
                            Text(
                                text = (if (isHi) "अनुमतियाँ: " else "Permissions: ") + agent.permissions.joinToString(", "),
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

@Composable
fun StudioScreen(
    language: AppLanguage,
    modifier: Modifier = Modifier,
) {
    val isHi = language == AppLanguage.HINDI
    PlannedPlaceholderScreen(
        badge = if (isHi) "आगे के Phase में आ रहा है" else "Coming in a later phase",
        title = if (isHi) "Vavasiya Studio" else "Vavasiya Studio",
        description = if (isHi) {
            "Studio अभी Phase 1 में उपलब्ध नहीं है। आगे के Phases में यहाँ रचनात्मक ड्राफ्ट, सेव किए गए टेम्प्लेट और सुरक्षित मीडिया वर्कफ़्लो जोड़े जाएंगे।"
        } else {
            "Studio is intentionally disabled in Phase 1 so there are no fake buttons. Future phases will add creative drafting tools, templates, and safe media workflows backed by Phase 2 AI."
        },
        icon = Icons.Rounded.AutoAwesome,
        items = listOf(
            (if (isHi) "स्क्रिप्ट व नोट ड्राफ्टर" else "Script & Note Drafter") to
                (if (isHi) "आगे के Phase में (Phase 2/3 के बाद)" else "Coming in a later phase after Phase 2 AI"),
            (if (isHi) "द्विभाषी ट्रांसलेशन कार्ड्स" else "Hindi ↔ English Draft Helper") to
                (if (isHi) "आगे के Phase में" else "Coming in a later phase"),
            (if (isHi) "इन-ऐप सेफ ब्राउज़िंग लिंक" else "In-App Safe Browsing Mode") to
                (if (isHi) "Phase 6 के लिए नियोजित (अन्य ब्राउज़र मॉनिटर नहीं होते)" else "Planned for Phase 6 (cannot monitor third-party browsers)"),
        ),
        modifier = modifier,
    )
}

@Composable
fun AutomationScreen(
    language: AppLanguage,
    modifier: Modifier = Modifier,
) {
    val isHi = language == AppLanguage.HINDI
    PlannedPlaceholderScreen(
        badge = if (isHi) "आगे के Phase में आ रहा है" else "Coming in a later phase",
        title = if (isHi) "Automation & Background Voice" else "Automation & Wake Word",
        description = if (isHi) {
            "Phase 1 में कोई बैकग्राउंड ऑटोमेशन या हमेशा चालू माइक नहीं है। Phase 4 और 5 में केवल Android नीतियों के भीतर सुरक्षित शॉर्टकट और ऑप्शनल फ़ोरग्राउंड सर्विस जोड़ी जाएगी।"
        } else {
            "Phase 1 does not run background automations or always-on microphones. Phase 4 & 5 will introduce permission-safe Android shortcuts and optional foreground-service wake controls."
        },
        icon = Icons.Rounded.AutoMode,
        items = listOf(
            (if (isHi) "वैकल्पिक \"Vavasiya\" वेक फ़्रेज़" else "Optional \"Vavasiya\" Wake Phrase") to
                (if (isHi) "Phase 5 • हमेशा स्थायी नोटिफिकेशन और Start/Pause/Stop कंट्रोल के साथ" else "Phase 5 • Requires persistent notification and Start/Pause/Stop controls"),
            (if (isHi) "Android ऐप व सेटिंग शॉर्टकट" else "App Launch & Settings Shortcuts") to
                (if (isHi) "Phase 4 • केवल आधिकारिक Android इंटेंट्स" else "Phase 4 • Official package and settings intents only"),
            (if (isHi) "कॉल / SMS ऑटो-सेंड" else "Silent Auto-Calling / Auto-SMS") to
                (if (isHi) "हमेशा अक्षम — सुरक्षा और Play नीति के खिलाफ" else "Never enabled — blocked for user safety and Play policy"),
        ),
        modifier = modifier,
    )
}

@Composable
private fun PlannedPlaceholderScreen(
    badge: String,
    title: String,
    description: String,
    icon: ImageVector,
    items: List<Pair<String, String>>,
    modifier: Modifier = Modifier,
) {
    val accents = LocalVavasiyaAccents.current
    Box(contentAlignment = Alignment.TopCenter, modifier = modifier.fillMaxSize()) {
        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp),
        ) {
            item {
                Surface(
                    shape = MaterialTheme.shapes.extraLarge,
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    border = BorderStroke(1.dp, accents.subtleBorder),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.padding(24.dp),
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.tertiaryContainer,
                            modifier = Modifier.size(64.dp),
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = icon,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.tertiary,
                                    modifier = Modifier.size(32.dp),
                                )
                            }
                        }
                        PhaseTag(label = badge)
                        Text(
                            text = title,
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            text = description,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }

            items(items) { (heading, detail) ->
                Surface(
                    shape = MaterialTheme.shapes.medium,
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    border = BorderStroke(1.dp, accents.subtleBorder),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                        modifier = Modifier.padding(16.dp),
                    ) {
                        Text(
                            text = heading,
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            text = detail,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
            item { Spacer(modifier = Modifier.height(8.dp)) }
        }
    }
}
