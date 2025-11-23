package com.example.learndeck

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import androidx.activity.ComponentActivity
import androidx.activity.viewModels
import androidx.core.view.isVisible
import androidx.lifecycle.lifecycleScope
import com.example.learndeck.data.model.Deck
import com.example.learndeck.data.utils.Logger
import com.example.learndeck.databinding.DeckSelectBinding
import com.example.learndeck.viewmodel.DeckSelectionViewModel
import com.example.learndeck.viewmodel.DeckSelectionViewModelFactory
import kotlinx.coroutines.launch

class DeckSelectionActivity : ComponentActivity() {

    private companion object {
        private const val TAG = "DeckSelectionActivity"
    }

    private lateinit var binding: DeckSelectBinding

    // Instantiate the ViewModel dedicated to fetching the deck list
    private val viewModel: DeckSelectionViewModel by viewModels {
        val repository = (application as LanguageApp).repository
        DeckSelectionViewModelFactory(repository)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Initialize View Binding for the new layout
        binding = DeckSelectBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupObservers()
    }

    private fun setupObservers() {
        // Observe the list of available decks from the ViewModel
        lifecycleScope.launch {
            viewModel.deckList.collect { decks ->
                // Check loading state
                if (decks.isEmpty() && binding.loadingProgressBar.isVisible) {
                    // Still loading or no decks found
                    Logger(TAG).d("Deck list is empty or still loading.")
                    binding.loadingProgressBar.visibility = View.VISIBLE
                    return@collect
                }
                binding.loadingProgressBar.visibility = View.GONE
                renderDeckSelection(decks)
            }
        }
    }

    /** Dynamically creates buttons for each deck and adds them to the scrollable container. */
    private fun renderDeckSelection(decks: List<Deck>) {
        // Clear old buttons to prevent duplicates on redraw
        binding.deckListContainer.removeAllViews()

        if (decks.isEmpty()) {
            val textView = TextView(this).apply {
                text = "No decks available. Create one to start studying!"
                textSize = 18f
                gravity = View.TEXT_ALIGNMENT_CENTER
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                )
            }
            binding.deckListContainer.addView(textView)
            return
        }

        decks.forEach { deck ->
            val deckButton = Button(this).apply {
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                ).apply {
                    setMargins(0, 0, 0, 16) // Add margin to the bottom of each button
                }
                text = deck.name
                textSize = 20f
                setPadding(32, 32, 32, 32)
                setBackgroundResource(R.drawable.rounded_card_background) // Use a nice background

                setOnClickListener {
                    // Start the ReviewActivity, passing the deckCode
                    val intent =
                        Intent(this@DeckSelectionActivity, ReviewActivity::class.java).apply {
                            putExtra(ReviewActivity.EXTRA_DECK_CODE, deck.deckCode)
                            putExtra(ReviewActivity.EXTRA_DECK_NAME, deck.name)
                        }
                    startActivity(intent)
                }
            }
            binding.deckListContainer.addView(deckButton)
        }
    }
}