package com.example.paper_tracker_project_487.util

import android.content.Context
import android.text.format.DateUtils
import com.example.paper_tracker_project_487.R
import com.example.paper_tracker_project_487.data.model.DateRange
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

    // "Dec 1, 2026 – Dec 8, 2026", or one date when both days are the same
    fun dateRange(context: Context, range: DateRange): String =
        if (range.from == range.to) date(range.from)
        else context.getString(R.string.filter_date_range, date(range.from), date(range.to))

    // "Last updated 2 hours ago", "Last updated just now" or "Not updated yet"
    fun lastUpdated(context: Context, syncedAt: Long?, now: Long): String {
        if (syncedAt == null) return context.getString(R.string.last_updated_never)
        val ago = if (now - syncedAt < DateUtils.MINUTE_IN_MILLIS) {
            context.getString(R.string.last_updated_just_now)
        } else {
            // Android's own "5 minutes ago" / "2 hours ago" / "Yesterday" text, in the phone's language
            DateUtils.getRelativeTimeSpanString(syncedAt, now, DateUtils.MINUTE_IN_MILLIS).toString()
        }
        return context.getString(R.string.last_updated, ago)
    }

    // "A et al." for the small grid card, or just "A" when there is one author
    fun firstAuthor(context: Context, authors: List<String>): String {
        val first = authors.firstOrNull().orEmpty()
        return if (authors.size > 1) context.getString(R.string.paper_authors_et_al, first) else first
    }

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
