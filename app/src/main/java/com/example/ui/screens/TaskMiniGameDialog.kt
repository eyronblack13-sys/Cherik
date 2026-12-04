package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.AppLanguage
import com.example.model.MapTaskNode
import com.example.model.TaskMiniGameType
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.LaserCrimson
import com.example.ui.theme.MintEmerald
import com.example.ui.theme.SpaceBorder
import com.example.ui.theme.SpaceMidnight
import com.example.ui.theme.SpaceSurface
import com.example.ui.theme.SpaceVoid
import com.example.ui.theme.StarMuted
import com.example.ui.theme.StarWhite
import com.example.ui.theme.SunGold
import kotlinx.coroutines.delay

@Composable
fun TaskMiniGameModal(
    task: MapTaskNode,
    language: AppLanguage,
    onCompleted: () -> Unit,
    onDismiss: () -> Unit
) {
    val title = when (task.type) {
        TaskMiniGameType.WIRES -> lStr(R.string.task_wires_title)
        TaskMiniGameType.KEYPAD -> lStr(R.string.task_keypad_title)
        TaskMiniGameType.OXYGEN_FILTER -> lStr(R.string.task_oxygen_title)
        TaskMiniGameType.BIO_SCAN -> lStr(R.string.task_bioscan_title)
        TaskMiniGameType.FUEL_PRIME -> lStr(R.string.task_fuel_title)
        TaskMiniGameType.SHIELD_CALIBRATE -> lStr(R.string.task_shields_title)
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(SpaceVoid.copy(alpha = 0.78f))
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 420.dp),
            shape = RoundedCornerShape(26.dp),
            color = SpaceMidnight,
            border = BorderStroke(1.5.dp, ElectricCyan.copy(alpha = 0.65f))
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(title, style = MaterialTheme.typography.titleLarge, color = StarWhite)
                    IconButton(onClick = onDismiss, modifier = Modifier.minimumInteractiveComponentSize()) {
                        Icon(Icons.Default.Close, contentDescription = lStr(R.string.back_cd), tint = StarMuted)
                    }
                }

                when (task.type) {
                    TaskMiniGameType.WIRES -> WiresMiniGame(onCompleted)
                    TaskMiniGameType.KEYPAD -> KeypadMiniGame(language, onCompleted)
                    TaskMiniGameType.OXYGEN_FILTER, TaskMiniGameType.SHIELD_CALIBRATE -> TapSequenceMiniGame(onCompleted)
                    TaskMiniGameType.BIO_SCAN, TaskMiniGameType.FUEL_PRIME -> HoldChargeMiniGame(onCompleted)
                }
            }
        }
    }
}

@Composable
private fun WiresMiniGame(onCompleted: () -> Unit) {
    val wireColors = listOf(LaserCrimson, ElectricCyan, SunGold, MintEmerald)
    val connected = remember { mutableStateListOf(false, false, false, false) }
    var selectedLeft by remember { mutableIntStateOf(-1) }
    val rightOrder = remember { listOf(2, 0, 3, 1) }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
        for (row in 0 until 4) {
            val rightColorIdx = rightOrder[row]
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = wireColors[row],
                    border = if (selectedLeft == row) BorderStroke(2.dp, StarWhite) else null,
                    modifier = Modifier
                        .size(width = 76.dp, height = 38.dp)
                        .clickable(enabled = !connected[row]) { selectedLeft = row }
                ) {}

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(6.dp)
                        .padding(horizontal = 8.dp)
                        .background(if (connected[row]) wireColors[row] else SpaceBorder, RoundedCornerShape(3.dp))
                )

                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = wireColors[rightColorIdx],
                    border = if (connected[rightColorIdx]) BorderStroke(2.dp, StarWhite) else null,
                    modifier = Modifier
                        .size(width = 76.dp, height = 38.dp)
                        .clickable {
                            if (selectedLeft == rightColorIdx) {
                                connected[rightColorIdx] = true
                                selectedLeft = -1
                                if (connected.all { it }) onCompleted()
                            }
                        }
                ) {}
            }
        }
    }
}

@Composable
private fun KeypadMiniGame(language: AppLanguage, onCompleted: () -> Unit) {
    val targetCode = remember { (1000..9999).random().toString() }
    var entered by remember { mutableStateOf("") }

    Text(
        text = if (language == AppLanguage.PERSIAN) "کد هدف: $targetCode" else "Target Code: $targetCode",
        style = MaterialTheme.typography.titleLarge,
        color = SunGold
    )
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = SpaceSurface,
        border = BorderStroke(1.dp, ElectricCyan),
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(
            text = entered.ifEmpty { "----" },
            style = MaterialTheme.typography.headlineMedium,
            color = ElectricCyan,
            modifier = Modifier.padding(12.dp)
        )
    }
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        val rows = listOf(listOf("1", "2", "3"), listOf("4", "5", "6"), listOf("7", "8", "9"), listOf("C", "0", "OK"))
        for (r in rows) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                for (key in r) {
                    Button(
                        onClick = {
                            when (key) {
                                "C" -> entered = ""
                                "OK" -> if (entered == targetCode) onCompleted() else entered = ""
                                else -> if (entered.length < 4) {
                                    entered += key
                                    if (entered == targetCode) onCompleted()
                                }
                            }
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (key == "OK") MintEmerald else SpaceSurface,
                            contentColor = if (key == "OK") SpaceVoid else StarWhite
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                    ) {
                        Text(key, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
private fun TapSequenceMiniGame(onCompleted: () -> Unit) {
    var nextStep by remember { mutableIntStateOf(1) }
    Text(lStr(R.string.task_tap_nodes), style = MaterialTheme.typography.bodyMedium, color = StarMuted)
    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        for (num in listOf(3, 1, 4, 2, 5)) {
            val done = num < nextStep
            Box(
                modifier = Modifier
                    .size(52.dp)
                    .clip(CircleShape)
                    .background(if (done) MintEmerald else if (num == nextStep) SunGold else SpaceSurface)
                    .clickable {
                        if (num == nextStep) {
                            nextStep++
                            if (nextStep > 5) onCompleted()
                        }
                    },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = num.toString(),
                    style = MaterialTheme.typography.titleLarge,
                    color = if (done || num == nextStep) SpaceVoid else StarWhite
                )
            }
        }
    }
}

@Composable
private fun HoldChargeMiniGame(onCompleted: () -> Unit) {
    var progress by remember { mutableFloatStateOf(0f) }
    var holding by remember { mutableStateOf(false) }

    LaunchedEffect(holding) {
        while (holding && progress < 1f) {
            delay(30)
            progress = (progress + 0.025f).coerceAtMost(1f)
            if (progress >= 1f) {
                onCompleted()
            }
        }
    }

    LinearProgressIndicator(
        progress = { progress },
        color = MintEmerald,
        trackColor = SpaceSurface,
        modifier = Modifier
            .fillMaxWidth()
            .height(14.dp)
            .clip(RoundedCornerShape(7.dp))
    )

    Spacer(Modifier.height(6.dp))

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(58.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(if (holding) MintEmerald else ElectricCyan)
            .pointerInput(Unit) {
                detectTapGestures(
                    onPress = {
                        holding = true
                        tryAwaitRelease()
                        holding = false
                    }
                )
            },
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = lStr(R.string.task_hold_to_fill),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = SpaceVoid
        )
    }
}
