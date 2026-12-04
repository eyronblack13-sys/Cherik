package com.example.viewmodel

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.ShadowSoundEngine
import com.example.data.AppLanguage
import com.example.data.GamePreferencesRepository
import com.example.data.GraphicsQuality
import com.example.data.ShadowCrewRepository
import com.example.data.ShadowCrewSettings
import com.example.data.TouchPadSize
import com.example.engine.BotDifficulty
import com.example.engine.PracticeRolePref
import com.example.model.CharacterLoadout
import com.example.model.EliminatedBodyDoc
import com.example.model.GameMapId
import com.example.model.GameRoomDoc
import com.example.model.MeetingChatMessageDoc
import com.example.model.RoomPlayerDoc
import com.example.model.SabotageType
import com.example.model.UserProfileDoc
import com.example.model.WinnerTeam
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class AppNavDestination {
    MAIN_MENU,
    ONLINE_HUB,
    CREATE_ROOM,
    JOIN_ROOM,
    ONLINE_LOBBY,
    ONLINE_GAME,
    OFFLINE_SETUP,
    OFFLINE_GAME,
    CUSTOMIZATION,
    SHOP,
    SETTINGS
}

data class OfflineSetupConfig(
    val mapId: GameMapId = GameMapId.SPACE_STATION,
    val totalPlayers: Int = 8,
    val impostorCount: Int = 2,
    val difficulty: BotDifficulty = BotDifficulty.NORMAL,
    val rolePref: PracticeRolePref = PracticeRolePref.RANDOM
)

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

class AppPreferencesViewModel @JvmOverloads constructor(
    application: Application
) : AndroidViewModel(application) {
    private val prefsRepo = GamePreferencesRepository(application.applicationContext)
    val soundEngine = ShadowSoundEngine()

    val settings: StateFlow<ShadowCrewSettings> = prefsRepo.settingsFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000L),
        initialValue = ShadowCrewSettings()
    )

    private val _offlineConfig = MutableStateFlow(OfflineSetupConfig())
    val offlineConfig: StateFlow<OfflineSetupConfig> = _offlineConfig.asStateFlow()

    init {
        viewModelScope.launch {
            settings.collect { s ->
                soundEngine.musicVolume = s.musicVolume
                soundEngine.sfxVolume = s.sfxVolume
            }
        }
        soundEngine.startAmbientMusic()
    }

    fun setLanguage(lang: AppLanguage) {
        viewModelScope.launch { prefsRepo.setLanguage(lang) }
    }

    fun updateAudioAndGraphics(
        graphics: GraphicsQuality? = null,
        musicVol: Float? = null,
        sfxVol: Float? = null,
        sensitivity: Float? = null,
        touchSize: TouchPadSize? = null
    ) {
        viewModelScope.launch {
            prefsRepo.updateAudioAndGraphics(graphics, musicVol, sfxVol, sensitivity, touchSize)
        }
    }

    fun updateMatchDefaults(durationSec: Int? = null, impostors: Int? = null, votingSec: Int? = null) {
        viewModelScope.launch {
            prefsRepo.updateMatchDefaults(durationSec, impostors, votingSec)
        }
    }

    fun setLastActiveRoomId(roomId: String) {
        viewModelScope.launch { prefsRepo.setLastActiveRoomId(roomId) }
    }

    fun saveOfflineProfile(name: String, loadout: CharacterLoadout, coinsDelta: Int = 0, newlyOwnedId: String? = null) {
        viewModelScope.launch {
            prefsRepo.saveOfflineProfile(name, loadout, coinsDelta, newlyOwnedId)
        }
    }

    fun updateOfflineConfig(config: OfflineSetupConfig) {
        _offlineConfig.value = config
    }

    override fun onCleared() {
        super.onCleared()
        soundEngine.release()
    }
}

