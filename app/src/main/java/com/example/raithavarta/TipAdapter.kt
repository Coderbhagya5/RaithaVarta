package com.example.raithavarta

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.google.android.material.button.MaterialButton

class TipAdapter(
    private val tips: List<Tip>,
    private val onListen: (String) -> Unit
) : RecyclerView.Adapter<TipAdapter.TipViewHolder>() {

    class TipViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val title: TextView = view.findViewById(R.id.title)
        val description: TextView = view.findViewById(R.id.description)
        val image: ImageView = view.findViewById(R.id.image)
        val btnListen: MaterialButton = view.findViewById(R.id.btnListen)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TipViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_tip, parent, false)
        return TipViewHolder(view)
    }

    override fun onBindViewHolder(holder: TipViewHolder, position: Int) {
        val tip = tips[position]
        holder.title.text = tip.title
        holder.description.text = tip.description
        
        Glide.with(holder.itemView.context)
            .load(tip.image)
            .centerCrop()
            .into(holder.image)

        holder.btnListen.setOnClickListener {
            onListen("${tip.title}. ${tip.description}")
        }
    }

    override fun getItemCount() = tips.size
}