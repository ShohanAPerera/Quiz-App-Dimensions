package com.idea.quizapp.activities

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.MenuItem
import android.view.View
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.ActionBarDrawerToggle
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.GridLayoutManager
import com.cheezycode.quizzed.models.Quiz
import com.google.android.material.datepicker.MaterialDatePicker
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.idea.quizapp.R
import com.idea.quizapp.activities.adapters.QuizAdapter
import com.idea.quizapp.databinding.ActivityMainBinding
import com.idea.quizapp.utils.Logger
import java.text.SimpleDateFormat
import java.util.Date

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var adapter: QuizAdapter
    private var quizList = mutableListOf<Quiz>()
    private lateinit var firestore: FirebaseFirestore
    private lateinit var actionBarDrawerToggle: ActionBarDrawerToggle
    private lateinit var firebaseAuth: FirebaseAuth

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        firebaseAuth = FirebaseAuth.getInstance()
        setUpViews()
        setupUserInfoInDrawer()
    }

    private fun setUpViews() {
        setUpFireStore()
        setUpDrawerLayout()
        setUpRecyclerView()
    }

    private fun fixExistingUserNames() {
        val currentUser = FirebaseAuth.getInstance().currentUser
        currentUser?.let { user ->
            val userId = user.uid
            val email = user.email ?: ""

            firestore.collection("users").document(userId)
                .get()
                .addOnSuccessListener { document ->
                    if (document.exists()) {
                        val currentName = document.getString("name")
                        if (currentName.isNullOrEmpty()) {
                            // Update with email as username
                            document.reference.update("name", email)
                                .addOnSuccessListener {
                                    Logger.d(tag = "FixNames", message = "Updated name to email: $email")
                                }
                        }
                    }
                }
        }
    }
    private fun setUpFireStore() {
        firestore = FirebaseFirestore.getInstance()
        val collectionReference = firestore.collection("quizzes")

        collectionReference.addSnapshotListener { value, error ->
            if (value == null || error != null) {
                Toast.makeText(this, "Error fetching data", Toast.LENGTH_SHORT).show()
                Log.e("MainActivity", "Error fetching quizzes: ${error?.message}")
                return@addSnapshotListener
            }

            quizList.clear()
            for (document in value) {
                val quiz = document.toObject(Quiz::class.java)
                quizList.add(quiz)
                Log.d("MainActivity", "Loaded quiz: ${quiz.title}")
            }
            adapter.notifyDataSetChanged()

            if (quizList.isEmpty()) {
                binding.quizRecyclerView.visibility = View.GONE
                Toast.makeText(this, "No quizzes available", Toast.LENGTH_SHORT).show()
            } else {
                binding.quizRecyclerView.visibility = View.VISIBLE
            }
        }
    }

//    private fun setUpRecyclerView() {
//        adapter = QuizAdapter(this, quizList) { quiz ->
//            val intent = Intent(this, QuestionActivity::class.java)
//            intent.putExtra("QUIZ_TITLE", quiz.title)
//            intent.putExtra("QUIZ_CATEGORY", quiz.category) // Pass category
//            startActivity(intent)
//        }
//        binding.quizRecyclerView.layoutManager = GridLayoutManager(this, 2)
//        binding.quizRecyclerView.adapter = adapter
//    }

    private fun setUpRecyclerView() {
        adapter = QuizAdapter(this, quizList) { quiz ->
            val intent = Intent(this, QuestionActivity::class.java)
            intent.putExtra("QUIZ_TITLE", quiz.title)

            // Pass category, or determine from title if missing
            val category = if (quiz.category.isNullOrEmpty()) {
                determineCategoryFromTitle(quiz.title)
            } else {
                quiz.category
            }
            intent.putExtra("QUIZ_CATEGORY", category)

            startActivity(intent)
        }
        binding.quizRecyclerView.layoutManager = GridLayoutManager(this, 2)
        binding.quizRecyclerView.adapter = adapter
    }

    private fun determineCategoryFromTitle(title: String): String {
        return when {
            title.contains("GOVERNMENT", ignoreCase = true) ||
                    title.contains("POLITIC", ignoreCase = true) -> "Politics"
            title.contains("TECHNOLOGY", ignoreCase = true) ||
                    title.contains("SCIENCE", ignoreCase = true) -> "Technology"
            title.contains("ECONOMIC", ignoreCase = true) ||
                    title.contains("IDEOLOGIES", ignoreCase = true) -> "ECONOMIC"
            title.contains("RELIGIOUS AND SPIRITUAL", ignoreCase = true) ||
                    title.contains("RELIGIOUS AND SPIRITUAL", ignoreCase = true) -> "RELIGIOUS AND SPIRITUAL"
            else -> "Politics" // Default fallback
        }
    }

    private fun setUpDrawerLayout() {
        setSupportActionBar(binding.appBar)

        actionBarDrawerToggle = ActionBarDrawerToggle(
            this,
            binding.mainDrawer,
            binding.appBar,
            R.string.navigation_drawer_open,
            R.string.navigation_drawer_close
        )
        binding.mainDrawer.addDrawerListener(actionBarDrawerToggle)
        actionBarDrawerToggle.syncState()

        binding.navigationView.setNavigationItemSelectedListener { menuItem ->
            handleNavigationItemSelected(menuItem)
            true
        }

        binding.appBar.setNavigationOnClickListener {
            // Open ProfileActivity directly when hamburger is clicked
            val intent = Intent(this, ProfileActivity::class.java)
            startActivity(intent)
        }
    }

