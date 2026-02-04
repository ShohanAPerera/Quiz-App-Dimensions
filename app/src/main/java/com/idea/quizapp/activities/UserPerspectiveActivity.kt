package com.idea.quizapp.activities

import android.content.Intent
import android.os.Bundle
import com.google.firebase.firestore.DocumentSnapshot
import android.view.View
import android.widget.Toast
import androidx.activity.OnBackPressedCallback
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.idea.quizapp.activities.adapters.PerspectiveAdapter
import com.idea.quizapp.databinding.ActivityUserPerspectivesBinding
import com.idea.quizapp.models.Perspective
import com.idea.quizapp.models.MatchDetail
import com.idea.quizapp.utils.PerspectiveMatchAlgorithm
import com.idea.quizapp.utils.Logger

class UserPerspectiveActivity : AppCompatActivity() {

    private lateinit var binding: ActivityUserPerspectivesBinding
    private lateinit var firebaseAuth: FirebaseAuth
    private lateinit var firestore: FirebaseFirestore
    private lateinit var adapter: PerspectiveAdapter

    private var currentUserId: String? = null
    private var viewingUserId: String? = null

    companion object {
        const val EXTRA_USER_ID = "USER_ID"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityUserPerspectivesBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupFirebase()
        setupToolbar()
        setupRecyclerView()
        setupSwipeRefresh()
        setupBackNavigation()
        loadUserPerspectives()
    }

    private fun setupFirebase() {
        firebaseAuth = FirebaseAuth.getInstance()
        firestore = FirebaseFirestore.getInstance()
        currentUserId = firebaseAuth.currentUser?.uid
        viewingUserId = intent.getStringExtra(EXTRA_USER_ID) ?: currentUserId
    }

    private fun setupToolbar() {
        setSupportActionBar(binding.toolbar)
        supportActionBar?.apply {
            setDisplayHomeAsUpEnabled(true)
            setDisplayShowHomeEnabled(true)
            title = if (viewingUserId == currentUserId) {
                "My Perspectives"
            } else {
                "User Perspectives"
            }
        }

        binding.toolbar.setNavigationOnClickListener {
            onBackPressedDispatcher.onBackPressed()
        }
    }

    private fun setupBackNavigation() {
        val onBackPressedCallback = object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                finish()
            }
        }
        onBackPressedDispatcher.addCallback(this, onBackPressedCallback)
    }

    private fun setupSwipeRefresh() {
        binding.swipeRefreshLayout.setOnRefreshListener {
            loadUserPerspectives()
        }
    }

    private fun setupRecyclerView() {
        adapter = PerspectiveAdapter(
            context = this,
            perspectives = emptyList(),
            onPerspectiveClick = { perspectiveMap ->
                val perspective = perspectiveMap.toPerspective(viewingUserId)
                handlePerspectiveClick(perspective)
            }
        )

        binding.recyclerView.apply {
            layoutManager = LinearLayoutManager(this@UserPerspectiveActivity)
            adapter = this@UserPerspectiveActivity.adapter
            setHasFixedSize(true)
            itemAnimator = null
        }
    }

    private fun loadUserPerspectives() {
        val userId = viewingUserId ?: run {
            showEmptyState("User not found")
            return
        }

        binding.swipeRefreshLayout.isRefreshing = true
        hideAllStates()

        firestore.collection("users")
            .document(userId)
            .collection("perspectives")
            .orderBy("timestamp", Query.Direction.DESCENDING)
            .get()
            .addOnSuccessListener { documents ->
                val perspectiveMaps = documents.mapNotNull { doc ->
                    try {
                        val data = HashMap<String, Any>()
                        data["quizId"] = doc.getString("quizId") ?: ""
                        data["quizTitle"] = doc.getString("quizTitle") ?: ""
                        data["category"] = doc.getString("category") ?: ""
                        data["totalQuestions"] = doc.getLong("totalQuestions")?.toInt() ?: 0
                        data["timestamp"] = doc.getTimestamp("timestamp") ?: Timestamp.now()
                        data["userId"] = userId
                        data["documentId"] = doc.id
                        data
                    } catch (e: Exception) {
                        Logger.e(
                            tag = "UserPerspective",
                            message = "Error parsing perspective document",
                            exception = e
                        )
                        null
                    }
                }

                adapter.setPerspectives(perspectiveMaps)
                updateEmptyState(perspectiveMaps.size)
                binding.swipeRefreshLayout.isRefreshing = false
            }
            .addOnFailureListener { exception ->
                Logger.e(
                    tag = "UserPerspective",
                    message = "Failed to load perspectives",
                    exception = exception
                )
                showErrorState(exception.message ?: "Unknown error occurred")
                binding.swipeRefreshLayout.isRefreshing = false
            }
    }

    private fun handlePerspectiveClick(perspective: Perspective) {
        if (perspective.quizId.isBlank()) {
            Toast.makeText(this, "Invalid perspective data", Toast.LENGTH_SHORT).show()
            return
        }

        binding.progressBar.visibility = View.VISIBLE

        findMatchesForQuiz(
            quizId = perspective.quizId,
            quizTitle = perspective.quizTitle,
            category = perspective.category
        ) { matches ->
            binding.progressBar.visibility = View.GONE

            if (matches.isNotEmpty()) {
                navigateToMatches(matches, perspective.quizTitle, perspective.category)
            } else {
                showNoMatchesDialog(perspective.quizTitle)
            }
        }
    }

