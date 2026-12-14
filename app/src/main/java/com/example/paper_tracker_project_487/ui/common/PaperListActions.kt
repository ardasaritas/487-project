package com.example.paper_tracker_project_487.ui.common

import android.view.View
import androidx.appcompat.widget.PopupMenu
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.ItemTouchHelper
import androidx.recyclerview.widget.RecyclerView
import com.example.paper_tracker_project_487.R
import com.example.paper_tracker_project_487.data.local.entity.PaperEntity
import com.example.paper_tracker_project_487.ui.details.PaperDetailActivity
import com.example.paper_tracker_project_487.ui.papers.PaperAdapter
import com.google.android.material.snackbar.Snackbar
import kotlinx.coroutines.launch

// Click, options menu and swipe for a list of papers. Discover and Library both use it,
// so a paper behaves the same way on every screen.
class PaperListActions(
    private val fragment: Fragment,
    private val viewModel: PaperActionsViewModel
) : PaperAdapter.PaperClickListener {

    override fun onPaperClick(paper: PaperEntity) {
        fragment.startActivity(
            PaperDetailActivity.newIntent(fragment.requireContext(), paper.arxivId)
        )
    }

    override fun onPaperOptionsClick(anchor: View, paper: PaperEntity) {
        PopupMenu(anchor.context, anchor).apply {
            inflate(R.menu.paper_actions)
            menu.findItem(R.id.actionToggleRead).setTitle(
                if (paper.isRead) R.string.detail_mark_unread else R.string.detail_mark_read
            )
            setOnMenuItemClickListener { item ->
                when (item.itemId) {
                    R.id.actionToggleRead -> viewModel.setRead(paper.arxivId, !paper.isRead)
                    R.id.actionAddToCollection -> chooseCollections(anchor, paper)
                }
                true
            }
            show()
        }
    }

    // Swipe right bookmarks, swipe left removes the bookmark
    fun attachSwipe(recyclerView: RecyclerView, adapter: PaperAdapter) {
        lateinit var touchHelper: ItemTouchHelper

        // ItemTouchHelper keeps a swiped row off screen. Attaching it again puts the row back.
        // If the paper no longer belongs in the list, the next list from Room removes it.
        fun swiped(position: Int, bookmark: Boolean) {
            touchHelper.attachToRecyclerView(null)
            touchHelper.attachToRecyclerView(recyclerView)
            adapter.notifyItemChanged(position)
            changeBookmark(recyclerView, adapter.currentList[position], bookmark)
        }

        val callback = SwipeToBookmarkCallback(
            recyclerView.context,
            onBookmark = { position -> swiped(position, true) },
            onRemove = { position -> swiped(position, false) }
        )
        touchHelper = ItemTouchHelper(callback)
        touchHelper.attachToRecyclerView(recyclerView)
    }

    private fun changeBookmark(view: View, paper: PaperEntity, bookmark: Boolean) {
        if (paper.isBookmarked == bookmark) return

        viewModel.setBookmarked(paper.arxivId, bookmark)
        val message = if (bookmark) R.string.bookmark_added else R.string.bookmark_removed
        Snackbar.make(view, message, Snackbar.LENGTH_LONG)
            .setAction(R.string.undo) { viewModel.undoBookmarkChange(paper) }
            .show()
    }

    private fun chooseCollections(anchor: View, paper: PaperEntity) {
        fragment.viewLifecycleOwner.lifecycleScope.launch {
            val collections = viewModel.loadCollections()
            if (collections.isEmpty()) {
                Snackbar.make(anchor, R.string.no_collections_yet, Snackbar.LENGTH_LONG).show()
            } else if (!fragment.childFragmentManager.isStateSaved) {
                AddToCollectionDialog.newInstance(paper.arxivId, collections)
                    .show(fragment.childFragmentManager, AddToCollectionDialog.TAG)
            }
        }
    }
}
