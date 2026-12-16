package com.example.paper_tracker_project_487.ui.papers

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.paper_tracker_project_487.data.local.entity.PaperEntity
import com.example.paper_tracker_project_487.data.model.ResearchArea
import com.example.paper_tracker_project_487.data.model.ResearchAreaCount
import com.example.paper_tracker_project_487.data.repository.PaperRepository
import com.example.paper_tracker_project_487.worker.SyncScheduler
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

// Shared by the Activity (see DiscoverFragment), so init runs once per app start
// and not every time the user comes back to the Discover tab.
class PapersViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = PaperRepository(application)

    // Research areas with paper counts, for the chip row above the list
    val areas: StateFlow<List<ResearchAreaCount>> = repository.observeResearchAreas()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    // The selected chip. null means "All". The ViewModel survives a rotation,
    // so the same chip is still selected afterwards.
    private val _selectedArea = MutableStateFlow<ResearchArea?>(null)
    val selectedArea: StateFlow<ResearchArea?> = _selectedArea.asStateFlow()

    // Papers of the selected area, newest first. null means Room has not answered yet (loading).
    // flatMapLatest: when the chip changes, stop the old Room query and start the new one.
    // WhileSubscribed keeps the query alive for 5 seconds, long enough for a rotation.
    @OptIn(ExperimentalCoroutinesApi::class)
    val papers: StateFlow<List<PaperEntity>?> =
        combine(_selectedArea, areas) { selected, areas ->
            // The codes of the selected area, or null for "All"
            areas.firstOrNull { it.area == selected }?.codes
        }
            .distinctUntilChanged()   // only restart the query when the codes really change
            .flatMapLatest { codes ->
                if (codes == null) repository.observeAll() else repository.observeByCategories(codes)
            }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    // Time of the last successful sync (pull to refresh or the background worker), null = never
    val lastSyncedAt: StateFlow<Long?> = repository.observeLastSyncedAt()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    // true while a download is running: drives the pull-to-refresh spinner
    private val _isRefreshing = MutableStateFlow(false)
    val isRefreshing: StateFlow<Boolean> = _isRefreshing.asStateFlow()

    // One-time "refresh failed" events. A Channel delivers each event once,
    // so the Snackbar is not shown again after a rotation.
    private val _refreshFailed = Channel<Unit>(Channel.CONFLATED)
    val refreshFailed: Flow<Unit> = _refreshFailed.receiveAsFlow()

    init {
        refresh()   // load fresh papers when the app starts
    }

    // Called when a chip is tapped; null selects "All"
    fun selectArea(area: ResearchArea?) {
        _selectedArea.value = area
    }

    // Debug "Sync now": runs the WorkManager job once instead of refreshing here,
    // so the demo shows the real background worker (Background Task Inspector)
    fun syncNow() {
        SyncScheduler.syncNow(getApplication())
    }

    fun refresh() {
        if (_isRefreshing.value) return   // a refresh is already running
        _isRefreshing.value = true
        viewModelScope.launch {
            // The repository switches to Dispatchers.IO, so the main thread never waits
            val result = repository.refresh()
            _isRefreshing.value = false
            if (result.isFailure) _refreshFailed.send(Unit)
        }
    }
}
