package com.cheezycode.quizzed.models

data class Quiz(
    var title: String = "",
    var category: String = "", // Add this field
    var questions: Map<String, Question> = mapOf()
)