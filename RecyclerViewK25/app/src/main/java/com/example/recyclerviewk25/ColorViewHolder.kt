package com.example.recyclerviewk25

import android.graphics.Color
import android.view.View
import android.widget.TextView
import androidx.core.graphics.ColorUtils
import androidx.recyclerview.widget.RecyclerView

class ColorViewHolder(
    itemView: View,
    private val onItemClick: (Int) -> Unit,
    private val onItemLongClick: (Int) -> Unit
) : RecyclerView.ViewHolder(itemView) {

    // получаем ссылку на текстовое поле в каждом элементе списка
    val tv: TextView = itemView.findViewById(R.id.color)
    private var currentColor: Int = Color.TRANSPARENT

    init {
        itemView.setOnClickListener {
            if (bindingAdapterPosition != RecyclerView.NO_POSITION) {
                onItemClick(currentColor)
            }
        }
        itemView.setOnLongClickListener {
            if (bindingAdapterPosition != RecyclerView.NO_POSITION) {
                onItemLongClick(currentColor)
                true
            } else {
                false
            }
        }
    }

    fun bindTo(color: Int) {
        currentColor = color
        tv.setBackgroundColor(color)
        // выбираем контрастный цвет текста для читаемости на любом фоне
        val textColor = if (ColorUtils.calculateLuminance(color) > 0.5) Color.BLACK else Color.WHITE
        tv.setTextColor(textColor)
        // вывод кода цвета в 16-ричном виде
        tv.text = itemView.context.getString(R.string.template, color)
    }
}
