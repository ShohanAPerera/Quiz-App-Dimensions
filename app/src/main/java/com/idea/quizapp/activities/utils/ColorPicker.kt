package com.cheezycode.quizzed.utils

object ColorPicker {
    private val colors = arrayOf(
        "#0a0101", "#0a0101", "#0a0101", "#0a0101", "#0a0101"
    )

    fun getColor(): String {
        return colors.random()
    }
}