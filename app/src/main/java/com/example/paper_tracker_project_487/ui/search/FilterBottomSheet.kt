package com.example.paper_tracker_project_487.ui.search

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.util.Pair
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.example.paper_tracker_project_487.R
import com.example.paper_tracker_project_487.data.model.DateRange
import com.example.paper_tracker_project_487.data.model.ResearchArea
import com.example.paper_tracker_project_487.databinding.BottomSheetFiltersBinding
import com.example.paper_tracker_project_487.databinding.ViewAreaFilterChipBinding
import com.example.paper_tracker_project_487.ui.papers.PapersViewModel
import com.example.paper_tracker_project_487.util.PaperFormatter
import com.google.android.material.bottomsheet.BottomSheetBehavior
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.google.android.material.datepicker.CalendarConstraints
import com.google.android.material.datepicker.DateValidatorPointBackward
import com.google.android.material.datepicker.MaterialDatePicker
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch

// The filter sheet of Discover: research area and publication date (FR-02).
// It uses the same PapersViewModel as DiscoverFragment, so a choice filters the list right away.
class FilterBottomSheet : BottomSheetDialogFragment() {

    private val viewModel: PapersViewModel by activityViewModels()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        val binding = BottomSheetFiltersBinding.inflate(inflater, container, false)

        binding.btnDateRange.setOnClickListener { showDatePicker() }
        binding.btnClearFilters.setOnClickListener { viewModel.clearFilters() }
        binding.btnDone.setOnClickListener { dismiss() }
        reconnectDatePicker()

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                // Draw the area chips again when the areas or the selected one change
                launch {
                    combine(viewModel.areas, viewModel.selectedArea) { areas, selected ->
                        areas to selected
                    }.collect { (areas, selected) ->
                        binding.chipGroupFilterAreas.removeAllViews()
                        addAreaChip(binding, getString(R.string.area_all), null, selected == null)
                        for (item in areas) {
                            val label = getString(
                                R.string.area_chip_label, getString(item.area.label), item.paperCount
                            )
                            addAreaChip(binding, label, item.area, item.area == selected)
                        }
                    }
                }
                launch {
                    viewModel.dateRange.collect { range ->
                        binding.btnDateRange.text =
                            if (range == null) getString(R.string.filter_any_date)
                            else PaperFormatter.dateRange(requireContext(), range)
                    }
                }
            }
        }
        return binding.root
    }

    // Open the sheet at full height: in landscape it would otherwise show only its top part
    override fun onStart() {
        super.onStart()
        (dialog as? BottomSheetDialog)?.behavior?.state = BottomSheetBehavior.STATE_EXPANDED
    }

    private fun addAreaChip(
        binding: BottomSheetFiltersBinding,
        label: String,
        area: ResearchArea?,
        isChecked: Boolean
    ) {
        val group = binding.chipGroupFilterAreas
        val chip = ViewAreaFilterChipBinding.inflate(layoutInflater, group, false).root
        chip.text = label
        // Add first, then check: the ChipGroup then unchecks the others (singleSelection)
        group.addView(chip)
        chip.isChecked = isChecked
        chip.setOnClickListener { viewModel.selectArea(area) }
    }

    private fun showDatePicker() {
        // A paper cannot be published in the future, so later days are disabled
        val constraints = CalendarConstraints.Builder()
            .setEnd(MaterialDatePicker.todayInUtcMilliseconds())
            .setValidator(DateValidatorPointBackward.now())
            .build()
        val builder = MaterialDatePicker.Builder.dateRangePicker()
            .setTitleText(R.string.filter_date_title)
            .setCalendarConstraints(constraints)
        // Start from the range that is already chosen
        viewModel.dateRange.value?.let { builder.setSelection(Pair(it.from, it.to)) }

        val picker = builder.build()
        listenTo(picker)
        picker.show(childFragmentManager, DATE_PICKER_TAG)
    }

    private fun listenTo(picker: MaterialDatePicker<Pair<Long, Long>>) {
        // The picker returns the first and last day as midnight UTC, like publishedDate in Room
        picker.addOnPositiveButtonClickListener { days ->
            viewModel.setDateRange(DateRange(days.first, days.second))
        }
    }

    // After a rotation Android reopens the date picker, but without its listener. Add it again.
    @Suppress("UNCHECKED_CAST")
    private fun reconnectDatePicker() {
        val picker = childFragmentManager.findFragmentByTag(DATE_PICKER_TAG)
        if (picker != null) listenTo(picker as MaterialDatePicker<Pair<Long, Long>>)
    }

    companion object {
        const val TAG = "FilterBottomSheet"
        private const val DATE_PICKER_TAG = "DateRangePicker"
    }
}
