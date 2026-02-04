package com.idea.quizapp.utils

object PerspectiveMapper {

    fun getPerspectiveForOption(quizCategory: String, optionIndex: Int): String {
        return when (quizCategory) {
            "Politics" -> getPoliticsPerspective(optionIndex)
            "Technology" -> getTechnologyPerspective(optionIndex)
            "Religion" -> getReligionPerspective(optionIndex)
            "Economic" -> getEconomicPerspective(optionIndex)
            "Law" -> getLawPerspective(optionIndex)
            "Physics"-> getPhysicsPerspective(optionIndex)
            else -> "Unknown"
        }
    }

    private fun getEconomicPerspective(optionIndex: Int): String {
        return when (optionIndex) {
            0 -> "Capitalism"      // option1
            1 -> "Socialism" // option2
            2 -> "Keynesian"  // option3
            3 -> "Free-Market"    // option4
            4 -> "Minimalism"    // option5
            else -> "Unknown"
        }
    }
    private fun getLawPerspective(optionIndex: Int): String {
        return when (optionIndex) {
            0 -> "Legal Positivist"      // option1
            1 -> "Natural Law Theorist"
            2 -> "Legal Realist"  // option3
            3 -> "Restorative Justice"    // option4
            4 -> "Marxist"    // option5
            else -> "Unknown"
        }
    }

    private fun getPhysicsPerspective(optionIndex: Int): String {
        return when (optionIndex) {
            0 -> "Materialist"      // option1
            1 -> "Idealist"
            2 -> "Mathematical"  // option3
            3 -> "Simulationist"    // option4
            4 -> "Sceptic"    // option5
            else -> "Unknown"
        }
    }


    private fun getPoliticsPerspective(optionIndex: Int): String {
        return when (optionIndex) {
            0 -> "Liberal"      // option1
            1 -> "Conservative" // option2
            2 -> "Libertarian"  // option3
            3 -> "Socialist"    // option4
            4 -> "Anarchist"    // option5
            else -> "Unknown"
        }
    }

    private fun getTechnologyPerspective(optionIndex: Int): String {
        return when (optionIndex) {
            0 -> "Transhumanist"   // option1
            1 -> "Luddite"         // option2
            2 -> "Scientist"       // option3
            3 -> "Postmodernist"   // option4
            4 -> "Environmentalist"// option5
            else -> "Unknown"
        }
    }

    private fun getReligionPerspective(optionIndex: Int): String {
        return when (optionIndex) {
            0 -> "Theism"  // option1
            1 -> "Atheism"  // option2
            2 -> "Agnosticism"   // option3
            3 -> "Humanism"    // option4
            4 -> "Pantheism"     // option5
            else -> "Unknown"
        }
    }

    fun getAvailablePerspectives(quizCategory: String): List<String> {
        return when (quizCategory) {
            "Politics" -> listOf("Liberal", "Conservative", "Libertarian", "Socialist", "Anarchist")
            "Technology" -> listOf("Transhumanist", "Luddite", "Scientist", "Postmodernist", "Environmentalist")
            "Religion" -> listOf("Theism", "Atheism", "Agnosticism", "Humanism", "Pantheism")
            "Economic" -> listOf("Capitalism", "Socialism", "Keynesian", "Free-Market", "Minimalism")
            "Law" -> listOf("Legal Positivist", "Natural Law Theorist", "Legal Realist", "Restorative Justice", "Marxist")
            "Physics" -> listOf("Materialist", "Idealist", "Mathematical", "Simulationist", "Sceptic")

            else -> emptyList()
        }
    }
}