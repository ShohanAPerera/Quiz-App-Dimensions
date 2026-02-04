// PerspectiveMatchAlgorithm.kt
package com.idea.quizapp.utils

import kotlin.math.abs
//
//object PerspectiveMatchAlgorithm {
//
//    /**
//     * Calculate similarity between two users' perspectives
//     * @param answers1 First user's answers as list [1, 3, 2, 4, 5]
//     * @param answers2 Second user's answers as list [1, 3, 2, 4, 5]
//     * @return Match percentage (0-100)
//     */
//    fun calculatePerspectiveSimilarity(answers1: List<Int>, answers2: List<Int>): Int {
//        if (answers1.size != answers2.size || answers1.isEmpty()) return 0
//
//        var sameAnswers = 0
//        var closeAnswers = 0
//
//        for (i in answers1.indices) {
//            val diff = abs(answers1[i] - answers2[i])
//            when (diff) {
//                0 -> sameAnswers++       // Exact match
//                1 -> closeAnswers += 2   // Close match (weighted less)
//                2 -> closeAnswers += 1   // Somewhat close
//            }
//        }
//
//        val totalPoints = sameAnswers * 3 + closeAnswers
//        val maxPoints = answers1.size * 3
//
//        return (totalPoints.toDouble() / maxPoints * 100).toInt()
//    }
//
//    /**
//     * Find the closest matching user for a given quiz
//     * @param currentUserId User to find match for
//     * @param quizId Quiz to match on
//     * @param allPerspectives Map of userId -> their answer array
//     * @return Best matching user ID and similarity percentage
//     */
//    fun findClosestMatch(
//        currentUserId: String,
//        quizId: String,
//        allPerspectives: Map<String, List<Int>>
//    ): Pair<String, Int>? {
//        val currentUserAnswers = allPerspectives[currentUserId] ?: return null
//
//        var bestMatchUserId: String? = null
//        var bestSimilarity = 0
//
//        for ((userId, answers) in allPerspectives) {
//            if (userId != currentUserId) {
//                val similarity = calculatePerspectiveSimilarity(currentUserAnswers, answers)
//                if (similarity > bestSimilarity) {
//                    bestSimilarity = similarity
//                    bestMatchUserId = userId
//                }
//            }
//        }
//
//        return bestMatchUserId?.let { it to bestSimilarity }
//    }
//
//    /**
//     * Find top N closest matches
//     */
//    fun findTopMatches(
//        currentUserId: String,
//        allPerspectives: Map<String, List<Int>>,
//        limit: Int = 5
//    ): List<Pair<String, Int>> {
//        val currentUserAnswers = allPerspectives[currentUserId] ?: return emptyList()
//
//        val matches = mutableListOf<Pair<String, Int>>()
//
//        for ((userId, answers) in allPerspectives) {
//            if (userId != currentUserId) {
//                val similarity = calculatePerspectiveSimilarity(currentUserAnswers, answers)
//                matches.add(userId to similarity)
//            }
//        }
//
//        // Sort by similarity (highest first) and take top N
//        return matches.sortedByDescending { it.second }.take(limit)
//    }
//
//    /**
//     * Find matches by topic/category
//     */
//    fun findMatchesByTopic(
//        currentUserId: String,
//        topic: String,
//        userTopics: Map<String, List<String>>, // userId -> list of topics they've taken
//        allPerspectives: Map<String, Map<String, List<Int>>> // userId -> (quizId -> answers)
//    ): List<Triple<String, String, Int>> {
//        val matches = mutableListOf<Triple<String, String, Int>>()
//
//        // Find users who have taken the same topic
//        for ((userId, topics) in userTopics) {
//            if (userId != currentUserId && topics.contains(topic)) {
//                // Get both users' perspectives for this topic
//                val currentUserQuiz = findQuizByTopic(currentUserId, topic, allPerspectives)
//                val otherUserQuiz = findQuizByTopic(userId, topic, allPerspectives)
//
//                if (currentUserQuiz != null && otherUserQuiz != null) {
//                    val similarity = calculatePerspectiveSimilarity(
//                        currentUserQuiz.second,
//                        otherUserQuiz.second
//                    )
//                    matches.add(Triple(userId, otherUserQuiz.first, similarity))
//                }
//            }
//        }
//
//        return matches.sortedByDescending { it.third }
//    }
//
//    private fun findQuizByTopic(
//        userId: String,
//        topic: String,
//        allPerspectives: Map<String, Map<String, List<Int>>>
//    ): Pair<String, List<Int>>? {
//        // Implementation depends on your data structure
//        return null
//    }
//}

