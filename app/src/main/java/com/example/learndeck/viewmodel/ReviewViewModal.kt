package com.example.learndeck.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.learndeck.data.model.WordAndDeck
import com.example.learndeck.data.model.toWordEntity
import com.example.learndeck.repository.DBRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.concurrent.TimeUnit

class ReviewViewModel(private val repository: DBRepository) : ViewModel() {

    // --- STATE FLOWS (Data the UI will observe) ---

    // Tracks the current list of words for the active session (up to 10)
    private val _reviewDeck = MutableStateFlow<List<WordAndDeck>>(emptyList())
    val reviewDeck: StateFlow<List<WordAndDeck>> = _reviewDeck.asStateFlow()

    // The single word currently being tested
    private val _currentWord = MutableStateFlow<WordAndDeck?>(null)
    val currentWord: StateFlow<WordAndDeck?> = _currentWord.asStateFlow()

    // UI State flags
    private val _isTranslationVisible = MutableStateFlow(false)
    val isTranslationVisible: StateFlow<Boolean> = _isTranslationVisible.asStateFlow()

    private val _isLoading = MutableStateFlow(true)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    // The language currently selected by the user
    private var activedeckCode: String = "en" // Default to English


    // --- INITIALIZATION AND FLOW CONTROL ---

    /** Call this when the user selects a language (e.g., in a settings screen) */
    fun startSession(deckName: String, deckCode: String) {
        if (_isLoading.value) {
            viewModelScope.launch {
                // 1. Set the language
                activedeckCode = deckCode
                _isLoading.value = true

                repository.initializeWordsIfEmpty(deckCode)

                // 3. Load the first batch of words
                loadNextReviewBatch()
                _isLoading.value = false
            }
        }
    }

    /** Loads the next 10 priority words from the database */
    private fun loadNextReviewBatch() {
        viewModelScope.launch {
            val batch = repository.getNextReviewBatch(activedeckCode, 10)
            if (batch.isNotEmpty()) {
                _reviewDeck.value = batch
                showNextWord() // Start the session with the first word
            } else {
                // Handle case where all words are mastered/no new words are available
                _reviewDeck.value = emptyList()
                _currentWord.value = null
            }
        }
    }

    /** Moves to the next word in the current session deck */
    fun showNextWord() {
        if (_reviewDeck.value.isNotEmpty()) {
            // Get the first word from the list and remove it from the deck
            val nextWord = _reviewDeck.value.first()
            _reviewDeck.value = _reviewDeck.value.drop(1)

            _currentWord.value = nextWord
            _isTranslationVisible.value = false // Hide translation for the new word
        } else {
            // Current session is complete, load the next batch
            loadNextReviewBatch()
        }
    }

    /** Called by the UI when the user taps to see the answer */
    fun toggleTranslationVisibility() {
        _isTranslationVisible.value = true
    }

    // --- SPACED REPETITION (SR) LOGIC ---

    /** * Calculates the new priority/review time based on user feedback.
     * feedback: 1=Forget, 2=Keep Working On It, 3=Working On It (Correct), 4=Mastered
     */
    fun processUserFeedback(feedback: Int) {
        val word = _currentWord.value ?: return

        // 1. Handle special cases (Forget/High Priority)
        if (feedback == 1) { // Forget it (Delete)
            viewModelScope.launch {
                repository.forgetWord(word.id)
                showNextWord()
            }
            return
        }

        // 2. Calculate new SR properties
        val newWord = calculateNewReviewState(word, feedback)

        // 3. Update the database and move on
        viewModelScope.launch {
            repository.updateWord(newWord.toWordEntity())

            // If the user selected 'Keep Working On It' (Priority), re-add it to the front
            // of the current session deck for immediate re-review
            if (feedback == 2) {
                // Re-add the high priority word to the beginning of the list
                _reviewDeck.value = listOf(newWord) + _reviewDeck.value
            }

            showNextWord() // Move to the next word
        }
    }

    /** Core function to apply simple Spaced Repetition logic */
    private fun calculateNewReviewState(oldWord: WordAndDeck, feedback: Int): WordAndDeck {
        val now = System.currentTimeMillis()
        var newScore = oldWord.priorityScore
        var newAttempts = oldWord.correctAttempts
        var newReviewTime = now

        when (feedback) {
            // 2. Keep Working On It (User needs immediate review)
            2 -> {
                // Set highest priority for immediate re-review in this session
                newScore = 10
                newAttempts = 0
                newReviewTime = now // Show it again now
            }
            // 3. Working On It (Correct, but still needs frequent review)
            3 -> {
                newAttempts += 1
                newScore = 5
                // Review again in 1 minute (for fast testing). In a real app, this would be hours.
                newReviewTime = now + TimeUnit.MINUTES.toMillis(1)
            }
            // 4. Mastered (Correct and spaced out)
            4 -> {
                newAttempts += 1
                newScore = 1
                // Simple SR: Review interval grows slightly longer (e.g., 5 min * correct attempts)
                val intervalMinutes = 5L * newAttempts
                newReviewTime = now + TimeUnit.MINUTES.toMillis(intervalMinutes)
            }
        }

        // Return the updated Word object (using copy to keep it immutable)
        return oldWord.copy(
            priorityScore = newScore,
            correctAttempts = newAttempts,
            nextReviewTimestamp = newReviewTime
        )
    }
}