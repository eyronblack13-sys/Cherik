package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.automirrored.filled.Login
import androidx.compose.material.icons.filled.AddCircle
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Brush
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.SmartToy
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.AppLanguage
import com.example.data.ShadowCrewSettings
import com.example.engine.BotDifficulty
import com.example.engine.PracticeRolePref
import com.example.model.CharacterLoadout
import com.example.model.CosmeticsCatalog
import com.example.model.GameMapId
import com.example.model.GameMapsCatalog
import com.example.model.GameRoomDoc
import com.example.model.RoomPlayerDoc
import com.example.ui.components.CrewCharacterPreviewCanvas
import com.example.ui.theme.CosmicViolet
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.LaserCrimson
import com.example.ui.theme.MintEmerald
import com.example.ui.theme.NebulaMagenta
import com.example.ui.theme.SolarOrange
import com.example.ui.theme.SpaceBorder
import com.example.ui.theme.SpaceMidnight
import com.example.ui.theme.SpaceSurface
import com.example.ui.theme.SpaceSurfaceElevated
import com.example.ui.theme.SpaceVoid
import com.example.ui.theme.StarMuted
import com.example.ui.theme.StarWhite
import com.example.ui.theme.SunGold
import com.example.viewmodel.AppNavDestination
import com.example.viewmodel.OfflineSetupConfig
import com.example.viewmodel.UiState
import kotlin.math.roundToInt

@Composable
fun CosmicBackdrop(content: @Composable androidx.compose.foundation.layout.BoxScope.() -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(SpaceVoid)
    ) {
        Image(
            painter = painterResource(R.drawable.img_shadow_crew_bg),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxSize()
                .alpha(0.32f)
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(SpaceVoid.copy(alpha = 0.55f), SpaceMidnight.copy(alpha = 0.85f), SpaceVoid)
                    )
                )
        )
        content()
    }
}

