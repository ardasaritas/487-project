package com.example.paper_tracker_project_487.data.model

// The publication dates chosen in the filter sheet. Both days are included.
// Milliseconds at midnight UTC: the same form as PaperEntity.publishedDate and MaterialDatePicker.
data class DateRange(val from: Long, val to: Long)
