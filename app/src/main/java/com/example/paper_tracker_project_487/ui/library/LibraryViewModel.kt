package com.example.paper_tracker_project_487.ui.library

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.paper_tracker_project_487.data.local.entity.CollectionWithPapers
import com.example.paper_tracker_project_487.data.repository.PaperRepository
import com.example.paper_tracker_project_487.ui.common.UiState
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class LibraryViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = PaperRepository(application)

    // Room sends a new list after every change, so the screen updates by itself
    val collections: StateFlow<UiState<List<CollectionWithPapers>>> =
        repository.observeCollectionsWithPapers()
            .map { list -> if (list.isEmpty()) UiState.Empty else UiState.Success(list) }
            .catch { emit(UiState.Error) }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), UiState.Loading)

    fun createCollection(name: String) {
        viewModelScope.launch { repository.createCollection(name) }
    }

    fun renameCollection(id: Long, name: String) {
        viewModelScope.launch { repository.renameCollection(id, name) }
    }

    fun deleteCollection(id: Long) {
        viewModelScope.launch { repository.deleteCollection(id) }
    }
}
