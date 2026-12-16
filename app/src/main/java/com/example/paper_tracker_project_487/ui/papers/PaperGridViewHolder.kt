package com.example.paper_tracker_project_487.ui.papers

import android.graphics.Typeface
import androidx.core.view.isVisible
import androidx.recyclerview.widget.RecyclerView
import com.example.paper_tracker_project_487.R
import com.example.paper_tracker_project_487.data.local.entity.PaperEntity
import com.example.paper_tracker_project_487.data.model.ResearchArea
import com.example.paper_tracker_project_487.databinding.ItemPaperGridBinding
import com.example.paper_tracker_project_487.util.PaperFormatter

// One card of the GRID layout (item_paper_grid.xml). Same data as the list row,
// but smaller: the research area on a colored strip, a 3-line title and only the first author.
class PaperGridViewHolder(
    private val binding: ItemPaperGridBinding,
    private val listener: PaperAdapter.PaperClickListener
) : RecyclerView.ViewHolder(binding.root) {

    // Every view is set on every bind, because a recycled card still shows the old paper
    fun bind(paper: PaperEntity) {
        val context = binding.root.context
        binding.tvArea.setText(ResearchArea.fromCode(paper.primaryCategory).label)
        binding.tvTitle.text = paper.title
        // Unread papers have a bold title, as in the list
        val style = if (paper.isRead) Typeface.NORMAL else Typeface.BOLD
        binding.tvTitle.typeface = Typeface.create(Typeface.DEFAULT, style)
        binding.tvFirstAuthor.text = PaperFormatter.firstAuthor(context, paper.authors)
        binding.tvDate.text = PaperFormatter.date(paper.publishedDate)

        binding.imgBookmark.setImageResource(
            if (paper.isBookmarked) R.drawable.ic_bookmark_filled else R.drawable.ic_bookmark_outline
        )
        binding.imgBookmark.contentDescription = context.getString(
            if (paper.isBookmarked) R.string.paper_bookmarked else R.string.paper_not_bookmarked
        )
        binding.tvRead.isVisible = paper.isRead

        binding.root.setOnClickListener { listener.onPaperClick(paper) }
        // The same ⋮ menu as the list row (#3): mark read / add to collection
        binding.btnOptions.setOnClickListener { listener.onPaperOptionsClick(it, paper) }
    }
}
