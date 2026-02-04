package com.idea.quizapp.activities

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.OnBackPressedCallback
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.bumptech.glide.Glide
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.idea.quizapp.R
import com.idea.quizapp.databinding.ActivityUserProfileBinding
import com.idea.quizapp.models.Perspective
import com.idea.quizapp.utils.Logger
import com.idea.quizapp.activities.adapters.SimplePerspectiveAdapter
import com.idea.quizapp.utils.Logger.e

class UserProfileActivity : AppCompatActivity() {

    private lateinit var binding: ActivityUserProfileBinding
    private lateinit var firestore: FirebaseFirestore
    private lateinit var firebaseAuth: FirebaseAuth
    private lateinit var recentQuizzesAdapter: SimplePerspectiveAdapter

    private var currentUserId: String? = null
    private var viewingUserId: String = ""
    private var isViewingOwnProfile = false

    companion object {
        const val EXTRA_USER_ID = "USER_ID"
        const val EXTRA_USER_NAME = "USER_NAME"
        const val EXTRA_SIMILARITY = "SIMILARITY"
        const val EXTRA_QUIZ_TITLE = "QUIZ_TITLE"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        try {
            Logger.d(tag = "UserProfile", message = "=== STARTING USER PROFILE ===")

            binding = ActivityUserProfileBinding.inflate(layoutInflater)
            setContentView(binding.root)
            Logger.d(tag = "UserProfile", message = "Layout inflated")

            initialize()
            Logger.d(tag = "UserProfile", message = "initialize() completed")

            setupViews()
            Logger.d(tag = "UserProfile", message = "setupViews() completed")

            loadUserProfile()
            Logger.d(tag = "UserProfile", message = "loadUserProfile() called")

            loadUserStats()
            Logger.d(tag = "UserProfile", message = "loadUserStats() called")

            loadRecentQuizzes()
            Logger.d(tag = "UserProfile", message = "loadRecentQuizzes() called")

            setupBackNavigation()
            Logger.d(tag = "UserProfile", message = "setupBackNavigation() completed")

        } catch (e: Exception) {
            Logger.e(tag = "UserProfile", message = "CRASH in onCreate()", exception = e)
            Toast.makeText(this, "Error loading profile: ${e.message}", Toast.LENGTH_LONG).show()
            finish()
        }
    }

