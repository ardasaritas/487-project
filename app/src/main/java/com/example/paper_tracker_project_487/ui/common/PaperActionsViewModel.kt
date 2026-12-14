package com.example.paper_tracker_project_487.ui.common

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.paper_tracker_project_487.data.local.entity.CollectionWithPapers
import com.example.paper_tracker_project_487.data.local.entity.PaperEntity
import com.example.paper_tracker_project_487.data.repository.PaperRepository
import com.example.paper_tracker_project_487.util.SoundPlayer
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

// What the user can do with a paper in any list. One object is shared by the whole Activity,
// so the sounds are loaded only once.
class PaperActionsViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = PaperRepository(application)
    private val soundPlayer = SoundPlayer(application)

    fun setBookmarked(arxivId: String, isBookmarked: Boolean) {
        if (isBookmarked) soundPlayer.playBookmarkAdded() else soundPlayer.playBookmarkRemoved()
        viewModelScope.launch { repository.setBookmarked(arxivId, isBookmarked) }
    }

    // previous is the paper as it was before the swipe
    fun undoBookmarkChange(previous: PaperEntity) {
        viewModelScope.launch {
            repository.restoreBookmark(previous.arxivId, previous.isBookmarked, previous.bookmarkedAt)
        }
    }

    fun setRead(arxivId: String, isRead: Boolean) {
        viewModelScope.launch { repository.setRead(arxivId, isRead) }
    }

    // Reads the collections once, for the "Add to collection" dialog
    suspend fun loadCollections(): List<CollectionWithPapers> =
        repository.observeCollectionsWithPapers().first()

    // Puts the paper into the checked collections and takes it out of the others
    fun saveCollections(arxivId: String, ids: LongArray, checked: BooleanArray) {
        viewModelScope.launch {
            for (i in ids.indices) {
                if (checked[i]) repository.addToCollection(arxivId, ids[i])
                else repository.removeFromCollection(arxivId, ids[i])
            }
        }
    }

    override fun onCleared() {
        soundPlayer.release()
    }
}
