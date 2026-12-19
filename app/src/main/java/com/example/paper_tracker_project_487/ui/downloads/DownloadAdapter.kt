package com.example.paper_tracker_project_487.ui.downloads

import android.text.format.Formatter
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.paper_tracker_project_487.data.local.entity.PaperEntity
import com.example.paper_tracker_project_487.databinding.ItemDownloadBinding
import com.example.paper_tracker_project_487.util.PaperFormatter
import java.io.File

// Rows of the Downloads tab: title, authors, file size and a delete button
class DownloadAdapter(
    private val listener: DownloadClickListener
) : RecyclerView.Adapter<DownloadAdapter.DownloadViewHolder>() {

    // The fragment decides what happens on a click
    interface DownloadClickListener {
        fun onOpenClick(paper: PaperEntity)
        fun onDeleteClick(paper: PaperEntity)
    }

    class DownloadViewHolder(val binding: ItemDownloadBinding) : RecyclerView.ViewHolder(binding.root)

    private var papers: List<PaperEntity> = emptyList()

    fun setData(newPapers: List<PaperEntity>) {
        papers = newPapers
        notifyDataSetChanged()
    }

    override fun getItemCount(): Int = papers.size

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): DownloadViewHolder {
        val inflater = LayoutInflater.from(parent.context)
        return DownloadViewHolder(ItemDownloadBinding.inflate(inflater, parent, false))
    }

    override fun onBindViewHolder(holder: DownloadViewHolder, position: Int) {
        val paper = papers[position]
        val binding = holder.binding
        val context = binding.root.context

        binding.tvTitle.text = paper.title
        binding.tvAuthors.text = PaperFormatter.shortAuthors(context, paper.authors)
        // Turns the number of bytes into text such as "1.2 MB"
        val size = File(paper.localPdfPath.orEmpty()).length()
        binding.tvFileSize.text = Formatter.formatShortFileSize(context, size)

        binding.root.setOnClickListener { listener.onOpenClick(paper) }
        binding.btnDelete.setOnClickListener { listener.onDeleteClick(paper) }
    }
}
