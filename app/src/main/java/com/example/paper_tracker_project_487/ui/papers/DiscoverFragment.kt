package com.example.paper_tracker_project_487.ui.papers

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.paper_tracker_project_487.R
import com.example.paper_tracker_project_487.databinding.FragmentDiscoverBinding
import com.example.paper_tracker_project_487.ui.common.PaperActionsViewModel
import com.example.paper_tracker_project_487.ui.common.PaperListActions
import com.google.android.material.snackbar.Snackbar
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch

// The Discover tab: a list of all papers
class DiscoverFragment : Fragment() {

    // activityViewModels: the ViewModel lives as long as MainActivity, so switching tabs
    // does not start a new download each time
    private val viewModel: PapersViewModel by activityViewModels()
    private val actionsViewModel: PaperActionsViewModel by activityViewModels()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        val binding = FragmentDiscoverBinding.inflate(inflater, container, false)

        val actions = PaperListActions(this, actionsViewModel)
        val adapter = PaperAdapter(actions)
        // Wait for the data before restoring the scroll position after a rotation
        adapter.stateRestorationPolicy =
            RecyclerView.Adapter.StateRestorationPolicy.PREVENT_WHEN_EMPTY
        binding.recyclerPapers.layoutManager = LinearLayoutManager(requireContext())
        binding.recyclerPapers.adapter = adapter
        actions.attachSwipe(binding.recyclerPapers, adapter)

        // Pull to refresh: download the list again
        binding.swipeRefresh.setOnRefreshListener { viewModel.refresh() }

        // Collect only while the screen is visible
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                // combine runs again when either the papers or the refresh state changes
                launch {
                    combine(viewModel.papers, viewModel.isRefreshing) { papers, refreshing ->
                        papers to refreshing
                    }.collect { (papers, refreshing) ->
                        val noPapers = papers != null && papers.isEmpty()
                        // Big spinner only when there is nothing to show yet
                        binding.progress.isVisible = papers == null || (noPapers && refreshing)
                        binding.tvEmpty.isVisible = noPapers && !refreshing
                        // Small pull-down spinner while a refresh runs over an existing list
                        binding.swipeRefresh.isRefreshing = refreshing && !noPapers
                        adapter.submitList(papers)
                    }
                }
                launch {
                    viewModel.refreshFailed.collect {
                        Snackbar.make(binding.root, R.string.refresh_failed, Snackbar.LENGTH_LONG)
                            .setAction(R.string.retry) { viewModel.refresh() }
                            .show()
                    }
                }
            }
        }
        return binding.root
    }
}
