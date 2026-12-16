package com.example.paper_tracker_project_487.ui.papers

import android.graphics.Typeface
import androidx.core.view.isVisible
import androidx.recyclerview.widget.RecyclerView
import com.example.paper_tracker_project_487.R
import com.example.paper_tracker_project_487.data.local.entity.PaperEntity
import com.example.paper_tracker_project_487.data.model.ResearchArea
import com.example.paper_tracker_project_487.databinding.ItemPaperListBinding
import com.example.paper_tracker_project_487.util.PaperFormatter

// One row of the LIST layout (item_paper_list.xml). Keeps the views of the row,
// so they are looked up once and then reused for other papers.
class PaperListViewHolder(
    private val binding: ItemPaperListBinding,
    private val listener: PaperAdapter.PaperClickListener
) : RecyclerView.ViewHolder(binding.root) {

    // Every view is set on every bind, because a recycled row still shows the old paper
    fun bind(paper: PaperEntity) {
        val context = binding.root.context
        binding.tvTitle.text = paper.title
        // Unread papers have a bold title
        val style = if (paper.isRead) Typeface.NORMAL else Typeface.BOLD
        binding.tvTitle.typeface = Typeface.create(Typeface.DEFAULT, style)
        binding.tvAuthors.text = PaperFormatter.shortAuthors(context, paper.authors)
        binding.tvDate.text = PaperFormatter.date(paper.publishedDate)
        // Readable name instead of the arXiv code, e.g. "Computer Vision" for cs.CV
        binding.chipCategory.setText(ResearchArea.fromCode(paper.primaryCategory).label)

        binding.imgBookmark.setImageResource(
            if (paper.isBookmarked) R.drawable.ic_bookmark_filled else R.drawable.ic_bookmark_outline
        )
        binding.imgBookmark.contentDescription = context.getString(
            if (paper.isBookmarked) R.string.paper_bookmarked else R.string.paper_not_bookmarked
        )
        binding.tvRead.isVisible = paper.isRead

        binding.root.setOnClickListener { listener.onPaperClick(paper) }
        binding.btnOptions.setOnClickListener { listener.onPaperOptionsClick(it, paper) }
    }
}