@Composable
fun TopScreenHeader(
    title: String,
    onBack: () -> Unit,
    trailingContent: @Composable (() -> Unit)? = null
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
            IconButton(
                onClick = onBack,
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("header_back_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = lStr(R.string.back_cd),
                    tint = StarWhite
                )
            }
            Spacer(Modifier.width(6.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.headlineSmall,
                color = StarWhite,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        trailingContent?.invoke()
    }
}

@Composable
fun MainMenuScreen(
    settings: ShadowCrewSettings,
    isAuthenticated: Boolean,
    displayName: String,
    coins: Int,
    loadout: CharacterLoadout,
    activeReconnectRoom: GameRoomDoc?,
    onToggleLanguage: () -> Unit,
    onNavigate: (AppNavDestination) -> Unit,
    onRejoinRoom: (String) -> Unit,
    onRequestSignIn: () -> Unit,
    onExitGame: () -> Unit
) {
    val isFa = settings.language == AppLanguage.PERSIAN
    val preset = CosmeticsCatalog.presetById(loadout.presetId)

    CosmicBackdrop {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .widthIn(max = 620.dp)
                .align(Alignment.Center)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 18.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Top Utility Row: Language Toggle + Credits + Account Status
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = SpaceSurface,
                    border = BorderStroke(1.dp, SunGold.copy(alpha = 0.65f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(Icons.Default.Star, contentDescription = null, tint = SunGold, modifier = Modifier.size(18.dp))
                        Text(
                            text = "${formatLocalizedNumber(coins, settings.language)} ${lStr(R.string.coins_label)}",
                            style = MaterialTheme.typography.labelLarge,
                            color = SunGold
                        )
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    if (!isAuthenticated) {
                        OutlinedButton(
                            onClick = onRequestSignIn,
                            shape = RoundedCornerShape(50),
                            border = BorderStroke(1.dp, MintEmerald.copy(alpha = 0.7f)),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                            modifier = Modifier.testTag("menu_signin_chip")
                        ) {
                            Icon(Icons.AutoMirrored.Filled.Login, contentDescription = null, tint = MintEmerald, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(
                                text = if (isFa) "ورود" else "Sign In",
                                style = MaterialTheme.typography.labelMedium,
                                color = MintEmerald
                            )
                        }
                    }

                    Surface(
                        onClick = onToggleLanguage,
                        shape = RoundedCornerShape(50),
                        color = SpaceSurfaceElevated,
                        border = BorderStroke(1.dp, ElectricCyan.copy(alpha = 0.7f)),
                        modifier = Modifier.testTag("menu_language_button")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(Icons.Default.Language, contentDescription = lStr(R.string.menu_language), tint = ElectricCyan, modifier = Modifier.size(18.dp))
                            Text(
                                text = if (isFa) lStr(R.string.language_persian) else lStr(R.string.language_english),
                                style = MaterialTheme.typography.labelLarge,
                                color = StarWhite
                            )
                        }
                    }
                }
            }

            // Hero Character Showcase Card
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = SpaceMidnight.copy(alpha = 0.92f),
                border = BorderStroke(1.5.dp, ElectricCyan.copy(alpha = 0.45f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(104.dp)
                            .clip(RoundedCornerShape(20.dp))
                            .background(SpaceSurface),
                        contentAlignment = Alignment.Center
                    ) {
                        CrewCharacterPreviewCanvas(
                            loadout = loadout,
                            modifier = Modifier.size(92.dp),
                            animateWalk = true
                        )
                    }
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = lStr(R.string.app_name),
                            style = MaterialTheme.typography.headlineMedium,
                            color = ElectricCyan
                        )
                        Text(
                            text = lStr(R.string.app_subtitle),
                            style = MaterialTheme.typography.bodySmall,
                            color = StarMuted
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = displayName,
                            style = MaterialTheme.typography.titleLarge,
                            color = StarWhite,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = if (isFa) preset.titleFa else preset.titleEn,
                            style = MaterialTheme.typography.labelMedium,
                            color = SunGold
                        )
                    }
                }
            }

            // Active Room Reconnection Banner
            AnimatedVisibility(visible = activeReconnectRoom != null) {
                activeReconnectRoom?.let { room ->
                    Surface(
                        onClick = { onRejoinRoom(room.id) },
                        shape = RoundedCornerShape(18.dp),
                        color = MintEmerald.copy(alpha = 0.16f),
                        border = BorderStroke(1.5.dp, MintEmerald),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("rejoin_room_banner")
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                Icon(Icons.Default.Refresh, contentDescription = null, tint = MintEmerald)
                                Text(
                                    text = lStr(R.string.rejoin_active_room, room.roomCode),
                                    style = MaterialTheme.typography.titleMedium,
                                    color = StarWhite
                                )
                            }
                            Icon(Icons.Default.PlayArrow, contentDescription = null, tint = MintEmerald)
                        }
                    }
                }
            }

            // Primary Play Modes
            MenuPrimaryTile(
                title = lStr(R.string.menu_online_multiplayer),
                subtitle = if (isFa) "بازی ۴ تا ۱۵ نفره همزمان با بازیکنان واقعی" else "4–15 Player Real-Time Multiplayer",
                icon = Icons.Default.Public,
                accentColor = ElectricCyan,
                testTag = "menu_online_btn",
                onClick = { onNavigate(AppNavDestination.ONLINE_HUB) }
            )

            MenuPrimaryTile(
                title = lStr(R.string.menu_offline_practice),
                subtitle = if (isFa) "تمرین بدون نیاز به اینترنت مقابل ربات‌های هوشمند" else "Play anytime vs customizable AI bots",
                icon = Icons.Default.SmartToy,
                accentColor = MintEmerald,
                testTag = "menu_offline_btn",
                onClick = { onNavigate(AppNavDestination.OFFLINE_SETUP) }
            )

            // Secondary Grid (Create Room, Join Room, Character Studio, Shop, Settings, Language, Exit)
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                MenuGridButton(
                    title = lStr(R.string.menu_create_room),
                    icon = Icons.Default.AddCircle,
                    accent = SolarOrange,
                    modifier = Modifier.weight(1f).testTag("menu_create_room_btn"),
                    onClick = { onNavigate(AppNavDestination.CREATE_ROOM) }
                )
                MenuGridButton(
                    title = lStr(R.string.menu_join_room),
                    icon = Icons.AutoMirrored.Filled.Login,
                    accent = CosmicViolet,
                    modifier = Modifier.weight(1f).testTag("menu_join_room_btn"),
                    onClick = { onNavigate(AppNavDestination.JOIN_ROOM) }
                )
            }

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                MenuGridButton(
                    title = lStr(R.string.menu_customization),
                    icon = Icons.Default.Brush,
                    accent = NebulaMagenta,
                    modifier = Modifier.weight(1f).testTag("menu_custom_btn"),
                    onClick = { onNavigate(AppNavDestination.CUSTOMIZATION) }
                )
                MenuGridButton(
                    title = lStr(R.string.menu_shop),
                    icon = Icons.Default.ShoppingBag,
                    accent = SunGold,
                    modifier = Modifier.weight(1f).testTag("menu_shop_btn"),
                    onClick = { onNavigate(AppNavDestination.SHOP) }
                )
            }

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                MenuGridButton(
                    title = lStr(R.string.menu_settings),
                    icon = Icons.Default.Settings,
                    accent = ElectricCyan,
                    modifier = Modifier.weight(1f).testTag("menu_settings_btn"),
                    onClick = { onNavigate(AppNavDestination.SETTINGS) }
                )
                MenuGridButton(
                    title = lStr(R.string.menu_language),
                    icon = Icons.Default.Language,
                    accent = MintEmerald,
                    modifier = Modifier.weight(1f).testTag("menu_lang_tile_btn"),
                    onClick = onToggleLanguage
                )
            }

            OutlinedButton(
                onClick = onExitGame,
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, LaserCrimson.copy(alpha = 0.65f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("menu_exit_btn")
            ) {
                Icon(Icons.AutoMirrored.Filled.ExitToApp, contentDescription = null, tint = LaserCrimson)
                Spacer(Modifier.width(8.dp))
                Text(
                    text = lStr(R.string.menu_exit),
                    style = MaterialTheme.typography.titleMedium,
                    color = LaserCrimson
                )
            }
        }
    }
}

