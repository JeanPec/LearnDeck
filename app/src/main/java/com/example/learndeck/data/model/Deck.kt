package com.example.learndeck.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "deck")
data class Deck(
    // 1. Primary Key: The unique identifier for the word
    @PrimaryKey(autoGenerate = true)
    override val id: Long = 0,

    // 2. Core Word Data
    override val deckCode: String,
    override val name: String,
) : IDeck