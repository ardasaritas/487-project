package com.example.paper_tracker_project_487.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

// A user-made group of papers
@Entity(tableName = "collections")
data class CollectionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val createdAt: Long
)
