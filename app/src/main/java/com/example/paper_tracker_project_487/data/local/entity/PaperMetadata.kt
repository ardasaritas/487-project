package com.example.paper_tracker_project_487.data.local.entity

// The part of a paper that comes from arXiv. It has no user fields,
// so saving it cannot reset bookmarks, read state or the downloaded file.
data class PaperMetadata(
    val arxivId: String,
    val title: String,
    val authors: List<String>,
    val abstract: String,
    val publishedDate: Long,
    val primaryCategory: String,
    val categories: List<String>,
    val pdfUrl: String,
    val absUrl: String
)
