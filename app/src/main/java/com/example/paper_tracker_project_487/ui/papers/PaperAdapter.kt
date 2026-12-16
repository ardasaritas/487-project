package com.example.paper_tracker_project_487.ui.papers

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.paper_tracker_project_487.data.local.entity.PaperEntity
import com.example.paper_tracker_project_487.data.model.ViewMode
import com.example.paper_tracker_project_487.databinding.ItemPaperGridBinding
import com.example.paper_tracker_project_487.databinding.ItemPaperListBinding

// Shows papers in a RecyclerView with two layouts: list rows or grid cards (FR-08).
// It does not know which screen uses it, so Discover and Library share it.
// Give it data with submitList() and the layout with viewMode.
class PaperAdapter(
    private val listener: PaperClickListener
) : ListAdapter<PaperEntity, RecyclerView.ViewHolder>(PaperDiffCallback) {

    interface PaperClickListener {
        fun onPaperClick(paper: PaperEntity)
        fun onPaperOptionsClick(anchor: View, paper: PaperEntity)
    }

    // Changing the mode redraws every row, so each one is created again with the new layout
    var viewMode: ViewMode = ViewMode.LIST
        set(value) {
            if (field == value) return
            field = value
            notifyItemRangeChanged(0, itemCount)
        }

    // Decides which layout a row uses. All rows use the same one, chosen by the toolbar toggle.
    override fun getItemViewType(position: Int): Int =
        if (viewMode == ViewMode.GRID) VIEW_GRID else VIEW_LIST

    // Called only when a new row view is needed: inflates the layout of that view type
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        val inflater = LayoutInflater.from(parent.context)
        return if (viewType == VIEW_GRID) {
            PaperGridViewHolder(ItemPaperGridBinding.inflate(inflater, parent, false), listener)
        } else {
            PaperListViewHolder(ItemPaperListBinding.inflate(inflater, parent, false), listener)
        }
    }

    // Called every time a row has to show a paper. The holder's class tells which layout it has.
    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        val paper = getItem(position)
        when (holder) {
            is PaperGridViewHolder -> holder.bind(paper)
            is PaperListViewHolder -> holder.bind(paper)
        }
    }

    // Lets ListAdapter compare the old and new lists and redraw only the changed rows
    private object PaperDiffCallback : DiffUtil.ItemCallback<PaperEntity>() {

        // Is it the same paper?
        override fun areItemsTheSame(oldItem: PaperEntity, newItem: PaperEntity): Boolean =
            oldItem.arxivId == newItem.arxivId

        // Did anything in it change? A data class compares all its fields.
        override fun areContentsTheSame(oldItem: PaperEntity, newItem: PaperEntity): Boolean =
            oldItem == newItem
    }

    companion object {
        const val VIEW_LIST = 0
        const val VIEW_GRID = 1
    }
}
