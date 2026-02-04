package com.idea.quizapp.activities.adapters

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.idea.quizapp.R

class TopMatchesAdapter(
    private val context: Context,
    private var matches: List<Map<String, Any>>,
    private val onMatchClick: (Map<String, Any>) -> Unit
) : RecyclerView.Adapter<TopMatchesAdapter.ViewHolder>() {

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val txtName: TextView = view.findViewById(R.id.txtName)
        val txtSimilarity: TextView = view.findViewById(R.id.txtSimilarity)
        val txtArchetype: TextView = view.findViewById(R.id.txtArchetype)
        val txtDominant: TextView = view.findViewById(R.id.txtDominant)
        val imgProfile: ImageView = view.findViewById(R.id.imgProfile)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_top_match, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val match = matches[position]

        val name = match["name"] as? String ?: "Anonymous"
        val similarity = match["similarity"] as? Int ?: 0
        val archetype = match["archetype"] as? String ?: "Thinker"
        val dominant = match["dominant"] as? String ?: "Balanced"
        val imageUrl = match["profileImageUrl"] as? String ?: ""

        holder.txtName.text = name
        holder.txtSimilarity.text = "$similarity% Match"
        holder.txtArchetype.text = "Archetype: $archetype"
        holder.txtDominant.text = "Dominant: $dominant"

        // Load image
        if (imageUrl.isNotEmpty()) {
            Glide.with(context)
                .load(imageUrl)
                .placeholder(R.drawable.user)
                .circleCrop()
                .into(holder.imgProfile)
        } else {
            holder.imgProfile.setImageResource(R.drawable.user)
        }

        holder.itemView.setOnClickListener {
            onMatchClick(match)
        }
    }

    override fun getItemCount(): Int = matches.size

    fun setMatches(newMatches: List<Map<String, Any>>) {
        matches = newMatches
        notifyDataSetChanged()
    }
}