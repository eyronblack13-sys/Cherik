package com.example.ui.screens

import android.graphics.Paint
import android.graphics.Typeface
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Dangerous
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.FlashOff
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Report
import androidx.compose.material.icons.filled.SwapVert
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.audio.ShadowSoundEngine
import com.example.data.AppLanguage
import com.example.data.ShadowCrewSettings
import com.example.model.CharacterLoadout
import com.example.model.CosmeticsCatalog
import com.example.model.EliminatedBodyDoc
import com.example.model.GameMapDefinition
import com.example.model.GameMapId
import com.example.model.GameMapsCatalog
import com.example.model.GameRoomDoc
import com.example.model.MapTaskNode
import com.example.model.MeetingChatMessageDoc
import com.example.model.PlayerRole
import com.example.model.RoomPlayerDoc
import com.example.model.RoomStatus
import com.example.model.SabotageType
import com.example.model.WinnerTeam
import com.example.ui.components.CrewCharacterPreviewCanvas
import com.example.ui.components.drawMapEnvironment
import com.example.ui.components.drawShadowCrewCharacter
import com.example.ui.theme.CosmicViolet
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.LaserCrimson
import com.example.ui.theme.MintEmerald
import com.example.ui.theme.SolarOrange
import com.example.ui.theme.SpaceBorder
import com.example.ui.theme.SpaceMidnight
import com.example.ui.theme.SpaceSurface
import com.example.ui.theme.SpaceVoid
import com.example.ui.theme.StarMuted
import com.example.ui.theme.StarWhite
import com.example.ui.theme.SunGold
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin
import kotlin.random.Random

