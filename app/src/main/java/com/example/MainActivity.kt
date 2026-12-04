package com.example

import android.content.res.Configuration
import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.credentials.CredentialManager
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.data.AppLanguage
import com.example.data.ShadowCrewRepository
import com.example.data.ShadowCrewSettings
import com.example.engine.OfflineMatchEngine
import com.example.model.CharacterLoadout
import com.example.model.RoomStatus
import com.example.ui.screens.AuthGateDialogOrScreen
import com.example.ui.screens.CreateRoomScreen
import com.example.ui.screens.CustomizationAndShopScreen
import com.example.ui.screens.JoinRoomScreen
import com.example.ui.screens.MainMenuScreen
import com.example.ui.screens.OfflineSetupScreen
import com.example.ui.screens.OnlineHubScreen
import com.example.ui.screens.OnlineLobbyScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.ShadowCrewGameplayScreen
import com.example.ui.screens.attemptAutoSignIn
import com.example.ui.screens.onGoogleSignInClicked
import com.example.ui.screens.signOutUser
import com.example.ui.theme.ShadowCrewTheme
import com.example.viewmodel.AppNavDestination
import com.example.viewmodel.AppPreferencesViewModel
import com.example.viewmodel.OnlineSessionViewModel
import com.example.viewmodel.UiState
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import java.util.Locale

