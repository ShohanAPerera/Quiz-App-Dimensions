package com.cheezycode.quizzed.utils

import com.idea.quizapp.R

object IconPicker {
    val icons = arrayOf(
        R.drawable.ic_icon_1,
        R.drawable.ic_icon_2,
        R.drawable.ic_icon_3,
        R.drawable.ic_icon_4,
        R.drawable.ic_icon_5,
        R.drawable.ic_icon_6,
        R.drawable.ic_icon_7,
        R.drawable.ic_icon_8
    )
    var currentIcon = 0

    // Fixed icon mapping based on quiz titles
    private val titleToIconMap = mapOf(
        // Politics category
        "POLITICS" to R.drawable.politics_icon,

    )

    // Get icon based on quiz title
    fun getIconForTitle(title: String): Int {
        // Try exact match first
        titleToIconMap[title.uppercase()]?.let { return it }

        // Try partial match for flexibility
        val upperTitle = title.uppercase()
        titleToIconMap.forEach { (key, icon) ->
            if (upperTitle.contains(key)) {
                return icon
            }
        }

        // Fallback to category-based
        return getFallbackIcon(title)
    }

    // Fallback method based on category keywords
    private fun getFallbackIcon(title: String): Int {
        val upperTitle = title.uppercase()
        return when {
            upperTitle.contains("POLITIC") || upperTitle.contains("GOVERNMENT") -> R.drawable.ic_icon_1
            upperTitle.contains("TECH") || upperTitle.contains("AI") || upperTitle.contains("DIGITAL") -> R.drawable.ic_icon_2
            upperTitle.contains("RELIGION") || upperTitle.contains("GOD") || upperTitle.contains("SPIRITUAL") -> R.drawable.ic_icon_3
            upperTitle.contains("SCIENCE") || upperTitle.contains("RESEARCH") -> R.drawable.ic_icon_4
            upperTitle.contains("PHILOSOPHY") || upperTitle.contains("THOUGHT") -> R.drawable.ic_icon_5
            upperTitle.contains("ETHIC") || upperTitle.contains("MORAL") -> R.drawable.ic_icon_6
            upperTitle.contains("CULTURE") || upperTitle.contains("ART") -> R.drawable.ic_icon_7
            else -> R.drawable.ic_icon_8 // Default icon
        }
    }

    // Original method for backward compatibility
    fun getIcon(): Int {
        currentIcon = (currentIcon + 1) % icons.size
        return icons[currentIcon]
    }
}