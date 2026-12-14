package com.example.paper_tracker_project_487.data.repository

import android.content.Context
import com.example.paper_tracker_project_487.data.local.AppDatabase
import com.example.paper_tracker_project_487.data.local.entity.CollectionEntity
import com.example.paper_tracker_project_487.data.local.entity.CollectionWithPapers
import com.example.paper_tracker_project_487.data.local.entity.PaperCollectionCrossRef
import com.example.paper_tracker_project_487.data.local.entity.PaperEntity
import com.example.paper_tracker_project_487.data.local.entity.PaperMetadata
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.time.LocalDate
import java.time.ZoneOffset

// The only class the UI talks to. It hides where the data comes from.
class PaperRepository(context: Context) {

    private val appContext = context.applicationContext
    private val database = AppDatabase.getInstance(appContext)
    private val paperDao = database.paperDao()
    private val collectionDao = database.collectionDao()

    // Papers
    fun observeAll(): Flow<List<PaperEntity>> = paperDao.observeAll()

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

    // Sample data so the screens have something to show before Retrofit exists (#5)
    suspend fun seedIfEmpty() = withContext(Dispatchers.IO) {
        if (paperDao.count() == 0) {
            val json = appContext.assets.open(SAMPLE_FILE).bufferedReader().use { it.readText() }
            paperDao.upsertAll(parseSamples(json))
        }
    }

    private fun parseSamples(json: String): List<PaperMetadata> {
        val array = JSONArray(json)
        return List(array.length()) { i -> toMetadata(array.getJSONObject(i)) }
    }

    private fun toMetadata(item: JSONObject): PaperMetadata {
        val id = item.getString("arxivId")
        val categories = item.getJSONArray("categories").toStringList()
        val date = LocalDate.parse(item.getString("published"))
        return PaperMetadata(
            arxivId = id,
            title = item.getString("title"),
            authors = item.getJSONArray("authors").toStringList(),
            abstract = item.getString("abstract"),
            publishedDate = date.atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli(),
            primaryCategory = categories.first(),   // the first one is the primary category
            categories = categories,
            pdfUrl = "https://arxiv.org/pdf/$id",
            absUrl = "https://arxiv.org/abs/$id"
        )
    }

    private fun JSONArray.toStringList(): List<String> = List(length()) { getString(it) }

    private companion object {
        const val SAMPLE_FILE = "sample_papers.json"
    }
}
