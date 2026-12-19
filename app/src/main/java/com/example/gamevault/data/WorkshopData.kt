package com.example.gamevault.data

import com.example.gamevault.domain.model.WorkshopItem
import kotlin.math.abs

val sampleWorkshopItems = listOf(
    WorkshopItem(
        id = 101,
        title = "Pacific Northwest HD Textures",
        gameTitle = "ARK: Survival Evolved",
        author = "EmeraldModder",
        rating = 4.9,
        downloads = 15400,
        description = "Enhances wilderness textures with high-resolution flora and realistic weather.",
        region = "Seattle"
    ),
    WorkshopItem(
        id = 102,
        title = "Rainy Harbor Soundscapes",
        gameTitle = "Subnautica",
        author = "SoundCrafter",
        rating = 4.8,
        downloads = 9800,
        description = "Immersive coastal and deep-sea audio ambient effects.",
        region = "Seattle"
    ),
    WorkshopItem(
        id = 103,
        title = "Bay Area Cybernetics",
        gameTitle = "Detroit: Become Human",
        author = "SiliconDev",
        rating = 4.7,
        downloads = 12300,
        description = "Futuristic urban skins and enhanced AI dialogue subroutines.",
        region = "San Francisco"
    ),
    WorkshopItem(
        id = 104,
        title = "Gothic Dungeon Visual Overhaul",
        gameTitle = "Dark Souls III",
        author = "AshenOne",
        rating = 4.9,
        downloads = 24100,
        description = "Darker lighting, revamped particle effects, and high-def boss armors.",
        region = "New York"
    ),
    WorkshopItem(
        id = 105,
        title = "Automated Farming & Irrigation",
        gameTitle = "Stardew Valley",
        author = "GreenThumb",
        rating = 4.9,
        downloads = 31200,
        description = "Smart sprinklers, auto-harvesting drones, and regional crop variants.",
        region = "Global"
    ),
    WorkshopItem(
        id = 106,
        title = "Monster Hunter Expansion: Frostland",
        gameTitle = "Monster Hunter Rise",
        author = "WyvernHunter",
        rating = 4.8,
        downloads = 18900,
        description = "Custom armor sets, new icy hunting grounds, and localized quests.",
        region = "Global"
    )
)

fun getWorkshopItemsForCity(city: String): List<WorkshopItem> {
    val cityMatched = sampleWorkshopItems.filter {
        it.region.equals(city, ignoreCase = true) ||
                city.contains(it.region, ignoreCase = true) ||
                it.region.contains(city, ignoreCase = true)
    }
    if (cityMatched.isNotEmpty()) {
        return cityMatched + sampleWorkshopItems.filter { it.region == "Global" }
    }

    val baseId = abs(city.hashCode())
    return listOf(
        WorkshopItem(
            id = baseId + 1,
            title = "$city Regional Overhaul Pack",
            gameTitle = "ARK: Survival Evolved",
            author = "LocalCreator",
            rating = 4.9,
            downloads = 14200,
            description = "Trending mod bundle curated specifically for players in $city.",
            region = city
        ),
        WorkshopItem(
            id = 202,
            title = "$city Community Map & Quests",
            gameTitle = "Stardew Valley",
            author = "ValleyModTeam",
            rating = 4.8,
            downloads = 11500,
            description = "Custom landmarks, local quests, and regional weather patterns for $city.",
            region = city
        )
    ) + sampleWorkshopItems.filter { it.region == "Global" }
}
