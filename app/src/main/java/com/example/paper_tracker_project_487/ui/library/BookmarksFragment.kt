package com.example.paper_tracker_project_487.ui.library

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.example.paper_tracker_project_487.databinding.FragmentBookmarksBinding

// Placeholder: the bookmarked papers are listed here once PaperAdapter exists (#4)
class BookmarksFragment : Fragment() {

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        return FragmentBookmarksBinding.inflate(inflater, container, false).root
    }
}
