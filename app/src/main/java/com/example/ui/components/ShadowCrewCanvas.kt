package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import com.example.data.GraphicsQuality
import com.example.model.CharacterLoadout
import com.example.model.CosmeticsCatalog
import com.example.model.GameMapDefinition
import com.example.model.SabotageType
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.LaserCrimson
import com.example.ui.theme.MintEmerald
import com.example.ui.theme.SpaceVoid
import com.example.ui.theme.StarWhite
import com.example.ui.theme.SunGold
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.sin

@Composable
fun CrewCharacterPreviewCanvas(
    loadout: CharacterLoadout,
    modifier: Modifier = Modifier,
    animateWalk: Boolean = false
) {
    val transition = rememberInfiniteTransition(label = "crew_preview")
    val phase by transition.animateFloat(
        initialValue = 0f,
        targetValue = 2f * PI.toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "walk_phase"
    )

    Canvas(modifier = modifier) {
        val radius = size.minDimension * 0.34f
        val center = Offset(size.width / 2f, size.height * 0.56f)

        // Ground 2.5D shadow
        drawOval(
            color = Color.Black.copy(alpha = 0.45f),
            topLeft = Offset(center.x - radius * 0.9f, center.y + radius * 0.72f),
            size = Size(radius * 1.8f, radius * 0.46f)
        )

        drawShadowCrewCharacter(
            center = center,
            radius = radius,
            colorId = loadout.colorId,
            hatId = loadout.hatId,
            costumeId = loadout.costumeId,
            accessoryId = loadout.accessoryId,
            skinId = loadout.skinId,
            facingRight = true,
            moving = animateWalk,
            walkPhase = phase,
            alive = true,
            isGhost = false
        )
    }
}

