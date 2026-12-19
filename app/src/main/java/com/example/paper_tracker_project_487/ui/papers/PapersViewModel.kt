package com.example.paper_tracker_project_487.ui.papers

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.paper_tracker_project_487.data.local.entity.PaperEntity
import com.example.paper_tracker_project_487.data.model.DateRange
import com.example.paper_tracker_project_487.data.model.ResearchArea
import com.example.paper_tracker_project_487.data.model.ResearchAreaCount
import com.example.paper_tracker_project_487.data.model.SearchFilter
import com.example.paper_tracker_project_487.data.repository.PaperRepository
import com.example.paper_tracker_project_487.worker.SyncScheduler
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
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

    // What the user searches for. The ViewModel survives a rotation, so the filter stays.
    val filter = MutableStateFlow(SearchFilter())

    // Papers that match the filter, newest first. null means Room has not answered yet (loading).
    // flatMapLatest: when the filter changes, stop the old Room query and start the new one.
    // WhileSubscribed keeps the query alive for 5 seconds, long enough for a rotation.
    @OptIn(ExperimentalCoroutinesApi::class)
    val papers: StateFlow<List<PaperEntity>?> = filter
        .flatMapLatest { filter ->
            // The arXiv codes of the selected area, or null for "All"
            val codes = areas.value.firstOrNull { it.area == filter.area }?.codes
            repository.search(filter.text, codes, filter.dates)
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

    // copy() keeps the other values of the filter and changes only the one given.
    // A new value in "filter" starts a new search.
    fun setText(text: String) {
        filter.value = filter.value.copy(text = text)
    }

    fun setArea(area: ResearchArea?) {   // null selects "All"
        filter.value = filter.value.copy(area = area)
    }

    fun setDates(dates: DateRange?) {   // null means any date
        filter.value = filter.value.copy(dates = dates)
    }

    fun clearFilter() {
        filter.value = SearchFilter()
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
