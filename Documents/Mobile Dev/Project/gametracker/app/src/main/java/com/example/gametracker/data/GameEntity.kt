package com.example.gametracker.data

import androidx.room3.ColumnInfo
import androidx.room3.Entity
import androidx.room3.PrimaryKey

@Entity(tableName = "games")
data class GameEntity(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "game_id")
    val gameId: Long = 0,
    @ColumnInfo(name = "title")
    val title: String,
    @ColumnInfo(name = "completed")
    val completed: Boolean = false,
    @ColumnInfo(name = "trophy_count")
    val trophyCount: Int = 0,
    @ColumnInfo(name = "trophy_max")
    val trophyMax: Int = 0,
    @ColumnInfo(name = "hours_played")
    val hoursPlayed: Int = 0,
    @ColumnInfo(name = "favourite")
    val favourite: Boolean = false,
)
