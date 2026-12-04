package com.example.model

import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color

enum class GameMapId(val key: String) {
    SPACE_STATION("SPACE_STATION"),
    RESEARCH_LAB("RESEARCH_LAB"),
    ABANDONED_FACILITY("ABANDONED_FACILITY");

    companion object {
        fun fromKey(key: String?): GameMapId =
            entries.firstOrNull { it.key == key } ?: SPACE_STATION
    }
}

enum class TaskMiniGameType {
    WIRES,
    KEYPAD,
    OXYGEN_FILTER,
    BIO_SCAN,
    FUEL_PRIME,
    SHIELD_CALIBRATE
}

enum class SabotageType(val key: String) {
    NONE("NONE"),
    LIGHTS("LIGHTS"),
    REACTOR("REACTOR"),
    OXYGEN("OXYGEN");

    companion object {
        fun fromKey(key: String?): SabotageType =
            entries.firstOrNull { it.key == key } ?: NONE
    }
}

data class MapRoomZone(
    val id: String,
    val nameEn: String,
    val nameFa: String,
    val rect: Rect, // normalized 0..1 coordinates
    val floorColor: Color,
    val accentColor: Color
)

data class MapTaskNode(
    val id: String,
    val nameEn: String,
    val nameFa: String,
    val x: Float,
    val y: Float,
    val type: TaskMiniGameType
)

data class MapVentNode(
    val id: String,
    val x: Float,
    val y: Float,
    val linkedVentIds: List<String>
)

data class MapSabotageRepairNode(
    val sabotageType: SabotageType,
    val nameEn: String,
    val nameFa: String,
    val x: Float,
    val y: Float
)

data class GameMapDefinition(
    val id: GameMapId,
    val nameEn: String,
    val nameFa: String,
    val bgVoidColor: Color,
    val corridorColor: Color,
    val wallAccentColor: Color,
    val rooms: List<MapRoomZone>,
    val corridors: List<Rect>,
    val tasks: List<MapTaskNode>,
    val vents: List<MapVentNode>,
    val sabotageNodes: List<MapSabotageRepairNode>,
    val meetingButtonX: Float,
    val meetingButtonY: Float,
    val spawnX: Float,
    val spawnY: Float
) {
    fun isWalkable(nx: Float, ny: Float): Boolean {
        if (nx < 0.04f || nx > 0.96f || ny < 0.04f || ny > 0.96f) return false
        if (rooms.any { it.rect.contains(androidx.compose.ui.geometry.Offset(nx, ny)) }) return true
        return corridors.any { it.contains(androidx.compose.ui.geometry.Offset(nx, ny)) }
    }
}

object GameMapsCatalog {

