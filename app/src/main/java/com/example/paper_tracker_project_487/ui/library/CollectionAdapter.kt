package com.example.paper_tracker_project_487.ui.library

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.paper_tracker_project_487.R
import com.example.paper_tracker_project_487.data.local.entity.CollectionWithPapers
import com.example.paper_tracker_project_487.databinding.ItemCollectionBinding

class CollectionAdapter(
    private val onClick: (item: CollectionWithPapers) -> Unit,
    private val onMoreClick: (anchor: View, item: CollectionWithPapers) -> Unit
) : ListAdapter<CollectionWithPapers, CollectionAdapter.CollectionViewHolder>(Diff) {

    class CollectionViewHolder(val binding: ItemCollectionBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CollectionViewHolder {
        val inflater = LayoutInflater.from(parent.context)
        return CollectionViewHolder(ItemCollectionBinding.inflate(inflater, parent, false))
    }

    override fun onBindViewHolder(holder: CollectionViewHolder, position: Int) {
        val item = getItem(position)
        val count = item.papers.size
        with(holder.binding) {
            collectionName.text = item.collection.name
            paperCount.text = root.resources.getQuantityString(R.plurals.paper_count, count, count)
            root.setOnClickListener { onClick(item) }
            moreButton.setOnClickListener { onMoreClick(it, item) }
        }
    }

    // DiffUtil compares the old and new list, so only changed rows are drawn again
    private object Diff : DiffUtil.ItemCallback<CollectionWithPapers>() {
        override fun areItemsTheSame(oldItem: CollectionWithPapers, newItem: CollectionWithPapers) =
            oldItem.collection.id == newItem.collection.id

        override fun areContentsTheSame(oldItem: CollectionWithPapers, newItem: CollectionWithPapers) =
            oldItem == newItem
    }
}
