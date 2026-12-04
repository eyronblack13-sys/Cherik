package com.example.model

import androidx.compose.ui.graphics.Color

enum class CosmeticCategory {
    COLOR,
    HAT,
    COSTUME,
    ACCESSORY,
    SKIN
}

data class CrewColorOption(
    val id: String,
    val nameEn: String,
    val nameFa: String,
    val primary: Color,
    val shadow: Color,
    val price: Int = 0
)

data class CosmeticItem(
    val id: String,
    val category: CosmeticCategory,
    val nameEn: String,
    val nameFa: String,
    val price: Int
)

data class CharacterPreset(
    val id: String,
    val nameEn: String,
    val nameFa: String,
    val titleEn: String,
    val titleFa: String,
    val colorId: String,
    val hatId: String,
    val costumeId: String,
    val accessoryId: String,
    val skinId: String
)

data class CharacterLoadout(
    val presetId: String = "preset_01",
    val colorId: String = "color_cyan",
    val hatId: String = "hat_none",
    val costumeId: String = "costume_suit",
    val accessoryId: String = "acc_none",
    val skinId: String = "skin_classic"
)

object CosmeticsCatalog {
    val colors: List<CrewColorOption> = listOf(
        CrewColorOption("color_cyan", "Cyber Cyan", "فیروزه‌ای سایبری", Color(0xFF1CE8FF), Color(0xFF0A859C)),
        CrewColorOption("color_crimson", "Nova Crimson", "زرشکی نوا", Color(0xFFFF3B5C), Color(0xFF9E112C)),
        CrewColorOption("color_mint", "Bio Mint", "نعنایی زیستی", Color(0xFF2BF296), Color(0xFF0E8F55)),
        CrewColorOption("color_amber", "Solar Amber", "کهربایی خورشیدی", Color(0xFFFFB830), Color(0xFFA66B08)),
        CrewColorOption("color_violet", "Void Violet", "بنفش کیهانی", Color(0xFF9E6BFF), Color(0xFF5328A8)),
        CrewColorOption("color_coral", "Flare Coral", "مرجانی", Color(0xFFFF7247), Color(0xFFA63614)),
        CrewColorOption("color_rose", "Nebula Rose", "سرخابی سحابی", Color(0xFFFF49B0), Color(0xFF9C1463)),
        CrewColorOption("color_lime", "Acid Lime", "لیمویی", Color(0xFFA7FF33), Color(0xFF5A9908), price = 80),
        CrewColorOption("color_cobalt", "Deep Cobalt", "لاجوردی", Color(0xFF3E7BFA), Color(0xFF193C94), price = 80),
        CrewColorOption("color_gold", "Astral Gold", "طلایی کیهانی", Color(0xFFFFE066), Color(0xFFB38E1B), price = 150),
        CrewColorOption("color_teal", "Cryo Teal", "سبز آبی", Color(0xFF14D9C4), Color(0xFF087569), price = 100),
        CrewColorOption("color_obsidian", "Shadow Slate", "سایه خاکستری", Color(0xFF6B7AA1), Color(0xFF313B59), price = 120)
    )

    val hats: List<CosmeticItem> = listOf(
        CosmeticItem("hat_none", CosmeticCategory.HAT, "No Helmet Crest", "بدون کلاه", 0),
        CosmeticItem("hat_antenna", CosmeticCategory.HAT, "Comms Antenna", "آنتن مخابرات", 0),
        CosmeticItem("hat_cap", CosmeticCategory.HAT, "Captain Cap", "کلاه کاپیتان", 90),
        CosmeticItem("hat_beanie", CosmeticCategory.HAT, "Orbit Beanie", "کلاه بافتنی مداری", 75),
        CosmeticItem("hat_crown", CosmeticCategory.HAT, "Nebula Crown", "تاج سحابی", 220),
        CosmeticItem("hat_horns", CosmeticCategory.HAT, "Plasma Horns", "شاخ پلاسمایی", 180),
        CosmeticItem("hat_wizard", CosmeticCategory.HAT, "Astral Hood", "کلاه جادویی ستاره", 200),
        CosmeticItem("hat_halo", CosmeticCategory.HAT, "Photon Halo", "هاله فوتونی", 250)
    )

