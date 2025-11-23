package com.example.learndeck.repository


import com.example.learndeck.data.db.DeckDao
import com.example.learndeck.data.db.WordDao
import com.example.learndeck.data.mock.deckListMock
import com.example.learndeck.data.mock.fullDeck
import com.example.learndeck.data.model.Deck
import com.example.learndeck.data.model.Word
import com.example.learndeck.data.model.WordAndDeck
import kotlinx.coroutines.flow.Flow

class DBRepository(private val wordDao: WordDao, private val deckDao: DeckDao) {

    // --- Data Retrieval for Review Session ---

    /** Fetches the next 10 words based on the priority/SR logic defined in the DAO. */
    suspend fun getNextReviewBatch(deckCode: String, limit: Int = 10): List<WordAndDeck> {
        return wordDao.getNextReviewBatch(deckCode, limit)
    }

    /** Fetches words the user specifically flagged to 'keep working on'. */
    suspend fun getPriorityWords(deckCode: String): List<WordAndDeck> {
        return wordDao.getPriorityWords(deckCode)
    }

    // --- Data Manipulation (C.R.U.D.) ---

    /** Inserts a new word (for user additions or initial deck loading). */
    suspend fun addWord(word: Word) {
        wordDao.insertWord(word)
    }

    /** Updates the word after a user review (e.g., updates score, timestamp). */
    suspend fun updateWord(word: Word) {
        wordDao.updateWord(word)
    }

    /** Removes a word if the user chooses to 'forget' it. */
    suspend fun forgetWord(wordId: Long) {
        wordDao.forgetWordById(wordId)
    }

    suspend fun addDeck(deck: Deck) {
        deckDao.insertDeck(deck)
    }

    fun getAllDecks(): Flow<List<Deck>> {
        return deckDao.getAllDecks()
    }

    /** Checks if the standard deck for a language has been loaded. */
    // Note: We'll need a simple way to check if the database is empty for a language
    // You could add a simple COUNT query to the DAO for a more robust check later.

    suspend fun isEmpty(): Boolean {
        return wordDao.countDB() == 0;
    }

    suspend fun initializeDecksIfEmpty() {
        // 1. Check if the deck is empty for the language
        val count = deckDao.countDB();

        // 2. If the count is 0, insert the initial words
        if (count == 0) {
            deckListMock.forEach { deck ->
                deckDao.insertDeck(deck.copy())
            }
        }
    }

    suspend fun initializeWordsIfEmpty(deckCode: String) {
        // 1. Check if the deck is empty for the language
        val count = wordDao.countDB();

        // 2. If the count is 0, insert the initial words
        if (count == 0) {
            fullDeck.forEach { deck ->
                deck.forEach { word ->
                    wordDao.insertWord(word.copy())
                }
            }
        }
    }

    // A place for the initial deck loading function can go here,
    // perhaps called from the ViewModel on app start.
}