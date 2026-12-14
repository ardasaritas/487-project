package com.example.paper_tracker_project_487.ui.common

import android.content.Context
import android.graphics.Canvas
import android.graphics.drawable.ColorDrawable
import androidx.core.content.ContextCompat
import androidx.core.graphics.drawable.toDrawable
import androidx.recyclerview.widget.ItemTouchHelper
import androidx.recyclerview.widget.RecyclerView
import com.example.paper_tracker_project_487.R

// Swipe right bookmarks a row, swipe left removes the bookmark.
// Use it like this: ItemTouchHelper(SwipeToBookmarkCallback(...)).attachToRecyclerView(recyclerView)
class SwipeToBookmarkCallback(
    context: Context,
    private val onBookmark: (position: Int) -> Unit,
    private val onRemove: (position: Int) -> Unit
) : ItemTouchHelper.SimpleCallback(0, ItemTouchHelper.LEFT or ItemTouchHelper.RIGHT) {

    private val addBackground: ColorDrawable =
        ContextCompat.getColor(context, R.color.swipe_add).toDrawable()
    private val removeBackground: ColorDrawable =
        ContextCompat.getColor(context, R.color.swipe_remove).toDrawable()
    private val addIcon = checkNotNull(ContextCompat.getDrawable(context, R.drawable.ic_bookmark_add))
    private val removeIcon = checkNotNull(ContextCompat.getDrawable(context, R.drawable.ic_bookmark_remove))
    private val iconMargin = context.resources.getDimensionPixelSize(R.dimen.screen_padding)

    // Drag and drop is not used
    override fun onMove(
        recyclerView: RecyclerView,
        viewHolder: RecyclerView.ViewHolder,
        target: RecyclerView.ViewHolder
    ): Boolean = false

    override fun onSwiped(viewHolder: RecyclerView.ViewHolder, direction: Int) {
        val position = viewHolder.bindingAdapterPosition
        if (position == RecyclerView.NO_POSITION) return

        if (direction == ItemTouchHelper.RIGHT) onBookmark(position) else onRemove(position)
    }

    // Draws the colored background and icon in the space the row leaves behind
    override fun onChildDraw(
        c: Canvas,
        recyclerView: RecyclerView,
        viewHolder: RecyclerView.ViewHolder,
        dX: Float,
        dY: Float,
        actionState: Int,
        isCurrentlyActive: Boolean
    ) {
        val row = viewHolder.itemView
        if (dX != 0f) {
            val swipingRight = dX > 0
            val background = if (swipingRight) addBackground else removeBackground
            val icon = if (swipingRight) addIcon else removeIcon

            val left = if (swipingRight) row.left else row.right + dX.toInt()
            val right = if (swipingRight) row.left + dX.toInt() else row.right
            background.setBounds(left, row.top, right, row.bottom)
            background.draw(c)

            val top = row.top + (row.height - icon.intrinsicHeight) / 2
            val iconLeft = if (swipingRight) {
                row.left + iconMargin
            } else {
                row.right - iconMargin - icon.intrinsicWidth
            }
            icon.setBounds(iconLeft, top, iconLeft + icon.intrinsicWidth, top + icon.intrinsicHeight)
            icon.draw(c)
        }
        super.onChildDraw(c, recyclerView, viewHolder, dX, dY, actionState, isCurrentlyActive)
    }
}
