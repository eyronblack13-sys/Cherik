package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.CharacterLoadout
import com.example.model.CosmeticsCatalog
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "shadow_crew_prefs")

enum class AppLanguage(val code: String) {
    ENGLISH("en"),
    PERSIAN("fa");

    companion object {
        fun fromCode(code: String?): AppLanguage =
            entries.firstOrNull { it.code == code } ?: ENGLISH
    }
}

enum class GraphicsQuality(val key: String) {
    LOW("LOW"),
    MEDIUM("MEDIUM"),
    HIGH("HIGH");

    companion object {
        fun fromKey(key: String?): GraphicsQuality =
            entries.firstOrNull { it.key == key } ?: HIGH
    }
}

enum class TouchPadSize(val key: String, val scale: Float) {
    COMPACT("COMPACT", 0.85f),
    STANDARD("STANDARD", 1.0f),
    LARGE("LARGE", 1.2f);

    companion object {
        fun fromKey(key: String?): TouchPadSize =
            entries.firstOrNull { it.key == key } ?: STANDARD
    }
}

data class ShadowCrewSettings(
    val language: AppLanguage = AppLanguage.ENGLISH,
    val graphicsQuality: GraphicsQuality = GraphicsQuality.HIGH,
    val musicVolume: Float = 0.45f,
    val sfxVolume: Float = 0.8f,
    val joystickSensitivity: Float = 1.0f,
    val touchPadSize: TouchPadSize = TouchPadSize.STANDARD,
    val matchDurationSec: Int = 300,
    val impostorCount: Int = 1,
    val votingDurationSec: Int = 45,
    val lastActiveRoomId: String = "",
    val offlinePlayerName: String = "Commander",
    val offlineCoins: Int = 300,
    val offlineLoadout: CharacterLoadout = CharacterLoadout(),
    val offlineOwnedItems: Set<String> = CosmeticsCatalog.defaultOwnedIds.toSet()
)

class GamePreferencesRepository(private val context: Context) {

    private object Keys {
        val LANGUAGE = stringPreferencesKey("language_code")
        val GRAPHICS = stringPreferencesKey("graphics_quality")
        val MUSIC_VOL = floatPreferencesKey("music_volume")
        val SFX_VOL = floatPreferencesKey("sfx_volume")
        val SENSITIVITY = floatPreferencesKey("joystick_sensitivity")
        val TOUCH_SIZE = stringPreferencesKey("touch_pad_size")
        val MATCH_DURATION = intPreferencesKey("match_duration_sec")
        val IMPOSTOR_COUNT = intPreferencesKey("impostor_count")
        val VOTING_DURATION = intPreferencesKey("voting_duration_sec")
        val LAST_ROOM_ID = stringPreferencesKey("last_active_room_id")
        val OFFLINE_NAME = stringPreferencesKey("offline_player_name")
        val OFFLINE_COINS = intPreferencesKey("offline_coins")
        val PRESET_ID = stringPreferencesKey("offline_preset_id")
        val COLOR_ID = stringPreferencesKey("offline_color_id")
        val HAT_ID = stringPreferencesKey("offline_hat_id")
        val COSTUME_ID = stringPreferencesKey("offline_costume_id")
        val ACCESSORY_ID = stringPreferencesKey("offline_accessory_id")
        val SKIN_ID = stringPreferencesKey("offline_skin_id")
        val OWNED_ITEMS = stringSetPreferencesKey("offline_owned_items")
    }

