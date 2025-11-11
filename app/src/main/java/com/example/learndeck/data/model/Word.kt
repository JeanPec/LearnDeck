package com.example.learndeck.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "language_words")
data class Word(
    // 1. Primary Key: The unique identifier for the word
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,

    // 2. Core Word Data
    val languageCode: String, // e.g., "fr" for French, "es" for Spanish
    val wordInLanguage: String, // The word the user is learning (e.g., "pomme")
    val description: String?, // Optional description/context (e.g., "a common fruit")

    // 3. Translations (We'll handle the array structure next)
    val translationsJson: String, // Stored as a JSON string to handle the array

    // 4. Anki/Priority System Fields
    val isUserAdded: Boolean = false, // True if added by user, False for standard deck
    val addedTimestamp: Long = System.currentTimeMillis(), // For sorting new words

    // Core Spaced Repetition Fields
    val correctAttempts: Int = 0, // Number of times the user got it right in a row
    val nextReviewTimestamp: Long = System.currentTimeMillis(), // When to show it next
    val priorityScore: Int = 1, // Simple score: higher means more urgent review
    val isForgotten: Boolean = false // Flag for words the user chose to 'forget' (soft delete)
)