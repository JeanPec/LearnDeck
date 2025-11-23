package com.example.learndeck.data.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.example.learndeck.data.model.Deck
import com.example.learndeck.data.model.Word

@Database(entities = [Word::class, Deck::class], version = 1, exportSchema = false)
@TypeConverters(Converters::class) // This line applies our JSON converter
abstract class WordDatabase : RoomDatabase() {
    abstract fun wordDao(): WordDao
    abstract fun deckDao(): DeckDao

    // Companion object for Singleton
    companion object {
        @Volatile // Ensures the instance is never cached improperly
        private var INSTANCE: WordDatabase? = null

        fun getDatabase(context: Context): WordDatabase {
            // If INSTANCE is not null, return it; otherwise, create it
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    WordDatabase::class.java,
                    "word_database" // The name of our database file
                ).build()
                INSTANCE = instance
                // return instance
                instance
            }
        }
    }
}