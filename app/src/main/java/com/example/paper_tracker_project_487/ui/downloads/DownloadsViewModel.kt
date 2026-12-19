package com.example.paper_tracker_project_487.ui.downloads

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.paper_tracker_project_487.data.local.entity.PaperEntity
import com.example.paper_tracker_project_487.data.repository.PaperRepository
import kotlinx.coroutines.launch

class DownloadsViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = PaperRepository(application)

    // Room sends the list again after every change, so a deleted paper disappears by itself
    val papers = repository.observeDownloaded()

    fun deletePdf(paper: PaperEntity) {
        viewModelScope.launch { repository.deletePdf(paper) }
    }
}