//    private fun findMatchesForQuiz(
//        quizId: String,
//        quizTitle: String,
//        category: String,
//        onComplete: (List<MatchDetail>) -> Unit
//    ) {
//        val currentUserId = this.currentUserId ?: return onComplete(emptyList())
//
//        firestore.collection("global_perspectives")
//            .whereEqualTo("quizId", quizId)
//            .get()
//            .addOnSuccessListener { documents ->
//                val allPerspectives = mutableMapOf<String, List<Int>>()
//                var currentUserAnswers: List<Int>? = null
//
//                documents.forEach { doc ->
//                    val userId = doc.getString("userId") ?: return@forEach
//                    val answerArray = doc.get("answerArray") as? List<Long>
//                    val intArray = answerArray?.map { it.toInt() } ?: listOf()
//
//                    allPerspectives[userId] = intArray
//
//                    if (userId == currentUserId) {
//                        currentUserAnswers = intArray
//                    }
//                }
//
//                if (currentUserAnswers != null && allPerspectives.size > 1) {
//                    val matches = PerspectiveMatchAlgorithm.findTopMatches(
//                        currentUserId = currentUserId,
//                        allPerspectives = allPerspectives,
//                        limit = 10
//                    )
//
//                    if (matches.isNotEmpty()) {
//                        enrichMatchesWithUserDetails(matches, quizTitle, category, onComplete)
//                    } else {
//                        onComplete(emptyList())
//                    }
//                } else {
//                    onComplete(emptyList())
//                }
//            }
//            .addOnFailureListener { exception ->
//                Logger.e(
//                    tag = "UserPerspective",
//                    message = "Failed to find matches",
//                    exception = exception
//                )
//                Toast.makeText(this, "Failed to find matches: ${exception.message}", Toast.LENGTH_SHORT).show()
//                onComplete(emptyList())
//            }
//    }
private fun findMatchesForQuiz(
    quizId: String,
    quizTitle: String,
    category: String,
    onComplete: (List<MatchDetail>) -> Unit
) {
    val currentUserId = this.currentUserId ?: return onComplete(emptyList())

    Logger.d(tag = "MatchDebug", message = "=== FINDING MATCHES ===")
    Logger.d(tag = "MatchDebug", message = "Quiz ID: $quizId")
    Logger.d(tag = "MatchDebug", message = "Current User ID: $currentUserId")

    firestore.collection("global_perspectives")
        .whereEqualTo("quizId", quizId)
        .get()
        .addOnSuccessListener { documents ->
            Logger.d(tag = "MatchDebug", message = "Found ${documents.size()} global perspectives for this quiz")

            val allPerspectives = mutableMapOf<String, List<Int>>()
            var currentUserAnswers: List<Int>? = null

            documents.forEach { doc ->
                val userId = doc.getString("userId") ?: return@forEach
                val answerArray = doc.get("answerArray") as? List<Long>
                val intArray = answerArray?.map { it.toInt() } ?: listOf()

                Logger.d(tag = "MatchDebug", message = "User $userId has ${intArray.size} answers")

                allPerspectives[userId] = intArray

                if (userId == currentUserId) {
                    currentUserAnswers = intArray
                    Logger.d(tag = "MatchDebug", message = "Found current user's answers: ${intArray.size}")
                }
            }

            Logger.d(tag = "MatchDebug", message = "Total users who answered this quiz: ${allPerspectives.size}")
            Logger.d(tag = "MatchDebug", message = "Current user answered: ${currentUserAnswers != null}")

            // If current user hasn't answered this quiz or we have their answers
            if (currentUserAnswers != null && allPerspectives.size > 1) {
                Logger.d(tag = "MatchDebug", message = "Running matching algorithm...")
                val matches = PerspectiveMatchAlgorithm.findTopMatches(
                    currentUserId = currentUserId,
                    allPerspectives = allPerspectives,
                    limit = 10
                )

                Logger.d(tag = "MatchDebug", message = "Algorithm found ${matches.size} matches")

                if (matches.isNotEmpty()) {
                    enrichMatchesWithUserDetails(matches, quizTitle, category, onComplete)
                } else {
                    Logger.d(tag = "MatchDebug", message = "No matches found from algorithm")
                    onComplete(emptyList())
                }
            } else {
                Logger.d(tag = "MatchDebug", message = "Cannot find matches - conditions not met")
                Logger.d(tag = "MatchDebug", message = "currentUserAnswers is null: ${currentUserAnswers == null}")
                Logger.d(tag = "MatchDebug", message = "allPerspectives size <= 1: ${allPerspectives.size <= 1}")
                onComplete(emptyList())
            }
        }
        .addOnFailureListener { exception ->
            Logger.e(
                tag = "MatchDebug",
                message = "Failed to find matches",
                exception = exception
            )
            Toast.makeText(this, "Failed to find matches: ${exception.message}", Toast.LENGTH_SHORT).show()
            onComplete(emptyList())
        }
}

    private fun enrichMatchesWithUserDetails(
        matches: List<Pair<String, Int>>,
        quizTitle: String,
        category: String,
        onComplete: (List<MatchDetail>) -> Unit
    ) {
        val userIds = matches.map { it.first }

        if (userIds.isEmpty()) {
            onComplete(emptyList())
            return
        }

        firestore.collection("users")
            .whereIn("uid", userIds)
            .get()
            .addOnSuccessListener { documents ->
                // FIXED: Use correct associateBy syntax
                val userMap = documents.associate { document ->
                    document.id to (document.data ?: emptyMap())
                }

                val matchDetails = matches.mapNotNull { (userId, similarity) ->
                    val userData = userMap[userId] ?: return@mapNotNull null

                    MatchDetail(
                        userId = userId,
                        name = userData["name"]?.toString() ?: "Anonymous",
                        similarity = similarity,
                        profileImageUrl = userData["profileImageUrl"]?.toString() ?: "",
                        quizTitle = quizTitle,
                        quizId = quizTitle.hashCode().toString(),
                        category = category
                    )
                }

                onComplete(matchDetails)
            }
            .addOnFailureListener { exception ->
                Logger.e(
                    tag = "UserPerspective",
                    message = "Failed to load user details",
                    exception = exception
                )
                onComplete(emptyList())
            }
    }

    private fun navigateToMatches(
        matches: List<MatchDetail>,
        quizTitle: String,
        quizCategory: String
    ) {
        val intent = Intent(this, TopMatchesActivity::class.java).apply {
            putExtra("MATCHES", ArrayList(matches))
            putExtra("QUIZ_TITLE", quizTitle)
            putExtra("QUIZ_CATEGORY", quizCategory)
        }
        startActivity(intent)
    }

    private fun updateEmptyState(count: Int) {
        if (count == 0) {
            showEmptyState(
                if (viewingUserId == currentUserId) {
                    "You haven't taken any quizzes yet!\nStart exploring to see your perspectives."
                } else {
                    "This user hasn't taken any quizzes yet."
                }
            )
        } else {
            showContentState()
            supportActionBar?.subtitle = "$count perspective(s)"
        }
    }

    private fun hideAllStates() {
        binding.recyclerView.visibility = View.GONE
        binding.emptyStateContainer.visibility = View.GONE
        binding.errorStateContainer.visibility = View.GONE
        binding.progressBar.visibility = View.GONE
    }

    private fun showEmptyState(message: String) {
        hideAllStates()
        binding.emptyStateContainer.visibility = View.VISIBLE
        binding.txtNoPerspectives.text = message
    }

    private fun showErrorState(errorMessage: String) {
        hideAllStates()
        binding.errorStateContainer.visibility = View.VISIBLE
        binding.txtErrorDetails.text = errorMessage
    }

    private fun showContentState() {
        hideAllStates()
        binding.recyclerView.visibility = View.VISIBLE
    }

    private fun showNoMatchesDialog(quizTitle: String) {
        androidx.appcompat.app.AlertDialog.Builder(this)
            .setTitle("No Matches Found")
            .setMessage("No similar perspectives found for '$quizTitle' yet.\n\nBe the trendsetter!")
            .setPositiveButton("OK", null)
            .show()
    }

    // Helper extension function to convert Map to Perspexctive
    private fun Map<String, Any>.toPerspective(userId: String? = null): Perspective {
        return Perspective(
            quizId = this["quizId"] as? String ?: "",
            quizTitle = this["quizTitle"] as? String ?: "",
            category = this["category"] as? String ?: "",
            totalQuestions = (this["totalQuestions"] as? Int) ?: 0,
            timestamp = this["timestamp"] as? Timestamp,
            userId = userId
        )
    }
}