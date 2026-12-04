package com.example.mvvmdemo

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class QuoteHistoryAdapter : RecyclerView.Adapter<QuoteHistoryAdapter.QuoteViewHolder>() {

    private var items: List<Quote> = emptyList()

    fun submitList(newItems: List<Quote>) {
        items = newItems
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): QuoteViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_quote, parent, false)
        return QuoteViewHolder(view)
    }

    override fun onBindViewHolder(holder: QuoteViewHolder, position: Int) {
        holder.bind(items[position])
    }

    override fun getItemCount(): Int = items.size

    class QuoteViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val pairText: TextView = itemView.findViewById(R.id.item_pair)
        private val timeText: TextView = itemView.findViewById(R.id.item_time)
        private val priceText: TextView = itemView.findViewById(R.id.item_price)

        fun bind(quote: Quote) {
            pairText.text = quote.formattedPair()
            timeText.text = quote.timestamp
            priceText.text = quote.formattedPrice()
        }
    }
}
