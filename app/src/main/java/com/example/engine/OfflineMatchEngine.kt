package com.example.engine

import androidx.compose.ui.geometry.Offset
import com.example.data.AppLanguage
import com.example.model.CharacterLoadout
import com.example.model.CosmeticsCatalog
import com.example.model.EliminatedBodyDoc
import com.example.model.GameMapDefinition
import com.example.model.GameMapId
import com.example.model.GameMapsCatalog
import com.example.model.GameRoomDoc
import com.example.model.MeetingChatMessageDoc
import com.example.model.PlayerRole
import com.example.model.RoomPlayerDoc
import com.example.model.RoomStatus
import com.example.model.SabotageType
import com.example.model.WinnerTeam
import com.google.firebase.Timestamp
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlin.math.hypot
import kotlin.random.Random

enum class BotDifficulty(val key: String) {
    EASY("EASY"),
    NORMAL("NORMAL"),
    HARD("HARD")
}

enum class PracticeRolePref {
    RANDOM,
    CREWMATE,
    IMPOSTOR
}

data class OfflineMatchState(
    val room: GameRoomDoc,
    val players: List<RoomPlayerDoc>,
    val bodies: List<EliminatedBodyDoc>,
    val messages: List<MeetingChatMessageDoc>,
    val completedTaskIds: Set<String> = emptySet(),
    val assignedTaskIds: List<String> = emptyList()
)

