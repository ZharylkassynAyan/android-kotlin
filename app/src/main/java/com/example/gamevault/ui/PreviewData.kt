package com.example.gamevault.ui

import com.example.gamevault.R
import com.example.gamevault.domain.model.Game

val previewAllGames = listOf(
    Game(
        id = 1,
        title = "ARK: Survival Evolved",
        genre = "Survival",
        rating = 4.3,
        releaseYear = 2017,
        description = "Stranded on the shores of a mysterious island, you must learn to survive, tame primeval creatures, and build a shelter.",
        imageRes = R.drawable.img_ark
    ),
    Game(
        id = 2,
        title = "Detroit: Become Human",
        genre = "Adventure",
        rating = 4.7,
        releaseYear = 2018,
        description = "Travel to the near-future metropolis of Detroit, where androids and humans live in a fragile, emotion-fueled balance.",
        imageRes = R.drawable.img_dbh
    ),
    Game(
        id = 3,
        title = "Dark Souls III",
        genre = "Action RPG",
        rating = 4.8,
        releaseYear = 2016,
        description = "Journey into a realm filled with colossal enemies and dangerous environments as the fire fades and world falls into ruin.",
        imageRes = R.drawable.img_ds
    ),
    Game(
        id = 4,
        title = "Hollow Knight",
        genre = "Metroidvania",
        rating = 4.8,
        releaseYear = 2017,
        description = "Forge your own path in Hollow Knight! An epic action adventure through a vast ruined kingdom of insects and heroes.",
        imageRes = R.drawable.img_hk
    ),
    Game(
        id = 5,
        title = "Kenshi",
        genre = "RPG",
        rating = 4.6,
        releaseYear = 2018,
        description = "A free-roaming squad-based RPG focusing on open-ended sandbox gameplay features rather than a linear story.",
        imageRes = R.drawable.img_ksh
    ),
    Game(
        id = 6,
        title = "Monster Hunter Rise",
        genre = "Action RPG",
        rating = 4.6,
        releaseYear = 2021,
        description = "Rise to the challenge and join the hunt! Take down fearsome monsters and craft new weapons and armor.",
        imageRes = R.drawable.img_mhr
    ),
    Game(
        id = 7,
        title = "Subnautica",
        genre = "Survival",
        rating = 4.7,
        releaseYear = 2018,
        description = "Descend into the depths of an alien underwater world filled with wonder and peril. Craft equipment, pilot submarines, and outsmart wildlife.",
        imageRes = R.drawable.img_sn
    ),
    Game(
        id = 8,
        title = "Sons of the Forest",
        genre = "Survival Horror",
        rating = 4.4,
        releaseYear = 2024,
        description = "Sent to find a missing billionaire on a remote island, you find yourself in a cannibal-infested hellscape in this survival horror simulator.",
        imageRes = R.drawable.img_sof
    ),
    Game(
        id = 9,
        title = "Stardew Valley",
        genre = "Simulation",
        rating = 4.9,
        releaseYear = 2016,
        description = "You've inherited your grandfather's old farm plot in Stardew Valley. Armed with hand-me-down tools and a few coins, you set out to begin your new life.",
        imageRes = R.drawable.img_strw
    ),
    Game(
        id = 10,
        title = "Terraria",
        genre = "Sandbox",
        rating = 4.8,
        releaseYear = 2011,
        description = "Dig, fight, explore, build! Nothing is impossible in this action-packed adventure game. The world is your canvas and the ground itself is your paint.",
        imageRes = R.drawable.img_ter
    )
)

val previewGames = previewAllGames.take(3)
