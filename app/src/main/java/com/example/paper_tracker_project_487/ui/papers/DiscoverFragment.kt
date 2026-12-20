package com.example.paper_tracker_project_487.ui.papers

import android.os.Bundle
import android.text.format.DateUtils
import android.view.LayoutInflater
import android.view.Menu
import android.view.MenuInflater
import android.view.MenuItem
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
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
import com.example.paper_tracker_project_487.data.model.DateRange
import com.example.paper_tracker_project_487.data.model.ResearchArea
import com.example.paper_tracker_project_487.data.model.ResearchAreaCount
import com.example.paper_tracker_project_487.data.model.SearchFilter
import com.example.paper_tracker_project_487.databinding.DialogFiltersBinding
import com.example.paper_tracker_project_487.databinding.FragmentDiscoverBinding
import com.example.paper_tracker_project_487.databinding.ViewAreaFilterChipBinding
import com.example.paper_tracker_project_487.ui.common.DisplayModeViewModel
import com.example.paper_tracker_project_487.ui.common.PaperActionsViewModel
import com.example.paper_tracker_project_487.ui.common.PaperListActions
import com.example.paper_tracker_project_487.ui.common.hide
import com.example.paper_tracker_project_487.ui.common.showMessage
import com.example.paper_tracker_project_487.util.PaperFormatter
import com.google.android.material.chip.Chip
import com.google.android.material.datepicker.MaterialDatePicker
import com.google.android.material.dialog.MaterialAlertDialogBuilder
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

        // Search and filters (FR-02). Each action changes the filter in the ViewModel,
        // and the list then updates by itself.
        binding.searchInput.doAfterTextChanged { text -> viewModel.setText(text.toString()) }
        binding.btnFilter.setOnClickListener { showFilterDialog() }
        binding.chipActiveArea.setOnCloseIconClickListener { viewModel.setArea(null) }
        binding.chipActiveDate.setOnCloseIconClickListener { viewModel.setDates(null) }
        binding.chipClearAll.setOnClickListener { viewModel.clearFilter() }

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
                        if (noPapers && !refreshing) showEmptyState(binding)
                        else binding.stateView.hide()
                        // Small pull-down spinner while a refresh runs over an existing list
                        binding.swipeRefresh.isRefreshing = refreshing && !noPapers
                        adapter.submitList(papers)
                    }
                }
                // Toolbar toggle (or the Library tab) changed the mode: switch the layout
                launch {
                    displayModeViewModel.viewMode.collect { mode ->
                        PaperLayout.apply(binding.recyclerPapers, adapter, mode)
                    }
                }
                // Search field and chips: show the current filter
                launch {
                    viewModel.filter.collect { filter -> showFilter(binding, filter) }
                }
                // Rebuild the chips when the areas or their counts change (e.g. after a refresh)
                launch {
                    viewModel.areas.collect { areas -> showAreaChips(binding, areas) }
                }
                // "Last updated …": new text when a sync saves a new time, and once a minute
                // so "5 minutes ago" keeps counting while the screen is open
                launch {
                    combine(viewModel.lastSyncedAt, everyMinute()) { syncedAt, now ->
                        PaperFormatter.lastUpdated(requireContext(), syncedAt, now)
                    }.collect { text -> binding.tvLastUpdated.text = text }
                }
                launch {
                    viewModel.refreshError.collect { message ->
                        // With an empty list, showEmptyState() shows the error instead
                        val hasPapers = !viewModel.papers.value.isNullOrEmpty()
                        if (message != null && hasPapers) {
                            Snackbar.make(binding.root, message, Snackbar.LENGTH_LONG)
                                .setAction(R.string.retry) { viewModel.refresh() }
                                .show()
                            viewModel.refreshError.value = null   // show it only once
                        }
                    }
                }
            }
        }
        return binding.root
    }

    // Why is the list empty? Nothing matches the filter, loading failed, or there is no data yet.
    private fun showEmptyState(binding: FragmentDiscoverBinding) {
        if (viewModel.filter.value != SearchFilter()) {
            binding.stateView.showMessage(R.string.search_no_results)
        } else {
            val message = viewModel.refreshError.value ?: R.string.paper_list_empty
            binding.stateView.showMessage(message, onRetry = { viewModel.refresh() })
        }
    }

    // Shows the filter on the screen: search text, active filter chips and the selected area chip
    private fun showFilter(binding: FragmentDiscoverBinding, filter: SearchFilter) {
        // Only when they differ (e.g. after "Clear all"), so the cursor does not jump while typing
        if (binding.searchInput.text.toString() != filter.text) {
            binding.searchInput.setText(filter.text)
        }

        binding.rowActiveFilters.isVisible = filter.area != null || filter.dates != null
        binding.chipActiveArea.isVisible = filter.area != null
        binding.chipActiveDate.isVisible = filter.dates != null
        if (filter.area != null) binding.chipActiveArea.setText(filter.area.label)
        if (filter.dates != null) {
            binding.chipActiveDate.text = PaperFormatter.dateRange(requireContext(), filter.dates)
        }

        // The area can also change in the dialog, so check its chip in the row above the list
        for (chip in binding.chipGroupAreas.children) {
            if (chip.tag == filter.area) (chip as Chip).isChecked = true
        }
    }

    // Dialog with a Spinner for the research area and a button for the dates
    private fun showFilterDialog() {
        val dialogBinding = DialogFiltersBinding.inflate(layoutInflater)
        val filter = viewModel.filter.value
        val areas = viewModel.areas.value.map { it.area }

        // Spinner: "All" first, then the area names. So area number i is at position i + 1.
        val names = listOf(getString(R.string.area_all)) + areas.map { getString(it.label) }
        val spinnerAdapter =
            ArrayAdapter(requireContext(), android.R.layout.simple_spinner_item, names)
        spinnerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        dialogBinding.spinnerArea.adapter = spinnerAdapter
        dialogBinding.spinnerArea.setSelection(areas.indexOf(filter.area) + 1)

        var dates = filter.dates   // changes when the user picks other dates
        if (filter.dates != null) {
            dialogBinding.btnDateRange.text =
                PaperFormatter.dateRange(requireContext(), filter.dates)
        }
        dialogBinding.btnDateRange.setOnClickListener {
            val picker = MaterialDatePicker.Builder.dateRangePicker()
                .setTitleText(R.string.filter_date_title)
                .build()
            picker.addOnPositiveButtonClickListener { days ->
                // First and last day as midnight UTC, the same form as publishedDate in Room
                val chosen = DateRange(days.first, days.second)
                dates = chosen
                dialogBinding.btnDateRange.text = PaperFormatter.dateRange(requireContext(), chosen)
            }
            picker.show(childFragmentManager, "datePicker")
        }

        MaterialAlertDialogBuilder(requireContext())
            .setTitle(R.string.filter_title)
            .setView(dialogBinding.root)
            .setPositiveButton(R.string.filter_apply) { _, _ ->
                val position = dialogBinding.spinnerArea.selectedItemPosition
                viewModel.setArea(if (position <= 0) null else areas[position - 1])
                viewModel.setDates(dates)
            }
            .setNegativeButton(R.string.cancel, null)
            .show()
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
                val started = viewModel.syncNow()
                val message = if (started) R.string.sync_now_started else R.string.sync_now_failed
                Snackbar.make(binding.root, message, Snackbar.LENGTH_SHORT).show()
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
        val selected = viewModel.filter.value.area
        if (selected != null && areas.isNotEmpty() && areas.none { it.area == selected }) {
            viewModel.setArea(null)
        }
        val checked = viewModel.filter.value.area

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
        chip.setOnClickListener { viewModel.setArea(area) }
    }
}
