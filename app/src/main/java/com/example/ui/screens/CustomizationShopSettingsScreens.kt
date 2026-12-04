package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Login
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.AppLanguage
import com.example.data.GraphicsQuality
import com.example.data.ShadowCrewSettings
import com.example.data.TouchPadSize
import com.example.model.CharacterLoadout
import com.example.model.CosmeticItem
import com.example.model.CosmeticsCatalog
import com.example.ui.components.CrewCharacterPreviewCanvas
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
import kotlin.math.roundToInt

@Composable
fun CustomizationAndShopScreen(
    isShopMode: Boolean,
    language: AppLanguage,
    initialName: String,
    initialLoadout: CharacterLoadout,
    coins: Int,
    ownedItems: Set<String>,
    onSaveLoadout: (String, CharacterLoadout) -> Unit,
    onPurchaseItem: (itemId: String, price: Int) -> Unit,
    onPlayClickSound: () -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    val isFa = language == AppLanguage.PERSIAN
    var selectedTab by remember(isShopMode) { mutableIntStateOf(if (isShopMode) 2 else 0) }
    var draftName by remember(initialName) { mutableStateOf(initialName) }
    var draftLoadout by remember(initialLoadout) { mutableStateOf(initialLoadout) }
    var statusBanner by remember { mutableStateOf<String?>(null) }

    val tabLabels = listOf(
        lStr(R.string.tab_presets),
        lStr(R.string.tab_colors),
        lStr(R.string.tab_hats),
        lStr(R.string.tab_costumes),
        lStr(R.string.tab_accessories),
        lStr(R.string.tab_skins)
    )

    val notEnoughCoinsMsg = lStr(R.string.not_enough_coins)
    val savedToastMsg = if (isFa) "ظاهر بازیکن ذخیره شد!" else "Loadout saved!"

    CosmicBackdrop {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .widthIn(max = 660.dp)
                .align(Alignment.Center)
        ) {
            TopScreenHeader(
                title = lStr(if (isShopMode) R.string.menu_shop else R.string.menu_customization),
                onBack = onBack,
                trailingContent = {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = SpaceSurface,
                        border = BorderStroke(1.dp, SunGold)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(Icons.Default.Star, contentDescription = null, tint = SunGold, modifier = Modifier.size(16.dp))
                            Text(formatLocalizedNumber(coins, language), style = MaterialTheme.typography.titleSmall, color = SunGold)
                        }
                    }
                }
            )

            // Live Preview + Name Editor
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = SpaceMidnight,
                border = BorderStroke(1.dp, SpaceBorder),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(96.dp)
                            .clip(RoundedCornerShape(18.dp))
                            .background(SpaceSurface),
                        contentAlignment = Alignment.Center
                    ) {
                        CrewCharacterPreviewCanvas(
                            loadout = draftLoadout,
                            modifier = Modifier.size(86.dp),
                            animateWalk = true
                        )
                    }

                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = draftName,
                            onValueChange = { if (it.length <= 30) draftName = it },
                            label = { Text(lStr(R.string.player_name_label)) },
                            singleLine = true,
                            colors = darkFieldColors(),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth().testTag("custom_player_name_input")
                        )

                        Button(
                            onClick = {
                                onPlayClickSound()
                                onSaveLoadout(draftName, draftLoadout)
                                statusBanner = savedToastMsg
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = ElectricCyan, contentColor = SpaceVoid),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth().height(46.dp).testTag("save_loadout_btn")
                        ) {
                            Icon(Icons.Default.Save, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(lStr(R.string.save_profile_btn), fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            AnimatedVisibility(visible = statusBanner != null) {
                Text(
                    text = statusBanner.orEmpty(),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MintEmerald,
                    modifier = Modifier.padding(horizontal = 18.dp, vertical = 6.dp)
                )
            }

            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                itemsIndexed(tabLabels) { idx, label ->
                    FilterChip(
                        selected = selectedTab == idx,
                        onClick = {
                            onPlayClickSound()
                            selectedTab = idx
                            statusBanner = null
                        },
                        label = { Text(label) },
                        colors = darkChipColors()
                    )
                }
            }

            when (selectedTab) {
                0 -> {
                    // 24 Character Presets Grid
                    LazyVerticalGrid(
                        columns = GridCells.Adaptive(minSize = 152.dp),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        items(CosmeticsCatalog.presets, key = { it.id }) { preset ->
                            val isSelected = draftLoadout.presetId == preset.id
                            val presetLoadout = CharacterLoadout(
                                presetId = preset.id,
                                colorId = preset.colorId,
                                hatId = preset.hatId,
                                costumeId = preset.costumeId,
                                accessoryId = preset.accessoryId,
                                skinId = preset.skinId
                            )
                            Surface(
                                onClick = {
                                    onPlayClickSound()
                                    // Equip preset color & owned pieces (and preview full preset; unlockable in tabs)
                                    val safeColor = if (preset.colorId in ownedItems || CosmeticsCatalog.colorById(preset.colorId).price == 0) preset.colorId else draftLoadout.colorId
                                    val safeHat = if (preset.hatId in ownedItems) preset.hatId else "hat_none"
                                    val safeCostume = if (preset.costumeId in ownedItems) preset.costumeId else "costume_suit"
                                    val safeAcc = if (preset.accessoryId in ownedItems) preset.accessoryId else "acc_none"
                                    val safeSkin = if (preset.skinId in ownedItems) preset.skinId else "skin_classic"
                                    val applied = CharacterLoadout(preset.id, safeColor, safeHat, safeCostume, safeAcc, safeSkin)
                                    draftLoadout = applied
                                    onSaveLoadout(draftName, applied)
                                    statusBanner = if (isFa) "شخصیت ${preset.nameFa} انتخاب شد" else "${preset.nameEn} selected"
                                },
                                shape = RoundedCornerShape(18.dp),
                                color = SpaceSurface,
                                border = BorderStroke(if (isSelected) 2.dp else 1.dp, if (isSelected) ElectricCyan else SpaceBorder)
                            ) {
                                Column(
                                    modifier = Modifier.padding(12.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    CrewCharacterPreviewCanvas(loadout = presetLoadout, modifier = Modifier.size(64.dp))
                                    Text(
                                        text = if (isFa) preset.nameFa else preset.nameEn,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = StarWhite,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = if (isFa) preset.titleFa else preset.titleEn,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = ElectricCyan,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }

                1 -> {
                    // Colors Grid
                    LazyVerticalGrid(
                        columns = GridCells.Adaptive(minSize = 152.dp),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        items(CosmeticsCatalog.colors, key = { it.id }) { colorOpt ->
                            val isOwned = colorOpt.price == 0 || colorOpt.id in ownedItems
                            val isEquipped = draftLoadout.colorId == colorOpt.id
                            Surface(
                                shape = RoundedCornerShape(18.dp),
                                color = SpaceSurface,
                                border = BorderStroke(if (isEquipped) 2.dp else 1.dp, if (isEquipped) ElectricCyan else SpaceBorder)
                            ) {
                                Column(
                                    modifier = Modifier.padding(12.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(44.dp)
                                            .clip(CircleShape)
                                            .background(colorOpt.primary)
                                            .border(2.dp, StarWhite.copy(alpha = 0.5f), CircleShape)
                                    )
                                    Text(
                                        text = if (isFa) colorOpt.nameFa else colorOpt.nameEn,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = StarWhite,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    ShopActionButton(
                                        isOwned = isOwned,
                                        isEquipped = isEquipped,
                                        price = colorOpt.price,
                                        language = language,
                                        onEquip = {
                                            onPlayClickSound()
                                            val updated = draftLoadout.copy(colorId = colorOpt.id)
                                            draftLoadout = updated
                                            onSaveLoadout(draftName, updated)
                                        },
                                        onBuy = {
                                            onPlayClickSound()
                                            if (coins >= colorOpt.price) {
                                                onPurchaseItem(colorOpt.id, colorOpt.price)
                                                val updated = draftLoadout.copy(colorId = colorOpt.id)
                                                draftLoadout = updated
                                                onSaveLoadout(draftName, updated)
                                            } else {
                                                statusBanner = notEnoughCoinsMsg
                                            }
                                        }
                                    )
                                }
                            }
                        }
                    }
                }

                else -> {
                    val itemsList: List<CosmeticItem> = when (selectedTab) {
                        2 -> CosmeticsCatalog.hats
                        3 -> CosmeticsCatalog.costumes
                        4 -> CosmeticsCatalog.accessories
                        else -> CosmeticsCatalog.skins
                    }
                    val equippedId = when (selectedTab) {
                        2 -> draftLoadout.hatId
                        3 -> draftLoadout.costumeId
                        4 -> draftLoadout.accessoryId
                        else -> draftLoadout.skinId
                    }

                    LazyVerticalGrid(
                        columns = GridCells.Adaptive(minSize = 158.dp),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        items(itemsList, key = { it.id }) { item ->
                            val isOwned = item.price == 0 || item.id in ownedItems
                            val isEquipped = equippedId == item.id
                            val previewLoadout = when (selectedTab) {
                                2 -> draftLoadout.copy(hatId = item.id)
                                3 -> draftLoadout.copy(costumeId = item.id)
                                4 -> draftLoadout.copy(accessoryId = item.id)
                                else -> draftLoadout.copy(skinId = item.id)
                            }
                            Surface(
                                shape = RoundedCornerShape(18.dp),
                                color = SpaceSurface,
                                border = BorderStroke(if (isEquipped) 2.dp else 1.dp, if (isEquipped) ElectricCyan else SpaceBorder)
                            ) {
                                Column(
                                    modifier = Modifier.padding(12.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    CrewCharacterPreviewCanvas(loadout = previewLoadout, modifier = Modifier.size(64.dp))
                                    Text(
                                        text = if (isFa) item.nameFa else item.nameEn,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = StarWhite,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    ShopActionButton(
                                        isOwned = isOwned,
                                        isEquipped = isEquipped,
                                        price = item.price,
                                        language = language,
                                        onEquip = {
                                            onPlayClickSound()
                                            draftLoadout = previewLoadout
                                            onSaveLoadout(draftName, previewLoadout)
                                        },
                                        onBuy = {
                                            onPlayClickSound()
                                            if (coins >= item.price) {
                                                onPurchaseItem(item.id, item.price)
                                                draftLoadout = previewLoadout
                                                onSaveLoadout(draftName, previewLoadout)
                                            } else {
                                                statusBanner = notEnoughCoinsMsg
                                            }
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ShopActionButton(
    isOwned: Boolean,
    isEquipped: Boolean,
    price: Int,
    language: AppLanguage,
    onEquip: () -> Unit,
    onBuy: () -> Unit
) {
    when {
        isEquipped -> {
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = MintEmerald.copy(alpha = 0.2f),
                border = BorderStroke(1.dp, MintEmerald),
                modifier = Modifier.fillMaxWidth().height(40.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxSize(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(Icons.Default.Check, contentDescription = null, tint = MintEmerald, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(lStr(R.string.equipped_label), style = MaterialTheme.typography.labelMedium, color = MintEmerald)
                }
            }
        }
        isOwned -> {
            OutlinedButton(
                onClick = onEquip,
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(1.dp, ElectricCyan),
                contentPadding = PaddingValues(horizontal = 8.dp),
                modifier = Modifier.fillMaxWidth().height(40.dp)
            ) {
                Text(lStr(R.string.equip_btn), style = MaterialTheme.typography.labelLarge, color = ElectricCyan)
            }
        }
        else -> {
            Button(
                onClick = onBuy,
                colors = ButtonDefaults.buttonColors(containerColor = SunGold, contentColor = SpaceVoid),
                shape = RoundedCornerShape(10.dp),
                contentPadding = PaddingValues(horizontal = 8.dp),
                modifier = Modifier.fillMaxWidth().height(40.dp)
            ) {
                Icon(Icons.Default.Lock, contentDescription = null, modifier = Modifier.size(14.dp))
                Spacer(Modifier.width(4.dp))
                Text(
                    text = lStr(R.string.buy_btn_fmt, formatLocalizedNumber(price, language)),
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
fun SettingsScreen(
    settings: ShadowCrewSettings,
    isAuthenticated: Boolean,
    userEmailOrName: String,
    onSetLanguage: (AppLanguage) -> Unit,
    onUpdateAudioAndGraphics: (GraphicsQuality?, Float?, Float?, Float?, TouchPadSize?) -> Unit,
    onUpdateMatchDefaults: (Int?, Int?, Int?) -> Unit,
    onSignIn: () -> Unit,
    onSignOut: () -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    val lang = settings.language

    CosmicBackdrop {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .widthIn(max = 600.dp)
                .align(Alignment.Center)
        ) {
            TopScreenHeader(title = lStr(R.string.settings_title), onBack = onBack)

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 18.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Language Selector
                SettingsSectionCard {
                    Text(lStr(R.string.menu_language), style = MaterialTheme.typography.titleMedium, color = StarWhite)
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                        FilterChip(
                            selected = lang == AppLanguage.ENGLISH,
                            onClick = { onSetLanguage(AppLanguage.ENGLISH) },
                            label = { Text(lStr(R.string.language_english)) },
                            colors = darkChipColors(),
                            modifier = Modifier.weight(1f).testTag("settings_lang_en")
                        )
                        FilterChip(
                            selected = lang == AppLanguage.PERSIAN,
                            onClick = { onSetLanguage(AppLanguage.PERSIAN) },
                            label = { Text(lStr(R.string.language_persian)) },
                            colors = darkChipColors(),
                            modifier = Modifier.weight(1f).testTag("settings_lang_fa")
                        )
                    }
                }

                // Graphics Quality
                SettingsSectionCard {
                    Text(lStr(R.string.graphics_quality_label), style = MaterialTheme.typography.titleMedium, color = StarWhite)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        listOf(
                            GraphicsQuality.LOW to R.string.gfx_low,
                            GraphicsQuality.MEDIUM to R.string.gfx_medium,
                            GraphicsQuality.HIGH to R.string.gfx_high
                        ).forEach { (gfx, labelId) ->
                            FilterChip(
                                selected = settings.graphicsQuality == gfx,
                                onClick = { onUpdateAudioAndGraphics(gfx, null, null, null, null) },
                                label = { Text(lStr(labelId), maxLines = 1, overflow = TextOverflow.Ellipsis) },
                                colors = darkChipColors(),
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }

                // Audio & Controls
                SettingsSectionCard {
                    Text(
                        text = "${lStr(R.string.music_volume_label)}: ${formatLocalizedNumber((settings.musicVolume * 100).roundToInt(), lang)}%",
                        style = MaterialTheme.typography.titleSmall,
                        color = StarWhite
                    )
                    Slider(
                        value = settings.musicVolume,
                        onValueChange = { onUpdateAudioAndGraphics(null, it, null, null, null) },
                        colors = SliderDefaults.colors(thumbColor = ElectricCyan, activeTrackColor = ElectricCyan)
                    )

                    Text(
                        text = "${lStr(R.string.sfx_volume_label)}: ${formatLocalizedNumber((settings.sfxVolume * 100).roundToInt(), lang)}%",
                        style = MaterialTheme.typography.titleSmall,
                        color = StarWhite
                    )
                    Slider(
                        value = settings.sfxVolume,
                        onValueChange = { onUpdateAudioAndGraphics(null, null, it, null, null) },
                        colors = SliderDefaults.colors(thumbColor = ElectricCyan, activeTrackColor = ElectricCyan)
                    )

                    Text(
                        text = "${lStr(R.string.sensitivity_label)}: ${formatLocalizedNumber((settings.joystickSensitivity * 100).roundToInt(), lang)}%",
                        style = MaterialTheme.typography.titleSmall,
                        color = StarWhite
                    )
                    Slider(
                        value = settings.joystickSensitivity,
                        onValueChange = { onUpdateAudioAndGraphics(null, null, null, it, null) },
                        valueRange = 0.6f..1.8f,
                        colors = SliderDefaults.colors(thumbColor = MintEmerald, activeTrackColor = MintEmerald)
                    )

                    Text(lStr(R.string.touch_size_label), style = MaterialTheme.typography.titleSmall, color = StarWhite)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        listOf(
                            TouchPadSize.COMPACT to R.string.touch_compact,
                            TouchPadSize.STANDARD to R.string.touch_standard,
                            TouchPadSize.LARGE to R.string.touch_large
                        ).forEach { (sz, labelId) ->
                            FilterChip(
                                selected = settings.touchPadSize == sz,
                                onClick = { onUpdateAudioAndGraphics(null, null, null, null, sz) },
                                label = { Text(lStr(labelId), maxLines = 1, overflow = TextOverflow.Ellipsis) },
                                colors = darkChipColors(),
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }

                // Match Rules Defaults
                SettingsSectionCard {
                    Text(
                        text = "${lStr(R.string.match_duration_label)}: ${lStr(R.string.minutes_fmt, settings.matchDurationSec / 60)}",
                        style = MaterialTheme.typography.titleSmall,
                        color = StarWhite
                    )
                    Slider(
                        value = (settings.matchDurationSec / 60).toFloat(),
                        onValueChange = { onUpdateMatchDefaults(it.roundToInt() * 60, null, null) },
                        valueRange = 2f..10f,
                        steps = 7,
                        colors = SliderDefaults.colors(thumbColor = SunGold, activeTrackColor = SunGold)
                    )

                    Text(
                        text = "${lStr(R.string.impostor_count_label)}: ${formatLocalizedNumber(settings.impostorCount, lang)}",
                        style = MaterialTheme.typography.titleSmall,
                        color = StarWhite
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        for (count in 1..3) {
                            FilterChip(
                                selected = settings.impostorCount == count,
                                onClick = { onUpdateMatchDefaults(null, count, null) },
                                label = { Text(formatLocalizedNumber(count, lang)) },
                                colors = darkChipColors()
                            )
                        }
                    }

                    Text(
                        text = "${lStr(R.string.voting_duration_label)}: ${lStr(R.string.seconds_fmt, settings.votingDurationSec)}",
                        style = MaterialTheme.typography.titleSmall,
                        color = StarWhite
                    )
                    Slider(
                        value = settings.votingDurationSec.toFloat(),
                        onValueChange = { onUpdateMatchDefaults(null, null, (it.roundToInt() / 5) * 5) },
                        valueRange = 20f..120f,
                        colors = SliderDefaults.colors(thumbColor = SunGold, activeTrackColor = SunGold)
                    )
                }

                // Account Management
                SettingsSectionCard {
                    if (isAuthenticated) {
                        Text(userEmailOrName, style = MaterialTheme.typography.bodyMedium, color = MintEmerald)
                        OutlinedButton(
                            onClick = onSignOut,
                            border = BorderStroke(1.dp, LaserCrimson),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth().height(48.dp)
                        ) {
                            Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null, tint = LaserCrimson)
                            Spacer(Modifier.width(8.dp))
                            Text(lStr(R.string.sign_out), color = LaserCrimson)
                        }
                    } else {
                        Button(
                            onClick = onSignIn,
                            colors = ButtonDefaults.buttonColors(containerColor = ElectricCyan, contentColor = SpaceVoid),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth().height(48.dp)
                        ) {
                            Icon(Icons.AutoMirrored.Filled.Login, contentDescription = null)
                            Spacer(Modifier.width(8.dp))
                            Text(lStr(R.string.sign_in_google), fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SettingsSectionCard(content: @Composable () -> Unit) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = SpaceSurface,
        border = BorderStroke(1.dp, SpaceBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            content()
        }
    }
}
