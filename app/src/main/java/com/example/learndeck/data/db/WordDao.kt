package com.example.learndeck.data.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.learndeck.data.model.Word
import com.example.learndeck.data.model.WordAndDeck

@Dao
interface WordDao {

    // --- C.R.U.D. Base Operations ---

    /** Insert a single new word (for user-added words or initial deck loading). */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWord(word: Word)

    /** Update an existing word after a review session (updates score, timestamp, etc.). */
    @Update
    suspend fun updateWord(word: Word)

    /** Deletes a word that the user chooses to 'forget'. */
    @Query("UPDATE word SET isForgotten = 1 WHERE id = :wordId")
    suspend fun forgetWordById(wordId: Long)

    @Query("SELECT COUNT(*) FROM word")
    suspend fun countDB(): Int

    @Query(
        """
            SELECT COUNT(w.id) FROM word w
            JOIN deck d ON w.deckId = d.id
            WHERE deckCode = :deckCode  = :deckCode
            """
    )
    suspend fun countWordsByLanguage(deckCode: String): Int

    // --- Core Spaced Repetition Logic ---

    /**
     * The main query to fetch the next batch of words for review.
     * Logic: Prioritize words that are due for review (nextReviewTimestamp <= now),
     * giving highest priority to user-added words, then by score, then by when they are due.
     */
    @Query(
        """
        SELECT *, d.name as deckName FROM word w
        JOIN deck d ON w.deckId = d.id
        WHERE deckCode = :deckCode 
        AND isForgotten = 0
        ORDER BY 
            isUserAdded DESC,               -- User-added words first
            priorityScore DESC,             -- Highest priority score first
            nextReviewTimestamp ASC         -- Words due earliest first
        LIMIT :limit
    """
    )
    suspend fun getNextReviewBatch(deckCode: String, limit: Int = 10): List<WordAndDeck>

    /**
     * Specifically retrieves words that the user selected to 'keep working on'
     * until they get them right (e.g., words with a high priority score).
     */
    @Query(
        """
        SELECT *, d.name as deckName FROM word w
        JOIN deck d ON w.deckId = d.id
        WHERE deckCode = :deckCode
        AND isForgotten = 0
        AND priorityScore >= 5  -- Example: Use a high threshold for "keep working on"
        ORDER BY priorityScore DESC
    """
    )
    suspend fun getPriorityWords(deckCode: String): List<WordAndDeck>
}