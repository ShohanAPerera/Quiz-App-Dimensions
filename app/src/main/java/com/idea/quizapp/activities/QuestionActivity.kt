package com.idea.quizapp.activities

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.LinearLayout
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.cheezycode.quizzed.models.Question
import com.cheezycode.quizzed.models.Quiz
import com.google.firebase.firestore.FirebaseFirestore
import com.idea.quizapp.activities.adapters.OptionAdapter
import com.idea.quizapp.databinding.ActivityQuestionBinding
import com.idea.quizapp.utils.PerspectiveMapper

class QuestionActivity : AppCompatActivity() {

    private var quizzes: MutableList<Quiz> = mutableListOf()
    private var questions: Map<String, Question> = mapOf()
    private var currentQuestionIndex = 0
    private lateinit var binding: ActivityQuestionBinding

    // Track user answers: questionId -> selectedPerspective
    private val userAnswers = mutableMapOf<String, String>()

    // Add category tracking
    private var quizCategory: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityQuestionBinding.inflate(layoutInflater)
        setContentView(binding.root)

        Log.d("QuestionActivity", "=== ACTIVITY STARTED ===")

        setUpFireStore()
        setUpEventListeners()
    }

    private fun setUpEventListeners() {
        binding.btnPrevious.setOnClickListener {
            if (currentQuestionIndex > 0) {
                currentQuestionIndex--
                currentQuestionIndex--
                setupQuestion()
            }
        }

        binding.btnNext.setOnClickListener {
            if (currentQuestionIndex < questions.size - 1) {
                currentQuestionIndex++
                setupQuestion()
            }
        }

        binding.btnSubmit.setOnClickListener {
            calculateResults()
        }
    }

    private fun setUpFireStore() {
        val firestore = FirebaseFirestore.getInstance()
        val quizTitle = intent.getStringExtra("QUIZ_TITLE")

        if (quizTitle != null) {
            firestore.collection("quizzes")
                .whereEqualTo("title", quizTitle)
                .get()
                .addOnSuccessListener { querySnapshot ->
                    if (!querySnapshot.isEmpty) {
                        val document = querySnapshot.documents[0]
                        val quiz = document.toObject(Quiz::class.java)
                        if (quiz != null) {
                            quizzes = mutableListOf(quiz)
                            questions = quiz.questions

                            // FALLBACK: If category is empty, determine it from title
                            quizCategory = if (quiz.category.isNullOrEmpty()) {
                                determineCategoryFromTitle(quiz.title)
                            } else {
                                quiz.category
                            }

                            Log.d("QuestionActivity", "Using category: $quizCategory")
                            setupQuestion()
                        }
                    }
                }
        }
    }

    private fun determineCategoryFromTitle(title: String): String {
        return when {
            title.contains("GOVERNMENT", ignoreCase = true) ||
                    title.contains("POLITIC", ignoreCase = true) -> "Politics"
            title.contains("TECHNOLOGY", ignoreCase = true) ||
                    title.contains("SCIENCE", ignoreCase = true) -> "Technology"
            title.contains("RELIGIOUS AND SPIRITUAL", ignoreCase = true) ||
                    title.contains("GOD", ignoreCase = true) -> "Religion"
            title.contains("ECONOMIC", ignoreCase = true) ||
                    title.contains("ECONOMICS", ignoreCase = true) -> "Economic"
            title.contains("PHYSICS", ignoreCase = true) ||
                    title.contains("PHYSICS", ignoreCase = true) -> "Physics"
            title.contains("LAW", ignoreCase = true) ||
                    title.contains("LAW", ignoreCase = true) -> "Law"
            else -> "Politics" // Default fallback
        }
    }




    private fun setupQuestion() {
        Log.d("QuestionActivity", "Setting up question")
        Log.d("QuestionActivity", "Current index: $currentQuestionIndex, Total questions: ${questions.size}")
        Log.d("QuestionActivity", "Current category: $quizCategory")

        if (currentQuestionIndex < questions.size) {
            val questionKey = "question${currentQuestionIndex + 1}"
            Log.d("QuestionActivity", "Looking for question key: $questionKey")

            val question = questions[questionKey]
            Log.d("QuestionActivity", "Question found: ${question != null}")

            question?.let {
                binding.description.text = it.description

                val optionAdapter = OptionAdapter(this, it) { selectedOptionIndex ->
                    // Map by INDEX instead of text
                    val perspective = PerspectiveMapper.getPerspectiveForOption(quizCategory, selectedOptionIndex)
                    userAnswers[questionKey] = perspective

                    Log.d("QuestionActivity", "User selected option $selectedOptionIndex → $perspective")
                    Log.d("QuestionActivity", "Current answers: $userAnswers")

                    enableNavigation()
                }
                updateProgressBar();

                binding.optionList.layoutManager = LinearLayoutManager(this)
                binding.optionList.adapter = optionAdapter
                binding.optionList.setHasFixedSize(true)

                updateNavigationButtons()

            } ?: run {
                Log.e("QuestionActivity", "Question $questionKey is null - not found in map")
                Toast.makeText(this, "Error: Question not found", Toast.LENGTH_SHORT).show()
            }
        } else {
            Log.d("QuestionActivity", "All questions completed!")
            calculateResults()
        }
    }

    private fun enableNavigation() {
        binding.btnNext.isEnabled = true
        if (currentQuestionIndex == questions.size - 1) {
            binding.btnSubmit.isEnabled = true
        }
    }

    private fun updateNavigationButtons() {
        binding.btnPrevious.visibility = if (currentQuestionIndex > 0) View.VISIBLE else View.GONE
        binding.btnNext.visibility = if (currentQuestionIndex < questions.size - 1) View.VISIBLE else View.GONE
        binding.btnSubmit.visibility = if (currentQuestionIndex == questions.size - 1) View.VISIBLE else View.GONE

        // Disable next button until user selects an option
        val currentQuestionKey = "question${currentQuestionIndex + 1}"
        val hasAnsweredCurrent = userAnswers.containsKey(currentQuestionKey)
        binding.btnNext.isEnabled = hasAnsweredCurrent
        binding.btnSubmit.isEnabled = hasAnsweredCurrent && currentQuestionIndex == questions.size - 1

        Log.d("QuestionActivity", "🔘 Navigation - Previous: ${binding.btnPrevious.visibility}, Next: ${binding.btnNext.visibility} (enabled: ${binding.btnNext.isEnabled}), Submit: ${binding.btnSubmit.visibility} (enabled: ${binding.btnSubmit.isEnabled})")
    }

    private fun calculateResults() {
        Log.d("QuestionActivity", "Calculating results from actual answers...")
        Log.d("QuestionActivity", "User answers: $userAnswers")
        Log.d("QuestionActivity", "Calculating for category: $quizCategory")

        // Calculate REAL scores based on actual user answers
        val scores = calculateRealUserScores()
        val dominant = findDominantPerspective(scores)
        val range = calculatePerspectiveRange(scores, questions.size)

        Log.d("QuestionActivity", "🎯 Final scores: $scores")
        Log.d("QuestionActivity", "🏆 Dominant: $dominant, Range: $range")

        // Navigate to ResultsActivity
        val intent = Intent(this, ResultsActivity::class.java)
        intent.putExtra("SCORES", HashMap(scores))
        intent.putExtra("DOMINANT", dominant)
        intent.putExtra("RANGE", range)
        intent.putExtra("QUIZ_CATEGORY", quizCategory) // Pass category to ResultsActivity
        startActivity(intent)
        finish()
    }

    private fun calculateRealUserScores(): Map<String, Int> {
        val scores = mutableMapOf<String, Int>()

        // Initialize with perspectives specific to this category
        val availablePerspectives = PerspectiveMapper.getAvailablePerspectives(quizCategory)
        availablePerspectives.forEach { scores[it] = 0 }

        Log.d("QuestionActivity", "📋 Available perspectives for $quizCategory: $availablePerspectives")

        // Count actual user selections
        userAnswers.values.forEach { perspective ->
            scores[perspective] = scores.getOrDefault(perspective, 0) + 1
        }

        return scores
    }

    private fun findDominantPerspective(scores: Map<String, Int>): String {
        return scores.maxByOrNull { it.value }?.key ?: "Unknown"
    }
    private fun updateProgressBar() {
        val progressBar = binding.progressBar
        val progressText = binding.progressText

        val progress = (currentQuestionIndex + 1).toFloat() / questions.size
        val layoutParams = progressBar.layoutParams as LinearLayout.LayoutParams
        layoutParams.weight = progress * 10f // Scale for visual appearance
        progressBar.layoutParams = layoutParams

        progressText.text = "${currentQuestionIndex + 1}/${questions.size}"
    }

    private fun calculatePerspectiveRange(scores: Map<String, Int>, totalQuestions: Int): String {
        val maxScore = scores.values.maxOrNull() ?: 0
        val percentage = if (totalQuestions > 0) (maxScore * 100) / totalQuestions else 0
        val dominant = findDominantPerspective(scores)

        return when {
            percentage >= 80 -> "Strong $dominant"
            percentage >= 60 -> "Moderate $dominant"
            percentage >= 40 -> "Lean $dominant"
            scores.values.sum() == 0 -> "No answers"
            else -> "Mixed Perspectives"
        }
    }
}