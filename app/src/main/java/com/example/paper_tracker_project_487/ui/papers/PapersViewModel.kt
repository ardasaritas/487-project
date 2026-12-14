package com.example.paper_tracker_project_487.ui.papers

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.paper_tracker_project_487.data.local.entity.PaperEntity
import com.example.paper_tracker_project_487.data.repository.PaperRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn

class PapersViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = PaperRepository(application)

    // All papers, newest first. null means Room has not answered yet (loading).
    // WhileSubscribed keeps the query alive for 5 seconds, long enough for a rotation.
    val papers: StateFlow<List<PaperEntity>?> = repository.observeAll()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)
}