class OfflineMatchEngine(
    private val localUid: String,
    private val playerName: String,
    private val loadout: CharacterLoadout,
    private val mapId: GameMapId,
    private val totalPlayers: Int,
    private val impostorCount: Int,
    private val difficulty: BotDifficulty,
    private val rolePref: PracticeRolePref,
    private val matchDurationSec: Int,
    private val votingDurationSec: Int,
    private val language: AppLanguage
) {
    private val mapDef: GameMapDefinition = GameMapsCatalog.byId(mapId)
    private val rng = Random(System.currentTimeMillis())

    private val botWaypoints = mutableMapOf<String, Offset>()
    private val botKillCooldown = mutableMapOf<String, Float>()
    private val botTaskTimer = mutableMapOf<String, Float>()
    private var botSabotageCooldown = 14f
    private var meetingChatPosted = false
    private var meetingBotsVoted = false

    private val _state = MutableStateFlow(createInitialState())
    val state: StateFlow<OfflineMatchState> = _state.asStateFlow()

    private fun createInitialState(): OfflineMatchState {
        val count = totalPlayers.coerceIn(4, 15)
        val clampedImps = impostorCount.coerceIn(1, (count / 3).coerceAtLeast(1))
        val presets = CosmeticsCatalog.presets.shuffled(rng)

        val players = mutableListOf<RoomPlayerDoc>()
        val allRoles = MutableList(count) { PlayerRole.CREWMATE.key }
        when (rolePref) {
            PracticeRolePref.CREWMATE -> {
                val impIndices = (1 until count).shuffled(rng).take(clampedImps)
                impIndices.forEach { allRoles[it] = PlayerRole.IMPOSTOR.key }
            }
            PracticeRolePref.IMPOSTOR -> {
                allRoles[0] = PlayerRole.IMPOSTOR.key
                val extra = (1 until count).shuffled(rng).take((clampedImps - 1).coerceAtLeast(0))
                extra.forEach { allRoles[it] = PlayerRole.IMPOSTOR.key }
            }
            PracticeRolePref.RANDOM -> {
                val impIndices = (0 until count).shuffled(rng).take(clampedImps)
                impIndices.forEach { allRoles[it] = PlayerRole.IMPOSTOR.key }
            }
        }

        val tasksPerCrew = 5
        val crewCount = allRoles.count { it == PlayerRole.CREWMATE.key }.coerceAtLeast(1)

        // Human player at index 0
        players.add(
            RoomPlayerDoc(
                id = localUid,
                uid = localUid,
                memberUids = emptyList(),
                displayName = playerName.ifBlank { if (language == AppLanguage.PERSIAN) "فرمانده" else "Commander" },
                colorId = loadout.colorId,
                hatId = loadout.hatId,
                costumeId = loadout.costumeId,
                accessoryId = loadout.accessoryId,
                skinId = loadout.skinId,
                x = mapDef.spawnX.toDouble(),
                y = mapDef.spawnY.toDouble(),
                facingRight = true,
                moving = false,
                role = allRoles[0],
                alive = true,
                inVent = false,
                tasksDone = 0L,
                tasksTotal = if (allRoles[0] == PlayerRole.IMPOSTOR.key) 0L else tasksPerCrew.toLong()
            )
        )

        val usedColors = mutableSetOf(loadout.colorId)
        val allColors = CosmeticsCatalog.colors.map { it.id }

        for (i in 1 until count) {
            val botUid = "bot_$i"
            val preset = presets[i % presets.size]
            val botColor = allColors.firstOrNull { it !in usedColors } ?: preset.colorId
            usedColors.add(botColor)
            val botName = if (language == AppLanguage.PERSIAN) preset.nameFa else preset.nameEn
            val angleOffset = (i.toFloat() / count) * 0.05f
            players.add(
                RoomPlayerDoc(
                    id = botUid,
                    uid = botUid,
                    displayName = botName,
                    colorId = botColor,
                    hatId = preset.hatId,
                    costumeId = preset.costumeId,
                    accessoryId = preset.accessoryId,
                    skinId = preset.skinId,
                    x = (mapDef.spawnX + (rng.nextFloat() - 0.5f) * 0.08f + angleOffset * 0.1f).coerceIn(0.1f, 0.9f).toDouble(),
                    y = (mapDef.spawnY + (rng.nextFloat() - 0.5f) * 0.08f).coerceIn(0.1f, 0.9f).toDouble(),
                    role = allRoles[i],
                    alive = true,
                    tasksDone = 0L,
                    tasksTotal = if (allRoles[i] == PlayerRole.IMPOSTOR.key) 0L else tasksPerCrew.toLong()
                )
            )
            botKillCooldown[botUid] = when (difficulty) {
                BotDifficulty.EASY -> 24f
                BotDifficulty.NORMAL -> 16f
                BotDifficulty.HARD -> 11f
            }
            botTaskTimer[botUid] = 4f + rng.nextFloat() * 5f
        }

        val assignedTasks = mapDef.tasks.shuffled(rng).take(tasksPerCrew).map { it.id }

        val room = GameRoomDoc(
            id = "offline_practice",
            roomCode = "AI-SIM",
            roomName = if (language == AppLanguage.PERSIAN) "تمرین آفلاین" else "Offline Practice",
            hostUid = localUid,
            publicRoom = false,
            status = RoomStatus.PLAYING.key,
            mapId = mapDef.id.key,
            maxPlayers = count.toLong(),
            impostorCount = clampedImps.toLong(),
            matchDurationSec = matchDurationSec.toLong(),
            votingDurationSec = votingDurationSec.toLong(),
            memberUids = players.map { it.uid },
            tasksCompletedTotal = 0L,
            tasksRequiredTotal = (crewCount * tasksPerCrew).toLong(),
            matchStartedAtMs = System.currentTimeMillis()
        )

        return OfflineMatchState(
            room = room,
            players = players,
            bodies = emptyList(),
            messages = emptyList(),
            assignedTaskIds = assignedTasks
        )
    }

    fun stepSimulation(dt: Float) {
        val cur = _state.value
        val room = cur.room
        if (room.status == RoomStatus.FINISHED.key) return

        // Check active critical sabotage deadline
        if (room.status == RoomStatus.PLAYING.key &&
            (room.activeSabotage == SabotageType.REACTOR.key || room.activeSabotage == SabotageType.OXYGEN.key) &&
            room.sabotageDeadlineMs > 0L &&
            System.currentTimeMillis() > room.sabotageDeadlineMs
        ) {
            _state.value = cur.copy(
                room = room.copy(status = RoomStatus.FINISHED.key, winnerTeam = WinnerTeam.IMPOSTORS.key)
            )
            return
        }

        // Check match time limit
        val elapsedSec = (System.currentTimeMillis() - room.matchStartedAtMs) / 1000L
        if (room.status == RoomStatus.PLAYING.key && elapsedSec > room.matchDurationSec) {
            _state.value = cur.copy(
                room = room.copy(status = RoomStatus.FINISHED.key, winnerTeam = WinnerTeam.IMPOSTORS.key)
            )
            return
        }

        if (room.status == RoomStatus.MEETING.key) {
            handleMeetingAi(cur)
            return
        }

        val updatedPlayers = cur.players.toMutableList()
        val updatedBodies = cur.bodies.toMutableList()
        var tasksCompletedTotal = room.tasksCompletedTotal
        var nextSabotage = room.activeSabotage
        var nextSabotageDeadline = room.sabotageDeadlineMs

        // Move AI Bots
        for (i in updatedPlayers.indices) {
            val bot = updatedPlayers[i]
            if (bot.uid == localUid || !bot.alive) continue

            val wp = botWaypoints[bot.uid] ?: pickNextWaypoint(bot).also { botWaypoints[bot.uid] = it }
            val dx = wp.x - bot.x.toFloat()
            val dy = wp.y - bot.y.toFloat()
            val dist = hypot(dx, dy)

            if (dist < 0.018f) {
                updatedPlayers[i] = bot.copy(moving = false)
                // Bot task / sabotage / roam pause
                val t = (botTaskTimer[bot.uid] ?: 2f) - dt
                botTaskTimer[bot.uid] = t
                if (t <= 0f) {
                    if (bot.role == PlayerRole.CREWMATE.key && bot.tasksDone < bot.tasksTotal) {
                        val newDone = bot.tasksDone + 1L
                        updatedPlayers[i] = updatedPlayers[i].copy(tasksDone = newDone)
                        tasksCompletedTotal++
                    }
                    // Crewmate bot fixes sabotage if nearby or after delay
                    if (bot.role == PlayerRole.CREWMATE.key && nextSabotage != SabotageType.NONE.key && rng.nextFloat() < 0.45f) {
                        nextSabotage = SabotageType.NONE.key
                        nextSabotageDeadline = 0L
                    }
                    botTaskTimer[bot.uid] = when (difficulty) {
                        BotDifficulty.EASY -> 6f + rng.nextFloat() * 5f
                        BotDifficulty.NORMAL -> 4.5f + rng.nextFloat() * 4f
                        BotDifficulty.HARD -> 3f + rng.nextFloat() * 3f
                    }
                    botWaypoints[bot.uid] = pickNextWaypoint(bot)
                }
            } else {
                val speed = 0.12f
                val step = (speed * dt).coerceAtMost(dist)
                val nx = (bot.x.toFloat() + (dx / dist) * step).coerceIn(0.05f, 0.95f)
                val ny = (bot.y.toFloat() + (dy / dist) * step).coerceIn(0.05f, 0.95f)
                if (mapDef.isWalkable(nx, ny)) {
                    updatedPlayers[i] = bot.copy(
                        x = nx.toDouble(),
                        y = ny.toDouble(),
                        facingRight = dx >= 0f,
                        moving = true
                    )
                } else {
                    // Gently steer directly toward hub or new waypoint if wall encountered
                    val hubDx = mapDef.spawnX - bot.x.toFloat()
                    val hubDy = mapDef.spawnY - bot.y.toFloat()
                    val hubDist = hypot(hubDx, hubDy).coerceAtLeast(0.001f)
                    updatedPlayers[i] = bot.copy(
                        x = (bot.x.toFloat() + (hubDx / hubDist) * step).toDouble(),
                        y = (bot.y.toFloat() + (hubDy / hubDist) * step).toDouble(),
                        moving = true
                    )
                    botWaypoints[bot.uid] = pickNextWaypoint(bot)
                }
            }

            // AI Crewmate Body Discovery
            if (bot.role == PlayerRole.CREWMATE.key) {
                val nearbyBody = updatedBodies.firstOrNull { !it.reported && hypot(it.x - bot.x, it.y - bot.y) < 0.085 }
                val reportChance = when (difficulty) {
                    BotDifficulty.EASY -> 0.015f
                    BotDifficulty.NORMAL -> 0.04f
                    BotDifficulty.HARD -> 0.12f
                }
                if (nearbyBody != null && rng.nextFloat() < reportChance) {
                    triggerMeetingInternal(
                        cur.copy(players = updatedPlayers, bodies = updatedBodies),
                        callerUid = bot.uid,
                        reason = "REPORT",
                        reportedBody = nearbyBody
                    )
                    return
                }
            }

            // AI Impostor Elimination & Sabotage
            if (bot.role == PlayerRole.IMPOSTOR.key) {
                val cd = ((botKillCooldown[bot.uid] ?: 15f) - dt).coerceAtLeast(0f)
                botKillCooldown[bot.uid] = cd
                if (cd <= 0f) {
                    val victimIdx = updatedPlayers.indexOfFirst { p ->
                        p.alive && p.role == PlayerRole.CREWMATE.key && hypot(p.x - bot.x, p.y - bot.y) < 0.075
                    }
                    if (victimIdx >= 0) {
                        val witnessCount = updatedPlayers.count { p ->
                            p.alive && p.uid != bot.uid && p.uid != updatedPlayers[victimIdx].uid && hypot(p.x - bot.x, p.y - bot.y) < 0.18
                        }
                        val canKill = when (difficulty) {
                            BotDifficulty.EASY -> witnessCount <= 1
                            BotDifficulty.NORMAL -> witnessCount == 0 || rng.nextFloat() < 0.25f
                            BotDifficulty.HARD -> witnessCount == 0
                        }
                        if (canKill) {
                            val victim = updatedPlayers[victimIdx]
                            updatedPlayers[victimIdx] = victim.copy(alive = false)
                            updatedBodies.add(
                                EliminatedBodyDoc(
                                    id = "body_${System.currentTimeMillis()}_${victim.uid}",
                                    victimUid = victim.uid,
                                    killerUid = bot.uid,
                                    colorId = victim.colorId,
                                    x = victim.x,
                                    y = victim.y,
                                    reported = false
                                )
                            )
                            botKillCooldown[bot.uid] = when (difficulty) {
                                BotDifficulty.EASY -> 24f
                                BotDifficulty.NORMAL -> 18f
                                BotDifficulty.HARD -> 13f
                            }
                        }
                    }
                }

                botSabotageCooldown -= dt
                if (botSabotageCooldown <= 0f && nextSabotage == SabotageType.NONE.key) {
                    val sab = listOf(SabotageType.LIGHTS, SabotageType.REACTOR, SabotageType.OXYGEN).random(rng)
                    nextSabotage = sab.key
                    nextSabotageDeadline = if (sab != SabotageType.LIGHTS) System.currentTimeMillis() + 35_000L else 0L
                    botSabotageCooldown = 28f
                }
            }
        }

        // Check win conditions
        val aliveImps = updatedPlayers.count { it.alive && it.role == PlayerRole.IMPOSTOR.key }
        val aliveCrew = updatedPlayers.count { it.alive && it.role == PlayerRole.CREWMATE.key }
        val tasksDoneWin = room.tasksRequiredTotal > 0L && tasksCompletedTotal >= room.tasksRequiredTotal
        val impWin = aliveImps >= aliveCrew && aliveImps > 0

        val nextStatus = if (tasksDoneWin || impWin) RoomStatus.FINISHED.key else room.status
        val winner = when {
            tasksDoneWin -> WinnerTeam.CREWMATES.key
            impWin -> WinnerTeam.IMPOSTORS.key
            else -> WinnerTeam.NONE.key
        }

        _state.value = cur.copy(
            room = room.copy(
                status = nextStatus,
                winnerTeam = winner,
                tasksCompletedTotal = tasksCompletedTotal,
                activeSabotage = nextSabotage,
                sabotageDeadlineMs = nextSabotageDeadline
            ),
            players = updatedPlayers,
            bodies = updatedBodies
        )
    }

    private fun handleMeetingAi(cur: OfflineMatchState) {
        val room = cur.room
        val now = System.currentTimeMillis()
        val timeRemaining = ((room.meetingEndsAtMs - now) / 1000L).coerceAtLeast(0L)

        var updatedMessages = cur.messages
        if (!meetingChatPosted && timeRemaining <= room.votingDurationSec - 2L) {
            meetingChatPosted = true
            val aliveBots = cur.players.filter { it.alive && it.uid != localUid }.shuffled(rng).take(3)
            val msgs = aliveBots.mapIndexed { idx, bot ->
                val txt = if (language == AppLanguage.PERSIAN) {
                    listOf(
                        "من مشغول انجام مأموریت بودم!",
                        "کسی نزدیک بخش مرکزی مشکوک بود؟",
                        "مطمئن نیستم، شاید بهتر باشد رأی را رد کنیم.",
                        "من یکی را نزدیک دریچه دیدم!"
                    )[(idx + rng.nextInt(4)) % 4]
                } else {
                    listOf(
                        "I was busy completing my tasks!",
                        "Did anyone see someone near the reactor?",
                        "Not sure yet, maybe we skip this round.",
                        "Someone was lingering near the vents!"
                    )[(idx + rng.nextInt(4)) % 4]
                }
                MeetingChatMessageDoc(
                    id = "bot_msg_${now}_$idx",
                    senderUid = bot.uid,
                    senderName = bot.displayName,
                    senderColorId = bot.colorId,
                    text = txt,
                    createdAt = Timestamp.now()
                )
            }
            updatedMessages = cur.messages + msgs
        }

        var updatedPlayers = cur.players
        if (!meetingBotsVoted && timeRemaining <= room.votingDurationSec - 5L) {
            meetingBotsVoted = true
            val alive = cur.players.filter { it.alive }
            updatedPlayers = cur.players.map { p ->
                if (p.uid == localUid || !p.alive || p.votedForUid.isNotEmpty()) {
                    p
                } else {
                    val voteTarget = if (rng.nextFloat() < 0.42f) {
                        "SKIP"
                    } else {
                        alive.filter { it.uid != p.uid }.randomOrNull(rng)?.uid ?: "SKIP"
                    }
                    p.copy(votedForUid = voteTarget)
                }
            }
        }

        val allAliveVoted = updatedPlayers.filter { it.alive }.all { it.votedForUid.isNotEmpty() }
        if (timeRemaining <= 0L || allAliveVoted) {
            resolveMeetingInternal(cur.copy(players = updatedPlayers, messages = updatedMessages))
        } else if (updatedMessages !== cur.messages || updatedPlayers !== cur.players) {
            _state.value = cur.copy(players = updatedPlayers, messages = updatedMessages)
        }
    }

    fun updateLocalPlayerMovement(x: Float, y: Float, facingRight: Boolean, moving: Boolean, inVent: Boolean) {
        val cur = _state.value
        val updated = cur.players.map { p ->
            if (p.uid == localUid) p.copy(x = x.toDouble(), y = y.toDouble(), facingRight = facingRight, moving = moving, inVent = inVent)
            else p
        }
        _state.value = cur.copy(players = updated)
    }

    fun completeLocalTask(taskId: String) {
        val cur = _state.value
        if (taskId in cur.completedTaskIds) return
        val newCompleted = cur.completedTaskIds + taskId
        val nextTotal = cur.room.tasksCompletedTotal + 1L
        val win = cur.room.tasksRequiredTotal > 0L && nextTotal >= cur.room.tasksRequiredTotal
        val updatedPlayers = cur.players.map { p ->
            if (p.uid == localUid) p.copy(tasksDone = (p.tasksDone + 1L).coerceAtMost(p.tasksTotal)) else p
        }
        _state.value = cur.copy(
            room = cur.room.copy(
                tasksCompletedTotal = nextTotal,
                status = if (win) RoomStatus.FINISHED.key else cur.room.status,
                winnerTeam = if (win) WinnerTeam.CREWMATES.key else cur.room.winnerTeam
            ),
            players = updatedPlayers,
            completedTaskIds = newCompleted
        )
    }

    fun triggerLocalSabotage(type: SabotageType) {
        val cur = _state.value
        val deadline = if (type == SabotageType.REACTOR || type == SabotageType.OXYGEN) {
            System.currentTimeMillis() + 35_000L
        } else 0L
        _state.value = cur.copy(
            room = cur.room.copy(activeSabotage = type.key, sabotageDeadlineMs = deadline)
        )
    }

    fun repairLocalSabotage() {
        val cur = _state.value
        _state.value = cur.copy(
            room = cur.room.copy(activeSabotage = SabotageType.NONE.key, sabotageDeadlineMs = 0L)
        )
    }

    fun eliminateTarget(victimUid: String) {
        val cur = _state.value
        val victim = cur.players.firstOrNull { it.uid == victimUid && it.alive } ?: return
        val now = System.currentTimeMillis()
        val updatedPlayers = cur.players.map { p ->
            when (p.uid) {
                victimUid -> p.copy(alive = false)
                localUid -> p.copy(lastKillAtMs = now)
                else -> p
            }
        }
        val newBody = EliminatedBodyDoc(
            id = "body_${now}_$victimUid",
            victimUid = victim.uid,
            killerUid = localUid,
            colorId = victim.colorId,
            x = victim.x,
            y = victim.y,
            reported = false
        )
        val aliveImps = updatedPlayers.count { it.alive && it.role == PlayerRole.IMPOSTOR.key }
        val aliveCrew = updatedPlayers.count { it.alive && it.role == PlayerRole.CREWMATE.key }
        val impWin = aliveImps >= aliveCrew
        _state.value = cur.copy(
            room = cur.room.copy(
                status = if (impWin) RoomStatus.FINISHED.key else cur.room.status,
                winnerTeam = if (impWin) WinnerTeam.IMPOSTORS.key else cur.room.winnerTeam
            ),
            players = updatedPlayers,
            bodies = cur.bodies + newBody
        )
    }

    fun callMeeting(reason: String, bodyId: String? = null) {
        val cur = _state.value
        val body = if (bodyId != null) cur.bodies.firstOrNull { it.id == bodyId } else null
        triggerMeetingInternal(cur, callerUid = localUid, reason = reason, reportedBody = body)
    }

    private fun triggerMeetingInternal(
        cur: OfflineMatchState,
        callerUid: String,
        reason: String,
        reportedBody: EliminatedBodyDoc?
    ) {
        meetingChatPosted = false
        meetingBotsVoted = false
        val updatedBodies = if (reportedBody != null) {
            cur.bodies.map { if (it.id == reportedBody.id) it.copy(reported = true) else it }
        } else cur.bodies

        val updatedPlayers = cur.players.mapIndexed { idx, p ->
            p.copy(
                votedForUid = "",
                inVent = false,
                x = (mapDef.spawnX + ((idx % 5) - 2) * 0.025f).toDouble(),
                y = (mapDef.spawnY + ((idx / 5) - 1) * 0.025f).toDouble()
            )
        }

        _state.value = cur.copy(
            room = cur.room.copy(
                status = RoomStatus.MEETING.key,
                activeSabotage = SabotageType.NONE.key,
                sabotageDeadlineMs = 0L,
                meetingCallerUid = callerUid,
                meetingReason = reason,
                meetingEndsAtMs = System.currentTimeMillis() + cur.room.votingDurationSec * 1000L,
                ejectedUid = ""
            ),
            players = updatedPlayers,
            bodies = updatedBodies
        )
    }

    fun sendLocalChatMessage(text: String) {
        val cur = _state.value
        val me = cur.players.firstOrNull { it.uid == localUid } ?: return
        val clean = text.trim().take(300)
        if (clean.isEmpty()) return
        val msg = MeetingChatMessageDoc(
            id = "msg_${System.currentTimeMillis()}",
            senderUid = localUid,
            senderName = me.displayName,
            senderColorId = me.colorId,
            text = clean,
            createdAt = Timestamp.now()
        )
        _state.value = cur.copy(messages = cur.messages + msg)
    }

    fun castLocalVote(targetUidOrSkip: String) {
        val cur = _state.value
        val updated = cur.players.map { p ->
            if (p.uid == localUid && p.alive && p.votedForUid.isEmpty()) {
                p.copy(votedForUid = targetUidOrSkip)
            } else p
        }
        _state.value = cur.copy(players = updated)
    }

    private fun resolveMeetingInternal(cur: OfflineMatchState) {
        val alive = cur.players.filter { it.alive }
        val counts = alive.map { it.votedForUid }.filter { it.isNotBlank() }.groupingBy { it }.eachCount()
        val maxVotes = counts.values.maxOrNull() ?: 0
        val top = counts.filterValues { it == maxVotes }.keys
        val ejectedUid = if (maxVotes > 0 && top.size == 1 && top.first() != "SKIP") top.first() else ""

        val updatedPlayers = cur.players.map { p ->
            if (p.uid == ejectedUid) p.copy(alive = false, votedForUid = "") else p.copy(votedForUid = "")
        }

        val aliveAfter = updatedPlayers.filter { it.alive }
        val impsLeft = aliveAfter.count { it.role == PlayerRole.IMPOSTOR.key }
        val crewLeft = aliveAfter.count { it.role == PlayerRole.CREWMATE.key }

        val (status, winner) = when {
            impsLeft == 0 -> RoomStatus.FINISHED.key to WinnerTeam.CREWMATES.key
            impsLeft >= crewLeft -> RoomStatus.FINISHED.key to WinnerTeam.IMPOSTORS.key
            else -> RoomStatus.PLAYING.key to WinnerTeam.NONE.key
        }

        _state.value = cur.copy(
            room = cur.room.copy(
                status = status,
                winnerTeam = winner,
                ejectedUid = ejectedUid,
                meetingReason = "NONE",
                meetingCallerUid = "",
                meetingEndsAtMs = 0L
            ),
            players = updatedPlayers
        )
    }

    private fun pickNextWaypoint(bot: RoomPlayerDoc): Offset {
        return if (bot.role == PlayerRole.CREWMATE.key && mapDef.tasks.isNotEmpty() && rng.nextFloat() < 0.72f) {
            val t = mapDef.tasks.random(rng)
            Offset(
                (t.x + (rng.nextFloat() - 0.5f) * 0.04f).coerceIn(0.06f, 0.94f),
                (t.y + (rng.nextFloat() - 0.5f) * 0.04f).coerceIn(0.06f, 0.94f)
            )
        } else {
            val r = mapDef.rooms.random(rng).rect
            Offset(
                r.left + rng.nextFloat() * (r.right - r.left),
                r.top + rng.nextFloat() * (r.bottom - r.top)
            )
        }
    }
}
