package com.example.paper_tracker_project_487.ui.library

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.os.bundleOf
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.RecyclerView
import com.example.paper_tracker_project_487.R
import com.example.paper_tracker_project_487.databinding.FragmentLibraryPapersBinding
import com.example.paper_tracker_project_487.ui.common.DisplayModeViewModel
import com.example.paper_tracker_project_487.ui.common.PaperActionsViewModel
import com.example.paper_tracker_project_487.ui.common.PaperListActions
import com.example.paper_tracker_project_487.ui.common.UiState
import com.example.paper_tracker_project_487.ui.common.hide
import com.example.paper_tracker_project_487.ui.common.showMessage
import com.example.paper_tracker_project_487.ui.papers.PaperAdapter
import com.example.paper_tracker_project_487.ui.papers.PaperLayout
import kotlinx.coroutines.launch

// The bookmarked papers, or the papers of one collection
class LibraryPapersFragment : Fragment() {

    private val viewModel: LibraryPapersViewModel by viewModels()
    private val actionsViewModel: PaperActionsViewModel by activityViewModels()
    // List or grid. Shared with MainActivity, whose toolbar button changes it.
    private val displayModeViewModel: DisplayModeViewModel by activityViewModels()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        val binding = FragmentLibraryPapersBinding.inflate(inflater, container, false)

        val actions = PaperListActions(this, actionsViewModel)
        val adapter = PaperAdapter(actions)
        adapter.stateRestorationPolicy =
            RecyclerView.Adapter.StateRestorationPolicy.PREVENT_WHEN_EMPTY
        // Start in the saved mode (list or grid), so the screen does not jump after it opens
        PaperLayout.apply(binding.recyclerPapers, adapter, displayModeViewModel.viewMode.value)
        binding.recyclerPapers.adapter = adapter
        actions.attachSwipe(binding.recyclerPapers, adapter)

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                // Same list / grid choice as Discover (FR-08)
                launch {
                    displayModeViewModel.viewMode.collect { mode ->
                        PaperLayout.apply(binding.recyclerPapers, adapter, mode)
                    }
                }
                viewModel.papers.collect { state ->
                    binding.progress.isVisible = state is UiState.Loading
                    when (state) {
                        is UiState.Success -> {
                            adapter.submitList(state.data)
                            binding.stateView.hide()
                        }
                        UiState.Empty -> {
                            adapter.submitList(emptyList())
                            binding.stateView.showMessage(
                                if (viewModel.collectionId == null) R.string.placeholder_library
                                else R.string.collection_papers_empty
                            )
                        }
                        UiState.Error -> binding.stateView.showMessage(R.string.library_error)
                        UiState.Loading -> binding.stateView.hide()
                    }
                }
            }
        }
        return binding.root
    }

    companion object {
        const val ARG_COLLECTION_ID = "collectionId"

        fun forCollection(id: Long) = LibraryPapersFragment().apply {
            arguments = bundleOf(ARG_COLLECTION_ID to id)
        }
    }
}
