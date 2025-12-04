package com.example.pawbuddyapp.data

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.pawbuddyapp.R

class WalkHistoryAdapter(
    private var walks: List<WalkEntity>
) : RecyclerView.Adapter<WalkHistoryAdapter.WalkViewHolder>() {

    class WalkViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val date: TextView = itemView.findViewById(R.id.txtWalkDate)
        val duration: TextView = itemView.findViewById(R.id.txtWalkDuration)
        val distance: TextView = itemView.findViewById(R.id.txtWalkDistance)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): WalkViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_walk, parent, false)
        return WalkViewHolder(view)
    }

    override fun getItemCount(): Int = walks.size

    override fun onBindViewHolder(holder: WalkViewHolder, position: Int) {
        val walk = walks[position]

        holder.date.text = walk.date
        holder.duration.text = "Duration: ${walk.duration}"
        holder.distance.text = "Distance: ${walk.distanceKm} km"
    }

    fun updateData(newWalks: List<WalkEntity>) {
        this.walks = newWalks
        notifyDataSetChanged()
    }
}
