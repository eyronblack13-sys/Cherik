package com.example.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

enum class RoomStatus(val key: String) {
    LOBBY("LOBBY"),
    PLAYING("PLAYING"),
    MEETING("MEETING"),
    FINISHED("FINISHED");

    companion object {
        fun fromKey(key: String?): RoomStatus =
            entries.firstOrNull { it.key == key } ?: LOBBY
    }
}

enum class PlayerRole(val key: String) {
    CREWMATE("CREWMATE"),
    IMPOSTOR("IMPOSTOR");

    companion object {
        fun fromKey(key: String?): PlayerRole =
            entries.firstOrNull { it.key == key } ?: CREWMATE
    }
}

enum class WinnerTeam(val key: String) {
    NONE("NONE"),
    CREWMATES("CREWMATES"),
    IMPOSTORS("IMPOSTORS");

    companion object {
        fun fromKey(key: String?): WinnerTeam =
            entries.firstOrNull { it.key == key } ?: NONE
    }
}

@Keep
@IgnoreExtraProperties
data class UserProfileDoc(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "Commander",
    val coins: Long = 300L,
    val gamesPlayed: Long = 0L,
    val wins: Long = 0L,
    val selectedPresetId: String = "preset_01",
    val selectedColorId: String = "color_cyan",
    val selectedHatId: String = "hat_none",
    val selectedCostumeId: String = "costume_suit",
    val selectedAccessoryId: String = "acc_none",
    val selectedSkinId: String = "skin_classic",
    val ownedItems: List<String> = CosmeticsCatalog.defaultOwnedIds,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun toLoadout(): CharacterLoadout = CharacterLoadout(
        presetId = selectedPresetId,
        colorId = selectedColorId,
        hatId = selectedHatId,
        costumeId = selectedCostumeId,
        accessoryId = selectedAccessoryId,
        skinId = selectedSkinId
    )
}

@Keep
@IgnoreExtraProperties
data class GameRoomDoc(
    @DocumentId val id: String = "",
    val roomCode: String = "",
    val roomName: String = "",
    val hostUid: String = "",
    val publicRoom: Boolean = true,
    val status: String = "LOBBY",
    val mapId: String = "SPACE_STATION",
    val maxPlayers: Long = 10L,
    val impostorCount: Long = 1L,
    val matchDurationSec: Long = 300L,
    val votingDurationSec: Long = 45L,
    val memberUids: List<String> = emptyList(),
    val activeSabotage: String = "NONE",
    val sabotageDeadlineMs: Long = 0L,
    val meetingCallerUid: String = "",
    val meetingReason: String = "NONE",
    val meetingEndsAtMs: Long = 0L,
    val ejectedUid: String = "",
    val winnerTeam: String = "NONE",
    val tasksCompletedTotal: Long = 0L,
    val tasksRequiredTotal: Long = 0L,
    val matchStartedAtMs: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class RoomPlayerDoc(
    @DocumentId val id: String = "",
    val uid: String = "",
    val memberUids: List<String> = emptyList(),
    val displayName: String = "",
    val colorId: String = "color_cyan",
    val hatId: String = "hat_none",
    val costumeId: String = "costume_suit",
    val accessoryId: String = "acc_none",
    val skinId: String = "skin_classic",
    val x: Double = 0.5,
    val y: Double = 0.5,
    val facingRight: Boolean = true,
    val moving: Boolean = false,
    val role: String = "CREWMATE",
    val alive: Boolean = true,
    val inVent: Boolean = false,
    val tasksDone: Long = 0L,
    val tasksTotal: Long = 5L,
    val votedForUid: String = "",
    val lastKillAtMs: Long = 0L,
    val lastActiveAtMs: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class EliminatedBodyDoc(
    @DocumentId val id: String = "",
    val victimUid: String = "",
    val killerUid: String = "",
    val memberUids: List<String> = emptyList(),
    val colorId: String = "color_cyan",
    val x: Double = 0.5,
    val y: Double = 0.5,
    val reported: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class MeetingChatMessageDoc(
    @DocumentId val id: String = "",
    val senderUid: String = "",
    val memberUids: List<String> = emptyList(),
    val senderName: String = "",
    val senderColorId: String = "color_cyan",
    val text: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
)