//object PerspectiveMatchAlgorithm {
//
//    /**
//     * Find users who match on a specific percentage of their answer choices
//     * Example: Both users selected Materialist (option 1) 50% of the time
//     */
//    fun findUsersByOptionPercentage(
//        targetUserId: String,
//        targetOption: Int, // e.g., 1 = Materialist
//        targetPercentage: Double = 0.5, // 50%
//        tolerance: Double = 0.1, // ±10% tolerance
//        allUsersAnswers: Map<String, List<Int>>
//    ): List<Triple<String, Double, Double>> {
//
//        val targetUserAnswers = allUsersAnswers[targetUserId] ?: return emptyList()
//
//        // Calculate target user's percentage for the option
//        val targetUserCount = targetUserAnswers.count { it == targetOption }
//        val targetUserPercentage = targetUserCount.toDouble() / targetUserAnswers.size
//
//        val matches = mutableListOf<Triple<String, Double, Double>>()
//
//        for ((userId, answers) in allUsersAnswers) {
//            if (userId == targetUserId) continue
//
//            // Calculate this user's percentage for the option
//            val userCount = answers.count { it == targetOption }
//            val userPercentage = userCount.toDouble() / answers.size
//
//            // Check if within tolerance range
//            if (Math.abs(userPercentage - targetUserPercentage) <= tolerance) {
//                // Calculate overall similarity as bonus
//                val overallSimilarity = calculateOverallSimilarity(targetUserAnswers, answers)
//                matches.add(Triple(userId, userPercentage, overallSimilarity))
//            }
//        }
//
//        return matches.sortedByDescending { it.third } // Sort by overall similarity
//    }
//
//    /**
//     * Find users with similar answer distribution patterns
//     */
//    fun findUsersByDistribution(
//        targetUserId: String,
//        allUsersAnswers: Map<String, List<Int>>,
//        numOptions: Int = 5
//    ): List<Pair<String, Double>> {
//
//        val targetAnswers = allUsersAnswers[targetUserId] ?: return emptyList()
//
//        // Calculate option distribution for target user
//        val targetDistribution = calculateOptionDistribution(targetAnswers, numOptions)
//
//        val matches = mutableListOf<Pair<String, Double>>()
//
//        for ((userId, answers) in allUsersAnswers) {
//            if (userId == targetUserId) continue
//
//            val userDistribution = calculateOptionDistribution(answers, numOptions)
//
//            // Calculate distribution similarity (Bhattacharyya coefficient)
//            val distributionSimilarity = calculateDistributionSimilarity(
//                targetDistribution,
//                userDistribution
//            )
//
//            matches.add(userId to distributionSimilarity)
//        }
//
//        return matches.sortedByDescending { it.second }
//    }
//
//    /**
//     * Calculate what percentage of options each user selects
//     */
//    private fun calculateOptionDistribution(answers: List<Int>, numOptions: Int): List<Double> {
//        val counts = IntArray(numOptions) { 0 }
//
//        answers.forEach { answer ->
//            if (answer in 1..numOptions) {
//                counts[answer - 1]++
//            }
//        }
//
//        return counts.map { it.toDouble() / answers.size }
//    }
//
//    /**
//     * Bhattacharyya coefficient for distribution similarity
//     * Measures overlap between two probability distributions
//     */
//    private fun calculateDistributionSimilarity(
//        dist1: List<Double>,
//        dist2: List<Double>
//    ): Double {
//        var similarity = 0.0
//        for (i in dist1.indices) {
//            similarity += Math.sqrt(dist1[i] * dist2[i])
//        }
//        return similarity // Range: 0 (no overlap) to 1 (identical)
//    }
//
//    private fun calculateOverallSimilarity(answers1: List<Int>, answers2: List<Int>): Double {
//        val matches = answers1.zip(answers2).count { (a1, a2) -> a1 == a2 }
//        return matches.toDouble() / answers1.size
//    }
//
//    fun findTopMatches(
//        currentUserId: String,
//        allPerspectives: Map<String, List<Int>>,
//        limit: Int = 5
//    ): List<Pair<String, Int>> {
//        val currentUserAnswers = allPerspectives[currentUserId] ?: return emptyList()
//
//        val matches = mutableListOf<Pair<String, Int>>()
//
//        for ((userId, answers) in allPerspectives) {
//            if (userId != currentUserId) {
//                val similarity = calculatePerspectiveSimilarity(currentUserAnswers, answers)
//                matches.add(userId to similarity)
//            }
//        }
//
//        // Sort by similarity (highest first) and take top N
//        return matches.sortedByDescending { it.second }.take(limit)
//    }
//
//    fun calculatePerspectiveSimilarity(answers1: List<Int>, answers2: List<Int>): Int {
//        if (answers1.size != answers2.size || answers1.isEmpty()) return 0
//
//        var sameAnswers = 0
//        var closeAnswers = 0
//
//        for (i in answers1.indices) {
//            val diff = abs(answers1[i] - answers2[i])
//            when (diff) {
//                0 -> sameAnswers++       // Exact match
//                1 -> closeAnswers += 2   // Close match (weighted less)
//                2 -> closeAnswers += 1   // Somewhat close
//            }
//        }
//
//        val totalPoints = sameAnswers * 3 + closeAnswers
//        val maxPoints = answers1.size * 3
//
//        return (totalPoints.toDouble() / maxPoints * 100).toInt()
//    }
//}

