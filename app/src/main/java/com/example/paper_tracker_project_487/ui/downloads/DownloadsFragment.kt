package com.example.paper_tracker_project_487.ui.downloads

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.paper_tracker_project_487.R
import com.example.paper_tracker_project_487.data.local.entity.PaperEntity
import com.example.paper_tracker_project_487.databinding.FragmentDownloadsBinding
import com.example.paper_tracker_project_487.ui.common.hide
import com.example.paper_tracker_project_487.ui.common.showMessage
import com.example.paper_tracker_project_487.ui.reader.PdfReaderActivity
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.snackbar.Snackbar
import kotlinx.coroutines.launch
import java.io.File

// The Downloads tab: PDFs that can be read without internet (FR-07)
class DownloadsFragment : Fragment(), DownloadAdapter.DownloadClickListener {

    private val viewModel: DownloadsViewModel by viewModels()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        val binding = FragmentDownloadsBinding.inflate(inflater, container, false)

        val adapter = DownloadAdapter(this)
        binding.recyclerDownloads.layoutManager = LinearLayoutManager(requireContext())
        binding.recyclerDownloads.adapter = adapter

        // Collect only while the screen is visible
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.papers.collect { papers ->
                    adapter.setData(papers)
                    binding.progress.isVisible = false
                    if (papers.isEmpty()) binding.stateView.showMessage(R.string.placeholder_downloads)
                    else binding.stateView.hide()
                }
            }
        }
        return binding.root
    }

    override fun onOpenClick(paper: PaperEntity) {
        val path = paper.localPdfPath.orEmpty()
        if (File(path).exists()) {
            startActivity(PdfReaderActivity.newIntent(requireContext(), paper.title, path))
        } else {
            // The file was removed outside the app: take the paper off the list
            viewModel.deletePdf(paper)
            Snackbar.make(requireView(), R.string.pdf_missing, Snackbar.LENGTH_LONG).show()
        }
    }

    override fun onDeleteClick(paper: PaperEntity) {
        MaterialAlertDialogBuilder(requireContext())
            .setTitle(R.string.pdf_delete_title)
            .setMessage(paper.title)
            .setPositiveButton(R.string.delete) { _, _ -> viewModel.deletePdf(paper) }
            .setNegativeButton(R.string.cancel, null)
            .show()
    }
}
