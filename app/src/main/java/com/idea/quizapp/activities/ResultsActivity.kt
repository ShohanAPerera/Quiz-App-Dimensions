 package com.idea.quizapp.activities

import android.animation.ValueAnimator
import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.View
import android.view.animation.OvershootInterpolator
import android.widget.LinearLayout
import android.widget.RelativeLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.cheezycode.quizzed.models.UserPerspective
import com.idea.quizapp.R
import com.idea.quizapp.databinding.ActivityResultBinding
import com.idea.quizapp.utils.AnalyticsHelper
import com.idea.quizapp.utils.PerspectiveMapper
import com.google.firebase.Timestamp
import com.google.firebase.firestore.FieldValue
import java.util.ArrayList
import java.util.HashMap

class ResultsActivity : AppCompatActivity() {

    private lateinit var binding: ActivityResultBinding
    private lateinit var firebaseAuth: FirebaseAuth
    private lateinit var firestore: FirebaseFirestore
    private var quizCategory: String = ""
    private lateinit var analyticsResult: AnalyticsHelper.AnalyticsResult

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        Log.d("ResultsActivity", "=== RESULTS ACTIVITY STARTED ===")

        binding = ActivityResultBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Initialize Firebase
        firebaseAuth = FirebaseAuth.getInstance()
        firestore = FirebaseFirestore.getInstance()

        // Get category from intent
        quizCategory = intent.getStringExtra("QUIZ_CATEGORY") ?: "Unknown"
        Log.d("ResultsActivity", "Quiz category: $quizCategory")

        // Get results data from intent
        val scores = intent.getSerializableExtra("SCORES") as? HashMap<String, Int>
        val dominant = intent.getStringExtra("DOMINANT") ?: "Unknown"
        val range = intent.getStringExtra("RANGE") ?: "Unknown"

        Log.d("ResultsActivity", "cores received: $scores")
        Log.d("ResultsActivity", "Dominant: $dominant, Range: $range")

        // Calculate total questions
        val totalQuestions = scores?.values?.sum() ?: 0

        // Generate analytics
        if (scores != null && totalQuestions > 0) {
            analyticsResult = AnalyticsHelper.analyzeResults(quizCategory, scores, totalQuestions)
        } else {
            // Fallback for empty scores
            analyticsResult = AnalyticsHelper.AnalyticsResult(
                archetypeName = "Balanced Thinker",
                archetypeDescription = "You have a well-rounded perspective.",
                strengths = listOf("Open-minded", "Adaptable"),
                weaknesses = listOf("May lack strong convictions"),
                spectrumPosition = 0f,
                spectrumLabel = "Centrist",
                spectrumAnalysis = "You have a balanced view on this topic.",
                recommendations = listOf("Explore different perspectives", "Take the quiz again")
            )
        }

        // Display the results
        displayResults(scores ?: hashMapOf(), dominant, range)

        // Display analytics
        displayAnalytics()

