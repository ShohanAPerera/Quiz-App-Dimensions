// models/UserPerspective.kt
package com.cheezycode.quizzed.models

import com.google.firebase.Timestamp

data class UserPerspective(
    val userId: String = "",
    val userName: String = "",
    val profileImageUrl: String = "",
    val quizId: String = "",
    val quizTitle: String = "",
    val quizCategory: String = "",

    // Store the actual answers
    val answers: Map<String, String> = mapOf(),
    val answerArray: List<Int> = listOf(), // Convert answers to numbers [1-5]

    // Perspective analysis results
    val scores: Map<String, Int> = mapOf(), // e.g., "Liberal" -> 5, "Conservative" -> 3
    val dominantPerspective: String = "",
    val perspectiveRange: String = "",
    val archetypeName: String = "",
    val spectrumPosition: Float = 0f,
    val spectrumLabel: String = "",

    // Match related
    val matchScore: Int = 0, // Similarity percentage with other users
    val tags: List<String> = listOf(), // For filtering

    val totalQuestions: Int = 0,
    val timestamp: Timestamp = Timestamp.now()
) {
    // Helper to generate unique ID for this perspective
    fun generateId(): String {
        return "${userId}_${quizCategory}_${quizId}_${timestamp.seconds}"
    }

    // Convert to Map for Firestore
    fun toMap(): Map<String, Any> {
        return mapOf(
            "userId" to userId,
            "userName" to userName,
            "quizId" to quizId,
            "quizTitle" to quizTitle,
            "quizCategory" to quizCategory,
            "answers" to answers,
            "answerArray" to answerArray,
            "scores" to scores,
            "dominantPerspective" to dominantPerspective,
            "perspectiveRange" to perspectiveRange,
            "archetypeName" to archetypeName,
            "spectrumPosition" to spectrumPosition,
            "spectrumLabel" to spectrumLabel,
            "matchScore" to matchScore,
            "tags" to tags,
            "totalQuestions" to totalQuestions,
            "timestamp" to timestamp
        )
    }
}