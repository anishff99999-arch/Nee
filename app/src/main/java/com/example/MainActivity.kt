package com.example

import android.Manifest
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.NavigationDrawerItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.model.AppLanguage
import com.example.model.OrbState
import com.example.ui.components.ConfirmationBottomSheet
import com.example.ui.components.PermissionRationaleDialog
import com.example.ui.components.VavasiyaOrb
import com.example.ui.navigation.VavasiyaDestination
import com.example.ui.screens.AgentsScreen
import com.example.ui.screens.AutomationScreen
import com.example.ui.screens.ChatScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.StudioScreen
import com.example.ui.screens.VoiceScreen
import com.example.ui.theme.LocalVavasiyaAccents
import com.example.ui.theme.VavasiyaTheme
import com.example.viewmodel.VavasiyaViewModel
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.Transparent.toArgb()),
            navigationBarStyle = SystemBarStyle.dark(Color.Transparent.toArgb()),
        )
        setContent {
            val viewModel: VavasiyaViewModel = viewModel()
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()

            val micLauncher = rememberLauncherForActivityResult(
                contract = ActivityResultContracts.RequestPermission(),
            ) { granted ->
                viewModel.onMicPermissionResult(granted)
            }

            // Refresh permission status when returning from Android Settings
            val lifecycleOwner = LocalLifecycleOwner.current
            DisposableEffect(lifecycleOwner) {
                val observer = LifecycleEventObserver { _, event ->
                    if (event == Lifecycle.Event.ON_RESUME) {
                        viewModel.refreshPermissions()
                    }
                }
                lifecycleOwner.lifecycle.addObserver(observer)
                onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
            }

            VavasiyaTheme(
                darkTheme = uiState.settings.darkMode,
                isHindi = uiState.settings.language == AppLanguage.HINDI,
            ) {
                VavasiyaAppShell(
                    viewModel = viewModel,
                    onLaunchMicPermission = { micLauncher.launch(Manifest.permission.RECORD_AUDIO) },
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun VavasiyaAppShell(
    viewModel: VavasiyaViewModel,
    onLaunchMicPermission: () -> Unit,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = VavasiyaDestination.fromRoute(backStackEntry?.destination?.route)
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    val lang = uiState.settings.language
    val isHi = lang == AppLanguage.HINDI
    val accents = LocalVavasiyaAccents.current

    fun navigateTo(destination: VavasiyaDestination) {
        navController.navigate(destination.route) {
            popUpTo(VavasiyaDestination.HOME.route) { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
        scope.launch { drawerState.close() }
    }

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet(
                drawerContainerColor = MaterialTheme.colorScheme.surfaceContainer,
                modifier = Modifier.width(300.dp),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxHeight()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 12.dp, vertical = 18.dp),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp),
                    ) {
                        VavasiyaOrb(
                            orbState = OrbState.IDLE,
                            size = 48.dp,
                        )
                        Column {
                            Text(
                                text = "Vavasiya AI",
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            Text(
                                text = "Phase 1 • Native Android",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary,
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    HorizontalDivider(color = accents.subtleBorder)
                    Spacer(modifier = Modifier.height(10.dp))

                    VavasiyaDestination.entries.forEach { dest ->
                        val selected = dest == currentDestination
                        NavigationDrawerItem(
                            selected = selected,
                            onClick = { navigateTo(dest) },
                            icon = {
                                Icon(
                                    imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                    contentDescription = null,
                                )
                            },
                            label = {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    modifier = Modifier.fillMaxWidth(),
                                ) {
                                    Text(dest.title(lang))
                                    if (!dest.isPhase1Ready) {
                                        Text(
                                            text = if (isHi) "जल्द" else "Soon",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.tertiary,
                                        )
                                    }
                                }
                            },
                            colors = NavigationDrawerItemDefaults.colors(
                                selectedContainerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f),
                                selectedIconColor = MaterialTheme.colorScheme.primary,
                                selectedTextColor = MaterialTheme.colorScheme.onSurface,
                            ),
                            modifier = Modifier
                                .padding(vertical = 2.dp)
                                .testTag("drawer_item_${dest.route}"),
                        )
                    }
                }
            }
        },
    ) {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val isExpanded = maxWidth >= 680.dp

            Scaffold(
                contentWindowInsets = WindowInsets.safeDrawing,
                containerColor = MaterialTheme.colorScheme.background,
                topBar = {
                    TopAppBar(
                        title = {
                            Text(
                                text = currentDestination.title(lang),
                                style = MaterialTheme.typography.titleLarge,
                                maxLines = 1,
                            )
                        },
                        navigationIcon = {
                            IconButton(
                                onClick = { scope.launch { drawerState.open() } },
                                modifier = Modifier.testTag("open_drawer_button"),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Menu,
                                    contentDescription = stringResource(R.string.cd_open_menu),
                                )
                            }
                        },
                        colors = TopAppBarDefaults.topAppBarColors(
                            containerColor = MaterialTheme.colorScheme.background.copy(alpha = 0.94f),
                            titleContentColor = MaterialTheme.colorScheme.onBackground,
                        ),
                    )
                },
                bottomBar = {
                    if (!isExpanded) {
                        NavigationBar(
                            containerColor = MaterialTheme.colorScheme.surfaceContainer,
                            tonalElevation = 4.dp,
                        ) {
                            VavasiyaDestination.bottomBarItems.forEach { dest ->
                                val selected = currentDestination == dest
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = { navigateTo(dest) },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                            contentDescription = dest.title(lang),
                                        )
                                    },
                                    label = { Text(dest.shortLabel(lang), maxLines = 1) },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = MaterialTheme.colorScheme.primary,
                                        selectedTextColor = MaterialTheme.colorScheme.primary,
                                        indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                                        unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                        unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                    ),
                                    modifier = Modifier.testTag("bottom_nav_${dest.route}"),
                                )
                            }
                        }
                    }
                },
            ) { innerPadding ->
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    MaterialTheme.colorScheme.background,
                                    MaterialTheme.colorScheme.surfaceContainerLowest,
                                ),
                            ),
                        )
                        .padding(innerPadding),
                ) {
                    if (isExpanded) {
                        NavigationRail(
                            containerColor = MaterialTheme.colorScheme.surfaceContainer,
                            modifier = Modifier.fillMaxHeight(),
                        ) {
                            Spacer(modifier = Modifier.height(8.dp))
                            VavasiyaDestination.entries.forEach { dest ->
                                val selected = currentDestination == dest
                                NavigationRailItem(
                                    selected = selected,
                                    onClick = { navigateTo(dest) },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                            contentDescription = dest.title(lang),
                                        )
                                    },
                                    label = { Text(dest.shortLabel(lang), maxLines = 1) },
                                    modifier = Modifier.testTag("rail_nav_${dest.route}"),
                                )
                            }
                        }
                    }

                    Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
                        NavHost(
                            navController = navController,
                            startDestination = VavasiyaDestination.HOME.route,
                        ) {
                            composable(VavasiyaDestination.HOME.route) {
                                HomeScreen(
                                    uiState = uiState,
                                    onOrbClick = viewModel::requestOrToggleListening,
                                    onStopVoice = viewModel::stopAllVoice,
                                    onQuickAction = { viewModel.requestConfirmation(it) },
                                    onAddNote = viewModel::addLocalNote,
                                    onDeleteNote = viewModel::deleteLocalNote,
                                    onNavigate = ::navigateTo,
                                )
                            }
                            composable(VavasiyaDestination.AI_CHAT.route) {
                                ChatScreen(
                                    uiState = uiState,
                                    onSendMessage = { viewModel.handleUserMessage(it, fromVoice = false) },
                                    onMicClick = viewModel::requestOrToggleListening,
                                    onStopVoice = viewModel::stopAllVoice,
                                    onSpeakMessage = viewModel::speakMessage,
                                    onClearChatRequest = { viewModel.requestConfirmation(it) },
                                )
                            }
                            composable(VavasiyaDestination.VOICE.route) {
                                VoiceScreen(
                                    uiState = uiState,
                                    onOrbClick = viewModel::requestOrToggleListening,
                                    onStopAll = viewModel::stopAllVoice,
                                    onTestVoice = viewModel::testVoice,
                                    onLanguageChange = viewModel::setLanguage,
                                    onCommandTap = { viewModel.handleUserMessage(it, fromVoice = false) },
                                )
                            }
                            composable(VavasiyaDestination.AGENTS.route) {
                                AgentsScreen(language = lang)
                            }
                            composable(VavasiyaDestination.STUDIO.route) {
                                StudioScreen(language = lang)
                            }
                            composable(VavasiyaDestination.AUTOMATION.route) {
                                AutomationScreen(language = lang)
                            }
                            composable(VavasiyaDestination.SETTINGS.route) {
                                SettingsScreen(
                                    uiState = uiState,
                                    onLanguageChange = viewModel::setLanguage,
                                    onSpeechRateChange = viewModel::setSpeechRate,
                                    onDarkModeChange = viewModel::setDarkMode,
                                    onAutoSpeakChange = viewModel::setAutoSpeak,
                                    onTestVoice = viewModel::testVoice,
                                    onRequestMicPermission = viewModel::requestOrToggleListening,
                                    onOpenAppSettings = viewModel::openAppSettings,
                                    onClearChatRequest = { viewModel.requestConfirmation(it) },
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    // Confirmation Sheet for consequential actions
    uiState.pendingConfirmation?.let { confirmation ->
        ConfirmationBottomSheet(
            confirmation = confirmation,
            language = lang,
            onConfirm = viewModel::confirmPendingAction,
            onDismiss = viewModel::dismissConfirmation,
        )
    }

    // Permission Rationale Dialog before asking Android RECORD_AUDIO
    if (uiState.showMicRationale) {
        PermissionRationaleDialog(
            language = lang,
            onContinue = {
                viewModel.dismissMicRationale()
                onLaunchMicPermission()
            },
            onDismiss = viewModel::dismissMicRationale,
        )
    }
}
