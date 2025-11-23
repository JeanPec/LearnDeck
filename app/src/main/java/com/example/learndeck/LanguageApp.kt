package com.example.learndeck

import android.app.Application
import com.example.learndeck.data.db.WordDatabase
import com.example.learndeck.repository.DBRepository

class LanguageApp : Application() {
    private val database by lazy {
        WordDatabase.getDatabase(this)
    }

    // 2. Repository Instance: Created lazily, providing the DAO from the database instance.
    // The ViewModel Factory will use this instance.
    val repository by lazy {
        DBRepository(database.wordDao(), database.deckDao())
    }
}