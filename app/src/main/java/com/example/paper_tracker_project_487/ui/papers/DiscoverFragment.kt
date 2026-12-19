package com.example.paper_tracker_project_487.ui.papers

import android.os.Bundle
import android.text.format.DateUtils
import android.view.LayoutInflater
import android.view.Menu
import android.view.MenuInflater
import android.view.MenuItem
import android.view.View
import android.view.ViewGroup
import androidx.core.view.MenuProvider
import androidx.core.view.children
import androidx.core.view.isVisible
import androidx.core.widget.doAfterTextChanged
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.RecyclerView
import com.example.paper_tracker_project_487.BuildConfig
import com.example.paper_tracker_project_487.MainActivity
import com.example.paper_tracker_project_487.R
import com.example.paper_tracker_project_487.data.local.entity.PaperEntity
import com.example.paper_tracker_project_487.data.model.DateRange
import com.example.paper_tracker_project_487.data.model.ResearchArea
import com.example.paper_tracker_project_487.data.model.ResearchAreaCount
import com.example.paper_tracker_project_487.databinding.FragmentDiscoverBinding
import com.example.paper_tracker_project_487.databinding.ViewAreaFilterChipBinding
import com.example.paper_tracker_project_487.ui.common.DisplayModeViewModel
import com.example.paper_tracker_project_487.ui.common.PaperActionsViewModel
import com.example.paper_tracker_project_487.ui.common.PaperListActions
import com.example.paper_tracker_project_487.ui.search.FilterBottomSheet
import com.example.paper_tracker_project_487.util.PaperFormatter
import com.google.android.material.chip.Chip
import com.google.android.material.snackbar.Snackbar
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.launch

// The Discover tab: a list of all papers
class DiscoverFragment : Fragment() {

    // activityViewModels: the ViewModel lives as long as MainActivity, so switching tabs
    // does not start a new download each time
    private val viewModel: PapersViewModel by activityViewModels()
    private val actionsViewModel: PaperActionsViewModel by activityViewModels()
    // List or grid. Shared with MainActivity, whose toolbar button changes it.
    private val displayModeViewModel: DisplayModeViewModel by activityViewModels()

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
        // Start in the saved mode (list or grid), so the screen does not jump after it opens
        PaperLayout.apply(binding.recyclerPapers, adapter, displayModeViewModel.viewMode.value)
        binding.recyclerPapers.adapter = adapter
        actions.attachSwipe(binding.recyclerPapers, adapter)

        // Pull to refresh: download the list again
        binding.swipeRefresh.setOnRefreshListener { viewModel.refresh() }

        addToolbarActions(binding)
        addSearchAndFilters(binding)

