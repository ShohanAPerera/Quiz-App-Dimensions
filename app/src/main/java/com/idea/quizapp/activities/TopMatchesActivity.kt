package com.idea.quizapp.activities

import android.annotation.SuppressLint
import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.OnBackPressedCallback
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.firebase.firestore.FirebaseFirestore
import com.idea.quizapp.activities.adapters.TopMatchesAdapter
import com.idea.quizapp.databinding.ActivityTopMatchesBinding
import com.idea.quizapp.utils.Logger

class TopMatchesActivity : AppCompatActivity() {

    private lateinit var binding: ActivityTopMatchesBinding
    private lateinit var firestore: FirebaseFirestore
    private lateinit var adapter: TopMatchesAdapter

    private var matches: List<Map<String, Any>> = listOf()
    private var quizTitle: String = ""
    private var quizCategory: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityTopMatchesBinding.inflate(layoutInflater)
        setContentView(binding.root)

        firestore = FirebaseFirestore.getInstance()

        // Set up toolbar
        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.setDisplayShowHomeEnabled(true)
        supportActionBar?.title = "Perspective Matches"

        // Get data from intent
        matches = (intent.getSerializableExtra("MATCHES") as? ArrayList<*>)?.filterIsInstance<Map<String, Any>>() ?: listOf()
        quizTitle = intent.getStringExtra("QUIZ_TITLE") ?: ""
        quizCategory = intent.getStringExtra("QUIZ_CATEGORY") ?: ""

        Logger.d(tag = "TopMatches", message = "Received ${matches.size} matches for quiz: $quizTitle")

        // Set up modern back navigation
        setupBackNavigation()

