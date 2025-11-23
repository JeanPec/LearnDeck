package com.example.learndeck.data.model

interface IWord {
    val id: Long
    val deckId: Long
    val wordInLanguage: String

    val correctResponseJson: String
    val description: String

    val isUserAdded: Boolean
    val addedTimestamp: Long

    val correctAttempts: Int
    val nextReviewTimestamp: Long
    val priorityScore: Int
    val isForgotten: Boolean
}