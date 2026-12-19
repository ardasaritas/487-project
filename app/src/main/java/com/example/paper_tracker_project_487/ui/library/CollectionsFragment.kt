package com.example.paper_tracker_project_487.ui.library

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.widget.PopupMenu
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.paper_tracker_project_487.R
import com.example.paper_tracker_project_487.data.local.entity.CollectionWithPapers
import com.example.paper_tracker_project_487.databinding.FragmentCollectionsBinding
import com.example.paper_tracker_project_487.ui.common.UiState
import com.example.paper_tracker_project_487.ui.common.hide
import com.example.paper_tracker_project_487.ui.common.showMessage
import kotlinx.coroutines.launch

class CollectionsFragment : Fragment() {

    // The view is destroyed before the fragment, so the binding is cleared with it
    private var _binding: FragmentCollectionsBinding? = null
    private val binding get() = checkNotNull(_binding)

    private val viewModel: LibraryViewModel by activityViewModels()

    private val adapter = CollectionAdapter(::openCollection, ::showMenu)

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentCollectionsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        binding.collectionList.layoutManager = LinearLayoutManager(requireContext())
        binding.collectionList.adapter = adapter
        binding.addButton.setOnClickListener {
            CollectionNameDialog.newInstance().show(childFragmentManager, CollectionNameDialog.TAG)
        }

        // Collect only while the screen is visible
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.collections.collect(::render)
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    private fun render(state: UiState<List<CollectionWithPapers>>) {
        binding.loading.isVisible = state is UiState.Loading
        binding.collectionList.isVisible = state is UiState.Success

        when (state) {
            is UiState.Success -> {
                adapter.submitList(state.data)
                binding.stateView.hide()
            }
            UiState.Empty -> {
                adapter.submitList(emptyList())
                binding.stateView.showMessage(R.string.collections_empty)
            }
            UiState.Error -> binding.stateView.showMessage(R.string.collections_error)
            UiState.Loading -> binding.stateView.hide()
        }
    }

    private fun openCollection(item: CollectionWithPapers) {
        val collection = item.collection
        startActivity(CollectionActivity.newIntent(requireContext(), collection.id, collection.name))
    }

    private fun showMenu(anchor: View, item: CollectionWithPapers) {
        val collection = item.collection
        PopupMenu(requireContext(), anchor).apply {
            inflate(R.menu.collection_actions)
            setOnMenuItemClickListener { menuItem ->
                when (menuItem.itemId) {
                    R.id.actionRename -> CollectionNameDialog
                        .newInstance(collection.id, collection.name)
                        .show(childFragmentManager, CollectionNameDialog.TAG)
                    R.id.actionDelete -> DeleteCollectionDialog
                        .newInstance(collection.id, collection.name)
                        .show(childFragmentManager, DeleteCollectionDialog.TAG)
                }
                true
            }
            show()
        }
    }
}
