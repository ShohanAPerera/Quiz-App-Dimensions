package com.cheezycode.quizzed.models

data class ProcessedQuestion(
    var id: String = "",
    var description: String = "",
    var options: List<ProcessedOption> = emptyList()
)

data class ProcessedOption(
    var text: String = "",
    var perspective: String = ""
)