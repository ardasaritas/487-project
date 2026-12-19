package com.example.paper_tracker_project_487.data.repository

import android.content.Context
import com.example.paper_tracker_project_487.data.local.AppDatabase
import com.example.paper_tracker_project_487.data.local.entity.CollectionEntity
import com.example.paper_tracker_project_487.data.local.entity.CollectionWithPapers
import com.example.paper_tracker_project_487.data.local.entity.PaperCollectionCrossRef
import com.example.paper_tracker_project_487.data.local.entity.PaperEntity
import com.example.paper_tracker_project_487.data.local.entity.PaperMetadata
import com.example.paper_tracker_project_487.data.local.likePattern
import com.example.paper_tracker_project_487.data.model.DateRange
import com.example.paper_tracker_project_487.data.model.ResearchArea
import com.example.paper_tracker_project_487.data.model.ResearchAreaCount
import com.example.paper_tracker_project_487.data.model.ViewMode
import com.example.paper_tracker_project_487.data.prefs.DisplayPreferences
import com.example.paper_tracker_project_487.data.prefs.SyncPreferences
import com.example.paper_tracker_project_487.data.remote.ApiConstants
import com.example.paper_tracker_project_487.data.remote.RetrofitClient
import com.example.paper_tracker_project_487.data.remote.dto.toMetadata
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

// The only class the UI talks to. It hides where the data comes from.
class PaperRepository(context: Context) {

    private val appContext = context.applicationContext
    private val database = AppDatabase.getInstance(appContext)
    private val paperDao = database.paperDao()
    private val collectionDao = database.collectionDao()
    private val api = RetrofitClient.api
    private val syncPreferences = SyncPreferences(appContext)
    private val displayPreferences = DisplayPreferences(appContext)

    // Papers
    fun observeAll(): Flow<List<PaperEntity>> = paperDao.observeAll()

    fun observeByCategories(codes: List<String>): Flow<List<PaperEntity>> =
        paperDao.observeByCategories(codes)

    // Search by text (title, abstract, authors), research area and publication date.
    // It only reads Room, so it also works offline. null means "no filter".
    fun search(text: String, codes: List<String>?, dateRange: DateRange?): Flow<List<PaperEntity>> =
        paperDao.search(
            pattern = likePattern(text),
            anyArea = codes == null,
            codes = codes.orEmpty(),
            fromDate = dateRange?.from,
            toDate = dateRange?.to
        )

    // Research areas with their paper counts, biggest first.
    // Codes that map to the same area (only "Other" for now) are added together.
    fun observeResearchAreas(): Flow<List<ResearchAreaCount>> =
        paperDao.observeCategoryCounts().map { counts ->
            counts.groupBy { ResearchArea.fromCode(it.primaryCategory) }
                .map { (area, rows) ->
                    ResearchAreaCount(
                        area = area,
                        codes = rows.map { it.primaryCategory },
                        paperCount = rows.sumOf { it.paperCount }
                    )
                }
                .sortedWith(compareByDescending<ResearchAreaCount> { it.paperCount }.thenBy { it.area.ordinal })
        }

    fun observeBookmarked(): Flow<List<PaperEntity>> = paperDao.observeBookmarked()

    fun getById(arxivId: String): Flow<PaperEntity?> = paperDao.getById(arxivId)

    suspend fun upsertAll(papers: List<PaperMetadata>) = paperDao.upsertAll(papers)

    suspend fun setBookmarked(arxivId: String, isBookmarked: Boolean) {
        val time = if (isBookmarked) System.currentTimeMillis() else null
        paperDao.setBookmarked(arxivId, isBookmarked, time)
    }

    // For Undo: puts back the old state together with the old time, so the order stays
    suspend fun restoreBookmark(arxivId: String, isBookmarked: Boolean, bookmarkedAt: Long?) =
        paperDao.setBookmarked(arxivId, isBookmarked, bookmarkedAt)

    suspend fun setRead(arxivId: String, isRead: Boolean) = paperDao.setRead(arxivId, isRead)

    suspend fun setLocalPath(arxivId: String, path: String?) = paperDao.setLocalPath(arxivId, path)

    // Collections
    fun observeCollectionsWithPapers(): Flow<List<CollectionWithPapers>> =
        collectionDao.observeCollectionsWithPapers()

    suspend fun createCollection(name: String): Long =
        collectionDao.create(CollectionEntity(name = name, createdAt = System.currentTimeMillis()))

    suspend fun renameCollection(id: Long, name: String) = collectionDao.rename(id, name)

    suspend fun deleteCollection(id: Long) = collectionDao.delete(id)

    suspend fun addToCollection(arxivId: String, collectionId: Long) =
        collectionDao.addPaper(PaperCollectionCrossRef(arxivId, collectionId))

    suspend fun removeFromCollection(arxivId: String, collectionId: Long) =
        collectionDao.removePaper(arxivId, collectionId)

    // List or grid (FR-08), saved in SharedPreferences
    fun getViewMode(): ViewMode = displayPreferences.getViewMode()

    fun observeViewMode(): Flow<ViewMode> = displayPreferences.observeViewMode()

    fun setViewMode(mode: ViewMode) = displayPreferences.setViewMode(mode)

    // When the last successful refresh happened (null = never). Shown as "Last updated" on Discover.
    fun observeLastSyncedAt(): Flow<Long?> = syncPreferences.observeLastSyncedAt()

    // Downloads the paper list with Retrofit and saves it into Room.
    // The screens observe Room, so they update by themselves when the rows change.
    // Returns how many papers were saved, or the error (for example no internet).
    suspend fun refresh(): Result<Int> = withContext(Dispatchers.IO) {
        try {
            val response = api.getPapers(ApiConstants.PAPERS_BIN_ID)
            // mapNotNull skips papers that have no id or title
            val papers = response.papers.orEmpty().mapNotNull { it.toMetadata() }
            // Writes only the metadata columns, so bookmarks, read state and PDFs stay
            paperDao.upsertAll(papers)
            // Saved here, so pull to refresh and the background worker both update "Last updated"
            syncPreferences.saveLastSyncedAt(System.currentTimeMillis())
            Result.success(papers.size)
        } catch (e: CancellationException) {
            throw e   // the screen was closed: let the coroutine stop normally
        } catch (e: Exception) {
            // IOException: no internet or timeout. HttpException: the server answered 4xx/5xx.
            // JsonParseException: the file is not in our format. The cached papers stay as they are.
            Result.failure(e)
        }
    }
}
