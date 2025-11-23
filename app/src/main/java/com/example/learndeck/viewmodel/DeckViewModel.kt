package com.example.learndeck.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.learndeck.data.mock.deckListMock
import com.example.learndeck.data.model.Deck
import com.example.learndeck.repository.DBRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class DeckSelectionViewModel(private val repository: DBRepository) : ViewModel() {

    private val _deckList = MutableStateFlow<List<Deck>>(deckListMock)

    init {
        loadDecks()
    }

    private fun loadDecks() {
        viewModelScope.launch {
            repository.initializeDecksIfEmpty();
        }
    }

    val deckList: StateFlow<List<Deck>> = repository.getAllDecks()
        .stateIn(
            scope = viewModelScope,
            // Defines when the upstream Flow (from Room) should be active.
            started = SharingStarted.WhileSubscribed(5000),
            // The value held while the Flow is starting up.
            initialValue = deckListMock
        )
}

// --- Factory for DeckSelectionViewModel ---
class DeckSelectionViewModelFactory(private val repository: DBRepository) :
    ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(DeckSelectionViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return DeckSelectionViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}