        // Collect only while the screen is visible
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                // combine runs again when the papers, the refresh state or the filters change
                launch {
                    combine(
                        viewModel.papers, viewModel.isRefreshing, viewModel.isFiltered
                    ) { papers, refreshing, filtered ->
                        Triple(papers, refreshing, filtered)
                    }.collect { (papers, refreshing, filtered) ->
                        showPapers(binding, adapter, papers, refreshing, filtered)
                    }
                }
                // Active filters as chips, and the search text (changed by "Clear all")
                launch {
                    combine(viewModel.selectedArea, viewModel.dateRange) { area, dates ->
                        area to dates
                    }.collect { (area, dates) -> showActiveFilters(binding, area, dates) }
                }
                launch { viewModel.query.collect { text -> showQuery(binding, text) } }
                // Toolbar toggle (or the Library tab) changed the mode: switch the layout
                launch {
                    displayModeViewModel.viewMode.collect { mode ->
                        PaperLayout.apply(binding.recyclerPapers, adapter, mode)
                    }
                }
                // Rebuild the chips when the areas or their counts change (e.g. after a refresh)
                launch {
                    viewModel.areas.collect { areas -> showAreaChips(binding, areas) }
                }
                // The area can also change in the filter sheet or with "Clear all"
                launch {
                    viewModel.selectedArea.collect { area -> checkAreaChip(binding, area) }
                }
                // "Last updated …": new text when a sync saves a new time, and once a minute
                // so "5 minutes ago" keeps counting while the screen is open
                launch {
                    combine(viewModel.lastSyncedAt, everyMinute()) { syncedAt, now ->
                        PaperFormatter.lastUpdated(requireContext(), syncedAt, now)
                    }.collect { text -> binding.tvLastUpdated.text = text }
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

    // The search field, the filter button and the chips of the active filters (FR-02).
    // They only tell the ViewModel what changed; the list updates through the papers Flow.
    private fun addSearchAndFilters(binding: FragmentDiscoverBinding) {
        binding.searchInput.doAfterTextChanged { text -> viewModel.setQuery(text.toString()) }
        binding.btnFilter.setOnClickListener {
            // A fast double tap must not open two sheets
            if (childFragmentManager.findFragmentByTag(FilterBottomSheet.TAG) == null) {
                FilterBottomSheet().show(childFragmentManager, FilterBottomSheet.TAG)
            }
        }
        binding.chipActiveArea.setOnCloseIconClickListener { viewModel.selectArea(null) }
        binding.chipActiveDate.setOnCloseIconClickListener { viewModel.setDateRange(null) }
        binding.chipClearAll.setOnClickListener { viewModel.clearFilters() }
    }

    // Shows the list, the big spinner or the empty message
    private fun showPapers(
        binding: FragmentDiscoverBinding,
        adapter: PaperAdapter,
        papers: List<PaperEntity>?,
        refreshing: Boolean,
        filtered: Boolean
    ) {
        val noPapers = papers != null && papers.isEmpty()
        // Big spinner only when there is nothing to show yet
        val firstLoad = papers == null || (noPapers && refreshing && !filtered)
        binding.progress.isVisible = firstLoad
        binding.tvEmpty.isVisible = noPapers && !firstLoad
        binding.tvEmpty.setText(if (filtered) R.string.search_no_results else R.string.paper_list_empty)
        // Small pull-down spinner while a refresh runs over an existing list
        binding.swipeRefresh.isRefreshing = refreshing && !firstLoad
        adapter.submitList(papers)
    }

    // One closable chip per active filter. The row is hidden when there is none.
    private fun showActiveFilters(
        binding: FragmentDiscoverBinding,
        area: ResearchArea?,
        dates: DateRange?
    ) {
        binding.rowActiveFilters.isVisible = area != null || dates != null
        binding.chipActiveArea.isVisible = area != null
        if (area != null) binding.chipActiveArea.setText(area.label)
        binding.chipActiveDate.isVisible = dates != null
        if (dates != null) {
            binding.chipActiveDate.text = PaperFormatter.dateRange(requireContext(), dates)
        }
    }

    // Puts the ViewModel's text into the field, e.g. after "Clear all" or coming back to this tab.
    // While typing both are already equal, so the cursor does not move.
    private fun showQuery(binding: FragmentDiscoverBinding, text: String) {
        if (binding.searchInput.text.toString() == text) return
        binding.searchInput.setText(text)
        binding.searchInput.setSelection(text.length)
    }

    // Adds the Discover actions to the shared toolbar in MainActivity. Passing viewLifecycleOwner
    // removes them again when the user switches to another tab.
    private fun addToolbarActions(binding: FragmentDiscoverBinding) {
        val toolbar = (requireActivity() as MainActivity).binding.toolbar
        toolbar.addMenuProvider(object : MenuProvider {
            override fun onCreateMenu(menu: Menu, menuInflater: MenuInflater) {
                menuInflater.inflate(R.menu.discover_actions, menu)
                // "Sync now" is a demo / testing tool, so only debug builds show it
                menu.findItem(R.id.actionSyncNow).isVisible = BuildConfig.DEBUG
            }

            override fun onMenuItemSelected(menuItem: MenuItem): Boolean {
                if (menuItem.itemId != R.id.actionSyncNow) return false
                viewModel.syncNow()
                Snackbar.make(binding.root, R.string.sync_now_started, Snackbar.LENGTH_SHORT).show()
                return true
            }
        }, viewLifecycleOwner, Lifecycle.State.RESUMED)
    }

    // Emits the current time now and then once a minute, while it is collected
    private fun everyMinute(): Flow<Long> = flow {
        while (true) {
            emit(System.currentTimeMillis())
            delay(DateUtils.MINUTE_IN_MILLIS)
        }
    }

    // One chip per research area, plus "All" first. A chip only tells the ViewModel what was
    // tapped; the list then updates through the papers Flow.
    private fun showAreaChips(binding: FragmentDiscoverBinding, areas: List<ResearchAreaCount>) {
        // If the selected area has no papers any more (after a refresh), go back to "All"
        val selected = viewModel.selectedArea.value
        if (selected != null && areas.isNotEmpty() && areas.none { it.area == selected }) {
            viewModel.selectArea(null)
        }
        val checked = viewModel.selectedArea.value

        binding.chipGroupAreas.removeAllViews()
        val total = areas.sumOf { it.paperCount }
        addAreaChip(binding, getString(R.string.area_all), total, area = null, isChecked = checked == null)
        for (item in areas) {
            addAreaChip(
                binding, getString(item.area.label), item.paperCount,
                area = item.area, isChecked = item.area == checked
            )
        }
    }

    // Checks the chip of this area. The ChipGroup unchecks the old one (singleSelection).
    private fun checkAreaChip(binding: FragmentDiscoverBinding, area: ResearchArea?) {
        for (chip in binding.chipGroupAreas.children) {
            if (chip.tag == area) (chip as Chip).isChecked = true
        }
    }

    private fun addAreaChip(
        binding: FragmentDiscoverBinding,
        name: String,
        count: Int,
        area: ResearchArea?,
        isChecked: Boolean
    ) {
        val chip = ViewAreaFilterChipBinding.inflate(layoutInflater, binding.chipGroupAreas, false).root
        chip.text = getString(R.string.area_chip_label, name, count)
        chip.tag = area   // remembers which area this chip stands for (null = "All")
        // Add first, then check: the ChipGroup then unchecks the others (singleSelection)
        binding.chipGroupAreas.addView(chip)
        chip.isChecked = isChecked
        chip.setOnClickListener { viewModel.selectArea(area) }
    }
}
