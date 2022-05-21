package com.example.padm.adapters.history

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.padm.R

class LevelOneAdapter(private val dataSet:ArrayList<LevelOneRV>) : RecyclerView.Adapter<LevelOneAdapter.ViewHolder>() {

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val day: TextView
        val items: RecyclerView

        init {
            day = view.findViewById(R.id.list_multilevel_title_tv)
            items = view.findViewById(R.id.list_multilevel_items_rv)
        }
    }

    override fun onCreateViewHolder(viewGroup: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(viewGroup.context)
            .inflate(R.layout.list_multilevel, viewGroup, false)

        return ViewHolder(view)
    }

    override fun onBindViewHolder(viewHolder: ViewHolder, position: Int) {
        viewHolder.day.text = dataSet[position].day
        var itemsAdapter = LevelTwoAdapter(dataSet[position].history)
        viewHolder.items.adapter = itemsAdapter
    }

    // Return the size of your dataset (invoked by the layout manager)
    override fun getItemCount() = dataSet.size
}