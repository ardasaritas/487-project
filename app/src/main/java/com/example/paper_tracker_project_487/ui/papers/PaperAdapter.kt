package com.example.paper_tracker_project_487.ui.papers

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import com.example.paper_tracker_project_487.data.local.entity.PaperEntity
import com.example.paper_tracker_project_487.databinding.ItemPaperListBinding

// Shows papers in a RecyclerView. It does not know which screen uses it,
// so the Library tab can use it too. Give it data with submitList().
class PaperAdapter(
    private val listener: PaperClickListener
) : ListAdapter<PaperEntity, PaperViewHolder>(PaperDiffCallback) {

    interface PaperClickListener {
        fun onPaperClick(paper: PaperEntity)
        fun onPaperOptionsClick(anchor: View, paper: PaperEntity)
    }

    // Called only when a new row view is needed
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PaperViewHolder {
        val binding = ItemPaperListBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return PaperViewHolder(binding, listener)
    }

    // Called every time a row has to show a paper
    override fun onBindViewHolder(holder: PaperViewHolder, position: Int) {
        holder.bind(getItem(position))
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
}
