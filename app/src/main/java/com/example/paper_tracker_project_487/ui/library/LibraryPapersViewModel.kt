package com.example.paper_tracker_project_487.ui.library

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import com.example.paper_tracker_project_487.data.local.entity.PaperEntity
import com.example.paper_tracker_project_487.data.repository.PaperRepository
import com.example.paper_tracker_project_487.ui.common.UiState
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

// SavedStateHandle is filled with the arguments of the fragment
class LibraryPapersViewModel(
    application: Application,
    savedStateHandle: SavedStateHandle
) : AndroidViewModel(application) {

    private val repository = PaperRepository(application)

    // null means the bookmarks, otherwise one collection
    val collectionId: Long? = savedStateHandle[LibraryPapersFragment.ARG_COLLECTION_ID]

    private val source = if (collectionId == null) {
        repository.observeBookmarked()
    } else {
        repository.observeCollectionsWithPapers().map { collections ->
            collections.firstOrNull { it.collection.id == collectionId }
                ?.papers
                ?.sortedByDescending { it.publishedDate }
                .orEmpty()
        }
    }

    val papers: StateFlow<UiState<List<PaperEntity>>> = source
        .map { list -> if (list.isEmpty()) UiState.Empty else UiState.Success(list) }
        .catch { emit(UiState.Error) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), UiState.Loading)
}
