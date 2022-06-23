package com.example.padm.adapters.history

import android.app.Activity
import android.content.Intent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.padm.R
import com.example.padm.TripActivity

class HistoryAdapter(private val dataSet:ArrayList<HistoryRV>) : RecyclerView.Adapter<HistoryAdapter.HistoryHolder>() {

    class HistoryHolder(private val view: View) : RecyclerView.ViewHolder(view) {
        val day = itemView.findViewById(R.id.history_list_item_title_tv) as TextView
        val distance = itemView.findViewById(R.id.history_list_item_distance_tv) as TextView
        val duration = itemView.findViewById(R.id.history_list_item_duration_tv) as TextView
        val startTime = itemView.findViewById(R.id.history_list_item_starttime_tv) as TextView
        val price = itemView.findViewById(R.id.history_list_item_price_tv) as TextView

        fun bind(id: String, dist: String, dura: String, star: String, pric: String, date: String?){
            if(date !== null)
                day.text = date
            else
                day.height = 0
            distance.text = dist
            duration.text = dura
            startTime.text = star
            price.text = pric
            itemView.setOnClickListener {
                val intent = Intent(view.context, TripActivity::class.java)
                intent.putExtra("id",id)
                (view.context as Activity).startActivityForResult(intent, 1)
            }
        }
    }



    override fun onCreateViewHolder(viewGroup: ViewGroup, viewType: Int): HistoryHolder {
        val view = LayoutInflater.from(viewGroup.context)
            .inflate(R.layout.history_list_item, viewGroup, false)

        return HistoryHolder(view)
    }

    override fun onBindViewHolder(viewHolder: HistoryHolder, position: Int) {
        viewHolder.bind(
            dataSet[position].id,
            dataSet[position].distance,
            dataSet[position].duration,
            dataSet[position].startTime,
            dataSet[position].price,
            dataSet[position].date
        )
    }

    // Return the size of your dataset (invoked by the layout manager)
    override fun getItemCount() = dataSet.size
}