package com.example.learndeck.viewmodel

// In viewmodel package

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.learndeck.repository.DBRepository

class ReviewViewModelFactory(private val repository: DBRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(ReviewViewModel::class.java)) {
            // Provide the repository to the ReviewViewModel constructor
            @Suppress("UNCHECKED_CAST")
            return ReviewViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}