private fun FirebaseAuth.authStateFlow(): Flow<FirebaseUser?> = callbackFlow {
    val listener = FirebaseAuth.AuthStateListener { auth ->
        trySend(auth.currentUser)
    }
    addAuthStateListener(listener)
    awaitClose { removeAuthStateListener(listener) }
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT)
        )
        setContent {
            val prefsVm: AppPreferencesViewModel = viewModel()
            val settings by prefsVm.settings.collectAsStateWithLifecycle()
            val currentUser by remember { Firebase.auth.authStateFlow() }.collectAsStateWithLifecycle(initialValue = Firebase.auth.currentUser)
            val scope = rememberCoroutineScope()
            val activityContext = this@MainActivity
            val credentialManager = remember { CredentialManager.create(activityContext) }

            var skippedAuthForOffline by remember { mutableStateOf(false) }
            var showAuthOverlay by remember { mutableStateOf(false) }
            var pendingOnlineDest by remember { mutableStateOf<AppNavDestination?>(null) }

            LaunchedEffect(Unit) {
                attemptAutoSignIn(
                    context = activityContext,
                    credentialManager = credentialManager,
                    onAuthSuccess = {
                        showAuthOverlay = false
                    },
                    onUnauthenticated = { },
                    scope = scope
                )
            }

            val isPersian = settings.language == AppLanguage.PERSIAN
            val baseContext = LocalContext.current
            val localizedContext = remember(baseContext, settings.language) {
                val locale = Locale.forLanguageTag(settings.language.code)
                val config = Configuration(baseContext.resources.configuration).apply {
                    setLocale(locale)
                    setLayoutDirection(locale)
                }
                baseContext.createConfigurationContext(config)
            }
            val layoutDirection = if (isPersian) LayoutDirection.Rtl else LayoutDirection.Ltr

            CompositionLocalProvider(
                LocalContext provides localizedContext,
                LocalConfiguration provides localizedContext.resources.configuration,
                LocalLayoutDirection provides layoutDirection
            ) {
                ShadowCrewTheme(isPersian = isPersian) {
                    val uid = currentUser?.uid
                    if (uid == null && (!skippedAuthForOffline || showAuthOverlay)) {
                        AuthGateDialogOrScreen(
                            activityContext = activityContext,
                            language = settings.language,
                            onSelectLanguage = { lang ->
                                prefsVm.soundEngine.playUiClick()
                                prefsVm.setLanguage(lang)
                            },
                            onAuthSuccess = {
                                showAuthOverlay = false
                                skippedAuthForOffline = true
                            },
                            onContinueOffline = {
                                prefsVm.soundEngine.playUiClick()
                                skippedAuthForOffline = true
                                showAuthOverlay = false
                                pendingOnlineDest = null
                            }
                        )
                    } else if (uid != null) {
                        key(uid) {
                            val onlineVm: OnlineSessionViewModel = viewModel(
                                key = uid,
                                factory = viewModelFactory {
                                    initializer {
                                        OnlineSessionViewModel(
                                            repository = ShadowCrewRepository(applicationContext),
                                            currentUserId = uid
                                        )
                                    }
                                }
                            )
                            LaunchedEffect(uid) {
                                val fallbackName = currentUser?.displayName?.takeIf { it.isNotBlank() } ?: settings.offlinePlayerName
                                onlineVm.ensureProfile(fallbackName)
                            }
                            ShadowCrewAppShell(
                                prefsVm = prefsVm,
                                settings = settings,
                                onlineVm = onlineVm,
                                currentUser = currentUser,
                                initialOnlineDest = pendingOnlineDest,
                                onConsumeInitialDest = { pendingOnlineDest = null },
                                onRequestSignIn = { showAuthOverlay = true },
                                onSignOut = {
                                    signOutUser(credentialManager, scope) {
                                        skippedAuthForOffline = false
                                    }
                                },
                                onExitGame = { finish() }
                            )
                        }
                    } else {
                        ShadowCrewAppShell(
                            prefsVm = prefsVm,
                            settings = settings,
                            onlineVm = null,
                            currentUser = null,
                            initialOnlineDest = null,
                            onConsumeInitialDest = {},
                            onRequestSignIn = { showAuthOverlay = true },
                            onSignOut = {},
                            onExitGame = { finish() }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ShadowCrewAppShell(
    prefsVm: AppPreferencesViewModel,
    settings: ShadowCrewSettings,
    onlineVm: OnlineSessionViewModel?,
    currentUser: FirebaseUser?,
    initialOnlineDest: AppNavDestination?,
    onConsumeInitialDest: () -> Unit,
    onRequestSignIn: () -> Unit,
    onSignOut: () -> Unit,
    onExitGame: () -> Unit
) {
    var currentDest by remember { mutableStateOf(initialOnlineDest ?: AppNavDestination.MAIN_MENU) }
    var offlineSessionNonce by remember { mutableIntStateOf(0) }

    LaunchedEffect(initialOnlineDest) {
        if (initialOnlineDest != null && onlineVm != null) {
            currentDest = initialOnlineDest
            onConsumeInitialDest()
        }
    }

    val offlineConfig by prefsVm.offlineConfig.collectAsStateWithLifecycle()

    // Collect Online Session State cleanly when signed in
    val profileState = onlineVm?.userProfileState?.collectAsStateWithLifecycle()?.value
    val publicRoomsState = onlineVm?.publicRoomsState?.collectAsStateWithLifecycle()?.value ?: UiState.Loading
    val myActiveRooms = onlineVm?.myActiveRooms?.collectAsStateWithLifecycle()?.value ?: emptyList()
    val activeRoom = onlineVm?.activeRoom?.collectAsStateWithLifecycle()?.value
    val roomPlayers = onlineVm?.roomPlayers?.collectAsStateWithLifecycle()?.value ?: emptyList()
    val roomBodies = onlineVm?.roomBodies?.collectAsStateWithLifecycle()?.value ?: emptyList()
    val roomMessages = onlineVm?.roomMessages?.collectAsStateWithLifecycle()?.value ?: emptyList()
    val isBusy = onlineVm?.isBusy?.collectAsStateWithLifecycle()?.value ?: false
    val actionError = onlineVm?.actionError?.collectAsStateWithLifecycle()?.value

    val onlineProfile = (profileState as? UiState.Success)?.data
    val activeDisplayName = onlineProfile?.displayName ?: settings.offlinePlayerName
    val activeCoins = onlineProfile?.coins?.toInt() ?: settings.offlineCoins
    val activeLoadout: CharacterLoadout = onlineProfile?.toLoadout() ?: settings.offlineLoadout
    val activeOwned: Set<String> = onlineProfile?.ownedItems?.toSet() ?: settings.offlineOwnedItems
    val localUid = onlineVm?.currentUserId ?: "local_human"

    // Persist last active room for seamless reconnect
    LaunchedEffect(activeRoom?.id, activeRoom?.status) {
        if (activeRoom != null && activeRoom.status != RoomStatus.FINISHED.key) {
            prefsVm.setLastActiveRoomId(activeRoom.id)
        } else if (activeRoom?.status == RoomStatus.FINISHED.key) {
            prefsVm.setLastActiveRoomId("")
        }
    }

    // Automatically advance Lobby -> Gameplay when Host starts the match
    LaunchedEffect(activeRoom?.status, currentDest) {
        if (currentDest == AppNavDestination.ONLINE_LOBBY &&
            (activeRoom?.status == RoomStatus.PLAYING.key || activeRoom?.status == RoomStatus.MEETING.key)
        ) {
            currentDest = AppNavDestination.ONLINE_GAME
        }
    }

    // Offline AI Match Engine (created on demand when OFFLINE_GAME is active)
    val offlineEngine = remember(offlineSessionNonce, currentDest == AppNavDestination.OFFLINE_GAME) {
        if (currentDest == AppNavDestination.OFFLINE_GAME) {
            OfflineMatchEngine(
                localUid = "local_human",
                playerName = activeDisplayName,
                loadout = activeLoadout,
                mapId = offlineConfig.mapId,
                totalPlayers = offlineConfig.totalPlayers,
                impostorCount = offlineConfig.impostorCount,
                difficulty = offlineConfig.difficulty,
                rolePref = offlineConfig.rolePref,
                matchDurationSec = settings.matchDurationSec,
                votingDurationSec = settings.votingDurationSec,
                language = settings.language
            )
        } else null
    }

    fun navigateTo(dest: AppNavDestination) {
        prefsVm.soundEngine.playUiClick()
        val requiresAuth = dest == AppNavDestination.ONLINE_HUB ||
            dest == AppNavDestination.CREATE_ROOM ||
            dest == AppNavDestination.JOIN_ROOM ||
            dest == AppNavDestination.ONLINE_LOBBY ||
            dest == AppNavDestination.ONLINE_GAME
        if (requiresAuth && onlineVm == null) {
            onRequestSignIn()
        } else {
            currentDest = dest
        }
    }

    AnimatedContent(
        targetState = currentDest,
        transitionSpec = {
            fadeIn(animationSpec = tween(220)) togetherWith fadeOut(animationSpec = tween(180))
        },
        label = "shadow_crew_nav"
    ) { dest ->
        when (dest) {
            AppNavDestination.MAIN_MENU -> {
                MainMenuScreen(
                    settings = settings,
                    isAuthenticated = currentUser != null,
                    displayName = activeDisplayName,
                    coins = activeCoins,
                    loadout = activeLoadout,
                    activeReconnectRoom = myActiveRooms.firstOrNull(),
                    onToggleLanguage = {
                        prefsVm.soundEngine.playUiClick()
                        val next = if (settings.language == AppLanguage.ENGLISH) AppLanguage.PERSIAN else AppLanguage.ENGLISH
                        prefsVm.setLanguage(next)
                    },
                    onNavigate = { navigateTo(it) },
                    onRejoinRoom = { roomId ->
                        onlineVm?.attachToRoom(roomId)
                        currentDest = AppNavDestination.ONLINE_LOBBY
                    },
                    onRequestSignIn = onRequestSignIn,
                    onExitGame = onExitGame
                )
            }

            AppNavDestination.ONLINE_HUB -> {
                OnlineHubScreen(
                    language = settings.language,
                    publicRoomsState = publicRoomsState,
                    isBusy = isBusy,
                    errorMsg = actionError,
                    onQuickMatch = {
                        onlineVm?.quickPublicMatch(settings) {
                            currentDest = AppNavDestination.ONLINE_LOBBY
                        }
                    },
                    onCreateRoom = { navigateTo(AppNavDestination.CREATE_ROOM) },
                    onJoinByCodeScreen = { navigateTo(AppNavDestination.JOIN_ROOM) },
                    onJoinRoomCode = { code ->
                        onlineVm?.joinRoomByCode(code, settings) {
                            currentDest = AppNavDestination.ONLINE_LOBBY
                        }
                    },
                    onDismissError = { onlineVm?.clearError() },
                    onBack = { currentDest = AppNavDestination.MAIN_MENU }
                )
            }

            AppNavDestination.CREATE_ROOM -> {
                CreateRoomScreen(
                    language = settings.language,
                    defaultImpostors = settings.impostorCount,
                    isBusy = isBusy,
                    errorMsg = actionError,
                    onCreate = { roomName, publicRoom, mapId, maxPlayers, impostors ->
                        onlineVm?.createRoom(roomName, publicRoom, mapId, maxPlayers, impostors, settings) {
                            currentDest = AppNavDestination.ONLINE_LOBBY
                        }
                    },
                    onDismissError = { onlineVm?.clearError() },
                    onBack = { currentDest = AppNavDestination.MAIN_MENU }
                )
            }

            AppNavDestination.JOIN_ROOM -> {
                JoinRoomScreen(
                    language = settings.language,
                    myActiveRooms = myActiveRooms,
                    isBusy = isBusy,
                    errorMsg = actionError,
                    onJoinByCode = { code ->
                        onlineVm?.joinRoomByCode(code, settings) {
                            currentDest = AppNavDestination.ONLINE_LOBBY
                        }
                    },
                    onRejoin = { roomId ->
                        onlineVm?.attachToRoom(roomId)
                        currentDest = AppNavDestination.ONLINE_LOBBY
                    },
                    onDismissError = { onlineVm?.clearError() },
                    onBack = { currentDest = AppNavDestination.MAIN_MENU }
                )
            }

            AppNavDestination.ONLINE_LOBBY -> {
                OnlineLobbyScreen(
                    language = settings.language,
                    room = activeRoom,
                    players = roomPlayers,
                    currentUserId = localUid,
                    isBusy = isBusy,
                    errorMsg = actionError,
                    onUpdateSettings = { mapId, pub, maxP, imp ->
                        activeRoom?.id?.let { id ->
                            onlineVm?.updateLobbySettings(id, mapId, pub, maxP, imp)
                        }
                    },
                    onStartMatch = {
                        activeRoom?.let { r -> onlineVm?.startOnlineMatch(r, roomPlayers) }
                    },
                    onLeaveRoom = {
                        onlineVm?.leaveCurrentRoom {
                            currentDest = AppNavDestination.MAIN_MENU
                        }
                    },
                    onDismissError = { onlineVm?.clearError() }
                )
            }

            AppNavDestination.ONLINE_GAME -> {
                ShadowCrewGameplayScreen(
                    isOfflineMode = false,
                    settings = settings,
                    soundEngine = prefsVm.soundEngine,
                    room = activeRoom,
                    players = roomPlayers,
                    bodies = roomBodies,
                    messages = roomMessages,
                    localUid = localUid,
                    onSyncMovement = { x, y, right, moving, vent ->
                        activeRoom?.id?.let { onlineVm?.syncMovement(it, x, y, right, moving, vent) }
                    },
                    onCompleteTask = {
                        val r = activeRoom
                        val me = roomPlayers.firstOrNull { it.uid == localUid }
                        if (r != null && me != null) onlineVm?.completeTask(r, me)
                    },
                    onTriggerSabotage = { type ->
                        activeRoom?.id?.let { onlineVm?.triggerSabotage(it, type) }
                    },
                    onRepairSabotage = {
                        activeRoom?.id?.let { onlineVm?.repairSabotage(it) }
                    },
                    onEliminatePlayer = { victim ->
                        activeRoom?.let { onlineVm?.eliminatePlayer(it, victim, roomPlayers) }
                    },
                    onCallMeeting = { reason, bodyId ->
                        activeRoom?.let { onlineVm?.startMeeting(it, roomPlayers, reason, bodyId) }
                    },
                    onSendChat = { text ->
                        val r = activeRoom
                        val me = roomPlayers.firstOrNull { it.uid == localUid }
                        if (r != null && me != null) onlineVm?.sendChat(r, me, text)
                    },
                    onCastVote = { target ->
                        activeRoom?.id?.let { onlineVm?.castVote(it, target) }
                    },
                    onResolveMeeting = {
                        activeRoom?.let { onlineVm?.resolveMeeting(it, roomPlayers) }
                    },
                    onFinishByTimeoutOrSabotage = { team ->
                        activeRoom?.id?.let { onlineVm?.finishMatch(it, team) }
                    },
                    onAwardMatchOutcome = { coinsEarned, won ->
                        onlineVm?.awardMatchReward(coinsEarned, won)
                    },
                    onPlayAgain = {
                        onlineVm?.detachRoom()
                        currentDest = AppNavDestination.ONLINE_HUB
                    },
                    onExitMatch = {
                        onlineVm?.leaveCurrentRoom {
                            currentDest = AppNavDestination.MAIN_MENU
                        }
                    }
                )
            }

            AppNavDestination.OFFLINE_SETUP -> {
                OfflineSetupScreen(
                    language = settings.language,
                    config = offlineConfig,
                    onUpdateConfig = prefsVm::updateOfflineConfig,
                    onLaunchPractice = {
                        prefsVm.soundEngine.playUiClick()
                        offlineSessionNonce++
                        currentDest = AppNavDestination.OFFLINE_GAME
                    },
                    onBack = { currentDest = AppNavDestination.MAIN_MENU }
                )
            }

            AppNavDestination.OFFLINE_GAME -> {
                val engine = offlineEngine
                if (engine != null) {
                    val state by engine.state.collectAsStateWithLifecycle()
                    ShadowCrewGameplayScreen(
                        isOfflineMode = true,
                        settings = settings,
                        soundEngine = prefsVm.soundEngine,
                        room = state.room,
                        players = state.players,
                        bodies = state.bodies,
                        messages = state.messages,
                        localUid = "local_human",
                        assignedTaskIdsOverride = state.assignedTaskIds,
                        completedTaskIdsOverride = state.completedTaskIds,
                        onStepOfflineSimulation = { dt -> engine.stepSimulation(dt) },
                        onSyncMovement = { x, y, right, moving, vent ->
                            engine.updateLocalPlayerMovement(x.toFloat(), y.toFloat(), right, moving, vent)
                        },
                        onCompleteTask = { taskId -> engine.completeLocalTask(taskId) },
                        onTriggerSabotage = { type -> engine.triggerLocalSabotage(type) },
                        onRepairSabotage = { engine.repairLocalSabotage() },
                        onEliminatePlayer = { victim -> engine.eliminateTarget(victim.uid) },
                        onCallMeeting = { reason, bodyId -> engine.callMeeting(reason, bodyId) },
                        onSendChat = { text -> engine.sendLocalChatMessage(text) },
                        onCastVote = { target -> engine.castLocalVote(target) },
                        onResolveMeeting = { },
                        onFinishByTimeoutOrSabotage = { },
                        onAwardMatchOutcome = { coinsEarned, won ->
                            if (onlineVm != null) {
                                onlineVm.awardMatchReward(coinsEarned, won)
                            } else {
                                prefsVm.saveOfflineProfile(activeDisplayName, activeLoadout, coinsDelta = coinsEarned)
                            }
                        },
                        onPlayAgain = { offlineSessionNonce++ },
                        onExitMatch = { currentDest = AppNavDestination.MAIN_MENU }
                    )
                }
            }

            AppNavDestination.CUSTOMIZATION, AppNavDestination.SHOP -> {
                CustomizationAndShopScreen(
                    isShopMode = dest == AppNavDestination.SHOP,
                    language = settings.language,
                    initialName = activeDisplayName,
                    initialLoadout = activeLoadout,
                    coins = activeCoins,
                    ownedItems = activeOwned,
                    onSaveLoadout = { name, loadout ->
                        if (onlineVm != null) {
                            onlineVm.saveLoadout(name, loadout)
                        }
                        prefsVm.saveOfflineProfile(name, loadout)
                    },
                    onPurchaseItem = { itemId, price ->
                        if (onlineVm != null) {
                            onlineVm.purchaseItem(itemId, price)
                        } else {
                            prefsVm.saveOfflineProfile(activeDisplayName, activeLoadout, coinsDelta = -price, newlyOwnedId = itemId)
                        }
                    },
                    onPlayClickSound = { prefsVm.soundEngine.playUiClick() },
                    onBack = { currentDest = AppNavDestination.MAIN_MENU }
                )
            }

            AppNavDestination.SETTINGS -> {
                SettingsScreen(
                    settings = settings,
                    isAuthenticated = currentUser != null,
                    userEmailOrName = currentUser?.email ?: currentUser?.displayName ?: activeDisplayName,
                    onSetLanguage = { lang ->
                        prefsVm.soundEngine.playUiClick()
                        prefsVm.setLanguage(lang)
                    },
                    onUpdateAudioAndGraphics = { gfx, music, sfx, sens, pad ->
                        prefsVm.updateAudioAndGraphics(gfx, music, sfx, sens, pad)
                    },
                    onUpdateMatchDefaults = { dur, imp, vote ->
                        prefsVm.updateMatchDefaults(dur, imp, vote)
                    },
                    onSignIn = onRequestSignIn,
                    onSignOut = onSignOut,
                    onBack = { currentDest = AppNavDestination.MAIN_MENU }
                )
            }
        }
    }
}
