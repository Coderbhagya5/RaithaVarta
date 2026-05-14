package com.example.raithavarta

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView

class MarketAdapter(private val markets: List<Market>) :
    RecyclerView.Adapter<MarketAdapter.ViewHolder>() {

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvCropName: TextView = view.findViewById(R.id.tvCropName)
        val tvMarketLocation: TextView = view.findViewById(R.id.tvMarketLocation)
        val tvPrice: TextView = view.findViewById(R.id.tvPrice)
        val tvTrend: TextView = view.findViewById(R.id.tvTrend)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_market, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val market = markets[position]
        holder.tvCropName.text = market.cropName
        holder.tvMarketLocation.text = market.marketLocation
        holder.tvPrice.text = market.price
        holder.tvTrend.text = market.trend

        val trendColor = if (market.isUp) {
            android.R.color.holo_green_dark
        } else {
            android.R.color.holo_red_dark
        }
        holder.tvTrend.setTextColor(ContextCompat.getColor(holder.itemView.context, trendColor))
    }

    override fun getItemCount() = markets.size
}