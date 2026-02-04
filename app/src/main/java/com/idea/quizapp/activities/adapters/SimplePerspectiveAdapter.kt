package com.idea.quizapp.activities.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.idea.quizapp.R
import com.idea.quizapp.models.Perspective

class SimplePerspectiveAdapter(
    private var perspectives: List<Perspective>,
    private val onItemClick: (Perspective) -> Unit
) : RecyclerView.Adapter<SimplePerspectiveAdapter.ViewHolder>() {

    class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvQuizTitle: TextView = itemView.findViewById(R.id.tvQuizTitle)
        val tvCategory: TextView = itemView.findViewById(R.id.tvCategory)
        val tvQuestionCount: TextView = itemView.findViewById(R.id.tvQuestionCount)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_recent_quiz_simple, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val perspective = perspectives[position]

        holder.tvQuizTitle.text = perspective.quizTitle
        holder.tvCategory.text = perspective.category
        holder.tvQuestionCount.text = "${perspective.totalQuestions} Qs"

        holder.itemView.setOnClickListener {
            onItemClick(perspective)
        }
    }

    override fun getItemCount(): Int = perspectives.size

    fun updatePerspectives(newPerspectives: List<Perspective>) {
        this.perspectives = newPerspectives
        notifyDataSetChanged()
    }
}