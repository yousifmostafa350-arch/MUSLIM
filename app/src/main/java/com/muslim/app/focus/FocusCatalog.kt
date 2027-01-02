package com.muslim.app.focus

/** Categories used to organise the city shop. */
enum class CityCategory(val key: String, val ar: String, val en: String) {
    NATURE("nature", "الطبيعة", "Nature"),
    ROADS("roads", "الطرق", "Roads"),
    RESIDENTIAL("residential", "سكني", "Residential"),
    COMMERCIAL("commercial", "تجاري", "Commercial"),
    ENTERTAINMENT("entertainment", "ترفيهي", "Entertainment"),
    LANDMARKS("landmarks", "معالم", "Landmarks"),
    DECOR("decor", "ديكور", "Decor")
}

/** Identifies the isometric artwork used to draw an item. */
enum class VisualKind {
    BUSH, FLOWER_BED, TREE, PINE, BLOSSOM, PALM, POND, GARDEN, FOUNTAIN, PARK,
    ROAD, PLAZA, STREETLIGHT,
    FLOWER_POT, BENCH, FLAGPOLE, KIOSK, STATUE,
    SMALL_HOUSE, FAMILY_HOME, APARTMENT, VILLA, TOWER,
    BAKERY, CORNER_SHOP, CAFE, OFFICE, MALL, HOTEL,
    PLAYGROUND, LIBRARY, SPORTS_COURT, CINEMA, FERRIS_WHEEL, STADIUM,
    CITY_GATE, CLOCK_TOWER, MONUMENT, GRAND_MOSQUE
}

data class CityItemDef(
    val id: String,
    val category: CityCategory,
    val visual: VisualKind,
    val nameAr: String,
    val nameEn: String,
    val descAr: String,
    val descEn: String,
    val price: Int,
    val xp: Int,
    val maxLevel: Int = 1,
    val requiredStage: Int = 1,
    val requiredLevel: Int = 0,
    val requiredFocusMinutes: Int = 0,
    val maxOwned: Int = 0,
    val supportsRotation: Boolean = false,
    val heightTiles: Float = 1f,
    /** Buildings adjacent to a road earn a city XP bonus. */
    val roadBonus: Boolean = false,
    val premium: Boolean = false
) {
    fun name(arabic: Boolean) = if (arabic) nameAr else nameEn
    fun desc(arabic: Boolean) = if (arabic) descAr else descEn
    val upgradeable: Boolean get() = maxLevel > 1
}

data class CityStage(
    val index: Int,
    val nameAr: String,
    val nameEn: String,
    val requiredLevel: Int,
    val descAr: String,
    val descEn: String
) {
    fun name(arabic: Boolean) = if (arabic) nameAr else nameEn
    fun desc(arabic: Boolean) = if (arabic) descAr else descEn
}

object CityCatalog {
    const val GRID_SIZE = 8
    const val MAX_PLACED_ITEMS = 48

    val stages = listOf(
        CityStage(1, "بداية", "Beginning", 1, "قطعة أرض هادئة تنتظر أولى خطواتك.", "A quiet piece of land waiting for your first steps."),
        CityStage(2, "قرية صغيرة", "Small Village", 2, "بيوت متواضعة، أشجار، وطرق أولى.", "Cozy homes, trees and the first streets."),
        CityStage(3, "بلدة نامية", "Growing Town", 4, "متاجر ومتنزهات ومبانٍ أكبر تظهر في الأفق.", "Shops, parks and taller buildings appear."),
        CityStage(4, "مدينة متقدمة", "Developed City", 6, "أبراج، ساحات، ومبانٍ عامة تنبض بالحياة.", "Towers, plazas and public buildings come alive."),
        CityStage(5, "مدينة مزدهرة", "Thriving City", 8, "معالم فريدة وأضواء وحركة في كل مكان.", "Unique landmarks, lights and movement everywhere.")
    )

    val categories: List<CityCategory> = listOf(
        CityCategory.NATURE, CityCategory.ROADS, CityCategory.RESIDENTIAL, CityCategory.COMMERCIAL,
        CityCategory.ENTERTAINMENT, CityCategory.LANDMARKS, CityCategory.DECOR
    )

    private fun nature(
        id: String, visual: VisualKind, ar: String, en: String, descAr: String, descEn: String,
        price: Int, xp: Int, stage: Int = 1, level: Int = 0, focusMinutes: Int = 0, maxOwned: Int = 0,
        rotation: Boolean = false, height: Float = 1f, premium: Boolean = false
    ) = CityItemDef(id, CityCategory.NATURE, visual, ar, en, descAr, descEn, price, xp, 1, stage, level, focusMinutes, maxOwned, rotation, height, false, premium)

