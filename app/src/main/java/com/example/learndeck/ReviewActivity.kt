package com.example.learndeck

import android.os.Bundle
import android.view.View
import androidx.activity.ComponentActivity
import androidx.activity.viewModels
import androidx.lifecycle.lifecycleScope
import com.example.learndeck.databinding.ReviewActivityBinding
import com.example.learndeck.viewmodel.ReviewViewModel
import com.example.learndeck.viewmodel.ReviewViewModelFactory
import kotlinx.coroutines.launch

class ReviewActivity : ComponentActivity() {

    companion object {
        const val EXTRA_DECK_NAME = "deck_name"
        const val EXTRA_DECK_CODE = "deck_code"
    }

    // 1. View Binding instance declaration
    private lateinit var binding: ReviewActivityBinding

    // 2. ViewModel instantiation
    private val viewModel: ReviewViewModel by viewModels {
        val repository = (application as LanguageApp).repository
        ReviewViewModelFactory(repository)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // --- UI Setup ---
        // Initialize View Binding and set the content view
        binding = ReviewActivityBinding.inflate(layoutInflater)
        setContentView(binding.root) // Set the view root obtained from binding

        // 2. Initialize the Session
        val deckName = intent.getStringExtra(EXTRA_DECK_NAME) ?: "English"
        val deckCode = intent.getStringExtra(EXTRA_DECK_CODE) ?: "en"
        viewModel.startSession(deckName, deckCode)

        // 3. Connect the UI interaction and data observation
        setupClickListeners()
        setupObservers()
    }

    /** Sets up click handlers for the 'Show Answer' button and the four feedback buttons. */
    private fun setupClickListeners() {
        // --- Show Answer Button ---
        binding.showAnswerButton.setOnClickListener {
            viewModel.toggleTranslationVisibility()
        }

        // --- Feedback Buttons ---
        binding.feedbackForget.setOnClickListener {
            viewModel.processUserFeedback(1)
            resetUIForNextWord()
        }

        binding.feedbackKeepWorking.setOnClickListener {
            viewModel.processUserFeedback(2)
            resetUIForNextWord()
        }

        binding.feedbackWorking.setOnClickListener {
            viewModel.processUserFeedback(3)
            resetUIForNextWord()
        }

        binding.feedbackMastered.setOnClickListener {
            viewModel.processUserFeedback(4)
            resetUIForNextWord()
        }
    }

    /** Resets visibility to the 'Question' phase while waiting for the next word. */
    private fun resetUIForNextWord() {
        // Hide the 'Answer' and 'Feedback' sections
        binding.translationLayout.visibility = View.GONE
        binding.feedbackLayout.visibility = View.GONE
        // Show the 'Show Answer' button
        binding.showAnswerButton.visibility = View.VISIBLE
    }

    private fun setupObservers() {
        // 1. Observe the current word and update TextViews
        lifecycleScope.launch {
            viewModel.currentWord.collect { word ->
                word?.let {
                    // Update the word and description views
                    binding.deckTextView.text = it.deckName
                    binding.wordTextView.text = it.wordInLanguage
                    binding.descriptionTextView.text = it.description
                    // Join the List<String> into a clean string for display
                    binding.translationTextView.text = it.correctResponseJson
                } ?: run {
                    // Handle the case where the deck is empty or still loading
                    binding.wordTextView.text = "All done for now! Check back later."
                    binding.descriptionTextView.text = ""
                    binding.showAnswerButton.visibility = View.GONE
                    binding.translationLayout.visibility = View.GONE
                    binding.feedbackLayout.visibility = View.GONE
                }
            }
        }

        // 2. Observe the translation visibility state and manage UI groups
        lifecycleScope.launch {
            viewModel.isTranslationVisible.collect { isVisible ->
                if (isVisible) {
                    // Show answer and feedback options
                    binding.translationLayout.visibility = View.VISIBLE
                    binding.feedbackLayout.visibility = View.VISIBLE
                    binding.showAnswerButton.visibility = View.GONE
                } else {
                    // Hide answer and feedback, show only the 'Show Answer' button
                    binding.translationLayout.visibility = View.GONE
                    binding.feedbackLayout.visibility = View.GONE
                    binding.showAnswerButton.visibility = View.VISIBLE
                }
            }
        }
    }
}