@OptIn(ExperimentalCoroutinesApi::class)
class OnlineSessionViewModel(
    private val repository: ShadowCrewRepository,
    val currentUserId: String
) : ViewModel() {

    private val _activeRoomId = MutableStateFlow<String?>(null)
    val activeRoomId: StateFlow<String?> = _activeRoomId.asStateFlow()

    private val _actionError = MutableStateFlow<String?>(null)
    val actionError: StateFlow<String?> = _actionError.asStateFlow()

    private val _isBusy = MutableStateFlow(false)
    val isBusy: StateFlow<Boolean> = _isBusy.asStateFlow()

    val userProfileState: StateFlow<UiState<UserProfileDoc>> = repository.observeUserProfile(currentUserId)
        .map<UserProfileDoc?, UiState<UserProfileDoc>> { profile ->
            UiState.Success(profile ?: UserProfileDoc(userId = currentUserId))
        }
        .catch { error ->
            emit(UiState.Error(unwrapFirestoreMessage(error, "Failed to load profile")))
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)

    val publicRoomsState: StateFlow<UiState<List<GameRoomDoc>>> = repository.observePublicRooms()
        .map<List<GameRoomDoc>, UiState<List<GameRoomDoc>>> { UiState.Success(it) }
        .catch { error ->
            emit(UiState.Error(unwrapFirestoreMessage(error, "Failed to load public rooms")))
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)

    val myActiveRooms: StateFlow<List<GameRoomDoc>> = repository.observeMyActiveRooms(currentUserId)
        .catch { error ->
            unwrapFirestoreMessage(error, "Active rooms error")
            emit(emptyList())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val activeRoom: StateFlow<GameRoomDoc?> = _activeRoomId
        .flatMapLatest { id ->
            if (id.isNullOrBlank()) flowOf(null) else repository.observeRoom(id)
        }
        .catch { error ->
            _actionError.value = unwrapFirestoreMessage(error, "Room sync failed")
            emit(null)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), null)

    val roomPlayers: StateFlow<List<RoomPlayerDoc>> = _activeRoomId
        .flatMapLatest { id ->
            if (id.isNullOrBlank()) flowOf(emptyList()) else repository.observeRoomPlayers(id, currentUserId)
        }
        .catch { error ->
            unwrapFirestoreMessage(error, "Players sync failed")
            emit(emptyList())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val roomBodies: StateFlow<List<EliminatedBodyDoc>> = _activeRoomId
        .flatMapLatest { id ->
            if (id.isNullOrBlank()) flowOf(emptyList()) else repository.observeRoomBodies(id, currentUserId)
        }
        .catch { error ->
            unwrapFirestoreMessage(error, "Bodies sync failed")
            emit(emptyList())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val roomMessages: StateFlow<List<MeetingChatMessageDoc>> = _activeRoomId
        .flatMapLatest { id ->
            if (id.isNullOrBlank()) flowOf(emptyList()) else repository.observeRoomMessages(id, currentUserId)
        }
        .catch { error ->
            unwrapFirestoreMessage(error, "Chat sync failed")
            emit(emptyList())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    fun ensureProfile(defaultName: String) {
        viewModelScope.launch {
            repository.ensureUserProfile(defaultName).onFailure {
                _actionError.value = it.localizedMessage
            }
        }
    }

    fun clearError() {
        _actionError.value = null
    }

    fun attachToRoom(roomId: String) {
        _activeRoomId.value = roomId
    }

    fun detachRoom() {
        _activeRoomId.value = null
    }

    fun createRoom(
        roomName: String,
        publicRoom: Boolean,
        mapId: GameMapId,
        maxPlayers: Int,
        impostorCount: Int,
        settings: ShadowCrewSettings,
        onCreated: (String) -> Unit
    ) {
        val profile = (userProfileState.value as? UiState.Success)?.data ?: UserProfileDoc(userId = currentUserId, displayName = settings.offlinePlayerName)
        viewModelScope.launch {
            _isBusy.value = true
            repository.createRoom(
                roomName = roomName,
                publicRoom = publicRoom,
                mapId = mapId,
                maxPlayers = maxPlayers,
                impostorCount = impostorCount,
                matchDurationSec = settings.matchDurationSec,
                votingDurationSec = settings.votingDurationSec,
                profile = profile
            ).onSuccess { roomId ->
                _activeRoomId.value = roomId
                onCreated(roomId)
            }.onFailure { err ->
                _actionError.value = err.localizedMessage ?: "Failed to create room"
            }
            _isBusy.value = false
        }
    }

    fun joinRoomByCode(code: String, settings: ShadowCrewSettings, onJoined: (String) -> Unit) {
        val profile = (userProfileState.value as? UiState.Success)?.data ?: UserProfileDoc(userId = currentUserId, displayName = settings.offlinePlayerName)
        viewModelScope.launch {
            _isBusy.value = true
            repository.joinRoomByCode(code, profile)
                .onSuccess { roomId ->
                    _activeRoomId.value = roomId
                    onJoined(roomId)
                }
                .onFailure { err ->
                    _actionError.value = err.localizedMessage ?: "Unable to join room"
                }
            _isBusy.value = false
        }
    }

    fun quickPublicMatch(settings: ShadowCrewSettings, onJoined: (String) -> Unit) {
        val profile = (userProfileState.value as? UiState.Success)?.data ?: UserProfileDoc(userId = currentUserId, displayName = settings.offlinePlayerName)
        viewModelScope.launch {
            _isBusy.value = true
            repository.quickPublicMatch(profile, settings)
                .onSuccess { roomId ->
                    _activeRoomId.value = roomId
                    onJoined(roomId)
                }
                .onFailure { err ->
                    _actionError.value = err.localizedMessage ?: "Matchmaking failed"
                }
            _isBusy.value = false
        }
    }

    fun leaveCurrentRoom(onDone: () -> Unit = {}) {
        val roomId = _activeRoomId.value ?: return onDone()
        viewModelScope.launch {
            repository.leaveRoom(roomId)
            _activeRoomId.value = null
            onDone()
        }
    }

    fun updateLobbySettings(roomId: String, mapId: GameMapId, publicRoom: Boolean, maxPlayers: Int, impostorCount: Int) {
        viewModelScope.launch {
            repository.updateLobbySettings(roomId, mapId, publicRoom, maxPlayers, impostorCount)
                .onFailure { _actionError.value = it.localizedMessage }
        }
    }

    fun startOnlineMatch(room: GameRoomDoc, players: List<RoomPlayerDoc>) {
        viewModelScope.launch {
            _isBusy.value = true
            repository.startMatch(room, players)
                .onFailure { _actionError.value = it.localizedMessage }
            _isBusy.value = false
        }
    }

    fun syncMovement(roomId: String, x: Double, y: Double, facingRight: Boolean, moving: Boolean, inVent: Boolean) {
        viewModelScope.launch {
            repository.syncPlayerPosition(roomId, x, y, facingRight, moving, inVent)
        }
    }

    fun completeTask(room: GameRoomDoc, player: RoomPlayerDoc) {
        viewModelScope.launch {
            repository.completeTask(room, player)
                .onFailure { _actionError.value = it.localizedMessage }
        }
    }

    fun triggerSabotage(roomId: String, sabotageType: SabotageType) {
        viewModelScope.launch {
            repository.triggerSabotage(roomId, sabotageType)
        }
    }

    fun repairSabotage(roomId: String) {
        viewModelScope.launch {
            repository.repairSabotage(roomId)
        }
    }

    fun eliminatePlayer(room: GameRoomDoc, victim: RoomPlayerDoc, allPlayers: List<RoomPlayerDoc>) {
        viewModelScope.launch {
            repository.eliminatePlayer(room, victim, allPlayers)
                .onFailure { _actionError.value = it.localizedMessage }
        }
    }

    fun startMeeting(room: GameRoomDoc, players: List<RoomPlayerDoc>, reason: String, bodyId: String? = null) {
        viewModelScope.launch {
            repository.startMeeting(room, players, reason, bodyId)
                .onFailure { _actionError.value = it.localizedMessage }
        }
    }

    fun sendChat(room: GameRoomDoc, sender: RoomPlayerDoc, text: String) {
        viewModelScope.launch {
            repository.sendMeetingMessage(room, sender.displayName, sender.colorId, text)
        }
    }

    fun castVote(roomId: String, targetUidOrSkip: String) {
        viewModelScope.launch {
            repository.castVote(roomId, targetUidOrSkip)
        }
    }

    fun resolveMeeting(room: GameRoomDoc, players: List<RoomPlayerDoc>) {
        viewModelScope.launch {
            repository.resolveMeeting(room, players)
        }
    }

    fun finishMatch(roomId: String, winnerTeam: WinnerTeam) {
        viewModelScope.launch {
            repository.finishMatchByTimeoutOrSabotage(roomId, winnerTeam)
        }
    }

    fun saveLoadout(displayName: String, loadout: CharacterLoadout, onSaved: () -> Unit = {}) {
        viewModelScope.launch {
            repository.saveProfileLoadout(displayName, loadout)
                .onSuccess { onSaved() }
                .onFailure { _actionError.value = it.localizedMessage }
        }
    }

    fun purchaseItem(itemId: String, price: Int, onBought: () -> Unit = {}) {
        viewModelScope.launch {
            repository.purchaseCosmetic(itemId, price)
                .onSuccess { onBought() }
                .onFailure { _actionError.value = it.localizedMessage }
        }
    }

    fun awardMatchReward(coins: Int, won: Boolean) {
        viewModelScope.launch {
            repository.awardMatchReward(coins, won)
        }
    }

    private fun unwrapFirestoreMessage(error: Throwable, fallback: String): String {
        val fsError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (fsError == null && error is CancellationException) throw error
        val root = fsError ?: error
        Log.w(TAG, fallback, root)
        return root.message ?: fallback
    }

    private companion object {
        const val TAG = "OnlineSessionVM"
    }
}
