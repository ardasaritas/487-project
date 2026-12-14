package com.example.paper_tracker_project_487.data.local.entity

import androidx.room.Embedded
import androidx.room.Junction
import androidx.room.Relation

// A collection together with its papers. Room fills the list through the cross-ref table.
data class CollectionWithPapers(
    @Embedded val collection: CollectionEntity,
    @Relation(
        parentColumn = "id",
        entityColumn = "arxivId",
        associateBy = Junction(
            value = PaperCollectionCrossRef::class,
            parentColumn = "collectionId",
            entityColumn = "arxivId"
        )
    )
    val papers: List<PaperEntity>
)
