package com.example.recyclerviewk25

import android.graphics.Rect
import android.view.View
import androidx.recyclerview.widget.RecyclerView

/**
 * ItemDecoration that applies uniform spacing around RecyclerView items
 * in both LinearLayoutManager and GridLayoutManager modes.
 */
class ColorItemDecoration(private val spacePx: Int) : RecyclerView.ItemDecoration() {

    override fun getItemOffsets(
        outRect: Rect,
        view: View,
        parent: RecyclerView,
        state: RecyclerView.State
    ) {
        val halfSpace = spacePx / 2
        outRect.left = halfSpace
        outRect.right = halfSpace
        outRect.top = halfSpace
        outRect.bottom = halfSpace
    }
}
