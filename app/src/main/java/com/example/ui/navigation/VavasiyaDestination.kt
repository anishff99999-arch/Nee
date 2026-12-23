package com.example.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.AutoMode
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.GraphicEq
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Hub
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.AutoMode
import androidx.compose.material.icons.rounded.ChatBubble
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Hub
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.ui.graphics.vector.ImageVector
import com.example.model.AppLanguage

enum class VavasiyaDestination(
    val route: String,
    val titleEn: String,
    val titleHi: String,
    val shortEn: String,
    val shortHi: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val isPhase1Ready: Boolean,
    val showInBottomBar: Boolean,
) {
    HOME(
        route = "home",
        titleEn = "Home",
        titleHi = "होम",
        shortEn = "Home",
        shortHi = "होम",
        selectedIcon = Icons.Rounded.Home,
        unselectedIcon = Icons.Outlined.Home,
        isPhase1Ready = true,
        showInBottomBar = true,
    ),
    AI_CHAT(
        route = "ai_chat",
        titleEn = "AI Chat",
        titleHi = "AI चैट",
        shortEn = "Chat",
        shortHi = "चैट",
        selectedIcon = Icons.Rounded.ChatBubble,
        unselectedIcon = Icons.Outlined.ChatBubbleOutline,
        isPhase1Ready = true,
        showInBottomBar = true,
    ),
    VOICE(
        route = "voice",
        titleEn = "Voice",
        titleHi = "वॉइस",
        shortEn = "Voice",
        shortHi = "वॉइस",
        selectedIcon = Icons.Rounded.GraphicEq,
        unselectedIcon = Icons.Outlined.GraphicEq,
        isPhase1Ready = true,
        showInBottomBar = true,
    ),
    AGENTS(
        route = "agents",
        titleEn = "Agents",
        titleHi = "एजेंट्स",
        shortEn = "Agents",
        shortHi = "एजेंट्स",
        selectedIcon = Icons.Rounded.Hub,
        unselectedIcon = Icons.Outlined.Hub,
        isPhase1Ready = false,
        showInBottomBar = false,
    ),
    STUDIO(
        route = "studio",
        titleEn = "Studio",
        titleHi = "स्टूडियो",
        shortEn = "Studio",
        shortHi = "स्टूडियो",
        selectedIcon = Icons.Rounded.AutoAwesome,
        unselectedIcon = Icons.Outlined.AutoAwesome,
        isPhase1Ready = false,
        showInBottomBar = false,
    ),
    AUTOMATION(
        route = "automation",
        titleEn = "Automation",
        titleHi = "ऑटोमेशन",
        shortEn = "Auto",
        shortHi = "ऑटो",
        selectedIcon = Icons.Rounded.AutoMode,
        unselectedIcon = Icons.Outlined.AutoMode,
        isPhase1Ready = false,
        showInBottomBar = false,
    ),
    SETTINGS(
        route = "settings",
        titleEn = "Settings & Privacy",
        titleHi = "सेटिंग्स और प्राइवेसी",
        shortEn = "Settings",
        shortHi = "सेटिंग्स",
        selectedIcon = Icons.Rounded.Settings,
        unselectedIcon = Icons.Outlined.Settings,
        isPhase1Ready = true,
        showInBottomBar = true,
    );

    fun title(language: AppLanguage): String =
        if (language == AppLanguage.HINDI) titleHi else titleEn

    fun shortLabel(language: AppLanguage): String =
        if (language == AppLanguage.HINDI) shortHi else shortEn

    companion object {
        val bottomBarItems: List<VavasiyaDestination> = entries.filter { it.showInBottomBar }
        fun fromRoute(route: String?): VavasiyaDestination =
            entries.firstOrNull { it.route == route } ?: HOME
    }
}
