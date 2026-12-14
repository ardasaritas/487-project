package com.example.paper_tracker_project_487.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import com.example.paper_tracker_project_487.data.local.entity.CollectionEntity
import com.example.paper_tracker_project_487.data.local.entity.CollectionWithPapers
import com.example.paper_tracker_project_487.data.local.entity.PaperCollectionCrossRef
import kotlinx.coroutines.flow.Flow

@Dao
interface CollectionDao {

    // Returns the id of the new collection
    @Insert
    suspend fun create(collection: CollectionEntity): Long

    @Query("UPDATE collections SET name = :name WHERE id = :id")
    suspend fun rename(id: Long, name: String)

    @Query("DELETE FROM collections WHERE id = :id")
    suspend fun delete(id: Long)

    // IGNORE: adding a paper that is already there does nothing
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun addPaper(crossRef: PaperCollectionCrossRef)

    @Query("DELETE FROM paper_collection_cross_ref WHERE arxivId = :arxivId AND collectionId = :collectionId")
    suspend fun removePaper(arxivId: String, collectionId: Long)

    // @Transaction: the collections and their papers are read as one consistent step
    @Transaction
    @Query("SELECT * FROM collections ORDER BY createdAt")
    fun observeCollectionsWithPapers(): Flow<List<CollectionWithPapers>>
}
