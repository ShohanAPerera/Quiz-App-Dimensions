package com.idea.quizapp.activities

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import com.bumptech.glide.Glide
import com.github.dhaval2404.imagepicker.ImagePicker
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.storage.FirebaseStorage
import com.idea.quizapp.R
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class ProfileActivity : AppCompatActivity() {

    private lateinit var firebaseAuth: FirebaseAuth
    private lateinit var firestore: FirebaseFirestore
    private lateinit var storage: FirebaseStorage

    // View references - REMOVED TOOLBAR
    private lateinit var profileImage: android.widget.ImageView
    private lateinit var txtUserName: android.widget.TextView
    private lateinit var txtEmail: android.widget.TextView
    private lateinit var txtUserBio: android.widget.TextView
    private lateinit var txtMemberSince: android.widget.TextView
    private lateinit var txtQuizzesCount: android.widget.TextView
    private lateinit var txtAverageScore: android.widget.TextView
    private lateinit var txtLevel: android.widget.TextView
    private lateinit var btnEditProfile: android.view.View
    private lateinit var btnQuizHistory: android.view.View
    private lateinit var btnSettings: android.view.View
    private lateinit var btnLogout: com.google.android.material.button.MaterialButton
    private lateinit var progressBar: android.widget.ProgressBar
    private lateinit var contentContainer: android.widget.LinearLayout

    private val currentUser by lazy { firebaseAuth.currentUser }
    private val currentUserId by lazy { currentUser?.uid ?: "" }

    // Image picker launcher
    private val imagePickerLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == RESULT_OK) {
            val uri: Uri? = result.data?.data
            uri?.let { uploadProfileImage(it) }
        } else if (result.resultCode == ImagePicker.RESULT_ERROR) {
            Toast.makeText(this, ImagePicker.getError(result.data), Toast.LENGTH_SHORT).show()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_profile)

        // Initialize Firebase
        firebaseAuth = FirebaseAuth.getInstance()
        firestore = FirebaseFirestore.getInstance()
        storage = FirebaseStorage.getInstance()

        firebaseAuth = FirebaseAuth.getInstance()
        if (firebaseAuth.currentUser == null) {
            Toast.makeText(this, "Please login first", Toast.LENGTH_SHORT).show()
            startActivity(Intent(this, LoginIntro::class.java))
            finish()
            return
        }

        // Initialize views
        initializeViews()

        // Setup click listeners
        setupViews()

        // Load user data
        loadUserProfile()
    }

    private fun initializeViews() {
        try {
            profileImage = findViewById(R.id.profileImage)
            txtUserName = findViewById(R.id.txtUserName)
            txtEmail = findViewById(R.id.txtEmail)
            txtUserBio = findViewById(R.id.txtUserBio)
            txtMemberSince = findViewById(R.id.txtMemberSince)
            txtQuizzesCount = findViewById(R.id.txtQuizzesCount)
            txtAverageScore = findViewById(R.id.txtAverageScore)
            txtLevel = findViewById(R.id.txtLevel)
            btnEditProfile = findViewById(R.id.btnEditProfile)
            btnQuizHistory = findViewById(R.id.btnQuizHistory)
            btnSettings = findViewById(R.id.btnSettings)
            btnLogout = findViewById(R.id.btnLogout)
            progressBar = findViewById(R.id.progressBar)
            contentContainer = findViewById(R.id.contentContainer)
        } catch (e: Exception) {
            Toast.makeText(this, "Error initializing views: ${e.message}", Toast.LENGTH_LONG).show()
            finish()
        }
    }

    private fun setupViews() {
        // Setup action bar (no toolbar in layout, using default ActionBar)
        supportActionBar?.apply {
            setDisplayHomeAsUpEnabled(true)
            setDisplayShowHomeEnabled(true)
            title = "My Profile"
        }

        // Setup click listeners
        profileImage.setOnClickListener {
            showImagePickerOptions()
        }

        btnEditProfile.setOnClickListener {
            showEditProfileDialog()
        }

        btnQuizHistory.setOnClickListener {
            navigateToQuizHistory()
        }

        btnSettings.setOnClickListener {
            navigateToSettings()
        }

        btnLogout.setOnClickListener {
            showLogoutConfirmation()
        }
    }

    override fun onSupportNavigateUp(): Boolean {
        onBackPressedDispatcher.onBackPressed()
        return true
    }

    override fun onResume() {
        super.onResume()
        loadUserProfile()
    }

    private fun loadUserProfile() {
        if (currentUserId.isEmpty()) {

            Toast.makeText(this, "User not authenticated", Toast.LENGTH_LONG).show()
            finish()

        }

        showLoading(true)

        // Load from Firebase Auth
        currentUser?.let { user ->
            txtUserName.text = user.displayName ?: "Quiz Enthusiast"
            txtEmail.text = user.email ?: "No email"

            // Set join date
            val joinDate = user.metadata?.creationTimestamp
            if (joinDate != null) {
                val date = Date(joinDate)
                val dateFormat = SimpleDateFormat("MMM yyyy", Locale.getDefault())
                txtMemberSince.text = "Member since ${dateFormat.format(date)}"
            } else {
                txtMemberSince.text = "New member"
            }

            // Set default bio
            txtUserBio.text = "Hello! I love taking quizzes and learning new things."

            // Try to load profile image from Auth
            user.photoUrl?.let { uri ->
                loadProfileImage(uri.toString())
            } ?: run {
                // No photo in Auth, use default
                profileImage.setImageResource(R.drawable.user)
            }
        }

        // Load from Firestore
        loadFirestoreData()
    }

    private fun loadFirestoreData() {
        firestore.collection("users").document(currentUserId)
            .get()
            .addOnSuccessListener { document ->
                if (document.exists()) {
                    // Load profile image (override Auth if exists)
                    val profileImageUrl = document.getString("profileImageUrl")
                    if (!profileImageUrl.isNullOrEmpty()) {
                        loadProfileImage(profileImageUrl)
                    }

                    // Load bio
                    val bio = document.getString("bio")
                    if (!bio.isNullOrEmpty()) {
                        txtUserBio.text = bio
                    }

                    // Load stats
                    val totalQuizzes = document.getLong("totalQuizzes") ?: 0
                    val averageScore = document.getDouble("averageScore") ?: 0.0
                    val level = document.getString("level") ?: "Beginner"

                    txtQuizzesCount.text = totalQuizzes.toString()
                    txtAverageScore.text = "${String.format("%.1f", averageScore)}%"
                    txtLevel.text = getLevelWithIcon(level)
                } else {
                    // Create user document if doesn't exist
                    createUserDocument()
                }
                showLoading(false)
            }
            .addOnFailureListener { e ->
                showLoading(false)
                Toast.makeText(this, "Failed to load profile data", Toast.LENGTH_SHORT).show()
            }
    }

    private fun loadProfileImage(imageUrl: String) {
        try {
            Glide.with(this)
                .load(imageUrl)
                .placeholder(R.drawable.user)
                .error(R.drawable.user)
                .circleCrop()
                .into(profileImage)
        } catch (e: Exception) {
            profileImage.setImageResource(R.drawable.user)
        }
    }

    private fun createUserDocument() {
        val userData = hashMapOf<String, Any>(
            "name" to (currentUser?.displayName ?: "Quiz Enthusiast"),
            "email" to (currentUser?.email ?: ""),
            "profileImageUrl" to "",
            "bio" to "Hello! I love taking quizzes and learning new things.",
            "level" to "Beginner",
            "totalQuizzes" to 0,
            "averageScore" to 0.0
        )

        firestore.collection("users").document(currentUserId)
            .set(userData)
            .addOnSuccessListener {
                // Profile created successfully
            }
            .addOnFailureListener {
                // Silent failure
            }
    }

    private fun getLevelWithIcon(level: String): String {
        return when (level.lowercase()) {
            "expert" -> "🏆 Expert"
            "advanced" -> "🚀 Advanced"
            "intermediate" -> "⭐ Intermediate"
            else -> "🌱 Beginner"
        }
    }

    private fun showImagePickerOptions() {
        MaterialAlertDialogBuilder(this)
            .setTitle("Update Profile Picture")
            .setItems(arrayOf("Take Photo", "Choose from Gallery", "Remove Photo")) { _, which ->
                when (which) {
                    0 -> openCamera()
                    1 -> openGallery()
                    2 -> removeProfileImage()
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun openCamera() {
        try {
            ImagePicker.with(this)
                .cameraOnly()
                .cropSquare()
                .compress(1024)
                .maxResultSize(1080, 1080)
                .createIntent { intent ->
                    imagePickerLauncher.launch(intent)
                }
        } catch (e: Exception) {
            Toast.makeText(this, "Camera not available: ${e.message}", Toast.LENGTH_SHORT).show()
        }
    }

    private fun openGallery() {
        try {
            ImagePicker.with(this)
                .galleryOnly()
                .cropSquare()
                .compress(1024)
                .maxResultSize(1080, 1080)
                .createIntent { intent ->
                    imagePickerLauncher.launch(intent)
                }
        } catch (e: Exception) {
            Toast.makeText(this, "Gallery not available: ${e.message}", Toast.LENGTH_SHORT).show()
        }
    }

    private fun uploadProfileImage(imageUri: Uri) {
        showLoading(true)

        val filename = "profile_${currentUserId}_${System.currentTimeMillis()}.jpg"
        val storageRef = storage.reference.child("profile_images/$filename")

        storageRef.putFile(imageUri)
            .addOnSuccessListener { taskSnapshot ->
                taskSnapshot.metadata?.reference?.downloadUrl?.addOnSuccessListener { uri ->
                    saveProfileImageUrl(uri.toString())
                }?.addOnFailureListener { e ->
                    showLoading(false)
                    Toast.makeText(this, "Failed to get image URL", Toast.LENGTH_SHORT).show()
                }
            }
            .addOnFailureListener { e ->
                showLoading(false)
                Toast.makeText(this, "Failed to upload image: ${e.message}", Toast.LENGTH_SHORT).show()
            }
    }

    private fun saveProfileImageUrl(imageUrl: String) {
        firestore.collection("users").document(currentUserId)
            .update("profileImageUrl", imageUrl)
            .addOnSuccessListener {
                showLoading(false)
                loadProfileImage(imageUrl)
                Toast.makeText(this, "Profile picture updated!", Toast.LENGTH_SHORT).show()
            }
            .addOnFailureListener { e ->
                showLoading(false)
                Toast.makeText(this, "Failed to save profile picture", Toast.LENGTH_SHORT).show()
            }
    }

    private fun removeProfileImage() {
        MaterialAlertDialogBuilder(this)
            .setTitle("Remove Profile Picture")
            .setMessage("Are you sure you want to remove your profile picture?")
            .setPositiveButton("Remove") { _, _ ->
                saveProfileImageUrl("")
                profileImage.setImageResource(R.drawable.user)
                Toast.makeText(this, "Profile picture removed", Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun showEditProfileDialog() {
        MaterialAlertDialogBuilder(this)
            .setTitle("Edit Profile")
            .setMessage("You can update your profile picture by tapping on it.\n\nFull profile editing coming soon!")
            .setPositiveButton("OK", null)
            .show()
    }

    private fun navigateToQuizHistory() {
        Toast.makeText(this, "Quiz History coming soon!", Toast.LENGTH_SHORT).show()
    }

    private fun navigateToSettings() {
        Toast.makeText(this, "Settings coming soon!", Toast.LENGTH_SHORT).show()
    }

    private fun showLogoutConfirmation() {
        MaterialAlertDialogBuilder(this)
            .setTitle("Logout")
            .setMessage("Are you sure you want to logout?")
            .setPositiveButton("Logout") { _, _ ->
                performLogout()
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun performLogout() {
        firebaseAuth.signOut()
        Toast.makeText(this, "Logged out successfully", Toast.LENGTH_SHORT).show()

        // Navigate to login screen
        val intent = Intent(this, LoginIntro::class.java)
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NEW_TASK)
        startActivity(intent)
        finish()
    }

    private fun showLoading(show: Boolean) {
        if (show) {
            progressBar.visibility = View.VISIBLE
            contentContainer.visibility = View.GONE
        } else {
            progressBar.visibility = View.GONE
            contentContainer.visibility = View.VISIBLE
        }
    }
}