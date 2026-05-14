package com.example.raithavarta

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide

class StoryAdapter(private val list: List<Story>) :
    RecyclerView.Adapter<StoryAdapter.ViewHolder>() {

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val image: ImageView = view.findViewById(R.id.storyImage)
        val title: TextView = view.findViewById(R.id.storyTitle)
        val stats: TextView = view.findViewById(R.id.storyStats)
        val desc: TextView = view.findViewById(R.id.storyDesc)
        val result: TextView = view.findViewById(R.id.storyResult)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_story, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = list[position]

        holder.title.text = item.title
        holder.stats.text = item.stats
        holder.desc.text = item.description
        holder.result.text = item.result

        Glide.with(holder.itemView.context)
            .load(item.image)
            .centerCrop()
            .into(holder.image)
    }

    override fun getItemCount(): Int {
        return list.size
    }
}