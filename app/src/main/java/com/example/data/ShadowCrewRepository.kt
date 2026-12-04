package com.example.data

import android.content.Context
import com.example.R
import com.example.model.CharacterLoadout
import com.example.model.CosmeticsCatalog
import com.example.model.EliminatedBodyDoc
import com.example.model.GameMapId
import com.example.model.GameMapsCatalog
import com.example.model.GameRoomDoc
import com.example.model.MeetingChatMessageDoc
import com.example.model.PlayerRole
import com.example.model.RoomPlayerDoc
import com.example.model.RoomStatus
import com.example.model.SabotageType
import com.example.model.UserProfileDoc
import com.example.model.WinnerTeam
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import kotlin.random.Random

class ShadowCrewRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUserId(): String =
        auth.currentUser?.uid ?: throw IllegalStateException("Google Sign-In required.")

    // --- User Profile & Cosmetics ---

    suspend fun ensureUserProfile(defaultName: String): Result<UserProfileDoc> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val path = "users/$uid"
        return try {
            val docRef = db.collection("users").document(uid)
            val snap = docRef.get().await()
            if (snap.exists()) {
                val existing = snap.toObject(UserProfileDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    ?: UserProfileDoc(userId = uid)
                Result.success(existing)
            } else {
                val safeName = defaultName.trim().take(30).ifEmpty { "Commander" }
                val payload = mapOf(
                    "userId" to uid,
                    "displayName" to safeName,
                    "coins" to 300L,
                    "gamesPlayed" to 0L,
                    "wins" to 0L,
                    "selectedPresetId" to "preset_01",
                    "selectedColorId" to "color_cyan",
                    "selectedHatId" to "hat_none",
                    "selectedCostumeId" to "costume_suit",
                    "selectedAccessoryId" to "acc_none",
                    "selectedSkinId" to "skin_classic",
                    "ownedItems" to CosmeticsCatalog.defaultOwnedIds,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                docRef.set(payload).await()
                val created = docRef.get().await().toObject(UserProfileDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    ?: UserProfileDoc(userId = uid, displayName = safeName)
                Result.success(created)
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    fun observeUserProfile(uid: String): Flow<UserProfileDoc?> = flow {
        require(uid.isNotBlank())
        val path = "users/$uid"
        emitAll(
            db.collection("users").document(uid)
                .snapshots()
                .map { it.toObject(UserProfileDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .catch { error ->
                    val fsErr = generateSequence(error) { it.cause }.filterIsInstance<FirebaseFirestoreException>().firstOrNull()
                    if (fsErr == null && error is CancellationException) throw error
                    if (auth.currentUser?.uid == uid) {
                        handleFirestoreError(fsErr ?: error, OperationType.GET, path)
                    }
                    throw error
                }
        )
    }

    suspend fun saveProfileLoadout(displayName: String, loadout: CharacterLoadout): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val path = "users/$uid"
        return try {
            val cleanName = displayName.trim().take(30).ifEmpty { "Commander" }
            db.collection("users").document(uid).update(
                mapOf(
                    "displayName" to cleanName,
                    "selectedPresetId" to loadout.presetId,
                    "selectedColorId" to loadout.colorId,
                    "selectedHatId" to loadout.hatId,
                    "selectedCostumeId" to loadout.costumeId,
                    "selectedAccessoryId" to loadout.accessoryId,
                    "selectedSkinId" to loadout.skinId,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun purchaseCosmetic(itemId: String, price: Int): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val path = "users/$uid"
        return try {
            val docRef = db.collection("users").document(uid)
            db.runTransaction { tx ->
                val snap = tx.get(docRef)
                val profile = snap.toObject(UserProfileDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    ?: throw IllegalStateException("Profile not found")
                if (itemId in profile.ownedItems) return@runTransaction
                if (profile.coins < price) throw IllegalStateException("Insufficient credits")
                val updatedOwned = (profile.ownedItems + itemId).distinct().take(100)
                tx.update(
                    docRef,
                    mapOf(
                        "coins" to (profile.coins - price).coerceAtLeast(0L),
                        "ownedItems" to updatedOwned,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }.await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun awardMatchReward(coinsEarned: Int, won: Boolean): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val path = "users/$uid"
        return try {
            val updates = mutableMapOf<String, Any>(
                "gamesPlayed" to FieldValue.increment(1L),
                "coins" to FieldValue.increment(coinsEarned.toLong().coerceAtLeast(0L)),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (won) updates["wins"] = FieldValue.increment(1L)
            db.collection("users").document(uid).update(updates).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    // --- Multiplayer Lobby & Reconnection ---

    fun observePublicRooms(): Flow<List<GameRoomDoc>> = flow {
        requireUserId()
        emitAll(
            db.collection("rooms")
                .whereEqualTo("publicRoom", true)
                .snapshots()
                .map { snap ->
                    snap.toObjects(GameRoomDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .filter { it.status == RoomStatus.LOBBY.key && it.memberUids.size < it.maxPlayers }
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .catch { error ->
                    val fsErr = generateSequence(error) { it.cause }.filterIsInstance<FirebaseFirestoreException>().firstOrNull()
                    if (fsErr == null && error is CancellationException) throw error
                    handleFirestoreError(fsErr ?: error, OperationType.LIST, "rooms")
                    throw error
                }
        )
    }

    fun observeMyActiveRooms(uid: String): Flow<List<GameRoomDoc>> = flow {
        require(uid.isNotBlank())
        emitAll(
            db.collection("rooms")
                .whereArrayContains("memberUids", uid)
                .snapshots()
                .map { snap ->
                    snap.toObjects(GameRoomDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .filter { it.status != RoomStatus.FINISHED.key }
                }
                .catch { error ->
                    val fsErr = generateSequence(error) { it.cause }.filterIsInstance<FirebaseFirestoreException>().firstOrNull()
                    if (fsErr == null && error is CancellationException) throw error
                    if (auth.currentUser?.uid == uid) {
                        handleFirestoreError(fsErr ?: error, OperationType.LIST, "rooms")
                    }
                    throw error
                }
        )
    }

    fun observeRoom(roomId: String): Flow<GameRoomDoc?> = flow {
        requireUserId()
        val path = "rooms/$roomId"
        emitAll(
            db.collection("rooms").document(roomId)
                .snapshots()
                .map { it.toObject(GameRoomDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .catch { error ->
                    val fsErr = generateSequence(error) { it.cause }.filterIsInstance<FirebaseFirestoreException>().firstOrNull()
                    if (fsErr == null && error is CancellationException) throw error
                    handleFirestoreError(fsErr ?: error, OperationType.GET, path)
                    throw error
                }
        )
    }

    fun observeRoomPlayers(roomId: String, uid: String): Flow<List<RoomPlayerDoc>> = flow {
        require(uid.isNotBlank())
        val path = "rooms/$roomId/players"
        emitAll(
            db.collection("rooms").document(roomId).collection("players")
                .whereArrayContains("memberUids", uid)
                .snapshots()
                .map { snap ->
                    snap.toObjects(RoomPlayerDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedBy { it.createdAt?.seconds ?: 0L }
                }
                .catch { error ->
                    val fsErr = generateSequence(error) { it.cause }.filterIsInstance<FirebaseFirestoreException>().firstOrNull()
                    if (fsErr == null && error is CancellationException) throw error
                    if (auth.currentUser?.uid == uid) {
                        handleFirestoreError(fsErr ?: error, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observeRoomBodies(roomId: String, uid: String): Flow<List<EliminatedBodyDoc>> = flow {
        require(uid.isNotBlank())
        val path = "rooms/$roomId/bodies"
        emitAll(
            db.collection("rooms").document(roomId).collection("bodies")
                .whereArrayContains("memberUids", uid)
                .snapshots()
                .map { snap -> snap.toObjects(EliminatedBodyDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .catch { error ->
                    val fsErr = generateSequence(error) { it.cause }.filterIsInstance<FirebaseFirestoreException>().firstOrNull()
                    if (fsErr == null && error is CancellationException) throw error
                    if (auth.currentUser?.uid == uid) {
                        handleFirestoreError(fsErr ?: error, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observeRoomMessages(roomId: String, uid: String): Flow<List<MeetingChatMessageDoc>> = flow {
        require(uid.isNotBlank())
        val path = "rooms/$roomId/messages"
        emitAll(
            db.collection("rooms").document(roomId).collection("messages")
                .whereArrayContains("memberUids", uid)
                .snapshots()
                .map { snap ->
                    snap.toObjects(MeetingChatMessageDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedBy { it.createdAt?.toDate()?.time ?: 0L }
                }
                .catch { error ->
                    val fsErr = generateSequence(error) { it.cause }.filterIsInstance<FirebaseFirestoreException>().firstOrNull()
                    if (fsErr == null && error is CancellationException) throw error
                    if (auth.currentUser?.uid == uid) {
                        handleFirestoreError(fsErr ?: error, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun createRoom(
        roomName: String,
        publicRoom: Boolean,
        mapId: GameMapId,
        maxPlayers: Int,
        impostorCount: Int,
        matchDurationSec: Int,
        votingDurationSec: Int,
        profile: UserProfileDoc
    ): Result<String> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val code = generateRoomCode()
        val roomId = "room_$code"
        val path = "rooms/$roomId"
        return try {
            val cleanRoomName = roomName.trim().take(40).ifEmpty { "Shadow Crew" }
            val mapDef = GameMapsCatalog.byId(mapId)
            val batch = db.batch()
            val roomRef = db.collection("rooms").document(roomId)
            val playerRef = roomRef.collection("players").document(uid)

            batch.set(
                roomRef,
                mapOf(
                    "roomCode" to code,
                    "roomName" to cleanRoomName,
                    "hostUid" to uid,
                    "publicRoom" to publicRoom,
                    "status" to RoomStatus.LOBBY.key,
                    "mapId" to mapId.key,
                    "maxPlayers" to maxPlayers.coerceIn(4, 15).toLong(),
                    "impostorCount" to impostorCount.coerceIn(1, 3).toLong(),
                    "matchDurationSec" to matchDurationSec.coerceIn(120, 900).toLong(),
                    "votingDurationSec" to votingDurationSec.coerceIn(20, 120).toLong(),
                    "memberUids" to listOf(uid),
                    "activeSabotage" to SabotageType.NONE.key,
                    "sabotageDeadlineMs" to 0L,
                    "meetingCallerUid" to "",
                    "meetingReason" to "NONE",
                    "meetingEndsAtMs" to 0L,
                    "ejectedUid" to "",
                    "winnerTeam" to WinnerTeam.NONE.key,
                    "tasksCompletedTotal" to 0L,
                    "tasksRequiredTotal" to 0L,
                    "matchStartedAtMs" to 0L,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.set(
                playerRef,
                buildPlayerCreatePayload(
                    uid = uid,
                    memberUids = listOf(uid),
                    profile = profile,
                    spawnX = mapDef.spawnX.toDouble(),
                    spawnY = mapDef.spawnY.toDouble()
                )
            )
            batch.commit().await()
            Result.success(roomId)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun joinRoomByCode(rawCode: String, profile: UserProfileDoc): Result<String> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val cleanCode = rawCode.trim().uppercase().replace("ROOM_", "").filter { it.isLetterOrDigit() }
        if (cleanCode.length !in 4..8) {
            return Result.failure(IllegalArgumentException("Invalid room code"))
        }
        val roomId = "room_$cleanCode"
        val path = "rooms/$roomId"
        return try {
            val roomRef = db.collection("rooms").document(roomId)
            val snap = roomRef.get().await()
            if (!snap.exists()) {
                return Result.failure(IllegalStateException("Room not found"))
            }
            val room = snap.toObject(GameRoomDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                ?: return Result.failure(IllegalStateException("Room unavailable"))

            if (uid in room.memberUids) {
                return Result.success(roomId)
            }
            if (room.status != RoomStatus.LOBBY.key) {
                return Result.failure(IllegalStateException("Match already in progress"))
            }
            if (room.memberUids.size >= room.maxPlayers) {
                return Result.failure(IllegalStateException("Room is full"))
            }

            val updatedMembers = (room.memberUids + uid).distinct()
            val mapDef = GameMapsCatalog.byId(GameMapId.fromKey(room.mapId))
            val batch = db.batch()
            batch.update(
                roomRef,
                mapOf(
                    "memberUids" to updatedMembers,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.set(
                roomRef.collection("players").document(uid),
                buildPlayerCreatePayload(
                    uid = uid,
                    memberUids = updatedMembers,
                    profile = profile,
                    spawnX = mapDef.spawnX.toDouble(),
                    spawnY = mapDef.spawnY.toDouble()
                )
            )
            // Synchronize memberUids across existing lobby players (at most 14) so list rules stay fast & flat
            for (existingUid in room.memberUids) {
                batch.update(
                    roomRef.collection("players").document(existingUid),
                    mapOf(
                        "memberUids" to updatedMembers,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }
            batch.commit().await()
            Result.success(roomId)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun quickPublicMatch(profile: UserProfileDoc, defaultSettings: ShadowCrewSettings): Result<String> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        return try {
            val snap = db.collection("rooms")
                .whereEqualTo("publicRoom", true)
                .get()
                .await()
            val candidate = snap.toObjects(GameRoomDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                .firstOrNull {
                    it.status == RoomStatus.LOBBY.key &&
                        it.memberUids.size < it.maxPlayers &&
                        uid !in it.memberUids
                }
            if (candidate != null) {
                joinRoomByCode(candidate.roomCode, profile)
            } else {
                createRoom(
                    roomName = "${profile.displayName}'s Crew".take(40),
                    publicRoom = true,
                    mapId = GameMapId.SPACE_STATION,
                    maxPlayers = 10,
                    impostorCount = defaultSettings.impostorCount,
                    matchDurationSec = defaultSettings.matchDurationSec,
                    votingDurationSec = defaultSettings.votingDurationSec,
                    profile = profile
                )
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.LIST, "rooms")
            Result.failure(e)
        }
    }

    suspend fun leaveRoom(roomId: String): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val path = "rooms/$roomId"
        return try {
            val roomRef = db.collection("rooms").document(roomId)
            val snap = roomRef.get().await()
            val room = snap.toObject(GameRoomDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                ?: return Result.success(Unit)
            val remaining = room.memberUids.filter { it != uid }
            if (remaining.isEmpty()) {
                if (room.hostUid == uid) {
                    roomRef.collection("players").document(uid).delete().await()
                    roomRef.delete().await()
                }
            } else {
                val nextHost = if (room.hostUid == uid) remaining.first() else room.hostUid
                val batch = db.batch()
                batch.update(
                    roomRef,
                    mapOf(
                        "memberUids" to remaining,
                        "hostUid" to nextHost,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                batch.delete(roomRef.collection("players").document(uid))
                for (otherUid in remaining) {
                    batch.update(
                        roomRef.collection("players").document(otherUid),
                        mapOf(
                            "memberUids" to remaining,
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                }
                batch.commit().await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateLobbySettings(
        roomId: String,
        mapId: GameMapId,
        publicRoom: Boolean,
        maxPlayers: Int,
        impostorCount: Int
    ): Result<Unit> {
        requireUserId()
        val path = "rooms/$roomId"
        return try {
            db.collection("rooms").document(roomId).update(
                mapOf(
                    "mapId" to mapId.key,
                    "publicRoom" to publicRoom,
                    "maxPlayers" to maxPlayers.coerceIn(4, 15).toLong(),
                    "impostorCount" to impostorCount.coerceIn(1, 3).toLong(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun startMatch(room: GameRoomDoc, players: List<RoomPlayerDoc>): Result<Unit> {
        requireUserId()
        val path = "rooms/${room.id}"
        return try {
            val actualImpostors = room.impostorCount.toInt().coerceIn(1, (players.size / 3).coerceAtLeast(1))
            val shuffled = players.shuffled()
            val impostorUids = shuffled.take(actualImpostors).map { it.uid }.toSet()
            val tasksPerCrewmate = 5L
            val crewCount = (players.size - impostorUids.size).coerceAtLeast(1)
            val totalTasksRequired = crewCount * tasksPerCrewmate

            val roomRef = db.collection("rooms").document(room.id)
            val batch = db.batch()
            for (p in players) {
                val isImp = p.uid in impostorUids
                batch.update(
                    roomRef.collection("players").document(p.uid),
                    mapOf(
                        "role" to if (isImp) PlayerRole.IMPOSTOR.key else PlayerRole.CREWMATE.key,
                        "alive" to true,
                        "inVent" to false,
                        "tasksDone" to 0L,
                        "tasksTotal" to if (isImp) 0L else tasksPerCrewmate,
                        "votedForUid" to "",
                        "lastKillAtMs" to 0L,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }
            batch.update(
                roomRef,
                mapOf(
                    "status" to RoomStatus.PLAYING.key,
                    "tasksCompletedTotal" to 0L,
                    "tasksRequiredTotal" to totalTasksRequired,
                    "matchStartedAtMs" to System.currentTimeMillis(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    // --- Real-time Gameplay Actions ---

    suspend fun syncPlayerPosition(
        roomId: String,
        x: Double,
        y: Double,
        facingRight: Boolean,
        moving: Boolean,
        inVent: Boolean
    ): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val path = "rooms/$roomId/players/$uid"
        return try {
            db.document(path).update(
                mapOf(
                    "x" to x.coerceIn(0.0, 1.0),
                    "y" to y.coerceIn(0.0, 1.0),
                    "facingRight" to facingRight,
                    "moving" to moving,
                    "inVent" to inVent,
                    "lastActiveAtMs" to System.currentTimeMillis(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun completeTask(room: GameRoomDoc, player: RoomPlayerDoc): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val path = "rooms/${room.id}/players/$uid"
        return try {
            val nextDone = (player.tasksDone + 1L).coerceAtMost(player.tasksTotal)
            if (nextDone == player.tasksDone) return Result.success(Unit)
            val newTotal = room.tasksCompletedTotal + 1L
            val allDone = room.tasksRequiredTotal > 0L && newTotal >= room.tasksRequiredTotal

            val roomRef = db.collection("rooms").document(room.id)
            val batch = db.batch()
            batch.update(
                roomRef.collection("players").document(uid),
                mapOf(
                    "tasksDone" to nextDone,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            val roomUpdates = mutableMapOf<String, Any>(
                "tasksCompletedTotal" to FieldValue.increment(1L),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (allDone) {
                roomUpdates["status"] = RoomStatus.FINISHED.key
                roomUpdates["winnerTeam"] = WinnerTeam.CREWMATES.key
            }
            batch.update(roomRef, roomUpdates)
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun triggerSabotage(roomId: String, sabotageType: SabotageType): Result<Unit> {
        requireUserId()
        val path = "rooms/$roomId"
        return try {
            val deadline = if (sabotageType == SabotageType.REACTOR || sabotageType == SabotageType.OXYGEN) {
                System.currentTimeMillis() + 35_000L
            } else 0L
            db.collection("rooms").document(roomId).update(
                mapOf(
                    "activeSabotage" to sabotageType.key,
                    "sabotageDeadlineMs" to deadline,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun repairSabotage(roomId: String): Result<Unit> {
        requireUserId()
        val path = "rooms/$roomId"
        return try {
            db.collection("rooms").document(roomId).update(
                mapOf(
                    "activeSabotage" to SabotageType.NONE.key,
                    "sabotageDeadlineMs" to 0L,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun eliminatePlayer(
        room: GameRoomDoc,
        victim: RoomPlayerDoc,
        allPlayers: List<RoomPlayerDoc>
    ): Result<Unit> {
        val killerUid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val path = "rooms/${room.id}/players/${victim.uid}"
        return try {
            val roomRef = db.collection("rooms").document(room.id)
            val bodyRef = roomRef.collection("bodies").document()
            val batch = db.batch()
            val nowMs = System.currentTimeMillis()

            batch.update(
                roomRef.collection("players").document(victim.uid),
                mapOf(
                    "alive" to false,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.update(
                roomRef.collection("players").document(killerUid),
                mapOf(
                    "lastKillAtMs" to nowMs,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.set(
                bodyRef,
                mapOf(
                    "victimUid" to victim.uid,
                    "killerUid" to killerUid,
                    "memberUids" to room.memberUids,
                    "colorId" to victim.colorId,
                    "x" to victim.x.coerceIn(0.0, 1.0),
                    "y" to victim.y.coerceIn(0.0, 1.0),
                    "reported" to false,
                    "createdAt" to FieldValue.serverTimestamp()
                )
            )

            // Check Impostor win condition after elimination
            val aliveCrewAfter = allPlayers.count { it.alive && it.uid != victim.uid && it.role == PlayerRole.CREWMATE.key }
            val aliveImps = allPlayers.count { it.alive && it.role == PlayerRole.IMPOSTOR.key }
            if (aliveImps >= aliveCrewAfter) {
                batch.update(
                    roomRef,
                    mapOf(
                        "status" to RoomStatus.FINISHED.key,
                        "winnerTeam" to WinnerTeam.IMPOSTORS.key,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun startMeeting(
        room: GameRoomDoc,
        players: List<RoomPlayerDoc>,
        reason: String,
        bodyId: String? = null
    ): Result<Unit> {
        val callerUid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val path = "rooms/${room.id}"
        return try {
            val roomRef = db.collection("rooms").document(room.id)
            val batch = db.batch()
            for (p in players) {
                batch.update(
                    roomRef.collection("players").document(p.uid),
                    mapOf(
                        "votedForUid" to "",
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }
            if (!bodyId.isNullOrBlank()) {
                batch.update(
                    roomRef.collection("bodies").document(bodyId),
                    mapOf("reported" to true)
                )
            }
            batch.update(
                roomRef,
                mapOf(
                    "status" to RoomStatus.MEETING.key,
                    "activeSabotage" to SabotageType.NONE.key,
                    "sabotageDeadlineMs" to 0L,
                    "meetingCallerUid" to callerUid,
                    "meetingReason" to reason,
                    "meetingEndsAtMs" to (System.currentTimeMillis() + room.votingDurationSec * 1000L),
                    "ejectedUid" to "",
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun sendMeetingMessage(
        room: GameRoomDoc,
        senderName: String,
        senderColorId: String,
        text: String
    ): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val trimmed = text.trim().take(300)
        if (trimmed.isEmpty()) return Result.success(Unit)
        val path = "rooms/${room.id}/messages"
        return try {
            db.collection("rooms").document(room.id).collection("messages").add(
                mapOf(
                    "senderUid" to uid,
                    "memberUids" to room.memberUids,
                    "senderName" to senderName.trim().take(30).ifEmpty { "Player" },
                    "senderColorId" to senderColorId,
                    "text" to trimmed,
                    "createdAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun castVote(roomId: String, targetUidOrSkip: String): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val path = "rooms/$roomId/players/$uid"
        return try {
            db.document(path).update(
                mapOf(
                    "votedForUid" to targetUidOrSkip.take(128),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun resolveMeeting(room: GameRoomDoc, players: List<RoomPlayerDoc>): Result<Unit> {
        requireUserId()
        val path = "rooms/${room.id}"
        return try {
            val alivePlayers = players.filter { it.alive }
            val counts = alivePlayers
                .map { it.votedForUid }
                .filter { it.isNotBlank() }
                .groupingBy { it }
                .eachCount()

            val maxVotes = counts.values.maxOrNull() ?: 0
            val topTargets = counts.filterValues { it == maxVotes }.keys
            val ejectedUid = if (maxVotes > 0 && topTargets.size == 1 && topTargets.first() != "SKIP") {
                topTargets.first()
            } else {
                ""
            }

            val roomRef = db.collection("rooms").document(room.id)
            val batch = db.batch()
            if (ejectedUid.isNotBlank()) {
                batch.update(
                    roomRef.collection("players").document(ejectedUid),
                    mapOf(
                        "alive" to false,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }
            for (p in players) {
                if (p.votedForUid.isNotEmpty()) {
                    batch.update(
                        roomRef.collection("players").document(p.uid),
                        mapOf(
                            "votedForUid" to "",
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                }
            }

            val aliveAfter = alivePlayers.filter { it.uid != ejectedUid }
            val impsLeft = aliveAfter.count { it.role == PlayerRole.IMPOSTOR.key }
            val crewLeft = aliveAfter.count { it.role == PlayerRole.CREWMATE.key }

            val nextStatus: String
            val winnerTeam: String
            when {
                impsLeft == 0 -> {
                    nextStatus = RoomStatus.FINISHED.key
                    winnerTeam = WinnerTeam.CREWMATES.key
                }
                impsLeft >= crewLeft -> {
                    nextStatus = RoomStatus.FINISHED.key
                    winnerTeam = WinnerTeam.IMPOSTORS.key
                }
                else -> {
                    nextStatus = RoomStatus.PLAYING.key
                    winnerTeam = WinnerTeam.NONE.key
                }
            }

            batch.update(
                roomRef,
                mapOf(
                    "status" to nextStatus,
                    "ejectedUid" to ejectedUid,
                    "winnerTeam" to winnerTeam,
                    "meetingReason" to "NONE",
                    "meetingCallerUid" to "",
                    "meetingEndsAtMs" to 0L,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun finishMatchByTimeoutOrSabotage(roomId: String, winnerTeam: WinnerTeam): Result<Unit> {
        requireUserId()
        val path = "rooms/$roomId"
        return try {
            db.collection("rooms").document(roomId).update(
                mapOf(
                    "status" to RoomStatus.FINISHED.key,
                    "winnerTeam" to winnerTeam.key,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    private fun buildPlayerCreatePayload(
        uid: String,
        memberUids: List<String>,
        profile: UserProfileDoc,
        spawnX: Double,
        spawnY: Double
    ): Map<String, Any> = mapOf(
        "uid" to uid,
        "memberUids" to memberUids,
        "displayName" to profile.displayName.trim().take(30).ifEmpty { "Player" },
        "colorId" to profile.selectedColorId,
        "hatId" to profile.selectedHatId,
        "costumeId" to profile.selectedCostumeId,
        "accessoryId" to profile.selectedAccessoryId,
        "skinId" to profile.selectedSkinId,
        "x" to spawnX,
        "y" to spawnY,
        "facingRight" to true,
        "moving" to false,
        "role" to PlayerRole.CREWMATE.key,
        "alive" to true,
        "inVent" to false,
        "tasksDone" to 0L,
        "tasksTotal" to 5L,
        "votedForUid" to "",
        "lastKillAtMs" to 0L,
        "lastActiveAtMs" to System.currentTimeMillis(),
        "createdAt" to FieldValue.serverTimestamp(),
        "updatedAt" to FieldValue.serverTimestamp()
    )

    private fun generateRoomCode(): String {
        val chars = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789"
        return buildString {
            append("SC")
            repeat(4) { append(chars[Random.nextInt(chars.length)]) }
        }
    }
}
