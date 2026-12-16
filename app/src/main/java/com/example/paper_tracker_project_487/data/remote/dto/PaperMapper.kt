package com.example.paper_tracker_project_487.data.remote.dto

import com.example.paper_tracker_project_487.data.local.entity.PaperMetadata
import java.time.LocalDate
import java.time.ZoneOffset
import java.time.format.DateTimeParseException

// Turns a network DTO into the Room metadata row.
// Returns null for a paper without an id or title, so one broken entry is skipped
// instead of failing the whole refresh.
fun PaperDto.toMetadata(): PaperMetadata? {
    val arxivId = id?.trim().orEmpty()
    val paperTitle = title?.trim().orEmpty()
    if (arxivId.isEmpty() || paperTitle.isEmpty()) return null

    val categoryList = categories.orEmpty()
    return PaperMetadata(
        arxivId = arxivId,
        title = paperTitle,
        authors = authors.orEmpty(),
        abstract = abstract?.trim().orEmpty(),
        publishedDate = parseDate(published),
        primaryCategory = primaryCategory ?: categoryList.firstOrNull().orEmpty(),
        categories = categoryList,
        pdfUrl = pdfUrl ?: "https://arxiv.org/pdf/$arxivId",
        absUrl = absUrl ?: "https://arxiv.org/abs/$arxivId"
    )
}

// "2026-12-10" -> milliseconds since 1970 (midnight UTC). A missing or bad date becomes 0.
private fun parseDate(text: String?): Long = try {
    LocalDate.parse(text.orEmpty()).atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()
} catch (e: DateTimeParseException) {
    0L
}
