package com.example.gametracker.model

data class Game(
    val id: Long = 0,
    val title: String,
    val trophyCount: Int = 0,
    val trophyMax: Int = 0,
    val hoursPlayed: Int = 0,
    val isCompleted: Boolean = false,
    val isFavourite: Boolean = false,
)
