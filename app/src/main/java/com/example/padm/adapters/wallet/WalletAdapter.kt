package com.example.padm.adapters.wallet

import android.app.Activity
import android.content.Intent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.padm.CardInfoActivity
import com.example.padm.R

class WalletAdapter(private val dataSet: ArrayList<WalletRV>) :
    RecyclerView.Adapter<WalletAdapter.WalletHolder>() {

    class WalletHolder(private val view: View) : RecyclerView.ViewHolder(view) {
        val cardNumber = itemView.findViewById(R.id.card_list_item_card_number_tv) as TextView
        val name = itemView.findViewById(R.id.card_list_item_card_name_tv) as TextView

        fun bind(id: String, cardNumber: Long, name: String, default: Boolean, value: String?, date: String?) {
            this.cardNumber.text =
                cardNumber.toString().replace(regex = Regex("^(.{13})?"), "**** **** **** *")
            this.name.text = name
            if(value !== null && date !== null){
                val cardValue = itemView.findViewById(R.id.card_list_item_card_value_tv) as TextView
                val cardDate = itemView.findViewById(R.id.card_list_item_card_date_tv) as TextView
                cardValue.text = value + "€"
                cardDate.text = date
            }
            itemView.setOnClickListener {
                val intent = Intent(view.context, CardInfoActivity::class.java)
                intent.putExtra("id", id)
                intent.putExtra("cardNumber", this.cardNumber.text)
                intent.putExtra("cardName", name)
                intent.putExtra("cardDefault", default)
                (view.context as Activity).startActivityForResult(intent, 1)
            }
        }
    }

    override fun onCreateViewHolder(viewGroup: ViewGroup, viewType: Int): WalletHolder {
        val layout = when (viewType) {
            IS_NOT_DEFAULT -> R.layout.card_list_item
            IS_DEFAULT -> R.layout.card_list_open_item
            else -> throw IllegalArgumentException("Invalid type")
        }

        var view = LayoutInflater.from(viewGroup.context)
            .inflate(layout, viewGroup, false)

        return WalletHolder(view)
    }

    override fun onBindViewHolder(viewHolder: WalletHolder, position: Int) {
        if (dataSet[position].default)
            viewHolder.bind(
                dataSet[position].id,
                dataSet[position].cardNumber,
                dataSet[position].name,
                dataSet[position].default,
                dataSet[position].value,
                dataSet[position].date
            )
        else
            viewHolder.bind(
                dataSet[position].id,
                dataSet[position].cardNumber,
                dataSet[position].name,
                dataSet[position].default,
                null,
                null
            )
    }

    override fun getItemViewType(position: Int): Int {
        if (dataSet[position].default) {
            return IS_DEFAULT
        } else {
            return IS_NOT_DEFAULT
        }
    }

    companion object {
        private const val IS_DEFAULT = 1
        private const val IS_NOT_DEFAULT = 0
    }

    override fun getItemCount() = dataSet.size
}