    val costumes: List<CosmeticItem> = listOf(
        CosmeticItem("costume_suit", CosmeticCategory.COSTUME, "Standard EVA Suit", "لباس فضایی استاندارد", 0),
        CosmeticItem("costume_lab", CosmeticCategory.COSTUME, "Research Lab Coat", "روپوش آزمایشگاهی", 0),
        CosmeticItem("costume_armor", CosmeticCategory.COSTUME, "Vanguard Armor", "زره پیشتاز", 140),
        CosmeticItem("costume_stealth", CosmeticCategory.COSTUME, "Shadow Ninja Gear", "لباس نینجا سایه", 190),
        CosmeticItem("costume_pilot", CosmeticCategory.COSTUME, "Ace Pilot Jacket", "کت خلبانی", 130),
        CosmeticItem("costume_hazmat", CosmeticCategory.COSTUME, "Cryo Hazmat", "لباس ایمنی کرایو", 160)
    )

    val accessories: List<CosmeticItem> = listOf(
        CosmeticItem("acc_none", CosmeticCategory.ACCESSORY, "Standard Pack", "کوله استاندارد", 0),
        CosmeticItem("acc_visor", CosmeticCategory.ACCESSORY, "Holo Scanner", "اسکنر هولوگرام", 0),
        CosmeticItem("acc_scarf", CosmeticCategory.ACCESSORY, "Zero-G Scarf", "شال بی‌وزنی", 110),
        CosmeticItem("acc_wings", CosmeticCategory.ACCESSORY, "Thruster Fins", "بالک پیشران", 210),
        CosmeticItem("acc_drone", CosmeticCategory.ACCESSORY, "Mini Companion Bot", "ربات همراه کوچک", 280),
        CosmeticItem("acc_cape", CosmeticCategory.ACCESSORY, "Commander Cape", "شنل فرماندهی", 240)
    )

    val skins: List<CosmeticItem> = listOf(
        CosmeticItem("skin_classic", CosmeticCategory.SKIN, "Classic Matte", "مات کلاسیک", 0),
        CosmeticItem("skin_neon", CosmeticCategory.SKIN, "Neon Circuit", "مدار نئونی", 150),
        CosmeticItem("skin_chrome", CosmeticCategory.SKIN, "Liquid Chrome", "کروم براق", 180),
        CosmeticItem("skin_shadow", CosmeticCategory.SKIN, "Shadow Mist", "مه سایه", 220),
        CosmeticItem("skin_galaxy", CosmeticCategory.SKIN, "Stardust Galaxy", "کهکشان پرستاره", 260),
        CosmeticItem("skin_bioglow", CosmeticCategory.SKIN, "Bio-Luminescent", "درخشش زیستی", 200)
    )

    val allShopItems: List<CosmeticItem> = hats + costumes + accessories + skins

    val defaultOwnedIds: List<String> = listOf(
        "color_cyan", "color_crimson", "color_mint", "color_amber", "color_violet", "color_coral", "color_rose",
        "hat_none", "hat_antenna",
        "costume_suit", "costume_lab",
        "acc_none", "acc_visor",
        "skin_classic"
    )

