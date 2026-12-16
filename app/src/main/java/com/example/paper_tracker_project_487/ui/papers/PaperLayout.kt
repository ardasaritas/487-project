package com.example.paper_tracker_project_487.ui.papers

import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.paper_tracker_project_487.R
import com.example.paper_tracker_project_487.data.model.ViewMode

// Switches a paper RecyclerView between list and grid. Discover and Library both use it.
object PaperLayout {

    fun apply(recyclerView: RecyclerView, adapter: PaperAdapter, mode: ViewMode) {
        val current = recyclerView.layoutManager
        val wantsGrid = mode == ViewMode.GRID
        // GridLayoutManager is a kind of LinearLayoutManager, so check for the grid one
        if (current != null && (current is GridLayoutManager) == wantsGrid && adapter.viewMode == mode) {
            return   // already showing this mode (e.g. the same value again after a rotation)
        }

        // Remember the first visible paper, so the user stays at the same place after switching
        val firstVisible = (current as? LinearLayoutManager)?.findFirstVisibleItemPosition()
            ?: RecyclerView.NO_POSITION

        val context = recyclerView.context
        recyclerView.layoutManager = if (wantsGrid) {
            // 2 columns on phones, 3 in landscape and on tablets (res/values*/integers.xml)
            GridLayoutManager(context, context.resources.getInteger(R.integer.grid_span))
        } else {
            LinearLayoutManager(context)
        }
        adapter.viewMode = mode   // rows are created again with the other layout

        if (firstVisible != RecyclerView.NO_POSITION) recyclerView.scrollToPosition(firstVisible)
    }
}
