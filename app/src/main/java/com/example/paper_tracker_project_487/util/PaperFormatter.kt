package com.example.paper_tracker_project_487.util

import android.content.Context
import com.example.paper_tracker_project_487.R
import java.time.Instant
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle

// Turns stored values into the text shown on screen
object PaperFormatter {

    private const val MAX_LIST_AUTHORS = 3

    // Dates are stored as midnight UTC, so they are read back in UTC to keep the same day
    fun date(millis: Long): String =
        Instant.ofEpochMilli(millis)
            .atZone(ZoneOffset.UTC)
            .toLocalDate()
            .format(DateTimeFormatter.ofLocalizedDate(FormatStyle.MEDIUM))

    // "A, B, C et al." when there are more authors than fit in a row
    fun shortAuthors(context: Context, authors: List<String>): String {
        val names = authors.take(MAX_LIST_AUTHORS).joinToString(", ")
        return if (authors.size > MAX_LIST_AUTHORS) {
            context.getString(R.string.paper_authors_et_al, names)
        } else {
            names
        }
    }
}
