package com.example.padm.adapters.history

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.padm.R

class LevelOneAdapter(private val dataSet:ArrayList<LevelOneRV>) : RecyclerView.Adapter<LevelOneAdapter.LevelOneHolder>() {

    class LevelOneHolder(view: View) : RecyclerView.ViewHolder(view) {
        val day = itemView.findViewById(R.id.list_multilevel_title_tv) as TextView
        val items = itemView.findViewById(R.id.list_multilevel_items_rv) as RecyclerView

        fun bind(dayINP: String, adapt: LevelTwoAdapter){
            day.text = dayINP
            items.adapter = adapt
        }
    }

    override fun onCreateViewHolder(viewGroup: ViewGroup, viewType: Int): LevelOneHolder {
        val view = LayoutInflater.from(viewGroup.context)
            .inflate(R.layout.list_multilevel, viewGroup, false)

        return LevelOneHolder(view)
    }

    override fun onBindViewHolder(viewHolder: LevelOneHolder, position: Int) {
        viewHolder.bind(
            dataSet[position].day,
            LevelTwoAdapter(dataSet[position].history)
        )
    }

    // Return the size of your dataset (invoked by the layout manager)
    override fun getItemCount() = dataSet.size
}