@Composable
fun ShadowCrewGameplayScreen(
    isOfflineMode: Boolean,
    settings: ShadowCrewSettings,
    soundEngine: ShadowSoundEngine,
    room: GameRoomDoc?,
    players: List<RoomPlayerDoc>,
    bodies: List<EliminatedBodyDoc>,
    messages: List<MeetingChatMessageDoc>,
    localUid: String,
    assignedTaskIdsOverride: List<String>? = null,
    completedTaskIdsOverride: Set<String>? = null,
    onStepOfflineSimulation: ((Float) -> Unit)? = null,
    onSyncMovement: (x: Double, y: Double, facingRight: Boolean, moving: Boolean, inVent: Boolean) -> Unit,
    onCompleteTask: (taskId: String) -> Unit,
    onTriggerSabotage: (SabotageType) -> Unit,
    onRepairSabotage: () -> Unit,
    onEliminatePlayer: (RoomPlayerDoc) -> Unit,
    onCallMeeting: (reason: String, bodyId: String?) -> Unit,
    onSendChat: (String) -> Unit,
    onCastVote: (String) -> Unit,
    onResolveMeeting: () -> Unit,
    onFinishByTimeoutOrSabotage: (WinnerTeam) -> Unit,
    onAwardMatchOutcome: (coins: Int, won: Boolean) -> Unit,
    onPlayAgain: () -> Unit,
    onExitMatch: () -> Unit
) {
    BackHandler(onBack = onExitMatch)

    if (room == null) {
        CosmicBackdrop {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text(lStr(R.string.reconnect_banner, "…"), color = StarWhite, style = MaterialTheme.typography.titleMedium)
            }
        }
        return
    }

    val isFa = settings.language == AppLanguage.PERSIAN
    val mapDef = remember(room.mapId) { GameMapsCatalog.byId(GameMapId.fromKey(room.mapId)) }
    val me = players.firstOrNull { it.uid == localUid } ?: players.firstOrNull()
    val myRole = PlayerRole.fromKey(me?.role)
    val amAlive = me?.alive ?: true
    val status = RoomStatus.fromKey(room.status)
    val activeSabotage = SabotageType.fromKey(room.activeSabotage)

    // Deterministic assigned tasks for online mode, or engine-provided for offline
    val assignedTasks = remember(room.id, localUid, assignedTaskIdsOverride) {
        if (assignedTaskIdsOverride != null) {
            assignedTaskIdsOverride
        } else {
            val seed = (room.id + localUid).hashCode().toLong()
            mapDef.tasks.shuffled(Random(seed)).take(5).map { it.id }
        }
    }
    var localCompletedOnlineTasks by remember(room.id) { mutableStateOf(emptySet<String>()) }
    val completedTaskIds = completedTaskIdsOverride ?: localCompletedOnlineTasks

    // Local smooth physics position
    var localX by remember(room.id) { mutableFloatStateOf((me?.x ?: mapDef.spawnX.toDouble()).toFloat()) }
    var localY by remember(room.id) { mutableFloatStateOf((me?.y ?: mapDef.spawnY.toDouble()).toFloat()) }
    var facingRight by remember { mutableStateOf(me?.facingRight ?: true) }
    var isMoving by remember { mutableStateOf(false) }
    var inVent by remember { mutableStateOf(me?.inVent ?: false) }

    // Joystick vector (-1..1)
    var joyX by remember { mutableFloatStateOf(0f) }
    var joyY by remember { mutableFloatStateOf(0f) }

    // Interpolated positions for remote players
    val remotePos = remember { mutableMapOf<String, Pair<Float, Float>>() }
    var walkClock by remember { mutableFloatStateOf(0f) }
    var nowMs by remember { mutableLongStateOf(System.currentTimeMillis()) }

    // UI Modal states
    var activeTaskModal by remember { mutableStateOf<MapTaskNode?>(null) }
    var showSabotageMenu by remember { mutableStateOf(false) }
    var showMiniMap by remember { mutableStateOf(false) }
    var ejectionBanner by remember { mutableStateOf<String?>(null) }
    var prevStatus by remember { mutableStateOf(status) }
    var rewardGranted by remember(room.id) { mutableStateOf(false) }

    // Re-sync local coordinates when returning from meeting
    LaunchedEffect(status) {
        if (status == RoomStatus.MEETING && prevStatus != RoomStatus.MEETING) {
            soundEngine.playMeetingAlarm()
            activeTaskModal = null
            showSabotageMenu = false
            inVent = false
        }
        if (status == RoomStatus.PLAYING && prevStatus == RoomStatus.MEETING) {
            localX = (me?.x ?: mapDef.spawnX.toDouble()).toFloat()
            localY = (me?.y ?: mapDef.spawnY.toDouble()).toFloat()
            val ejected = players.firstOrNull { it.uid == room.ejectedUid }
            ejectionBanner = if (ejected != null) {
                if (isFa) "${ejected.displayName} از سفینه اخراج شد." else "${ejected.displayName} was ejected."
            } else {
                if (isFa) "هیچ‌کس اخراج نشد." else "No one was ejected."
            }
        }
        if (status == RoomStatus.FINISHED && prevStatus != RoomStatus.FINISHED) {
            val won = (room.winnerTeam == WinnerTeam.CREWMATES.key && myRole == PlayerRole.CREWMATE) ||
                (room.winnerTeam == WinnerTeam.IMPOSTORS.key && myRole == PlayerRole.IMPOSTOR)
            if (won) soundEngine.playVictory() else soundEngine.playDefeat()
            if (!rewardGranted) {
                rewardGranted = true
                onAwardMatchOutcome(if (won) 85 else 30, won)
            }
        }
        prevStatus = status
    }

    LaunchedEffect(ejectionBanner) {
        if (ejectionBanner != null) {
            delay(4000)
            ejectionBanner = null
        }
    }

    // 1-second clock + online host referee checks (sabotage deadline / meeting end / match timeout)
    LaunchedEffect(room.id, status) {
        var resolvedMeetingGuard = false
        while (true) {
            nowMs = System.currentTimeMillis()
            if (!isOfflineMode && room.hostUid == localUid) {
                if (status == RoomStatus.PLAYING &&
                    (activeSabotage == SabotageType.REACTOR || activeSabotage == SabotageType.OXYGEN) &&
                    room.sabotageDeadlineMs > 0L && nowMs > room.sabotageDeadlineMs
                ) {
                    onFinishByTimeoutOrSabotage(WinnerTeam.IMPOSTORS)
                } else if (status == RoomStatus.PLAYING && room.matchStartedAtMs > 0L &&
                    (nowMs - room.matchStartedAtMs) / 1000L > room.matchDurationSec
                ) {
                    onFinishByTimeoutOrSabotage(WinnerTeam.IMPOSTORS)
                } else if (status == RoomStatus.MEETING && !resolvedMeetingGuard) {
                    val alive = players.filter { it.alive }
                    val allVoted = alive.isNotEmpty() && alive.all { it.votedForUid.isNotEmpty() }
                    val expired = room.meetingEndsAtMs > 0L && nowMs >= room.meetingEndsAtMs
                    if (allVoted || expired) {
                        resolvedMeetingGuard = true
                        onResolveMeeting()
                    }
                }
            }
            delay(500)
        }
    }

    // Main 60 FPS Simulation & Movement Loop
    LaunchedEffect(room.id, status, settings.joystickSensitivity) {
        var lastFrameNs = 0L
        var lastNetworkSyncMs = 0L
        while (true) {
            withFrameNanos { frameNs ->
                val dt = if (lastFrameNs == 0L) 0.016f else ((frameNs - lastFrameNs) / 1_000_000_000f).coerceIn(0.001f, 0.05f)
                lastFrameNs = frameNs
                walkClock += dt * 7f

                if (isOfflineMode) {
                    onStepOfflineSimulation?.invoke(dt)
                }

                if (status == RoomStatus.PLAYING) {
                    val mag = hypot(joyX, joyY)
                    val currentlyMoving = mag > 0.1f && !inVent && activeTaskModal == null
                    isMoving = currentlyMoving
                    if (currentlyMoving) {
                        val speed = 0.145f * settings.joystickSensitivity
                        val stepX = (joyX / mag.coerceAtLeast(1f)) * speed * dt
                        val stepY = (joyY / mag.coerceAtLeast(1f)) * speed * dt
                        if (joyX > 0.05f) facingRight = true else if (joyX < -0.05f) facingRight = false

                        val nextX = (localX + stepX).coerceIn(0.05f, 0.95f)
                        val nextY = (localY + stepY).coerceIn(0.05f, 0.95f)
                        // Ghosts can phase through walls slightly or stay inside map; alive players collide cleanly
                        if (!amAlive || mapDef.isWalkable(nextX, localY)) {
                            localX = nextX
                        }
                        if (!amAlive || mapDef.isWalkable(localX, nextY)) {
                            localY = nextY
                        }
                    }

                    val curMs = System.currentTimeMillis()
                    val syncInterval = if (isOfflineMode) 40L else 150L
                    if (curMs - lastNetworkSyncMs >= syncInterval && (currentlyMoving || me?.moving == true)) {
                        lastNetworkSyncMs = curMs
                        onSyncMovement(localX.toDouble(), localY.toDouble(), facingRight, currentlyMoving, inVent)
                    }
                }

                // Interpolate remote players smoothly
                for (p in players) {
                    if (p.uid == localUid) continue
                    val prev = remotePos[p.uid] ?: (p.x.toFloat() to p.y.toFloat())
                    val lerpFactor = (dt * 12f).coerceIn(0f, 1f)
                    val ix = prev.first + (p.x.toFloat() - prev.first) * lerpFactor
                    val iy = prev.second + (p.y.toFloat() - prev.second) * lerpFactor
                    remotePos[p.uid] = ix to iy
                }
            }
        }
    }

    // Proximity checks for context-sensitive action buttons
    val nearbyTask = remember(localX, localY, completedTaskIds, assignedTasks, amAlive, myRole) {
        if (myRole == PlayerRole.IMPOSTOR) null
        else mapDef.tasks.firstOrNull { t ->
            t.id in assignedTasks && t.id !in completedTaskIds && hypot(t.x - localX, t.y - localY) < 0.068f
        }
    }

    val nearbySabotageNode = remember(localX, localY, activeSabotage, amAlive) {
        if (!amAlive || activeSabotage == SabotageType.NONE) null
        else mapDef.sabotageNodes.firstOrNull { node ->
            node.sabotageType == activeSabotage && hypot(node.x - localX, node.y - localY) < 0.078f
        }
    }

    val nearbyBody = remember(localX, localY, bodies, amAlive) {
        if (!amAlive) null
        else bodies.firstOrNull { b -> !b.reported && hypot(b.x.toFloat() - localX, b.y.toFloat() - localY) < 0.085f }
    }

    val nearMeetingTable = remember(localX, localY, amAlive) {
        amAlive && hypot(mapDef.meetingButtonX - localX, mapDef.meetingButtonY - localY) < 0.075f
    }

    val nearbyVent = remember(localX, localY, myRole, amAlive) {
        if (myRole != PlayerRole.IMPOSTOR || !amAlive) null
        else mapDef.vents.firstOrNull { v -> hypot(v.x - localX, v.y - localY) < 0.068f }
    }

    val killCooldownSec = remember(me?.lastKillAtMs, nowMs) {
        val elapsed = ((nowMs - (me?.lastKillAtMs ?: 0L)) / 1000L).toInt()
        (15 - elapsed).coerceIn(0, 15)
    }

    val nearbyVictim = remember(localX, localY, players, myRole, amAlive, inVent) {
        if (myRole != PlayerRole.IMPOSTOR || !amAlive || inVent) null
        else players.firstOrNull { p ->
            p.alive && p.role == PlayerRole.CREWMATE.key &&
                hypot(p.x.toFloat() - localX, p.y.toFloat() - localY) < 0.078f
        }
    }

    val currentRoomZone = remember(localX, localY, mapDef) {
        mapDef.rooms.firstOrNull { it.rect.contains(Offset(localX, localY)) }
    }

    val namePaint = remember {
        Paint().apply {
            isAntiAlias = true
            textAlign = Paint.Align.CENTER
            textSize = 30f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
    }

    Box(modifier = Modifier.fillMaxSize().background(SpaceVoid)) {
        // 1. 2.5D Playable World Canvas
        Canvas(modifier = Modifier.fillMaxSize()) {
            val worldW = 2400f
            val worldH = 1800f
            val camX = localX
            val camY = localY
            val offsetX = size.width / 2f - camX * worldW
            val offsetY = size.height / 2f - camY * worldH

            drawMapEnvironment(
                map = mapDef,
                cameraX = camX,
                cameraY = camY,
                worldWidth = worldW,
                worldHeight = worldH,
                graphicsQuality = settings.graphicsQuality,
                completedTaskIds = completedTaskIds,
                activeSabotage = activeSabotage
            )

            // Draw Unreported Bodies
            for (body in bodies) {
                if (body.reported) continue
                val bx = offsetX + body.x.toFloat() * worldW
                val by = offsetY + body.y.toFloat() * worldH
                val col = CosmeticsCatalog.colorById(body.colorId).primary
                drawOval(color = col, topLeft = Offset(bx - 24f, by - 14f), size = Size(48f, 28f))
                drawCircle(color = StarWhite, radius = 8f, center = Offset(bx + 18f, by))
                drawCircle(color = LaserCrimson.copy(alpha = 0.35f), radius = 32f, center = Offset(bx, by), style = Stroke(3f))
            }

            // Draw All Visible Players
            val sortedPlayers = players.sortedBy { if (it.uid == localUid) localY else (remotePos[it.uid]?.second ?: it.y.toFloat()) }
            for (p in sortedPlayers) {
                val isLocal = p.uid == localUid
                val px = if (isLocal) localX else (remotePos[p.uid]?.first ?: p.x.toFloat())
                val py = if (isLocal) localY else (remotePos[p.uid]?.second ?: p.y.toFloat())
                val playerInVent = if (isLocal) inVent else p.inVent

                if (!p.alive && amAlive && !isLocal) continue // Alive players don't see Ghosts
                if (playerInVent && myRole != PlayerRole.IMPOSTOR) continue // Crewmates don't see players inside vents

                val sx = offsetX + px * worldW
                val sy = offsetY + py * worldH

                if (!playerInVent) {
                    // Ground Shadow
                    drawOval(
                        color = Color.Black.copy(alpha = if (p.alive) 0.4f else 0.15f),
                        topLeft = Offset(sx - 24f, sy + 20f),
                        size = Size(48f, 16f)
                    )
                    drawShadowCrewCharacter(
                        center = Offset(sx, sy),
                        radius = 28f,
                        colorId = p.colorId,
                        hatId = p.hatId,
                        costumeId = p.costumeId,
                        accessoryId = p.accessoryId,
                        skinId = p.skinId,
                        facingRight = if (isLocal) facingRight else p.facingRight,
                        moving = if (isLocal) isMoving else p.moving,
                        walkPhase = walkClock,
                        alive = p.alive,
                        isGhost = !p.alive
                    )
                } else {
                    drawCircle(color = LaserCrimson.copy(alpha = 0.55f), radius = 16f, center = Offset(sx, sy), style = Stroke(4f))
                }

                // Player Name Tag
                val nameColor = if (myRole == PlayerRole.IMPOSTOR && p.role == PlayerRole.IMPOSTOR.key) {
                    LaserCrimson
                } else {
                    StarWhite
                }
                namePaint.color = nameColor.toArgb()
                drawContext.canvas.nativeCanvas.drawText(p.displayName, sx, sy - 42f, namePaint)
            }

            // Task / Sabotage Objective Directional Waypoint Indicator
            if (status == RoomStatus.PLAYING) {
                val targetPoint: Offset? = when {
                    activeSabotage != SabotageType.NONE -> {
                        mapDef.sabotageNodes.firstOrNull { it.sabotageType == activeSabotage }?.let { Offset(it.x, it.y) }
                    }
                    myRole == PlayerRole.CREWMATE -> {
                        mapDef.tasks.firstOrNull { it.id in assignedTasks && it.id !in completedTaskIds }?.let { Offset(it.x, it.y) }
                    }
                    else -> null
                }
                if (targetPoint != null) {
                    val dx = targetPoint.x - localX
                    val dy = targetPoint.y - localY
                    val dist = hypot(dx, dy)
                    if (dist > 0.08f) {
                        val angle = atan2(dy, dx)
                        val arrowRadius = 85f
                        val ax = size.width / 2f + cos(angle) * arrowRadius
                        val ay = size.height / 2f + sin(angle) * arrowRadius
                        val arrowColor = if (activeSabotage != SabotageType.NONE) LaserCrimson else SunGold
                        drawCircle(color = arrowColor, radius = 9f, center = Offset(ax, ay))
                        drawCircle(color = SpaceVoid, radius = 9f, center = Offset(ax, ay), style = Stroke(2.5f))
                    }
                }
            }

            // Sabotage Lights Darkness Mask
            if (activeSabotage == SabotageType.LIGHTS && amAlive) {
                val visionR = if (myRole == PlayerRole.IMPOSTOR) size.maxDimension * 0.45f else size.minDimension * 0.25f
                drawRect(
                    brush = Brush.radialGradient(
                        0.0f to Color.Transparent,
                        0.65f to SpaceVoid.copy(alpha = 0.65f),
                        1.0f to SpaceVoid.copy(alpha = 0.96f),
                        center = Offset(size.width / 2f, size.height / 2f),
                        radius = visionR
                    )
                )
            }
        }

        // 2. Top Gameplay HUD Bar
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Role + Room Location Card
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = SpaceMidnight.copy(alpha = 0.9f),
                    border = BorderStroke(
                        1.dp,
                        when {
                            !amAlive -> StarMuted
                            myRole == PlayerRole.IMPOSTOR -> LaserCrimson
                            else -> ElectricCyan
                        }
                    ),
                    modifier = Modifier.weight(1f)
                ) {
                    Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
                        Text(
                            text = when {
                                !amAlive -> lStr(R.string.ghost_status)
                                myRole == PlayerRole.IMPOSTOR -> lStr(R.string.role_banner_impostor)
                                else -> lStr(R.string.role_banner_crewmate)
                            },
                            style = MaterialTheme.typography.labelMedium,
                            color = if (myRole == PlayerRole.IMPOSTOR) LaserCrimson else ElectricCyan,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(Modifier.height(4.dp))
                        val progress = if (room.tasksRequiredTotal > 0L) {
                            (room.tasksCompletedTotal.toFloat() / room.tasksRequiredTotal.toFloat()).coerceIn(0f, 1f)
                        } else 0f
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            LinearProgressIndicator(
                                progress = { progress },
                                color = MintEmerald,
                                trackColor = SpaceSurface,
                                modifier = Modifier.weight(1f).height(8.dp).clip(RoundedCornerShape(4.dp))
                            )
                            Text(
                                text = lStr(R.string.tasks_progress_fmt, room.tasksCompletedTotal.toInt(), room.tasksRequiredTotal.toInt()),
                                style = MaterialTheme.typography.labelSmall,
                                color = StarWhite
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(top = 2.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            val roomLabel = currentRoomZone?.let { if (isFa) it.nameFa else it.nameEn }
                                ?: if (isFa) "راهرو" else "Corridor"
                            Text(roomLabel, style = MaterialTheme.typography.labelSmall, color = SunGold)
                            val aliveCount = players.count { it.alive }
                            Text(
                                text = lStr(R.string.alive_count_fmt, aliveCount),
                                style = MaterialTheme.typography.labelSmall,
                                color = StarMuted
                            )
                        }
                    }
                }

                Spacer(Modifier.width(8.dp))

                // MiniMap & Exit Icons
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Surface(
                        onClick = { showMiniMap = !showMiniMap },
                        shape = CircleShape,
                        color = SpaceMidnight.copy(alpha = 0.9f),
                        border = BorderStroke(1.dp, ElectricCyan),
                        modifier = Modifier.size(48.dp).testTag("toggle_minimap_btn")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.Default.Map, contentDescription = null, tint = ElectricCyan)
                        }
                    }
                    Surface(
                        onClick = onExitMatch,
                        shape = CircleShape,
                        color = SpaceMidnight.copy(alpha = 0.9f),
                        border = BorderStroke(1.dp, LaserCrimson),
                        modifier = Modifier.size(48.dp).testTag("exit_match_btn")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.AutoMirrored.Filled.ExitToApp, contentDescription = lStr(R.string.leave_room_btn), tint = LaserCrimson)
                        }
                    }
                }
            }

            // Active Sabotage Warning Banner
            AnimatedVisibility(visible = activeSabotage != SabotageType.NONE && status == RoomStatus.PLAYING) {
                val sabSec = ((room.sabotageDeadlineMs - nowMs) / 1000L).coerceAtLeast(0L).toInt()
                val sabText = when (activeSabotage) {
                    SabotageType.LIGHTS -> lStr(R.string.sabotage_lights)
                    SabotageType.REACTOR -> lStr(R.string.sabotage_reactor, sabSec)
                    SabotageType.OXYGEN -> lStr(R.string.sabotage_oxygen, sabSec)
                    SabotageType.NONE -> ""
                }
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = LaserCrimson.copy(alpha = 0.88f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Default.Warning, contentDescription = null, tint = StarWhite, modifier = Modifier.size(18.dp))
                        Text(sabText, style = MaterialTheme.typography.labelLarge, color = StarWhite, fontWeight = FontWeight.Bold)
                    }
                }
            }

            // Ejection Result Banner
            AnimatedVisibility(visible = ejectionBanner != null) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = SunGold.copy(alpha = 0.92f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = ejectionBanner.orEmpty(),
                        style = MaterialTheme.typography.titleSmall,
                        color = SpaceVoid,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(10.dp)
                    )
                }
            }
        }

        // 3. Bottom Controls (Always Left Joystick / Right Actions in Physical Screen Space)
        if (status == RoomStatus.PLAYING) {
            val padScale = settings.touchPadSize.scale
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                Row(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .windowInsetsPadding(WindowInsets.safeDrawing)
                        .padding(horizontal = 18.dp, vertical = 16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Bottom
                ) {
                    VirtualJoystick(
                        size = (128f * padScale).dp,
                        onVectorChange = { vx, vy ->
                            joyX = vx
                            joyY = vy
                        }
                    )

                    Column(
                        horizontalAlignment = Alignment.End,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        // Top Row of Action Buttons: REPORT + MEETING + REPAIR
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            if (nearbySabotageNode != null) {
                                TacticalActionButton(
                                    label = lStr(R.string.btn_fix_sabotage),
                                    icon = Icons.Default.Build,
                                    enabled = true,
                                    color = MintEmerald,
                                    size = (64f * padScale).dp,
                                    onClick = {
                                        soundEngine.playTaskComplete()
                                        onRepairSabotage()
                                    }
                                )
                            }
                            TacticalActionButton(
                                label = lStr(R.string.btn_report),
                                icon = Icons.Default.Report,
                                enabled = nearbyBody != null,
                                color = SolarOrange,
                                size = (64f * padScale).dp,
                                onClick = {
                                    nearbyBody?.let { onCallMeeting("REPORT", it.id) }
                                }
                            )
                            TacticalActionButton(
                                label = lStr(R.string.btn_meeting),
                                icon = Icons.Default.NotificationsActive,
                                enabled = nearMeetingTable,
                                color = SunGold,
                                size = (64f * padScale).dp,
                                onClick = { onCallMeeting("EMERGENCY", null) }
                            )
                        }

                        // Primary Role Action Row
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            if (myRole == PlayerRole.CREWMATE) {
                                TacticalActionButton(
                                    label = lStr(R.string.btn_use_task),
                                    icon = Icons.Default.CheckCircle,
                                    enabled = nearbyTask != null,
                                    color = ElectricCyan,
                                    size = (76f * padScale).dp,
                                    testTag = "action_use_task_btn",
                                    onClick = {
                                        soundEngine.playUiClick()
                                        activeTaskModal = nearbyTask
                                    }
                                )
                            } else {
                                TacticalActionButton(
                                    label = lStr(R.string.btn_sabotage),
                                    icon = Icons.Default.FlashOff,
                                    enabled = amAlive && activeSabotage == SabotageType.NONE,
                                    color = CosmicViolet,
                                    size = (68f * padScale).dp,
                                    onClick = { showSabotageMenu = true }
                                )
                                TacticalActionButton(
                                    label = if (inVent) lStr(R.string.btn_exit_vent) else lStr(R.string.btn_vent),
                                    icon = Icons.Default.SwapVert,
                                    enabled = amAlive && (inVent || nearbyVent != null),
                                    color = ElectricCyan,
                                    size = (68f * padScale).dp,
                                    onClick = {
                                        soundEngine.playVentSwoosh()
                                        inVent = !inVent
                                        onSyncMovement(localX.toDouble(), localY.toDouble(), facingRight, false, inVent)
                                    }
                                )
                                TacticalActionButton(
                                    label = if (killCooldownSec > 0) "${killCooldownSec}s" else lStr(R.string.btn_kill),
                                    icon = Icons.Default.Dangerous,
                                    enabled = amAlive && killCooldownSec == 0 && nearbyVictim != null,
                                    color = LaserCrimson,
                                    size = (76f * padScale).dp,
                                    testTag = "action_kill_btn",
                                    onClick = {
                                        nearbyVictim?.let { victim ->
                                            soundEngine.playElimination()
                                            onEliminatePlayer(victim)
                                        }
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }

        // 4. Vent Hop Bar (when Impostor is inside a vent)
        if (inVent && nearbyVent != null && status == RoomStatus.PLAYING) {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = SpaceMidnight.copy(alpha = 0.94f),
                border = BorderStroke(1.5.dp, ElectricCyan),
                modifier = Modifier
                    .align(Alignment.Center)
                    .padding(16.dp)
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    nearbyVent.linkedVentIds.forEachIndexed { idx, targetVentId ->
                        val targetVent = mapDef.vents.firstOrNull { it.id == targetVentId }
                        if (targetVent != null) {
                            Button(
                                onClick = {
                                    soundEngine.playVentSwoosh()
                                    localX = targetVent.x
                                    localY = targetVent.y
                                    onSyncMovement(localX.toDouble(), localY.toDouble(), facingRight, false, true)
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = ElectricCyan, contentColor = SpaceVoid)
                            ) {
                                Text(if (isFa) "دریچه ${idx + 1}" else "Vent ${idx + 1}", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }

        // 5. Mini-Map Modal Overlay
        if (showMiniMap) {
            MiniMapOverlay(
                map = mapDef,
                language = settings.language,
                localX = localX,
                localY = localY,
                assignedTasks = assignedTasks,
                completedTaskIds = completedTaskIds,
                activeSabotage = activeSabotage,
                onDismiss = { showMiniMap = false }
            )
        }

        // 6. Sabotage Picker Overlay (Impostor)
        if (showSabotageMenu) {
            SabotagePickerModal(
                onSelect = { type ->
                    showSabotageMenu = false
                    soundEngine.playMeetingAlarm()
                    onTriggerSabotage(type)
                },
                onDismiss = { showSabotageMenu = false }
            )
        }

        // 7. Interactive Task Mini-Game Modal
        activeTaskModal?.let { task ->
            TaskMiniGameModal(
                task = task,
                language = settings.language,
                onCompleted = {
                    soundEngine.playTaskComplete()
                    localCompletedOnlineTasks = localCompletedOnlineTasks + task.id
                    activeTaskModal = null
                    onCompleteTask(task.id)
                },
                onDismiss = { activeTaskModal = null }
            )
        }

        // 8. Emergency Meeting, Voting & Real-Time Persian/English Chat Overlay
        if (status == RoomStatus.MEETING) {
            MeetingAndVotingOverlay(
                language = settings.language,
                room = room,
                players = players,
                messages = messages,
                localUid = localUid,
                nowMs = nowMs,
                onCastVote = onCastVote,
                onSendChat = onSendChat
            )
        }

        // 9. Victory / Defeat Overlay
        if (status == RoomStatus.FINISHED) {
            val won = (room.winnerTeam == WinnerTeam.CREWMATES.key && myRole == PlayerRole.CREWMATE) ||
                (room.winnerTeam == WinnerTeam.IMPOSTORS.key && myRole == PlayerRole.IMPOSTOR)
            MatchResultOverlay(
                language = settings.language,
                winnerTeam = WinnerTeam.fromKey(room.winnerTeam),
                didWin = won,
                coinsEarned = if (won) 85 else 30,
                players = players,
                onPlayAgain = onPlayAgain,
                onReturnToMenu = onExitMatch
            )
        }
    }
}

@Composable
private fun VirtualJoystick(
    size: Dp,
    onVectorChange: (Float, Float) -> Unit
) {
    var knobOffset by remember { mutableStateOf(Offset.Zero) }
    Box(
        modifier = Modifier
            .size(size)
            .clip(CircleShape)
            .background(SpaceMidnight.copy(alpha = 0.55f))
            .pointerInput(Unit) {
                val maxR = this.size.width / 2.8f
                detectDragGestures(
                    onDragEnd = {
                        knobOffset = Offset.Zero
                        onVectorChange(0f, 0f)
                    },
                    onDragCancel = {
                        knobOffset = Offset.Zero
                        onVectorChange(0f, 0f)
                    },
                    onDrag = { change, dragAmount ->
                        change.consume()
                        val raw = knobOffset + dragAmount
                        val dist = hypot(raw.x, raw.y)
                        val clamped = if (dist > maxR) raw * (maxR / dist) else raw
                        knobOffset = clamped
                        onVectorChange((clamped.x / maxR).coerceIn(-1f, 1f), (clamped.y / maxR).coerceIn(-1f, 1f))
                    }
                )
            },
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val r = this.size.minDimension / 2f
            drawCircle(color = ElectricCyan.copy(alpha = 0.45f), radius = r - 4f, style = Stroke(4f))
            drawCircle(
                color = ElectricCyan.copy(alpha = 0.85f),
                radius = r * 0.36f,
                center = center + knobOffset
            )
        }
    }
}

@Composable
private fun TacticalActionButton(
    label: String,
    icon: ImageVector,
    enabled: Boolean,
    color: Color,
    size: Dp,
    testTag: String? = null,
    onClick: () -> Unit
) {
    Surface(
        onClick = { if (enabled) onClick() },
        enabled = enabled,
        shape = CircleShape,
        color = if (enabled) color else SpaceMidnight.copy(alpha = 0.65f),
        border = BorderStroke(2.dp, if (enabled) StarWhite else SpaceBorder.copy(alpha = 0.5f)),
        modifier = Modifier
            .size(size)
            .let { if (testTag != null) it.testTag(testTag) else it }
    ) {
        Column(
            modifier = Modifier.fillMaxSize().padding(4.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = if (enabled) SpaceVoid else StarMuted.copy(alpha = 0.45f),
                modifier = Modifier.size(size * 0.36f)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = if (enabled) SpaceVoid else StarMuted.copy(alpha = 0.45f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun MiniMapOverlay(
    map: GameMapDefinition,
    language: AppLanguage,
    localX: Float,
    localY: Float,
    assignedTasks: List<String>,
    completedTaskIds: Set<String>,
    activeSabotage: SabotageType,
    onDismiss: () -> Unit
) {
    val isFa = language == AppLanguage.PERSIAN
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(SpaceVoid.copy(alpha = 0.8f))
            .clickable(onClick = onDismiss)
            .padding(20.dp),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = SpaceMidnight,
            border = BorderStroke(1.5.dp, ElectricCyan),
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 520.dp)
                .clickable(enabled = false) {}
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(if (isFa) map.nameFa else map.nameEn, style = MaterialTheme.typography.titleLarge, color = ElectricCyan)
                    IconButton(onClick = onDismiss, modifier = Modifier.minimumInteractiveComponentSize()) {
                        Icon(Icons.Default.Close, contentDescription = lStr(R.string.back_cd), tint = StarMuted)
                    }
                }
                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(270.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(map.bgVoidColor)
                ) {
                    for (c in map.corridors) {
                        drawRect(
                            color = map.corridorColor,
                            topLeft = Offset(c.left * size.width, c.top * size.height),
                            size = Size(c.width * size.width, c.height * size.height)
                        )
                    }
                    for (r in map.rooms) {
                        drawRoundRect(
                            color = r.floorColor,
                            topLeft = Offset(r.rect.left * size.width, r.rect.top * size.height),
                            size = Size(r.rect.width * size.width, r.rect.height * size.height),
                            cornerRadius = CornerRadius(10f)
                        )
                        drawRoundRect(
                            color = r.accentColor,
                            topLeft = Offset(r.rect.left * size.width, r.rect.top * size.height),
                            size = Size(r.rect.width * size.width, r.rect.height * size.height),
                            cornerRadius = CornerRadius(10f),
                            style = Stroke(2f)
                        )
                    }
                    for (t in map.tasks) {
                        if (t.id in assignedTasks && t.id !in completedTaskIds) {
                            drawCircle(color = SunGold, radius = 8f, center = Offset(t.x * size.width, t.y * size.height))
                        }
                    }
                    if (activeSabotage != SabotageType.NONE) {
                        map.sabotageNodes.firstOrNull { it.sabotageType == activeSabotage }?.let { node ->
                            drawCircle(color = LaserCrimson, radius = 11f, center = Offset(node.x * size.width, node.y * size.height))
                        }
                    }
                    // Player marker
                    drawCircle(color = ElectricCyan, radius = 10f, center = Offset(localX * size.width, localY * size.height))
                    drawCircle(color = StarWhite, radius = 10f, center = Offset(localX * size.width, localY * size.height), style = Stroke(3f))
                }
            }
        }
    }
}

@Composable
private fun SabotagePickerModal(
    onSelect: (SabotageType) -> Unit,
    onDismiss: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(SpaceVoid.copy(alpha = 0.75f))
            .clickable(onClick = onDismiss)
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = SpaceMidnight,
            border = BorderStroke(1.5.dp, LaserCrimson),
            modifier = Modifier.fillMaxWidth().widthIn(max = 380.dp)
        ) {
            Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(lStr(R.string.sabotage_menu_title), style = MaterialTheme.typography.titleLarge, color = LaserCrimson)
                listOf(
                    SabotageType.LIGHTS to R.string.sabotage_opt_lights,
                    SabotageType.REACTOR to R.string.sabotage_opt_reactor,
                    SabotageType.OXYGEN to R.string.sabotage_opt_oxygen
                ).forEach { (type, strId) ->
                    Button(
                        onClick = { onSelect(type) },
                        colors = ButtonDefaults.buttonColors(containerColor = SpaceSurface, contentColor = StarWhite),
                        border = BorderStroke(1.dp, LaserCrimson.copy(alpha = 0.6f)),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth().height(50.dp)
                    ) {
                        Text(lStr(strId), fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
private fun MeetingAndVotingOverlay(
    language: AppLanguage,
    room: GameRoomDoc,
    players: List<RoomPlayerDoc>,
    messages: List<MeetingChatMessageDoc>,
    localUid: String,
    nowMs: Long,
    onCastVote: (String) -> Unit,
    onSendChat: (String) -> Unit
) {
    val me = players.firstOrNull { it.uid == localUid }
    val canVote = me?.alive == true && me.votedForUid.isEmpty()
    val remainingSec = ((room.meetingEndsAtMs - nowMs) / 1000L).coerceAtLeast(0L).toInt()
    var chatDraft by remember { mutableStateOf("") }
    val chatListState = rememberLazyListState()

    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) {
            chatListState.animateScrollToItem(messages.lastIndex)
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(SpaceVoid.copy(alpha = 0.9f))
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(14.dp),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = SpaceMidnight,
            border = BorderStroke(1.5.dp, SolarOrange),
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxSize().padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Default.Campaign, contentDescription = null, tint = SolarOrange)
                        Text(
                            text = if (room.meetingReason == "REPORT") lStr(R.string.meeting_report_title) else lStr(R.string.meeting_emergency_title),
                            style = MaterialTheme.typography.titleLarge,
                            color = SolarOrange
                        )
                    }
                    Surface(shape = RoundedCornerShape(50), color = LaserCrimson.copy(alpha = 0.2f), border = BorderStroke(1.dp, LaserCrimson)) {
                        Text(
                            text = lStr(R.string.meeting_timer_fmt, remainingSec),
                            style = MaterialTheme.typography.labelLarge,
                            color = StarWhite,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }

                // Voting Roster Grid
                LazyVerticalGrid(
                    columns = GridCells.Adaptive(minSize = 140.dp),
                    modifier = Modifier.weight(0.9f),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(players, key = { it.uid }) { p ->
                        val isSelected = me?.votedForUid == p.uid
                        Surface(
                            onClick = { if (canVote && p.alive) onCastVote(p.uid) },
                            enabled = canVote && p.alive,
                            shape = RoundedCornerShape(14.dp),
                            color = if (isSelected) ElectricCyan.copy(alpha = 0.22f) else SpaceSurface,
                            border = BorderStroke(1.dp, if (isSelected) ElectricCyan else if (!p.alive) SpaceBorder.copy(0.4f) else SpaceBorder)
                        ) {
                            Row(
                                modifier = Modifier.padding(8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                CrewCharacterPreviewCanvas(
                                    loadout = CharacterLoadout(colorId = p.colorId, hatId = p.hatId, costumeId = p.costumeId, accessoryId = p.accessoryId, skinId = p.skinId),
                                    modifier = Modifier.size(34.dp)
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = p.displayName,
                                        style = MaterialTheme.typography.labelLarge,
                                        color = if (p.alive) StarWhite else StarMuted,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = when {
                                            !p.alive -> lStr(R.string.dead_badge)
                                            p.votedForUid.isNotEmpty() -> lStr(R.string.voted_badge)
                                            else -> ""
                                        },
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (!p.alive) LaserCrimson else MintEmerald
                                    )
                                }
                            }
                        }
                    }
                }

                if (canVote) {
                    OutlinedButton(
                        onClick = { onCastVote("SKIP") },
                        border = BorderStroke(1.dp, StarMuted),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth().height(42.dp).testTag("meeting_skip_vote_btn")
                    ) {
                        Text(lStr(R.string.vote_skip), color = StarWhite)
                    }
                }

                // Real-time Persian / English Meeting Chat
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = SpaceVoid.copy(alpha = 0.7f),
                    border = BorderStroke(1.dp, SpaceBorder),
                    modifier = Modifier.weight(0.9f).fillMaxWidth()
                ) {
                    Column(modifier = Modifier.fillMaxSize().padding(10.dp)) {
                        LazyColumn(
                            state = chatListState,
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            items(messages, key = { it.id }) { msg ->
                                val senderCol = CosmeticsCatalog.colorById(msg.senderColorId).primary
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Text(
                                        text = "${msg.senderName}:",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = senderCol,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = msg.text,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = StarWhite
                                    )
                                }
                            }
                        }

                        Spacer(Modifier.height(6.dp))
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = chatDraft,
                                onValueChange = { if (it.length <= 300) chatDraft = it },
                                placeholder = { Text(lStr(R.string.chat_placeholder), maxLines = 1, overflow = TextOverflow.Ellipsis) },
                                singleLine = true,
                                colors = darkFieldColors(),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.weight(1f).testTag("meeting_chat_input")
                            )
                            IconButton(
                                onClick = {
                                    if (chatDraft.isNotBlank()) {
                                        onSendChat(chatDraft)
                                        chatDraft = ""
                                    }
                                },
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(CircleShape)
                                    .background(ElectricCyan)
                                    .testTag("meeting_chat_send_btn")
                            ) {
                                Icon(Icons.AutoMirrored.Filled.Send, contentDescription = lStr(R.string.send_cd), tint = SpaceVoid)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MatchResultOverlay(
    language: AppLanguage,
    winnerTeam: WinnerTeam,
    didWin: Boolean,
    coinsEarned: Int,
    players: List<RoomPlayerDoc>,
    onPlayAgain: () -> Unit,
    onReturnToMenu: () -> Unit
) {
    val accent = if (didWin) MintEmerald else LaserCrimson
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(SpaceVoid.copy(alpha = 0.92f))
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            shape = RoundedCornerShape(28.dp),
            color = SpaceMidnight,
            border = BorderStroke(2.dp, accent),
            modifier = Modifier.fillMaxWidth().widthIn(max = 460.dp)
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Icon(Icons.Default.EmojiEvents, contentDescription = null, tint = if (didWin) SunGold else LaserCrimson, modifier = Modifier.size(64.dp))
                Text(
                    text = if (didWin) lStr(R.string.victory_title) else lStr(R.string.defeat_title),
                    style = MaterialTheme.typography.displaySmall,
                    color = accent,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = if (winnerTeam == WinnerTeam.CREWMATES) lStr(R.string.victory_crewmates_title) else lStr(R.string.victory_impostors_title),
                    style = MaterialTheme.typography.titleMedium,
                    color = StarWhite
                )
                Text(
                    text = lStr(R.string.reward_coins_fmt, formatLocalizedNumber(coinsEarned, language)),
                    style = MaterialTheme.typography.titleMedium,
                    color = SunGold
                )

                val impostorNames = players.filter { it.role == PlayerRole.IMPOSTOR.key }.joinToString(" • ") { it.displayName }
                if (impostorNames.isNotEmpty()) {
                    Text(
                        text = if (language == AppLanguage.PERSIAN) "خائنان: $impostorNames" else "Impostors: $impostorNames",
                        style = MaterialTheme.typography.bodyMedium,
                        color = LaserCrimson,
                        textAlign = TextAlign.Center
                    )
                }

                Spacer(Modifier.height(6.dp))

                Button(
                    onClick = onPlayAgain,
                    colors = ButtonDefaults.buttonColors(containerColor = accent, contentColor = SpaceVoid),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth().height(52.dp).testTag("result_play_again_btn")
                ) {
                    Text(lStr(R.string.play_again_btn), fontWeight = FontWeight.Bold)
                }

                OutlinedButton(
                    onClick = onReturnToMenu,
                    border = BorderStroke(1.dp, SpaceBorder),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth().height(50.dp).testTag("result_main_menu_btn")
                ) {
                    Text(lStr(R.string.return_menu_btn), color = StarWhite)
                }
            }
        }
    }
}