//    private fun handleNavigationItemSelected(menuItem: MenuItem): Boolean {
//        when (menuItem.itemId) {
//            R.id.nav_home -> {
//                binding.mainDrawer.closeDrawer(binding.navigationView)
//            }
//            R.id.nav_profile -> {
//                Toast.makeText(this, "Profile coming soon!", Toast.LENGTH_SHORT).show()
//                binding.mainDrawer.closeDrawer(binding.navigationView)
//            }
//            R.id.nav_history -> {
//                Toast.makeText(this, "Quiz History coming soon!", Toast.LENGTH_SHORT).show()
//                binding.mainDrawer.closeDrawer(binding.navigationView)
//            }
//            R.id.nav_settings -> {
//                Toast.makeText(this, "Settings coming soon!", Toast.LENGTH_SHORT).show()
//                binding.mainDrawer.closeDrawer(binding.navigationView)
//            }
//            R.id.nav_logout -> {
//                logoutUser()
//            }
//        }
//        return true
//    }

    private fun handleNavigationItemSelected(menuItem: MenuItem): Boolean {
        when (menuItem.itemId) {
            R.id.nav_home -> {
                binding.mainDrawer.closeDrawer(binding.navigationView)
            }
            R.id.nav_profile -> {
                // CHANGE THIS: Remove the toast and actually open ProfileActivity
                val intent = Intent(this, ProfileActivity::class.java)
                startActivity(intent)
                binding.mainDrawer.closeDrawer(binding.navigationView)
            }
            R.id.nav_history -> {
                Toast.makeText(this, "Quiz History coming soon!", Toast.LENGTH_SHORT).show()
                binding.mainDrawer.closeDrawer(binding.navigationView)
            }
            R.id.nav_settings -> {
                Toast.makeText(this, "Settings coming soon!", Toast.LENGTH_SHORT).show()
                binding.mainDrawer.closeDrawer(binding.navigationView)
            }
            R.id.nav_logout -> {
                logoutUser()
            }
        }
        return true
    }

    private fun setupUserInfoInDrawer() {
        val headerView = binding.navigationView.getHeaderView(0)
        val txtUserName = headerView.findViewById<TextView>(R.id.txtUserName)
        val txtUserEmail = headerView.findViewById<TextView>(R.id.txtUserEmail)

        val currentUser = firebaseAuth.currentUser
        currentUser?.let { user ->
            txtUserName.text = user.displayName ?: "Quiz User"
            txtUserEmail.text = user.email ?: "user@quizapp.com"
        } ?: run {
            txtUserName.text = "Guest User"
            txtUserEmail.text = "Please log in"
        }
    }

    private fun logoutUser() {
        firebaseAuth.signOut()
        Toast.makeText(this, "Logged out successfully", Toast.LENGTH_SHORT).show()
        val intent = Intent(this, LoginIntro::class.java)
        startActivity(intent)
        finish()
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        if (actionBarDrawerToggle.onOptionsItemSelected(item)) {
            return true
        }
        return super.onOptionsItemSelected(item)
    }

//    override fun onBackPressed() {
//        if (binding.mainDrawer.isDrawerOpen(binding.navigationView)) {
//            binding.mainDrawer.closeDrawer(binding.navigationView)
//        } else {
//            super.onBackPressed()
//        }
//    }
}