fun DrawScope.drawShadowCrewCharacter(
    center: Offset,
    radius: Float,
    colorId: String,
    hatId: String,
    costumeId: String,
    accessoryId: String,
    skinId: String,
    facingRight: Boolean,
    moving: Boolean,
    walkPhase: Float,
    alive: Boolean,
    isGhost: Boolean = !alive
) {
    val palette = CosmeticsCatalog.colorById(colorId)
    val baseColor = palette.primary
    val shadeColor = palette.shadow
    val alpha = if (isGhost) 0.48f else 1f
    val bob = if (moving) abs(sin(walkPhase)) * radius * 0.14f else sin(walkPhase * 0.5f) * radius * 0.04f
    val legSwing = if (moving) sin(walkPhase) * radius * 0.24f else 0f

    withTransform({
        if (!facingRight) {
            scale(scaleX = -1f, scaleY = 1f, pivot = center)
        }
    }) {
        val cx = center.x
        val cy = center.y - bob

        // Optional Cape behind character
        if (accessoryId == "acc_cape") {
            val cape = Path().apply {
                moveTo(cx - radius * 0.2f, cy - radius * 0.2f)
                lineTo(cx - radius * 1.05f, cy + radius * 0.75f)
                lineTo(cx - radius * 0.35f, cy + radius * 0.85f)
                close()
            }
            drawPath(cape, color = LaserCrimson.copy(alpha = alpha * 0.92f))
        }

        // Optional Thruster Wings behind character
        if (accessoryId == "acc_wings") {
            val wing = Path().apply {
                moveTo(cx - radius * 0.45f, cy - radius * 0.15f)
                lineTo(cx - radius * 1.15f, cy - radius * 0.45f)
                lineTo(cx - radius * 0.9f, cy + radius * 0.35f)
                close()
            }
            drawPath(wing, color = ElectricCyan.copy(alpha = alpha * 0.9f))
        }

        // Backpack
        drawRoundRect(
            color = shadeColor.copy(alpha = alpha),
            topLeft = Offset(cx - radius * 0.95f, cy - radius * 0.25f),
            size = Size(radius * 0.45f, radius * 0.82f),
            cornerRadius = CornerRadius(radius * 0.22f)
        )

        // Legs (hidden if ghost)
        if (!isGhost) {
            drawRoundRect(
                color = shadeColor,
                topLeft = Offset(cx - radius * 0.46f - legSwing * 0.4f, cy + radius * 0.45f),
                size = Size(radius * 0.36f, radius * 0.48f),
                cornerRadius = CornerRadius(radius * 0.18f)
            )
            drawRoundRect(
                color = baseColor,
                topLeft = Offset(cx + radius * 0.1f + legSwing * 0.4f, cy + radius * 0.45f),
                size = Size(radius * 0.36f, radius * 0.48f),
                cornerRadius = CornerRadius(radius * 0.18f)
            )
        }

        // Main Torso & Helmet Silhouette (2.5D shading + Skin effects)
        val bodyBrush = when (skinId) {
            "skin_chrome" -> Brush.linearGradient(
                listOf(StarWhite, baseColor, shadeColor),
                start = Offset(cx - radius, cy - radius),
                end = Offset(cx + radius, cy + radius)
            )
            "skin_galaxy" -> Brush.radialGradient(
                listOf(Color(0xFF4F2D9E), baseColor, SpaceVoid),
                center = Offset(cx, cy),
                radius = radius
            )
            "skin_shadow" -> Brush.verticalGradient(
                listOf(baseColor.copy(alpha = 0.7f * alpha), SpaceVoid.copy(alpha = alpha))
            )
            else -> Brush.verticalGradient(
                listOf(baseColor.copy(alpha = alpha), shadeColor.copy(alpha = alpha))
            )
        }
        drawRoundRect(
            brush = bodyBrush,
            topLeft = Offset(cx - radius * 0.62f, cy - radius * 0.78f),
            size = Size(radius * 1.24f, radius * 1.44f),
            cornerRadius = CornerRadius(radius * 0.62f)
        )

        // Neon or Bio-Glow Skin Trim
        if (skinId == "skin_neon" || skinId == "skin_bioglow") {
            drawRoundRect(
                color = (if (skinId == "skin_neon") ElectricCyan else MintEmerald).copy(alpha = alpha * 0.9f),
                topLeft = Offset(cx - radius * 0.62f, cy - radius * 0.78f),
                size = Size(radius * 1.24f, radius * 1.44f),
                cornerRadius = CornerRadius(radius * 0.62f),
                style = Stroke(width = radius * 0.08f)
            )
        }

        // Costume Overlays
        when (costumeId) {
            "costume_lab" -> {
                drawRoundRect(
                    color = StarWhite.copy(alpha = 0.92f * alpha),
                    topLeft = Offset(cx - radius * 0.56f, cy + radius * 0.06f),
                    size = Size(radius * 1.12f, radius * 0.56f),
                    cornerRadius = CornerRadius(radius * 0.2f)
                )
            }
            "costume_armor" -> {
                drawRoundRect(
                    color = Color(0xFF283457).copy(alpha = alpha),
                    topLeft = Offset(cx - radius * 0.58f, cy + radius * 0.05f),
                    size = Size(radius * 1.16f, radius * 0.5f),
                    cornerRadius = CornerRadius(radius * 0.16f)
                )
                drawCircle(color = ElectricCyan.copy(alpha = alpha), radius = radius * 0.1f, center = Offset(cx + radius * 0.15f, cy + radius * 0.25f))
            }
            "costume_stealth" -> {
                drawRoundRect(
                    color = Color(0xFF151824).copy(alpha = alpha),
                    topLeft = Offset(cx - radius * 0.58f, cy + radius * 0.04f),
                    size = Size(radius * 1.16f, radius * 0.56f),
                    cornerRadius = CornerRadius(radius * 0.2f)
                )
            }
            "costume_pilot" -> {
                drawRoundRect(
                    color = Color(0xFF6B3E26).copy(alpha = alpha),
                    topLeft = Offset(cx - radius * 0.56f, cy + radius * 0.06f),
                    size = Size(radius * 1.12f, radius * 0.52f),
                    cornerRadius = CornerRadius(radius * 0.2f)
                )
            }
            "costume_hazmat" -> {
                drawRoundRect(
                    color = SunGold.copy(alpha = 0.9f * alpha),
                    topLeft = Offset(cx - radius * 0.56f, cy + radius * 0.08f),
                    size = Size(radius * 1.12f, radius * 0.48f),
                    cornerRadius = CornerRadius(radius * 0.18f)
                )
            }
        }

        // Scarf accessory
        if (accessoryId == "acc_scarf") {
            drawRoundRect(
                color = SunGold.copy(alpha = alpha),
                topLeft = Offset(cx - radius * 0.58f, cy - radius * 0.02f),
                size = Size(radius * 1.16f, radius * 0.18f),
                cornerRadius = CornerRadius(radius * 0.09f)
            )
        }

        // Glowing Visor
        drawRoundRect(
            color = SpaceVoid.copy(alpha = alpha),
            topLeft = Offset(cx - radius * 0.08f, cy - radius * 0.52f),
            size = Size(radius * 0.84f, radius * 0.46f),
            cornerRadius = CornerRadius(radius * 0.22f)
        )
        drawRoundRect(
            brush = Brush.linearGradient(
                colors = listOf(Color(0xFFAEF8FF).copy(alpha = alpha), Color(0xFF1C92C4).copy(alpha = alpha)),
                start = Offset(cx, cy - radius * 0.5f),
                end = Offset(cx + radius * 0.7f, cy - radius * 0.1f)
            ),
            topLeft = Offset(cx - radius * 0.02f, cy - radius * 0.46f),
            size = Size(radius * 0.72f, radius * 0.34f),
            cornerRadius = CornerRadius(radius * 0.17f)
        )
        // Visor highlight
        drawOval(
            color = StarWhite.copy(alpha = 0.75f * alpha),
            topLeft = Offset(cx + radius * 0.16f, cy - radius * 0.41f),
            size = Size(radius * 0.3f, radius * 0.1f)
        )

        // Holo Scanner accessory
        if (accessoryId == "acc_visor") {
            drawRoundRect(
                color = MintEmerald.copy(alpha = 0.45f * alpha),
                topLeft = Offset(cx + radius * 0.45f, cy - radius * 0.44f),
                size = Size(radius * 0.4f, radius * 0.22f),
                cornerRadius = CornerRadius(6f)
            )
        }

        // Mini Drone Companion
        if (accessoryId == "acc_drone") {
            val dronePos = Offset(cx - radius * 0.92f, cy - radius * 0.92f + sin(walkPhase * 1.5f) * 4f)
            drawCircle(color = ElectricCyan.copy(alpha = alpha), radius = radius * 0.2f, center = dronePos)
            drawCircle(color = StarWhite.copy(alpha = alpha), radius = radius * 0.08f, center = dronePos)
        }

        // Hats
        when (hatId) {
            "hat_antenna" -> {
                drawLine(
                    color = StarWhite.copy(alpha = alpha),
                    start = Offset(cx, cy - radius * 0.78f),
                    end = Offset(cx + radius * 0.12f, cy - radius * 1.15f),
                    strokeWidth = radius * 0.08f
                )
                drawCircle(color = ElectricCyan.copy(alpha = alpha), radius = radius * 0.12f, center = Offset(cx + radius * 0.12f, cy - radius * 1.15f))
            }
            "hat_cap" -> {
                drawRoundRect(
                    color = Color(0xFF1F4287).copy(alpha = alpha),
                    topLeft = Offset(cx - radius * 0.48f, cy - radius * 0.98f),
                    size = Size(radius * 0.98f, radius * 0.34f),
                    cornerRadius = CornerRadius(radius * 0.15f)
                )
                drawRoundRect(
                    color = SunGold.copy(alpha = alpha),
                    topLeft = Offset(cx + radius * 0.18f, cy - radius * 0.8f),
                    size = Size(radius * 0.6f, radius * 0.12f),
                    cornerRadius = CornerRadius(6f)
                )
            }
            "hat_crown" -> {
                val crown = Path().apply {
                    moveTo(cx - radius * 0.42f, cy - radius * 0.72f)
                    lineTo(cx - radius * 0.46f, cy - radius * 1.12f)
                    lineTo(cx - radius * 0.15f, cy - radius * 0.9f)
                    lineTo(cx, cy - radius * 1.18f)
                    lineTo(cx + radius * 0.15f, cy - radius * 0.9f)
                    lineTo(cx + radius * 0.46f, cy - radius * 1.12f)
                    lineTo(cx + radius * 0.42f, cy - radius * 0.72f)
                    close()
                }
                drawPath(crown, color = SunGold.copy(alpha = alpha))
            }
            "hat_beanie" -> {
                drawArc(
                    color = LaserCrimson.copy(alpha = alpha),
                    startAngle = 180f,
                    sweepAngle = 180f,
                    useCenter = true,
                    topLeft = Offset(cx - radius * 0.48f, cy - radius * 1.08f),
                    size = Size(radius * 0.96f, radius * 0.65f)
                )
                drawCircle(color = StarWhite.copy(alpha = alpha), radius = radius * 0.14f, center = Offset(cx, cy - radius * 1.12f))
            }
            "hat_horns" -> {
                val leftHorn = Path().apply {
                    moveTo(cx - radius * 0.38f, cy - radius * 0.72f)
                    lineTo(cx - radius * 0.56f, cy - radius * 1.18f)
                    lineTo(cx - radius * 0.14f, cy - radius * 0.78f)
                    close()
                }
                val rightHorn = Path().apply {
                    moveTo(cx + radius * 0.38f, cy - radius * 0.72f)
                    lineTo(cx + radius * 0.56f, cy - radius * 1.18f)
                    lineTo(cx + radius * 0.14f, cy - radius * 0.78f)
                    close()
                }
                drawPath(leftHorn, color = LaserCrimson.copy(alpha = alpha))
                drawPath(rightHorn, color = LaserCrimson.copy(alpha = alpha))
            }
            "hat_wizard" -> {
                val wiz = Path().apply {
                    moveTo(cx - radius * 0.55f, cy - radius * 0.72f)
                    lineTo(cx - radius * 0.08f, cy - radius * 1.32f)
                    lineTo(cx + radius * 0.55f, cy - radius * 0.72f)
                    close()
                }
                drawPath(wiz, color = Color(0xFF6B3FA0).copy(alpha = alpha))
            }
            "hat_halo" -> {
                drawOval(
                    color = SunGold.copy(alpha = 0.92f * alpha),
                    topLeft = Offset(cx - radius * 0.42f, cy - radius * 1.16f),
                    size = Size(radius * 0.84f, radius * 0.24f),
                    style = Stroke(width = radius * 0.09f)
                )
            }
        }
    }
}

