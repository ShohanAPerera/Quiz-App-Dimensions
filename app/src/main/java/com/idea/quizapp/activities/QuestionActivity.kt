package com.idea.quizapp.activities

import android.R.attr.description
import android.os.Bundle
import android.util.Log
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.cheezycode.quizzed.adapters.OptionAdapter
import com.cheezycode.quizzed.models.Question
import com.cheezycode.quizzed.models.Quiz
import com.google.firebase.firestore.FirebaseFirestore
import com.idea.quizapp.R
import com.idea.quizapp.activities.adapters.QuizAdapter
import com.idea.quizapp.databinding.ActivityQuestionBinding

class QuestionActivity : AppCompatActivity() {


    var quizzes : MutableList<Quiz>? = null
    var questions : MutableMap<String, Question>? = null
    var index = 1

    lateinit var adapter: QuizAdapter

    private lateinit var binding: ActivityQuestionBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityQuestionBinding.inflate(layoutInflater)
        setContentView(binding.root) // Changed to binding.root
        setUpFireStore()
        setUpEventListner()
    }

    private fun setUpEventListner() {
        binding.btnPrevious.setOnClickListener {
            index--
            bindViews()
        }

        binding.btnNext.setOnClickListener {
            index++
            bindViews()
        }
        binding.btnSubmit.setOnClickListener {
            Log.d("FINALQUIZ", questions.toString())

            // Redirect to the main activity")
        }
    }

    private fun setUpFireStore() {
        val firestore = FirebaseFirestore.getInstance()
        val date = intent.getStringExtra("DATE")
        if (date != null) {
            firestore.collection("quizzes").whereEqualTo("title", date)
                .get()
            .addOnSuccessListener {
                if(it != null && !it.isEmpty){
                    quizzes = it.toObjects(Quiz::class.java)
                    questions = quizzes!![0].questions
                    bindViews()

                }
            }
        }
    }

    private fun bindViews() {
        // Correct way to create a Question object
        binding.btnPrevious.visibility = View.GONE
        binding.btnNext.visibility = View.GONE
        binding.btnSubmit.visibility = View.GONE


        if(index==1){
            binding.btnNext.visibility = View.VISIBLE
        }
        else if(index==questions!!.size){//last
            binding.btnSubmit.visibility = View.VISIBLE
            binding.btnPrevious.visibility = View.VISIBLE
        }
        else{//MIDDLE
            binding.btnPrevious.visibility = View.VISIBLE
            binding.btnNext.visibility = View.VISIBLE
        }

        val question = questions!!["question$index"]
        question?.let {
            binding.description.text = it.description
            val optionAdapter = OptionAdapter(this, it)
            binding.optionList.layoutManager = LinearLayoutManager(this)
            binding.optionList.adapter = optionAdapter
            binding.optionList.setHasFixedSize(true)
        }

    }
}