    val spaceStation = GameMapDefinition(
        id = GameMapId.SPACE_STATION,
        nameEn = "Space Station",
        nameFa = "ایستگاه فضایی",
        bgVoidColor = Color(0xFF050914),
        corridorColor = Color(0xFF16203D),
        wallAccentColor = Color(0xFF22E5FF),
        rooms = listOf(
            MapRoomZone("hub", "Central Hub", "تالار مرکزی", Rect(0.36f, 0.36f, 0.64f, 0.62f), Color(0xFF1E2B52), Color(0xFF22E5FF)),
            MapRoomZone("bridge", "Command Bridge", "پل فرماندهی", Rect(0.38f, 0.06f, 0.62f, 0.25f), Color(0xFF1A3159), Color(0xFF4DABF7)),
            MapRoomZone("reactor", "Reactor Core", "هسته راکتور", Rect(0.06f, 0.36f, 0.25f, 0.64f), Color(0xFF2C1D3D), Color(0xFFFF4D6D)),
            MapRoomZone("medbay", "MedBay", "بخش درمان", Rect(0.08f, 0.08f, 0.28f, 0.26f), Color(0xFF15383E), Color(0xFF2EF29B)),
            MapRoomZone("navigation", "Navigation", "ناوبری", Rect(0.75f, 0.36f, 0.94f, 0.64f), Color(0xFF1B2B4E), Color(0xFFFFD147)),
            MapRoomZone("storage", "Cargo Bay", "انبار بار", Rect(0.36f, 0.74f, 0.64f, 0.94f), Color(0xFF272642), Color(0xFFFF8A47)),
            MapRoomZone("shields", "Defense Grid", "سپر دفاعی", Rect(0.73f, 0.73f, 0.93f, 0.92f), Color(0xFF1B334D), Color(0xFF22E5FF))
        ),
        corridors = listOf(
            Rect(0.45f, 0.23f, 0.55f, 0.38f), // Bridge <-> Hub
            Rect(0.23f, 0.45f, 0.38f, 0.55f), // Reactor <-> Hub
            Rect(0.62f, 0.45f, 0.77f, 0.55f), // Hub <-> Nav
            Rect(0.45f, 0.60f, 0.55f, 0.76f), // Hub <-> Storage
            Rect(0.14f, 0.24f, 0.22f, 0.38f), // MedBay <-> Reactor
            Rect(0.26f, 0.14f, 0.40f, 0.21f), // MedBay <-> Bridge
            Rect(0.62f, 0.79f, 0.75f, 0.87f), // Storage <-> Shields
            Rect(0.80f, 0.62f, 0.88f, 0.75f)  // Nav <-> Shields
        ),
        tasks = listOf(
            MapTaskNode("st_wires", "Connect Power Wires", "اتصال سیم‌های برق", 0.50f, 0.84f, TaskMiniGameType.WIRES),
            MapTaskNode("st_keypad", "Enter Reactor Code", "رمز راکتور", 0.14f, 0.50f, TaskMiniGameType.KEYPAD),
            MapTaskNode("st_oxygen", "Align Oxygen Filters", "فیلتر اکسیژن", 0.85f, 0.48f, TaskMiniGameType.OXYGEN_FILTER),
            MapTaskNode("st_bioscan", "Run Bio-Sample Scan", "اسکن زیستی", 0.17f, 0.16f, TaskMiniGameType.BIO_SCAN),
            MapTaskNode("st_fuel", "Prime Fuel Thrusters", "سوخت‌گیری", 0.50f, 0.13f, TaskMiniGameType.FUEL_PRIME),
            MapTaskNode("st_shields", "Calibrate Shields", "تنظیم سپر", 0.84f, 0.83f, TaskMiniGameType.SHIELD_CALIBRATE)
        ),
        vents = listOf(
            MapVentNode("sv_1", 0.11f, 0.12f, listOf("sv_2", "sv_3")),
            MapVentNode("sv_2", 0.11f, 0.58f, listOf("sv_1", "sv_4")),
            MapVentNode("sv_3", 0.88f, 0.41f, listOf("sv_1", "sv_4")),
            MapVentNode("sv_4", 0.88f, 0.88f, listOf("sv_2", "sv_3"))
        ),
        sabotageNodes = listOf(
            MapSabotageRepairNode(SabotageType.LIGHTS, "Restore Power", "تعمیر برق", 0.41f, 0.80f),
            MapSabotageRepairNode(SabotageType.REACTOR, "Stabilize Reactor", "تثبیت راکتور", 0.19f, 0.42f),
            MapSabotageRepairNode(SabotageType.OXYGEN, "Purge O2 Tank", "تصفیه اکسیژن", 0.80f, 0.57f)
        ),
        meetingButtonX = 0.50f,
        meetingButtonY = 0.49f,
        spawnX = 0.50f,
        spawnY = 0.55f
    )

