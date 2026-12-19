package com.example.paper_tracker_project_487.data.local.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import com.example.paper_tracker_project_487.data.local.entity.CategoryCount
import com.example.paper_tracker_project_487.data.local.entity.PaperEntity
import com.example.paper_tracker_project_487.data.local.entity.PaperMetadata
import kotlinx.coroutines.flow.Flow

@Dao
interface PaperDao {

    // A Flow sends a new list every time the table changes
    @Query("SELECT * FROM papers ORDER BY publishedDate DESC")
    fun observeAll(): Flow<List<PaperEntity>>

    // Papers of one research area. "IN" because the "Other" chip can stand for several codes.
    @Query("SELECT * FROM papers WHERE primaryCategory IN (:codes) ORDER BY publishedDate DESC")
    fun observeByCategories(codes: List<String>): Flow<List<PaperEntity>>

    // Search and filters (FR-02) in one query. Every filter is optional:
    // an empty search text gives the pattern "%%" (matches all), anyArea = true skips the area check,
    // and a null date skips that date check.
    // ESCAPE '!': a % or _ typed by the user is a normal character (see likePattern).
    @Query(
        """
        SELECT * FROM papers
        WHERE (title LIKE :pattern ESCAPE '!'
               OR abstract LIKE :pattern ESCAPE '!'
               OR authors LIKE :pattern ESCAPE '!')
          AND (:anyArea = 1 OR primaryCategory IN (:codes))
          AND (:fromDate IS NULL OR publishedDate >= :fromDate)
          AND (:toDate IS NULL OR publishedDate <= :toDate)
        ORDER BY publishedDate DESC
        """
    )
    fun search(
        pattern: String,
        anyArea: Boolean,
        codes: List<String>,
        fromDate: Long?,
        toDate: Long?
    ): Flow<List<PaperEntity>>

    // How many papers each primary category has, for the chip labels, e.g. "Machine Learning (8)"
    @Query("SELECT primaryCategory, COUNT(*) AS paperCount FROM papers GROUP BY primaryCategory")
    fun observeCategoryCounts(): Flow<List<CategoryCount>>

    @Query("SELECT * FROM papers WHERE isBookmarked = 1 ORDER BY bookmarkedAt DESC")
    fun observeBookmarked(): Flow<List<PaperEntity>>

    @Query("SELECT * FROM papers WHERE arxivId = :arxivId")
    fun getById(arxivId: String): Flow<PaperEntity?>

    @Query("SELECT COUNT(*) FROM papers")
    suspend fun count(): Int

    // Inserts new papers and updates existing ones. Only the PaperMetadata columns are written.
    @Upsert(entity = PaperEntity::class)
    suspend fun upsertAll(papers: List<PaperMetadata>)

    @Query("UPDATE papers SET isBookmarked = :isBookmarked, bookmarkedAt = :bookmarkedAt WHERE arxivId = :arxivId")
    suspend fun setBookmarked(arxivId: String, isBookmarked: Boolean, bookmarkedAt: Long?)

    @Query("UPDATE papers SET isRead = :isRead WHERE arxivId = :arxivId")
    suspend fun setRead(arxivId: String, isRead: Boolean)

    @Query("UPDATE papers SET localPdfPath = :path WHERE arxivId = :arxivId")
    suspend fun setLocalPath(arxivId: String, path: String?)
}
