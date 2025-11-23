package com.example.learndeck.data.model


data class WordAndDeck(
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
    override val isForgotten: Boolean = false, // Flag for words the user chose to 'forget' (soft delete)

    val deckName: String
) : IWord

fun WordAndDeck.toWordEntity(): Word {
    return Word(
        id = this.id,
        deckId = this.deckId,
        wordInLanguage = this.wordInLanguage,
        correctResponseJson = this.correctResponseJson,
        description = this.description,

        // Map all the SRS-specific fields
        nextReviewTimestamp = this.nextReviewTimestamp,
        correctAttempts = this.correctAttempts,
        priorityScore = this.priorityScore,
        isForgotten = this.isForgotten,
        isUserAdded = this.isUserAdded,
        addedTimestamp = this.addedTimestamp
    )
}