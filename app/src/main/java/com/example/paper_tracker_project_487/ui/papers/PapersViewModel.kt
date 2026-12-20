package com.example.paper_tracker_project_487.ui.papers

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.paper_tracker_project_487.R
import com.example.paper_tracker_project_487.data.local.entity.PaperEntity
import com.example.paper_tracker_project_487.data.model.DateRange
import com.example.paper_tracker_project_487.data.model.ResearchArea
import com.example.paper_tracker_project_487.data.model.ResearchAreaCount
import com.example.paper_tracker_project_487.data.model.SearchFilter
import com.example.paper_tracker_project_487.data.repository.PaperRepository
import com.example.paper_tracker_project_487.util.NetworkMonitor
import com.example.paper_tracker_project_487.worker.SyncScheduler
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import retrofit2.HttpException
import java.io.IOException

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

    // The message (string resource) of the last failed refresh, null when there is no error
    val refreshError = MutableStateFlow<Int?>(null)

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
    // Returns false (and starts nothing) when the phone is offline, so the screen can say it failed.
    fun syncNow(): Boolean {
        if (!NetworkMonitor.isOnline(getApplication())) return false
        SyncScheduler.syncNow(getApplication())
        return true
    }

    fun refresh() {
        if (_isRefreshing.value) return   // a refresh is already running
        _isRefreshing.value = true
        refreshError.value = null
        viewModelScope.launch {
            // The repository switches to Dispatchers.IO, so the main thread never waits
            val result = repository.refresh()
            val error = result.exceptionOrNull()
            if (error != null) refreshError.value = errorMessage(error)
            _isRefreshing.value = false
        }
    }

    // Turns the exception into a text the user understands
    private fun errorMessage(error: Throwable): Int = when (error) {
        is IOException -> R.string.error_no_internet     // no connection or too slow
        is HttpException -> R.string.error_server        // the server answered 4xx or 5xx
        else -> R.string.error_data                      // the JSON is not in our format
    }
}
