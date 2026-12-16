package com.example.paper_tracker_project_487.ui.details

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.net.toUri
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.isVisible
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.example.paper_tracker_project_487.R
import com.example.paper_tracker_project_487.data.local.entity.PaperEntity
import com.example.paper_tracker_project_487.data.model.ResearchArea
import com.example.paper_tracker_project_487.databinding.ActivityPaperDetailBinding
import com.example.paper_tracker_project_487.databinding.ViewCategoryChipBinding
import com.example.paper_tracker_project_487.util.PaperFormatter
import kotlinx.coroutines.launch

// All information about one paper
class PaperDetailActivity : AppCompatActivity() {

    private lateinit var binding: ActivityPaperDetailBinding

    private val viewModel: PaperDetailViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityPaperDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Keep the content away from the status bar, navigation bar and camera cutout
        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
            val bars = insets.getInsets(
                WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.displayCutout()
            )
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom)
            WindowInsetsCompat.CONSUMED
        }

        binding.toolbar.setNavigationOnClickListener { finish() }

        // Collect only while the screen is visible
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.paper.collect { paper -> showPaper(paper) }
            }
        }
    }

    private fun showPaper(paper: PaperEntity?) {
        binding.tvNotFound.isVisible = paper == null
        binding.scrollContent.isVisible = paper != null
        if (paper == null) return

        binding.tvTitle.text = paper.title
        binding.tvAuthors.text = paper.authors.joinToString(", ")
        binding.tvDate.text = PaperFormatter.date(paper.publishedDate)
        binding.tvPdfLink.text = paper.pdfUrl
        binding.tvAbstract.text = paper.abstract
        // Top-level field of the primary category, e.g. "Computer Science"
        binding.tvField.setText(ResearchArea.fromCode(paper.primaryCategory).group.label)
        showCategories(paper.categories)

        binding.btnOpenArxiv.setOnClickListener { openUrl(paper.absUrl) }
        binding.btnOpenPdf.setOnClickListener { openUrl(paper.pdfUrl) }
        binding.btnShare.setOnClickListener { share(paper) }

        // The buttons only write to Room; the new value comes back through the Flow
        binding.btnBookmark.setText(
            if (paper.isBookmarked) R.string.detail_remove_bookmark else R.string.detail_bookmark
        )
        binding.btnBookmark.setIconResource(
            if (paper.isBookmarked) R.drawable.ic_bookmark_filled else R.drawable.ic_bookmark_outline
        )
        binding.btnBookmark.setOnClickListener { viewModel.setBookmarked(!paper.isBookmarked) }

        binding.btnRead.setText(
            if (paper.isRead) R.string.detail_mark_unread else R.string.detail_mark_read
        )
        binding.btnRead.setOnClickListener { viewModel.setRead(!paper.isRead) }
    }

    // Readable research areas instead of arXiv codes. distinct(): two unknown codes
    // would both be "Other", and one "Other" chip is enough.
    private fun showCategories(categories: List<String>) {
        binding.chipGroupCategories.removeAllViews()
        for (area in categories.map { ResearchArea.fromCode(it) }.distinct()) {
            val chip = ViewCategoryChipBinding.inflate(
                layoutInflater, binding.chipGroupCategories, false
            )
            chip.root.setText(area.label)
            binding.chipGroupCategories.addView(chip.root)
        }
    }

    // Implicit intent: Android picks an app that can show the link
    private fun openUrl(url: String) {
        try {
            startActivity(Intent(Intent.ACTION_VIEW, url.toUri()))
        } catch (e: ActivityNotFoundException) {
            Toast.makeText(this, R.string.detail_no_app, Toast.LENGTH_SHORT).show()
        }
    }

    // The chooser lets the user pick where to send the title and link
    private fun share(paper: PaperEntity) {
        val send = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, paper.title)
            putExtra(Intent.EXTRA_TEXT, getString(R.string.detail_share_text, paper.title, paper.absUrl))
        }
        startActivity(Intent.createChooser(send, getString(R.string.detail_share)))
    }

    companion object {
        const val EXTRA_ARXIV_ID = "arxivId"

        // Explicit intent: it names the Activity to start
        fun newIntent(context: Context, arxivId: String): Intent =
            Intent(context, PaperDetailActivity::class.java).putExtra(EXTRA_ARXIV_ID, arxivId)
    }
}
