package com.example.paper_tracker_project_487.ui.details

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import com.example.paper_tracker_project_487.data.local.entity.PaperEntity
import com.example.paper_tracker_project_487.data.repository.PaperRepository
import com.example.paper_tracker_project_487.util.SoundPlayer
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.shareIn
import kotlinx.coroutines.launch

enum class DownloadStatus { IDLE, DOWNLOADING, FAILED }

// SavedStateHandle is filled with the Intent extras of the Activity
class PaperDetailViewModel(
    application: Application,
    savedStateHandle: SavedStateHandle
) : AndroidViewModel(application) {

    private val repository = PaperRepository(application)
    private val soundPlayer = SoundPlayer(application)
    private val arxivId: String =
        savedStateHandle.get<String>(PaperDetailActivity.EXTRA_ARXIV_ID).orEmpty()

    // Sends the paper again after every change in the database.
    // It sends nothing until Room answers, and null if there is no such paper.
    val paper: SharedFlow<PaperEntity?> = repository.getById(arxivId)
        .shareIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), replay = 1)

    fun setBookmarked(isBookmarked: Boolean) {
        if (isBookmarked) soundPlayer.playBookmarkAdded() else soundPlayer.playBookmarkRemoved()
        viewModelScope.launch { repository.setBookmarked(arxivId, isBookmarked) }
    }

    fun setRead(isRead: Boolean) {
        viewModelScope.launch { repository.setRead(arxivId, isRead) }
    }

    // What the Download button shows
    val downloadStatus = MutableStateFlow(DownloadStatus.IDLE)

    fun downloadPdf(paper: PaperEntity) {
        downloadStatus.value = DownloadStatus.DOWNLOADING
        viewModelScope.launch {
            val saved = repository.downloadPdf(paper)
            downloadStatus.value = if (saved) DownloadStatus.IDLE else DownloadStatus.FAILED
        }
    }

    fun deletePdf(paper: PaperEntity) {
        viewModelScope.launch { repository.deletePdf(paper) }
    }

    override fun onCleared() {
        soundPlayer.release()
    }
}