    val researchLab = GameMapDefinition(
        id = GameMapId.RESEARCH_LAB,
        nameEn = "Secret Research Lab",
        nameFa = "آزمایشگاه سری تحقیقات",
        bgVoidColor = Color(0xFF041014),
        corridorColor = Color(0xFF112930),
        wallAccentColor = Color(0xFF2EF29B),
        rooms = listOf(
            MapRoomZone("atrium", "Bio-Dome Atrium", "گنبد زیستی", Rect(0.35f, 0.38f, 0.65f, 0.63f), Color(0xFF14383B), Color(0xFF2EF29B)),
            MapRoomZone("cryo", "Cryo Vault", "انبار برودتی", Rect(0.06f, 0.08f, 0.28f, 0.30f), Color(0xFF11354D), Color(0xFF4CE8FF)),
            MapRoomZone("laser", "Laser Core", "هسته لیزر", Rect(0.72f, 0.08f, 0.94f, 0.30f), Color(0xFF2C1E45), Color(0xFFFF49B0)),
            MapRoomZone("specimen", "Specimen Bay", "بخش نمونه‌ها", Rect(0.06f, 0.66f, 0.28f, 0.92f), Color(0xFF1B3A2C), Color(0xFFA7FF33)),
            MapRoomZone("servers", "Quantum Servers", "سرور کوانتومی", Rect(0.72f, 0.66f, 0.94f, 0.92f), Color(0xFF162B47), Color(0xFF22E5FF)),
            MapRoomZone("quarantine", "Quarantine", "قرنطینه", Rect(0.37f, 0.07f, 0.63f, 0.25f), Color(0xFF2B2C20), Color(0xFFFFD147))
        ),
        corridors = listOf(
            Rect(0.45f, 0.23f, 0.55f, 0.40f),
            Rect(0.26f, 0.14f, 0.39f, 0.22f),
            Rect(0.61f, 0.14f, 0.74f, 0.22f),
            Rect(0.14f, 0.28f, 0.22f, 0.68f),
            Rect(0.78f, 0.28f, 0.86f, 0.68f),
            Rect(0.26f, 0.48f, 0.37f, 0.56f),
            Rect(0.63f, 0.48f, 0.74f, 0.56f),
            Rect(0.26f, 0.75f, 0.74f, 0.84f)
        ),
        tasks = listOf(
            MapTaskNode("rl_bioscan", "Analyze Specimen", "بررسی نمونه زیستی", 0.16f, 0.80f, TaskMiniGameType.BIO_SCAN),
            MapTaskNode("rl_keypad", "Unlock Cryo Seal", "رمز محفظه کرایو", 0.15f, 0.16f, TaskMiniGameType.KEYPAD),
            MapTaskNode("rl_wires", "Route Quantum Power", "مسیر سیم کوانتومی", 0.84f, 0.80f, TaskMiniGameType.WIRES),
            MapTaskNode("rl_shields", "Focus Laser Array", "تنظیم آرایه لیزر", 0.84f, 0.17f, TaskMiniGameType.SHIELD_CALIBRATE),
            MapTaskNode("rl_oxygen", "Purge Quarantine Air", "تهویه قرنطینه", 0.50f, 0.13f, TaskMiniGameType.OXYGEN_FILTER),
            MapTaskNode("rl_fuel", "Charge Bio-Cell", "شارژ سلول زیستی", 0.50f, 0.79f, TaskMiniGameType.FUEL_PRIME)
        ),
        vents = listOf(
            MapVentNode("rv_1", 0.22f, 0.12f, listOf("rv_2", "rv_3")),
            MapVentNode("rv_2", 0.78f, 0.12f, listOf("rv_1", "rv_4")),
            MapVentNode("rv_3", 0.12f, 0.86f, listOf("rv_1", "rv_4")),
            MapVentNode("rv_4", 0.88f, 0.86f, listOf("rv_2", "rv_3"))
        ),
        sabotageNodes = listOf(
            MapSabotageRepairNode(SabotageType.LIGHTS, "Fix Lab Grid", "تعمیر شبکه برق", 0.76f, 0.73f),
            MapSabotageRepairNode(SabotageType.REACTOR, "Cool Laser Core", "خنک‌سازی لیزر", 0.77f, 0.23f),
            MapSabotageRepairNode(SabotageType.OXYGEN, "Seal Bio-Vents", "تنظیم اکسیژن", 0.44f, 0.18f)
        ),
        meetingButtonX = 0.50f,
        meetingButtonY = 0.50f,
        spawnX = 0.50f,
        spawnY = 0.57f
    )

