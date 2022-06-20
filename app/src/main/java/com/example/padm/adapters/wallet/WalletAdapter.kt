package com.example.padm.adapters.wallet

import android.app.Activity
import android.content.Intent
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.padm.CardInfoActivity
import com.example.padm.R

class WalletAdapter(private val dataSet: ArrayList<WalletRV>) : RecyclerView.Adapter<WalletAdapter.WalletHolder>() {

    class WalletHolder(private val view: View):RecyclerView.ViewHolder(view){
        val cardNumber = itemView.findViewById(R.id.card_list_item_card_number_tv) as TextView
        val name = itemView.findViewById(R.id.card_list_item_card_name_tv) as TextView

        fun bind(id: String, cardNumber: Long, name: String){
            this.cardNumber.text = cardNumber.toString().replace(regex = Regex("^(.{13})?"),"**** **** **** *")
            this.name.text = name
            itemView.setOnClickListener {
                val intent = Intent(view.context, CardInfoActivity::class.java)
                intent.putExtra("id",id)
                intent.putExtra("cardNumber",this.cardNumber.text)
                intent.putExtra("cardName",name)
                (view.context as Activity).startActivityForResult(intent, 1)

            }
        }

    }

    override fun onCreateViewHolder(viewGroup: ViewGroup, viewType: Int): WalletHolder {
        val view = LayoutInflater.from(viewGroup.context)
            .inflate(R.layout.card_list_item, viewGroup, false)

        return WalletHolder(view)
    }

    override fun onBindViewHolder(viewHolder: WalletHolder, position: Int) {
        viewHolder.bind(
            dataSet[position].id,
            dataSet[position].cardNumber,
            dataSet[position].name,
        )
    }

    override fun getItemCount() = dataSet.size
}