package com.example.learndeck.data.mock

import com.example.learndeck.data.model.Deck
import com.example.learndeck.data.model.Word
import com.google.gson.Gson

// --- ENGLISH DECK (en) ---
val englishDeck: List<Word> = listOf(
    Word(
        wordInLanguage = "House",
        correctResponseJson = Gson().toJson(listOf("Maison")),
        description = "A building for human habitation.",
        deckId = 1,
    ),
    Word(
        wordInLanguage = "Water",
        correctResponseJson = Gson().toJson(listOf("Eau")),
        description = "A colorless, transparent, odorless liquid.",
        deckId = 1,
    ),
    Word(
        wordInLanguage = "To Run",
        correctResponseJson = Gson().toJson(listOf("Courir", "Gérer")),
        description = "Move swiftly on foot; manage or operate.",
        deckId = 1,
    ),
    Word(
        wordInLanguage = "Book",
        correctResponseJson = Gson().toJson(listOf("Livre")),
        description = "A written or printed work.",
        deckId = 1,
    ),
    Word(
        wordInLanguage = "Apple",
        correctResponseJson = Gson().toJson(listOf("Pomme")),
        description = "A common fruit, usually red, green, or yellow.",
        deckId = 1,
    ),
    Word(
        wordInLanguage = "Happy",
        correctResponseJson = Gson().toJson(listOf("Heureux", "Content")),
        description = "Feeling or showing pleasure or contentment.",
        deckId = 1,
    ),
)

// --- LATIN DECK (la) ---
val latinDeck: List<Word> = listOf(
    Word(
        wordInLanguage = "Homo",
        correctResponseJson = Gson().toJson(listOf("Homme", "Etre humain")),
        description = "Man, human being",
        deckId = 2,
    ),
    Word(
        wordInLanguage = "Aqua",
        correctResponseJson = Gson().toJson(listOf("Eau")),
        description = "Eau.",
        deckId = 2,
    ),
)

// --- GREEK DECK (gr) ---
val greekDeck: List<Word> = listOf(
    Word(
        wordInLanguage = "ἄνθρωπος(ánthrōpos)",
        correctResponseJson = Gson().toJson(listOf("Homme", "Etre humain")),
        description = "Man, human being",
        deckId = 3,
    ),
    Word(
        wordInLanguage = "λόγος (lógos)",
        correctResponseJson = Gson().toJson(listOf("Parole", "Raison", "Discours")),
        description = "Word, reason, speech, principle.",
        deckId = 3,
    ),
)

val fullDeck: List<List<Word>> = listOf(englishDeck, latinDeck, greekDeck);

val deckListMock: List<Deck> = listOf(
    Deck(
        deckCode = "en",
        name = "\uD83C\uDDEC\uD83C\uDDE7 English",
    ),
    Deck(deckCode = "la", name = "\uD83C\uDDFB\uD83C\uDDE6 Latin"),
    Deck(deckCode = "gr", name = "\uD83C\uDFFA Greek")
)