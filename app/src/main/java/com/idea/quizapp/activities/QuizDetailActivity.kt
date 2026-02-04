package com.idea.quizapp.activities

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.firestore.FirebaseFirestore
import com.idea.quizapp.R
import com.idea.quizapp.databinding.ActivityQuizDetailBinding
import com.idea.quizapp.models.Perspective

class QuizDetailActivity : AppCompatActivity() {

    private lateinit var binding: ActivityQuizDetailBinding
    private lateinit var firestore: FirebaseFirestore

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityQuizDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)

        firestore = FirebaseFirestore.getInstance()

        val quizId = intent.getStringExtra("QUIZ_ID") ?: ""
        val quizTitle = intent.getStringExtra("QUIZ_TITLE") ?: "Quiz Details"

        setupToolbar(quizTitle)
        loadQuizDetails(quizId, quizTitle)
        setupClickListeners()
    }

    private fun setupToolbar(title: String) {
        setSupportActionBar(binding.toolbar)
        supportActionBar?.apply {
            setDisplayHomeAsUpEnabled(true)
            setDisplayShowHomeEnabled(true)
            setTitle(title)
        }

        binding.toolbar.setNavigationOnClickListener {
            finish()
        }
    }

    private fun loadQuizDetails(quizId: String, quizTitle: String) {
        if (quizId.isEmpty()) {
            // If no quiz ID, try to get quiz by title
            firestore.collection("quizzes")
                .whereEqualTo("title", quizTitle)
                .limit(1)
                .get()
                .addOnSuccessListener { documents ->
                    if (!documents.isEmpty) {
                        val document = documents.documents[0]
                        displayQuizDetails(document)
                    } else {
                        showDefaultDetails(quizTitle)
                    }
                }
                .addOnFailureListener {
                    showDefaultDetails(quizTitle)
                }
        } else {
            // Get quiz by ID
            firestore.collection("quizzes").document(quizId)
                .get()
                .addOnSuccessListener { document ->
                    if (document.exists()) {
                        displayQuizDetails(document)
                    } else {
                        showDefaultDetails(quizTitle)
                    }
                }
                .addOnFailureListener {
                    showDefaultDetails(quizTitle)
                }
        }
    }

    private fun displayQuizDetails(document: com.google.firebase.firestore.DocumentSnapshot) {
        val title = document.getString("title") ?: "Quiz"
        val description = document.getString("description") ?: "No description available"
        val category = document.getString("category") ?: "General"
        val questionCount = document.getLong("questionCount")?.toInt() ?: 10
        val timeLimit = document.getLong("timeLimit")?.toInt() ?: 30
        val difficulty = document.getString("difficulty") ?: "Medium"

        binding.txtQuizTitle.text = title
        binding.txtQuizDescription.text = description
        binding.txtCategory.text = "Category: $category"
        binding.txtQuestionCount.text = "Questions: $questionCount"
        binding.txtTimeLimit.text = "Time: ${timeLimit}min"
        binding.txtDifficulty.text = "Difficulty: $difficulty"
        binding.btnStartQuiz.text = "Start $title Quiz"
    }

    private fun showDefaultDetails(quizTitle: String) {
        binding.txtQuizTitle.text = quizTitle
        binding.txtQuizDescription.text = "Take this quiz to discover your perspective on $quizTitle topics."
        binding.txtCategory.text = "Category: General"
        binding.txtQuestionCount.text = "Questions: 10"
        binding.txtTimeLimit.text = "Time: 30min"
        binding.txtDifficulty.text = "Difficulty: Medium"
        binding.btnStartQuiz.text = "Start $quizTitle Quiz"
    }

    private fun setupClickListeners() {
        binding.btnStartQuiz.setOnClickListener {
            startQuiz()
        }

        binding.btnViewLeaderboard.setOnClickListener {
            viewLeaderboard()
        }
    }

    private fun startQuiz() {
        val quizTitle = binding.txtQuizTitle.text.toString()
        val intent = Intent(this, QuestionActivity::class.java).apply {
            putExtra("QUIZ_TITLE", quizTitle)
        }
        startActivity(intent)
    }

    private fun viewLeaderboard() {
        val quizTitle = binding.txtQuizTitle.text.toString()
        Toast.makeText(this, "Leaderboard for $quizTitle coming soon!", Toast.LENGTH_SHORT).show()
        // You can create a LeaderboardActivity later
        // val intent = Intent(this, LeaderboardActivity::class.java)
        // intent.putExtra("QUIZ_TITLE", quizTitle)
        // startActivity(intent)
    }
}