object PerspectiveMatchAlgorithm {

    /**
     * Binary similarity: Only exact matches count
     * @param answers1 First user's answers as list [1, 3, 2, 4, 5]
     * @param answers2 Second user's answers as list [1, 3, 2, 4, 5]
     * @return Match percentage (0-100) based on EXACT matches only
     */
    fun calculateExactMatchSimilarity(answers1: List<Int>, answers2: List<Int>): Int {
        if (answers1.size != answers2.size || answers1.isEmpty()) return 0

        var exactMatches = 0

        for (i in answers1.indices) {
            if (answers1[i] == answers2[i]) {
                exactMatches++
            }
            // No points for close matches - 1 vs 2 is NOT similar in philosophy!
        }

        return (exactMatches.toDouble() / answers1.size * 100).toInt()
    }

    /**
     * Find matches based on exact perspective alignment
     * Only returns users with similarity ≥ threshold (default 75%)
     */
    fun findExactMatches(
        currentUserId: String,
        allPerspectives: Map<String, List<Int>>,
        threshold: Int = 75
    ): List<Pair<String, Int>> {
        val currentUserAnswers = allPerspectives[currentUserId] ?: return emptyList()

        val matches = mutableListOf<Pair<String, Int>>()

        for ((userId, answers) in allPerspectives) {
            if (userId != currentUserId) {
                val similarity = calculateExactMatchSimilarity(currentUserAnswers, answers)
                if (similarity >= threshold) {
                    matches.add(userId to similarity)
                }
            }
        }

        return matches.sortedByDescending { it.second }
    }

    /**
     * Check if two users have compatible perspectives
     * Returns true only if they agree on threshold% of questions
     */
    fun arePerspectivesCompatible(
        answers1: List<Int>,
        answers2: List<Int>,
        threshold: Int = 75
    ): Boolean {
        val similarity = calculateExactMatchSimilarity(answers1, answers2)
        return similarity >= threshold
    }

    /**
     * Find users with identical perspectives on specific questions
     * Useful for finding people who think exactly like you on key issues
     */
    fun findUsersWithIdenticalAnswers(
        currentUserId: String,
        allPerspectives: Map<String, List<Int>>,
        questionIndices: List<Int> // Which questions matter most
    ): List<Pair<String, Int>> {
        val currentUserAnswers = allPerspectives[currentUserId] ?: return emptyList()

        val matches = mutableListOf<Pair<String, Int>>()

        for ((userId, answers) in allPerspectives) {
            if (userId != currentUserId) {
                var matchesOnKeyQuestions = 0

                for (index in questionIndices) {
                    if (index < currentUserAnswers.size && index < answers.size) {
                        if (currentUserAnswers[index] == answers[index]) {
                            matchesOnKeyQuestions++
                        }
                    }
                }

                val keyMatchPercentage = if (questionIndices.isNotEmpty()) {
                    (matchesOnKeyQuestions.toDouble() / questionIndices.size * 100).toInt()
                } else 0

                if (keyMatchPercentage >= 75) {
                    matches.add(userId to keyMatchPercentage)
                }
            }
        }

        return matches.sortedByDescending { it.second }
    }
        fun findTopMatches(
        currentUserId: String,
        allPerspectives: Map<String, List<Int>>,
        limit: Int = 5
    ): List<Pair<String, Int>> {
        val currentUserAnswers = allPerspectives[currentUserId] ?: return emptyList()

        val matches = mutableListOf<Pair<String, Int>>()

        for ((userId, answers) in allPerspectives) {
            if (userId != currentUserId) {
                val similarity = calculatePerspectiveSimilarity(currentUserAnswers, answers)
                matches.add(userId to similarity)
            }
        }

        // Sort by similarity (highest first) and take top N
        return matches.sortedByDescending { it.second }.take(limit)
    }
        fun calculatePerspectiveSimilarity(answers1: List<Int>, answers2: List<Int>): Int {
        if (answers1.size != answers2.size || answers1.isEmpty()) return 0

        var sameAnswers = 0
        var closeAnswers = 0

        for (i in answers1.indices) {
            val diff = abs(answers1[i] - answers2[i])
            when (diff) {
                0 -> sameAnswers++       // Exact match
                1 -> closeAnswers += 2   // Close match (weighted less)
                2 -> closeAnswers += 1   // Somewhat close
            }
        }

        val totalPoints = sameAnswers * 3 + closeAnswers
        val maxPoints = answers1.size * 3

        return (totalPoints.toDouble() / maxPoints * 100).toInt()
    }
}