    private fun roads(
        id: String, visual: VisualKind, ar: String, en: String, descAr: String, descEn: String,
        price: Int, xp: Int, stage: Int = 1, height: Float = 0.6f
    ) = CityItemDef(id, CityCategory.ROADS, visual, ar, en, descAr, descEn, price, xp, 1, stage, 0, 0, 0, false, height, false, false)

    private fun decor(
        id: String, visual: VisualKind, ar: String, en: String, descAr: String, descEn: String,
        price: Int, xp: Int, stage: Int = 1, level: Int = 0, focusMinutes: Int = 0, maxOwned: Int = 0,
        rotation: Boolean = true, height: Float = 0.8f, premium: Boolean = false
    ) = CityItemDef(id, CityCategory.DECOR, visual, ar, en, descAr, descEn, price, xp, 1, stage, level, focusMinutes, maxOwned, rotation, height, false, premium)

    private fun building(
        id: String, category: CityCategory, visual: VisualKind, ar: String, en: String, descAr: String, descEn: String,
        price: Int, xp: Int, maxLevel: Int = 4, stage: Int = 1, level: Int = 0, focusMinutes: Int = 0,
        maxOwned: Int = 0, height: Float = 2f, premium: Boolean = false
    ) = CityItemDef(id, category, visual, ar, en, descAr, descEn, price, xp, maxLevel, stage, level, focusMinutes, maxOwned, true, height, true, premium)

