package com.example.paper_tracker_project_487.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.paper_tracker_project_487.data.repository.PaperRepository
import kotlinx.coroutines.launch

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = PaperRepository(application)

    // viewModelScope keeps running through a rotation and is cancelled with the screen
    fun seedSamplePapers() {
        viewModelScope.launch {
            repository.seedIfEmpty()
        }
    }
}
