package com.example.paper_tracker_project_487.ui.library

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.commit
import com.example.paper_tracker_project_487.R
import com.example.paper_tracker_project_487.databinding.FragmentLibraryBinding
import com.google.android.material.tabs.TabLayout

// Library tab: two sub-tabs, Bookmarks and Collections
class LibraryFragment : Fragment() {

    private var _binding: FragmentLibraryBinding? = null
    private val binding get() = checkNotNull(_binding)

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentLibraryBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        // Select the saved tab before the listener is added, so this does not replace the fragment
        val selected = savedInstanceState?.getInt(KEY_TAB) ?: 0
        binding.tabs.getTabAt(selected)?.select()

        binding.tabs.addOnTabSelectedListener(object : TabLayout.OnTabSelectedListener {
            override fun onTabSelected(tab: TabLayout.Tab) = showTab(tab.position)
            override fun onTabUnselected(tab: TabLayout.Tab) = Unit
            override fun onTabReselected(tab: TabLayout.Tab) = Unit
        })

        // After a rotation the child fragment is restored by itself
        if (savedInstanceState == null) showTab(selected)
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        _binding?.let { outState.putInt(KEY_TAB, it.tabs.selectedTabPosition) }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    private fun showTab(position: Int) {
        val fragment = if (position == 0) LibraryPapersFragment() else CollectionsFragment()
        childFragmentManager.commit { replace(R.id.libraryContainer, fragment) }
    }

    private companion object {
        const val KEY_TAB = "selected_tab"
    }
}
