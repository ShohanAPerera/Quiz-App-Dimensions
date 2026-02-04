package com.idea.quizapp.models

import java.io.Serializable

data class MatchDetail(
    val userId: String = "",
    val name: String = "",
    val similarity: Int = 0,
    val profileImageUrl: String = "",
    val quizTitle: String = "",
    val quizId: String = "",
    val category: String = ""
) : Serializable {
    // Optional: Add a serial version UID for compatibility
    companion object {
        private const val serialVersionUID = 1L
    }
}