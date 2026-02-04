package com.idea.quizapp.activities.adapters

import android.content.Context
import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.cardview.widget.CardView
import androidx.recyclerview.widget.RecyclerView
import com.cheezycode.quizzed.models.Quiz
import com.cheezycode.quizzed.utils.ColorPicker
import com.cheezycode.quizzed.utils.IconPicker
import com.idea.quizapp.R

class QuizAdapter(
    private val context: Context,
    private val quizzes: List<Quiz>,
    private val quizClickListener: (Quiz) -> Unit
) : RecyclerView.Adapter<QuizAdapter.QuizViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): QuizViewHolder {
        val view = LayoutInflater.from(context).inflate(R.layout.quiz_item, parent, false)
        return QuizViewHolder(view)
    }

    override fun onBindViewHolder(holder: QuizViewHolder, position: Int) {
        val quiz = quizzes[position]

        holder.textViewTitle.text = quiz.title
        holder.cardContainer.setCardBackgroundColor(Color.parseColor(ColorPicker.getColor()))

//        // Use fixed icon mapping based on title
        holder.iconView.setImageResource(IconPicker.getIconForTitle(quiz.title))

        holder.itemView.setOnClickListener {
            quizClickListener(quiz)
        }
    }

    override fun getItemCount(): Int {
        return quizzes.size
    }

    inner class QuizViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val textViewTitle: TextView = itemView.findViewById(R.id.quizTitle)
        val iconView: ImageView = itemView.findViewById(R.id.quizIcon)
        val cardContainer: CardView = itemView.findViewById(R.id.cardContainer)
    }
}