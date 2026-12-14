package com.example.paper_tracker_project_487.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index

// Many-to-many link: a paper can be in many collections and a collection has many papers.
// CASCADE removes the link when its paper or collection is deleted.
@Entity(
    tableName = "paper_collection_cross_ref",
    primaryKeys = ["arxivId", "collectionId"],
    foreignKeys = [
        ForeignKey(
            entity = PaperEntity::class,
            parentColumns = ["arxivId"],
            childColumns = ["arxivId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = CollectionEntity::class,
            parentColumns = ["id"],
            childColumns = ["collectionId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("collectionId")]
)
data class PaperCollectionCrossRef(
    val arxivId: String,
    val collectionId: Long
)
