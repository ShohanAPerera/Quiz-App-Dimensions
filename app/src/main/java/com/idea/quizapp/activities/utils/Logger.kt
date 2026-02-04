package com.idea.quizapp.utils

import android.util.Log

object Logger {

    fun d(tag: String = "QuizApp", message: String) {
        Log.d(tag, message)
    }

    // CORRECT: Add third parameter for exception
    fun e(tag: String = "QuizApp", message: String, exception: Throwable? = null) {
        if (exception != null) {
            Log.e(tag, message, exception)
        } else {
            Log.e(tag, message)
        }
    }

    fun i(tag: String = "QuizApp", message: String) {
        Log.i(tag, message)
    }

    fun w(tag: String = "QuizApp", message: String) {
        Log.w(tag, message)
    }
}