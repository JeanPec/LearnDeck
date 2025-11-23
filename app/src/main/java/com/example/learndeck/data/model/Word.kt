package com.example.learndeck.data.model

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.PrimaryKey

@Entity(
    tableName = "word",
    foreignKeys = [ForeignKey(
        entity = Deck::class,
        parentColumns = ["id"],
        childColumns = ["deckId"],
        onDelete = ForeignKey.CASCADE // Deleting a deck deletes all its words
    )]
)
data class Word(
    // 1. Primary Key: The unique identifier for the word
    @PrimaryKey(autoGenerate = true)
    override val id: Long = 0,

    override val wordInLanguage: String, // The word the user is learning (e.g., "pomme")
    override val description: String, // Optional description/context (e.g., "a common fruit")
    override val deckId: Long,


    override val correctResponseJson: String, // Stored as a JSON string to handle the array


    override val isUserAdded: Boolean = false, // True if added by user, False for standard deck
    override val addedTimestamp: Long = System.currentTimeMillis(), // For sorting new words

    override val correctAttempts: Int = 0, // Number of times the user got it right in a row
    override val nextReviewTimestamp: Long = System.currentTimeMillis(), // When to show it next
    override val priorityScore: Int = 1, // Simple score: higher means more urgent review
    override val isForgotten: Boolean = false // Flag for words the user chose to 'forget' (soft delete)
) : IWord