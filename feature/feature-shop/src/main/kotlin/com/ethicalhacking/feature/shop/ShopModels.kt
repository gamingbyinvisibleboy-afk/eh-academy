package com.ethicalhacking.feature.shop

data class ShopItem(
    val id: String,
    val name: String,
    val description: String,
    val icon: String,
    val costXp: Int,         // price in XP (0days = XP in our system)
    val category: String,    // "protection" | "boost" | "cosmetic"
    val maxOwnable: Int = -1,   // -1 = unlimited
)

val SHOP_ITEMS = listOf(
    ShopItem("streak_freeze",    "Streak Freeze",    "Protect your streak for 1 day if you miss study",        "🧊", 200,  "protection", 2),
    ShopItem("heart_refill",     "Heart Refill",     "Instantly refill all 5 hearts",                          "❤️", 150,  "protection"),
    ShopItem("hint_pack_3",      "3 Hints",          "Unlock 3 extra hints for drills & missions",             "💡", 100,  "boost"),
    ShopItem("xp_boost_1h",      "XP Boost (1h)",    "Double XP earned for 1 hour",                           "⚡", 300,  "boost"),
    ShopItem("quiz_retake",      "Quiz Retake",      "Retake a failed quiz without penalty",                   "🔄", 80,   "boost"),
    ShopItem("badge_frame_gold", "Gold Badge Frame", "Gold frame around your profile badge",                   "🖼️", 500,  "cosmetic"),
    ShopItem("badge_frame_neon", "Neon Frame",       "Neon green glow frame for your profile",                 "💚", 800,  "cosmetic"),
    ShopItem("username_color",   "Hacker Username",  "Display your username in green hacker style",            "🎨", 400,  "cosmetic"),
)

data class ShopState(
    val items: List<ShopItem> = SHOP_ITEMS,
    val ownedItemIds: Set<String> = emptySet(),
    val totalXp: Int = 0,
    val purchaseResult: PurchaseResult? = null,
)

sealed class PurchaseResult {
    data class Success(val item: ShopItem) : PurchaseResult()
    data class NotEnoughXp(val needed: Int, val have: Int) : PurchaseResult()
    data class AlreadyOwned(val item: ShopItem) : PurchaseResult()
}
