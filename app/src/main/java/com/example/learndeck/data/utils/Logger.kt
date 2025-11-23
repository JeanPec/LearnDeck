package com.example.learndeck.data.utils

import android.util.Log

class Logger(private val tag: String) {

    // Helper constant for Log.ERROR level (always enabled)
    private val ERROR_TAG = "LEARN_DECK_ERROR"

    /**
     * Logs verbose messages. Enabled only in debug builds.
     */
    fun v(message: String) {
        Log.v(tag, message)
    }

    /**
     * Logs debug messages. Enabled only in debug builds.
     */
    fun d(message: String) {
        Log.d(tag, message)
    }

    /**
     * Logs informational messages. Enabled only in debug builds.
     */
    fun i(message: String) {
        Log.i(tag, message)
    }

    /**
     * Logs warning messages. Enabled only in debug builds.
     */
    fun w(message: String) {
        Log.w(tag, message)
    }

    /**
     * Logs error messages. Always enabled regardless of build type.
     */
    fun e(message: String, throwable: Throwable? = null) {
        // Errors are usually critical and should always be logged/reported
        if (throwable != null) {
            Log.e(ERROR_TAG, "$tag: $message", throwable)
        } else {
            Log.e(ERROR_TAG, "$tag: $message")
        }
    }
}