    // 24 distinct original character designs
    val presets: List<CharacterPreset> = listOf(
        CharacterPreset("preset_01", "Kaelen", "کایلن", "Station Scout", "دیده‌بان ایستگاه", "color_cyan", "hat_antenna", "costume_suit", "acc_visor", "skin_classic"),
        CharacterPreset("preset_02", "Darya", "دریا", "Reactor Engineer", "مهندس راکتور", "color_crimson", "hat_cap", "costume_pilot", "acc_scarf", "skin_neon"),
        CharacterPreset("preset_03", "Soren", "سورن", "Bio Researcher", "پژوهشگر زیستی", "color_mint", "hat_none", "costume_lab", "acc_visor", "skin_bioglow"),
        CharacterPreset("preset_04", "Nava", "نوا", "Void Navigator", "ناوبر خلأ", "color_violet", "hat_wizard", "costume_stealth", "acc_cape", "skin_galaxy"),
        CharacterPreset("preset_05", "Arash", "آرش", "Security Chief", "رئیس امنیت", "color_cobalt", "hat_cap", "costume_armor", "acc_drone", "skin_chrome"),
        CharacterPreset("preset_06", "Tala", "طلا", "Solar Mechanic", "مکانیک خورشیدی", "color_amber", "hat_beanie", "costume_hazmat", "acc_none", "skin_classic"),
        CharacterPreset("preset_07", "Ramin", "رامین", "Shadow Operative", "مأمور سایه", "color_obsidian", "hat_horns", "costume_stealth", "acc_cape", "skin_shadow"),
        CharacterPreset("preset_08", "Parisa", "پریسا", "Cryo Specialist", "متخصص برودتی", "color_teal", "hat_halo", "costume_lab", "acc_wings", "skin_bioglow"),
        CharacterPreset("preset_09", "Cyrus", "سیروس", "Orbital Captain", "کاپیتان مدار", "color_gold", "hat_crown", "costume_armor", "acc_cape", "skin_chrome"),
        CharacterPreset("preset_10", "Mina", "مینا", "Comms Officer", "افسر مخابرات", "color_rose", "hat_antenna", "costume_pilot", "acc_drone", "skin_neon"),
        CharacterPreset("preset_11", "Zarek", "زارک", "Hazard Diver", "غواص فضا", "color_coral", "hat_none", "costume_hazmat", "acc_wings", "skin_classic"),
        CharacterPreset("preset_12", "Laleh", "لاله", "Astro Botanist", "گیاه‌شناس فضایی", "color_lime", "hat_beanie", "costume_lab", "acc_scarf", "skin_bioglow"),
        CharacterPreset("preset_13", "Vahid", "وحید", "Hull Technician", "تکنسین بدنه", "color_amber", "hat_cap", "costume_suit", "acc_none", "skin_chrome"),
        CharacterPreset("preset_14", "Setareh", "ستاره", "Star Cartographer", "نقشه‌کش ستاره", "color_violet", "hat_halo", "costume_pilot", "acc_wings", "skin_galaxy"),
        CharacterPreset("preset_15", "Omid", "امید", "MedBay Medic", "پزشک بخش درمان", "color_mint", "hat_none", "costume_lab", "acc_drone", "skin_classic"),
        CharacterPreset("preset_16", "Shirin", "شیرین", "Stealth Hacker", "هکر مخفی", "color_rose", "hat_horns", "costume_stealth", "acc_visor", "skin_neon"),
        CharacterPreset("preset_17", "Farhad", "فرهاد", "Core Guardian", "نگهبان هسته", "color_crimson", "hat_none", "costume_armor", "acc_cape", "skin_shadow"),
        CharacterPreset("preset_18", "Yalda", "یلدا", "Night Watcher", "نگهبان شب", "color_obsidian", "hat_wizard", "costume_stealth", "acc_scarf", "skin_galaxy"),
        CharacterPreset("preset_19", "Babak", "بابک", "Fuel Quartermaster", "مسئول سوخت", "color_coral", "hat_beanie", "costume_hazmat", "acc_none", "skin_classic"),
        CharacterPreset("preset_20", "Niloo", "نیلو", "Quantum Analyst", "تحلیلگر کوانتوم", "color_cyan", "hat_halo", "costume_lab", "acc_visor", "skin_neon"),
        CharacterPreset("preset_21", "Kaveh", "کاوه", "Vanguard Striker", "ضربه‌زن پیشتاز", "color_cobalt", "hat_horns", "costume_armor", "acc_wings", "skin_chrome"),
        CharacterPreset("preset_22", "Afarin", "آفرین", "Solar Sovereign", "فرمانروای خورشید", "color_gold", "hat_crown", "costume_pilot", "acc_drone", "skin_galaxy"),
        CharacterPreset("preset_23", "Behrad", "بهراد", "Vent Crawler", "متخصص تهویه", "color_teal", "hat_antenna", "costume_stealth", "acc_none", "skin_shadow"),
        CharacterPreset("preset_24", "Roya", "رویا", "Nebula Dreamer", "رؤیاپرداز سحابی", "color_lime", "hat_wizard", "costume_suit", "acc_scarf", "skin_bioglow")
    )

    fun colorById(id: String): CrewColorOption = colors.firstOrNull { it.id == id } ?: colors.first()
    fun itemById(id: String): CosmeticItem? = allShopItems.firstOrNull { it.id == id }
    fun presetById(id: String): CharacterPreset = presets.firstOrNull { it.id == id } ?: presets.first()
}