    val abandonedFacility = GameMapDefinition(
        id = GameMapId.ABANDONED_FACILITY,
        nameEn = "Abandoned Space Facility",
        nameFa = "تأسیسات متروکه فضایی",
        bgVoidColor = Color(0xFF120909),
        corridorColor = Color(0xFF2B1C1E),
        wallAccentColor = Color(0xFFFF8A3D),
        rooms = listOf(
            MapRoomZone("courtyard", "Ruined Core Deck", "عرشه متروکه", Rect(0.36f, 0.36f, 0.64f, 0.62f), Color(0xFF332122), Color(0xFFFF8A3D)),
            MapRoomZone("dock", "Broken Airlock", "هوابند شکسته", Rect(0.06f, 0.36f, 0.24f, 0.64f), Color(0xFF29212E), Color(0xFFFF4D6D)),
            MapRoomZone("boiler", "Rust Generator", "مولد زنگ‌زده", Rect(0.08f, 0.72f, 0.34f, 0.93f), Color(0xFF3A2419), Color(0xFFFFB830)),
            MapRoomZone("archive", "Dark Archive", "بایگانی تاریک", Rect(0.66f, 0.72f, 0.92f, 0.93f), Color(0xFF231F36), Color(0xFF9E6BFF)),
            MapRoomZone("observatory", "Cracked Dome", "رصدخانه ترک‌خورده", Rect(0.34f, 0.06f, 0.66f, 0.25f), Color(0xFF1F273B), Color(0xFF22E5FF)),
            MapRoomZone("escape", "Escape Bay", "سکوی فرار", Rect(0.76f, 0.36f, 0.94f, 0.64f), Color(0xFF2D2520), Color(0xFF2EF29B))
        ),
        corridors = listOf(
            Rect(0.46f, 0.23f, 0.54f, 0.38f),
            Rect(0.22f, 0.45f, 0.38f, 0.54f),
            Rect(0.62f, 0.45f, 0.78f, 0.54f),
            Rect(0.14f, 0.62f, 0.22f, 0.74f),
            Rect(0.80f, 0.62f, 0.88f, 0.74f),
            Rect(0.32f, 0.78f, 0.68f, 0.87f),
            Rect(0.45f, 0.60f, 0.55f, 0.80f)
        ),
        tasks = listOf(
            MapTaskNode("af_fuel", "Restart Rust Boiler", "روشن کردن مولد", 0.20f, 0.83f, TaskMiniGameType.FUEL_PRIME),
            MapTaskNode("af_wires", "Patch Old Relays", "تعمیر سیم‌کشی قدیمی", 0.80f, 0.83f, TaskMiniGameType.WIRES),
            MapTaskNode("af_oxygen", "Seal Airlock Leak", "بستن نشتی هوابند", 0.13f, 0.49f, TaskMiniGameType.OXYGEN_FILTER),
            MapTaskNode("af_shields", "Align Telescope Dish", "تنظیم رصدخانه", 0.50f, 0.14f, TaskMiniGameType.SHIELD_CALIBRATE),
            MapTaskNode("af_keypad", "Unlock Escape Hatch", "رمز سکوی فرار", 0.86f, 0.49f, TaskMiniGameType.KEYPAD),
            MapTaskNode("af_bioscan", "Scan Dust Spores", "اسکن هاگ‌های فضا", 0.50f, 0.72f, TaskMiniGameType.BIO_SCAN)
        ),
        vents = listOf(
            MapVentNode("av_1", 0.38f, 0.11f, listOf("av_2", "av_3")),
            MapVentNode("av_2", 0.12f, 0.88f, listOf("av_1", "av_4")),
            MapVentNode("av_3", 0.88f, 0.42f, listOf("av_1", "av_4")),
            MapVentNode("av_4", 0.88f, 0.88f, listOf("av_2", "av_3"))
        ),
        sabotageNodes = listOf(
            MapSabotageRepairNode(SabotageType.LIGHTS, "Restore Emergency Lamp", "روشنایی اضطراری", 0.26f, 0.77f),
            MapSabotageRepairNode(SabotageType.REACTOR, "Vent Boiler Steam", "تخلیه بخار راکتور", 0.18f, 0.88f),
            MapSabotageRepairNode(SabotageType.OXYGEN, "Pressurize Airlock", "فشرده‌سازی اکسیژن", 0.16f, 0.56f)
        ),
        meetingButtonX = 0.50f,
        meetingButtonY = 0.49f,
        spawnX = 0.50f,
        spawnY = 0.55f
    )

    val all: List<GameMapDefinition> = listOf(spaceStation, researchLab, abandonedFacility)

    fun byId(id: GameMapId): GameMapDefinition =
        all.firstOrNull { it.id == id } ?: spaceStation
}
