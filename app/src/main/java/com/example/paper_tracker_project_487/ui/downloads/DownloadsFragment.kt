package com.example.paper_tracker_project_487.ui.downloads

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.example.paper_tracker_project_487.databinding.FragmentDownloadsBinding

// Placeholder screen for the Downloads tab
class DownloadsFragment : Fragment() {

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        val binding = FragmentDownloadsBinding.inflate(inflater, container, false)
        return binding.root
    }
}
