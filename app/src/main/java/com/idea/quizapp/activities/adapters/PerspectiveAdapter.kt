package com.idea.quizapp.activities.adapters

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.idea.quizapp.R
import java.text.SimpleDateFormat
import java.util.*

class PerspectiveAdapter(
    private val context: Context,
    private var perspectives: List<Map<String, Any>>,
    private val onPerspectiveClick: (Map<String, Any>) -> Unit
) : RecyclerView.Adapter<PerspectiveAdapter.ViewHolder>() {

    inner class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        // FIXED: Updated to match your XML IDs
        val tvQuizTitle: TextView = itemView.findViewById(R.id.tvQuizTitle)
        val tvCategory: TextView = itemView.findViewById(R.id.tvCategory)
        val tvQuestionsCount: TextView = itemView.findViewById(R.id.tvQuestionsCount)
        val tvDateTaken: TextView = itemView.findViewById(R.id.tvDateTaken)
        val tvMatchPercentage: TextView = itemView.findViewById(R.id.tvMatchPercentage)
        val ivQuizIcon: ImageView = itemView.findViewById(R.id.ivQuizIcon)
        val ivChevron: ImageView = itemView.findViewById(R.id.ivChevron)

        init {
            itemView.setOnClickListener {
                val position = adapterPosition
                if (position != RecyclerView.NO_POSITION) {
                    onPerspectiveClick(perspectives[position])
                }
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_perspective, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val perspective = perspectives[position]

        // FIXED: Using correct view IDs
        holder.tvQuizTitle.text = perspective["quizTitle"]?.toString() ?: "Unknown Quiz"
        holder.tvCategory.text = perspective["category"]?.toString() ?: "General"

        val totalQuestions = perspective["totalQuestions"] as? Int ?: 0
        holder.tvQuestionsCount.text = "$totalQuestions Qs"  // FIXED: Added "Qs"

        val timestamp = perspective["timestamp"] as? com.google.firebase.Timestamp
        val dateText = if (timestamp != null) {
            formatDate(timestamp.toDate())
        } else {
            "Date unknown"
        }
        holder.tvDateTaken.text = dateText

        // Hide match percentage by default
        holder.tvMatchPercentage.visibility = View.GONE

        // Set different icon based on category
        setCategoryIcon(holder.ivQuizIcon, perspective["category"]?.toString())
    }

    override fun getItemCount(): Int = perspectives.size

    fun setPerspectives(newPerspectives: List<Map<String, Any>>) {
        perspectives = newPerspectives
        notifyDataSetChanged()
    }

    private fun formatDate(date: Date): String {
        val sdf = SimpleDateFormat("MMM dd, yyyy", Locale.getDefault())
        return sdf.format(date)
    }

    private fun setCategoryIcon(imageView: ImageView, category: String?) {
        // You can set different icons based on category
        // For now, using the same edit icon
        // You can later replace with different icons for different categories
        // Example:
        // when(category?.lowercase()) {
        //     "personality" -> imageView.setImageResource(R.drawable.ic_personality)
        //     "knowledge" -> imageView.setImageResource(R.drawable.ic_knowledge)
        //     else -> imageView.setImageResource(R.drawable.edit)
        // }
    }
}