package com.idea.quizapp.models

data class Perspective(
    val quizId: String = "",
    val quizTitle: String = "",
    val category: String = "",
    val totalQuestions: Int = 0,
    val timestamp: com.google.firebase.Timestamp? = null,
    val userId: String? = null
)