    private fun initialize() {
        Logger.d(tag = "UserProfile", message = "Initializing...")

        firestore = FirebaseFirestore.getInstance()
        firebaseAuth = FirebaseAuth.getInstance()

        currentUserId = firebaseAuth.currentUser?.uid
        Logger.d(tag = "UserProfile", message = "currentUserId: $currentUserId")

        // Get userId from intent
        viewingUserId = intent.getStringExtra(EXTRA_USER_ID) ?: currentUserId ?: ""
        Logger.d(tag = "UserProfile", message = "viewingUserId from intent: '${viewingUserId}'")

        if (viewingUserId.isEmpty()) {
            Logger.e(tag = "UserProfile", message = "ERROR: viewingUserId is empty!")
            Toast.makeText(this, "User not found", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        isViewingOwnProfile = viewingUserId == currentUserId
        Logger.d(tag = "UserProfile", message = "isViewingOwnProfile: $isViewingOwnProfile")

        // Get additional intent data if coming from matches
        val userName = intent.getStringExtra(EXTRA_USER_NAME)
        val similarity = intent.getIntExtra(EXTRA_SIMILARITY, 0)
        val quizTitle = intent.getStringExtra(EXTRA_QUIZ_TITLE)

        Logger.d(tag = "UserProfile", message = "Intent data - userName: '$userName', similarity: $similarity, quizTitle: '$quizTitle'")

        if (userName != null) {
            binding.txtUserName.text = userName
        }

        if (similarity > 0) {
            binding.txtMatchPercentage.text = "$similarity% Match"
            binding.txtMatchPercentage.visibility = View.VISIBLE
            binding.txtMatchLabel.visibility = View.VISIBLE
            binding.cardMatchStats.visibility = View.VISIBLE
        }

        if (quizTitle != null) {
            supportActionBar?.title = "Match Profile"
        }
    }

    private fun setupViews() {
        try {
            setSupportActionBar(binding.toolbar)
            supportActionBar?.apply {
                setDisplayHomeAsUpEnabled(true)
                setDisplayShowHomeEnabled(true)
                title = if (isViewingOwnProfile) "My Profile" else "Profile"
            }
            Logger.d(tag = "UserProfile", message = "Toolbar setup complete")

            // Setup buttons based on profile type
            if (isViewingOwnProfile) {
                binding.btnEditProfile.visibility = View.VISIBLE
                binding.btnSendMessage.visibility = View.GONE
                binding.btnViewPerspectives.text = "My Perspectives"
            } else {
                binding.btnEditProfile.visibility = View.GONE
                binding.btnSendMessage.visibility = View.VISIBLE
                binding.btnViewPerspectives.text = "View Perspectives"
            }
            Logger.d(tag = "UserProfile", message = "Buttons configured")

            // Setup click listeners
            binding.btnViewPerspectives.setOnClickListener {
                Toast.makeText(this, "View Perspective option will br available soon: ", Toast.LENGTH_LONG).show()
                finish()
            }

            binding.btnEditProfile.setOnClickListener {
                navigateToEditProfile()
            }

            binding.btnSendMessage.setOnClickListener {
                startConversation()
            }

            // Setup recent quizzes recycler view
            recentQuizzesAdapter = SimplePerspectiveAdapter(emptyList()) { perspective ->
                navigateToPerspectiveDetail(perspective)
            }

            binding.recyclerViewRecentQuizzes.apply {
                layoutManager = LinearLayoutManager(
                    this@UserProfileActivity,
                    LinearLayoutManager.HORIZONTAL,
                    false
                )
                adapter = recentQuizzesAdapter
                setHasFixedSize(true)
            }
            Logger.d(tag = "UserProfile", message = "RecyclerView setup complete")

        } catch (e: Exception) {
            Logger.e(tag = "UserProfile", message = "Error in setupViews()", exception = e)
            throw e // Re-throw to be caught in onCreate
        }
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

    private fun loadUserProfile() {
        Logger.d(tag = "UserProfile", message = "Loading profile for user: $viewingUserId")

        binding.progressBar.visibility = View.VISIBLE
        binding.contentContainer.visibility = View.GONE
        binding.errorContainer.visibility = View.GONE

        firestore.collection("users").document(viewingUserId)
            .get()
            .addOnSuccessListener { document ->
                Logger.d(tag = "UserProfile", message = "Firestore response received. Exists: ${document.exists()}")

                binding.progressBar.visibility = View.GONE

                if (document.exists()) {
                    val name = document.getString("name") ?: "Anonymous"
                    val email = document.getString("email") ?: ""
                    val profileImageUrl = document.getString("profileImageUrl") ?: ""
                    val level = document.getString("level") ?: "Beginner"
                    val bio = document.getString("bio") ?: "No bio yet"
                    val joinDate = document.getTimestamp("joinDate")
                    val totalQuizzes = document.getLong("totalQuizzes")?.toInt() ?: 0

                    Logger.d(tag = "UserProfile", message = "User data loaded - Name: '$name', Email: '$email'")

                    // Update UI
                    binding.txtUserName.text = name
                    binding.txtUserEmail.text = email
                    binding.txtUserLevel.text = "Level $level"
                    binding.txtUserBio.text = bio
                    binding.txtTotalQuizzes.text = totalQuizzes.toString()

                    // Format join date
                    joinDate?.toDate()?.let { date ->
                        val formattedDate = android.text.format.DateFormat
                            .getDateFormat(this).format(date)
                        binding.txtMemberSince.text = "Member since $formattedDate"
                    }

                    // Load profile image
//                    if (profileImageUrl.isNotEmpty()) {
//                        Logger.d(tag = "UserProfile", message = "Loading profile image: $profileImageUrl")
//                        Glide.with(this)
//                            .load(profileImageUrl)
//                            .placeholder(R.drawable.edit)
//                            .error(R.drawable.edit)
//                            .circleCrop()
//                            .into(binding.profileImage)
//                    } else {
//                        Logger.d(tag = "UserProfile", message = "No profile image, using placeholder")
//                        binding.profileImage.setImageResource(R.drawable.edit)
//                    }

                    // Update action bar title with name
                    supportActionBar?.title = name

                    // Show content
                    binding.contentContainer.visibility = View.VISIBLE
                    Logger.d(tag = "UserProfile", message = "Profile UI updated successfully")

                } else {
                    Logger.e(tag = "UserProfile", message = "User document not found for ID: $viewingUserId")
                    showErrorState("User profile not found in database")
                }
            }
            .addOnFailureListener { exception ->
                binding.progressBar.visibility = View.GONE
                Logger.e(
                    tag = "UserProfile",
                    message = "Failed to load user profile",
                    exception = exception
                )
                showErrorState("Failed to load profile: ${exception.message}")
            }
    }

    private fun loadUserStats() {
        Logger.d(tag = "UserProfile", message = "Loading user stats")

        // Load quiz statistics from a separate stats document
        firestore.collection("users").document(viewingUserId)
            .collection("stats")
            .document("quiz_stats")
            .get()
            .addOnSuccessListener { document ->
                if (document.exists()) {
                    Logger.d(tag = "UserProfile", message = "Stats document found")
                    val totalQuizzes = document.getLong("totalQuizzes")?.toInt() ?: 0
                    val avgScore = document.getDouble("averageScore") ?: 0.0
                    val totalTimeSpent = document.getLong("totalTimeSpent")?.toInt() ?: 0
                    val categories = document.get("topCategories") as? List<String> ?: emptyList()

                    binding.txtTotalQuizzes.text = totalQuizzes.toString()
                    binding.txtAvgScore.text = String.format("%.1f", avgScore)

                    // Format time spent
                    val hours = totalTimeSpent / 60
                    binding.txtTimeSpent.text = if (hours > 0) "${hours}h" else "${totalTimeSpent}m"

                    // Display top categories
                    if (categories.isNotEmpty()) {
                        binding.txtTopCategories.text = categories.joinToString(", ")
                    }
                } else {
                    Logger.d(tag = "UserProfile", message = "No stats document, calculating from perspectives")
                    // If no stats document exists, use perspectives count
                    calculateStatsFromPerspectives()
                }
            }
            .addOnFailureListener { exception ->
                // Stats are optional, calculate from perspectives
                Logger.e(
                    tag = "UserProfile",
                    message = "Failed to load user stats",
                    exception = exception
                )
                calculateStatsFromPerspectives()
            }

        // Load match statistics if viewing other user
        if (!isViewingOwnProfile && currentUserId != null) {
            loadMatchStatistics(currentUserId!!, viewingUserId)
        }
    }

    private fun calculateStatsFromPerspectives() {
        firestore.collection("users").document(viewingUserId)
            .collection("perspectives")
            .get()
            .addOnSuccessListener { documents ->
                val totalQuizzes = documents.size()
                binding.txtTotalQuizzes.text = totalQuizzes.toString()
                Logger.d(tag = "UserProfile", message = "Calculated stats: $totalQuizzes quizzes")
            }
            .addOnFailureListener { exception ->
                Logger.e(
                    tag = "UserProfile",
                    message = "Failed to calculate stats from perspectives",
                    exception = exception
                )
            }
    }

    private fun loadMatchStatistics(currentUserId: String, otherUserId: String) {
        firestore.collection("match_stats")
            .whereEqualTo("userId1", currentUserId)
            .whereEqualTo("userId2", otherUserId)
            .limit(1)
            .get()
            .addOnSuccessListener { documents ->
                if (!documents.isEmpty) {
                    Logger.d(tag = "UserProfile", message = "Match stats found")
                    val doc = documents.documents[0]
                    val totalMatches = doc.getLong("totalMatches")?.toInt() ?: 0
                    val avgSimilarity = doc.getDouble("averageSimilarity") ?: 0.0
                    val lastMatched = doc.getTimestamp("lastMatched")

                    binding.txtTotalMatches.text = totalMatches.toString()
                    binding.txtAvgSimilarity.text = String.format("%.1f%%", avgSimilarity)

                    lastMatched?.toDate()?.let { date ->
                        val formattedDate = android.text.format.DateFormat
                            .getDateFormat(this).format(date)
                        binding.txtLastMatched.text = formattedDate
                    }
                } else {
                    Logger.d(tag = "UserProfile", message = "No match stats found")
                }
            }
            .addOnFailureListener { exception ->
                Logger.e(
                    tag = "UserProfile",
                    message = "Failed to load match statistics",
                    exception = exception
                )
            }
    }

    private fun loadRecentQuizzes() {
        firestore.collection("users").document(viewingUserId)
            .collection("perspectives")
            .orderBy("timestamp", Query.Direction.DESCENDING)
            .limit(5)
            .get()
            .addOnSuccessListener { documents ->
                val recentPerspectives = mutableListOf<Perspective>()

                documents.forEach { doc ->
                    val perspective = Perspective(
                        quizId = doc.getString("quizId") ?: "",
                        quizTitle = doc.getString("quizTitle") ?: "",
                        category = doc.getString("category") ?: "",
                        totalQuestions = doc.getLong("totalQuestions")?.toInt() ?: 0,
                        timestamp = doc.getTimestamp("timestamp"),
                        userId = viewingUserId
                    )
                    recentPerspectives.add(perspective)
                }

                if (recentPerspectives.isNotEmpty()) {
                    Logger.d(tag = "UserProfile", message = "Loaded ${recentPerspectives.size} recent quizzes")
                    binding.txtRecentQuizzesTitle.visibility = View.VISIBLE
                    binding.recyclerViewRecentQuizzes.visibility = View.VISIBLE
                    recentQuizzesAdapter.updatePerspectives(recentPerspectives)
                } else {
                    Logger.d(tag = "UserProfile", message = "No recent quizzes found")
                    binding.txtRecentQuizzesTitle.visibility = View.GONE
                    binding.recyclerViewRecentQuizzes.visibility = View.GONE
                }
            }
            .addOnFailureListener { exception ->
                Logger.e(
                    tag = "UserProfile",
                    message = "Failed to load recent quizzes",
                    exception = exception
                )
                binding.txtRecentQuizzesTitle.visibility = View.GONE
                binding.recyclerViewRecentQuizzes.visibility = View.GONE
            }
    }

    private fun navigateToPerspectives() {
        val intent = Intent(this, UserPerspectiveActivity::class.java).apply {
            putExtra(UserPerspectiveActivity.EXTRA_USER_ID, viewingUserId)
        }
        startActivity(intent)
    }

    private fun navigateToEditProfile() {
        showEditProfileDialog()
    }

    private fun startConversation() {
        showMessageDialog()
    }

    private fun navigateToPerspectiveDetail(perspective: Perspective) {
        val intent = Intent(this, QuizDetailActivity::class.java).apply {
            putExtra("QUIZ_ID", perspective.quizId)
            putExtra("QUIZ_TITLE", perspective.quizTitle)
        }
        startActivity(intent)
    }

    private fun showEditProfileDialog() {
        androidx.appcompat.app.AlertDialog.Builder(this)
            .setTitle("Edit Profile")
            .setMessage("Edit profile feature coming soon!")
            .setPositiveButton("OK", null)
            .show()
    }

    private fun showMessageDialog() {
        androidx.appcompat.app.AlertDialog.Builder(this)
            .setTitle("Send Message")
            .setMessage("Messaging feature coming soon!")
            .setPositiveButton("OK", null)
            .show()
    }

    private fun showErrorState(message: String) {
        binding.contentContainer.visibility = View.GONE
        binding.errorContainer.visibility = View.VISIBLE
        binding.txtErrorMessage.text = message

        binding.btnRetry.setOnClickListener {
            binding.errorContainer.visibility = View.GONE
            binding.contentContainer.visibility = View.VISIBLE
            loadUserProfile()
        }
    }

    override fun onResume() {
        super.onResume()
        if (isViewingOwnProfile) {
            loadUserProfile()
        }
    }
}