    val settingsFlow: Flow<ShadowCrewSettings> = context.dataStore.data.map { prefs ->
        ShadowCrewSettings(
            language = AppLanguage.fromCode(prefs[Keys.LANGUAGE]),
            graphicsQuality = GraphicsQuality.fromKey(prefs[Keys.GRAPHICS]),
            musicVolume = prefs[Keys.MUSIC_VOL] ?: 0.45f,
            sfxVolume = prefs[Keys.SFX_VOL] ?: 0.8f,
            joystickSensitivity = prefs[Keys.SENSITIVITY] ?: 1.0f,
            touchPadSize = TouchPadSize.fromKey(prefs[Keys.TOUCH_SIZE]),
            matchDurationSec = (prefs[Keys.MATCH_DURATION] ?: 300).coerceIn(120, 900),
            impostorCount = (prefs[Keys.IMPOSTOR_COUNT] ?: 1).coerceIn(1, 3),
            votingDurationSec = (prefs[Keys.VOTING_DURATION] ?: 45).coerceIn(20, 120),
            lastActiveRoomId = prefs[Keys.LAST_ROOM_ID] ?: "",
            offlinePlayerName = prefs[Keys.OFFLINE_NAME] ?: "Commander",
            offlineCoins = prefs[Keys.OFFLINE_COINS] ?: 300,
            offlineLoadout = CharacterLoadout(
                presetId = prefs[Keys.PRESET_ID] ?: "preset_01",
                colorId = prefs[Keys.COLOR_ID] ?: "color_cyan",
                hatId = prefs[Keys.HAT_ID] ?: "hat_none",
                costumeId = prefs[Keys.COSTUME_ID] ?: "costume_suit",
                accessoryId = prefs[Keys.ACCESSORY_ID] ?: "acc_none",
                skinId = prefs[Keys.SKIN_ID] ?: "skin_classic"
            ),
            offlineOwnedItems = prefs[Keys.OWNED_ITEMS] ?: CosmeticsCatalog.defaultOwnedIds.toSet()
        )
    }

    suspend fun setLanguage(language: AppLanguage) {
        context.dataStore.edit { it[Keys.LANGUAGE] = language.code }
    }

    suspend fun updateAudioAndGraphics(
        graphicsQuality: GraphicsQuality? = null,
        musicVolume: Float? = null,
        sfxVolume: Float? = null,
        sensitivity: Float? = null,
        touchPadSize: TouchPadSize? = null
    ) {
        context.dataStore.edit { prefs ->
            graphicsQuality?.let { prefs[Keys.GRAPHICS] = it.key }
            musicVolume?.let { prefs[Keys.MUSIC_VOL] = it.coerceIn(0f, 1f) }
            sfxVolume?.let { prefs[Keys.SFX_VOL] = it.coerceIn(0f, 1f) }
            sensitivity?.let { prefs[Keys.SENSITIVITY] = it.coerceIn(0.6f, 1.8f) }
            touchPadSize?.let { prefs[Keys.TOUCH_SIZE] = it.key }
        }
    }

    suspend fun updateMatchDefaults(
        matchDurationSec: Int? = null,
        impostorCount: Int? = null,
        votingDurationSec: Int? = null
    ) {
        context.dataStore.edit { prefs ->
            matchDurationSec?.let { prefs[Keys.MATCH_DURATION] = it.coerceIn(120, 900) }
            impostorCount?.let { prefs[Keys.IMPOSTOR_COUNT] = it.coerceIn(1, 3) }
            votingDurationSec?.let { prefs[Keys.VOTING_DURATION] = it.coerceIn(20, 120) }
        }
    }

    suspend fun setLastActiveRoomId(roomId: String) {
        context.dataStore.edit { it[Keys.LAST_ROOM_ID] = roomId }
    }

    suspend fun saveOfflineProfile(
        playerName: String,
        loadout: CharacterLoadout,
        coinsDelta: Int = 0,
        newlyOwnedId: String? = null
    ) {
        context.dataStore.edit { prefs ->
            val cleanName = playerName.trim().take(30).ifEmpty { "Commander" }
            prefs[Keys.OFFLINE_NAME] = cleanName
            prefs[Keys.PRESET_ID] = loadout.presetId
            prefs[Keys.COLOR_ID] = loadout.colorId
            prefs[Keys.HAT_ID] = loadout.hatId
            prefs[Keys.COSTUME_ID] = loadout.costumeId
            prefs[Keys.ACCESSORY_ID] = loadout.accessoryId
            prefs[Keys.SKIN_ID] = loadout.skinId
            if (coinsDelta != 0) {
                val cur = prefs[Keys.OFFLINE_COINS] ?: 300
                prefs[Keys.OFFLINE_COINS] = (cur + coinsDelta).coerceAtLeast(0)
            }
            if (newlyOwnedId != null) {
                val owned = (prefs[Keys.OWNED_ITEMS] ?: CosmeticsCatalog.defaultOwnedIds.toSet()).toMutableSet()
                owned.add(newlyOwnedId)
                prefs[Keys.OWNED_ITEMS] = owned
            }
        }
    }
}
