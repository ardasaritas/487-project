package com.example.paper_tracker_project_487.ui.papers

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
import androidx.recyclerview.widget.RecyclerView
import com.example.paper_tracker_project_487.data.local.entity.PaperEntity
import com.example.paper_tracker_project_487.databinding.FragmentDiscoverBinding
import com.example.paper_tracker_project_487.ui.details.PaperDetailActivity
import kotlinx.coroutines.launch

// The Discover tab: a list of all papers
class DiscoverFragment : Fragment(), PaperAdapter.PaperClickListener {

    private val viewModel: PapersViewModel by viewModels()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        val binding = FragmentDiscoverBinding.inflate(inflater, container, false)

        val adapter = PaperAdapter(this)
        // Wait for the data before restoring the scroll position after a rotation
        adapter.stateRestorationPolicy =
            RecyclerView.Adapter.StateRestorationPolicy.PREVENT_WHEN_EMPTY
        binding.recyclerPapers.layoutManager = LinearLayoutManager(requireContext())
        binding.recyclerPapers.adapter = adapter

        // Collect only while the screen is visible
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.papers.collect { papers ->
                    binding.progress.isVisible = papers == null
                    binding.tvEmpty.isVisible = papers != null && papers.isEmpty()
                    adapter.submitList(papers)
                }
            }
        }
        return binding.root
    }

    override fun onPaperClick(paper: PaperEntity) {
        startActivity(PaperDetailActivity.newIntent(requireContext(), paper.arxivId))
    }
}
