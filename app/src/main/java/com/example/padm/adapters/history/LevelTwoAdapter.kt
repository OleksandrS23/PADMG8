package com.example.padm.adapters.history

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.padm.R

class LevelTwoAdapter(private val dataSet:ArrayList<LevelTwoRV>) : RecyclerView.Adapter<LevelTwoAdapter.ViewHolder>() {

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val distance: TextView
        val duration: TextView
        val startTime: TextView
        val price: TextView

        init {
            distance = view.findViewById(R.id.history_list_item_distance_tv)
            duration = view.findViewById(R.id.history_list_item_duration_tv)
            startTime = view.findViewById(R.id.history_list_item_starttime_tv)
            price = view.findViewById(R.id.history_list_item_price_tv)
        }
    }

    override fun onCreateViewHolder(viewGroup: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(viewGroup.context)
            .inflate(R.layout.list_multilevel, viewGroup, false)

        return ViewHolder(view)
    }

    override fun onBindViewHolder(viewHolder: ViewHolder, position: Int) {
        viewHolder.distance.text = dataSet[position].distance
        viewHolder.duration.text = dataSet[position].duration
        viewHolder.startTime.text = dataSet[position].startTime
        viewHolder.price.text = dataSet[position].price
    }

    // Return the size of your dataset (invoked by the layout manager)
    override fun getItemCount() = dataSet.size
}