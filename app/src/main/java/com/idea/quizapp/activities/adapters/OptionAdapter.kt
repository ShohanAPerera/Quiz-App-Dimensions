package com.idea.quizapp.activities.adapters

import android.content.Context
import android.graphics.Typeface
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.idea.quizapp.R
import com.cheezycode.quizzed.models.Question

class OptionAdapter(
    private val context: Context,
    private val question: Question,
    private val onOptionSelected: (Int) -> Unit
) : RecyclerView.Adapter<OptionAdapter.OptionViewHolder>() {

    private var selectedPosition = -1

    inner class OptionViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val optionText: TextView = itemView.findViewById(R.id.quiz_option)

        init {
            // Set click listener on the entire item view
            itemView.setOnClickListener {
                val position = adapterPosition
                if (position != RecyclerView.NO_POSITION) {
                    setSelectedPosition(position)
                    onOptionSelected(position)
                }
            }

            // Also set click listener on the text view itself for better touch area
            optionText.setOnClickListener {
                val position = adapterPosition
                if (position != RecyclerView.NO_POSITION) {
                    setSelectedPosition(position)
                    onOptionSelected(position)
                }
            }
        }

        fun bind(position: Int) {
            val optionText = when (position) {
                0 -> question.option1
                1 -> question.option2
                2 -> question.option3
                3 -> question.option4
                4 -> question.option5
                else -> ""
            }

            this.optionText.text = optionText

            // Set background based on selection
            if (position == selectedPosition) {
                this.optionText.setBackgroundResource(R.drawable.option_background_selected)
                this.optionText.setTextColor(ContextCompat.getColor(context, R.color.colorPrimary))
                this.optionText.setTypeface(this.optionText.typeface, Typeface.BOLD)
            } else {
                this.optionText.setBackgroundResource(R.drawable.option_background)
                this.optionText.setTextColor(ContextCompat.getColor(context, R.color.text_primary))
                this.optionText.setTypeface(this.optionText.typeface, Typeface.NORMAL)
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): OptionViewHolder {
        val view = LayoutInflater.from(context).inflate(R.layout.option_item, parent, false)
        return OptionViewHolder(view)
    }

    override fun onBindViewHolder(holder: OptionViewHolder, position: Int) {
        val optionText = when (position) {
            0 -> question.option1
            1 -> question.option2
            2 -> question.option3
            3 -> question.option4
            4 -> question.option5
            else -> ""
        }

        holder.optionText.text = optionText

        // Set background based on selection
        if (position == selectedPosition) {
            holder.optionText.setBackgroundResource(R.drawable.option_background_selected)
            holder.optionText.setTextColor(ContextCompat.getColor(context, R.color.colorPrimary))
            holder.optionText.setTypeface(holder.optionText.typeface, Typeface.BOLD)
        } else {
            holder.optionText.setBackgroundResource(R.drawable.option_background)
            holder.optionText.setTextColor(ContextCompat.getColor(context, R.color.text_primary))
            holder.optionText.setTypeface(holder.optionText.typeface, Typeface.NORMAL)
        }
    }

    override fun getItemCount(): Int {
        // Count how many options are actually filled (not empty)
        return listOf(
            question.option1,
            question.option2,
            question.option3,
            question.option4,
            question.option5
        ).count { it.isNotEmpty() }
    }

    private fun setSelectedPosition(position: Int) {
        val previousSelected = selectedPosition
        selectedPosition = position

        // Notify both the previous and new positions to update their appearance
        if (previousSelected != -1) {
            notifyItemChanged(previousSelected)
        }
        notifyItemChanged(selectedPosition)
    }
}