fun DrawScope.drawMapEnvironment(
    map: GameMapDefinition,
    cameraX: Float,
    cameraY: Float,
    worldWidth: Float,
    worldHeight: Float,
    graphicsQuality: GraphicsQuality,
    completedTaskIds: Set<String>,
    activeSabotage: SabotageType
) {
    val offsetX = size.width / 2f - cameraX * worldWidth
    val offsetY = size.height / 2f - cameraY * worldHeight

    // Map Void Background
    drawRect(color = map.bgVoidColor)

    withTransform({
        translate(left = offsetX, top = offsetY)
    }) {
        // Corridors first
        for (c in map.corridors) {
            drawRect(
                color = map.corridorColor,
                topLeft = Offset(c.left * worldWidth, c.top * worldHeight),
                size = Size(c.width * worldWidth, c.height * worldHeight)
            )
            drawRect(
                color = map.wallAccentColor.copy(alpha = 0.25f),
                topLeft = Offset(c.left * worldWidth, c.top * worldHeight),
                size = Size(c.width * worldWidth, c.height * worldHeight),
                style = Stroke(width = 3f)
            )
        }

        // Rooms with 2.5D depth walls & glowing floor panels
        for (room in map.rooms) {
            val rx = room.rect.left * worldWidth
            val ry = room.rect.top * worldHeight
            val rw = room.rect.width * worldWidth
            val rh = room.rect.height * worldHeight

            if (graphicsQuality != GraphicsQuality.LOW) {
                // Outer 2.5D wall thickness
                drawRoundRect(
                    color = Color.Black.copy(alpha = 0.55f),
                    topLeft = Offset(rx - 10f, ry - 10f),
                    size = Size(rw + 20f, rh + 24f),
                    cornerRadius = CornerRadius(22f)
                )
            }
            drawRoundRect(
                color = room.floorColor,
                topLeft = Offset(rx, ry),
                size = Size(rw, rh),
                cornerRadius = CornerRadius(18f)
            )
            // Subtle floor tile grid lines in High quality
            if (graphicsQuality == GraphicsQuality.HIGH) {
                val cols = 4
                for (i in 1 until cols) {
                    val gx = rx + (rw / cols) * i
                    drawLine(Color.White.copy(alpha = 0.04f), Offset(gx, ry), Offset(gx, ry + rh), 1.5f)
                }
            }
            drawRoundRect(
                color = room.accentColor.copy(alpha = 0.65f),
                topLeft = Offset(rx, ry),
                size = Size(rw, rh),
                cornerRadius = CornerRadius(18f),
                style = Stroke(width = 5f)
            )
        }

        // Vents
        for (vent in map.vents) {
            val vx = vent.x * worldWidth
            val vy = vent.y * worldHeight
            drawRoundRect(
                color = Color(0xFF283044),
                topLeft = Offset(vx - 22f, vy - 16f),
                size = Size(44f, 32f),
                cornerRadius = CornerRadius(6f)
            )
            for (slot in -1..1) {
                drawLine(
                    color = Color(0xFF0A0D16),
                    start = Offset(vx - 14f, vy + slot * 7f),
                    end = Offset(vx + 14f, vy + slot * 7f),
                    strokeWidth = 3.5f
                )
            }
        }

        // Emergency Meeting Table
        val mx = map.meetingButtonX * worldWidth
        val my = map.meetingButtonY * worldHeight
        drawCircle(color = Color(0xFF263354), radius = 44f, center = Offset(mx, my))
        drawCircle(color = LaserCrimson, radius = 16f, center = Offset(mx, my))
        drawCircle(color = StarWhite.copy(alpha = 0.4f), radius = 16f, center = Offset(mx, my), style = Stroke(2.5f))

        // Task Terminals
        for (task in map.tasks) {
            val tx = task.x * worldWidth
            val ty = task.y * worldHeight
            val done = task.id in completedTaskIds
            val tint = if (done) MintEmerald else SunGold
            drawCircle(
                color = tint.copy(alpha = 0.22f),
                radius = 30f,
                center = Offset(tx, ty)
            )
            drawRoundRect(
                color = tint,
                topLeft = Offset(tx - 14f, ty - 14f),
                size = Size(28f, 28f),
                cornerRadius = CornerRadius(8f)
            )
        }

        // Active Sabotage Repair Beacon
        if (activeSabotage != SabotageType.NONE) {
            val node = map.sabotageNodes.firstOrNull { it.sabotageType == activeSabotage }
            if (node != null) {
                val sx = node.x * worldWidth
                val sy = node.y * worldHeight
                drawCircle(color = LaserCrimson.copy(alpha = 0.35f), radius = 38f, center = Offset(sx, sy))
                drawCircle(color = LaserCrimson, radius = 14f, center = Offset(sx, sy))
            }
        }
    }
}