@Composable
private fun MenuPrimaryTile(
    title: String,
    subtitle: String,
    icon: ImageVector,
    accentColor: Color,
    testTag: String,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(20.dp),
        color = SpaceSurface,
        border = BorderStroke(1.5.dp, accentColor.copy(alpha = 0.7f)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag(testTag)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(50.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(accentColor.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = accentColor, modifier = Modifier.size(28.dp))
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleLarge, color = StarWhite)
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = StarMuted)
            }
            Icon(Icons.Default.PlayArrow, contentDescription = null, tint = accentColor)
        }
    }
}

@Composable
private fun MenuGridButton(
    title: String,
    icon: ImageVector,
    accent: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(18.dp),
        color = SpaceSurface,
        border = BorderStroke(1.dp, SpaceBorder),
        modifier = modifier.height(82.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(26.dp))
            Spacer(Modifier.height(6.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.labelLarge,
                color = StarWhite,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun OnlineHubScreen(
    language: AppLanguage,
    publicRoomsState: UiState<List<GameRoomDoc>>,
    isBusy: Boolean,
    errorMsg: String?,
    onQuickMatch: () -> Unit,
    onCreateRoom: () -> Unit,
    onJoinByCodeScreen: () -> Unit,
    onJoinRoomCode: (String) -> Unit,
    onDismissError: () -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    val isFa = language == AppLanguage.PERSIAN

    CosmicBackdrop {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .widthIn(max = 620.dp)
                .align(Alignment.Center)
        ) {
            TopScreenHeader(title = lStr(R.string.online_lobby_browser_title), onBack = onBack)

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                ErrorBanner(errorMsg = errorMsg, onDismiss = onDismissError)

                Button(
                    onClick = onQuickMatch,
                    enabled = !isBusy,
                    colors = ButtonDefaults.buttonColors(containerColor = ElectricCyan, contentColor = SpaceVoid),
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                        .testTag("quick_match_button")
                ) {
                    if (isBusy) {
                        CircularProgressIndicator(Modifier.size(22.dp), color = SpaceVoid, strokeWidth = 2.5.dp)
                    } else {
                        Icon(Icons.Default.Bolt, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text(lStr(R.string.public_matchmaking_btn), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    OutlinedButton(
                        onClick = onCreateRoom,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, SolarOrange),
                        modifier = Modifier.weight(1f).height(48.dp)
                    ) {
                        Icon(Icons.Default.AddCircle, contentDescription = null, tint = SolarOrange, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(lStr(R.string.menu_create_room), color = StarWhite, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                    OutlinedButton(
                        onClick = onJoinByCodeScreen,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, CosmicViolet),
                        modifier = Modifier.weight(1f).height(48.dp)
                    ) {
                        Icon(Icons.AutoMirrored.Filled.Login, contentDescription = null, tint = CosmicViolet, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(lStr(R.string.menu_join_room), color = StarWhite, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }

                Text(
                    text = lStr(R.string.public_rooms_header),
                    style = MaterialTheme.typography.titleMedium,
                    color = StarMuted
                )

                when (publicRoomsState) {
                    is UiState.Loading -> {
                        Box(Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator(color = ElectricCyan)
                        }
                    }
                    is UiState.Error -> {
                        Text(publicRoomsState.message, color = LaserCrimson, style = MaterialTheme.typography.bodyMedium)
                    }
                    is UiState.Success -> {
                        if (publicRoomsState.data.isEmpty()) {
                            Surface(
                                shape = RoundedCornerShape(18.dp),
                                color = SpaceSurface,
                                border = BorderStroke(1.dp, SpaceBorder),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = lStr(R.string.no_public_rooms),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = StarMuted,
                                    modifier = Modifier.padding(20.dp)
                                )
                            }
                        } else {
                            LazyColumn(
                                verticalArrangement = Arrangement.spacedBy(10.dp),
                                contentPadding = PaddingValues(bottom = 20.dp)
                            ) {
                                items(publicRoomsState.data, key = { it.id }) { room ->
                                    val mapDef = GameMapsCatalog.byId(GameMapId.fromKey(room.mapId))
                                    Surface(
                                        shape = RoundedCornerShape(18.dp),
                                        color = SpaceSurface,
                                        border = BorderStroke(1.dp, SpaceBorder),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(14.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(room.roomName, style = MaterialTheme.typography.titleMedium, color = StarWhite)
                                                Text(
                                                    text = "${if (isFa) mapDef.nameFa else mapDef.nameEn} • ${room.roomCode}",
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = ElectricCyan
                                                )
                                                Text(
                                                    text = lStr(R.string.players_count_fmt, room.memberUids.size, room.maxPlayers.toInt()),
                                                    style = MaterialTheme.typography.labelMedium,
                                                    color = StarMuted
                                                )
                                            }
                                            Button(
                                                onClick = { onJoinRoomCode(room.roomCode) },
                                                enabled = !isBusy,
                                                colors = ButtonDefaults.buttonColors(containerColor = MintEmerald, contentColor = SpaceVoid),
                                                shape = RoundedCornerShape(12.dp),
                                                modifier = Modifier.height(48.dp)
                                            ) {
                                                Text(if (isFa) "ورود" else "Join", fontWeight = FontWeight.Bold)
                                            }
                                        }
                                    }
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
fun CreateRoomScreen(
    language: AppLanguage,
    defaultImpostors: Int,
    isBusy: Boolean,
    errorMsg: String?,
    onCreate: (roomName: String, publicRoom: Boolean, mapId: GameMapId, maxPlayers: Int, impostors: Int) -> Unit,
    onDismissError: () -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    val defaultRoomTitle = lStr(R.string.room_name_default)
    var roomName by remember { mutableStateOf(defaultRoomTitle) }
    var isPublic by remember { mutableStateOf(true) }
    var selectedMap by remember { mutableStateOf(GameMapId.SPACE_STATION) }
    var maxPlayers by remember { mutableIntStateOf(10) }
    var impostors by remember { mutableIntStateOf(defaultImpostors.coerceIn(1, 3)) }

    CosmicBackdrop {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .widthIn(max = 600.dp)
                .align(Alignment.Center)
        ) {
            TopScreenHeader(title = lStr(R.string.menu_create_room), onBack = onBack)

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 18.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                ErrorBanner(errorMsg = errorMsg, onDismiss = onDismissError)

                OutlinedTextField(
                    value = roomName,
                    onValueChange = { if (it.length <= 40) roomName = it },
                    label = { Text(lStr(R.string.room_name_label)) },
                    singleLine = true,
                    colors = darkFieldColors(),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth().testTag("create_room_name_input")
                )

                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    FilterChip(
                        selected = isPublic,
                        onClick = { isPublic = true },
                        label = { Text(lStr(R.string.room_visibility_public)) },
                        leadingIcon = { Icon(Icons.Default.Public, contentDescription = null, modifier = Modifier.size(18.dp)) },
                        colors = darkChipColors(),
                        modifier = Modifier.weight(1f)
                    )
                    FilterChip(
                        selected = !isPublic,
                        onClick = { isPublic = false },
                        label = { Text(lStr(R.string.room_visibility_private)) },
                        leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null, modifier = Modifier.size(18.dp)) },
                        colors = darkChipColors(),
                        modifier = Modifier.weight(1f)
                    )
                }

                MapSelectorRow(language = language, selectedMap = selectedMap, onSelect = { selectedMap = it })

                Surface(shape = RoundedCornerShape(18.dp), color = SpaceSurface, border = BorderStroke(1.dp, SpaceBorder)) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            text = "${lStr(R.string.players_count_fmt, maxPlayers, 15)} (4–15)",
                            style = MaterialTheme.typography.titleMedium,
                            color = StarWhite
                        )
                        Slider(
                            value = maxPlayers.toFloat(),
                            onValueChange = { maxPlayers = it.roundToInt().coerceIn(4, 15) },
                            valueRange = 4f..15f,
                            steps = 10,
                            colors = SliderDefaults.colors(thumbColor = ElectricCyan, activeTrackColor = ElectricCyan)
                        )

                        Text(
                            text = "${lStr(R.string.impostor_count_label)}: ${formatLocalizedNumber(impostors, language)}",
                            style = MaterialTheme.typography.titleMedium,
                            color = StarWhite
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            for (count in 1..3) {
                                FilterChip(
                                    selected = impostors == count,
                                    onClick = { impostors = count },
                                    label = { Text(formatLocalizedNumber(count, language)) },
                                    colors = darkChipColors()
                                )
                            }
                        }
                    }
                }

                Button(
                    onClick = { onCreate(roomName, isPublic, selectedMap, maxPlayers, impostors) },
                    enabled = !isBusy,
                    colors = ButtonDefaults.buttonColors(containerColor = SolarOrange, contentColor = SpaceVoid),
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                        .testTag("create_lobby_submit")
                ) {
                    if (isBusy) {
                        CircularProgressIndicator(Modifier.size(22.dp), color = SpaceVoid)
                    } else {
                        Text(lStr(R.string.create_room_btn), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
fun JoinRoomScreen(
    language: AppLanguage,
    myActiveRooms: List<GameRoomDoc>,
    isBusy: Boolean,
    errorMsg: String?,
    onJoinByCode: (String) -> Unit,
    onRejoin: (String) -> Unit,
    onDismissError: () -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    var code by remember { mutableStateOf("") }

    CosmicBackdrop {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .widthIn(max = 560.dp)
                .align(Alignment.Center)
        ) {
            TopScreenHeader(title = lStr(R.string.menu_join_room), onBack = onBack)

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 18.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                ErrorBanner(errorMsg = errorMsg, onDismiss = onDismissError)

                OutlinedTextField(
                    value = code,
                    onValueChange = { input ->
                        code = input.uppercase().filter { it.isLetterOrDigit() }.take(8)
                    },
                    label = { Text(lStr(R.string.room_code_label)) },
                    placeholder = { Text(lStr(R.string.enter_room_code_hint)) },
                    singleLine = true,
                    colors = darkFieldColors(),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth().testTag("join_room_code_input")
                )

                Button(
                    onClick = { onJoinByCode(code) },
                    enabled = !isBusy && code.length >= 4,
                    colors = ButtonDefaults.buttonColors(containerColor = CosmicViolet, contentColor = StarWhite),
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .testTag("join_room_submit")
                ) {
                    if (isBusy) {
                        CircularProgressIndicator(Modifier.size(22.dp), color = StarWhite)
                    } else {
                        Text(lStr(R.string.join_by_code_btn), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    }
                }

                if (myActiveRooms.isNotEmpty()) {
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = if (language == AppLanguage.PERSIAN) "اتاق‌های فعال شما (اتصال مجدد)" else "Your Active Rooms (Reconnect)",
                        style = MaterialTheme.typography.titleMedium,
                        color = MintEmerald
                    )
                    myActiveRooms.forEach { room ->
                        Surface(
                            onClick = { onRejoin(room.id) },
                            shape = RoundedCornerShape(16.dp),
                            color = SpaceSurface,
                            border = BorderStroke(1.dp, MintEmerald.copy(alpha = 0.6f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(room.roomName, style = MaterialTheme.typography.titleMedium, color = StarWhite)
                                    Text(room.roomCode, style = MaterialTheme.typography.bodySmall, color = MintEmerald)
                                }
                                Icon(Icons.Default.Refresh, contentDescription = null, tint = MintEmerald)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun OnlineLobbyScreen(
    language: AppLanguage,
    room: GameRoomDoc?,
    players: List<RoomPlayerDoc>,
    currentUserId: String,
    isBusy: Boolean,
    errorMsg: String?,
    onUpdateSettings: (GameMapId, Boolean, Int, Int) -> Unit,
    onStartMatch: () -> Unit,
    onLeaveRoom: () -> Unit,
    onDismissError: () -> Unit
) {
    BackHandler(onBack = onLeaveRoom)
    val context = LocalContext.current
    val isFa = language == AppLanguage.PERSIAN
    var copiedFeedback by remember { mutableStateOf(false) }

    CosmicBackdrop {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .widthIn(max = 640.dp)
                .align(Alignment.Center)
        ) {
            TopScreenHeader(
                title = room?.roomName ?: lStr(R.string.app_name),
                onBack = onLeaveRoom,
                trailingContent = {
                    if (room != null) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = SpaceSurfaceElevated,
                            border = BorderStroke(1.dp, ElectricCyan)
                        ) {
                            Row(
                                modifier = Modifier
                                    .clickable {
                                        val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                        cm.setPrimaryClip(ClipData.newPlainText("room_code", room.roomCode))
                                        copiedFeedback = true
                                    }
                                    .padding(horizontal = 12.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(room.roomCode, style = MaterialTheme.typography.titleMedium, color = ElectricCyan)
                                Icon(Icons.Default.ContentCopy, contentDescription = null, tint = ElectricCyan, modifier = Modifier.size(16.dp))
                            }
                        }
                    }
                }
            )

            if (room == null) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = ElectricCyan)
                }
                return@CosmicBackdrop
            }

            val isHost = room.hostUid == currentUserId
            val currentMap = GameMapsCatalog.byId(GameMapId.fromKey(room.mapId))

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                ErrorBanner(errorMsg = errorMsg, onDismiss = onDismissError)

                if (copiedFeedback) {
                    Text(
                        text = lStr(R.string.copied_code_msg, room.roomCode),
                        style = MaterialTheme.typography.bodySmall,
                        color = MintEmerald
                    )
                }

                // Room Status & Invite Friends Bar
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = SpaceSurface,
                    border = BorderStroke(1.dp, SpaceBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (isFa) currentMap.nameFa else currentMap.nameEn,
                                style = MaterialTheme.typography.titleMedium,
                                color = ElectricCyan
                            )
                            Text(
                                text = lStr(R.string.players_count_fmt, players.size, room.maxPlayers.toInt()),
                                style = MaterialTheme.typography.bodyMedium,
                                color = StarMuted
                            )
                        }
                        OutlinedButton(
                            onClick = {
                                val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                    type = "text/plain"
                                    putExtra(Intent.EXTRA_TEXT, context.getString(R.string.invite_share_text, room.roomCode))
                                }
                                context.startActivity(Intent.createChooser(shareIntent, context.getString(R.string.invite_friends_btn)))
                            },
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, SunGold),
                            modifier = Modifier.height(48.dp)
                        ) {
                            Icon(Icons.Default.Share, contentDescription = null, tint = SunGold, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(lStr(R.string.invite_friends_btn), color = SunGold)
                        }
                    }
                }

                // Host Controls
                if (isHost) {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = SpaceMidnight,
                        border = BorderStroke(1.dp, SolarOrange.copy(alpha = 0.6f))
                    ) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            MapSelectorRow(
                                language = language,
                                selectedMap = currentMap.id,
                                onSelect = { newMap ->
                                    onUpdateSettings(newMap, room.publicRoom, room.maxPlayers.toInt(), room.impostorCount.toInt())
                                }
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                FilterChip(
                                    selected = room.publicRoom,
                                    onClick = {
                                        onUpdateSettings(currentMap.id, !room.publicRoom, room.maxPlayers.toInt(), room.impostorCount.toInt())
                                    },
                                    label = {
                                        Text(if (room.publicRoom) lStr(R.string.room_visibility_public) else lStr(R.string.room_visibility_private))
                                    },
                                    colors = darkChipColors()
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    for (imp in 1..3) {
                                        FilterChip(
                                            selected = room.impostorCount.toInt() == imp,
                                            onClick = {
                                                onUpdateSettings(currentMap.id, room.publicRoom, room.maxPlayers.toInt(), imp)
                                            },
                                            label = { Text("${formatLocalizedNumber(imp, language)} Imp") },
                                            colors = darkChipColors()
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Live Player Grid
                LazyVerticalGrid(
                    columns = GridCells.Adaptive(minSize = 140.dp),
                    modifier = Modifier.weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(players, key = { it.uid }) { player ->
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = SpaceSurface,
                            border = BorderStroke(1.dp, if (player.uid == room.hostUid) SunGold else SpaceBorder)
                        ) {
                            Row(
                                modifier = Modifier.padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                CrewCharacterPreviewCanvas(
                                    loadout = CharacterLoadout(
                                        colorId = player.colorId,
                                        hatId = player.hatId,
                                        costumeId = player.costumeId,
                                        accessoryId = player.accessoryId,
                                        skinId = player.skinId
                                    ),
                                    modifier = Modifier.size(44.dp)
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = player.displayName,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = StarWhite,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    if (player.uid == room.hostUid) {
                                        Text(
                                            text = lStr(R.string.host_badge),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = SunGold
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                if (players.size < 4) {
                    Text(
                        text = lStr(R.string.need_min_players),
                        style = MaterialTheme.typography.bodySmall,
                        color = SolarOrange
                    )
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 14.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = onLeaveRoom,
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.dp, LaserCrimson),
                        modifier = Modifier.weight(1f).height(52.dp)
                    ) {
                        Text(lStr(R.string.leave_room_btn), color = LaserCrimson)
                    }

                    if (isHost) {
                        Button(
                            onClick = onStartMatch,
                            enabled = !isBusy && players.size >= 4,
                            colors = ButtonDefaults.buttonColors(containerColor = MintEmerald, contentColor = SpaceVoid),
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier
                                .weight(1.4f)
                                .height(52.dp)
                                .testTag("lobby_start_match_btn")
                        ) {
                            Text(lStr(R.string.start_match_btn), fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun OfflineSetupScreen(
    language: AppLanguage,
    config: OfflineSetupConfig,
    onUpdateConfig: (OfflineSetupConfig) -> Unit,
    onLaunchPractice: () -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)

    CosmicBackdrop {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .widthIn(max = 600.dp)
                .align(Alignment.Center)
        ) {
            TopScreenHeader(title = lStr(R.string.offline_setup_title), onBack = onBack)

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 18.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                MapSelectorRow(
                    language = language,
                    selectedMap = config.mapId,
                    onSelect = { onUpdateConfig(config.copy(mapId = it)) }
                )

                Surface(shape = RoundedCornerShape(18.dp), color = SpaceSurface, border = BorderStroke(1.dp, SpaceBorder)) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(lStr(R.string.bot_difficulty_label), style = MaterialTheme.typography.titleMedium, color = StarWhite)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                            val diffs = listOf(
                                BotDifficulty.EASY to R.string.diff_easy,
                                BotDifficulty.NORMAL to R.string.diff_normal,
                                BotDifficulty.HARD to R.string.diff_hard
                            )
                            diffs.forEach { (diff, strRes) ->
                                FilterChip(
                                    selected = config.difficulty == diff,
                                    onClick = { onUpdateConfig(config.copy(difficulty = diff)) },
                                    label = { Text(lStr(strRes)) },
                                    colors = darkChipColors(),
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }

                        Text(
                            text = "${lStr(R.string.bot_count_label)}: ${formatLocalizedNumber(config.totalPlayers, language)}",
                            style = MaterialTheme.typography.titleMedium,
                            color = StarWhite
                        )
                        Slider(
                            value = config.totalPlayers.toFloat(),
                            onValueChange = {
                                val nextTotal = it.roundToInt().coerceIn(4, 15)
                                val maxImps = (nextTotal / 3).coerceAtLeast(1)
                                onUpdateConfig(config.copy(totalPlayers = nextTotal, impostorCount = config.impostorCount.coerceAtMost(maxImps)))
                            },
                            valueRange = 4f..15f,
                            steps = 10,
                            colors = SliderDefaults.colors(thumbColor = MintEmerald, activeTrackColor = MintEmerald)
                        )

                        Text(
                            text = "${lStr(R.string.impostor_count_label)}: ${formatLocalizedNumber(config.impostorCount, language)}",
                            style = MaterialTheme.typography.titleMedium,
                            color = StarWhite
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            val maxImps = (config.totalPlayers / 3).coerceIn(1, 3)
                            for (count in 1..maxImps) {
                                FilterChip(
                                    selected = config.impostorCount == count,
                                    onClick = { onUpdateConfig(config.copy(impostorCount = count)) },
                                    label = { Text(formatLocalizedNumber(count, language)) },
                                    colors = darkChipColors()
                                )
                            }
                        }

                        Text(lStr(R.string.practice_role_label), style = MaterialTheme.typography.titleMedium, color = StarWhite)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                            val roles = listOf(
                                PracticeRolePref.RANDOM to R.string.role_random,
                                PracticeRolePref.CREWMATE to R.string.role_crewmate,
                                PracticeRolePref.IMPOSTOR to R.string.role_impostor
                            )
                            roles.forEach { (pref, strRes) ->
                                FilterChip(
                                    selected = config.rolePref == pref,
                                    onClick = { onUpdateConfig(config.copy(rolePref = pref)) },
                                    label = { Text(lStr(strRes), maxLines = 1, overflow = TextOverflow.Ellipsis) },
                                    colors = darkChipColors(),
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }

                Button(
                    onClick = onLaunchPractice,
                    colors = ButtonDefaults.buttonColors(containerColor = MintEmerald, contentColor = SpaceVoid),
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                        .testTag("launch_offline_practice_btn")
                ) {
                    Icon(Icons.Default.PlayArrow, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text(lStr(R.string.launch_practice_btn), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun MapSelectorRow(
    language: AppLanguage,
    selectedMap: GameMapId,
    onSelect: (GameMapId) -> Unit
) {
    val isFa = language == AppLanguage.PERSIAN
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(lStr(R.string.select_map_label), style = MaterialTheme.typography.titleMedium, color = StarWhite)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
            GameMapsCatalog.all.forEach { map ->
                val isSelected = map.id == selectedMap
                Surface(
                    onClick = { onSelect(map.id) },
                    shape = RoundedCornerShape(16.dp),
                    color = if (isSelected) map.wallAccentColor.copy(alpha = 0.2f) else SpaceSurface,
                    border = BorderStroke(if (isSelected) 2.dp else 1.dp, if (isSelected) map.wallAccentColor else SpaceBorder),
                    modifier = Modifier.weight(1f).height(74.dp)
                ) {
                    Column(
                        modifier = Modifier.fillMaxSize().padding(8.dp),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            modifier = Modifier
                                .size(12.dp)
                                .clip(CircleShape)
                                .background(map.wallAccentColor)
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = if (isFa) map.nameFa else map.nameEn,
                            style = MaterialTheme.typography.labelMedium,
                            color = StarWhite,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ErrorBanner(errorMsg: String?, onDismiss: () -> Unit) {
    AnimatedVisibility(visible = !errorMsg.isNullOrBlank()) {
        Surface(
            onClick = onDismiss,
            shape = RoundedCornerShape(14.dp),
            color = LaserCrimson.copy(alpha = 0.18f),
            border = BorderStroke(1.dp, LaserCrimson),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = errorMsg.orEmpty(),
                style = MaterialTheme.typography.bodyMedium,
                color = StarWhite,
                modifier = Modifier.padding(12.dp)
            )
        }
    }
}

@Composable
fun darkFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = ElectricCyan,
    unfocusedBorderColor = SpaceBorder,
    focusedTextColor = StarWhite,
    unfocusedTextColor = StarWhite,
    focusedLabelColor = ElectricCyan,
    unfocusedLabelColor = StarMuted,
    cursorColor = ElectricCyan
)

@Composable
fun darkChipColors() = FilterChipDefaults.filterChipColors(
    selectedContainerColor = ElectricCyan.copy(alpha = 0.22f),
    selectedLabelColor = ElectricCyan,
    selectedLeadingIconColor = ElectricCyan,
    containerColor = SpaceSurface,
    labelColor = StarMuted
)
