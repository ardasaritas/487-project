package com.example.paper_tracker_project_487.ui.common

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.paper_tracker_project_487.data.model.ViewMode
import com.example.paper_tracker_project_487.data.repository.PaperRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn

// The list / grid choice, shared by MainActivity (toolbar button) and the paper lists.
// Fragments get the Activity's instance with activityViewModels().
class DisplayModeViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = PaperRepository(application)

    // The saved mode is the first value, so the screen opens straight in the right layout.
    // Eagerly: always up to date, so toggle() reads the real current mode.
    val viewMode: StateFlow<ViewMode> = repository.observeViewMode()
        .stateIn(viewModelScope, SharingStarted.Eagerly, repository.getViewMode())

    fun toggle() {
        repository.setViewMode(viewMode.value.toggled())
    }
}