    val items: List<CityItemDef> = listOf(
        // ---------- Nature ----------
        nature("bush", VisualKind.BUSH, "شجيرة", "Bush", "لمسة خضراء صغيرة تنعش الأرض.", "A small green touch to freshen the land.", 8, 4),
        nature("flower_bed", VisualKind.FLOWER_BED, "حوض زهور", "Flower Bed", "زهور ملونة تضفي بهجة على أي ركن.", "Colorful flowers that brighten any corner.", 10, 5, height = 0.7f),
        nature("tree", VisualKind.TREE, "شجرة", "Tree", "أول خطوة نحو مدينة خضراء.", "Your first step toward a green city.", 15, 8, height = 1.6f),
        nature("pine", VisualKind.PINE, "صنوبرة", "Pine Tree", "شجرة دائمة الخضرة بمظهر أنيق.", "An elegant evergreen tree.", 18, 10, height = 1.8f),
        nature("blossom", VisualKind.BLOSSOM, "شجرة مزهرة", "Blossom Tree", "أزهار وردية تذكّرك بجمال الإنجاز.", "Pink blossoms that celebrate progress.", 26, 12, stage = 2, height = 1.6f),
        nature("palm", VisualKind.PALM, "نخلة", "Palm Tree", "نخلة باسقة تضفي طابعًا مميزًا.", "A tall palm with a distinct character.", 30, 14, stage = 2, height = 2.0f),
        nature("pond", VisualKind.POND, "بركة ماء", "Pond", "ماء يلمع تحت السماء مع زنابق مائية.", "Shimmering water with lily pads.", 70, 30, stage = 2, maxOwned = 4, height = 0.6f),
        nature("garden", VisualKind.GARDEN, "حديقة", "Garden", "سياج أخضر وزهور ومقعد صغير للراحة.", "A green hedge, flowers and a tiny bench.", 55, 25, stage = 2, height = 1.1f),
        nature("fountain", VisualKind.FOUNTAIN, "نافورة", "Fountain", "نافورة رخامية يتراقص الماء فيها.", "A marble fountain with dancing water.", 80, 35, stage = 3, maxOwned = 3, height = 1.8f),
        nature("park", VisualKind.PARK, "متنزه", "Park", "أشجار ومقعد وممر أخضر في مساحة واحدة.", "Trees, a bench and a green path in one tile.", 110, 45, stage = 3, maxOwned = 4, height = 1.9f),

        // ---------- Roads ----------
        roads("road", VisualKind.ROAD, "طريق", "Road", "يرتبط تلقائيًا بالطرق المجاورة وتتحرك عليه السيارات.", "Auto-connects to neighbouring roads and carries cars.", 10, 5),
        roads("plaza", VisualKind.PLAZA, "ساحة مرصوفة", "Stone Plaza", "أرضية حجرية أنيقة تصلح حول المباني.", "Elegant stone paving to frame your buildings.", 15, 6),
        roads("streetlight", VisualKind.STREETLIGHT, "عمود إضاءة", "Streetlight", "يضيء المدينة ليلًا ويضيف أجواء دافئة.", "Lights up the city and adds a warm glow.", 22, 8, height = 1.8f),

        // ---------- Decor ----------
        decor("flower_pot", VisualKind.FLOWER_POT, "أصيص زهور", "Flower Pot", "لمسة صغيرة تكمل تفاصيل الشارع.", "A tiny detail that completes the street.", 12, 5, height = 0.8f),
        decor("bench", VisualKind.BENCH, "مقعد", "Bench", "مقعد خشبي للاستراحة وتأمل المدينة.", "A wooden bench to sit and admire the city.", 16, 7, height = 0.7f),
        decor("flagpole", VisualKind.FLAGPOLE, "سارية علم", "Flagpole", "علم يرفرف مع النسيم فوق مدينتك.", "A flag waving in the breeze above your city.", 30, 12, stage = 2, maxOwned = 6, height = 2.1f),
        decor("kiosk", VisualKind.KIOSK, "كشك", "Kiosk", "كشك صغير لبيع العصائر في الزوايا.", "A tiny juice kiosk for street corners.", 45, 18, stage = 2, height = 1.3f),
        decor("statue", VisualKind.STATUE, "تمثال", "Golden Statue", "نصب ذهبي يحتفي بانضباطك.", "A golden monument celebrating your discipline.", 90, 35, stage = 3, maxOwned = 3, height = 1.9f),

        // ---------- Residential ----------
        building("small_house", CityCategory.RESIDENTIAL, VisualKind.SMALL_HOUSE, "بيت صغير", "Small House", "بيت دافئ بسقف مائل وحديقة صغيرة. بداية عائلتك في المدينة.", "A warm cottage with a pitched roof. The start of your city's story.", 60, 35, maxLevel = 4, height = 1.9f),
        building("family_home", CityCategory.RESIDENTIAL, VisualKind.FAMILY_HOME, "بيت عائلي", "Family Home", "بيت واسع من طابقين مع مدخنة ونوافذ مضيئة.", "A spacious two-storey home with chimney and glowing windows.", 160, 70, maxLevel = 4, stage = 2, height = 2.5f),
        building("apartment", CityCategory.RESIDENTIAL, VisualKind.APARTMENT, "عمارة سكنية", "Apartment", "عمارة أنيقة بشرفات ونوافذ كثيرة.", "A tidy apartment block with balconies and many windows.", 340, 120, maxLevel = 4, stage = 3, height = 3.4f),
        building("villa", CityCategory.RESIDENTIAL, VisualKind.VILLA, "فيلا", "Villa", "فيلا عصرية بحديقة وشرفة علوية.", "A modern villa with a garden and roof terrace.", 480, 160, maxLevel = 4, stage = 3, height = 2.4f),
        building("tower", CityCategory.RESIDENTIAL, VisualKind.TOWER, "برج سكني", "Residential Tower", "برج زجاجي شاهق يغيّر أفق المدينة.", "A glass high-rise that reshapes the skyline.", 900, 260, maxLevel = 5, stage = 4, level = 5, height = 4.6f, premium = true),

        // ---------- Commercial ----------
        building("bakery", CityCategory.COMMERCIAL, VisualKind.BAKERY, "مخبز", "Bakery", "رائحة الخبز الطازج تملأ الشارع.", "The smell of fresh bread fills the street.", 170, 55, maxLevel = 3, stage = 2, height = 1.8f),
        building("corner_shop", CityCategory.COMMERCIAL, VisualKind.CORNER_SHOP, "متجر الحي", "Corner Shop", "متجر صغير بمظلة حمراء وواجهة مضيئة.", "A friendly corner store with a striped awning.", 210, 65, maxLevel = 3, stage = 2, height = 1.8f),
        building("cafe", CityCategory.COMMERCIAL, VisualKind.CAFE, "مقهى", "Café", "مقهى هادئ بجلسات خارجية.", "A calm café with outdoor seating.", 260, 80, maxLevel = 3, stage = 3, height = 1.9f),
        building("office", CityCategory.COMMERCIAL, VisualKind.OFFICE, "مكتب أعمال", "Office", "مقر عملي بواجهة زجاجية عصرية.", "A modern glass office building.", 480, 140, maxLevel = 4, stage = 3, height = 3.0f),
        building("mall", CityCategory.COMMERCIAL, VisualKind.MALL, "مركز تجاري", "Mall", "مركز تجاري واسع بمدخل زجاجي ومظلات.", "A wide shopping centre with a glass entrance.", 950, 260, maxLevel = 4, stage = 4, focusMinutes = 300, height = 3.0f, premium = true),
        building("hotel", CityCategory.COMMERCIAL, VisualKind.HOTEL, "فندق", "Hotel", "فندق أنيق يستقبل زوار مدينتك.", "An elegant hotel welcoming visitors to your city.", 1300, 340, maxLevel = 4, stage = 5, focusMinutes = 600, height = 4.2f, premium = true),

        // ---------- Entertainment ----------
        building("playground", CityCategory.ENTERTAINMENT, VisualKind.PLAYGROUND, "ملعب أطفال", "Playground", "أرجوحة وزحليقة تضحك لهما المدينة.", "A swing and slide that bring laughter to the city.", 190, 60, maxLevel = 2, stage = 3, height = 1.5f),
        building("library", CityCategory.ENTERTAINMENT, VisualKind.LIBRARY, "مكتبة", "Library", "مكتبة كلاسيكية بأعمدة وقبة صغيرة.", "A classical library with columns and a small dome.", 320, 95, maxLevel = 3, stage = 3, height = 2.4f),
        building("sports_court", CityCategory.ENTERTAINMENT, VisualKind.SPORTS_COURT, "ملعب رياضي", "Sports Court", "ملعب أخضر بخطوط واضحة وسلة.", "A green court with crisp lines and a hoop.", 380, 110, maxLevel = 3, stage = 4, height = 1.5f),
        building("cinema", CityCategory.ENTERTAINMENT, VisualKind.CINEMA, "سينما", "Cinema", "سينما بلوحة مضيئة وأضواء ساطعة.", "A cinema with a lit marquee and bright lights.", 650, 180, maxLevel = 3, stage = 4, height = 2.6f),
        building("ferris_wheel", CityCategory.ENTERTAINMENT, VisualKind.FERRIS_WHEEL, "عجلة دوارة", "Ferris Wheel", "عجلة عملاقة تدور بألوان زاهية.", "A giant wheel spinning in bright colours.", 1200, 320, maxLevel = 3, stage = 5, level = 5, focusMinutes = 900, maxOwned = 1, height = 3.6f, premium = true),
        building("stadium", CityCategory.ENTERTAINMENT, VisualKind.STADIUM, "استاد", "Stadium", "استاد رياضي بأضواء كاشفة ومدرجات.", "A sports stadium with floodlights and stands.", 1600, 420, maxLevel = 3, stage = 5, level = 7, focusMinutes = 1500, maxOwned = 1, height = 3.0f, premium = true),

        // ---------- Landmarks ----------
        building("city_gate", CityCategory.LANDMARKS, VisualKind.CITY_GATE, "بوابة المدينة", "City Gate", "بوابة حجرية ترحب بزوار مدينتك.", "A stone gate welcoming visitors to your city.", 300, 100, maxLevel = 3, stage = 3, maxOwned = 2, height = 2.5f),
        building("clock_tower", CityCategory.LANDMARKS, VisualKind.CLOCK_TOWER, "برج الساعة", "Clock Tower", "برج ساعة يعلن وقت الإنجاز.", "A clock tower keeping the city's time.", 520, 150, maxLevel = 3, stage = 4, maxOwned = 2, height = 3.6f),
        building("monument", CityCategory.LANDMARKS, VisualKind.MONUMENT, "نصب تذكاري", "Monument", "نصب حجري ذهبي يخلّد رحلتك.", "A golden stone monument to your journey.", 720, 200, maxLevel = 3, stage = 4, maxOwned = 2, height = 2.8f),
        building("grand_mosque", CityCategory.LANDMARKS, VisualKind.GRAND_MOSQUE, "المسجد الكبير", "Grand Mosque", "مسجد بقبة ذهبية ومآذن، قلب المدينة ورمز طمأنينتها.", "A mosque with a golden dome and minarets — the heart of the city.", 1100, 380, maxLevel = 4, stage = 4, level = 6, focusMinutes = 1000, maxOwned = 1, height = 3.6f, premium = true)
    )

    private val byId: Map<String, CityItemDef> = items.associateBy { it.id }

    fun item(id: String): CityItemDef? = byId[id]

    fun itemsIn(category: CityCategory): List<CityItemDef> = items.filter { it.category == category }

    fun stageForCityLevel(cityLevel: Int): CityStage =
        stages.lastOrNull { cityLevel >= it.requiredLevel } ?: stages.first()

    fun nextStage(stageIndex: Int): CityStage? = stages.firstOrNull { it.index == stageIndex + 1 }

    fun stage(index: Int): CityStage = stages.firstOrNull { it.index == index } ?: stages.first()

    val starterIds: List<String> = listOf("tree", "flower_bed", "road", "small_house")

    fun ownedCount(items: List<com.muslim.app.data.CityItemEntity>, itemId: String): Int = items.count { it.itemId == itemId }

    fun placedItemAt(items: List<com.muslim.app.data.CityItemEntity>, x: Int, y: Int): com.muslim.app.data.CityItemEntity? =
        items.firstOrNull { it.isPlaced && it.gridX == x && it.gridY == y }

    fun inBounds(x: Int, y: Int): Boolean = x in 0 until GRID_SIZE && y in 0 until GRID_SIZE
}