        // Save user perspective and setup match button
        saveUserPerspective()
        setupMatchButton()
        setupButtonListeners()
    }

    // MOVE ALL THESE METHODS OUTSIDE THE ELSE BLOCK:

    private fun saveUserPerspective() {
        val currentUser = firebaseAuth.currentUser
        currentUser?.let { user ->
            // Get data from intent
            val scores = intent.getSerializableExtra("SCORES") as? HashMap<String, Int> ?: hashMapOf()
            val dominant = intent.getStringExtra("DOMINANT") ?: "Unknown"
            val range = intent.getStringExtra("RANGE") ?: "Unknown"
            val quizTitle = intent.getStringExtra("QUIZ_TITLE") ?: "Unknown Quiz"

            // Get user answers (if available from quiz)
            val userAnswers = intent.getSerializableExtra("USER_ANSWERS") as? HashMap<String, String>

            // Convert to answer array - IMPORTANT for matching!
            val answerArray = if (userAnswers != null) {
                convertAnswersToArray(userAnswers)
            } else {
                // Fallback: create from scores distribution
                createAnswerArrayFromScores(scores)
            }

            Log.d("ResultsActivity", "Answer array for matching: $answerArray")

            // Create perspective object with timestamp
            val perspective = UserPerspective(
                userId = user.uid,
                userName = user.displayName ?: "Anonymous",
                quizId = quizTitle.hashCode().toString(),
                quizTitle = quizTitle,
                quizCategory = quizCategory,
                answers = userAnswers ?: mapOf(), // Store actual answers if available
                answerArray = answerArray, // This is key for matching algo
                scores = scores,
                dominantPerspective = dominant,
                perspectiveRange = range,
                archetypeName = analyticsResult.archetypeName,
                spectrumPosition = analyticsResult.spectrumPosition,
                spectrumLabel = analyticsResult.spectrumLabel,
                totalQuestions = scores.values.sum(),
                tags = listOf(quizCategory, dominant, analyticsResult.archetypeName),
                timestamp = Timestamp.now()
            )

            // Save in 3 places:
            savePerspectiveInThreePlaces(perspective)

        } ?: run {
            Log.e("Results", "No user logged in")
            Toast.makeText(this, "Please log in to save your perspective", Toast.LENGTH_SHORT).show()
        }
    }

    private fun savePerspectiveInThreePlaces(perspective: UserPerspective) {
        // 1. Save to user's latest perspective by category
        saveAsLatestPerspective(perspective)

        // 2. Save to user's personal history
        saveToUserHistory(perspective)

        // 3. Save to global collection for matching
        saveToGlobalPerspectives(perspective)
    }

    private fun saveAsLatestPerspective(perspective: UserPerspective) {
        firestore.collection("users")
            .document(perspective.userId)
            .collection("latest_perspectives")
            .document(perspective.quizCategory) // Use category as document ID
            .set(perspective.toMap())
            .addOnSuccessListener {
                Log.d("Results", "Latest perspective saved for category: ${perspective.quizCategory}")

                // Also update the main user document
                updateUserDocument(perspective)
            }
            .addOnFailureListener { e ->
                Log.e("Results", "Failed to save latest perspective: ${e.message}")
            }
    }

    private fun updateUserDocument(perspective: UserPerspective) {
        val updateData = mapOf(
            "lastQuizTaken" to perspective.quizTitle,
            "lastQuizCategory" to perspective.quizCategory,
            "latestArchetype" to perspective.archetypeName,
            "lastQuizTimestamp" to perspective.timestamp,
            "updatedAt" to FieldValue.serverTimestamp()
        )

        firestore.collection("users")
            .document(perspective.userId)
            .update(updateData)
            .addOnSuccessListener {
                Log.d("Results", "User document updated")
            }
            .addOnFailureListener { e ->
                Log.e("Results", "Failed to update user document: ${e.message}")
            }
    }

    private fun saveToUserHistory(perspective: UserPerspective) {
        val historyId = "${perspective.quizId}_${System.currentTimeMillis()}"

        firestore.collection("users")
            .document(perspective.userId)
            .collection("quiz_history")
            .document(historyId)
            .set(perspective.toMap())
            .addOnSuccessListener {
                Log.d("Results", "Quiz history saved")
            }
            .addOnFailureListener { e ->
                Log.e("Results", "Failed to save quiz history: ${e.message}")
            }
    }

    private fun convertAnswersToArray(userAnswers: Map<String, String>): List<Int> {
        val answerArray = mutableListOf<Int>()

        userAnswers.values.forEach { answer ->
            // Convert answer text to number 1-5 based on your quiz structure
            val answerValue = when {
                answer.contains("Strongly Agree") -> 5
                answer.contains("Agree") -> 4
                answer.contains("Neutral") -> 3
                answer.contains("Disagree") -> 2
                answer.contains("Strongly Disagree") -> 1
                answer.contains("Option 1") -> 1
                answer.contains("Option 2") -> 2
                answer.contains("Option 3") -> 3
                answer.contains("Option 4") -> 4
                answer.contains("Option 5") -> 5
                else -> 3 // Default middle
            }
            answerArray.add(answerValue)
        }

        return answerArray
    }

    private fun createAnswerArrayFromScores(scores: Map<String, Int>): List<Int> {
        // Convert scores to answer array representation
        // This is a simplified version - you'll need to adjust based on your actual data
        return scores.flatMap { (perspective, count) ->
            List(count) { getAnswerValueForPerspective(perspective) }
        }
    }

    private fun getAnswerValueForPerspective(perspective: String): Int {
        // Map perspective names to answer values (1-5)
        return when (perspective.lowercase()) {
            "liberal"-> 0
            "conservative" ->1
            "libertarian"->2
            "socialist"->3
            "anarchist"->4

            "legal positivist"->0
            "natural law theorist"->1
            "legal realist"->2
            "restorative justice"->3
            "marxist"->4

            "materialist"->0      // option1
            "idealist" ->1
            "mathematical" ->2  // option3
            "simulationist"->3  // option4
            "sceptic" ->4

            "transhumanist" -> 0       // option1
            "luddite" -> 1             // option2
            "scientist" -> 2           // option3
            "postmodernist" -> 3       // option4
            "environmentalist" -> 4    // option5

            "theism" -> 0        // option1
            "atheism" -> 1       // option2
            "agnosticism" -> 2   // option3
            "humanism" -> 3      // option4
            "pantheism" -> 4     // option5

            "capitalism" -> 0      // option1
            "socialism" -> 1       // option2
            "keynesian" -> 2       // option3
            "free-market" -> 3     // option4
            "minimalism" -> 4      // option5


            else -> 5 // Default to middle
        }
    }

    private fun saveToGlobalPerspectives(perspective: UserPerspective) {
        // Save to global collection for matching
        val globalPerspective = hashMapOf(
            "userId" to perspective.userId,
            "userName" to perspective.userName,
            "quizId" to perspective.quizId,
            "quizTitle" to perspective.quizTitle,
            "quizCategory" to perspective.quizCategory,
            "answerArray" to perspective.answerArray,
            "scores" to perspective.scores,
            "dominantPerspective" to perspective.dominantPerspective,
            "archetypeName" to perspective.archetypeName,
            "spectrumPosition" to perspective.spectrumPosition,
            "spectrumLabel" to perspective.spectrumLabel,
            "totalQuestions" to perspective.totalQuestions,
            "timestamp" to com.google.firebase.Timestamp.now(),
            "tags" to perspective.tags
        )

        firestore.collection("global_perspectives")
            .document("${perspective.userId}_${perspective.quizId}")
            .set(globalPerspective)
            .addOnSuccessListener {
                Log.d("Results", "Perspective saved to global collection")
            }
            .addOnFailureListener { e ->
                Log.e("Results", "Failed to save to global: ${e.message}")
            }
    }

    private fun setupMatchButton() {
        // Check if the button exists in the layout
        if (binding.btnFindSimilar != null) {
            binding.btnFindSimilar.setOnClickListener {
                findClosestMatch()
            }
        } else {
            // Use share results button as fallback
            binding.btnShareResults.text = "Find People Like You"
            binding.btnShareResults.setOnClickListener {
                findClosestMatch()
            }
        }
    }

    private fun findClosestMatch() {
        Log.d("Matching", "=== STARTING MATCH SEARCH ===")

        val currentUser = firebaseAuth.currentUser
        currentUser?.let { user ->
            val quizTitle = intent.getStringExtra("QUIZ_TITLE") ?: "Unknown Quiz"
            val quizId = quizTitle.hashCode().toString()

            Log.d("Matching", "Searching for quiz: $quizTitle (ID: $quizId)")
            Log.d("Matching", "Current user: ${user.uid}")

            // Show loading
            Toast.makeText(this, "Finding closest matching perspective...", Toast.LENGTH_SHORT).show()

            // Get all perspectives for this quiz
            firestore.collection("global_perspectives")
                .whereEqualTo("quizId", quizId)
                .get()
                .addOnSuccessListener { documents ->
                    Log.d("Matching", "Found ${documents.size()} perspectives")

                    // Check if there are any documents
                    if (documents.isEmpty) {
                        Log.d("Matching", "No perspectives found for this quiz")
                        Toast.makeText(this, "No one has taken this quiz yet. Be the first!", Toast.LENGTH_SHORT).show()
                        return@addOnSuccessListener
                    }

                    val allPerspectives = mutableMapOf<String, List<Int>>()
                    val userDetails = mutableMapOf<String, HashMap<String, Any>>()

                    documents.forEach { doc ->
                        val userId = doc.getString("userId") ?: return@forEach
                        Log.d("Matching", "Processing user: $userId")

                        val answerArray = doc.get("answerArray") as? List<Long>
                        val intArray = answerArray?.map { it.toInt() } ?: listOf()
                        allPerspectives[userId] = intArray

                        // Store user details
                        val details = hashMapOf<String, Any>()
                        details["userName"] = doc.getString("userName") ?: "Anonymous"
                        details["archetypeName"] = doc.getString("archetypeName") ?: ""
                        details["dominantPerspective"] = doc.getString("dominantPerspective") ?: ""
                        details["spectrumLabel"] = doc.getString("spectrumLabel") ?: ""
                        userDetails[userId] = details

                        Log.d("Matching", "User $userId details: $details")
                        Log.d("Matching", "User $userId answers: $intArray")
                    }

                    // Find closest match
                    val currentUserAnswers = allPerspectives[user.uid]
                    if (currentUserAnswers != null) {
                        Log.d("Matching", "Current user answers: $currentUserAnswers")
                        Log.d("Matching", "Total users to compare: ${allPerspectives.size}")

                        val bestMatch = findBestMatch(user.uid, currentUserAnswers, allPerspectives)

                        if (bestMatch != null) {
                            val (matchedUserId, similarity) = bestMatch
                            Log.d("Matching", "Best match found: $matchedUserId with $similarity% similarity")

                            val matchedUserDetails = userDetails[matchedUserId]
                            if (matchedUserDetails != null) {
                                showMatchDialog(matchedUserDetails, similarity, matchedUserId)
                            } else {
                                Log.e("Matching", "Matched user details are null for userId: $matchedUserId")
                                Toast.makeText(this, "Found match but user details missing", Toast.LENGTH_SHORT).show()
                            }
                        } else {
                            Log.d("Matching", "No matches found (similarity too low or no other users)")
                            showNoMatchFound()
                        }
                    } else {
                        Log.d("Matching", "Current user perspective not found in database")
                        Toast.makeText(this, "Your perspective not found in database", Toast.LENGTH_SHORT).show()
                    }
                }
                .addOnFailureListener { e ->
                    Log.e("Matching", "Error finding matches: ${e.message}")
                    Toast.makeText(this, "Error finding matches: ${e.message}", Toast.LENGTH_SHORT).show()
                }
        } ?: run {
            Log.e("Matching", "No user logged in")
            Toast.makeText(this, "Please log in first", Toast.LENGTH_SHORT).show()
        }
    }

    private fun findBestMatch(
        currentUserId: String,
        currentAnswers: List<Int>,
        allAnswers: Map<String, List<Int>>
    ): Pair<String, Int>? {
        var bestMatchUserId: String? = null
        var bestSimilarity = 0

        for ((userId, answers) in allAnswers) {
            if (userId != currentUserId) {
                val similarity = calculateSimilarity(currentAnswers, answers)
                if (similarity > bestSimilarity) {
                    bestSimilarity = similarity
                    bestMatchUserId = userId
                }
            }
        }

        return bestMatchUserId?.let { it to bestSimilarity }
    }

    private fun calculateSimilarity(answers1: List<Int>, answers2: List<Int>): Int {
        if (answers1.size != answers2.size || answers1.isEmpty()) return 0

        var sameAnswers = 0
        for (i in answers1.indices) {
            if (answers1[i] == answers2[i]) {
                sameAnswers++
            }
        }

        return (sameAnswers.toDouble() / answers1.size * 100).toInt()
    }

    private fun showMatchDialog(
        matchedUserDetails: HashMap<String, Any>?,  // Changed to HashMap
        similarity: Int,
        matchedUserId: String
    ) {
        val userName = matchedUserDetails?.get("userName") as? String ?: "Another User"
        val archetype = matchedUserDetails?.get("archetypeName") as? String ?: "Similar Thinker"
        val dominant = matchedUserDetails?.get("dominantPerspective") as? String ?: ""
        val spectrum = matchedUserDetails?.get("spectrumLabel") as? String ?: ""

        val dialog = AlertDialog.Builder(this)
            .setTitle("🎯 Found a Perspective Match!")
            .setMessage(
                "You and $userName have $similarity% similar perspectives!\n\n" +
                        "Both are: $archetype\n" +
                        "Dominant: $dominant\n" +
                        "Spectrum: $spectrum\n\n" +
                        "You think alike on this topic!"
            )
            .setPositiveButton("View Profile") { dialog, _ ->
                // Open matched user's profile
                val intent = Intent(this, UserProfileActivity::class.java)
                intent.putExtra("USER_ID", matchedUserId)
                startActivity(intent)
                dialog.dismiss()
            }
            .setNegativeButton("Close") { dialog, _ ->
                dialog.dismiss()
            }
            .setNeutralButton("Find More") { dialog, _ ->
                // Find more matches
                findTopMatches()
                dialog.dismiss()
            }
            .create()

        dialog.show()
    }

    private fun findTopMatches() {
        // Find top 5 matches
        val currentUser = firebaseAuth.currentUser
        currentUser?.let { user ->
            val quizTitle = intent.getStringExtra("QUIZ_TITLE") ?: "Unknown Quiz"
            val quizId = quizTitle.hashCode().toString()

            firestore.collection("global_perspectives")
                .whereEqualTo("quizId", quizId)
                .get()
                .addOnSuccessListener { documents ->
                    val allPerspectives = mutableMapOf<String, List<Int>>()

                    documents.forEach { doc ->
                        val userId = doc.getString("userId") ?: return@forEach
                        val answerArray = doc.get("answerArray") as? List<Long>
                        val intArray = answerArray?.map { it.toInt() } ?: listOf()
                        allPerspectives[userId] = intArray
                    }

                    val currentAnswers = allPerspectives[user.uid] ?: return@addOnSuccessListener

                    val matches = mutableListOf<Pair<String, Int>>()
                    for ((userId, answers) in allPerspectives) {
                        if (userId != user.uid) {
                            val similarity = calculateSimilarity(currentAnswers, answers)
                            matches.add(userId to similarity)
                        }
                    }

                    // Sort and take top 5
                    val topMatches = matches.sortedByDescending { it.second }.take(5)

                    if (topMatches.isNotEmpty()) {
                        showTopMatches(topMatches, quizTitle)
                    }
                }
        }
    }

    private fun showTopMatches(matches: List<Pair<String, Int>>, quizTitle: String) {
        // Start activity to show top matches
        val intent = Intent(this, TopMatchesActivity::class.java)

        // Convert List<Pair<String, Int>> to ArrayList<HashMap<String, Any>>
        val matchData = ArrayList<HashMap<String, Any>>()
        matches.forEach { (userId, similarity) ->
            val map = HashMap<String, Any>()
            map["userId"] = userId
            map["similarity"] = similarity
            matchData.add(map)
        }

        intent.putExtra("MATCHES", matchData)
        intent.putExtra("QUIZ_TITLE", quizTitle)
        intent.putExtra("QUIZ_CATEGORY", quizCategory)
        startActivity(intent)
    }



    private fun showNoMatchFound() {
        AlertDialog.Builder(this)
            .setTitle("No Close Matches Yet")
            .setMessage("Be the first to take this quiz! Share it with friends to find people who think like you.")
            .setPositiveButton("Share Quiz") { dialog, _ ->
                shareResults()
                dialog.dismiss()
            }
            .setNegativeButton("OK") { dialog, _ ->
                dialog.dismiss()
            }
            .create()
            .show()
    }

    // The rest of your existing methods (displayResults, updateProgressBar, etc.)
    private fun displayResults(scores: Map<String, Int>, dominant: String, range: String) {
        // Set main results
        binding.dominantPerspective.text = "Perspective: $dominant"
        binding.perspectiveRange.text = "Range: $range"

        // Update header title based on category
        updateHeaderTitle()

        // Calculate total questions
        val totalQuestions = scores.values.sum()
        Log.d("ResultsActivity", "📐 Total questions: $totalQuestions")

        // Update progress bars and percentages
        updateProgressBar(scores, totalQuestions)

        // Display detailed scores
        val scoresText = buildString {
            if (scores.isNotEmpty()) {
                scores.forEach { (perspective, score) ->
                    append("$perspective: $score/$totalQuestions\n")
                }
            } else {
                append("No scores available")
            }
        }
        binding.detailedScores.text = scoresText
    }

    private fun updateHeaderTitle() {
        val headerTitle = when (quizCategory) {
            "Politics" -> "Your Political Perspective"
            "Technology" -> "Your Technology Beliefs"
            "RELIGIOUS AND SPIRITUAL" -> "Your Religious Views"
            "Economic" -> "Your Economic Perspective"
            else -> "Your Quiz Results"
        }
        binding.headerTitle.text = headerTitle
    }

    private fun updateProgressBar(scores: Map<String, Int>, totalQuestions: Int) {
        Log.d("ResultsActivity", "🔄 Updating progress bars...")

        if (totalQuestions > 0) {
            // Get perspectives that actually have scores
            val perspectivesWithScores = scores.filter { it.value > 0 }.keys.toList()
            Log.d("ResultsActivity", "📋 Perspectives with scores: $perspectivesWithScores")

            // Update sections only for perspectives with actual scores
            updatePerspectiveSection(1, perspectivesWithScores.getOrNull(0), scores, totalQuestions)
            updatePerspectiveSection(2, perspectivesWithScores.getOrNull(1), scores, totalQuestions)
            updatePerspectiveSection(3, perspectivesWithScores.getOrNull(2), scores, totalQuestions)
            updatePerspectiveSection(4, perspectivesWithScores.getOrNull(3), scores, totalQuestions)
            updatePerspectiveSection(5, perspectivesWithScores.getOrNull(4), scores, totalQuestions)
        } else {
            Log.e("ResultsActivity", "❌ No total questions calculated")
            Toast.makeText(this, "Error: No questions answered", Toast.LENGTH_SHORT).show()
        }
    }

    private fun updatePerspectiveSection(sectionNumber: Int, perspective: String?, scores: Map<String, Int>, totalQuestions: Int) {
        val sectionView = getSectionView(sectionNumber)
        val labelView = getLabelView(sectionNumber)
        val barView = getBarView(sectionNumber)
        val percentView = getPercentView(sectionNumber)

        perspective?.let {
            // Update label with the perspective name
            labelView.text = it

            // Calculate score and percentage
            val score = scores.getOrDefault(it, 0)
            val percentage = if (totalQuestions > 0) (score * 100) / totalQuestions else 0

            // Update bar width with animation
            animateProgressBar(barView, percentage)

            // Update percentage text
            percentView.text = "$percentage%"

            // Show the entire section
            sectionView.visibility = View.VISIBLE

            Log.d("ResultsActivity", "✅ Section $sectionNumber: $it - $score/$totalQuestions ($percentage%)")
        } ?: run {
            // Hide section if no perspective
            sectionView.visibility = View.GONE
            Log.d("ResultsActivity", "🚫 Section $sectionNumber: No perspective - hiding")
        }
    }

    private fun animateProgressBar(barView: View, percentage: Int) {
        barView.post {
            val parent = barView.parent as View
            val maxWidth = parent.width - parent.paddingStart - parent.paddingEnd
            val targetWidth = (maxWidth * percentage) / 100

            // Animate the progress bar
            val anim = ValueAnimator.ofInt(0, targetWidth)
            anim.duration = 1000
            anim.interpolator = OvershootInterpolator(0.5f)

            anim.addUpdateListener { valueAnimator ->
                val animatedValue = valueAnimator.animatedValue as Int
                val layoutParams = barView.layoutParams as LinearLayout.LayoutParams
                layoutParams.width = animatedValue
                barView.layoutParams = layoutParams
            }

            anim.start()
        }
    }

    private fun getSectionView(sectionNumber: Int): View {
        return when (sectionNumber) {
            1 -> binding.perspective1Section
            2 -> binding.perspective2Section
            3 -> binding.perspective3Section
            4 -> binding.perspective4Section
            5 -> binding.perspective5Section
            else -> throw IllegalArgumentException("Invalid section number: $sectionNumber")
        }
    }

    private fun getLabelView(sectionNumber: Int): TextView {
        return when (sectionNumber) {
            1 -> binding.perspective1Label
            2 -> binding.perspective2Label
            3 -> binding.perspective3Label
            4 -> binding.perspective4Label
            5 -> binding.perspective5Label
            else -> throw IllegalArgumentException("Invalid section number: $sectionNumber")
        }
    }

    private fun getBarView(sectionNumber: Int): View {
        return when (sectionNumber) {
            1 -> binding.perspective1Bar
            2 -> binding.perspective2Bar
            3 -> binding.perspective3Bar
            4 -> binding.perspective4Bar
            5 -> binding.perspective5Bar
            else -> throw IllegalArgumentException("Invalid section number: $sectionNumber")
        }
    }

    private fun getPercentView(sectionNumber: Int): TextView {
        return when (sectionNumber) {
            1 -> binding.perspective1Percent
            2 -> binding.perspective2Percent
            3 -> binding.perspective3Percent
            4 -> binding.perspective4Percent
            5 -> binding.perspective5Percent
            else -> throw IllegalArgumentException("Invalid section number: $sectionNumber")
        }
    }

    private fun displayAnalytics() {
        // Show archetype card
        binding.archetypeCard.visibility = View.VISIBLE
        binding.txtArchetypeName.text = analyticsResult.archetypeName
        binding.txtArchetypeDescription.text = analyticsResult.archetypeDescription

        // Format strengths and weaknesses as bullet points
        val strengthsText = analyticsResult.strengths.joinToString("\n") { "• $it" }
        val weaknessesText = analyticsResult.weaknesses.joinToString("\n") { "• $it" }
        binding.txtStrengths.text = strengthsText
        binding.txtGrowthAreas.text = weaknessesText

        // Show spectrum card for Politics category
        if (quizCategory == "Politics") {
            binding.spectrumCard.visibility = View.VISIBLE

            // Position the spectrum indicator
            val spectrumPosition = analyticsResult.spectrumPosition
            binding.spectrumLabel.text = analyticsResult.spectrumLabel
            binding.txtSpectrumAnalysis.text = analyticsResult.spectrumAnalysis

            // Animate spectrum indicator
            binding.spectrumIndicator.post {
                val parent = binding.spectrumIndicator.parent as View
                val maxWidth = parent.width - parent.paddingStart - parent.paddingEnd - binding.spectrumIndicator.width

                // Convert spectrum position (-100 to +100) to pixel position
                val position = ((spectrumPosition + 100) / 200) * maxWidth

                // Animate the movement
                val anim = ValueAnimator.ofInt(0, position.toInt())
                anim.duration = 800
                anim.interpolator = OvershootInterpolator(0.5f)

                anim.addUpdateListener { valueAnimator ->
                    val animatedValue = valueAnimator.animatedValue as Int
                    val params = binding.spectrumIndicator.layoutParams as RelativeLayout.LayoutParams
                    params.marginStart = animatedValue
                    binding.spectrumIndicator.layoutParams = params
                }

                anim.start()
            }
        }

        if (quizCategory == "Religion") {
            binding.spectrumCard.visibility = View.VISIBLE

            // Position the spectrum indicator
            val spectrumPosition = analyticsResult.spectrumPosition
            binding.spectrumLabel.text = analyticsResult.spectrumLabel
            binding.txtSpectrumAnalysis.text = analyticsResult.spectrumAnalysis

            // Animate spectrum indicator
            binding.spectrumIndicator.post {
                val parent = binding.spectrumIndicator.parent as View
                val maxWidth = parent.width - parent.paddingStart - parent.paddingEnd - binding.spectrumIndicator.width

                // Convert spectrum position (-100 to +100) to pixel position
                val position = ((spectrumPosition + 100) / 200) * maxWidth

                // Animate the movement
                val anim = ValueAnimator.ofInt(0, position.toInt())
                anim.duration = 800
                anim.interpolator = OvershootInterpolator(0.5f)

                anim.addUpdateListener { valueAnimator ->
                    val animatedValue = valueAnimator.animatedValue as Int
                    val params = binding.spectrumIndicator.layoutParams as RelativeLayout.LayoutParams
                    params.marginStart = animatedValue
                    binding.spectrumIndicator.layoutParams = params
                }

                anim.start()
            }
            binding.spectrumLeftLabel.text = "Theist"
            binding.spectrumCenterLabel.text = "Agnostic"
            binding.spectrumRightLabel.text = "Atheist"
        }

        if (quizCategory == "Law") {
            binding.spectrumCard.visibility = View.VISIBLE

            // Position the spectrum indicator
            val spectrumPosition = analyticsResult.spectrumPosition
            binding.spectrumLabel.text = analyticsResult.spectrumLabel
            binding.txtSpectrumAnalysis.text = analyticsResult.spectrumAnalysis

            // Animate spectrum indicator
            binding.spectrumIndicator.post {
                val parent = binding.spectrumIndicator.parent as View
                val maxWidth = parent.width - parent.paddingStart - parent.paddingEnd - binding.spectrumIndicator.width

                // Convert spectrum position (-100 to +100) to pixel position
                val position = ((spectrumPosition + 100) / 200) * maxWidth

                // Animate the movement
                val anim = ValueAnimator.ofInt(0, position.toInt())
                anim.duration = 800
                anim.interpolator = OvershootInterpolator(0.5f)

                anim.addUpdateListener { valueAnimator ->
                    val animatedValue = valueAnimator.animatedValue as Int
                    val params = binding.spectrumIndicator.layoutParams as RelativeLayout.LayoutParams
                    params.marginStart = animatedValue
                    binding.spectrumIndicator.layoutParams = params
                }

                anim.start()
            }

            // Set appropriate labels for Law spectrum
            binding.spectrumLeftLabel.text = "Formalist"
            binding.spectrumCenterLabel.text = "Pragmatist"
            binding.spectrumRightLabel.text = "Moralist"
        }

        if (quizCategory == "Economic") {
            binding.spectrumCard.visibility = View.VISIBLE

            // Position the spectrum indicator
            val spectrumPosition = analyticsResult.spectrumPosition
            binding.spectrumLabel.text = analyticsResult.spectrumLabel
            binding.txtSpectrumAnalysis.text = analyticsResult.spectrumAnalysis

            // Animate spectrum indicator
            binding.spectrumIndicator.post {
                val parent = binding.spectrumIndicator.parent as View
                val maxWidth = parent.width - parent.paddingStart - parent.paddingEnd - binding.spectrumIndicator.width

                // Convert spectrum position (-100 to +100) to pixel position
                val position = ((spectrumPosition + 100) / 200) * maxWidth

                // Animate the movement
                val anim = ValueAnimator.ofInt(0, position.toInt())
                anim.duration = 800
                anim.interpolator = OvershootInterpolator(0.5f)

                anim.addUpdateListener { valueAnimator ->
                    val animatedValue = valueAnimator.animatedValue as Int
                    val params = binding.spectrumIndicator.layoutParams as RelativeLayout.LayoutParams
                    params.marginStart = animatedValue
                    binding.spectrumIndicator.layoutParams = params
                }

                anim.start()
            }
        }

        if (quizCategory == "Physics") {
            binding.spectrumCard.visibility = View.VISIBLE

            // Position the spectrum indicator
            val spectrumPosition = analyticsResult.spectrumPosition
            binding.spectrumLabel.text = analyticsResult.spectrumLabel
            binding.txtSpectrumAnalysis.text = analyticsResult.spectrumAnalysis

            // Animate spectrum indicator
            binding.spectrumIndicator.post {
                val parent = binding.spectrumIndicator.parent as View
                val maxWidth = parent.width - parent.paddingStart - parent.paddingEnd - binding.spectrumIndicator.width

                // Convert spectrum position (-100 to +100) to pixel position
                val position = ((spectrumPosition + 100) / 200) * maxWidth

                // Animate the movement
                val anim = ValueAnimator.ofInt(0, position.toInt())
                anim.duration = 800
                anim.interpolator = OvershootInterpolator(0.5f)

                anim.addUpdateListener { valueAnimator ->
                    val animatedValue = valueAnimator.animatedValue as Int
                    val params = binding.spectrumIndicator.layoutParams as RelativeLayout.LayoutParams
                    params.marginStart = animatedValue
                    binding.spectrumIndicator.layoutParams = params
                }

                anim.start()
            }

            // Set spectrum labels for Physics/Reality
            binding.spectrumLeftLabel.text = "Physical Reality\n(Materialist)"
            binding.spectrumCenterLabel.text = "Balanced\n(Pragmatist)"
            binding.spectrumRightLabel.text = "Mind/Consciousness\n(Idealist)"
        }

        // Technology Spectrum
        if (quizCategory == "Technology") {
            binding.spectrumCard.visibility = View.VISIBLE

            // Position the spectrum indicator
            val spectrumPosition = analyticsResult.spectrumPosition

            // Set labels based on quiz category
            when (quizCategory) {
                "Technology" -> {
                    // Update all three labels
                    binding.spectrumLeftLabel.text = "Tech-Skeptic"
                    binding.spectrumCenterLabel.text = "Tech-Moderate"
                    binding.spectrumRightLabel.text = "Tech-Optimist"

                    // Update the main label above indicator
                    binding.spectrumLabel.text = analyticsResult.spectrumLabel
                }

                "Politics" -> {
                    binding.spectrumLeftLabel.text = "Left"
                    binding.spectrumCenterLabel.text = "Center"
                    binding.spectrumRightLabel.text = "Right"
                    binding.spectrumLabel.text = analyticsResult.spectrumLabel
                }

                "Economic" -> {
                    binding.spectrumLeftLabel.text = "Left Economic"
                    binding.spectrumCenterLabel.text = "Center Economic"
                    binding.spectrumRightLabel.text = "Mixed Economic"
                    binding.spectrumLabel.text = analyticsResult.spectrumLabel
                }

                "Religion" -> {
                    binding.spectrumLeftLabel.text = "Theism"
                    binding.spectrumCenterLabel.text = "Agnosticism"
                    binding.spectrumRightLabel.text = "Atheism"
                    binding.spectrumLabel.text = analyticsResult.spectrumLabel
                }

            }

            binding.txtSpectrumAnalysis.text = analyticsResult.spectrumAnalysis

            // Animate spectrum indicator
            binding.spectrumIndicator.post {
                val parent = binding.spectrumIndicator.parent as View
                val maxWidth = parent.width - parent.paddingStart - parent.paddingEnd - binding.spectrumIndicator.width

                // Convert spectrum position (-100 to +100) to pixel position
                val position = ((spectrumPosition + 100) / 200) * maxWidth

                // Animate the movement
                val anim = ValueAnimator.ofInt(0, position.toInt())
                anim.duration = 800
                anim.interpolator = OvershootInterpolator(0.5f)

                anim.addUpdateListener { valueAnimator ->
                    val animatedValue = valueAnimator.animatedValue as Int
                    val params = binding.spectrumIndicator.layoutParams as RelativeLayout.LayoutParams
                    params.marginStart = animatedValue
                    binding.spectrumIndicator.layoutParams = params

                    // Also update the label position
                    val labelParams = binding.spectrumLabel.layoutParams as RelativeLayout.LayoutParams
                    labelParams.marginStart = animatedValue - (binding.spectrumLabel.width / 2) + (binding.spectrumIndicator.width / 2)
                    binding.spectrumLabel.layoutParams = labelParams
                }

                anim.start()
            }
        }

        // Show recommendations
        binding.recommendationsCard.visibility = View.VISIBLE
        val recommendationsText = analyticsResult.recommendations.joinToString("\n\n") { "• $it" }
        binding.txtRecommendations.text = recommendationsText

        // Setup explore button
        binding.btnExploreMore.setOnClickListener {
            // Navigate back to main activity to explore more quizzes
            val intent = Intent(this, MainActivity::class.java)
            startActivity(intent)
            finish()
        }
    }

    private fun setupButtonListeners() {
        binding.btnRetakeQuiz.setOnClickListener {
            Log.d("ResultsActivity", "🔄 Retake quiz clicked")
            val intent = Intent(this, MainActivity::class.java)
            startActivity(intent)
            finish()
        }

        binding.btnShareResults.setOnClickListener {
            Log.d("ResultsActivity", "📤 Share results clicked")
            shareResults()
        }
    }

    private fun shareResults() {
        val scores = intent.getSerializableExtra("SCORES") as? HashMap<String, Int> ?: hashMapOf()
        val dominant = intent.getStringExtra("DOMINANT") ?: "Unknown"
        val range = intent.getStringExtra("RANGE") ?: "Unknown"

        val shareText = buildString {
            // Dynamic share text based on category
            val categoryText = when (quizCategory) {
                "Politics" -> "Political Perspective"
                "Technology" -> "Technology Beliefs"
                "Religion" -> "Religious Views"
                "Economic" -> "Economic Perspective"
                else -> "Quiz"
            }

            append("My $categoryText Results\n\n")
            append("Personality Archetype: ${analyticsResult.archetypeName}\n")
            append("${analyticsResult.archetypeDescription}\n\n")

            append("Strengths:\n")
            analyticsResult.strengths.forEach { append("• $it\n") }

            append("\nDominant Perspective: $dominant\n")
            append("Range: $range\n\n")

            if (quizCategory == "Politics") {
                append("Political Spectrum: ${analyticsResult.spectrumLabel}\n")
                append("${analyticsResult.spectrumAnalysis}\n\n")
            }

            append("Detailed Scores:\n")

            if (scores.isNotEmpty()) {
                scores.forEach { (perspective, score) ->
                    append("• $perspective: $score\n")
                }
            } else {
                append("No scores available")
            }

            append("\nTake the quiz and discover your perspective!")
        }

        val shareIntent = Intent().apply {
            action = Intent.ACTION_SEND
            putExtra(Intent.EXTRA_TEXT, shareText)
            type = "text/plain"
        }
        startActivity(Intent.createChooser(shareIntent, "Share your results"))
    }
}