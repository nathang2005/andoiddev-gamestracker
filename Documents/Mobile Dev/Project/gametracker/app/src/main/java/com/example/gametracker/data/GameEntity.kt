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
    @ColumnInfo(name = "trophie_count")
    val trophieCount: Int = 0,
    @ColumnInfo(name = "trophie_max")
    val trophieMax: Int = 0,
    @ColumnInfo(name = "favourite")
    val favourite: Boolean = false,
)
