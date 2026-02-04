package com.idea.quizapp.activities

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.idea.quizapp.R
import com.idea.quizapp.databinding.ActivitySignupBinding
import com.idea.quizapp.utils.Logger

class SignupActivity : AppCompatActivity() {
    private lateinit var firebaseAuth: FirebaseAuth
    private lateinit var firestore: FirebaseFirestore
    private lateinit var binding: ActivitySignupBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivitySignupBinding.inflate(layoutInflater)
        setContentView(binding.root)

        firebaseAuth = FirebaseAuth.getInstance()
        firestore = FirebaseFirestore.getInstance()

        binding.btnSignUp.setOnClickListener {
            signUpUser()
        }

        binding.btnLogin.setOnClickListener {
            val intent = Intent(this, LoginActivity::class.java)
            startActivity(intent)
            finish()
        }
    }

    private fun signUpUser() {
        val email = binding.etEmailAddress.text.toString().trim()
        val password = binding.etPassword.text.toString()
        val confirmPassword = binding.etConfirmPassword.text.toString()

        // Validation
        if(email.isEmpty() || password.isEmpty() || confirmPassword.isEmpty()) {
            Toast.makeText(this, "Email and Password can't be blank", Toast.LENGTH_SHORT).show()
            return
        }

        if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            Toast.makeText(this, "Please enter a valid email address", Toast.LENGTH_SHORT).show()
            return
        }

        if (password != confirmPassword) {
            Toast.makeText(this, "Password and Confirm Password do not match", Toast.LENGTH_SHORT).show()
            return
        }

        if (password.length < 6) {
            Toast.makeText(this, "Password must be at least 6 characters", Toast.LENGTH_SHORT).show()
            return
        }

        // Show loading
        binding.progressBar.visibility = View.VISIBLE
        binding.btnSignUp.isEnabled = false

        firebaseAuth.createUserWithEmailAndPassword(email, password)
            .addOnCompleteListener(this) { task ->
                if (task.isSuccessful) {
                    val userId = firebaseAuth.currentUser?.uid
                    if (userId != null) {
                        // Save user to Firestore database using email as username
                        saveUserToFirestore(userId, email)
                    } else {
                        showError("User created but could not get user ID")
                        navigateToMain()
                    }
                } else {
                    showError("Signup failed: ${task.exception?.message ?: "Unknown error"}")
                    Logger.e(tag = "Signup", message = "Signup failed", exception = task.exception)
                }
            }
    }

    private fun saveUserToFirestore(userId: String, email: String) {
        // Use the entire email as the username (not just the part before @)
        // Or you can use just the part before @ - choose one:

        // OPTION 1: Use full email as username
        val username = email  // Full email as username

        // OPTION 2: Use part before @ as username
        // val username = email.substringBefore("@")

        val user = hashMapOf(
            "name" to username,  // Using email as username
            "email" to email,
            "profileImageUrl" to "",
            "level" to "Beginner",
            "bio" to "Welcome to QuizApp!",
            "joinDate" to com.google.firebase.Timestamp.now(),
            "totalQuizzes" to 0,
            "uid" to userId
        )

        firestore.collection("users")
            .document(userId)
            .set(user)
            .addOnSuccessListener {
                Logger.d(tag = "Signup", message = "User saved to Firestore: $userId")
                Toast.makeText(this, "Account created successfully!", Toast.LENGTH_SHORT).show()
                navigateToMain()
            }
            .addOnFailureListener { exception ->
                Logger.e(tag = "Signup", message = "Failed to save user to Firestore", exception = exception)
                Toast.makeText(this, "Account created but profile setup failed", Toast.LENGTH_LONG).show()
                // Still navigate to main even if Firestore fails
                navigateToMain()
            }
            .addOnCompleteListener {
                binding.progressBar.visibility = View.GONE
                binding.btnSignUp.isEnabled = true
            }
    }

    private fun showError(message: String) {
        binding.progressBar.visibility = View.GONE
        binding.btnSignUp.isEnabled = true
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }

    private fun navigateToMain() {
        val intent = Intent(this, MainActivity::class.java)
        startActivity(intent)
        finish()
    }
}