        setupUI()
        loadUserDetails()
    }

    private fun setupBackNavigation() {
        val onBackPressedCallback = object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                finish()
            }
        }

        onBackPressedDispatcher.addCallback(this, onBackPressedCallback)

        binding.toolbar.setNavigationOnClickListener {
            onBackPressedCallback.handleOnBackPressed()
        }
    }

    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }

    @SuppressLint("GestureBackNavigation")
    @Deprecated("Deprecated in Java", ReplaceWith("onBackPressedDispatcher.onBackPressed()"))
    override fun onBackPressed() {
        super.onBackPressed()
    }

    private fun setupUI() {
        binding.txtTitle.text = "People Who Think Like You"
        binding.txtSubtitle.text = "Top matches for: $quizTitle"

        if (matches.isEmpty()) {
            binding.txtNoMatches.visibility = android.view.View.VISIBLE
            binding.recyclerView.visibility = android.view.View.GONE
            binding.txtNoMatches.text = "No matches found yet.\nBe the first to take this quiz!"
        } else {
            binding.txtNoMatches.visibility = android.view.View.GONE
            binding.recyclerView.visibility = android.view.View.VISIBLE
        }
    }

    private fun loadUserDetails() {
        val userIds = matches.mapNotNull { it["userId"] as? String }

        Logger.d(tag = "TopMatches", message = "Loading details for user IDs: $userIds")

        if (userIds.isEmpty()) {
            binding.txtNoMatches.visibility = android.view.View.VISIBLE
            binding.recyclerView.visibility = android.view.View.GONE
            return
        }

        // Limit to first 10 matches for performance
        val limitedUserIds = userIds.take(10)

        firestore.collection("users")
            .whereIn("uid", limitedUserIds)
            .get()
            .addOnSuccessListener { documents ->
                Logger.d(tag = "TopMatches", message = "Found ${documents.size()} user documents")

                val userMap = documents.associate { document ->
                    val userId = document.id
                    userId to document.data
                }

                val matchDetails = mutableListOf<MutableMap<String, Any>>()

                for (match in matches) {
                    val userId = match["userId"] as? String ?: continue
                    val similarity = match["similarity"] as? Int ?: 0
                    val userData = userMap[userId] ?: continue

                    // Create a mutable map with explicit type
                    val detailMap = mutableMapOf<String, Any>()

                    // Convert all values to appropriate types
                    detailMap["userId"] = userId
                    detailMap["name"] = userData["name"]?.toString() ?: "Anonymous"
                    detailMap["similarity"] = similarity
                    detailMap["profileImageUrl"] = userData["profileImageUrl"]?.toString() ?: ""
                    detailMap["level"] = userData["level"]?.toString() ?: "Beginner"
                    detailMap["quizTitle"] = quizTitle

                    matchDetails.add(detailMap)
                    Logger.d(tag = "TopMatches", message = "Added match for user: $userId")
                }

                if (matchDetails.isEmpty()) {
                    binding.txtNoMatches.visibility = android.view.View.VISIBLE
                    binding.recyclerView.visibility = android.view.View.GONE
                    binding.txtNoMatches.text = "User details not found"
                } else {
                    // Also get their perspective details
                    loadPerspectiveDetails(matchDetails)
                }
            }
            .addOnFailureListener { e ->
                Logger.e(tag = "TopMatches", message = "Failed to load user details", exception = e)
                Toast.makeText(this, "Failed to load user details: ${e.message}", Toast.LENGTH_SHORT).show()
                binding.txtNoMatches.visibility = android.view.View.VISIBLE
                binding.recyclerView.visibility = android.view.View.GONE
                binding.txtNoMatches.text = "Error loading matches"
            }
    }

    private fun loadPerspectiveDetails(matchDetails: MutableList<MutableMap<String, Any>>) {
        val userIds = matchDetails.map { it["userId"] as String }

        if (userIds.isEmpty()) {
            setupRecyclerView(matchDetails)
            return
        }

        firestore.collection("global_perspectives")
            .whereEqualTo("quizId", quizTitle.hashCode().toString())
            .whereIn("userId", userIds)
            .get()
            .addOnSuccessListener { documents ->
                val perspectiveMap = documents.associate { document ->
                    val userId = document.getString("userId") ?: ""
                    userId to document.data
                }

                // Add perspective details
                for (match in matchDetails) {
                    val userId = match["userId"] as String
                    val perspective = perspectiveMap[userId]

                    match["archetype"] = perspective?.get("archetypeName")?.toString() ?: "Thinker"
                    match["dominant"] = perspective?.get("dominantPerspective")?.toString() ?: "Balanced"
                    match["spectrum"] = perspective?.get("spectrumLabel")?.toString() ?: "Centrist"
                }

                setupRecyclerView(matchDetails)
            }
            .addOnFailureListener { e ->
                Logger.e(tag = "TopMatches", message = "Failed to load perspective details", exception = e)
                Toast.makeText(this, "Failed to load perspective details", Toast.LENGTH_SHORT).show()
                // Still show matches without perspective details
                setupRecyclerView(matchDetails)
            }
    }

    private fun setupRecyclerView(matchDetails: List<Map<String, Any>>) {
        Logger.d(tag = "TopMatches", message = "Setting up recycler view with ${matchDetails.size} matches")

        // Ensure all values are of type Any (not Comparable/Serializable)
        val safeMatchDetails = matchDetails.map { originalMap ->
            val newMap = mutableMapOf<String, Any>()
            for ((key, value) in originalMap) {
                // Convert all values to appropriate types
                newMap[key] = when (value) {
                    is String -> value
                    is Int -> value
                    is Boolean -> value
                    is Long -> value
                    is Double -> value
                    is Float -> value
                    is List<*> -> value
                    is Map<*, *> -> value
                    else -> value.toString()
                }
            }
            newMap
        }

        adapter = TopMatchesAdapter(this, safeMatchDetails) { match ->
            // Show match detail
            val userId = match["userId"] as? String ?: ""
            val userName = match["name"] as? String ?: "User"
            val similarity = match["similarity"] as? Int ?: 0

            Logger.d(tag = "TopMatches", message = "Clicked on match:")
            Logger.d(tag = "TopMatches", message = "  User ID: $userId")
            Logger.d(tag = "TopMatches", message = "  User Name: $userName")
            Logger.d(tag = "TopMatches", message = "  Similarity: $similarity%")

            // Create intent for UserProfileActivity - USE CORRECT CONSTANTS
            val intent = Intent(this, UserProfileActivity::class.java).apply {
                // Use UserProfileActivity's companion object constants
                putExtra(UserProfileActivity.EXTRA_USER_ID, userId)
                putExtra(UserProfileActivity.EXTRA_USER_NAME, userName)
                putExtra(UserProfileActivity.EXTRA_SIMILARITY, similarity)
                putExtra(UserProfileActivity.EXTRA_QUIZ_TITLE, quizTitle)
            }

            try {
                startActivity(intent)
                Logger.d(tag = "TopMatches", message = "Navigation to UserProfileActivity started")
            } catch (e: Exception) {
                Logger.e(tag = "TopMatches", message = "Failed to start UserProfileActivity", exception = e)
                Toast.makeText(this, "Error opening profile: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }

        binding.recyclerView.layoutManager = LinearLayoutManager(this)
        binding.recyclerView.adapter = adapter

        // Update UI to show results
        binding.txtMatchCount.text = "Found ${matchDetails.size} matches"
        Logger.d(tag = "TopMatches", message = "✅ RecyclerView setup complete")
    }
}