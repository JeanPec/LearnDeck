package com.example.learndeck.data.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.example.learndeck.data.model.Deck
import kotlinx.coroutines.flow.Flow

@Dao
interface DeckDao {

    // --- C.R.U.D. Base Operations ---

    /** Insert a single new word (for user-added words or initial deck loading). */
    @Insert
    suspend fun insertDeck(deck: Deck)

    // Retrieve all decks to display on the selection screen
    @Query("SELECT * FROM deck ORDER BY name ASC")
    fun getAllDecks(): Flow<List<Deck>>

    // Retrieve a single deck by its ID
    @Query("SELECT * FROM deck WHERE id = :id")
    suspend fun getDeckById(id: Long): Deck?

    @Query("SELECT COUNT(*) FROM deck")
    suspend fun countDB(): Int
}