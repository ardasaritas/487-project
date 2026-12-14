package com.example.paper_tracker_project_487.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

// One row in the "papers" table
@Entity(tableName = "papers")
data class PaperEntity(
    @PrimaryKey val arxivId: String,
    val title: String,
    val authors: List<String>,
    val abstract: String,
    val publishedDate: Long,          // milliseconds since 1970
    val primaryCategory: String,
    val categories: List<String>,
    val pdfUrl: String,
    val absUrl: String,

    // User fields: a metadata refresh never changes these (see PaperMetadata).
    // defaultValue is used when a new row is inserted without them.
    @ColumnInfo(defaultValue = "0") val isBookmarked: Boolean = false,
    @ColumnInfo(defaultValue = "0") val isRead: Boolean = false,
    val localPdfPath: String? = null,
    val bookmarkedAt: Long? = null
)
