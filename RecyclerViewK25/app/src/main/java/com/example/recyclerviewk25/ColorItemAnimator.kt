package com.example.recyclerviewk25

import androidx.recyclerview.widget.DefaultItemAnimator
import androidx.recyclerview.widget.RecyclerView

/**
 * Custom ItemAnimator configuration for smooth add, remove, and move transitions.
 */
class ColorItemAnimator : DefaultItemAnimator() {
    init {
        addDuration = 300L
        removeDuration = 250L
        moveDuration = 300L
        changeDuration = 250L
        supportsChangeAnimations = true
    }

    override fun animateAdd(holder: RecyclerView.ViewHolder): Boolean {
        holder.itemView.alpha = 0f
        holder.itemView.scaleX = 0.92f
        holder.itemView.scaleY = 0.92f
        holder.itemView.animate()
            .alpha(1f)
            .scaleX(1f)
            .scaleY(1f)
            .setDuration(addDuration)
            .withEndAction { dispatchAddFinished(holder) }
            .start()
        return false
    }
}
